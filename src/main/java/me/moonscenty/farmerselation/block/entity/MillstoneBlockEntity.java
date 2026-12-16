package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import java.util.Optional;

import me.moonscenty.farmerselation.recipe.MillingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 맷돌의 내용물과 제분 진행 상태.
 * <ul>
 *   <li>입력 칸에 곡물을 넣고 맷돌을 돌리면(crank) {@link #SPIN_PER_CRANK}틱 동안 돌아간다.
 *       우클릭을 누르고 있으면 계속 돌아간다.</li>
 *   <li>돌아가는 동안 진행도가 1틱씩 오르고, 레시피의 processing_time에 닿으면
 *       재료를 소비하고 결과를 출력 칸에 넣는다. 재료 소비와 출력은 같은 틱에 한 번에 처리한다.</li>
 *   <li>출력 칸에 자리가 없으면 진행도를 그대로 둔 채 기다린다. 결과가 사라지지 않는다.</li>
 *   <li>돌아가지 않을 때는 아무 일도 하지 않는다.</li>
 * </ul>
 * 클라이언트에는 도는 시간만 블록 이벤트로 알린다 (내용물은 보내지 않는다).
 * 클라이언트는 그 시간 동안 윗돌 각도를 스스로 늘리고, 렌더러가 그 각도로 윗돌을 그린다.
 */
public class MillstoneBlockEntity extends BlockEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    /** 한 번 돌릴 때 맷돌이 도는 시간(틱). 우클릭 반복 간격(4틱)보다 길어서 누르고 있으면 끊기지 않는다. */
    public static final int SPIN_PER_CRANK = 20;
    /** 윗돌이 한 틱에 도는 각도. 2초(40틱)에 한 바퀴. */
    public static final float DEGREES_PER_TICK = 9.0F;
    /** 블록 이벤트 번호: 도는 시간(틱)을 알린다. 0이면 멈춤. */
    private static final int EVENT_SPIN = 1;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && isMillable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT && getStackInSlot(INPUT).isEmpty()) {
                progress = 0;
            }
            setChanged();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, MillingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.MILLING.get());

    private int progress;
    private int spinTicks;
    // 클라이언트 전용: 윗돌 각도(도). 저장하지 않는다.
    private float angle;
    private float previousAngle;

    public MillstoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILLSTONE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MillstoneBlockEntity millstone) {
        if (millstone.spinTicks <= 0) {
            return;
        }
        Optional<RecipeHolder<MillingRecipe>> recipe = millstone.currentRecipe();
        if (recipe.isEmpty()) {
            millstone.progress = 0;
            millstone.setSpin(0);
            return;
        }
        if (!millstone.outputHasRoomFor(recipe.get().value())) {
            millstone.setSpin(0); // 출력 칸이 빌 때까지 진행도를 유지한 채 멈춰 기다린다
            return;
        }

        millstone.spinTicks--;
        millstone.effects((ServerLevel) level, pos);
        if (++millstone.progress >= recipe.get().value().processingTime()) {
            millstone.finish(recipe.get().value());
        }
        millstone.setChanged();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, MillstoneBlockEntity millstone) {
        millstone.previousAngle = millstone.angle;
        if (millstone.spinTicks > 0) {
            millstone.spinTicks--;
            millstone.angle += DEGREES_PER_TICK;
            if (millstone.angle >= 360.0F) {
                millstone.angle -= 360.0F;
                millstone.previousAngle -= 360.0F;
            }
        }
    }

    /** 렌더러용: 이번 프레임의 윗돌 각도(도). */
    public float getAngle(float partialTick) {
        return previousAngle + (angle - previousAngle) * partialTick;
    }

    /** 도는 시간을 정하고 클라이언트에 알린다. 블록 이벤트는 서버에서도 triggerEvent를 거쳐 같은 값을 넣는다. */
    private void setSpin(int ticks) {
        spinTicks = ticks;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_SPIN, ticks);
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == EVENT_SPIN) {
            spinTicks = param;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    /** 재료 소비와 결과 출력. */
    private void finish(MillingRecipe recipe) {
        ItemStack result = recipe.assemble(new SingleRecipeInput(getInput()), level.registryAccess());
        inventory.getStackInSlot(INPUT).shrink(recipe.ingredient().count());
        ItemStack output = inventory.getStackInSlot(OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        progress = 0;
        setChanged();
    }

    private void effects(ServerLevel level, BlockPos pos) {
        if (progress % 4 == 0) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getInput()),
                    pos.getX() + 0.5, pos.getY() + 0.65, pos.getZ() + 0.5, 2, 0.2, 0.05, 0.2, 0.02);
        }
        if (progress % 20 == 0) {
            level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS,
                    0.4F, 0.6F + level.random.nextFloat() * 0.15F);
        }
    }

    /** 맷돌을 돌린다. 지금 갈 수 있는 재료가 있고 출력 칸에 자리가 있을 때만 돌아간다. */
    public boolean crank() {
        if (!canMillNow()) {
            return false;
        }
        setSpin(SPIN_PER_CRANK);
        return true;
    }

    public boolean canMillNow() {
        return currentRecipe().filter(recipe -> outputHasRoomFor(recipe.value())).isPresent();
    }

    private Optional<RecipeHolder<MillingRecipe>> currentRecipe() {
        if (level == null || getInput().isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(getInput()), level);
    }

    private boolean outputHasRoomFor(MillingRecipe recipe) {
        ItemStack output = getOutput();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    /** 어떤 맷돌 레시피의 재료인지 (개수 무관). */
    public boolean isMillable(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.MILLING.get()).stream()
                .anyMatch(recipe -> recipe.value().accepts(stack));
    }

    /** 입력 칸에 넣고 남은 것을 돌려준다. */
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

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 갈 재료를 넣고, 아래로 가루를 꺼낸다. 돌리는 건 사람이 한다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    /** 테스트와 명령 등에서 출력 칸을 직접 채울 때 쓴다. */
    public void setOutput(ItemStack stack) {
        inventory.setStackInSlot(OUTPUT, stack);
    }

    public int getProgress() {
        return progress;
    }

    /** 지금 가는 레시피 기준 진행률 (0~1). 갈 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().processingTime()))
                .orElse(0.0F);
    }

    public boolean isSpinning() {
        return spinTicks > 0;
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, getInput().copy(), getOutput().copy());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putInt("spin_ticks", spinTicks);
    }

    /** 청크를 처음 받는 플레이어에게도 돌고 있는지만 알린다. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("spin_ticks", spinTicks);
        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("inventory")) { // 클라이언트로 가는 갱신 태그에는 내용물이 없다
            inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        }
        progress = tag.getInt("progress");
        spinTicks = tag.getInt("spin_ticks");
    }
}
