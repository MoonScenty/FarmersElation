package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import java.util.Optional;

import me.moonscenty.farmerselation.block.SteamerBlock;
import me.moonscenty.farmerselation.recipe.SteamingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.block.entity.HeatableBlockEntity;

/**
 * 찜기의 내용물, 물, 찌기 진행 상태.
 * <ul>
 *   <li>재료 칸에 찔 것을 넣고 물을 채운 뒤 열원 위에 두면 쪄진다. 열원 판정은 FD 냄비와 같다
 *       (FD 열원 태그 블록이 바로 아래, 또는 열 전도 블록을 사이에 두고 그 아래. 모닥불·화덕은 켜져 있어야 한다).</li>
 *   <li>찌는 동안 진행도가 1틱씩 오르고, 레시피의 processing_time에 닿으면 재료를 소비해 결과 칸에 넣고 물을 1 쓴다.</li>
 *   <li>열원이나 물이 없어지면 진행도를 그대로 둔 채 멈추고, 돌아오면 이어서 찐다 (설계 문서 14.5의 일시 정지).</li>
 *   <li>결과 칸에 자리가 없으면 진행도를 둔 채 기다린다. 재료를 빼면 진행도가 처음으로 돌아간다.</li>
 * </ul>
 * 찌는 중인지는 블록 상태(STEAMING)로 알려 클라이언트가 김을 그린다. 내용물은 클라이언트에 보내지 않는다.
 */
public class SteamerBlockEntity extends BlockEntity implements HeatableBlockEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    /** 물을 담을 수 있는 양. 물 양동이 하나로 가득 찬다 (8번 찔 수 있다). */
    public static final int MAX_WATER = 8;
    public static final int BUCKET_WATER = MAX_WATER;
    /** 물병 하나는 양동이의 1/4. */
    public static final int BOTTLE_WATER = 2;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && isSteamable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT && getStackInSlot(INPUT).isEmpty()) {
                progress = 0;
            }
            setChanged();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, SteamingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.STEAMING.get());

    private int water;
    private int progress;

    public SteamerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAMER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SteamerBlockEntity steamer) {
        Optional<RecipeHolder<SteamingRecipe>> recipe = steamer.currentRecipe();
        if (recipe.isEmpty()) {
            steamer.progress = 0;
        }
        boolean steaming = recipe.isPresent() && steamer.water > 0 && steamer.isHeated(level, pos)
                && steamer.outputHasRoomFor(recipe.get().value());
        if (state.getValue(SteamerBlock.STEAMING) != steaming) {
            level.setBlock(pos, state.setValue(SteamerBlock.STEAMING, steaming), Block.UPDATE_CLIENTS);
        }
        if (!steaming) {
            return;
        }
        if (++steamer.progress >= recipe.get().value().processingTime()) {
            steamer.finish(recipe.get().value());
        }
        steamer.setChanged();
    }

    /** 재료 소비, 결과 출력, 물 1 사용을 한 번에 한다. */
    private void finish(SteamingRecipe recipe) {
        ItemStack result = recipe.assemble(new SingleRecipeInput(getInput()), level.registryAccess());
        inventory.getStackInSlot(INPUT).shrink(recipe.ingredient().count());
        ItemStack output = inventory.getStackInSlot(OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        water--;
        progress = 0;
        setChanged();
    }

    private Optional<RecipeHolder<SteamingRecipe>> currentRecipe() {
        if (level == null || getInput().isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(getInput()), level);
    }

    private boolean outputHasRoomFor(SteamingRecipe recipe) {
        ItemStack output = getOutput();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    /** 어떤 찌기 레시피의 재료인지 (개수 무관). */
    public boolean isSteamable(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()).stream()
                .anyMatch(recipe -> recipe.value().accepts(stack));
    }

    /**
     * 물을 붓는다. 넘치는 만큼은 버린다.
     *
     * @return 조금이라도 부었으면 true (이미 가득 찼으면 false)
     */
    public boolean addWater(int amount) {
        if (water >= MAX_WATER) {
            return false;
        }
        water = Math.min(MAX_WATER, water + amount);
        setChanged();
        return true;
    }

    public int getWater() {
        return water;
    }

    /** 재료 칸에 넣고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return inventory.insertItem(INPUT, stack, false);
    }

    public ItemStack takeOutput() {
        return inventory.extractItem(OUTPUT, Integer.MAX_VALUE, false);
    }

    public ItemStack takeInput() {
        return inventory.extractItem(INPUT, Integer.MAX_VALUE, false);
    }

    public ItemStack getInput() {
        return inventory.getStackInSlot(INPUT);
    }

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 찔 재료를 넣고, 아래로 다 찐 것을 꺼낸다. 물은 사람이 붓는다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getProgress() {
        return progress;
    }

    /** 지금 찌는 레시피 기준 진행률 (0~1). 찔 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().processingTime()))
                .orElse(0.0F);
    }

    /** 부서질 때 떨굴 내용물 (물은 쏟아진다). */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, getInput().copy(), getOutput().copy());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("water", water);
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        water = tag.getInt("water");
        progress = tag.getInt("progress");
    }
}
