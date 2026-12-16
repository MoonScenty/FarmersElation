package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.recipe.SmokehouseRecipe;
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
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 훈연실: 갈고리 네 개(칸 0~3)에 재료를 하나씩 건다.
 * <ul>
 *   <li>바로 아래 모닥불(영혼 모닥불 포함)이 불 붙어 있는 동안만 칸마다 따로 훈연한다. 불이 꺼지면 멈추고, 다시 붙으면 이어 간다.</li>
 *   <li>다 훈연된 것은 그대로 걸려 있다. 재료를 빼면 그 칸의 진행도가 처음으로 돌아간다.</li>
 * </ul>
 * 매단 모습을 그리려고 내용물을 클라이언트에 보낸다 (진행도는 보내지 않는다).
 */
public class SmokehouseBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isSmokable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            progress[slot] = 0;
            changed();
        }
    };
    private final int[] progress = new int[SLOTS];

    public SmokehouseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMOKEHOUSE.get(), pos, state);
    }

    /** 바로 아래가 불 붙은 모닥불이면 연기가 든다. */
    public static boolean isSmoked(Level level, BlockPos pos) {
        return CampfireBlock.isLitCampfire(level.getBlockState(pos.below()));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SmokehouseBlockEntity smokehouse) {
        if (!isSmoked(level, pos)) {
            return;
        }
        boolean changed = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            Optional<RecipeHolder<SmokehouseRecipe>> recipe = smokehouse.recipeFor(smokehouse.getItem(slot));
            if (recipe.isEmpty()) {
                continue;
            }
            changed = true;
            if (++smokehouse.progress[slot] >= recipe.get().value().processingTime()) {
                SingleRecipeInput input = new SingleRecipeInput(smokehouse.getItem(slot));
                smokehouse.inventory.setStackInSlot(slot, recipe.get().value().assemble(input, level.registryAccess()));
            }
        }
        if (changed) {
            smokehouse.setChanged();
        }
    }

    public Optional<RecipeHolder<SmokehouseRecipe>> recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(ModRecipes.SMOKEHOUSE.get(), new SingleRecipeInput(stack), level);
    }

    public boolean isSmokable(ItemStack stack) {
        return recipeFor(stack).isPresent();
    }

    public boolean isDone(int slot) {
        return !getItem(slot).isEmpty() && !isSmokable(getItem(slot));
    }

    /** 훈연할 재료 하나를 빈 갈고리에 건다. 훈연할 수 없거나 빈 갈고리가 없으면 false. */
    public boolean hang(ItemStack stack) {
        if (!isSmokable(stack)) {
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

    /** 다 훈연된 것을 앞 칸부터 하나 꺼낸다. */
    public ItemStack takeDone() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isDone(slot)) {
                return inventory.extractItem(slot, 1, false);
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

    /**
     * 호퍼·파이프: 위로는 재료만 넣는다. 아래는 모닥불 자리라 열지 않는다.
     * 옆으로는 재료를 넣고 다 훈연된 것만 꺼낸다 (옆에서 꺼내는 파이프·모드 장치용).
     */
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

    /** 칸의 훈연 진행률 (0~1). 다 된 것은 1, 빈 칸은 0. */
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
