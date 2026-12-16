package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.AgingBarrelBlock;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 숙성통의 와인과 숙성 상태 (설계 문서 5.5). 숙성 속도는 통의 나무({@link BarrelWood})를 따른다: 게임 시간이 흐른 만큼
 * {@link BarrelWood#aged}틱 익는다 (오크 1배, 자작나무 1.5배, 짙은 참나무 0.75배, 진홍빛은 네더에서 2배). 떠낸 병에는 그 나무가 기록된다.
 * <ul>
 *   <li>한 품종의 와인을 {@link #MAX_BOTTLES}병까지 담는다. 미숙성 와인이든 이미 익힌 와인이든 품종만 같으면 함께 담긴다.</li>
 *   <li>숙성은 지연 계산한다: 채운 순간의 숙성 틱과 그때의 게임 시간만 저장하고, 볼 때마다
 *       (지금 게임 시간 - 채운 시간)을 더한다. 매 틱 갱신하지 않으므로 틱 처리기가 없다.
 *       게임 시간은 서버가 도는 동안만 흐르고 수면·/time set에 영향받지 않는다. 청크가 언로드돼도 흐른다.</li>
 *   <li>와인을 더 부으면 통 전체가 둘 중 덜 익은 쪽 숙성으로 맞춰진다 (새 술을 섞어 빨리 익히는 일은 없다).</li>
 *   <li>떠낸 병에는 그 순간의 숙성 틱이 담긴다. 일반 등급(3일) 전이면 미숙성 와인, 그 이후는 숙성 와인이다.
 *       부서지면 와인을 숙성 상태 그대로 병째 떨구고, 통은 빈 채로 떨어진다.</li>
 * </ul>
 */
public class AgingBarrelBlockEntity extends BlockEntity {
    public static final int MAX_BOTTLES = 8;

    @Nullable
    private Item grape;
    private int bottles;
    /** 마지막으로 채운 순간의 숙성 틱. */
    private long ageAtFill;
    /** 마지막으로 채운 순간의 게임 시간. */
    private long fillTime;

    public AgingBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AGING_BARREL.get(), pos, state);
    }

    /** 숙성통에 넣을 수 있는 와인인지 (품종이 있는 미숙성·숙성 와인). */
    public static boolean isWine(ItemStack stack) {
        return (stack.is(ModItems.YOUNG_WINE.get()) || stack.is(ModItems.AGED_WINE.get()))
                && stack.has(ModDataComponents.GRAPE.get());
    }

    public boolean canPour(ItemStack stack) {
        if (!isWine(stack) || bottles >= MAX_BOTTLES) {
            return false;
        }
        return bottles == 0 || stack.get(ModDataComponents.GRAPE.get()) == grape;
    }

    /** 한 병을 붓는다. {@link #canPour}가 참일 때만 부른다. */
    public void pour(ItemStack stack) {
        long incoming = stack.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L);
        if (bottles == 0) {
            grape = stack.get(ModDataComponents.GRAPE.get());
            ageAtFill = incoming;
        } else {
            ageAtFill = Math.min(getAge(), incoming);
        }
        fillTime = now();
        bottles++;
        setChanged();
    }

    /** 한 병을 떠낸다 (지금 숙성 상태 그대로). 비어 있으면 빈 스택. */
    public ItemStack takeBottle() {
        if (bottles == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack bottle = bottleNow(1);
        bottles--;
        if (bottles == 0) {
            grape = null;
            ageAtFill = 0;
            fillTime = 0;
        }
        setChanged();
        return bottle;
    }

    /** 이 통의 나무. 블록에서 읽는다. */
    public BarrelWood getWood() {
        return getBlockState().getBlock() instanceof AgingBarrelBlock barrel ? barrel.wood() : BarrelWood.OAK;
    }

    /** 네더에 놓인 통인지 (진홍빛 숙성통은 네더에서 2배로 익는다). 통은 옮길 수 없어 채운 뒤로 줄곧 같은 곳이다. */
    public boolean inNether() {
        return level != null && level.dimension() == Level.NETHER;
    }

    /** 지금 떠내면 나올 와인 count병. 비어 있으면 빈 스택. */
    public ItemStack bottleNow(int count) {
        if (bottles == 0 || grape == null) {
            return ItemStack.EMPTY;
        }
        long age = getAge();
        Item wine = WineGrade.of(age) == WineGrade.YOUNG ? ModItems.YOUNG_WINE.get() : ModItems.AGED_WINE.get();
        ItemStack stack = new ItemStack(wine, count);
        stack.set(ModDataComponents.GRAPE.get(), grape);
        stack.set(ModDataComponents.WINE_AGE.get(), age);
        stack.set(ModDataComponents.BARREL_WOOD.get(), getWood());
        return stack;
    }

    private long now() {
        return level == null ? 0 : level.getGameTime();
    }

    /** 지금의 누적 숙성 틱. 비어 있으면 0. */
    public long getAge() {
        return bottles == 0 ? 0 : ageAtFill + getWood().aged(Math.max(0, now() - fillTime), inNether());
    }

    public WineGrade getGrade() {
        return WineGrade.of(getAge());
    }

    /** 다음 등급까지 남은 게임 시간 틱 (통의 숙성 속도를 반영). 전설이거나 비어 있으면 0. */
    public long ticksToNextGrade() {
        WineGrade next = getGrade().next();
        return bottles == 0 || next == null ? 0 : getWood().gameTicksFor(next.ticks() - getAge(), inNether());
    }

    public int getBottles() {
        return bottles;
    }

    @Nullable
    public Item getGrape() {
        return grape;
    }

    /** 부서질 때 떨굴 와인 (숙성 상태 그대로). */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, bottleNow(bottles));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (grape != null && bottles > 0) {
            tag.putString("grape", BuiltInRegistries.ITEM.getKey(grape).toString());
            tag.putInt("bottles", bottles);
            tag.putLong("age_at_fill", ageAtFill);
            tag.putLong("fill_time", fillTime);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bottles = tag.getInt("bottles");
        grape = bottles > 0 && tag.contains("grape")
                ? BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("grape"))) : null;
        if (grape == null) {
            bottles = 0;
        }
        ageAtFill = tag.getLong("age_at_fill");
        fillTime = tag.getLong("fill_time");
    }
}
