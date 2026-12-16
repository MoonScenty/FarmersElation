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
 * 숙성 ({@code farmerselation:aging}). 숙성 선반 칸 하나에 재료 하나를 올리면 그 자리에서 오래 지나 결과 하나로 바뀐다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:aging",
 *   "ingredient": { "item": "farmerselation:fresh_cheese_wheel" },
 *   "result": { "id": "farmerselation:aged_cheese_wheel" },
 *   "processing_time": 24000
 * }
 * }</pre>
 * processing_time은 숙성하는 틱 수다 (기본 24000, 마인크래프트 하루).
 */
public record AgingRecipe(Ingredient ingredient, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 24000;

    public static final MapCodec<AgingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(AgingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AgingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(AgingRecipe::processingTime)
    ).apply(instance, AgingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AgingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, AgingRecipe::ingredient,
            ItemStack.STREAM_CODEC, AgingRecipe::result,
            ByteBufCodecs.VAR_INT, AgingRecipe::processingTime,
            AgingRecipe::new);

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
        return new ItemStack(ModItems.AGING_RACK.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.AGING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.AGING.get();
    }

    public static final class Serializer implements RecipeSerializer<AgingRecipe> {
        @Override
        public MapCodec<AgingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AgingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
