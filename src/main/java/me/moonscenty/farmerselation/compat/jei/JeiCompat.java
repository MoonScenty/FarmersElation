package me.moonscenty.farmerselation.compat.jei;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI 연동. JEI가 @JeiPlugin을 찾아 불러 주므로, JEI가 없으면 이 패키지의 클래스는 아예 로드되지 않는다.
 * 레시피는 서버가 보내 준 레시피 목록(클라이언트 월드의 RecipeManager)에서 읽는다.
 */
@JeiPlugin
public class JeiCompat implements IModPlugin {
    private static final ResourceLocation UID = FarmersElation.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new MillingCategory(guiHelper), new KneadingCategory(guiHelper),
                new BakingCategory(guiHelper), new SteamingCategory(guiHelper),
                new GrindingCategory(guiHelper), new PressingCategory(guiHelper),
                new FryingCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        registration.addRecipes(MillingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.MILLING.get()));
        registration.addRecipes(KneadingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.KNEADING.get()));
        registration.addRecipes(BakingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.BAKING.get()));
        registration.addRecipes(SteamingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.STEAMING.get()));
        registration.addRecipes(GrindingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get()));
        registration.addRecipes(PressingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.PRESSING.get()));
        registration.addRecipes(FryingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.FRYING.get()));
    }

    /** 맷돌·반죽대·화덕·찜기·절구·압착기·튀김솥을 U(용도)로 보면 각자의 레시피가 나온다. */
    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModItems.MILLSTONE.get(), MillingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.KNEADING_BOARD.get(), KneadingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.BAKING_OVEN.get(), BakingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.STEAMER.get(), SteamingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.MORTAR.get(), GrindingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.FOOD_PRESS.get(), PressingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.DEEP_FRYER.get(), FryingCategory.TYPE);
    }
}
