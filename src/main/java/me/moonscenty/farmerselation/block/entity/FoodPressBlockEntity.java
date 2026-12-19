package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;
import java.util.Optional;

import me.moonscenty.farmerselation.block.FoodPressBlock;
import me.moonscenty.farmerselation.recipe.PressingInput;
import me.moonscenty.farmerselation.recipe.PressingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 압착기의 통·용기·결과와 압착 진행 상태.
 * <ul>
 *   <li>통(재료 칸)에 짤 것을 넣고, 주둥이 앞(용기 칸)에 받을 용기를 놓는다.</li>
 *   <li>빈손 우클릭 한 번이 손잡이 1/4바퀴다. 레시피의 turns번 돌리면 재료와 용기 하나를 쓰고 결과를 결과 칸에 둔다.</li>
 *   <li>재료를 빼면 진행도가 처음으로 돌아간다. 결과 칸에 자리가 없으면 돌아가지 않는다.</li>
 * </ul>
 * 주둥이 앞 병과 손잡이 각도를 그리려고 내용물 전체를 클라이언트에 보낸다.
 */
public class FoodPressBlockEntity extends BlockEntity {
    public static final int INPUT = 0;
    public static final int CONTAINER = 1;
    public static final int OUTPUT = 2;
    /** 손잡이 한 번에 도는 각도. */
    public static final float DEGREES_PER_TURN = 90.0F;
    /** 화면의 손잡이가 목표 각도를 따라가는 빠르기 (틱당 각도). 1/4바퀴에 3틱쯤. */
    private static final float ANIMATION_SPEED = 30.0F;

    private final ItemStackHandler inventory = new FixedItemHandler(3) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case INPUT -> isPressable(stack);
                case CONTAINER -> isContainer(stack);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT && getStackInSlot(INPUT).isEmpty()) {
                progress = 0;
            }
            changed();
        }
    };
    private final RecipeManager.CachedCheck<PressingInput, PressingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.PRESSING.get());

    private int progress;
    /** 지금까지 손잡이를 돌린 횟수. 화면의 손잡이 각도로만 쓴다. */
    private int handleTurns;
    private float angle;
    private float previousAngle;
    private boolean angleReady;

    public FoodPressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOOD_PRESS.get(), pos, state);
    }

    /** 어떤 압착 레시피의 재료인지 (개수 무관). */
    public boolean isPressable(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.PRESSING.get()).stream()
                .anyMatch(recipe -> recipe.value().acceptsIngredient(stack));
    }

    /** 어떤 압착 레시피가 결과를 받는 용기인지. */
    public boolean isContainer(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.PRESSING.get()).stream()
                .anyMatch(recipe -> recipe.value().acceptsContainer(stack));
    }

    /** 통에 넣고 남은 것을 돌려준다. */
    public ItemStack insertIngredient(ItemStack stack) {
        return inventory.insertItem(INPUT, stack, false);
    }

    /** 주둥이 앞에 놓고 남은 것을 돌려준다. */
    public ItemStack insertContainer(ItemStack stack) {
        return inventory.insertItem(CONTAINER, stack, false);
    }

    /** 손잡이를 한 번 돌린다. 맞는 레시피가 없거나(재료·용기 부족 포함) 결과 칸에 자리가 없으면 false. */
    public boolean turn() {
        Optional<RecipeHolder<PressingRecipe>> recipe = currentRecipe()
                .filter(holder -> outputHasRoomFor(holder.value()));
        if (recipe.isEmpty()) {
            return false;
        }
        progress++;
        handleTurns++;
        if (level instanceof ServerLevel serverLevel) {
            effects(serverLevel);
        }
        if (progress >= recipe.get().value().turns()) {
            finish(recipe.get().value());
        }
        changed();
        return true;
    }

    private void finish(PressingRecipe recipe) {
        ItemStack result = recipe.assemble(input(), level.registryAccess());
        inventory.getStackInSlot(INPUT).shrink(recipe.ingredient().count());
        if (recipe.needsContainer()) {
            inventory.getStackInSlot(CONTAINER).shrink(1);
        }
        ItemStack output = inventory.getStackInSlot(OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        progress = 0;
        level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    /** 나무 틀이 삐걱이고, 주둥이에서 재료 즙(부스러기 입자)이 떨어진다. */
    private void effects(ServerLevel level) {
        level.playSound(null, worldPosition, SoundEvents.WOOD_HIT, SoundSource.BLOCKS,
                0.6F, 0.6F + level.random.nextFloat() * 0.2F);
        level.playSound(null, worldPosition, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.5F, 1.3F);
        ItemStack shown = getInput();
        if (shown.isEmpty()) {
            return;
        }
        Direction front = getBlockState().hasProperty(FoodPressBlock.FACING)
                ? getBlockState().getValue(FoodPressBlock.FACING) : Direction.NORTH;
        double x = worldPosition.getX() + 0.5 + front.getStepX() * 0.47;
        double z = worldPosition.getZ() + 0.5 + front.getStepZ() * 0.47;
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, shown), x, worldPosition.getY() + 0.08, z,
                3, 0.02, 0.0, 0.02, 0.02);
    }

    private PressingInput input() {
        return new PressingInput(getInput(), getContainer());
    }

    private Optional<RecipeHolder<PressingRecipe>> currentRecipe() {
        if (level == null || getInput().isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(input(), level);
    }

    private boolean outputHasRoomFor(PressingRecipe recipe) {
        ItemStack output = getOutput();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    /** 클라이언트: 화면의 손잡이를 돌린 횟수만큼의 각도로 부드럽게 따라가게 한다. */
    public static void clientTick(Level level, BlockPos pos, BlockState state, FoodPressBlockEntity press) {
        float target = press.handleTurns * DEGREES_PER_TURN;
        if (!press.angleReady) {
            // 청크를 처음 불러왔을 때는 따라 돌지 않고 바로 맞춘다.
            press.angle = target;
            press.previousAngle = target;
            press.angleReady = true;
            return;
        }
        press.previousAngle = press.angle;
        press.angle += Math.max(-ANIMATION_SPEED, Math.min(ANIMATION_SPEED, target - press.angle));
    }

    /** 손잡이 각도 (위에서 볼 때 시계 방향, 도). */
    public float getHandleAngle(float partialTick) {
        return previousAngle + (angle - previousAngle) * partialTick;
    }

    public ItemStack takeOutput() {
        return inventory.extractItem(OUTPUT, Integer.MAX_VALUE, false);
    }

    public ItemStack takeContainer() {
        return inventory.extractItem(CONTAINER, Integer.MAX_VALUE, false);
    }

    public ItemStack takeInput() {
        return inventory.extractItem(INPUT, Integer.MAX_VALUE, false);
    }

    public ItemStack getInput() {
        return inventory.getStackInSlot(INPUT);
    }

    public ItemStack getContainer() {
        return inventory.getStackInSlot(CONTAINER);
    }

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 재료와 받을 용기(병 등)를 넣고, 아래로 짠 것을 꺼낸다. 손잡이는 사람이 돌린다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT || slot == CONTAINER, slot -> slot == OUTPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getProgress() {
        return progress;
    }

    /** 지금 재료·용기로 맞는 레시피의 돌리는 횟수. 맞는 레시피가 없으면 0. */
    public int getRequiredTurns() {
        return currentRecipe().map(recipe -> recipe.value().turns()).orElse(0);
    }

    /** 지금 짜는 레시피 기준 진행률 (0~1). 짤 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().turns()))
                .orElse(0.0F);
    }

    /**
     * 통의 재료로 짤 수 있는데 받을 용기만 없는지 (용기가 없거나 다른 용기). Jade 경고에 쓴다.
     * 재료 개수가 모자란 경우는 해당하지 않는다.
     */
    public boolean isMissingContainer() {
        if (level == null || getInput().isEmpty() || currentRecipe().isPresent()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.PRESSING.get()).stream()
                .map(RecipeHolder::value)
                .anyMatch(recipe -> recipe.ingredient().test(getInput()) && recipe.needsContainer()
                        && !recipe.container().test(getContainer()));
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, getInput().copy(), getContainer().copy(), getOutput().copy());
    }

    /** 저장하고, 주둥이 앞 모습과 손잡이가 바뀌었으니 클라이언트에도 보낸다. */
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
        tag.putInt("handle_turns", handleTurns);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        handleTurns = tag.getInt("handle_turns");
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
