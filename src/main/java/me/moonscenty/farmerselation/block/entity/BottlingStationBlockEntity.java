package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 병입기의 병, 담긴 와인, 코르크 (설계 문서 5.4).
 * <ul>
 *   <li>고리에는 병 하나가 선다: 빈 와인병, 또는 다 막은 병입 와인.</li>
 *   <li>빈 와인병에 같은 품종 숙성 와인을 {@link #SERVINGS}병 부으면 가득 찬다. 숙성은 둘 중 덜 익은 쪽을 따른다.</li>
 *   <li>가득 찬 병을 레버로 누르면 코르크 하나를 써서 병입 와인이 된다. 이때 숙성 틱이 그대로 고정된다.</li>
 *   <li>코르크는 {@link #MAX_CORKS}개까지 쌓아 둔다.</li>
 * </ul>
 * 병과 와인 양은 클라이언트에 보내 렌더러가 고리 안에 병을 그린다. 레버를 누르면 블록 이벤트로 누름대 움직임을 알린다.
 */
public class BottlingStationBlockEntity extends BlockEntity {
    public static final int SERVINGS = 2;
    public static final int MAX_CORKS = 16;
    /** 누름대가 내려갔다 올라오는 틱 수. */
    public static final int PRESS_TICKS = 10;
    private static final int EVENT_PRESS = 1;

    /** 고리에 선 병: 빈 와인병, 병입 와인, 또는 비어 있음. */
    private ItemStack bottle = ItemStack.EMPTY;
    @Nullable
    private Item grape;
    private int servings;
    private long wineAge;
    /** 부은 와인을 익힌 숙성통 나무. 다른 나무의 와인은 섞지 않는다. */
    private BarrelWood wood = BarrelWood.OAK;
    private int corks;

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
        return bottle.is(ModItems.EMPTY_WINE_BOTTLE.get());
    }

    public boolean hasFinishedBottle() {
        return bottle.is(ModItems.BOTTLED_WINE.get());
    }

    public boolean canPlaceBottle(ItemStack stack) {
        return bottle.isEmpty() && stack.is(ModItems.EMPTY_WINE_BOTTLE.get());
    }

    public void placeBottle() {
        bottle = new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get());
        changed();
    }

    /** 병입할 수 있는 와인인지: 품종이 있는 숙성 와인 (설계 문서 5.4의 숙성 와인 → 병입기). */
    public static boolean isAgedWine(ItemStack stack) {
        return stack.is(ModItems.AGED_WINE.get()) && stack.has(ModDataComponents.GRAPE.get());
    }

    public boolean canPour(ItemStack stack) {
        return hasEmptyBottle() && isAgedWine(stack) && servings < SERVINGS
                && (servings == 0 || stack.get(ModDataComponents.GRAPE.get()) == grape
                        && AgedWineItem.wood(stack) == wood);
    }

    /** 와인 한 병을 붓는다. {@link #canPour}가 참일 때만 부른다. */
    public void pour(ItemStack stack) {
        long age = stack.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L);
        wineAge = servings == 0 ? age : Math.min(wineAge, age);
        grape = stack.get(ModDataComponents.GRAPE.get());
        wood = AgedWineItem.wood(stack);
        servings++;
        changed();
    }

    public boolean canAddCork(ItemStack stack) {
        return stack.is(ModItems.CORK.get()) && corks < MAX_CORKS;
    }

    /** 코르크를 넣을 수 있는 만큼 넣고 넣은 개수를 돌려준다. */
    public int addCorks(int count) {
        int added = Math.min(count, MAX_CORKS - corks);
        corks += added;
        changed();
        return added;
    }

    /** 가득 차 있고 코르크가 있어 막을 수 있는지. */
    public boolean canCork() {
        return hasEmptyBottle() && servings >= SERVINGS && corks > 0;
    }

    /** 레버를 눌러 코르크로 막는다. {@link #canCork}가 참일 때만 부른다. */
    public void cork() {
        ItemStack wine = new ItemStack(ModItems.BOTTLED_WINE.get());
        wine.set(ModDataComponents.GRAPE.get(), grape);
        wine.set(ModDataComponents.WINE_AGE.get(), wineAge);
        wine.set(ModDataComponents.BARREL_WOOD.get(), wood);
        bottle = wine;
        corks--;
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
        changed();
        return taken;
    }

    private void clearWine() {
        grape = null;
        servings = 0;
        wineAge = 0;
        wood = BarrelWood.OAK;
    }

    /** 담긴 와인을 숙성 와인 병으로 돌려준 모양 (부서질 때 떨군다). */
    private ItemStack pouredWine() {
        if (servings == 0 || grape == null) {
            return ItemStack.EMPTY;
        }
        ItemStack wine = new ItemStack(ModItems.AGED_WINE.get(), servings);
        wine.set(ModDataComponents.GRAPE.get(), grape);
        wine.set(ModDataComponents.WINE_AGE.get(), wineAge);
        wine.set(ModDataComponents.BARREL_WOOD.get(), wood);
        return wine;
    }

    /** 부서질 때 떨굴 것: 병, 부어 둔 와인(숙성 와인 병으로), 코르크. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, bottle.copy(), pouredWine(),
                corks > 0 ? new ItemStack(ModItems.CORK.get(), corks) : ItemStack.EMPTY);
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
        return corks;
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
        }
        if (servings > 0 && grape != null) {
            tag.putString("grape", BuiltInRegistries.ITEM.getKey(grape).toString());
            tag.putInt("servings", servings);
            tag.putLong("wine_age", wineAge);
            tag.putString("wood", wood.getSerializedName());
        }
        tag.putInt("corks", corks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bottle = ItemStack.parseOptional(registries, tag.getCompound("bottle"));
        servings = tag.getInt("servings");
        grape = servings > 0 && tag.contains("grape")
                ? BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("grape"))) : null;
        if (grape == null) {
            servings = 0;
        }
        wineAge = tag.getLong("wine_age");
        wood = BarrelWood.CODEC.byName(tag.getString("wood"), BarrelWood.OAK);
        corks = tag.getInt("corks");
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
