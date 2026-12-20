package me.moonscenty.farmerselation.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 숙성통 와인 숙성의 한 단계 ({@code farmerselation:wine_aging}). 바로 아래 등급에서 이 등급이 되는 데 걸리는 시간을 정한다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:wine_aging",
 *   "grade": "aged",
 *   "processing_time": 96000
 * }
 * }</pre>
 * <ul>
 *   <li>processing_time은 오크 숙성통 기준 틱 수다. 다른 나무는 여기에 속도({@link BarrelWood})를 곱한다.</li>
 *   <li>등급마다 하나씩 쓴다. 어떤 등급의 레시피가 없으면 와인은 그 아래 등급에서 멈춘다.</li>
 *   <li>병에 담긴 숙성도는 등급과 함께 고정이라, 레시피를 바꿔도 이미 떠낸 와인은 그대로다.</li>
 * </ul>
 */
public record WineAgingRecipe(WineGrade grade, int processingTime) implements MachineRecipe<SingleRecipeInput> {
    private static final Codec<WineGrade> GRADE_CODEC = StringRepresentable.fromEnum(WineGrade::values)
            .validate(grade -> grade == WineGrade.YOUNG
                    ? com.mojang.serialization.DataResult.error(() -> "미숙성은 숙성해서 되는 등급이 아니다")
                    : com.mojang.serialization.DataResult.success(grade));

    public static final MapCodec<WineAgingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            GRADE_CODEC.fieldOf("grade").forGetter(WineAgingRecipe::grade),
            ExtraCodecs.POSITIVE_INT.fieldOf("processing_time").forGetter(WineAgingRecipe::processingTime)
    ).apply(instance, WineAgingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WineAgingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(i -> WineGrade.values()[i], WineGrade::ordinal), WineAgingRecipe::grade,
            ByteBufCodecs.VAR_INT, WineAgingRecipe::processingTime,
            WineAgingRecipe::new);

    /** 재료가 바로 아래 등급의 와인인지. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return AgedWineItem.grade(input.item()).next() == grade;
    }

    /** 막 이 등급이 된 숙성 와인 (품종 없음, 화면 표시용). */
    @Override
    public ItemStack result() {
        return wine(grade);
    }

    /** 막 grade가 된 와인. 미숙성이면 미숙성 와인이다. */
    public static ItemStack wine(WineGrade grade) {
        ItemStack wine = new ItemStack(grade == WineGrade.YOUNG ? ModItems.YOUNG_WINE.get() : ModItems.AGED_WINE.get());
        wine.set(ModDataComponents.WINE_AGE.get(), grade.ticks());
        return wine;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.OAK_AGING_BARREL.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.WINE_AGING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.WINE_AGING.get();
    }
}
