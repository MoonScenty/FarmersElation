package me.moonscenty.farmerselation.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 제면기 제면 ({@code farmerselation:pasta_making}).
 * <pre>{@code
 * {
 *   "type": "farmerselation:pasta_making",
 *   "ingredient": { "tag": "c:foods/dough/wheat" },
 *   "cutter": "thin",
 *   "result": { "id": "farmerselation:raw_noodles", "count": 2 },
 *   "cranks": 8
 * }
 * }</pre>
 * 반죽 하나를 넣고 손잡이를 cranks번 돌리면 결과가 나온다. cutter는 제면기에 끼운 칼날
 * (wide 넓은 칼날, thin 가는 칼날)이다. 칼날이 다르면 같은 반죽이라도 다른 면이 된다.
 */
public record PastaMakingRecipe(Ingredient ingredient, PastaMakerBlock.Cutter cutter, ItemStack result, int cranks)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_CRANKS = 8;

    private static final Codec<PastaMakerBlock.Cutter> CUTTER_CODEC = StringRepresentable.fromEnum(PastaMakerBlock.Cutter::values);

    public static final MapCodec<PastaMakingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(PastaMakingRecipe::ingredient),
            CUTTER_CODEC.fieldOf("cutter").forGetter(PastaMakingRecipe::cutter),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PastaMakingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("cranks", DEFAULT_CRANKS).forGetter(PastaMakingRecipe::cranks)
    ).apply(instance, PastaMakingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PastaMakingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, PastaMakingRecipe::ingredient,
            ByteBufCodecs.idMapper(i -> PastaMakerBlock.Cutter.values()[i], PastaMakerBlock.Cutter::ordinal),
            PastaMakingRecipe::cutter,
            ItemStack.STREAM_CODEC, PastaMakingRecipe::result,
            ByteBufCodecs.VAR_INT, PastaMakingRecipe::cranks,
            PastaMakingRecipe::new);

    /** 재료만 본다. 칼날은 제면기가 따로 맞춰 본다 ({@link #matches(ItemStack, PastaMakerBlock.Cutter)}). */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    public boolean matches(ItemStack stack, PastaMakerBlock.Cutter cutter) {
        return this.cutter == cutter && ingredient.test(stack);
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

    /** 레시피 책에 분류가 없으므로 숨긴다. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.PASTA_MAKER.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PASTA_MAKING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PASTA_MAKING.get();
    }

    public static final class Serializer implements RecipeSerializer<PastaMakingRecipe> {
        @Override
        public MapCodec<PastaMakingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PastaMakingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
