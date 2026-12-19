package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.RotisserieRecipe;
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
 * 회전식 구이대 화면: [재료] → [결과], 아래에 굽는 시간(초). 열원 위에서만 익는다.
 * 화살표는 레시피의 processing_time 동안 한 번 차오른다.
 */
public class RotisserieCategory extends AbstractRecipeCategory<RecipeHolder<RotisserieRecipe>> {
    public static final RecipeType<RecipeHolder<RotisserieRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("spit_roasting"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".spit_roasting";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 32;

    public RotisserieCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.ROTISSERIE.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<RotisserieRecipe> holder, IFocusGroup focuses) {
        RotisserieRecipe recipe = holder.value();
        builder.addInputSlot(1, 4)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(61, 4)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<RotisserieRecipe> holder,
                                   IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(26, 4);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH, 10)
                .setPosition(0, HEIGHT - 9)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
