package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.SmokehouseRecipe;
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
 * 훈연실 훈연 화면: [재료] → [결과], 아래에 훈연 시간(초). 불 붙은 모닥불 위에서만 익는다.
 * 화살표는 레시피의 processing_time 동안 한 번 차오른다.
 */
public class SmokehouseCategory extends AbstractRecipeCategory<RecipeHolder<SmokehouseRecipe>> {
    public static final RecipeType<RecipeHolder<SmokehouseRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("smoking"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".smoking";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 32;

    public SmokehouseCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.SMOKEHOUSE.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SmokehouseRecipe> holder, IFocusGroup focuses) {
        SmokehouseRecipe recipe = holder.value();
        builder.addInputSlot(1, 4)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(61, 4)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<SmokehouseRecipe> holder,
                                   IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(26, 4);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH, 10)
                .setPosition(0, HEIGHT - 9)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
