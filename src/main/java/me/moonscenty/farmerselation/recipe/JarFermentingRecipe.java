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
 * 발효 항아리 익히기 ({@code farmerselation:jar_fermenting}). 항아리에 넣은 재료가 뚜껑을 덮은 채 시간이 지나면
 * 하나하나 결과로 바뀐다 (버무린 배추 → 김치, 버무린 무 → 깍두기).
 * <pre>{@code
 * {
 *   "type": "farmerselation:jar_fermenting",
 *   "ingredient": { "item": "farmerselation:seasoned_napa_cabbage" },
 *   "result": { "id": "farmerselation:kimchi" },
 *   "processing_time": 12000
 * }
 * }</pre>
 * processing_time은 한 번 익히는 데 드는 틱 수다 (기본 12000, 반나절). 항아리에 몇 개를 넣든 같다.
 */
public record JarFermentingRecipe(Ingredient ingredient, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 12000;

    public static final MapCodec<JarFermentingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(JarFermentingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(JarFermentingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(JarFermentingRecipe::processingTime)
    ).apply(instance, JarFermentingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, JarFermentingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, JarFermentingRecipe::ingredient,
            ItemStack.STREAM_CODEC, JarFermentingRecipe::result,
            ByteBufCodecs.VAR_INT, JarFermentingRecipe::processingTime,
            JarFermentingRecipe::new);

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
        return new ItemStack(ModItems.FERMENTATION_JAR.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.JAR_FERMENTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.JAR_FERMENTING.get();
    }

    public static final class Serializer implements RecipeSerializer<JarFermentingRecipe> {
        @Override
        public MapCodec<JarFermentingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, JarFermentingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
