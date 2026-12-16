package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.FermentationJarBlock;
import me.moonscenty.farmerselation.recipe.JarFermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 발효 항아리 안: 넣은 재료(칸 0)와 다 익은 것(칸 1).
 * <ul>
 *   <li>재료는 한 가지만 {@link #CAPACITY}개까지 든다. 다 익은 것이 남아 있으면 새로 넣지 못한다.</li>
 *   <li>재료가 들면 뚜껑이 덮이고, 레시피의 processing_time이 지나면 한꺼번에 익는다. 더 넣으면 처음부터 다시 익는다.</li>
 *   <li>다 익으면 뚜껑이 열려 김치(깍두기)가 보인다.</li>
 * </ul>
 * 모습은 블록 상태({@link FermentationJarBlock#CONTENTS})로 보이므로 클라이언트에 내용물을 보내지 않는다.
 */
public class FermentationJarBlockEntity extends BlockEntity {
    public static final int CAPACITY = 16;
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public int getSlotLimit(int slot) {
            return slot == INPUT ? CAPACITY : 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot != INPUT || !getStackInSlot(OUTPUT).isEmpty()) {
                return false;
            }
            ItemStack inside = getStackInSlot(INPUT);
            return inside.isEmpty() ? isFermentable(stack) : ItemStack.isSameItemSameComponents(inside, stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT) {
                progress = 0;
            }
            changed();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, JarFermentingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.JAR_FERMENTING.get());
    private int progress;

    public FermentationJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTATION_JAR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FermentationJarBlockEntity jar) {
        ItemStack input = jar.inventory.getStackInSlot(INPUT);
        if (input.isEmpty()) {
            return;
        }
        Optional<RecipeHolder<JarFermentingRecipe>> recipe = jar.recipe();
        if (recipe.isEmpty()) {
            return;
        }
        jar.progress++;
        jar.setChanged();
        if (jar.progress >= recipe.get().value().processingTime()) {
            jar.finish(recipe.get().value());
        }
    }

    /** 재료를 모두 익힌 것으로 바꾼다. 재료 하나에 결과 하나씩 (결과 개수만큼). */
    private void finish(JarFermentingRecipe recipe) {
        ItemStack input = inventory.getStackInSlot(INPUT);
        ItemStack result = recipe.assemble(new SingleRecipeInput(input), level.registryAccess());
        result.setCount(result.getCount() * input.getCount());
        inventory.setStackInSlot(OUTPUT, result);
        inventory.setStackInSlot(INPUT, ItemStack.EMPTY);
    }

    private Optional<RecipeHolder<JarFermentingRecipe>> recipe() {
        ItemStack input = inventory.getStackInSlot(INPUT);
        if (level == null || input.isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(input), level);
    }

    /** 이 항아리에서 익는 재료인지. */
    public boolean isFermentable(ItemStack stack) {
        return level != null && !stack.isEmpty() && level.getRecipeManager()
                .getRecipeFor(ModRecipes.JAR_FERMENTING.get(), new SingleRecipeInput(stack), level).isPresent();
    }

    /** 우클릭으로 넣기: 넣을 수 있는 만큼 넣고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return inventory.insertItem(INPUT, stack, false);
    }

    /** 빈손 우클릭: 다 익은 것이 있으면 그것을, 없으면 덜 익은 재료를 도로 꺼낸다. */
    public ItemStack takeOut() {
        int slot = inventory.getStackInSlot(OUTPUT).isEmpty() ? INPUT : OUTPUT;
        return inventory.extractItem(slot, 64, false);
    }

    public ItemStack getInput() {
        return inventory.getStackInSlot(INPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getProgress() {
        return progress;
    }

    /** 익은 정도 (0~1). 익힐 레시피가 없으면 0. */
    public float getProgressRatio() {
        return recipe().map(holder -> Math.min(1.0F, progress / (float) holder.value().processingTime())).orElse(0.0F);
    }

    /** 호퍼·파이프: 위·옆에서 재료를 넣고, 아래로 다 익은 것을 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    /** 부서질 때 떨굴 내용물. */
    public ItemStack[] getDrops() {
        return new ItemStack[] {getInput().copy(), getOutput().copy()};
    }

    /** 저장하고, 들어 있는 것에 맞게 항아리 모습(빈 항아리·뚜껑 덮음·김치·깍두기)을 바꾼다. */
    private void changed() {
        setChanged();
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        BlockState shown = state.setValue(FermentationJarBlock.CONTENTS,
                FermentationJarBlock.Contents.of(getInput(), getOutput()));
        if (shown != state) {
            level.setBlock(worldPosition, shown, 3);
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
}
