package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.PastaMakingRecipe;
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

/** JEI: 제면기 제면. 반죽 → 면, 아래에 끼울 칼날과 손잡이를 돌릴 횟수. */
public class PastaMakingCategory extends AbstractRecipeCategory<RecipeHolder<PastaMakingRecipe>> {
    public static final RecipeType<RecipeHolder<PastaMakingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("pasta_making"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".pasta_making";
    /** 뒤에 칼날 이름(wide, thin)을 붙인다. Jade도 같은 키를 쓴다. */
    public static final String CUTTER_KEY = "jei." + FarmersElation.MOD_ID + ".pasta_making.cutter.";
    static final String CRANKS_KEY = "jei." + FarmersElation.MOD_ID + ".pasta_making.cranks";

    private static final int WIDTH = 100;
    private static final int HEIGHT = 32;

    public PastaMakingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.PASTA_MAKER.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PastaMakingRecipe> holder, IFocusGroup focuses) {
        PastaMakingRecipe recipe = holder.value();
        builder.addInputSlot(1, 4)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(79, 4)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<PastaMakingRecipe> holder,
                                   IFocusGroup focuses) {
        PastaMakingRecipe recipe = holder.value();
        builder.addRecipeArrow().setPosition(36, 4);
        builder.addText(Component.translatable(CUTTER_KEY + recipe.cutter().getSerializedName())
                .append(" · ").append(Component.translatable(CRANKS_KEY, recipe.cranks())), WIDTH, 10)
                .setPosition(0, HEIGHT - 9)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
