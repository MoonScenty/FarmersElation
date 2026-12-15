package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.BakingRecipe;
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
 * 화덕 굽기 화면. JEI의 바닐라 화로 분류와 같은 배치다:
 * 왼쪽 위 [재료], 그 아래 타는 불꽃, 가운데 화살표, 오른쪽 [결과], 위에 경험치, 아래에 굽는 시간(초).
 * 화살표는 레시피의 cookingtime 동안 한 번 차오른다.
 */
public class BakingCategory extends AbstractRecipeCategory<RecipeHolder<BakingRecipe>> {
    public static final RecipeType<RecipeHolder<BakingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("baking"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".baking";
    static final String EXPERIENCE_KEY = "jei." + FarmersElation.MOD_ID + ".baking.experience";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 54;
    /** 불꽃 그림이 한 번 다 타는 시간. JEI 화로 분류와 같다 (석탄 한 개의 연소 시간과는 관계없는 장식). */
    private static final int FLAME_TICKS = 300;

    public BakingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.BAKING_OVEN.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<BakingRecipe> holder, IFocusGroup focuses) {
        BakingRecipe recipe = holder.value();
        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.getIngredients().getFirst().getItems()));
        builder.addOutputSlot(61, 19)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem(null));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<BakingRecipe> holder, IFocusGroup focuses) {
        BakingRecipe recipe = holder.value();
        builder.addAnimatedRecipeFlameWidget(FLAME_TICKS).setPosition(1, 20);
        builder.addAnimatedRecipeArrowWidget(recipe.getCookingTime()).setPosition(24, 18);
        if (recipe.getExperience() > 0) {
            builder.addText(Component.translatable(EXPERIENCE_KEY, recipe.getExperience()), WIDTH - 20, 10)
                    .setPosition(20, 0)
                    .setTextAlignment(HorizontalAlignment.RIGHT)
                    .setColor(0xFF808080);
        }
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(recipe.getCookingTime())),
                        WIDTH - 20, 10)
                .setPosition(20, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
    }
}
