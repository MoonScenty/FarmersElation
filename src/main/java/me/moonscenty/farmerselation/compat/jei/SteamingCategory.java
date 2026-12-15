package me.moonscenty.farmerselation.compat.jei;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.SteamingRecipe;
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
 * 찜기 찌기 화면: 화덕 분류와 같은 배치.
 * 왼쪽 위 [재료], 그 아래 불꽃(아래에 열원이 있어야 한다는 뜻), 가운데 화살표, 오른쪽 [결과],
 * 위에 쓰는 물의 양, 아래에 찌는 시간(초). 화살표는 레시피의 processing_time 동안 한 번 차오른다.
 */
public class SteamingCategory extends AbstractRecipeCategory<RecipeHolder<SteamingRecipe>> {
    public static final RecipeType<RecipeHolder<SteamingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("steaming"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".steaming";
    static final String WATER_KEY = "jei." + FarmersElation.MOD_ID + ".steaming.water";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 54;
    /** 불꽃 그림이 한 번 다 타는 시간. 장식일 뿐이다 (열원은 연료를 쓰지 않는다). */
    private static final int FLAME_TICKS = 300;
    /** 한 번 찔 때 쓰는 물. 찜기 블록 엔티티와 같다. */
    private static final int WATER_PER_BATCH = 1;

    public SteamingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.STEAMER.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SteamingRecipe> holder, IFocusGroup focuses) {
        SteamingRecipe recipe = holder.value();
        // SizedIngredient.getItems()는 레시피 개수만큼 담긴 스택을 준다 (감자 2개 등).
        builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addOutputSlot(61, 19)
                .setOutputSlotBackground()
                .addItemStack(recipe.result());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<SteamingRecipe> holder, IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeFlameWidget(FLAME_TICKS).setPosition(1, 20);
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(24, 18);
        builder.addText(Component.translatable(WATER_KEY, WATER_PER_BATCH), WIDTH - 20, 10)
                .setPosition(20, 0)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH - 20, 10)
                .setPosition(20, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
    }
}
