package me.moonscenty.farmerselation.compat.jei;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;

/**
 * JEI 연동. JEI가 @JeiPlugin을 찾아 불러 주므로, JEI가 없으면 이 패키지의 클래스는 아예 로드되지 않는다.
 * 레시피는 서버가 보내 준 레시피 목록(클라이언트 월드의 RecipeManager)에서 읽는다.
 */
@JeiPlugin
public class JeiCompat implements IModPlugin {
    private static final ResourceLocation UID = FarmersElation.id("jei_plugin");
    static final String INFO_COMPOST_BIN = "jei." + FarmersElation.MOD_ID + ".info.compost_bin";
    static final String INFO_BUTTER = "jei." + FarmersElation.MOD_ID + ".info.butter";
    static final String INFO_FRESH_CHEESE = "jei." + FarmersElation.MOD_ID + ".info.fresh_cheese_wheel";

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    /** 포도 주스·미숙성 와인·숙성 와인·병입 와인·와인 한 잔은 품종(데이터 컴포넌트)마다 다른 아이템으로 보인다. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        ISubtypeInterpreter<ItemStack> variety = new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return stack.get(ModDataComponents.GRAPE.get());
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                Item grape = stack.get(ModDataComponents.GRAPE.get());
                return grape == null ? "" : BuiltInRegistries.ITEM.getKey(grape).toString();
            }
        };
        registration.registerSubtypeInterpreter(ModItems.GRAPE_JUICE.get(), variety);
        registration.registerSubtypeInterpreter(ModItems.YOUNG_WINE.get(), variety);
        registration.registerSubtypeInterpreter(ModItems.AGED_WINE.get(), variety);
        registration.registerSubtypeInterpreter(ModItems.BOTTLED_WINE.get(), variety);
        registration.registerSubtypeInterpreter(ModItems.GLASS_OF_WINE.get(), variety);
        registration.registerSubtypeInterpreter(ModItems.GRAPE_CUTTING.get(), variety);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new MillingCategory(guiHelper), new KneadingCategory(guiHelper),
                new BakingCategory(guiHelper), new SteamingCategory(guiHelper), new DryingCategory(guiHelper), new JarFermentingCategory(guiHelper), new GrillingCategory(guiHelper), new SmokehouseCategory(guiHelper), new RotisserieCategory(guiHelper), new AgingCategory(guiHelper), new PreservingCategory(guiHelper), new PastaMakingCategory(guiHelper),
                new GrindingCategory(guiHelper), new PressingCategory(guiHelper),
                new FryingCategory(guiHelper), new FermentingCategory(guiHelper),
                new MachineCategory.Churning(guiHelper), new MachineCategory.CheeseMaking(guiHelper), new MachineCategory.Culturing(guiHelper),
                new MachineCategory.Composting(guiHelper), new MachineCategory.HoneyMaking(guiHelper), new MachineCategory.Chilling(guiHelper),
                new MachineCategory.Bottling(guiHelper), new MachineCategory.WineAging(guiHelper));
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
        registration.addRecipes(DryingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.DRYING.get()));
        registration.addRecipes(JarFermentingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.JAR_FERMENTING.get()));
        registration.addRecipes(GrillingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.GRILLING.get()));
        registration.addRecipes(SmokehouseCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.SMOKEHOUSE.get()));
        registration.addRecipes(RotisserieCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.ROTISSERIE.get()));
        registration.addRecipes(AgingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.AGING.get()));
        registration.addRecipes(PastaMakingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.PASTA_MAKING.get()));
        registration.addRecipes(PreservingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.PRESERVING.get()));
        registration.addRecipes(MachineCategory.CHURNING, level.getRecipeManager().getAllRecipesFor(ModRecipes.CHURNING.get()));
        registration.addRecipes(MachineCategory.CHEESE_MAKING, level.getRecipeManager().getAllRecipesFor(ModRecipes.CHEESE_MAKING.get()));
        registration.addRecipes(MachineCategory.CULTURING, level.getRecipeManager().getAllRecipesFor(ModRecipes.CULTURING.get()));
        registration.addRecipes(MachineCategory.COMPOSTING, level.getRecipeManager().getAllRecipesFor(ModRecipes.COMPOSTING.get()));
        registration.addRecipes(MachineCategory.HONEY_MAKING, level.getRecipeManager().getAllRecipesFor(ModRecipes.HONEY_MAKING.get()));
        registration.addRecipes(MachineCategory.CHILLING, level.getRecipeManager().getAllRecipesFor(ModRecipes.CHILLING.get()));
        registration.addRecipes(MachineCategory.BOTTLING, level.getRecipeManager().getAllRecipesFor(ModRecipes.BOTTLING.get()));
        registration.addRecipes(MachineCategory.WINE_AGING, level.getRecipeManager().getAllRecipesFor(ModRecipes.WINE_AGING.get()));
        // 퇴비 상자·버터 제조기·치즈 제조대는 손으로 하는 순서도 설명 쪽지로 알려 준다. 시간과 횟수는 위의 레시피 화면에 나온다.
        registration.addItemStackInfo(new ItemStack(ModItems.COMPOST_BIN.get()), Component.translatable(INFO_COMPOST_BIN));
        registration.addItemStackInfo(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.ORGANIC_COMPOST.get()), Component.translatable(INFO_COMPOST_BIN));
        registration.addItemStackInfo(new ItemStack(ModItems.BUTTER.get()), Component.translatable(INFO_BUTTER));
        registration.addItemStackInfo(new ItemStack(ModItems.FRESH_CHEESE_WHEEL.get()), Component.translatable(INFO_FRESH_CHEESE));
        registration.addRecipes(GrindingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get()));
        registration.addRecipes(PressingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.PRESSING.get()));
        registration.addRecipes(FryingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.FRYING.get()));
        registration.addRecipes(FermentingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ModRecipes.FERMENTING.get()));
    }

    /** 맷돌·반죽대·화덕·찜기·건조대·절구·압착기·튀김솥·발효통을 U(용도)로 보면 각자의 레시피가 나온다. */
    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModItems.MILLSTONE.get(), MillingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.KNEADING_BOARD.get(), KneadingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.BAKING_OVEN.get(), BakingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.STEAMER.get(), SteamingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.DRYING_RACK.get(), DryingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.FERMENTATION_JAR.get(), JarFermentingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.SMOKEHOUSE.get(), SmokehouseCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.ROTISSERIE.get(), RotisserieCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.AGING_RACK.get(), AgingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.PRESERVING_JAR.get(), PreservingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.PASTA_MAKER.get(), PastaMakingCategory.TYPE);
        // 석쇠는 양념 고기 굽기와 함께 모닥불 레시피도 (절반 시간에) 굽는다.
        registration.addRecipeCatalyst(ModItems.GRILL.get(), GrillingCategory.TYPE, mezz.jei.api.constants.RecipeTypes.CAMPFIRE_COOKING);
        registration.addRecipeCatalyst(ModItems.MORTAR.get(), GrindingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.FOOD_PRESS.get(), PressingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.DEEP_FRYER.get(), FryingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.FERMENTATION_VAT.get(), FermentingCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.BUTTER_CHURN.get(), MachineCategory.CHURNING);
        registration.addRecipeCatalyst(ModItems.CHEESE_STATION.get(), MachineCategory.CHEESE_MAKING);
        registration.addRecipeCatalyst(ModItems.YEAST_CULTIVATOR.get(), MachineCategory.CULTURING);
        registration.addRecipeCatalyst(ModItems.COMPOST_BIN.get(), MachineCategory.COMPOSTING);
        registration.addRecipeCatalyst(ModItems.ENDER_HIVE.get(), MachineCategory.HONEY_MAKING);
        registration.addRecipeCatalyst(ModItems.WINE_COOLER.get(), MachineCategory.CHILLING);
        registration.addRecipeCatalyst(ModItems.BOTTLING_STATION.get(), MachineCategory.BOTTLING);
        registration.addRecipeCatalyst(ModItems.OAK_AGING_BARREL.get(), MachineCategory.WINE_AGING);
        registration.addRecipeCatalyst(ModItems.BIRCH_AGING_BARREL.get(), MachineCategory.WINE_AGING);
        registration.addRecipeCatalyst(ModItems.DARK_OAK_AGING_BARREL.get(), MachineCategory.WINE_AGING);
        registration.addRecipeCatalyst(ModItems.CRIMSON_AGING_BARREL.get(), MachineCategory.WINE_AGING);
        registration.addRecipeCatalyst(ModItems.WARPED_AGING_BARREL.get(), MachineCategory.WINE_AGING);
        registration.addRecipeCatalyst(ModItems.CRYSTAL_AGING_BARREL.get(), MachineCategory.WINE_AGING);
    }

    /** 요리책을 펴는 키가 JEI의 아이템 목록과 즐겨찾기 위에서도 듣게 한다. */
    @Override
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
        me.moonscenty.farmerselation.client.GuideKeys.setElsewhere(() -> {
            ItemStack listed = runtime.getIngredientListOverlay().getIngredientUnderMouse(mezz.jei.api.constants.VanillaTypes.ITEM_STACK);
            ItemStack kept = listed != null ? listed
                    : runtime.getBookmarkOverlay().getIngredientUnderMouse(mezz.jei.api.constants.VanillaTypes.ITEM_STACK);
            return kept == null ? ItemStack.EMPTY : kept;
        });
    }

    @Override
    public void onRuntimeUnavailable() {
        me.moonscenty.farmerselation.client.GuideKeys.setElsewhere(() -> ItemStack.EMPTY);
    }
}
