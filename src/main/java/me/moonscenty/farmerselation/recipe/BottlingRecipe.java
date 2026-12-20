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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 병입기 병입 ({@code farmerselation:bottling}). 빈 병에 와인 servings병을 붓고 코르크로 막으면 결과가 된다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:bottling",
 *   "ingredient": { "item": "farmerselation:aged_wine" },
 *   "servings": 2,
 *   "bottle": { "item": "farmerselation:empty_wine_bottle" },
 *   "cork": { "item": "farmerselation:cork" },
 *   "result": { "id": "farmerselation:bottled_wine" }
 * }
 * }</pre>
 * 입력은 0번 빈 병, 1번 와인, 2번 코르크. 아직 넣지 않은 것은 빈 스택이고, 빈 스택은 무엇과도 맞는다.
 * 품종·숙성·숙성통 나무는 와인에서 결과로 옮겨 간다. 품종이 있는 와인만 붓는다.
 */
public record BottlingRecipe(Ingredient ingredient, int servings, Ingredient bottle, Ingredient cork, ItemStack result)
        implements MachineRecipe<MachineInput> {
    public static final int DEFAULT_SERVINGS = 2;

    public static final MapCodec<BottlingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(BottlingRecipe::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("servings", DEFAULT_SERVINGS).forGetter(BottlingRecipe::servings),
            Ingredient.CODEC_NONEMPTY.fieldOf("bottle").forGetter(BottlingRecipe::bottle),
            Ingredient.CODEC_NONEMPTY.fieldOf("cork").forGetter(BottlingRecipe::cork),
            ItemStack.STRICT_SINGLE_ITEM_CODEC.fieldOf("result").forGetter(BottlingRecipe::result)
    ).apply(instance, BottlingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BottlingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, BottlingRecipe::ingredient,
            ByteBufCodecs.VAR_INT, BottlingRecipe::servings,
            Ingredient.CONTENTS_STREAM_CODEC, BottlingRecipe::bottle,
            Ingredient.CONTENTS_STREAM_CODEC, BottlingRecipe::cork,
            ItemStack.STREAM_CODEC, BottlingRecipe::result,
            BottlingRecipe::new);

    @Override
    public boolean matches(MachineInput input, Level level) {
        return fits(bottle, input.getItem(0)) && fits(ingredient, input.getItem(1)) && fits(cork, input.getItem(2));
    }

    private static boolean fits(Ingredient ingredient, ItemStack stack) {
        return stack.isEmpty() || ingredient.test(stack);
    }

    /** 와인의 품종·숙성·숙성통 나무를 그대로 담은 결과. */
    @Override
    public ItemStack assemble(MachineInput input, HolderLookup.Provider registries) {
        ItemStack out = result.copy();
        out.copyFrom(input.getItem(1), ModDataComponents.GRAPE.get(), ModDataComponents.WINE_AGE.get(),
                ModDataComponents.BARREL_WOOD.get());
        return out;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, bottle, ingredient, cork);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.BOTTLING_STATION.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BOTTLING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.BOTTLING.get();
    }
}
