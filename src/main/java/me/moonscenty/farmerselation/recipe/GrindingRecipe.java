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
 * 절구 빻기 ({@code farmerselation:grinding}). 맷돌 제분과 같은 형식에 처리 시간 대신 빻는 횟수를 적는다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:grinding",
 *   "ingredients": [ { "item": "farmerselation:chili_pepper" } ],
 *   "result": { "id": "farmerselation:chili_powder", "count": 2 },
 *   "pounds": 4
 * }
 * }</pre>
 * 절구의 재료 칸은 하나이므로 ingredients는 정확히 한 개여야 한다.
 * pounds는 빈손 우클릭(공이질) 횟수다 (기본 4).
 */
public record GrindingRecipe(SizedIngredient ingredient, ItemStack result, int pounds)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_POUNDS = 4;

    public static final MapCodec<GrindingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf()
                    .comapFlatMap(GrindingRecipe::single, List::of)
                    .fieldOf("ingredients").forGetter(GrindingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(GrindingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("pounds", DEFAULT_POUNDS)
                    .forGetter(GrindingRecipe::pounds)
    ).apply(instance, GrindingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, GrindingRecipe::ingredient,
            ItemStack.STREAM_CODEC, GrindingRecipe::result,
            ByteBufCodecs.VAR_INT, GrindingRecipe::pounds,
            GrindingRecipe::new);

    private static DataResult<SizedIngredient> single(List<SizedIngredient> list) {
        return list.size() == 1
                ? DataResult.success(list.getFirst())
                : DataResult.error(() -> "절구 레시피의 ingredients는 정확히 1개여야 한다: " + list.size() + "개");
    }

    /** 종류가 맞고 개수도 충분할 때만 맞는다. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    /** 개수와 상관없이 이 레시피의 재료인지. 절구에 넣을 수 있는지 판단할 때 쓴다. */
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
        return new ItemStack(ModItems.MORTAR.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.GRINDING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.GRINDING.get();
    }

    public static final class Serializer implements RecipeSerializer<GrindingRecipe> {
        @Override
        public MapCodec<GrindingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
