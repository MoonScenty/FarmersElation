package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.GrindingRecipe;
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
 * 절구 빻기 화면: [재료] ──▶ [결과], 아래에 빻는 횟수. 맷돌 제분 화면과 같은 배치다.
 * 빻기는 시간이 아니라 우클릭 횟수로 끝나므로 화살표는 움직이지 않는다 (반죽대와 같다).
 */
public class GrindingCategory extends AbstractRecipeCategory<RecipeHolder<GrindingRecipe>> {
    public static final RecipeType<RecipeHolder<GrindingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("grinding"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".grinding";
    static final String POUNDS_KEY = "jei." + FarmersElation.MOD_ID + ".grinding.pounds";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 44;

    public GrindingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.MORTAR.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GrindingRecipe> holder, IFocusGroup focuses) {
        GrindingRecipe recipe = holder.value();
        // SizedIngredient.getItems()는 레시피 개수만큼 담긴 스택을 준다.
        builder.addInputSlot(1, 9)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(61, 9)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<GrindingRecipe> holder, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(26, 9);
        builder.addText(Component.translatable(POUNDS_KEY, holder.value().pounds()), WIDTH, 10)
                .setPosition(0, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
