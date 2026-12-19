package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 조미료 선반의 여섯 칸 (설계 문서 3.2). 칸마다 {@link #SEASONINGS} 한 묶음. 칸 내용은 클라이언트에 보내 렌더러가 그린다.
 */
public class SeasoningShelfBlockEntity extends BlockEntity {
    /** 선반에 둘 수 있는 조미료: 소금, 설탕, 향신료와 허브, 장과 소스, 기름, 식초, 시럽. */
    public static final TagKey<Item> SEASONINGS = ItemTags.create(FarmersElation.id("seasonings"));
    public static final int COLUMNS = 3;
    public static final int SLOTS = COLUMNS * 2;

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

    public SeasoningShelfBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEASONING_SHELF.get(), pos, state);
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(SEASONINGS);
    }

    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    /** 누른 칸, 같은 조미료가 있는 칸, 빈 칸 차례로 채우고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack, int preferred) {
        ItemStack left = inventory.insertItem(preferred, stack, false);
        return left.isEmpty() ? left : ItemHandlerHelper.insertItemStacked(inventory, left, false);
    }

    public ItemStack take(int slot, int count) {
        return inventory.extractItem(slot, count, false);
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
