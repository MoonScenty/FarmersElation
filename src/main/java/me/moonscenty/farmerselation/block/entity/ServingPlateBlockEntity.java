package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** 서빙 접시에 담긴 음식 한 가지 (설계 문서 3.2). 클라이언트에 보내 렌더러가 접시 위에 눕혀 그린다. */
public class ServingPlateBlockEntity extends BlockEntity {
    public static final int CAPACITY = 4;

    private final ItemStackHandler inventory = new FixedItemHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return CAPACITY;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return accepts(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };

    public ServingPlateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SERVING_PLATE.get(), pos, state);
    }

    /** 먹는 음식이면 무엇이든 (다른 모드 것도). 마시는 것은 접시에 담지 않는다. */
    public static boolean accepts(ItemStack stack) {
        return stack.has(DataComponents.FOOD) && stack.getUseAnimation() != UseAnim.DRINK;
    }

    public ItemStack getFood() {
        return inventory.getStackInSlot(0);
    }

    /** 하나 더 담을 수 있는가: 빈 접시거나 같은 음식이고 자리가 남았다. */
    public boolean canServe(ItemStack stack) {
        return !stack.isEmpty() && inventory.insertItem(0, stack.copyWithCount(1), true).isEmpty();
    }

    public void serve(ItemStack serving) {
        inventory.insertItem(0, serving, false);
    }

    public ItemStack take() {
        return inventory.extractItem(0, 1, false);
    }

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
