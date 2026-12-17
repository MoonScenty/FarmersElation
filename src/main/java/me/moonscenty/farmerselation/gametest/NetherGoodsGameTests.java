package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.recipe.JarFermentingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 네더 가공품 (설계 문서 6.4): 화산 소금, 재밀가루, 마그마 시럽, 진홍빛 잼, 진홍빛 식초, 네더 식용유, 영혼 효모. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherGoodsGameTests {
    private NetherGoodsGameTests() {
    }

    private static void assertRecipe(GameTestHelper helper, String id, Item result) {
        var holder = helper.getLevel().getRecipeManager().byKey(FarmersElation.id(id));
        helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
        ItemStack out = holder.get().value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(out.is(result), id + " 결과: " + out);
    }

    private static ItemStack craft(ServerLevel level, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(items.size() > 4 ? 3 : 2, items.size() > 4 ? 3 : 2, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 맷돌·반죽대·보존용 항아리·압착기 레시피가 있고, 병·항아리 가공품은 쓰고 나면 유리병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherGoodsRecipes(GameTestHelper helper) {
        for (var entry : Map.of("milling/volcanic_salt", ModItems.VOLCANIC_SALT.get(),
                "milling/ash_flour", ModItems.ASH_FLOUR.get(),
                "preserving/magma_syrup", ModItems.MAGMA_SYRUP.get(),
                "preserving/crimson_jam", ModItems.CRIMSON_JAM.get(),
                "jar_fermenting/crimson_vinegar", ModItems.CRIMSON_VINEGAR.get(),
                "pressing/nether_cooking_oil", ModItems.NETHER_COOKING_OIL.get(),
                "kneading/ash_flour_dough", vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get()).entrySet()) {
            assertRecipe(helper, entry.getKey(), entry.getValue());
        }
        for (Item bottled : List.of(ModItems.MAGMA_SYRUP.get(), ModItems.CRIMSON_JAM.get(), ModItems.CRIMSON_VINEGAR.get(),
                ModItems.NETHER_COOKING_OIL.get())) {
            helper.assertTrue(new ItemStack(bottled).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), bottled + "은 유리병이 남는다");
        }
        helper.succeed();
    }

    /** 진홍빛 식초는 진홍포도 주스만 삭힌다. 다른 품종 주스는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonVinegarNeedsCrimsonGrapeJuice(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(FarmersElation.id("jar_fermenting/crimson_vinegar")).orElseThrow();
        JarFermentingRecipe vinegar = (JarFermentingRecipe) recipe.value();
        helper.assertTrue(vinegar.ingredient().test(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.CRIMSON_GRAPE.get())),
                "진홍포도 주스는 식초가 된다");
        helper.assertFalse(vinegar.ingredient().test(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.SOUL_GRAPE.get())),
                "영혼포도 주스는 식초가 안 된다");
        helper.succeed();
    }

    /** 영혼 효모는 효모 대신 와인 발효를 시작하고, 네더 식용유는 튀김솥 기름이 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulYeastAndNetherOilWork(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(FarmersElation.id("fermenting/young_wine")).orElseThrow();
        FermentingRecipe wine = (FermentingRecipe) recipe.value();
        helper.assertTrue(wine.starter().test(new ItemStack(ModItems.SOUL_YEAST.get())), "영혼 효모로 와인을 띄운다");
        helper.assertTrue(wine.starter().test(new ItemStack(ModItems.YEAST.get())), "효모도 그대로 된다");
        helper.assertTrue(DeepFryerBlockEntity.isCookingOil(new ItemStack(ModItems.NETHER_COOKING_OIL.get())), "네더 식용유는 튀김 기름");

        ServerLevel level = helper.getLevel();
        ItemStack yeast = craft(level, List.of(new ItemStack(ModItems.GHOST_MUSHROOM.get()), new ItemStack(ModItems.SOUL_SUGAR.get()),
                new ItemStack(ModItems.ASH_WHEAT.get()), ItemStack.EMPTY));
        helper.assertTrue(yeast.is(ModItems.SOUL_YEAST.get()) && yeast.getCount() == 2, "영혼 효모 2: " + yeast);
        helper.succeed();
    }

    /** 진홍빛 잼·마그마 시럽은 잼처럼 토스트에 바르고, 뒤틀린 오이는 식초와 소금으로 절인다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherJamsAndPickles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item jam : List.of(ModItems.CRIMSON_JAM.get(), ModItems.MAGMA_SYRUP.get())) {
            helper.assertTrue(new ItemStack(jam).is(net.minecraft.tags.ItemTags.create(FarmersElation.id("jams"))), jam + "은 잼 태그");
        }
        ItemStack pickle = craft(level, List.of(new ItemStack(ModItems.WARPED_CUCUMBER.get()), new ItemStack(ModItems.WARPED_CUCUMBER.get()),
                new ItemStack(ModItems.CRIMSON_VINEGAR.get()), new ItemStack(ModItems.VOLCANIC_SALT.get())));
        helper.assertTrue(pickle.is(ModItems.WARPED_PICKLE.get()) && pickle.getCount() == 2, "뒤틀린 오이 절임 2: " + pickle);
        helper.assertTrue(new ItemStack(ModItems.WARPED_PICKLE.get()).has(net.minecraft.core.component.DataComponents.FOOD), "먹는다");
        helper.succeed();
    }
}
