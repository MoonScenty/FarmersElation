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
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 와인 냉각통 식히기 ({@code farmerselation:chilling}). 병 하나가 processing_time틱 동안 식고, 다 식으면 얼음 ice칸을 쓴다.
 * 결과는 재료 그대로에 차가움({@link ModDataComponents#CHILLED})만 붙은 것이라 따로 적지 않는다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:chilling",
 *   "ingredient": { "item": "farmerselation:bottled_wine" },
 *   "ice": 1,
 *   "processing_time": 1200
 * }
 * }</pre>
 * 품종이 있는 와인만 냉각통에 꽂힌다.
 */
public record ChillingRecipe(Ingredient ingredient, int ice, int processingTime) implements MachineRecipe<SingleRecipeInput> {
    public static final int DEFAULT_ICE = 1;
    public static final int DEFAULT_PROCESSING_TIME = 1200;

    public static final MapCodec<ChillingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ChillingRecipe::ingredient),
            ExtraCodecs.intRange(1, 8).optionalFieldOf("ice", DEFAULT_ICE).forGetter(ChillingRecipe::ice),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(ChillingRecipe::processingTime)
    ).apply(instance, ChillingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChillingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, ChillingRecipe::ingredient,
            ByteBufCodecs.VAR_INT, ChillingRecipe::ice,
            ByteBufCodecs.VAR_INT, ChillingRecipe::processingTime,
            ChillingRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    /** 재료의 첫 아이템을 식힌 것 (화면 표시용). */
    @Override
    public ItemStack result() {
        ItemStack[] items = ingredient.getItems();
        return items.length == 0 ? ItemStack.EMPTY : chilled(items[0]);
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return chilled(input.item());
    }

    /** 같은 와인에 차가움만 붙인 것. */
    public static ItemStack chilled(ItemStack stack) {
        ItemStack out = stack.copy();
        out.set(ModDataComponents.CHILLED.get(), Unit.INSTANCE);
        return out;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.WINE_COOLER.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CHILLING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CHILLING.get();
    }
}
