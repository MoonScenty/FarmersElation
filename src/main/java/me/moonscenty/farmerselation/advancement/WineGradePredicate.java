package me.moonscenty.farmerselation.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.world.item.ItemStack;

/**
 * 발전과제 아이템 조건 {@code farmerselation:wine_grade}: 숙성일(wine_age)이 이 등급 이상인 와인 (설계 문서 12.4).
 * 숙성일이 없는 아이템은 맞지 않는다. 바닐라 data component 조건은 값이 꼭 같아야 해서, 등급 이상을 재려고 따로 둔다.
 */
public record WineGradePredicate(WineGrade min) implements ItemSubPredicate {
    /** 등급 이름은 소문자 (young, common, aged, fine, vintage, legendary). */
    private static final Codec<WineGrade> GRADE = Codec.STRING.comapFlatMap(name -> {
        for (WineGrade grade : WineGrade.values()) {
            if (grade.name().toLowerCase(java.util.Locale.ROOT).equals(name)) {
                return com.mojang.serialization.DataResult.success(grade);
            }
        }
        return com.mojang.serialization.DataResult.error(() -> "와인 등급이 아님: " + name);
    }, grade -> grade.name().toLowerCase(java.util.Locale.ROOT));
    public static final Codec<WineGradePredicate> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GRADE.fieldOf("min").forGetter(WineGradePredicate::min)).apply(instance, WineGradePredicate::new));

    @Override
    public boolean matches(ItemStack stack) {
        Long age = stack.get(ModDataComponents.WINE_AGE.get());
        return age != null && WineGrade.of(age).ordinal() >= min.ordinal();
    }
}
