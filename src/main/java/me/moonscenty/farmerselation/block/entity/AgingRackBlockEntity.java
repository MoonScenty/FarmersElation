package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.recipe.AgingRecipe;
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

/**
 * 숙성 선반: 두 칸 선반에 둘씩, 네 칸(아래 왼쪽·오른쪽, 위 왼쪽·오른쪽)에 하나씩 올려 숙성한다.
 * 칸마다 따로 숙성하고, 다 된 것은 그대로 남는다. 재료를 빼면 그 칸의 진행도가 처음으로 돌아간다.
 * 숙성은 하루 넘게 걸리고 선반이 많이 놓이니, 칸마다 찾은 레시피를 내용물이 바뀔 때까지 기억해 매 틱 다시 찾지 않는다.
 */
public class AgingRackBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;

    private final ItemStackHandler inventory = new FixedItemHandler(SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isAgeable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            progress[slot] = 0;
            cache[slot] = null;
            changed();
        }
    };
    private final int[] progress = new int[SLOTS];
    /** 칸별 레시피 기억 (null이면 아직 찾지 않았다). */
    @SuppressWarnings("unchecked")
    private final Optional<RecipeHolder<AgingRecipe>>[] cache = new Optional[SLOTS];

    public AgingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AGING_RACK.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AgingRackBlockEntity rack) {
        boolean changed = false;
        for (int slot = 0; slot < SLOTS; slot++) {
            Optional<RecipeHolder<AgingRecipe>> recipe = rack.recipeIn(slot);
            if (recipe.isEmpty()) {
                continue;
            }
            changed = true;
            if (++rack.progress[slot] >= recipe.get().value().processingTime()) {
                SingleRecipeInput input = new SingleRecipeInput(rack.getItem(slot));
                rack.inventory.setStackInSlot(slot, recipe.get().value().assemble(input, level.registryAccess()));
            }
        }
        if (changed) {
            rack.setChanged();
        }
    }

    private Optional<RecipeHolder<AgingRecipe>> recipeIn(int slot) {
        if (cache[slot] == null) {
            cache[slot] = recipeFor(getItem(slot));
        }
        return cache[slot];
    }

    public Optional<RecipeHolder<AgingRecipe>> recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(ModRecipes.AGING.get(), new SingleRecipeInput(stack), level);
    }

    public boolean isAgeable(ItemStack stack) {
        return recipeFor(stack).isPresent();
    }

    public boolean isDone(int slot) {
        return !getItem(slot).isEmpty() && recipeIn(slot).isEmpty();
    }

    /** 숙성할 것 하나를 빈 칸에 올린다 (아래 칸부터). 숙성할 수 없거나 빈 칸이 없으면 false. */
    public boolean place(ItemStack stack) {
        if (!isAgeable(stack)) {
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

    /** 다 숙성된 것을 앞 칸부터 하나 꺼낸다. */
    public ItemStack takeDone() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isDone(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 덜 된 것을 뒤 칸부터 하나 꺼낸다. */
    public ItemStack takeRaw() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!getItem(slot).isEmpty() && !isDone(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 호퍼·파이프: 위·옆으로 숙성할 것을 빈 칸에 올리고, 아래로 다 숙성된 것만 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> true, this::isDone);
    }

    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    /** 칸의 숙성 진행률 (0~1). 다 된 것은 1, 빈 칸은 0. */
    public float getProgressRatio(int slot) {
        if (isDone(slot)) {
            return 1.0F;
        }
        return recipeIn(slot).map(r -> Math.min(1.0F, progress[slot] / (float) r.value().processingTime())).orElse(0.0F);
    }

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
            cache[slot] = null;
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
