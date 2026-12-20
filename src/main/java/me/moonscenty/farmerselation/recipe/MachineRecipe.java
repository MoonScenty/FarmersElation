package me.moonscenty.farmerselation.recipe;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** 장비 레시피의 공통 부분. 제작대 크기와 상관없고, 레시피 책에 분류가 없으므로 숨긴다. */
public interface MachineRecipe<T extends RecipeInput> extends Recipe<T> {
    ItemStack result();

    @Override
    default ItemStack assemble(T input, HolderLookup.Provider registries) {
        return result().copy();
    }

    @Override
    default ItemStack getResultItem(HolderLookup.Provider registries) {
        return result();
    }

    @Override
    default boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    default boolean isSpecial() {
        return true;
    }

    /** 코덱 둘로 된 직렬화기. */
    record Serializer<R extends Recipe<?>>(MapCodec<R> codec, StreamCodec<RegistryFriendlyByteBuf, R> streamCodec)
            implements RecipeSerializer<R> {
    }
}
