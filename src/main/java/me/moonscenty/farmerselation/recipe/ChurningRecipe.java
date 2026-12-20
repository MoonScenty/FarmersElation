package me.moonscenty.farmerselation.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 버터 제조기 젓기 ({@code farmerselation:churning}). 부은 것 하나를 churns번 저으면 결과가 된다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:churning",
 *   "ingredient": { "item": "minecraft:milk_bucket" },
 *   "result": { "id": "farmerselation:butter", "count": 2 },
 *   "churns": 8
 * }
 * }</pre>
 * 재료의 빈 그릇(양동이)은 부을 때 돌려받는다.
 */
public record ChurningRecipe(Ingredient ingredient, ItemStack result, int churns) implements MachineRecipe<SingleRecipeInput> {
    public static final int DEFAULT_CHURNS = 8;

    public static final MapCodec<ChurningRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ChurningRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ChurningRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("churns", DEFAULT_CHURNS).forGetter(ChurningRecipe::churns)
    ).apply(instance, ChurningRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChurningRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, ChurningRecipe::ingredient,
            ItemStack.STREAM_CODEC, ChurningRecipe::result,
            ByteBufCodecs.VAR_INT, ChurningRecipe::churns,
            ChurningRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.BUTTER_CHURN.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CHURNING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CHURNING.get();
    }
}
