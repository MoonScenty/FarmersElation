package me.moonscenty.farmerselation.recipe;

import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 화덕 굽기 ({@code farmerselation:baking}). 바닐라 화로 레시피와 같은 형식이다.
 * <pre>{@code
 * {
 *   "type": "farmerselation:baking",
 *   "ingredient": { "tag": "c:foods/dough/wheat" },
 *   "result": { "id": "minecraft:bread" },
 *   "experience": 0.35,
 *   "cookingtime": 100
 * }
 * }</pre>
 * cookingtime은 틱 단위이고 기본 100(화로의 절반)이다. 화덕은 굽기 전용이라 훈연기처럼 빠르다.
 */
public class BakingRecipe extends AbstractCookingRecipe {
    public static final int DEFAULT_COOKING_TIME = 100;

    public BakingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result,
                        float experience, int cookingTime) {
        super(ModRecipes.BAKING.get(), group, category, ingredient, result, experience, cookingTime);
    }

    /** 레시피 책에 화덕 분류가 없으므로 숨긴다 (화덕 화면에도 레시피 책 버튼이 없다). */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.BAKING_OVEN.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BAKING_SERIALIZER.get();
    }
}
