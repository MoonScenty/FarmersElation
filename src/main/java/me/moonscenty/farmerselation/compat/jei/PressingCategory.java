package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.PressingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * 압착기 압착 화면: 위에 [재료], 그 아래에 [용기], ──▶ [결과], 맨 아래에 손잡이 돌리는 횟수.
 * 압착은 시간이 아니라 우클릭 횟수로 끝나므로 화살표는 움직이지 않는다 (절구와 같다).
 * 용기가 필요 없는 레시피는 용기 칸을 그리지 않는다.
 */
public class PressingCategory extends AbstractRecipeCategory<RecipeHolder<PressingRecipe>> {
    public static final RecipeType<RecipeHolder<PressingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("pressing"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".pressing";
    static final String TURNS_KEY = "jei." + FarmersElation.MOD_ID + ".pressing.turns";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 50;

    public PressingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.FOOD_PRESS.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PressingRecipe> holder, IFocusGroup focuses) {
        PressingRecipe recipe = holder.value();
        // SizedIngredient.getItems()는 레시피 개수만큼 담긴 스택을 준다.
        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        if (recipe.needsContainer()) {
            builder.addInputSlot(1, 20)
                    .setStandardSlotBackground()
                    .addIngredients(recipe.container());
        }
        builder.addOutputSlot(61, 10)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<PressingRecipe> holder, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(26, 10);
        builder.addText(Component.translatable(TURNS_KEY, holder.value().turns()), WIDTH, 10)
                .setPosition(0, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
