package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import me.moonscenty.farmerselation.recipe.CulturingRecipe;
import me.moonscenty.farmerselation.recipe.MachineInput;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 효모 배양통의 씨 효모, 먹이(설탕), 다 자란 효모 (설계 문서 5.3: 효모 생산).
 * <ul>
 *   <li>씨, 먹이, 결과, 걸리는 시간은 레시피({@link CulturingRecipe})가 정한다. 기본은 갈색 버섯이나 효모, 설탕, 효모, 2분.</li>
 *   <li>씨 효모는 하나만 넣으면 배양이 시작되고, 거둬도 남아 계속 쓴다.</li>
 *   <li>설탕 하나가 효모 하나가 된다. 설탕·효모는 각각 {@link #MAX}개까지.</li>
 *   <li>다 자란 효모가 가득 차면 더 자라지 않는다.</li>
 * </ul>
 * 제작대 효모(버섯+설탕+밀 → 2)보다 씨 효모만 있으면 설탕 하나로 하나씩 꾸준히 얻는 쪽이다.
 * 양은 클라이언트에 보내 렌더러가 거품 높이를 그린다.
 */
public class YeastCultivatorBlockEntity extends BlockEntity {
    public static final int MAX = 8;

    private final RecipeManager.CachedCheck<MachineInput, CulturingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.CULTURING.get());
    /** 씨 효모. 거둬도 줄지 않는다. */
    private ItemStack starter = ItemStack.EMPTY;
    private ItemStack sugar = ItemStack.EMPTY;
    private ItemStack yeast = ItemStack.EMPTY;
    private int progress;

    public YeastCultivatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.YEAST_CULTIVATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, YeastCultivatorBlockEntity cultivator) {
        CulturingRecipe recipe = cultivator.growing().orElse(null);
        if (recipe == null) {
            if (cultivator.progress != 0) {
                cultivator.progress = 0;
                cultivator.setChanged();
            }
            return;
        }
        if (++cultivator.progress >= recipe.processingTime()) {
            cultivator.progress = 0;
            cultivator.sugar.shrink(1);
            cultivator.yeast = recipe.result().copyWithCount(cultivator.yeast.getCount() + recipe.result().getCount());
            cultivator.changed();
        } else {
            cultivator.setChanged();
        }
    }

    private Optional<CulturingRecipe> recipe() {
        return level == null || !isSeeded() || sugar.isEmpty() ? Optional.empty()
                : recipeCheck.getRecipeFor(MachineInput.of(starter, sugar), level).map(RecipeHolder::value);
    }

    /** 지금 자라는 중이면 그 레시피: 씨와 먹이가 맞고, 다 자란 것이 들어갈 자리가 있다. */
    private Optional<CulturingRecipe> growing() {
        return recipe().filter(r -> yeast.isEmpty() || ItemStack.isSameItemSameComponents(yeast, r.result())
                && yeast.getCount() + r.result().getCount() <= MAX);
    }

    public boolean isGrowing() {
        return growing().isPresent();
    }

    public boolean canSeed(ItemStack stack) {
        return !isSeeded() && !stack.isEmpty()
                && ModRecipes.first(level, ModRecipes.CULTURING.get(), r -> r.starter().test(stack)) != null;
    }

    public void seed(ItemStack stack) {
        starter = stack.copyWithCount(1);
        changed();
    }

    public boolean canFeed(ItemStack stack) {
        return isSeeded() && level != null && sugar.getCount() < MAX
                && (sugar.isEmpty() || ItemStack.isSameItemSameComponents(sugar, stack))
                && recipeCheck.getRecipeFor(MachineInput.of(starter, stack), level).isPresent();
    }

    /** 먹이를 넣을 수 있는 만큼 넣고 넣은 개수를 돌려준다. {@link #canFeed}가 참일 때만 부른다. */
    public int feed(ItemStack stack) {
        int added = Math.min(stack.getCount(), MAX - sugar.getCount());
        sugar = stack.copyWithCount(sugar.getCount() + added);
        changed();
        return added;
    }

    /** 다 자란 효모를 모두 거둔다. 씨 효모는 남는다. */
    public ItemStack harvest() {
        ItemStack harvested = yeast;
        if (!harvested.isEmpty()) {
            yeast = ItemStack.EMPTY;
            changed();
        }
        return harvested;
    }

    /** 부서질 때 떨굴 것: 다 자란 효모, 씨 효모(배양된 효모 하나), 남은 설탕. */
    public NonNullList<ItemStack> getDrops() {
        CulturingRecipe recipe = isSeeded()
                ? ModRecipes.first(level, ModRecipes.CULTURING.get(), r -> r.starter().test(starter)) : null;
        return NonNullList.of(ItemStack.EMPTY, yeast.copy(),
                recipe == null ? starter.copy() : recipe.result().copyWithCount(1), sugar.copy());
    }

    public boolean isSeeded() {
        return !starter.isEmpty();
    }

    public int getSugar() {
        return sugar.getCount();
    }

    public int getYeast() {
        return yeast.getCount();
    }

    public ItemStack getSugarStack() {
        return sugar;
    }

    public ItemStack getYeastStack() {
        return yeast;
    }

    /** 다음 효모까지의 진행률 (0~1). */
    public float getProgressRatio() {
        return recipe().map(r -> Math.min(1.0F, progress / (float) r.processingTime())).orElse(0.0F);
    }

    public int getProgress() {
        return progress;
    }

    /** 렌더러용 거품 높이 (0~1): 다 자란 효모와 설탕(먹이)이 많을수록 부푼다. */
    public float getFoam() {
        return Math.min(1.0F, (getYeast() + getSugar() * 0.5F) / MAX);
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static void save(CompoundTag tag, HolderLookup.Provider registries, String key, ItemStack stack) {
        if (!stack.isEmpty()) {
            tag.put(key, stack.save(registries));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        save(tag, registries, "starter", starter);
        save(tag, registries, "feed", sugar);
        save(tag, registries, "product", yeast);
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("seeded")) { // 레시피 타입이 되기 전에 저장한 배양통
            starter = tag.getBoolean("seeded") ? new ItemStack(ModItems.YEAST.get()) : ItemStack.EMPTY;
            sugar = new ItemStack(Items.SUGAR, tag.getInt("sugar"));
            yeast = new ItemStack(ModItems.YEAST.get(), tag.getInt("yeast"));
        } else {
            starter = ItemStack.parseOptional(registries, tag.getCompound("starter"));
            sugar = ItemStack.parseOptional(registries, tag.getCompound("feed"));
            yeast = ItemStack.parseOptional(registries, tag.getCompound("product"));
        }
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
