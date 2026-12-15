package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.recipe.FryingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * 튀김솥 튀기기 화면: 찜기 분류와 같은 배치에 기름 칸이 붙었다.
 * 왼쪽 위 [재료], 그 아래 [기름](식용유 태그), 맨 아래 불꽃(아래에 열원이 있어야 한다는 뜻),
 * 가운데 화살표, 오른쪽 [결과]. 위에 기름 한 병으로 몇 번 튀기는지, 아래에 튀기는 시간(초).
 * 기름 칸이 재료 칸이라 식용유를 U(용도)로 봐도 이 레시피가 나온다.
 */
public class FryingCategory extends AbstractRecipeCategory<RecipeHolder<FryingRecipe>> {
    public static final RecipeType<RecipeHolder<FryingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("frying"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".frying";
    static final String OIL_KEY = "jei." + FarmersElation.MOD_ID + ".frying.oil";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 56;
    /** 불꽃 그림이 한 번 다 타는 시간. 장식일 뿐이다 (열원은 연료를 쓰지 않는다). */
    private static final int FLAME_TICKS = 300;

    public FryingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.DEEP_FRYER.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<FryingRecipe> holder, IFocusGroup focuses) {
        FryingRecipe recipe = holder.value();
        // SizedIngredient.getItems()는 레시피 개수만큼 담긴 스택을 준다 (감자 조각 2개 등).
        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addInputSlot(1, 20)
                .setStandardSlotBackground()
                .addIngredients(Ingredient.of(DeepFryerBlockEntity.COOKING_OILS));
        builder.addOutputSlot(61, 20)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<FryingRecipe> holder, IFocusGroup focuses) {
        FryingRecipe recipe = holder.value();
        int ticks = recipe.processingTime();
        builder.addAnimatedRecipeFlameWidget(FLAME_TICKS).setPosition(2, 40);
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(24, 19);
        builder.addText(Component.translatable(OIL_KEY, batchesPerBottle(recipe)), WIDTH - 20, 10)
                .setPosition(20, 0)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH - 20, 10)
                .setPosition(20, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
    }

    /** 기름 한 병으로 이 레시피를 몇 번 튀기는지. 한 번에 한 병보다 많이 쓰면 0이 아니라 1로 보인다. */
    static int batchesPerBottle(FryingRecipe recipe) {
        return Math.max(1, DeepFryerBlockEntity.BOTTLE_OIL / recipe.oil());
    }
}
