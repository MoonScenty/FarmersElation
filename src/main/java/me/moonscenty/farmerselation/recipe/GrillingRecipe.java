package me.moonscenty.farmerselation.recipe;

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

/**
 * 석쇠 굽기 ({@code farmerselation:grilling}). 불 붙은 석쇠 그물 한 칸에 재료 하나를 두면 그 자리에서 결과 하나로 바뀐다.
 * 이 레시피가 없는 재료는 바닐라 모닥불 레시피를 절반 시간에 굽는다 ({@link me.moonscenty.farmerselation.block.entity.GrillBlockEntity}).
 * <pre>{@code
 * {
 *   "type": "farmerselation:grilling",
 *   "ingredient": { "item": "farmerselation:marinated_beef" },
 *   "result": { "id": "farmerselation:bulgogi" },
 *   "processing_time": 300
 * }
 * }</pre>
 * processing_time은 굽는 틱 수다 (기본 300, 모닥불의 절반).
 */
public record GrillingRecipe(Ingredient ingredient, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 300;

    public static final MapCodec<GrillingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(GrillingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(GrillingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(GrillingRecipe::processingTime)
    ).apply(instance, GrillingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GrillingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, GrillingRecipe::ingredient,
            ItemStack.STREAM_CODEC, GrillingRecipe::result,
            ByteBufCodecs.VAR_INT, GrillingRecipe::processingTime,
            GrillingRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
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
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    /** 레시피 책에 분류가 없으므로 숨긴다 (없으면 알 수 없는 분류 경고가 남는다). */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.GRILL.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.GRILLING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.GRILLING.get();
    }

    public static final class Serializer implements RecipeSerializer<GrillingRecipe> {
        @Override
        public MapCodec<GrillingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GrillingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
