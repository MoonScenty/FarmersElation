package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 중간 식재료 스물셋과 그것을 쓰는 요리 여덟 (설계 문서 10장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MiddleIngredientGameTests {
    private MiddleIngredientGameTests() {
    }

    private static List<Item> ingredients() {
        return Stream.of(ModItems.YOGURT, ModItems.CONDENSED_MILK, ModItems.MOZZARELLA, ModItems.CHEDDAR, ModItems.CORNMEAL, ModItems.POTATO_STARCH,
                ModItems.BARLEY_FLOUR, ModItems.COOKIE_DOUGH, ModItems.UDON_NOODLES, ModItems.RAMEN_NOODLES, ModItems.SOMYEON, ModItems.CORN_OIL,
                ModItems.PEANUT_OIL, ModItems.BARBECUE_SAUCE, ModItems.CHILI_SAUCE, ModItems.SALAMI, ModItems.FRUIT_PUREE, ModItems.HERB_POWDER,
                ModItems.COCOA_BUTTER, ModItems.VANILLA_CREAM, ModItems.SOY_MILK, ModItems.FRIED_TOFU, ModItems.SOYBEAN_FLOUR)
                .map(item -> (Item) item.get()).toList();
    }

    private static ItemStack made(GameTestHelper helper, String recipe) {
        ServerLevel level = helper.getLevel();
        return level.getRecipeManager().byKey(FarmersElation.id(recipe)).orElseThrow(() -> new IllegalStateException("레시피가 없다: " + recipe))
                .value().getResultItem(level.registryAccess());
    }

    private static void is(GameTestHelper helper, ItemStack made, Item result, int count) {
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개여야 한다: " + made);
    }

    private static void cooks(GameTestHelper helper, Item result, int count, Item... items) {
        ServerLevel level = helper.getLevel();
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < items.length; i++) {
            pot.setStackInSlot(i, new ItemStack(items[i]));
        }
        is(helper, level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY), result, count);
    }

    private static void crafts(GameTestHelper helper, Item result, int count, int bottles, Item... items) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = CraftingInput.of(3, 3, IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value();
        is(helper, recipe.assemble(grid, level.registryAccess()), result, count);
        helper.assertTrue(recipe.getRemainingItems(grid).stream().filter(s -> s.is(Items.GLASS_BOTTLE)).count() == bottles, "남는 병 " + bottles + ": " + result);
    }

    private static boolean uses(RecipeHolder<?> recipe, Item item) {
        return recipe.value().getIngredients().stream().anyMatch(i -> !i.isEmpty() && i.test(new ItemStack(item)));
    }

    /** 스물세 가지 모두 만드는 레시피와 쓰는 레시피가 하나씩은 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyIngredientHasASourceAndAUse(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var recipes = level.getRecipeManager().getRecipes();
        List<String> problems = new ArrayList<>();
        for (Item item : ingredients()) {
            if (recipes.stream().noneMatch(r -> r.value().getResultItem(level.registryAccess()).is(item))) {
                problems.add(item + " 만들 수 없음");
            }
            if (recipes.stream().noneMatch(r -> uses(r, item))) {
                problems.add(item + " 쓸 곳 없음");
            }
        }
        helper.assertTrue(ingredients().size() == 23 && problems.isEmpty(), String.join(", ", problems));
        helper.succeed();
    }

    /** 가공 장비로 만드는 재료의 결과와 개수. */
    @GameTest(template = "empty_5x4x5")
    public static void machinesMakeIngredients(GameTestHelper helper) {
        is(helper, made(helper, "milling/cornmeal"), ModItems.CORNMEAL.get(), 2);
        is(helper, made(helper, "milling/potato_starch"), ModItems.POTATO_STARCH.get(), 2);
        is(helper, made(helper, "milling/barley_flour"), ModItems.BARLEY_FLOUR.get(), 2);
        is(helper, made(helper, "milling/soybean_flour"), ModItems.SOYBEAN_FLOUR.get(), 2);
        is(helper, made(helper, "kneading/udon_noodles"), ModItems.UDON_NOODLES.get(), 3);
        is(helper, made(helper, "drying/somyeon"), ModItems.SOMYEON.get(), 1);
        is(helper, made(helper, "drying/salami"), ModItems.SALAMI.get(), 1);
        is(helper, made(helper, "jar_fermenting/yogurt"), ModItems.YOGURT.get(), 1);
        is(helper, made(helper, "cutting/cheddar"), ModItems.CHEDDAR.get(), 4);
        is(helper, made(helper, "pressing/cocoa_butter"), ModItems.COCOA_BUTTER.get(), 1);
        is(helper, made(helper, "pressing/soy_milk"), ModItems.SOY_MILK.get(), 1);
        is(helper, made(helper, "frying/fried_tofu"), ModItems.FRIED_TOFU.get(), 1);
        is(helper, made(helper, "baking/cookie"), Items.COOKIE, 3);
        is(helper, made(helper, "steaming/barley_cake"), ModItems.BARLEY_CAKE.get(), 1);
        for (Item oil : List.of(ModItems.CORN_OIL.get(), ModItems.PEANUT_OIL.get())) {
            helper.assertTrue(new ItemStack(oil).is(DeepFryerBlockEntity.COOKING_OILS), "튀김솥에 붓는 기름: " + oil);
        }
        helper.succeed();
    }

    /** 절구는 한 재료에 레시피가 하나뿐이다: 과일은 퓌레, 허브는 가루, 영혼·공허 베리는 그대로 설탕. */
    @GameTest(template = "empty_5x4x5")
    public static void mortarRecipesDoNotOverlap(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var grinding = level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get());
        for (Item item : BuiltInRegistries.ITEM) {
            var matching = grinding.stream().filter(r -> uses(r, item)).map(r -> r.id().getPath()).toList();
            helper.assertTrue(matching.size() <= 1, "절구 레시피가 겹친다: " + item + " " + matching);
        }
        for (var pair : List.of(List.of(Items.APPLE, "fruit_puree"), List.of(ModItems.STRAWBERRY.get(), "fruit_puree"), List.of(ModItems.PEACH.get(), "fruit_puree"),
                List.of(ModItems.BASIL.get(), "herb_powder"), List.of(ModItems.SOUL_BERRY.get(), "soul_sugar"), List.of(ModItems.VOID_BERRY.get(), "void_sugar"))) {
            helper.assertTrue(grinding.stream().anyMatch(r -> r.id().getPath().equals("grinding/" + pair.get(1)) && uses(r, (Item) pair.get(0))), pair + "");
        }
        helper.succeed();
    }

    /** 요리 냄비와 제작대로 만드는 재료와 요리. 초콜릿은 코코아 버터로도 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void ingredientsBecomeDishes(GameTestHelper helper) {
        Item milk = vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get();
        Item tomato = vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get();
        cooks(helper, ModItems.CONDENSED_MILK.get(), 1, milk, milk, Items.SUGAR, Items.SUGAR);
        cooks(helper, ModItems.MOZZARELLA.get(), 4, ModItems.FRESH_CHEESE_WHEEL.get());
        cooks(helper, ModItems.BARBECUE_SAUCE.get(), 2, ModItems.KETCHUP.get(), ModItems.SOY_SAUCE.get(), Items.SUGAR, ModItems.BLACK_PEPPER.get());
        cooks(helper, ModItems.CHILI_SAUCE.get(), 1, ModItems.CHILI_PEPPER.get(), ModItems.CHILI_PEPPER.get(), tomato, ModItems.GARLIC.get(), Items.SUGAR);
        cooks(helper, ModItems.CHOCOLATE.get(), 3, Items.COCOA_BEANS, ModItems.COCOA_BUTTER.get(), Items.SUGAR, milk);
        cooks(helper, ModItems.CHOCOLATE.get(), 2, Items.COCOA_BEANS, Items.COCOA_BEANS, ModItems.BUTTER.get(), Items.SUGAR, milk);
        cooks(helper, ModItems.KONGGUKSU.get(), 1, ModItems.SOMYEON.get(), ModItems.SOY_MILK.get(), ModItems.CUCUMBER.get(), ModItems.SESAME.get());
        cooks(helper, ModItems.BIBIM_GUKSU.get(), 1, ModItems.SOMYEON.get(), ModItems.GOCHUJANG.get(), ModItems.CUCUMBER.get(), Items.EGG);
        crafts(helper, ModItems.RAMEN_NOODLES.get(), 3, 0, ModItems.RAW_NOODLES.get(), ModItems.RAW_NOODLES.get(), Items.EGG);
        crafts(helper, ModItems.VANILLA_CREAM.get(), 2, 0, ModItems.WHIPPED_CREAM.get(), ModItems.WHIPPED_CREAM.get(), ModItems.VANILLA_BEAN.get());
        crafts(helper, ModItems.COOKIE_DOUGH.get(), 4, 0, ModItems.WHEAT_FLOUR.get(), ModItems.BUTTER.get(), Items.SUGAR, Items.COCOA_BEANS);
        crafts(helper, ModItems.FRUIT_YOGURT.get(), 1, 1, ModItems.YOGURT.get(), ModItems.FRUIT_PUREE.get(), Items.BOWL);
        crafts(helper, ModItems.CHEESEBURGER.get(), 1, 0, vectorwing.farmersdelight.common.registry.ModItems.HAMBURGER.get(), ModItems.CHEDDAR.get());
        crafts(helper, ModItems.BARBECUE_RIBS.get(), 2, 1, Items.COOKED_PORKCHOP, Items.COOKED_PORKCHOP, ModItems.BARBECUE_SAUCE.get());
        crafts(helper, ModItems.YANGNYEOM_CHICKEN.get(), 2, 1, ModItems.FRIED_CHICKEN.get(), ModItems.FRIED_CHICKEN.get(), ModItems.CHILI_SAUCE.get(), ModItems.GARLIC.get());
        crafts(helper, ModItems.YUBUCHOBAP.get(), 2, 0, vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get(), ModItems.FRIED_TOFU.get(), ModItems.FRIED_TOFU.get());
        crafts(helper, ModItems.INJEOLMI.get(), 2, 0, ModItems.RICE_CAKE.get(), ModItems.RICE_CAKE.get(), ModItems.SOYBEAN_FLOUR.get());
        crafts(helper, ModItems.RAW_SMOKED_MEAT_PIZZA.get(), 1, 0, ModItems.RAW_CHEESE_PIZZA.get(), ModItems.SALAMI.get());
        crafts(helper, ModItems.BATTERED_CHEESE.get(), 1, 0, ModItems.MOZZARELLA.get(), ModItems.WHEAT_FLOUR.get());
        helper.succeed();
    }

    /** 병과 그릇이 남고, 얹은 요리는 바탕 요리보다 든든하다. */
    @GameTest(template = "empty_5x4x5")
    public static void containersAndFoodValues(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item bottled : List.of(ModItems.YOGURT.get(), ModItems.SOY_MILK.get())) {
            ItemStack left = new ItemStack(bottled).finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(left.is(Items.GLASS_BOTTLE), "빈 병이 남는다: " + bottled + " → " + left);
        }
        for (Item bowl : List.of(ModItems.KONGGUKSU.get(), ModItems.FRUIT_YOGURT.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        for (var pair : List.of(List.of(vectorwing.farmersdelight.common.registry.ModItems.HAMBURGER.get(), ModItems.CHEESEBURGER.get()),
                List.of(ModItems.FRIED_CHICKEN.get(), ModItems.YANGNYEOM_CHICKEN.get()), List.of(Items.COOKED_PORKCHOP, ModItems.BARBECUE_RIBS.get()),
                List.of(ModItems.RICE_CAKE.get(), ModItems.INJEOLMI.get()), List.of(ModItems.SAUSAGE.get(), ModItems.SALAMI.get()))) {
            helper.assertTrue(new ItemStack(pair.get(1)).get(DataComponents.FOOD).nutrition() > new ItemStack(pair.get(0)).get(DataComponents.FOOD).nutrition(),
                    pair.get(1) + "는 " + pair.get(0) + "보다 든든해야 한다");
        }
        helper.succeed();
    }
}
