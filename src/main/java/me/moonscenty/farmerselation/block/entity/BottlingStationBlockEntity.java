package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.recipe.BottlingRecipe;
import me.moonscenty.farmerselation.recipe.MachineInput;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 병입기의 병, 담긴 와인, 코르크 (설계 문서 5.4).
 * <ul>
 *   <li>고리에는 병 하나가 선다: 빈 와인병, 또는 다 막은 병입 와인. 들어가는 재료와 결과는 레시피({@link BottlingRecipe})가 정한다.</li>
 *   <li>빈 와인병에 같은 품종 숙성 와인을 레시피의 병 수(기본 두 병)만큼 부으면 가득 찬다. 숙성은 둘 중 덜 익은 쪽을 따른다.</li>
 *   <li>가득 찬 병을 레버로 누르면 코르크 하나를 써서 병입 와인이 된다. 이때 숙성 틱이 그대로 고정된다.</li>
 *   <li>코르크는 {@link #MAX_CORKS}개까지 쌓아 둔다.</li>
 * </ul>
 * 병과 와인 양은 클라이언트에 보내 렌더러가 고리 안에 병을 그린다. 레버를 누르면 블록 이벤트로 누름대 움직임을 알린다.
 */
public class BottlingStationBlockEntity extends BlockEntity {
    public static final int MAX_CORKS = 16;
    /** 누름대가 내려갔다 올라오는 틱 수. */
    public static final int PRESS_TICKS = 10;
    private static final int EVENT_PRESS = 1;

    /** 고리에 선 병: 빈 와인병, 병입 와인, 또는 비어 있음. */
    private ItemStack bottle = ItemStack.EMPTY;
    /** 고리의 병이 코르크로 막은 완성품인지. */
    private boolean corked;
    private final RecipeManager.CachedCheck<MachineInput, BottlingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.BOTTLING.get());
    /** 부은 와인 (한 병 모양). 병 수는 servings에 있다. */
    private ItemStack wine = ItemStack.EMPTY;
    @Nullable
    private Item grape;
    private int servings;
    private long wineAge;
    /** 부은 와인을 익힌 숙성통 나무. 다른 나무의 와인은 섞지 않는다. */
    private BarrelWood wood = BarrelWood.OAK;
    private ItemStack corks = ItemStack.EMPTY;

    private int pressTicks;
    private int previousPressTicks;

    public BottlingStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOTTLING_STATION.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, BottlingStationBlockEntity station) {
        station.previousPressTicks = station.pressTicks;
        if (station.pressTicks > 0) {
            station.pressTicks--;
        }
    }

    public boolean hasEmptyBottle() {
        return !bottle.isEmpty() && !corked;
    }

    public boolean hasFinishedBottle() {
        return corked;
    }

    public boolean canPlaceBottle(ItemStack stack) {
        return bottle.isEmpty() && isBottle(stack);
    }

    public void placeBottle(ItemStack stack) {
        bottle = stack.copyWithCount(1);
        corked = false;
        changed();
    }

    private Optional<BottlingRecipe> recipe(ItemStack bottle, ItemStack wine, ItemStack cork) {
        return level == null ? Optional.empty()
                : recipeCheck.getRecipeFor(MachineInput.of(bottle, wine, cork), level).map(RecipeHolder::value);
    }

    /** 지금 고리의 병과 부은 와인에 맞는 레시피. */
    private Optional<BottlingRecipe> recipe() {
        return recipe(hasEmptyBottle() ? bottle : ItemStack.EMPTY, wine, corks);
    }

    /** 병 하나를 채우는 와인 병 수. */
    public int getRequiredServings() {
        BottlingRecipe recipe = recipe().orElseGet(() -> ModRecipes.first(level, ModRecipes.BOTTLING.get(), r -> true));
        return recipe == null ? BottlingRecipe.DEFAULT_SERVINGS : recipe.servings();
    }

    private boolean isBottle(ItemStack stack) {
        return !stack.isEmpty() && recipe(stack, ItemStack.EMPTY, ItemStack.EMPTY).isPresent();
    }

    private boolean isCork(ItemStack stack) {
        return !stack.isEmpty() && recipe(ItemStack.EMPTY, ItemStack.EMPTY, stack).isPresent();
    }

    /** 병입할 수 있는 와인인지: 레시피가 있고 품종이 있는 와인 (설계 문서 5.4의 숙성 와인 → 병입기). */
    private boolean isWine(ItemStack stack) {
        return stack.has(ModDataComponents.GRAPE.get()) && recipe(ItemStack.EMPTY, stack, ItemStack.EMPTY).isPresent();
    }

    /** 어느 자리에든 들어가는 병입 재료인지. */
    public boolean isIngredient(ItemStack stack) {
        return isBottle(stack) || isCork(stack) || isWine(stack);
    }

    public boolean canPour(ItemStack stack) {
        return hasEmptyBottle() && isWine(stack) && servings < getRequiredServings()
                && recipe(bottle, stack, ItemStack.EMPTY).isPresent()
                && (servings == 0 || stack.is(wine.getItem()) && stack.get(ModDataComponents.GRAPE.get()) == grape
                        && AgedWineItem.wood(stack) == wood);
    }

    /** 와인 한 병을 붓는다. {@link #canPour}가 참일 때만 부른다. */
    public void pour(ItemStack stack) {
        long age = stack.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L);
        wineAge = servings == 0 ? age : Math.min(wineAge, age);
        grape = stack.get(ModDataComponents.GRAPE.get());
        wood = AgedWineItem.wood(stack);
        wine = stack.copyWithCount(1);
        servings++;
        changed();
    }

    public boolean canAddCork(ItemStack stack) {
        return corks.getCount() < MAX_CORKS && isCork(stack)
                && (corks.isEmpty() || ItemStack.isSameItemSameComponents(corks, stack));
    }

    /** 코르크를 넣을 수 있는 만큼 넣고 넣은 개수를 돌려준다. */
    public int addCorks(ItemStack stack) {
        int added = Math.min(stack.getCount(), MAX_CORKS - corks.getCount());
        corks = stack.copyWithCount(corks.getCount() + added);
        changed();
        return added;
    }

    /** 가득 차 있고 코르크가 있어 막을 수 있는지. */
    public boolean canCork() {
        return hasEmptyBottle() && servings > 0 && !corks.isEmpty()
                && recipe().filter(r -> servings >= r.servings()).isPresent();
    }

    /** 레버를 눌러 코르크로 막는다. {@link #canCork}가 참일 때만 부른다. */
    public void cork() {
        BottlingRecipe recipe = recipe().orElseThrow();
        bottle = recipe.assemble(MachineInput.of(bottle, pouredWine(), corks), level.registryAccess());
        corked = true;
        corks.shrink(1);
        clearWine();
        press();
        changed();
    }

    /** 누름대만 내렸다 올린다 (막을 것이 없을 때 빈손으로 눌러도 움직인다). */
    public void press() {
        pressTicks = PRESS_TICKS;
        if (level != null && !level.isClientSide) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_PRESS, PRESS_TICKS);
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == EVENT_PRESS) {
            pressTicks = param;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    /** 고리의 병을 꺼낸다: 병입 와인이거나, 아직 붓지 않은 빈 와인병. 와인이 든 채로는 꺼내지 않는다. */
    public ItemStack takeBottle() {
        if (bottle.isEmpty() || (hasEmptyBottle() && servings > 0)) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = bottle;
        bottle = ItemStack.EMPTY;
        corked = false;
        changed();
        return taken;
    }

    private void clearWine() {
        wine = ItemStack.EMPTY;
        grape = null;
        servings = 0;
        wineAge = 0;
        wood = BarrelWood.OAK;
    }

    /** 담긴 와인을 부은 병으로 돌려준 모양 (부서질 때 떨군다). 없으면 빈 스택. */
    public ItemStack pouredWine() {
        if (servings == 0 || grape == null) {
            return ItemStack.EMPTY;
        }
        ItemStack poured = wine.copyWithCount(servings);
        poured.set(ModDataComponents.GRAPE.get(), grape);
        poured.set(ModDataComponents.WINE_AGE.get(), wineAge);
        poured.set(ModDataComponents.BARREL_WOOD.get(), wood);
        return poured;
    }

    /** 부서질 때 떨굴 것: 병, 부어 둔 와인(숙성 와인 병으로), 코르크. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, bottle.copy(), pouredWine(), corks.copy());
    }

    public ItemStack getBottle() {
        return bottle;
    }

    public int getServings() {
        return servings;
    }

    @Nullable
    public Item getGrape() {
        return grape;
    }

    public long getWineAge() {
        return wineAge;
    }

    public int getCorks() {
        return corks.getCount();
    }

    /** 렌더러용: 누름대가 내려간 정도 (0~1, 가운데에서 가장 깊다). */
    public float getPress(float partialTick) {
        float ticks = previousPressTicks + (pressTicks - previousPressTicks) * partialTick;
        if (ticks <= 0) {
            return 0.0F;
        }
        return (float) Math.sin(Math.PI * (1.0F - ticks / PRESS_TICKS));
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
        if (!bottle.isEmpty()) {
            tag.put("bottle", bottle.save(registries));
            tag.putBoolean("corked", corked);
        }
        if (servings > 0 && grape != null) {
            tag.putString("grape", BuiltInRegistries.ITEM.getKey(grape).toString());
            tag.put("wine", wine.save(registries));
            tag.putInt("servings", servings);
            tag.putLong("wine_age", wineAge);
            tag.putString("wood", wood.getSerializedName());
        }
        if (!corks.isEmpty()) {
            tag.put("cork", corks.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bottle = ItemStack.parseOptional(registries, tag.getCompound("bottle"));
        // "corked", "wine", "cork"가 없으면 레시피 타입이 되기 전에 저장한 병입기다.
        corked = tag.contains("corked") ? tag.getBoolean("corked") : bottle.is(ModItems.BOTTLED_WINE.get());
        servings = tag.getInt("servings");
        grape = servings > 0 ? SavedItem.read(tag, "grape") : null;
        if (grape == null) {
            servings = 0;
        }
        wine = ItemStack.parseOptional(registries, tag.getCompound("wine"));
        if (servings > 0 && wine.isEmpty()) {
            wine = new ItemStack(ModItems.AGED_WINE.get());
        }
        wineAge = tag.getLong("wine_age");
        wood = BarrelWood.CODEC.byName(tag.getString("wood"), BarrelWood.OAK);
        corks = tag.contains("corks") ? new ItemStack(ModItems.CORK.get(), tag.getInt("corks"))
                : ItemStack.parseOptional(registries, tag.getCompound("cork"));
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
