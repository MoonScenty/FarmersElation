package me.moonscenty.farmerselation.recipe;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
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
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * 반죽대 반죽 ({@code farmerselation:kneading}).
 * <pre>{@code
 * {
 *   "type": "farmerselation:kneading",
 *   "ingredients": [
 *     { "item": "farmerselation:wheat_flour", "count": 2 },
 *     { "tag": "c:buckets/water" }
 *   ],
 *   "result": { "id": "farmersdelight:wheat_dough", "count": 2 },
 *   "kneads": 6
 * }
 * }</pre>
 * 판 위의 재료 칸마다 정확히 한 재료가 짝지어져야 맞는다 (남는 칸이 있으면 안 맞는다).
 * 칸에 든 개수가 재료 개수 이상이면 되고, 반죽이 끝나면 재료 개수만큼만 줄어든다.
 * 물 양동이처럼 제작 후 남는 아이템(빈 양동이)이 있는 재료는 그것을 돌려준다.
 * kneads는 빈손 우클릭으로 반죽해야 하는 횟수다 (기본 6).
 */
public record KneadingRecipe(List<SizedIngredient> ingredients, ItemStack result, int kneads)
        implements Recipe<KneadingInput> {
    /** 판에 올릴 수 있는 재료 칸 수. 레시피 재료도 이보다 많을 수 없다. */
    public static final int MAX_INGREDIENTS = 3;
    public static final int DEFAULT_KNEADS = 6;

    public static final MapCodec<KneadingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.list(SizedIngredient.FLAT_CODEC, 1, MAX_INGREDIENTS)
                    .fieldOf("ingredients").forGetter(KneadingRecipe::ingredients),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(KneadingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("kneads", DEFAULT_KNEADS).forGetter(KneadingRecipe::kneads)
    ).apply(instance, KneadingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, KneadingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), KneadingRecipe::ingredients,
            ItemStack.STREAM_CODEC, KneadingRecipe::result,
            ByteBufCodecs.VAR_INT, KneadingRecipe::kneads,
            KneadingRecipe::new);

    @Override
    public boolean matches(KneadingInput input, Level level) {
        return match(input).isPresent();
    }

    /**
     * 판의 칸 번호마다 짝지은 재료 번호. 칸 수가 적으니 모든 짝을 다 해 본다.
     * 빈 칸은 무시하고, 비지 않은 칸은 모두 서로 다른 재료 하나와 짝지어져야 한다.
     *
     * @return 칸 번호 -> 재료 번호 (빈 칸은 -1). 안 맞으면 비어 있다.
     */
    public Optional<int[]> match(KneadingInput input) {
        int[] slotToIngredient = new int[input.size()];
        Arrays.fill(slotToIngredient, -1);
        int filled = 0;
        for (int slot = 0; slot < input.size(); slot++) {
            if (!input.getItem(slot).isEmpty()) {
                filled++;
            }
        }
        if (filled != ingredients.size()) {
            return Optional.empty();
        }
        return assign(input, 0, new boolean[input.size()], slotToIngredient)
                ? Optional.of(slotToIngredient) : Optional.empty();
    }

    private boolean assign(KneadingInput input, int ingredient, boolean[] used, int[] slotToIngredient) {
        if (ingredient == ingredients.size()) {
            return true;
        }
        for (int slot = 0; slot < input.size(); slot++) {
            if (!used[slot] && ingredients.get(ingredient).test(input.getItem(slot))) {
                used[slot] = true;
                slotToIngredient[slot] = ingredient;
                if (assign(input, ingredient + 1, used, slotToIngredient)) {
                    return true;
                }
                used[slot] = false;
                slotToIngredient[slot] = -1;
            }
        }
        return false;
    }

    /** 개수와 상관없이 이 레시피의 재료인지. 판에 올릴 수 있는지 판단할 때 쓴다. */
    public boolean accepts(ItemStack stack) {
        return ingredients.stream().anyMatch(ingredient -> ingredient.ingredient().test(stack));
    }

    @Override
    public ItemStack assemble(KneadingInput input, HolderLookup.Provider registries) {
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
        NonNullList<Ingredient> list = NonNullList.create();
        ingredients.forEach(ingredient -> list.add(ingredient.ingredient()));
        return list;
    }

    /** 레시피 책에 분류가 없으므로 숨긴다. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.KNEADING_BOARD.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.KNEADING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.KNEADING.get();
    }

    public static final class Serializer implements RecipeSerializer<KneadingRecipe> {
        @Override
        public MapCodec<KneadingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KneadingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
