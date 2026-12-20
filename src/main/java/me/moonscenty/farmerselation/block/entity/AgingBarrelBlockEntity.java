package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.AgingBarrelBlock;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.recipe.WineAgingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 숙성통의 와인과 숙성 상태 (설계 문서 5.5). 숙성 속도는 통의 나무({@link BarrelWood})를 따른다: 게임 시간이 흐른 만큼
 * {@link BarrelWood#aged}틱 익는다 (오크 1배, 자작나무 1.5배, 짙은 참나무 0.75배, 진홍빛은 네더, 뒤틀린은 엔드에서 2배, 수정나무는 1.25배·엔드에서 2.5배). 등급마다 걸리는 시간은 레시피({@link WineAgingRecipe})가 정한다. 떠낸 병에는 그 나무가 기록된다.
 * <ul>
 *   <li>한 품종의 와인을 {@link #MAX_BOTTLES}병까지 담는다. 미숙성 와인이든 이미 익힌 와인이든 품종만 같으면 함께 담긴다.</li>
 *   <li>숙성은 지연 계산한다: 채운 순간의 숙성 틱과 그때의 게임 시간만 저장하고, 볼 때마다
 *       (지금 게임 시간 - 채운 시간)을 더한다. 매 틱 갱신하지 않으므로 틱 처리기가 없다.
 *       게임 시간은 서버가 도는 동안만 흐르고 수면·/time set에 영향받지 않는다. 청크가 언로드돼도 흐른다.</li>
 *   <li>와인을 더 부으면 통 전체가 둘 중 덜 익은 쪽 숙성으로 맞춰진다 (새 술을 섞어 빨리 익히는 일은 없다).</li>
 *   <li>떠낸 병에는 그 순간의 숙성 틱이 담긴다. 일반 등급(3일) 전이면 미숙성 와인, 그 이후는 숙성 와인이다.
 *       부서지면 와인을 숙성 상태 그대로 병째 떨구고, 통은 빈 채로 떨어진다.</li>
 *   <li>호퍼·파이프 ({@link #automation}): 위·옆으로 와인을 붓기만 한다. 언제 떠낼지(숙성 등급)는 사람이 정하므로
 *       와인은 호퍼로 빠지지 않는다. 부은 병의 빈 병은 빈 병 칸에 모였다가 아래로 나온다.</li>
 * </ul>
 */
public class AgingBarrelBlockEntity extends BlockEntity {
    public static final int MAX_BOTTLES = 8;
    /** 호퍼가 부은 와인 병에서 나온 빈 병을 모아 두는 최대 수. */
    public static final int MAX_EMPTY_BOTTLES = 16;

    @Nullable
    private Item grape;
    private int bottles;
    /** 마지막으로 채운 순간의 숙성 틱. */
    private long ageAtFill;
    /** 마지막으로 채운 순간의 게임 시간. */
    private long fillTime;
    /** 호퍼가 부은 병에서 나온 빈 병. 아래로 나온다. */
    private int emptyBottles;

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

    /** 나무의 고향 차원에 놓인 통인지 (진홍빛은 네더, 뒤틀린은 엔드에서 2배로 익는다).
     *  통은 옮길 수 없어 채운 뒤로 줄곧 같은 곳이다. */
    public boolean atHome() {
        return level != null && getWood().isHome(level.dimension());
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
        return bottles == 0 ? 0 : ripen(ageAtFill, getWood().aged(Math.max(0, now() - fillTime), atHome()));
    }

    /**
     * 숙성도 age인 와인이 오크통에서 elapsed틱 더 익은 숙성도. 숙성도는 {@link WineGrade#ticks()} 눈금이고, 한 등급 구간을
     * 지나는 데 그 등급 레시피의 시간이 걸린다. 레시피가 없는 등급에는 이르지 못하고 멈춘다. 전설 뒤로는 눈금만 는다.
     */
    private long ripen(long age, long elapsed) {
        while (true) {
            WineGrade grade = WineGrade.of(age);
            WineGrade next = grade.next();
            if (next == null) {
                return age + elapsed;
            }
            WineAgingRecipe recipe = recipeTo(next);
            if (recipe == null) {
                return age;
            }
            long span = next.ticks() - grade.ticks();
            long needed = ((next.ticks() - age) * recipe.processingTime() + span - 1) / span;
            if (elapsed < needed) {
                return age + elapsed * span / recipe.processingTime();
            }
            elapsed -= needed;
            age = next.ticks();
        }
    }

    @Nullable
    private WineAgingRecipe recipeTo(WineGrade grade) {
        return ModRecipes.first(level, ModRecipes.WINE_AGING.get(), r -> r.grade() == grade);
    }

    /** 다음에 될 등급. 전설이거나, 비었거나, 다음 등급의 레시피가 없으면 null. */
    @Nullable
    public WineGrade nextGrade() {
        WineGrade next = getGrade().next();
        return bottles == 0 || next == null || recipeTo(next) == null ? null : next;
    }

    public WineGrade getGrade() {
        return WineGrade.of(getAge());
    }

    /** 다음 등급까지 남은 게임 시간 틱 (통의 숙성 속도와 레시피를 반영). {@link #nextGrade}가 없으면 0. */
    public long ticksToNextGrade() {
        WineGrade next = nextGrade();
        if (next == null) {
            return 0;
        }
        long span = next.ticks() - getGrade().ticks();
        long needed = ((next.ticks() - getAge()) * recipeTo(next).processingTime() + span - 1) / span;
        return getWood().gameTicksFor(needed, atHome());
    }

    public int getBottles() {
        return bottles;
    }

    @Nullable
    public Item getGrape() {
        return grape;
    }

    /** 부서질 때 떨굴 와인 (숙성 상태 그대로)과 빈 병 칸의 병. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY, bottleNow(bottles), new ItemStack(Items.GLASS_BOTTLE, emptyBottles));
    }

    public int getEmptyBottles() {
        return emptyBottles;
    }

    /** 호퍼·파이프가 보는 칸: 0 와인(붓기만), 1 빈 병(꺼내기만). 면 규칙은 {@link AutomationItemHandler}를 따른다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(new Automation(), side, slot -> slot == 0, slot -> slot == 1);
    }

    private final class Automation implements IItemHandler {
        @Override
        public int getSlots() {
            return 2;
        }

        /**
         * 붓는 자리(0)는 늘 비어 보인다: 통 안 와인은 숙성 틱·나무가 붙어 붓는 병과 다른 아이템이라,
         * 호퍼가 "칸에 다른 것이 있다"며 더 붓지 않는다. 부을 수 있는지는 {@link #isItemValid}가 정한다.
         */
        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 1 ? new ItemStack(Items.GLASS_BOTTLE, emptyBottles) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                pour(stack);
                emptyBottles++;
                setChanged();
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 1 || amount <= 0 || emptyBottles <= 0) {
                return ItemStack.EMPTY;
            }
            int taken = Math.min(amount, emptyBottles);
            if (!simulate) {
                emptyBottles -= taken;
                setChanged();
            }
            return new ItemStack(Items.GLASS_BOTTLE, taken);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? MAX_BOTTLES : MAX_EMPTY_BOTTLES;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && emptyBottles < MAX_EMPTY_BOTTLES && canPour(stack);
        }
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
        tag.putInt("empty_bottles", emptyBottles);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        bottles = tag.getInt("bottles");
        grape = bottles > 0 ? SavedItem.read(tag, "grape") : null;
        if (grape == null) {
            bottles = 0;
        }
        ageAtFill = tag.getLong("age_at_fill");
        fillTime = tag.getLong("fill_time");
        emptyBottles = tag.getInt("empty_bottles");
    }
}
