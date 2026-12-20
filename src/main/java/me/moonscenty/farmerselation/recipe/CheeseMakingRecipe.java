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
 * 치즈 제조대에서 엉기기 ({@code farmerselation:cheese_making}). 우유에 응고제를 넣으면 processing_time틱 뒤 결과가 된다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:cheese_making",
 *   "ingredient": { "item": "minecraft:milk_bucket" },
 *   "coagulant": { "tag": "farmerselation:cheese_coagulants" },
 *   "result": { "id": "farmerselation:fresh_cheese_wheel" },
 *   "processing_time": 2400
 * }
 * }</pre>
 * 입력은 0번 우유, 1번 응고제.
 */
public record CheeseMakingRecipe(Ingredient ingredient, Ingredient coagulant, ItemStack result, int processingTime)
        implements MachineRecipe<MachineInput> {
    public static final int DEFAULT_PROCESSING_TIME = 2400;

    public static final MapCodec<CheeseMakingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CheeseMakingRecipe::ingredient),
            Ingredient.CODEC_NONEMPTY.fieldOf("coagulant").forGetter(CheeseMakingRecipe::coagulant),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CheeseMakingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(CheeseMakingRecipe::processingTime)
    ).apply(instance, CheeseMakingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CheeseMakingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CheeseMakingRecipe::ingredient,
            Ingredient.CONTENTS_STREAM_CODEC, CheeseMakingRecipe::coagulant,
            ItemStack.STREAM_CODEC, CheeseMakingRecipe::result,
            ByteBufCodecs.VAR_INT, CheeseMakingRecipe::processingTime,
            CheeseMakingRecipe::new);

    @Override
    public boolean matches(MachineInput input, Level level) {
        return ingredient.test(input.getItem(0)) && coagulant.test(input.getItem(1));
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient, coagulant);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.CHEESE_STATION.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CHEESE_MAKING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CHEESE_MAKING.get();
    }
}
