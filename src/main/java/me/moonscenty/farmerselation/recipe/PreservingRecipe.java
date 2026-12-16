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
 * 보존용 항아리 잼 담그기 ({@code farmerselation:preserving}).
 * <pre>{@code
 * {
 *   "type": "farmerselation:preserving",
 *   "fruit": { "item": "farmerselation:strawberry" },
 *   "result": { "id": "farmerselation:strawberry_jam", "count": 4 },
 *   "processing_time": 24000
 * }
 * }</pre>
 * 과일 {@link #FRUITS}개에 설탕 하나를 넣으면 뚜껑이 덮여 processing_time(기본 하루)이 지나 잼이 된다.
 * 결과 개수는 유리병으로 떠낼 수 있는 횟수다.
 */
public record PreservingRecipe(Ingredient fruit, ItemStack result, int processingTime)
        implements Recipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 24000;
    /** 한 병에 넣는 과일 수. 설탕은 하나다. */
    public static final int FRUITS = 4;

    public static final MapCodec<PreservingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("fruit").forGetter(PreservingRecipe::fruit),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(PreservingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(PreservingRecipe::processingTime)
    ).apply(instance, PreservingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PreservingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, PreservingRecipe::fruit,
            ItemStack.STREAM_CODEC, PreservingRecipe::result,
            ByteBufCodecs.VAR_INT, PreservingRecipe::processingTime,
            PreservingRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return fruit.test(input.item());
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
        return NonNullList.of(Ingredient.EMPTY, fruit);
    }

    /** 레시피 책에 분류가 없으므로 숨긴다 (없으면 알 수 없는 분류 경고가 남는다). */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.PRESERVING_JAR.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.PRESERVING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.PRESERVING.get();
    }

    public static final class Serializer implements RecipeSerializer<PreservingRecipe> {
        @Override
        public MapCodec<PreservingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PreservingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
