package me.moonscenty.farmerselation.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 발효통 발효 ({@code farmerselation:fermenting}, 설계 문서 5.4). 통에 부은 액체가 시간이 지나 다른 액체가 된다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:fermenting",
 *   "ingredient": { "item": "farmerselation:grape_juice" },
 *   "starter": { "item": "farmerselation:yeast" },
 *   "result": { "id": "farmerselation:young_wine" },
 *   "processing_time": 3600
 * }
 * }</pre>
 * <ul>
 *   <li>ingredient는 한 병 단위다. 통에 든 병 수만큼 결과가 나온다 (결과 count × 병 수).</li>
 *   <li>starter는 발효를 시작하는 재료로, 한 통에 하나를 쓴다 (병 수와 무관). 빼면 넣지 않아도 발효한다.</li>
 *   <li>재료의 포도 품종(farmerselation:grape)은 결과로 옮겨 간다. 그래서 레시피 하나로 모든 품종을 발효한다.</li>
 *   <li>processing_time은 틱 수 (기본 3600 = 3분, 게임 속 3시간).</li>
 * </ul>
 */
public record FermentingRecipe(Ingredient ingredient, Ingredient starter, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 3600;

    public static final MapCodec<FermentingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(FermentingRecipe::ingredient),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("starter", Ingredient.EMPTY).forGetter(FermentingRecipe::starter),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(FermentingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(FermentingRecipe::processingTime)
    ).apply(instance, FermentingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FermentingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, FermentingRecipe::ingredient,
            Ingredient.CONTENTS_STREAM_CODEC, FermentingRecipe::starter,
            ItemStack.STREAM_CODEC, FermentingRecipe::result,
            ByteBufCodecs.VAR_INT, FermentingRecipe::processingTime,
            FermentingRecipe::new);

    public boolean needsStarter() {
        return !starter.isEmpty();
    }

    /** 통 안 액체(개수 무관)가 이 레시피의 재료인지. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    /** 통 안 병 수만큼, 재료의 품종을 그대로 담은 결과. */
    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        ItemStack out = result.copyWithCount(result.getCount() * Math.max(1, input.item().getCount()));
        Item grape = input.item().get(ModDataComponents.GRAPE.get());
        if (grape != null) {
            out.set(ModDataComponents.GRAPE.get(), grape);
        }
        return out;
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
        return needsStarter() ? NonNullList.of(Ingredient.EMPTY, ingredient, starter)
                : NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    /** 레시피 책에 분류가 없으므로 숨긴다. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.FERMENTATION_VAT.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FERMENTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.FERMENTING.get();
    }

    public static final class Serializer implements RecipeSerializer<FermentingRecipe> {
        @Override
        public MapCodec<FermentingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FermentingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
