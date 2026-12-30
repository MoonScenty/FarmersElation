package me.moonscenty.farmerselation.guide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.BottlingRecipe;
import me.moonscenty.farmerselation.recipe.CheeseMakingRecipe;
import me.moonscenty.farmerselation.recipe.CulturingRecipe;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.recipe.FryingRecipe;
import me.moonscenty.farmerselation.recipe.GrindingRecipe;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
import me.moonscenty.farmerselation.recipe.MillingRecipe;
import me.moonscenty.farmerselation.recipe.PressingRecipe;
import me.moonscenty.farmerselation.recipe.SteamingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/**
 * 책에 그리는 제작법 하나.
 *
 * @param station 만드는 곳
 * @param columns 재료를 격자로 놓을 때의 열 수. 0이면 한 줄로 늘어놓는다.
 * @param inputs  칸마다 놓을 수 있는 것. 빈칸은 비어 있다.
 * @param hints   재료마다 덧붙일 말. 없으면 null이다.
 */
public record GuideRecipe(ItemStack station, int columns, List<List<ItemStack>> inputs, List<Component> hints,
        List<ItemStack> outputs) {
    private static final int GRID = 3;
    private static Map<RecipeType<?>, Supplier<? extends Item>> stations;

    /** 이 아이템이 나오는 제작법. 손으로 만드는 것이 앞에 온다. */
    public static List<GuideRecipe> find(RecipeManager recipes, HolderLookup.Provider registries, Item item) {
        return recipes.getRecipes().stream()
                .filter(holder -> getStation(holder.value()) != null)
                .filter(holder -> getOutputs(holder.value(), registries).stream().anyMatch(stack -> stack.is(item)))
                .sorted(Comparator.comparing((RecipeHolder<?> holder) -> !isCrafting(holder.value()))
                        .thenComparing(RecipeHolder::id))
                .map(holder -> of(holder.value(), registries)).toList();
    }

    /** 이 아이템을 재료로 만드는 것. 책에서 한 항목으로 묶인 것은 하나만 싣는다. */
    public static List<Item> findUses(RecipeManager recipes, HolderLookup.Provider registries, Item item) {
        ItemStack stack = new ItemStack(item);
        Map<Object, Item> uses = new LinkedHashMap<>();
        recipes.getRecipes().stream()
                .filter(holder -> getStation(holder.value()) != null)
                .filter(holder -> getIngredients(holder.value()).stream().anyMatch(each -> each.test(stack)))
                .sorted(Comparator.comparing((RecipeHolder<?> holder) -> !isCrafting(holder.value()))
                        .thenComparing(RecipeHolder::id))
                .flatMap(holder -> getOutputs(holder.value(), registries).stream())
                .map(ItemStack::getItem).filter(made -> made != item)
                .forEach(made -> {
                    GuideEntry entry = GuideBook.find(made);
                    uses.putIfAbsent(entry == null ? made : entry, made);
                });
        return List.copyOf(uses.values());
    }

    /** 재료를 찾을 때 쓰는 것. 그릇과 도구는 빼지만 효모·응고제처럼 함께 넣는 것은 넣는다. */
    private static List<Ingredient> getIngredients(Recipe<?> recipe) {
        return switch (recipe) {
            case BottlingRecipe bottling -> List.of(bottling.ingredient(), bottling.bottle(), bottling.cork());
            case CheeseMakingRecipe cheese -> List.of(cheese.ingredient(), cheese.coagulant());
            case CulturingRecipe culturing -> List.of(culturing.starter(), culturing.ingredient());
            case FermentingRecipe fermenting -> List.of(fermenting.ingredient(), fermenting.starter());
            case PressingRecipe pressing -> List.of(pressing.ingredient().ingredient(), pressing.container());
            default -> recipe.getIngredients();
        };
    }

    /** 칸마다 그릴 것. 여러 개가 드는 재료는 그 수만큼 쌓아 그린다. */
    private static List<List<ItemStack>> getInputs(Recipe<?> recipe) {
        return switch (recipe) {
            case FryingRecipe frying -> List.of(sized(frying.ingredient()));
            case GrindingRecipe grinding -> List.of(sized(grinding.ingredient()));
            case MillingRecipe milling -> List.of(sized(milling.ingredient()));
            case SteamingRecipe steaming -> List.of(sized(steaming.ingredient()));
            case KneadingRecipe kneading -> kneading.ingredients().stream().map(GuideRecipe::sized).toList();
            case PressingRecipe pressing -> List.of(sized(pressing.ingredient()), items(pressing.container()));
            case CuttingBoardRecipe cutting -> Stream.concat(cutting.getIngredients().stream(), Stream.of(cutting.getTool()))
                    .map(GuideRecipe::items).toList();
            case CookingPotRecipe cooking -> {
                List<List<ItemStack>> inputs = new ArrayList<>(cooking.getIngredients().stream().map(GuideRecipe::items).toList());
                if (!cooking.getOutputContainer().isEmpty())
                    inputs.add(List.of(cooking.getOutputContainer()));
                yield inputs;
            }
            default -> getIngredients(recipe).stream().map(GuideRecipe::items).toList();
        };
    }

    private static List<ItemStack> sized(SizedIngredient ingredient) {
        return Arrays.asList(ingredient.getItems());
    }

    private static List<ItemStack> items(Ingredient ingredient) {
        return Arrays.asList(ingredient.getItems());
    }

    private static boolean isCrafting(Recipe<?> recipe) {
        return recipe.getType() == RecipeType.CRAFTING;
    }

    private static List<ItemStack> getOutputs(Recipe<?> recipe, HolderLookup.Provider registries) {
        // 지도 복사처럼 재료를 보고 결과를 정하는 것은 만드는 방법으로 싣지 않는다.
        if (recipe instanceof CustomRecipe)
            return List.of();
        if (recipe instanceof CuttingBoardRecipe cutting)
            return cutting.getResults();
        ItemStack result = recipe.getResultItem(registries);
        return result.isEmpty() ? List.of() : List.of(result);
    }

    private static GuideRecipe of(Recipe<?> recipe, HolderLookup.Provider registries) {
        List<List<ItemStack>> inputs = getInputs(recipe);
        int columns = recipe instanceof ShapedRecipe shaped ? shaped.getWidth()
                : isCrafting(recipe) || recipe instanceof CookingPotRecipe ? Math.min(GRID, inputs.size()) : 0;
        List<Component> hints = new ArrayList<>();
        if (recipe instanceof CuttingBoardRecipe)
            inputs.forEach(input -> hints.add(hints.size() == inputs.size() - 1 ? hint("tool") : null));
        if (recipe instanceof CookingPotRecipe cooking && !cooking.getOutputContainer().isEmpty())
            inputs.forEach(input -> hints.add(hints.size() == inputs.size() - 1 ? hint("container") : null));
        return new GuideRecipe(new ItemStack(getStation(recipe)), columns, inputs, hints, getOutputs(recipe, registries));
    }

    private static Component hint(String key) {
        return Component.translatable(FarmersElation.MOD_ID + ".guide.hint." + key);
    }

    /** 만드는 곳. 책이 모르는 다른 모드의 제작법이면 null */
    static Item getStation(Recipe<?> recipe) {
        if (stations == null) {
            Map<RecipeType<?>, Supplier<? extends Item>> map = new HashMap<>();
            map.put(RecipeType.CRAFTING, () -> Items.CRAFTING_TABLE);
            map.put(RecipeType.SMELTING, () -> Items.FURNACE);
            map.put(RecipeType.SMOKING, () -> Items.SMOKER);
            map.put(RecipeType.CAMPFIRE_COOKING, () -> Items.CAMPFIRE);
            map.put(RecipeType.STONECUTTING, () -> Items.STONECUTTER);
            map.put(ModRecipeTypes.COOKING.get(), () -> vectorwing.farmersdelight.common.registry.ModItems.COOKING_POT.get());
            map.put(ModRecipeTypes.CUTTING.get(), () -> vectorwing.farmersdelight.common.registry.ModItems.CUTTING_BOARD.get());
            map.put(ModRecipes.MILLING.get(), ModItems.MILLSTONE);
            map.put(ModRecipes.KNEADING.get(), ModItems.KNEADING_BOARD);
            map.put(ModRecipes.BAKING.get(), ModItems.BAKING_OVEN);
            map.put(ModRecipes.STEAMING.get(), ModItems.STEAMER);
            map.put(ModRecipes.DRYING.get(), ModItems.DRYING_RACK);
            map.put(ModRecipes.JAR_FERMENTING.get(), ModItems.FERMENTATION_JAR);
            map.put(ModRecipes.GRILLING.get(), ModItems.GRILL);
            map.put(ModRecipes.SMOKEHOUSE.get(), ModItems.SMOKEHOUSE);
            map.put(ModRecipes.ROTISSERIE.get(), ModItems.ROTISSERIE);
            map.put(ModRecipes.AGING.get(), ModItems.AGING_RACK);
            map.put(ModRecipes.PASTA_MAKING.get(), ModItems.PASTA_MAKER);
            map.put(ModRecipes.PRESERVING.get(), ModItems.PRESERVING_JAR);
            map.put(ModRecipes.GRINDING.get(), ModItems.MORTAR);
            map.put(ModRecipes.PRESSING.get(), ModItems.FOOD_PRESS);
            map.put(ModRecipes.FRYING.get(), ModItems.DEEP_FRYER);
            map.put(ModRecipes.FERMENTING.get(), ModItems.FERMENTATION_VAT);
            map.put(ModRecipes.CHURNING.get(), ModItems.BUTTER_CHURN);
            map.put(ModRecipes.CHEESE_MAKING.get(), ModItems.CHEESE_STATION);
            map.put(ModRecipes.CULTURING.get(), ModItems.YEAST_CULTIVATOR);
            map.put(ModRecipes.COMPOSTING.get(), ModItems.COMPOST_BIN);
            map.put(ModRecipes.HONEY_MAKING.get(), ModItems.ENDER_HIVE);
            map.put(ModRecipes.WINE_AGING.get(), ModItems.OAK_AGING_BARREL);
            map.put(ModRecipes.BOTTLING.get(), ModItems.BOTTLING_STATION);
            map.put(ModRecipes.CHILLING.get(), ModItems.WINE_COOLER);
            stations = Map.copyOf(map);
        }
        Supplier<? extends Item> station = stations.get(recipe.getType());
        return station == null ? null : station.get();
    }
}
