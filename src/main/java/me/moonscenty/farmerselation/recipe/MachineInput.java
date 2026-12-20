package me.moonscenty.farmerselation.recipe;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** 여러 재료를 칸 순서대로 받는 장비의 레시피 입력. */
public record MachineInput(List<ItemStack> items) implements RecipeInput {
    public static MachineInput of(ItemStack... items) {
        return new MachineInput(List.of(items));
    }

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    @Override
    public int size() {
        return items.size();
    }
}
