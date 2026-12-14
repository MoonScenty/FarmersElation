package me.moonscenty.farmerselation.recipe;

import java.util.List;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * 맷돌 제분 ({@code farmerselation:milling}). 설계 문서 15.3의 형식을 따른다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:milling",
 *   "ingredients": [ { "item": "minecraft:wheat", "count": 2 } ],
 *   "result": { "id": "farmerselation:wheat_flour", "count": 2 },
 *   "processing_time": 100
 * }
 * }</pre>
 * 맷돌의 입력 칸은 하나이므로 ingredients는 정확히 한 개여야 한다.
 * processing_time은 맷돌이 돌아가는 동안 흐르는 틱 수다 (기본 100).
 */
public record MillingRecipe(SizedIngredient ingredient, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 100;

    public static final MapCodec<MillingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf()
                    .comapFlatMap(MillingRecipe::single, List::of)
                    .fieldOf("ingredients").forGetter(MillingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(MillingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(MillingRecipe::processingTime)
    ).apply(instance, MillingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MillingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, MillingRecipe::ingredient,
            ItemStack.STREAM_CODEC, MillingRecipe::result,
            ByteBufCodecs.VAR_INT, MillingRecipe::processingTime,
            MillingRecipe::new);

    private static DataResult<SizedIngredient> single(List<SizedIngredient> list) {
        return list.size() == 1
                ? DataResult.success(list.getFirst())
                : DataResult.error(() -> "맷돌 레시피의 ingredients는 정확히 1개여야 한다: " + list.size() + "개");
    }

    /** 종류가 맞고 개수도 충분할 때만 맞는다. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    /** 개수와 상관없이 이 레시피의 재료인지. 맷돌에 넣을 수 있는지 판단할 때 쓴다. */
    public boolean accepts(ItemStack stack) {
        return ingredient.ingredient().test(stack);
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient.ingredient());
    }

    /** 레시피 책에 분류가 없으므로 숨긴다 (없으면 알 수 없는 분류 경고가 남는다). */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.MILLSTONE.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MILLING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.MILLING.get();
    }

    public static final class Serializer implements RecipeSerializer<MillingRecipe> {
        @Override
        public MapCodec<MillingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MillingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
