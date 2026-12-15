package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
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
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * 반죽대 반죽 화면: [재료][재료][재료] ──▶ [결과], 아래에 반죽 횟수.
 * 반죽은 시간이 아니라 우클릭 횟수로 끝나므로 화살표는 움직이지 않는다.
 * 재료 칸은 늘 판의 칸 수만큼 그리고, 레시피에 없는 칸은 비워 둔다.
 */
public class KneadingCategory extends AbstractRecipeCategory<RecipeHolder<KneadingRecipe>> {
    public static final RecipeType<RecipeHolder<KneadingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("kneading"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".kneading";
    static final String KNEADS_KEY = "jei." + FarmersElation.MOD_ID + ".kneading.kneads";

    private static final int SLOT = 18;
    private static final int ARROW_X = KneadingRecipe.MAX_INGREDIENTS * SLOT + 7;
    private static final int OUTPUT_X = ARROW_X + 24 + 10;
    private static final int WIDTH = OUTPUT_X + SLOT;
    private static final int HEIGHT = 44;

    public KneadingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.KNEADING_BOARD.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<KneadingRecipe> holder, IFocusGroup focuses) {
        KneadingRecipe recipe = holder.value();
        List<SizedIngredient> ingredients = recipe.ingredients();
        for (int i = 0; i < KneadingRecipe.MAX_INGREDIENTS; i++) {
            var slot = builder.addInputSlot(1 + i * SLOT, 9).setStandardSlotBackground();
            if (i < ingredients.size()) {
                // SizedIngredient.getItems()는 레시피 개수만큼 담긴 스택을 준다 (밀가루 2개 등).
                slot.addItemStacks(Arrays.asList(ingredients.get(i).getItems()));
            }
        }
        builder.addOutputSlot(OUTPUT_X, 9)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<KneadingRecipe> holder, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(ARROW_X + 5, 9);
        builder.addText(Component.translatable(KNEADS_KEY, holder.value().kneads()), WIDTH, 10)
                .setPosition(0, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }
}
