package me.moonscenty.farmerselation.block.entity;

import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 와인 보관대의 3x3 칸 (설계 문서 5.4: 병입 와인 → 보관대). 칸마다 병입 와인 한 병.
 * 칸 번호는 아래 줄부터 0~2, 3~5, 6~8 이고 줄 안에서는 모델 x가 작은 쪽부터다.
 * 병입 와인은 등급이 고정되어 있어 보관대에서는 숙성되지 않는다. 칸 내용은 클라이언트에 보내 렌더러가 병을 그린다.
 */
public class WineRackBlockEntity extends BlockEntity {
    public static final int SIZE = 3;
    public static final int SLOTS = SIZE * SIZE;

    private final NonNullList<ItemStack> bottles = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public WineRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINE_RACK.get(), pos, state);
    }

    public static boolean accepts(ItemStack stack) {
        return stack.is(ModItems.BOTTLED_WINE.get());
    }

    public ItemStack getBottle(int slot) {
        return bottles.get(slot);
    }

    public int count() {
        return (int) bottles.stream().filter(stack -> !stack.isEmpty()).count();
    }

    /**
     * 병 하나를 꽂는다: 누른 칸이 비었으면 그 칸, 아니면 첫 빈 칸.
     * @return 꽂은 칸 번호, 자리가 없거나 병입 와인이 아니면 -1
     */
    public int insert(ItemStack stack, int preferred) {
        if (!accepts(stack)) {
            return -1;
        }
        int slot = bottles.get(preferred).isEmpty() ? preferred : bottles.indexOf(ItemStack.EMPTY);
        if (slot < 0) {
            return -1;
        }
        bottles.set(slot, stack.copyWithCount(1));
        changed();
        return slot;
    }

    /** 누른 칸의 병을 꺼낸다. 빈 칸이면 빈 스택. */
    public ItemStack take(int slot) {
        ItemStack taken = bottles.get(slot);
        if (taken.isEmpty()) {
            return ItemStack.EMPTY;
        }
        bottles.set(slot, ItemStack.EMPTY);
        changed();
        return taken;
    }

    public NonNullList<ItemStack> getBottles() {
        return bottles;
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
        ContainerHelper.saveAllItems(tag, bottles, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bottles.replaceAll(stack -> ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, bottles, registries);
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
