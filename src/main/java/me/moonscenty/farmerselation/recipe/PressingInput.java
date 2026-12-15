package me.moonscenty.farmerselation.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** 압착기의 레시피 입력: 통에 든 재료와 주둥이 앞에 놓인 용기. */
public record PressingInput(ItemStack ingredient, ItemStack container) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> ingredient;
            case 1 -> container;
            default -> throw new IllegalArgumentException("압착기 입력 칸은 0, 1뿐이다: " + index);
        };
    }

    @Override
    public int size() {
        return 2;
    }
}
