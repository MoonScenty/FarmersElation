package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import java.util.Optional;

import me.moonscenty.farmerselation.recipe.DryingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 건조대 위 네 칸의 재료와 칸마다의 건조 진행 상태.
 * <ul>
 *   <li>칸마다 재료를 하나씩 둔다. 칸마다 따로 진행도가 1틱씩 오르고, 레시피의 processing_time에 닿으면
 *       그 자리에서 말린 것으로 바뀐다 (포도 → 건포도, 고기 → 육포).</li>
 *   <li>비를 맞으면(하늘이 트여 있고 비가 오는 곳) 진행도를 그대로 둔 채 멈추고, 비가 그치면 이어서 마른다.
 *       지붕 아래에 두면 비가 와도 마른다.</li>
 *   <li>재료를 빼면 그 칸의 진행도가 처음으로 돌아간다.</li>
 * </ul>
 * 그물 위에 재료를 그리려고 내용물을 클라이언트에 보낸다 (진행도는 보내지 않는다).
 */
public class DryingRackBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;

    private final ItemStackHandler inventory = new FixedItemHandler(SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isDryable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            progress[slot] = 0;
            changed();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, DryingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.DRYING.get());
    private final int[] progress = new int[SLOTS];

    public DryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRYING_RACK.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DryingRackBlockEntity rack) {
        if (!rack.canDry()) {
            return;
        }
        boolean ticked = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            Optional<RecipeHolder<DryingRecipe>> recipe = rack.recipeFor(slot);
            if (recipe.isEmpty()) {
                continue;
            }
            ticked = true;
            if (++rack.progress[slot] >= recipe.get().value().processingTime()) {
                ItemStack result = recipe.get().value()
                        .assemble(new SingleRecipeInput(rack.getItem(slot)), level.registryAccess());
                rack.inventory.setStackInSlot(slot, result); // 진행도는 onContentsChanged에서 0이 된다
            }
        }
        if (ticked) {
            rack.setChanged();
        }
    }

    /** 비를 맞지 않는지. 하늘이 트인 곳에 비가 오면 마르지 않는다 (눈이 오는 곳은 비가 아니다). */
    public boolean canDry() {
        return level != null && !level.isRainingAt(worldPosition.above());
    }

    private Optional<RecipeHolder<DryingRecipe>> recipeFor(int slot) {
        ItemStack stack = getItem(slot);
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(stack), level);
    }

    /** 어떤 건조 레시피의 재료인지. */
    public boolean isDryable(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.DRYING.get()).stream()
                .anyMatch(recipe -> recipe.value().ingredient().test(stack));
    }

    public boolean hasEmptySlot() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** 말릴 재료 하나를 빈 칸에 올린다. 말릴 것이 아니거나 빈 칸이 없으면 false. */
    public boolean place(ItemStack stack) {
        if (!isDryable(stack)) {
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

    /** 다 마른 것(더 말릴 레시피가 없는 것)을 앞 칸부터 하나 꺼낸다. */
    public ItemStack takeDried() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isDried(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 아직 덜 마른 재료를 뒤 칸부터 하나 꺼낸다. */
    public ItemStack takeRaw() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!getItem(slot).isEmpty() && !isDried(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean isDried(int slot) {
        return !getItem(slot).isEmpty() && !isDryable(getItem(slot));
    }

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 말릴 재료를 빈 칸에 하나씩 올리고, 아래로 다 마른 것만 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> true, this::isDried);
    }

    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    public int getProgress(int slot) {
        return progress[slot];
    }

    /** 칸의 건조 진행률 (0~1). 다 마른 것은 1, 빈 칸은 0. */
    public float getProgressRatio(int slot) {
        if (isDried(slot)) {
            return 1.0F;
        }
        return recipeFor(slot)
                .map(recipe -> Math.min(1.0F, progress[slot] / (float) recipe.value().processingTime()))
                .orElse(0.0F);
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int slot = 0; slot < SLOTS; slot++) {
            drops.add(getItem(slot).copy());
        }
        return drops;
    }

    /** 저장하고, 그물 위 모습이 바뀌었으니 클라이언트에도 보낸다. */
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
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
