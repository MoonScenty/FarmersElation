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
 * 훈연 ({@code farmerselation:smoking}). 불 붙은 모닥불 위 훈연실 갈고리 하나에 재료 하나를 걸면 그 자리에서 결과 하나로 바뀐다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:smoking",
 *   "ingredient": { "item": "minecraft:salmon" },
 *   "result": { "id": "farmerselation:smoked_salmon" },
 *   "processing_time": 2400
 * }
 * }</pre>
 * processing_time은 훈연하는 틱 수다 (기본 2400, 2분).
 */
public record SmokehouseRecipe(Ingredient ingredient, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 2400;

    public static final MapCodec<SmokehouseRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(SmokehouseRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(SmokehouseRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(SmokehouseRecipe::processingTime)
    ).apply(instance, SmokehouseRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SmokehouseRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SmokehouseRecipe::ingredient,
            ItemStack.STREAM_CODEC, SmokehouseRecipe::result,
            ByteBufCodecs.VAR_INT, SmokehouseRecipe::processingTime,
            SmokehouseRecipe::new);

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
        return new ItemStack(ModItems.SMOKEHOUSE.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SMOKEHOUSE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.SMOKEHOUSE.get();
    }

    public static final class Serializer implements RecipeSerializer<SmokehouseRecipe> {
        @Override
        public MapCodec<SmokehouseRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SmokehouseRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
