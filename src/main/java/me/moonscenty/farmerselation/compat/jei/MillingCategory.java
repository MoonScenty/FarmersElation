package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.MillingRecipe;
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
 * 맷돌 제분 화면: [재료] ──▶ [결과], 아래에 처리 시간(초).
 * 화살표는 레시피의 processing_time 동안 한 번 차오른다.
 */
public class MillingCategory extends AbstractRecipeCategory<RecipeHolder<MillingRecipe>> {
    public static final RecipeType<RecipeHolder<MillingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("milling"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".milling";
    static final String TIME_KEY = "jei." + FarmersElation.MOD_ID + ".milling.time";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 44;

    public MillingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.MILLSTONE.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MillingRecipe> holder, IFocusGroup focuses) {
        MillingRecipe recipe = holder.value();
        // SizedIngredient.getItems()는 레시피 개수만큼 담긴 스택을 준다 (밀 2개 등).
        builder.addInputSlot(1, 9)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(61, 9)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<MillingRecipe> holder, IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(26, 9);
        builder.addText(Component.translatable(TIME_KEY, seconds(ticks)), WIDTH, 10)
                .setPosition(0, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }

    /** 100틱 -> "5", 30틱 -> "1.5". 화덕 분류도 같이 쓴다. */
    static String seconds(int ticks) {
        return ticks % 20 == 0 ? Integer.toString(ticks / 20) : String.format("%.1f", ticks / 20.0F);
    }
}
