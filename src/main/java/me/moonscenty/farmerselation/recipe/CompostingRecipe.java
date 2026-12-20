package me.moonscenty.farmerselation.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * 퇴비 상자 삭히기 ({@code farmerselation:composting}). 가득 찬 상자가 processing_time틱 뒤 결과가 된다.
 * 무엇을 얼마나 넣어야 가득 차는지는 바닐라 퇴비통 값(데이터 맵 {@code neoforge:compostables})을 따른다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:composting",
 *   "result": { "id": "farmersdelight:organic_compost" },
 *   "processing_time": 6000
 * }
 * }</pre>
 * 재료를 고르는 레시피가 아니므로 하나만 쓴다. 여러 개면 이름 순으로 첫 번째다 ({@link ModRecipes#first}).
 */
public record CompostingRecipe(ItemStack result, int processingTime) implements MachineRecipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 6000;

    public static final MapCodec<CompostingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(CompostingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(CompostingRecipe::processingTime)
    ).apply(instance, CompostingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CompostingRecipe> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, CompostingRecipe::result,
            ByteBufCodecs.VAR_INT, CompostingRecipe::processingTime,
            CompostingRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.COMPOST_BIN.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COMPOSTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.COMPOSTING.get();
    }
}
