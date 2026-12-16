package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.DryingRecipe;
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
 * 건조대 말리기 화면: [재료] → [결과], 위에 비를 맞으면 멈춘다는 알림, 아래에 마르는 시간(초).
 * 화살표는 레시피의 processing_time 동안 한 번 차오른다.
 */
public class DryingCategory extends AbstractRecipeCategory<RecipeHolder<DryingRecipe>> {
    public static final RecipeType<RecipeHolder<DryingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("drying"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".drying";
    static final String RAIN_KEY = "jei." + FarmersElation.MOD_ID + ".drying.rain";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 40;

    public DryingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.DRYING_RACK.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<DryingRecipe> holder, IFocusGroup focuses) {
        DryingRecipe recipe = holder.value();
        builder.addInputSlot(1, 12)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(61, 12)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<DryingRecipe> holder, IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(26, 12);
        builder.addText(Component.translatable(RAIN_KEY), WIDTH, 10)
                .setPosition(0, 0)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH, 10)
                .setPosition(0, HEIGHT - 9)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
