package me.moonscenty.farmerselation.recipe;

import java.util.List;

import com.mojang.serialization.DataResult;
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
 * 압착기 압착 ({@code farmerselation:pressing}). 통에 넣은 재료를 손잡이를 돌려 짜서, 주둥이 앞 용기에 받는다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:pressing",
 *   "ingredients": [ { "item": "farmerselation:orange", "count": 2 } ],
 *   "container": { "item": "minecraft:glass_bottle" },
 *   "result": { "id": "farmerselation:orange_juice" },
 *   "turns": 4
 * }
 * }</pre>
 * <ul>
 *   <li>ingredients는 정확히 한 개여야 한다 (통이 한 칸이다). count만큼 한 번에 짠다.</li>
 *   <li>container는 결과를 받을 용기로, 한 개를 쓴다. 빼면 용기 없이 짠다 (예: 깻묵처럼 그릇이 필요 없는 결과).</li>
 *   <li>turns는 빈손 우클릭으로 손잡이를 돌리는 횟수다 (기본 4, 한 번에 1/4바퀴라 한 바퀴).</li>
 * </ul>
 */
public record PressingRecipe(SizedIngredient ingredient, Ingredient container, ItemStack result, int turns)
        implements Recipe<PressingInput> {
    public static final int DEFAULT_TURNS = 4;

    public static final MapCodec<PressingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf()
                    .comapFlatMap(PressingRecipe::single, List::of)
                    .fieldOf("ingredients").forGetter(PressingRecipe::ingredient),
            Ingredient.CODEC_NONEMPTY.optionalFieldOf("container", Ingredient.EMPTY)
                    .forGetter(PressingRecipe::container),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PressingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("turns", DEFAULT_TURNS).forGetter(PressingRecipe::turns)
    ).apply(instance, PressingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, PressingRecipe::ingredient,
            Ingredient.CONTENTS_STREAM_CODEC, PressingRecipe::container,
            ItemStack.STREAM_CODEC, PressingRecipe::result,
            ByteBufCodecs.VAR_INT, PressingRecipe::turns,
            PressingRecipe::new);

    private static DataResult<SizedIngredient> single(List<SizedIngredient> list) {
        return list.size() == 1
                ? DataResult.success(list.getFirst())
                : DataResult.error(() -> "압착 레시피의 ingredients는 정확히 1개여야 한다: " + list.size() + "개");
    }

    public boolean needsContainer() {
        return !container.isEmpty();
    }

    /** 재료 종류와 개수가 맞고, 용기가 필요하면 맞는 용기가 놓여 있을 때만 맞는다. */
    @Override
    public boolean matches(PressingInput input, Level level) {
        return ingredient.test(input.ingredient())
                && (!needsContainer() || container.test(input.container()));
    }

    /** 개수와 상관없이 이 레시피의 재료인지. 통에 넣을 수 있는지 판단할 때 쓴다. */
    public boolean acceptsIngredient(ItemStack stack) {
        return ingredient.ingredient().test(stack);
    }

    /** 이 레시피가 쓰는 용기인지. 주둥이 앞에 놓을 수 있는지 판단할 때 쓴다. */
    public boolean acceptsContainer(ItemStack stack) {
        return needsContainer() && container.test(stack);
    }

    @Override
    public ItemStack assemble(PressingInput input, HolderLookup.Provider registries) {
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
        return needsContainer()
                ? NonNullList.of(Ingredient.EMPTY, ingredient.ingredient(), container)
                : NonNullList.of(Ingredient.EMPTY, ingredient.ingredient());
    }

    /** 레시피 책에 분류가 없으므로 숨긴다 (없으면 알 수 없는 분류 경고가 남는다). */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.FOOD_PRESS.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PRESSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PRESSING.get();
    }

    public static final class Serializer implements RecipeSerializer<PressingRecipe> {
        @Override
        public MapCodec<PressingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PressingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
