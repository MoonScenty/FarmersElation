package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.MillingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

final class ModRecipeProvider extends RecipeProvider {
    ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // 설계 문서 3.4: 맷돌 - 밀 2개 -> 밀가루 2개
        milling(output, "wheat_flour", SizedIngredient.of(Items.WHEAT, 2), ModItems.WHEAT_FLOUR.get(), 2);

        // 맷돌: 막대기(어처구니) 아래로 돌 반 블록 두 줄(윗돌·아랫돌). 바닐라 숫돌과 비슷한 초반 재료.
        // 밀을 처음 얻으면 레시피 책에 열린다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MILLSTONE.get())
                .pattern(" | ")
                .pattern("SSS")
                .pattern("SSS")
                .define('|', Items.STICK)
                .define('S', Items.STONE_SLAB)
                .unlockedBy("has_wheat", has(Items.WHEAT))
                .unlockedBy("has_stone_slab", has(Items.STONE_SLAB))
                .save(output);
    }

    private static void milling(RecipeOutput output, String name, SizedIngredient input, ItemLike result, int count) {
        output.accept(FarmersElation.id("milling/" + name),
                new MillingRecipe(input, new ItemStack(result, count), MillingRecipe.DEFAULT_PROCESSING_TIME),
                null);
    }
}
