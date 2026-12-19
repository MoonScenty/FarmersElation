package me.moonscenty.farmerselation.block.entity;

import net.neoforged.neoforge.items.IItemHandler;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import java.util.Optional;

import me.moonscenty.farmerselation.recipe.GrindingRecipe;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 절구 그릇 안의 재료와 빻기 진행 상태.
 * <ul>
 *   <li>재료 칸 하나에 빻을 것을 넣는다.</li>
 *   <li>빈손 우클릭 한 번이 공이질 한 번이다. 레시피의 pounds번 빻으면 재료를 소비하고 결과를 결과 칸에 둔다.</li>
 *   <li>재료를 빼면 진행도가 처음으로 돌아간다. 결과 칸에 자리가 없으면 빻지 않는다.</li>
 * </ul>
 * 그릇 안에 재료를 그리려고 내용물 전체를 클라이언트에 보낸다.
 */
public class MortarBlockEntity extends BlockEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    /** 공이질 한 번의 움직임 길이 (틱). 우클릭을 누르고 있으면 4틱마다 빻으므로 그때쯤 공이가 바닥에 닿아 있게 한다. */
    public static final int STRIKE_TICKS = 5;

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && isGrindable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT && getStackInSlot(INPUT).isEmpty()) {
                progress = 0;
            }
            changed();
        }
    };
    private final RecipeManager.CachedCheck<SingleRecipeInput, GrindingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.GRINDING.get());

    private int progress;
    /** 지금까지 빻은 횟수 전체. 클라이언트가 바뀐 것을 보고 공이를 한 번 움직인다. 아직 받지 못했으면 -1. */
    private int strikes = -1;
    /** 클라이언트 전용: 마지막으로 빻은 게임 시각 (렌더러 애니메이션). */
    private long strikeStart = Long.MIN_VALUE;

    public MortarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MORTAR.get(), pos, state);
    }

    /** 어떤 빻기 레시피의 재료인지 (개수 무관). */
    public boolean isGrindable(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        return level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get()).stream()
                .anyMatch(recipe -> recipe.value().accepts(stack));
    }

    /** 재료 칸에 넣고 남은 것을 돌려준다. */
    public ItemStack insert(ItemStack stack) {
        return inventory.insertItem(INPUT, stack, false);
    }

    /** 한 번 빻는다. 맞는 레시피가 없거나(개수 부족 포함) 결과 칸에 자리가 없으면 false. */
    public boolean pound() {
        Optional<RecipeHolder<GrindingRecipe>> recipe = currentRecipe()
                .filter(holder -> outputHasRoomFor(holder.value()));
        if (recipe.isEmpty()) {
            return false;
        }
        progress++;
        strikes = getStrikes() + 1;
        if (level instanceof ServerLevel serverLevel) {
            effects(serverLevel);
        }
        if (progress >= recipe.get().value().pounds()) {
            finish(recipe.get().value());
        }
        changed();
        return true;
    }

    private void finish(GrindingRecipe recipe) {
        ItemStack result = recipe.assemble(new SingleRecipeInput(getInput()), level.registryAccess());
        inventory.getStackInSlot(INPUT).shrink(recipe.ingredient().count());
        ItemStack output = inventory.getStackInSlot(OUTPUT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT, result);
        } else {
            output.grow(result.getCount());
        }
        progress = 0;
        level.playSound(null, worldPosition, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.6F, 1.2F);
    }

    /** 그릇 안에서 재료 부스러기가 튀고 돌 부딪는 소리가 난다. */
    private void effects(ServerLevel level) {
        ItemStack shown = getInput();
        if (!shown.isEmpty()) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, shown),
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.35, worldPosition.getZ() + 0.5,
                    4, 0.1, 0.02, 0.1, 0.04);
        }
        level.playSound(null, worldPosition, SoundEvents.STONE_HIT, SoundSource.BLOCKS,
                0.7F, 0.9F + level.random.nextFloat() * 0.3F);
    }

    private Optional<RecipeHolder<GrindingRecipe>> currentRecipe() {
        if (level == null || getInput().isEmpty()) {
            return Optional.empty();
        }
        return recipeCheck.getRecipeFor(new SingleRecipeInput(getInput()), level);
    }

    private boolean outputHasRoomFor(GrindingRecipe recipe) {
        ItemStack output = getOutput();
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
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

    /** 호퍼·파이프가 보는 칸 ({@link AutomationItemHandler}): 위·옆으로 빻을 재료를 넣고, 아래로 빻은 것을 꺼낸다. 빻는 건 사람이 한다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    public ItemStack getOutput() {
        return inventory.getStackInSlot(OUTPUT);
    }

    public int getProgress() {
        return progress;
    }

    public int getStrikes() {
        return Math.max(0, strikes);
    }

    /** 렌더러: 공이질이 얼마나 나아갔는지 (0~1). 움직이지 않으면 0. */
    public float getStrike(float partialTick) {
        if (level == null || strikeStart == Long.MIN_VALUE) {
            return 0.0F;
        }
        float t = (level.getGameTime() - strikeStart + partialTick) / STRIKE_TICKS;
        return t < 0.0F || t > 1.0F ? 0.0F : t;
    }

    /** 지금 재료로 맞는 레시피의 빻는 횟수. 맞는 레시피가 없으면 0. */
    public int getRequiredPounds() {
        return currentRecipe().map(recipe -> recipe.value().pounds()).orElse(0);
    }

    /** 지금 빻는 레시피 기준 진행률 (0~1). 빻을 것이 없으면 0. */
    public float getProgressRatio() {
        return currentRecipe()
                .map(recipe -> Math.min(1.0F, progress / (float) recipe.value().pounds()))
                .orElse(0.0F);
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, getInput().copy(), getOutput().copy());
    }

    /** 저장하고, 그릇 안 모습이 바뀌었으니 클라이언트에도 보낸다. */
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
        tag.putInt("strikes", getStrikes());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        int oldStrikes = strikes;
        strikes = tag.getInt("strikes");
        // 청크를 처음 받을 때(-1)는 움직이지 않는다.
        if (level != null && level.isClientSide && oldStrikes >= 0 && strikes != oldStrikes) {
            strikeStart = level.getGameTime();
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
