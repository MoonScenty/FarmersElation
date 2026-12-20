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
 * 엔더 벌통 꿀 채우기 ({@code farmerselation:honey_making}). processing_time틱마다 꿀 한 병 분량이 차고, 선반의 유리병에
 * 담기면 결과 한 병이 된다. 결과 개수는 늘 하나다. 바꾼 시간은 지금 재던 한 병이 찬 뒤부터 따른다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:honey_making",
 *   "result": { "id": "farmerselation:starlight_honey_bottle" },
 *   "processing_time": 6000
 * }
 * }</pre>
 * 재료를 고르는 레시피가 아니므로 하나만 쓴다. 여러 개면 이름 순으로 첫 번째다 ({@link ModRecipes#first}).
 */
public record HoneyMakingRecipe(ItemStack result, int processingTime) implements MachineRecipe<SingleRecipeInput> {
    public static final int DEFAULT_PROCESSING_TIME = 6000;

    public static final MapCodec<HoneyMakingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStack.STRICT_SINGLE_ITEM_CODEC.fieldOf("result").forGetter(HoneyMakingRecipe::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("processing_time", DEFAULT_PROCESSING_TIME)
                    .forGetter(HoneyMakingRecipe::processingTime)
    ).apply(instance, HoneyMakingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HoneyMakingRecipe> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, HoneyMakingRecipe::result,
            ByteBufCodecs.VAR_INT, HoneyMakingRecipe::processingTime,
            HoneyMakingRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.ENDER_HIVE.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.HONEY_MAKING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.HONEY_MAKING.get();
    }
}
