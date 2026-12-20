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
import net.minecraft.world.level.Level;

/**
 * 효모 배양통 배양 ({@code farmerselation:culturing}). 씨(starter)를 한 번 넣어 두면 먹이(ingredient) 하나가
 * processing_time틱마다 결과가 된다. 씨는 줄지 않는다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:culturing",
 *   "starter": [ { "item": "minecraft:brown_mushroom" }, { "item": "farmerselation:yeast" } ],
 *   "ingredient": { "item": "minecraft:sugar" },
 *   "result": { "id": "farmerselation:yeast" },
 *   "processing_time": 2400
 * }
 * }</pre>
 * 입력은 0번 씨, 1번 먹이.
 */
public record CulturingRecipe(Ingredient starter, Ingredient ingredient, ItemStack result, int processingTime)
        implements MachineRecipe<MachineInput> {
    public static final int DEFAULT_PROCESSING_TIME = 2400;

    public static final MapCodec<CulturingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("starter").forGetter(CulturingRecipe::starter),
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CulturingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CulturingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(CulturingRecipe::processingTime)
    ).apply(instance, CulturingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CulturingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CulturingRecipe::starter,
            Ingredient.CONTENTS_STREAM_CODEC, CulturingRecipe::ingredient,
            ItemStack.STREAM_CODEC, CulturingRecipe::result,
            ByteBufCodecs.VAR_INT, CulturingRecipe::processingTime,
            CulturingRecipe::new);

    @Override
    public boolean matches(MachineInput input, Level level) {
        return starter.test(input.getItem(0)) && ingredient.test(input.getItem(1));
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, starter, ingredient);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.YEAST_CULTIVATOR.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CULTURING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CULTURING.get();
    }
}
