package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.recipe.RotisserieRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.block.entity.HeatableBlockEntity;

/**
 * 회전식 구이대: 꼬챙이 두 칸(칸 0~1)에 재료를 하나씩 꽂는다.
 * <ul>
 *   <li>아래에 열원이 있는 동안만 칸마다 따로 굽는다. 불이 꺼지면 멈추고, 다시 붙으면 이어 간다.</li>
 *   <li>다 구워진 것은 타지 않고 그대로 꽂혀 있다. 재료를 빼면 그 칸의 진행도가 처음으로 돌아간다.</li>
 * </ul>
 * 꽂힌 모습을 그리려고 내용물을 클라이언트에 보낸다 (진행도는 보내지 않는다).
 */
public class RotisserieBlockEntity extends BlockEntity implements HeatableBlockEntity {
    public static final int SLOTS = 2;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isRoastable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            progress[slot] = 0;
            changed();
        }
    };
    private final int[] progress = new int[SLOTS];

    public RotisserieBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROTISSERIE.get(), pos, state);
    }

    /** 열원 위에서 덜 된 재료가 하나라도 있으면 꼬챙이가 돈다. */
    public boolean isRoasting(Level level, BlockPos pos) {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isRoastable(getItem(slot))) {
                return isHeated(level, pos);
            }
        }
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RotisserieBlockEntity rotisserie) {
        if (!rotisserie.isHeated(level, pos)) {
            return;
        }
        boolean changed = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            Optional<RecipeHolder<RotisserieRecipe>> recipe = rotisserie.recipeFor(rotisserie.getItem(slot));
            if (recipe.isEmpty()) {
                continue;
            }
            changed = true;
            if (++rotisserie.progress[slot] >= recipe.get().value().processingTime()) {
                SingleRecipeInput input = new SingleRecipeInput(rotisserie.getItem(slot));
                rotisserie.inventory.setStackInSlot(slot, recipe.get().value().assemble(input, level.registryAccess()));
            }
        }
        if (changed) {
            rotisserie.setChanged();
        }
    }

    public Optional<RecipeHolder<RotisserieRecipe>> recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(ModRecipes.ROTISSERIE.get(), new SingleRecipeInput(stack), level);
    }

    public boolean isRoastable(ItemStack stack) {
        return recipeFor(stack).isPresent();
    }

    public boolean isDone(int slot) {
        return !getItem(slot).isEmpty() && !isRoastable(getItem(slot));
    }

    /** 구울 재료 하나를 빈 칸에 꽂는다. 구울 수 없거나 빈 칸이 없으면 false. */
    public boolean skewer(ItemStack stack) {
        if (!isRoastable(stack)) {
            return false;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (getItem(slot).isEmpty()) {
                inventory.setStackInSlot(slot, stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    public boolean hasEmptySlot() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** 다 구워진 것을 앞 칸부터 한 칸 통째로 꺼낸다. */
    public ItemStack takeDone() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isDone(slot)) {
                return inventory.extractItem(slot, 64, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 덜 된 재료를 뒤 칸부터 하나 꺼낸다. */
    public ItemStack takeRaw() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!getItem(slot).isEmpty() && !isDone(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 호퍼·파이프: 위로는 재료만 꽂는다. 옆으로는 재료를 꽂고 다 구워진 것만 꺼낸다. 아래는 열원 자리라 열지 않는다. */
    @Nullable
    public IItemHandler automation(@Nullable Direction side) {
        if (side == Direction.DOWN) {
            return null;
        }
        // AutomationItemHandler는 side가 null이면 넣기·꺼내기를 모두 연다 (옆면을 그렇게 쓴다).
        return AutomationItemHandler.of(inventory, side == Direction.UP ? Direction.UP : null,
                slot -> true, this::isDone);
    }

    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    /** 칸의 굽기 진행률 (0~1). 다 된 것은 1, 빈 칸은 0. */
    public float getProgressRatio(int slot) {
        if (isDone(slot)) {
            return 1.0F;
        }
        return recipeFor(getItem(slot))
                .map(recipe -> Math.min(1.0F, progress[slot] / (float) recipe.value().processingTime()))
                .orElse(0.0F);
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int slot = 0; slot < SLOTS; slot++) {
            drops.add(inventory.getStackInSlot(slot).copy());
        }
        return drops;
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
        tag.putIntArray("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        int[] saved = tag.getIntArray("progress");
        for (int slot = 0; slot < SLOTS; slot++) {
            progress[slot] = slot < saved.length ? saved[slot] : 0;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("inventory", inventory.serializeNBT(registries));
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
