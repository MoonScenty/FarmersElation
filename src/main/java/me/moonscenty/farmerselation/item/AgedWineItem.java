package me.moonscenty.farmerselation.item;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 숙성 와인: 숙성통에서 일반 등급 이상 익힌 와인. 품종({@link ModDataComponents#GRAPE})과
 * 누적 숙성 틱({@link ModDataComponents#WINE_AGE})을 갖고, 등급은 숙성 틱에서 정해진다 ({@link WineGrade}).
 * 마시면 등급만큼 재생 효과가 길어지고(등급 × 10초), 빈티지부터는 흡수도 준다. 효과에는 상한이 있다 (설계 문서 5.5).
 * 병입 와인은 유리병 두 병 분량이라 효과 시간이 두 배다 ({@code servings}). 와인잔에 한 잔 따른 병은
 * 남은 양만큼만 효과가 난다 ({@link ModDataComponents#SERVINGS}). 냉각통에서 식힌 와인({@link ModDataComponents#CHILLED})은
 * 잔마다 화염 저항 30초가 더 붙는다. 자작나무 숙성통에서 익힌 와인({@link ModDataComponents#BARREL_WOOD})은 효과 시간이
 * 3/4, 짙은 참나무는 1.25배다. 진홍빛 숙성통 와인은 잔마다 힘, 뒤틀린 숙성통 와인은 느린 낙하 30초가 붙는다 ({@link BarrelWood}).
 * 품종 효과: 진홍포도는 화염 저항, 영혼포도는 야간 투시, 공허포도는 느린 낙하 1분, 별빛포도는 재생 II.
 * 드래곤 와인(드래곤베리 과즙을 공허 효모로 발효)은 재생 II에 잔마다 힘·흡수 1분.
 */
public class AgedWineItem extends GrapeDrinkItem {
    private static final String GRADE_KEY = "tooltip.farmerselation.wine_grade";
    private static final String AGE_KEY = "tooltip.farmerselation.wine_age";
    private static final String SERVINGS_KEY = "tooltip.farmerselation.wine_servings";
    private static final String CHILLED_KEY = "tooltip.farmerselation.wine_chilled";

    private final int servings;

    public AgedWineItem(Properties properties, Map<Supplier<? extends Item>, Integer> colors, int defaultColor) {
        this(properties, colors, defaultColor, 1);
    }

    /** @param servings 유리병 몇 병 분량인지. 효과 시간이 그만큼 길어진다. */
    public AgedWineItem(Properties properties, Map<Supplier<? extends Item>, Integer> colors, int defaultColor,
                        int servings) {
        super(properties, colors, defaultColor);
        this.servings = servings;
    }

    /** 가득 찼을 때 몇 잔 분량인지. */
    public int maxServings() {
        return servings;
    }

    /** 이 병에 남은 잔 수: 와인잔에 따르고 남은 양({@link ModDataComponents#SERVINGS}), 없으면 가득. */
    public int servings(ItemStack stack) {
        return Math.min(servings, stack.getOrDefault(ModDataComponents.SERVINGS.get(), servings));
    }

    /** 와인 냉각통에서 식힌 와인인지. */
    public static boolean isChilled(ItemStack stack) {
        return stack.has(ModDataComponents.CHILLED.get());
    }

    /** 와인을 익힌 숙성통 나무. 기록이 없으면 오크. */
    public static BarrelWood wood(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.BARREL_WOOD.get(), BarrelWood.OAK);
    }

    /** 다른 그릇에 옮겨 담을 때 이어지는 풍미(숙성통 나무, 차가움)를 from에서 to로 옮긴다. */
    public static void copyFlavor(ItemStack from, ItemStack to) {
        if (from.has(ModDataComponents.BARREL_WOOD.get())) {
            to.set(ModDataComponents.BARREL_WOOD.get(), from.get(ModDataComponents.BARREL_WOOD.get()));
        }
        if (from.has(ModDataComponents.CHILLED.get())) {
            to.set(ModDataComponents.CHILLED.get(), from.get(ModDataComponents.CHILLED.get()));
        }
    }

    public static WineGrade grade(ItemStack stack) {
        return WineGrade.of(stack.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L));
    }

    @Override
    public void affectConsumer(ItemStack stack, Level level, LivingEntity consumer) {
        WineGrade grade = grade(stack);
        int level0 = Math.max(1, grade.level());
        // 잔 수만큼 길어지고, 숙성통 나무의 풍미만큼 줄어든다 (자작나무 3/4).
        int servings = servings(stack) * wood(stack).effectPercent();
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        // 별빛 와인·드래곤 와인 (설계 문서 7.5): 재생이 한 단계 세다 (재생 II).
        boolean strongRegen = grape == ModItems.STARLIGHT_GRAPE.get() || grape == ModItems.DRAGON_BERRY.get();
        consumer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, level0 * 10 * 20 * servings / 100,
                strongRegen ? 1 : 0));
        if (isChilled(stack)) {
            // 차가운 와인: 열기를 식혀 잔마다 화염 저항 30초.
            consumer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 30 * 20 * servings / 100));
        }
        if (wood(stack) == BarrelWood.CRIMSON) {
            // 진홍빛 숙성 (네더 특산 와인): 잔마다 힘 30초.
            consumer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 30 * 20 * servings / 100));
        } else if (wood(stack) == BarrelWood.WARPED) {
            // 뒤틀린 숙성 (특수 숙성): 잔마다 느린 낙하 30초.
            consumer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30 * 20 * servings / 100));
        } else if (wood(stack) == BarrelWood.CRYSTAL) {
            // 수정나무 숙성 (엔드 특산 와인): 단단한 수정의 풍미, 잔마다 저항 30초.
            consumer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30 * 20 * servings / 100));
        }
        if (grape == ModItems.CRIMSON_GRAPE.get()) {
            // 진홍빛 와인 (설계 문서 6.5): 진홍포도 와인은 잔마다 화염 저항 1분.
            consumer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60 * 20 * servings / 100));
        } else if (grape == ModItems.SOUL_GRAPE.get()) {
            // 영혼 와인 (설계 문서 6.5): 영혼포도 와인은 잔마다 야간 투시 1분.
            consumer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 60 * 20 * servings / 100));
        } else if (grape == ModItems.DRAGON_BERRY.get()) {
            // 드래곤 와인 (설계 문서 7.5, 고급 복합 효과): 드래곤베리 과즙 와인은 잔마다 힘·흡수 1분.
            consumer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60 * 20 * servings / 100));
            consumer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 60 * 20 * servings / 100));
        } else if (grape == ModItems.VOID_GRAPE.get()) {
            // 공허 와인 (설계 문서 7.5): 공허포도 와인은 잔마다 느린 낙하 1분.
            consumer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60 * 20 * servings / 100));
        }
        if (grade.level() >= WineGrade.VINTAGE.level()) {
            consumer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 60 * 20 * servings / 100,
                    grade == WineGrade.LEGENDARY ? 1 : 0));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (isChilled(stack)) {
            tooltip.add(Component.translatable(CHILLED_KEY).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable(GRADE_KEY, grade(stack).displayName()).withStyle(ChatFormatting.GRAY));
        if (wood(stack) != BarrelWood.OAK) {
            tooltip.add(wood(stack).flavor());
        }
        long days = stack.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L) / WineGrade.TICKS_PER_DAY;
        tooltip.add(Component.translatable(AGE_KEY, days).withStyle(ChatFormatting.DARK_GRAY));
        if (servings(stack) < servings) {
            tooltip.add(Component.translatable(SERVINGS_KEY, servings(stack), servings).withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
