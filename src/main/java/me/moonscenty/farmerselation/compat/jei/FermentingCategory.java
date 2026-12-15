package me.moonscenty.farmerselation.compat.jei;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/**
 * 발효통 발효 화면: 왼쪽 위 [액체], 그 아래 [효모], 가운데 화살표, 오른쪽 [결과], 아래에 발효 시간(초)과 최대 병 수.
 * 품종 음료(포도 주스)는 품종별로 돌아가며 보여 주고, 결과도 같은 품종으로 맞춰 바뀐다.
 */
public class FermentingCategory extends AbstractRecipeCategory<RecipeHolder<FermentingRecipe>> {
    public static final RecipeType<RecipeHolder<FermentingRecipe>> TYPE =
            RecipeType.createRecipeHolderType(FarmersElation.id("fermenting"));

    static final String TITLE_KEY = "jei." + FarmersElation.MOD_ID + ".fermenting";
    static final String BOTTLES_KEY = "jei." + FarmersElation.MOD_ID + ".fermenting.bottles";

    private static final int WIDTH = 82;
    private static final int HEIGHT = 54;

    public FermentingCategory(IGuiHelper guiHelper) {
        super(TYPE, Component.translatable(TITLE_KEY), guiHelper.createDrawableItemLike(ModItems.FERMENTATION_VAT.get()),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<FermentingRecipe> holder, IFocusGroup focuses) {
        FermentingRecipe recipe = holder.value();
        List<ItemStack> inputs = new ArrayList<>();
        for (ItemStack stack : recipe.ingredient().getItems()) {
            if (stack.getItem() instanceof GrapeDrinkItem) {
                for (var vine : ModBlocks.GRAPE_VINES) {
                    inputs.add(GrapeDrinkItem.of(stack.getItem(), vine.get().getGrape()));
                }
            } else {
                inputs.add(stack);
            }
        }
        var registries = Minecraft.getInstance().level.registryAccess();
        List<ItemStack> outputs = inputs.stream()
                .map(stack -> recipe.assemble(new SingleRecipeInput(stack), registries))
                .toList();
        IIngredientAcceptor<?> input = builder.addInputSlot(1, 1)
                .setStandardSlotBackground()
                .addItemStacks(inputs);
        if (recipe.needsStarter()) {
            builder.addInputSlot(1, 37)
                    .setStandardSlotBackground()
                    .addIngredients(recipe.starter());
        }
        IIngredientAcceptor<?> output = builder.addOutputSlot(61, 19)
                .setOutputSlotBackground()
                .addItemStacks(outputs);
        builder.createFocusLink(input, output);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<FermentingRecipe> holder, IFocusGroup focuses) {
        int ticks = holder.value().processingTime();
        builder.addAnimatedRecipeArrowWidget(ticks).setPosition(24, 18);
        builder.addText(Component.translatable(BOTTLES_KEY, FermentationVatBlockEntity.MAX_BOTTLES), WIDTH - 20, 10)
                .setPosition(20, 0)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
        builder.addText(Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks)), WIDTH - 20, 10)
                .setPosition(20, HEIGHT - 10)
                .setTextAlignment(HorizontalAlignment.RIGHT)
                .setColor(0xFF808080);
    }
}
