package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.PreservingJarBlock;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 보존용 항아리 안.
 * <ul>
 *   <li>과일(칸 {@link #FRUIT}) {@link PreservingRecipe#FRUITS}개와 설탕(칸 {@link #SUGAR}) 하나를 넣으면 뚜껑이 덮이고,
 *       레시피의 processing_time이 지나면 잼이 된다. 잼은 병 안에 떠낼 수 있는 횟수({@link #getServings()})로 남는다.</li>
 *   <li>유리병을 들고 우클릭하면 한 번 떠낸다. 호퍼로 유리병(칸 {@link #BOTTLES})을 넣으면 떠낸 잼이 칸 {@link #JAM}에
 *       쌓여 아래로 빠진다.</li>
 *   <li>잼이 남아 있으면 새 과일을 넣지 못한다.</li>
 * </ul>
 * 모습은 블록 상태({@link PreservingJarBlock#CONTENTS})로 보이므로 클라이언트에 내용물을 보내지 않는다.
 */
public class PreservingJarBlockEntity extends BlockEntity {
    public static final int FRUIT = 0;
    public static final int SUGAR = 1;
    public static final int BOTTLES = 2;
    public static final int JAM = 3;
    public static final int MAX_BOTTLES = 16;

    private final ItemStackHandler inventory = new FixedItemHandler(4) {
        @Override
        public int getSlotLimit(int slot) {
            return switch (slot) {
                case FRUIT -> PreservingRecipe.FRUITS;
                case SUGAR -> 1;
                case BOTTLES -> MAX_BOTTLES;
                default -> 64;
            };
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case FRUIT -> servings == 0 && (getStackInSlot(FRUIT).isEmpty() ? isPreservable(stack)
                        : ItemStack.isSameItemSameComponents(getStackInSlot(FRUIT), stack));
                case SUGAR -> servings == 0 && stack.is(Items.SUGAR);
                case BOTTLES -> stack.is(Items.GLASS_BOTTLE);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == FRUIT || slot == SUGAR) {
                progress = 0;
            }
            if ((slot == BOTTLES || slot == JAM) && !bottling) {
                bottleUp();
            }
            changed();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, PreservingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.PRESERVING.get());
    private int progress;
    /** 다 된 잼 한 번 떠낸 것 (개수 1). servings가 0이면 비었다. */
    private ItemStack jam = ItemStack.EMPTY;
    private int servings;
    /** bottleUp이 칸을 바꾸는 동안 다시 불리지 않게 한다. */
    private boolean bottling;

    public PreservingJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PRESERVING_JAR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PreservingJarBlockEntity jar) {
        if (!jar.isSealed()) {
            return;
        }
        Optional<RecipeHolder<PreservingRecipe>> recipe = jar.recipe();
        if (recipe.isEmpty()) {
            return;
        }
        jar.progress++;
        jar.setChanged();
        if (jar.progress >= recipe.get().value().processingTime()) {
            jar.finish(recipe.get().value());
        }
    }

    /** 과일과 설탕을 잼으로 바꾼다. 결과 개수만큼 떠낼 수 있다. */
    private void finish(PreservingRecipe recipe) {
        ItemStack result = recipe.assemble(new SingleRecipeInput(inventory.getStackInSlot(FRUIT)), level.registryAccess());
        servings = result.getCount();
        jam = result.copyWithCount(1);
        progress = 0;
        inventory.setStackInSlot(FRUIT, ItemStack.EMPTY);
        inventory.setStackInSlot(SUGAR, ItemStack.EMPTY);
        bottleUp();
        changed();
    }

    /** 호퍼로 넣은 유리병이 있으면 그만큼 잼을 떠서 칸 JAM에 쌓는다 (다른 잼이 쌓여 있으면 기다린다). */
    private void bottleUp() {
        bottling = true;
        try {
            fill();
        } finally {
            bottling = false;
        }
    }

    private void fill() {
        while (servings > 0 && !inventory.getStackInSlot(BOTTLES).isEmpty()) {
            ItemStack out = inventory.getStackInSlot(JAM);
            if (!out.isEmpty() && (!ItemStack.isSameItemSameComponents(out, jam) || out.getCount() >= out.getMaxStackSize())) {
                return;
            }
            inventory.getStackInSlot(BOTTLES).shrink(1);
            if (out.isEmpty()) {
                inventory.setStackInSlot(JAM, jam.copy());
            } else {
                out.grow(1);
            }
            serve();
        }
    }

    private void serve() {
        servings--;
        if (servings == 0) {
            jam = ItemStack.EMPTY;
        }
        changed();
    }

    private Optional<RecipeHolder<PreservingRecipe>> recipe() {
        ItemStack fruit = inventory.getStackInSlot(FRUIT);
        if (level == null || fruit.isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(fruit), level);
    }

    /** 잼을 담글 수 있는 과일인지. */
    public boolean isPreservable(ItemStack stack) {
        return level != null && !stack.isEmpty() && level.getRecipeManager()
                .getRecipeFor(ModRecipes.PRESERVING.get(), new SingleRecipeInput(stack), level).isPresent();
    }

    /** 과일이 다 차고 설탕을 넣어 뚜껑을 덮었는지 (익는 중). */
    public boolean isSealed() {
        return servings == 0 && inventory.getStackInSlot(FRUIT).getCount() >= PreservingRecipe.FRUITS
                && !inventory.getStackInSlot(SUGAR).isEmpty();
    }

    /** 우클릭으로 과일이나 설탕을 넣는다. 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        int slot = stack.is(Items.SUGAR) ? SUGAR : FRUIT;
        return inventory.insertItem(slot, stack, false);
    }

    /** 유리병으로 한 번 떠낸다. 떠낼 잼이 없으면 빈 것. */
    public ItemStack scoop() {
        if (servings == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = jam.copy();
        serve();
        return out;
    }

    /** 빈손 우클릭: 떠 둔 잼, 없으면 익기 전의 설탕과 과일을 도로 꺼낸다. */
    public ItemStack takeOut() {
        for (int slot : new int[] {JAM, SUGAR, FRUIT, BOTTLES}) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.extractItem(slot, 64, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 빈손 우클릭으로 꺼낼 것이 있는지 보기만 한다. */
    public ItemStack takeOutPreview() {
        for (int slot : new int[] {JAM, SUGAR, FRUIT, BOTTLES}) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.getStackInSlot(slot);
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack getFruit() {
        return inventory.getStackInSlot(FRUIT);
    }

    public boolean hasSugar() {
        return !inventory.getStackInSlot(SUGAR).isEmpty();
    }

    public ItemStack getJam() {
        return jam;
    }

    public int getServings() {
        return servings;
    }

    /** 호퍼로 넣어 잼을 기다리는 빈 유리병. */
    public ItemStack getEmptyBottles() {
        return inventory.getStackInSlot(BOTTLES);
    }

    public ItemStack getBottledJam() {
        return inventory.getStackInSlot(JAM);
    }

    /** 익은 정도 (0~1). 뚜껑을 덮지 않았으면 0. */
    public float getProgressRatio() {
        if (!isSealed()) {
            return 0.0F;
        }
        return recipe().map(holder -> Math.min(1.0F, progress / (float) holder.value().processingTime())).orElse(0.0F);
    }

    /** 호퍼·파이프: 위·옆에서 과일·설탕·유리병을 넣고, 아래로 떠낸 잼을 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot != JAM, slot -> slot == JAM);
    }

    /** 부서질 때 떨굴 내용물. 다 된 잼은 병에 담지 않았으면 쏟아진다. */
    public ItemStack[] getDrops() {
        return new ItemStack[] {getFruit().copy(), inventory.getStackInSlot(SUGAR).copy(),
                inventory.getStackInSlot(BOTTLES).copy(), getBottledJam().copy()};
    }

    /** 저장하고, 들어 있는 것에 맞게 병 모습(빈 병·익는 중·다 된 잼)을 바꾼다. */
    private void changed() {
        setChanged();
        if (level == null || level.isClientSide) {
            return;
        }
        PreservingJarBlock.Contents contents;
        if (servings > 0) {
            contents = PreservingJarBlock.Contents.of(jam, false);
        } else if (isSealed()) {
            contents = recipe().map(r -> PreservingJarBlock.Contents.of(r.value().result(), true))
                    .orElse(PreservingJarBlock.Contents.EMPTY);
        } else {
            contents = PreservingJarBlock.Contents.EMPTY;
        }
        BlockState state = getBlockState();
        if (state.getValue(PreservingJarBlock.CONTENTS) != contents) {
            level.setBlock(worldPosition, state.setValue(PreservingJarBlock.CONTENTS, contents), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putInt("servings", servings);
        if (!jam.isEmpty()) {
            tag.put("jam", jam.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        servings = tag.getInt("servings");
        jam = ItemStack.parseOptional(registries, tag.getCompound("jam"));
    }
}
