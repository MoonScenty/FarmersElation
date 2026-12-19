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
 * 꼬챙이 구이 ({@code farmerselation:spit_roasting}). 열원 위 회전식 구이대 한 칸에 재료 하나를 꽂으면 그 자리에서 결과로 바뀐다 (여러 개일 수 있다).
 * <pre>{@code
 * {
 *   "type": "farmerselation:spit_roasting",
 *   "ingredient": { "item": "farmerselation:raw_kebab_meat" },
 *   "result": { "id": "farmerselation:kebab_meat", "count": 4 },
 *   "processing_time": 1800
 * }
 * }</pre>
 * processing_time은 돌려 굽는 틱 수다 (기본 1800, 1분 30초).
 */
public record RotisserieRecipe(Ingredient ingredient, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 1800;

    public static final MapCodec<RotisserieRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(RotisserieRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(RotisserieRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(RotisserieRecipe::processingTime)
    ).apply(instance, RotisserieRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RotisserieRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, RotisserieRecipe::ingredient,
            ItemStack.STREAM_CODEC, RotisserieRecipe::result,
            ByteBufCodecs.VAR_INT, RotisserieRecipe::processingTime,
            RotisserieRecipe::new);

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
        return new ItemStack(ModItems.ROTISSERIE.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ROTISSERIE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ROTISSERIE.get();
    }

    public static final class Serializer implements RecipeSerializer<RotisserieRecipe> {
        @Override
        public MapCodec<RotisserieRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RotisserieRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
