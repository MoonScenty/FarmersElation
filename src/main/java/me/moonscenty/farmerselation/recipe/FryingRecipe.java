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
 * 튀김솥 튀기기 ({@code farmerselation:frying}). 찜기 찌기에 기름 소비량이 붙은 형식이다 (설계 문서 3.3).
 * <pre>{@code
 * {
 *   "type": "farmerselation:frying",
 *   "ingredients": [ { "item": "farmerselation:potato_slices", "count": 2 } ],
 *   "result": { "id": "farmerselation:french_fries" },
 *   "processing_time": 160,
 *   "oil": 1
 * }
 * }</pre>
 * 튀김솥의 바구니는 하나이므로 ingredients는 정확히 한 개여야 한다.
 * processing_time은 아래가 데워지고 기름이 충분한 동안 흐르는 틱 수다 (기본 160).
 * oil은 한 번 튀길 때 쓰는 기름 양이다 (기본 1, 기름 한 병은 {@code DeepFryerBlockEntity.BOTTLE_OIL}).
 */
public record FryingRecipe(SizedIngredient ingredient, ItemStack result, int processingTime, int oil)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 160;
    public static final int DEFAULT_OIL = 1;

    public static final MapCodec<FryingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf()
                    .comapFlatMap(FryingRecipe::single, List::of)
                    .fieldOf("ingredients").forGetter(FryingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(FryingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(FryingRecipe::processingTime),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("oil", DEFAULT_OIL).forGetter(FryingRecipe::oil)
    ).apply(instance, FryingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FryingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, FryingRecipe::ingredient,
            ItemStack.STREAM_CODEC, FryingRecipe::result,
            ByteBufCodecs.VAR_INT, FryingRecipe::processingTime,
            ByteBufCodecs.VAR_INT, FryingRecipe::oil,
            FryingRecipe::new);

    private static DataResult<SizedIngredient> single(List<SizedIngredient> list) {
        return list.size() == 1
                ? DataResult.success(list.getFirst())
                : DataResult.error(() -> "튀김솥 레시피의 ingredients는 정확히 1개여야 한다: " + list.size() + "개");
    }

    /** 종류가 맞고 개수도 충분할 때만 맞는다. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    /** 개수와 상관없이 이 레시피의 재료인지. 튀김솥에 넣을 수 있는지 판단할 때 쓴다. */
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
        return new ItemStack(ModItems.DEEP_FRYER.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FRYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.FRYING.get();
    }

    public static final class Serializer implements RecipeSerializer<FryingRecipe> {
        @Override
        public MapCodec<FryingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FryingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
