package me.moonscenty.farmerselation.block.entity;

import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 농산물 바구니에 담긴 것 (설계 문서 9장): {@link #PRODUCE} 아홉 묶음. 바닐라 셜커 상자처럼
 * {@link DataComponents#CONTAINER}로 아이템과 블록 사이를 옮겨 다닌다. 칸 내용은 클라이언트에 보내 렌더러가 그린다.
 */
public class ProduceBasketBlockEntity extends BlockEntity {
    /** 바구니에 담을 수 있는 수확물: 작물, 과일, 채소, 열매, 버섯. */
    public static final TagKey<Item> PRODUCE = ItemTags.create(FarmersElation.id("produce"));
    public static final int SLOTS = 9;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return accepts(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };

    public ProduceBasketBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PRODUCE_BASKET.get(), pos, state);
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(PRODUCE);
    }

    /**
     * 인벤토리(단축 칸 빼고)의 수확물을 담는다.
     *
     * @param insert 담고 남은 것을 돌려주는 동작
     * @return 담은 개수
     */
    public static int sweep(Player player, UnaryOperator<ItemStack> insert) {
        Inventory inventory = player.getInventory();
        int moved = 0;
        for (int slot = Inventory.getSelectionSize(); slot < inventory.items.size(); slot++) {
            ItemStack stack = inventory.items.get(slot);
            if (accepts(stack)) {
                ItemStack left = insert.apply(stack.copy());
                moved += stack.getCount() - left.getCount();
                inventory.items.set(slot, left);
            }
        }
        if (moved > 0) {
            inventory.setChanged();
        }
        return moved;
    }

    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    /** 같은 것이 있는 칸, 빈 칸 차례로 담고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return ItemHandlerHelper.insertItemStacked(inventory, stack, false);
    }

    /** 마지막으로 찬 칸에서 한 묶음을 꺼낸다. */
    public ItemStack takeLast() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.extractItem(slot, Item.ABSOLUTE_MAX_STACK_SIZE, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 바닐라 상자처럼 찬 정도에 비례한 비교기 신호. */
    public int signal() {
        return ItemHandlerHelper.calcRedstoneFromInventory(inventory);
    }

    /** 호퍼·파이프: 위·옆에서 채우고 아래로 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> true, slot -> true);
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // 아이템 ↔ 블록: 놓을 때 아이템의 내용물을 받고, 부술 때(전리품 컴포넌트 복사) 내용물을 내준다.
    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        NonNullList<ItemStack> slots = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(slots);
        for (int slot = 0; slot < SLOTS; slot++) {
            inventory.setStackInSlot(slot, slots.get(slot));
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        NonNullList<ItemStack> slots = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        boolean empty = true;
        for (int slot = 0; slot < SLOTS; slot++) {
            slots.set(slot, inventory.getStackInSlot(slot));
            empty &= slots.get(slot).isEmpty();
        }
        // 빈 바구니에는 아무것도 붙이지 않는다 (새로 만든 바구니와 같은 아이템).
        components.set(DataComponents.CONTAINER, empty ? null : ItemContainerContents.fromItems(slots));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("inventory");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
