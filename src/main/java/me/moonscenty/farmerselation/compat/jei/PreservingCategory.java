package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

/** JEI: 보존용 항아리 잼 담그기. 과일 4개와 설탕 하나 → 잼 (유리병으로 떠낼 수 있는 횟수). */
public class PreservingCategory extends AbstractRecipeCategory<RecipeHolder<PreservingRecipe>> {
    public static final RecipeType<RecipeHolder<PreservingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("preserving"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".preserving";

    private static final int WIDTH = 100;
    private static final int HEIGHT = 32;

    public PreservingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.PRESERVING_JAR.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PreservingRecipe> holder, IFocusGroup focuses) {
        PreservingRecipe recipe = holder.value();
        // 과일 4개와 설탕 하나.
        builder.addInputSlot(1, 4)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.stream(recipe.fruit().getItems())
                        .map(stack -> stack.copyWithCount(PreservingRecipe.FRUITS)).toList());
        builder.addInputSlot(19, 4)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(Items.SUGAR));
        builder.addOutputSlot(79, 4)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<PreservingRecipe> holder,
                                   IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(44, 4);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH, 10)
                .setPosition(0, HEIGHT - 9)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
