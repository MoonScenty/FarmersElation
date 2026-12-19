package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.core.Direction;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.recipe.KneadingInput;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 반죽대 위의 재료와 반죽 진행 상태.
 * <ul>
 *   <li>재료 칸 {@link KneadingRecipe#MAX_INGREDIENTS}개에 레시피 재료를 올린다. 같은 아이템은 한 칸에 모인다.</li>
 *   <li>빈손 우클릭 한 번이 반죽 한 번이다. 레시피의 kneads번 반죽하면 재료를 소비하고
 *       결과를 결과 칸에 둔다. 물 양동이처럼 남는 아이템(빈 양동이)은 반죽한 사람에게 돌려준다.</li>
 *   <li>재료가 바뀌면 진행도가 처음으로 돌아간다. 결과 칸에 자리가 없으면 반죽하지 않는다.</li>
 * </ul>
 * 판 위에 재료를 그리려고 내용물 전체를 클라이언트에 보낸다.
 */
public class KneadingBoardBlockEntity extends BlockEntity {
    public static final int SLOTS = KneadingRecipe.MAX_INGREDIENTS;
    /** 결과 칸 번호 (재료 칸 다음). */
    public static final int OUTPUT = SLOTS;

    private final ItemStackHandler inventory = new FixedItemHandler(SLOTS + 1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < OUTPUT && isIngredient(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot < OUTPUT) {
                progress = 0;
            }
            changed();
        }
    };
    private final RecipeManager.CachedCheck<KneadingInput, KneadingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.KNEADING.get());

    private int progress;

    public KneadingBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KNEADING_BOARD.get(), pos, state);
    }

    /** 어떤 반죽 레시피의 재료인지 (개수 무관). */
    public boolean isIngredient(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.KNEADING.get()).stream()
                .anyMatch(recipe -> recipe.value().accepts(stack));
    }

    /**
     * 판에 올리고 남은 것을 돌려준다. 같은 아이템이 있는 칸에 먼저 합치고, 없으면 빈 칸에 둔다.
     * 재료가 아니거나 자리가 없으면 그대로 돌려준다.
     */
    public ItemStack insert(ItemStack stack) {
        if (!isIngredient(stack)) {
            return stack;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (ItemStack.isSameItemSameComponents(inventory.getStackInSlot(slot), stack)) {
                stack = inventory.insertItem(slot, stack, false);
                if (stack.isEmpty()) {
                    return stack;
                }
            }
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.insertItem(slot, stack, false);
            }
        }
        return stack;
    }

    /**
     * 한 번 반죽한다. 맞는 레시피가 없거나 결과 칸에 자리가 없으면 false.
     *
     * @param player 남는 아이템(빈 양동이 등)을 받을 사람. 없으면 블록 위에 떨군다.
     */
    public boolean knead(@Nullable Player player) {
        Optional<RecipeHolder<KneadingRecipe>> recipe = currentRecipe()
                .filter(holder -> outputHasRoomFor(holder.value()));
        if (recipe.isEmpty()) {
            return false;
        }
        progress++;
        if (level instanceof ServerLevel serverLevel) {
            effects(serverLevel);
        }
        if (progress >= recipe.get().value().kneads()) {
            finish(recipe.get().value(), player);
        }
        changed();
        return true;
    }

    public boolean canKneadNow() {
        return currentRecipe().filter(recipe -> outputHasRoomFor(recipe.value())).isPresent();
    }

    private void finish(KneadingRecipe recipe, @Nullable Player player) {
        KneadingInput input = input();
        int[] slotToIngredient = recipe.match(input).orElseThrow();
        ItemStack result = recipe.assemble(input, level.registryAccess());

        List<ItemStack> leftovers = new ArrayList<>();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (slotToIngredient[slot] < 0) {
                continue;
            }
            ItemStack stack = inventory.getStackInSlot(slot);
            int used = recipe.ingredients().get(slotToIngredient[slot]).count();
            ItemStack leftover = stack.getCraftingRemainingItem();
            if (!leftover.isEmpty()) {
                leftover.setCount(leftover.getCount() * used);
                leftovers.add(leftover);
            }
            stack.shrink(used);
        }

        ItemStack output = inventory.getStackInSlot(OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        progress = 0;

        for (ItemStack leftover : leftovers) {
            if (player != null) {
                ItemHandlerHelper.giveItemToPlayer(player, leftover);
            } else {
                Block.popResource(level, worldPosition.above(), leftover);
            }
        }
        level.playSound(null, worldPosition, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 0.7F, 1.1F);
    }

    private void effects(ServerLevel level) {
        ItemStack shown = firstIngredient();
        if (!shown.isEmpty()) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, shown),
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.2, worldPosition.getZ() + 0.5,
                    4, 0.2, 0.02, 0.2, 0.03);
        }
        level.playSound(null, worldPosition, SoundEvents.SLIME_BLOCK_STEP, SoundSource.BLOCKS,
                0.6F, 0.8F + level.random.nextFloat() * 0.2F);
    }

    private Optional<RecipeHolder<KneadingRecipe>> currentRecipe() {
        KneadingInput input = input();
        if (level == null || input.isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(input, level);
    }

    private boolean outputHasRoomFor(KneadingRecipe recipe) {
        ItemStack output = getOutput();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private KneadingInput input() {
        List<ItemStack> items = new ArrayList<>(SLOTS);
        for (int slot = 0; slot < SLOTS; slot++) {
            items.add(inventory.getStackInSlot(slot));
        }
        return new KneadingInput(items);
    }

    private ItemStack firstIngredient() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.getStackInSlot(slot);
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack takeOutput() {
        return inventory.extractItem(OUTPUT, Integer.MAX_VALUE, false);
    }

    /** 마지막으로 채워진 재료 칸을 통째로 꺼낸다. */
    public ItemStack takeLastIngredient() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.extractItem(slot, Integer.MAX_VALUE, false);
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack getIngredient(int slot) {
        return inventory.getStackInSlot(slot);
    }

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 반죽 재료를 넣고, 아래로 다 된 반죽을 꺼낸다. 치대는 건 사람이 한다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot < OUTPUT, slot -> slot == OUTPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getProgress() {
        return progress;
    }

    /** 지금 판 위 재료로 맞는 레시피의 반죽 횟수. 맞는 레시피가 없으면 0. */
    public int getRequiredKneads() {
        return currentRecipe().map(recipe -> recipe.value().kneads()).orElse(0);
    }

    /** 지금 반죽하는 레시피 기준 진행률 (0~1). 반죽할 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().kneads()))
                .orElse(0.0F);
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int slot = 0; slot <= OUTPUT; slot++) {
            drops.add(inventory.getStackInSlot(slot).copy());
        }
        return drops;
    }

    /** 저장하고, 판 위 모습이 바뀌었으니 클라이언트에도 보낸다. */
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
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("progress");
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
