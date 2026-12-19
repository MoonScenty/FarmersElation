package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 라임, 자두, 감, 석류, 망고, 아몬드, 호두, 밤으로 만드는 음식. 나무는 {@link FruitTreeGameTests}에서 본다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NewOrchardFoodGameTests {
    private NewOrchardFoodGameTests() {
    }

    private static <T extends Recipe<SingleRecipeInput>> ItemStack process(ServerLevel level, RecipeType<T> type, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.getRecipeManager().getRecipeFor(type, input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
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

    private static CraftingInput grid(Item... items) {
        return CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
    }

    private static void crafts(GameTestHelper helper, Item result, int count, int bottles, Item... items) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = grid(items);
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value();
        is(helper, recipe.assemble(grid, level.registryAccess()), result, count);
        helper.assertTrue(recipe.getRemainingItems(grid).stream().filter(s -> s.is(Items.GLASS_BOTTLE)).count() == bottles, "남는 병 " + bottles + ": " + result);
    }

    /** 감은 건조대에서 곶감이, 석류 둘은 압착기에서 주스가 된다. 곶감은 감보다 든든하고 빨리 먹는다. */
    @GameTest(template = "empty_5x4x5")
    public static void persimmonDriesAndPomegranatePresses(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var manager = level.getRecipeManager();
        is(helper, process(level, ModRecipes.DRYING.get(), new ItemStack(ModItems.PERSIMMON.get())), ModItems.DRIED_PERSIMMON.get(), 1);
        is(helper, manager.byKey(FarmersElation.id("pressing/pomegranate_juice")).orElseThrow().value().getResultItem(level.registryAccess()), ModItems.POMEGRANATE_JUICE.get(), 1);
        var fresh = new ItemStack(ModItems.PERSIMMON.get()).get(DataComponents.FOOD);
        var dried = new ItemStack(ModItems.DRIED_PERSIMMON.get()).get(DataComponents.FOOD);
        helper.assertTrue(dried.nutrition() > fresh.nutrition() && dried.eatDurationTicks() < fresh.eatDurationTicks(), "곶감은 든든하고 빨리 먹는다");
        helper.succeed();
    }

    /** 세비체는 제작대에서 버무리고 팟타이와 석류 닭고기 조림은 냄비에 익힌다. 모두 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void limeAndPomegranateDishes(GameTestHelper helper) {
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        crafts(helper, ModItems.CEVICHE.get(), 1, 0, Items.COD, Items.SALMON, ModItems.LIME.get(), onion, ModItems.CILANTRO.get(), ModItems.CHILI_PEPPER.get(), Items.BOWL);
        cooks(helper, ModItems.PAD_THAI.get(), 1, ModItems.RICE_NOODLES.get(), Items.EGG, ModItems.PEANUT.get(), ModItems.SOY_SAUCE.get(),
                ModItems.LIME.get(), ModItems.GREEN_ONION.get());
        cooks(helper, ModItems.POMEGRANATE_CHICKEN.get(), 1, Items.CHICKEN, ModItems.POMEGRANATE.get(), ModItems.POMEGRANATE.get(), onion, ModItems.BLACK_PEPPER.get());
        for (Item dish : List.of(ModItems.CEVICHE.get(), ModItems.PAD_THAI.get(), ModItems.POMEGRANATE_CHICKEN.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }

    /** 망고는 주스와 망고 찹쌀밥, 밤은 군밤과 밤밥이 된다. 밥은 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void mangoAndChestnutFoods(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        is(helper, level.getRecipeManager().byKey(FarmersElation.id("pressing/mango_juice")).orElseThrow().value().getResultItem(level.registryAccess()), ModItems.MANGO_JUICE.get(), 1);
        ItemStack chestnut = new ItemStack(ModItems.CHESTNUT.get());
        for (RecipeType<? extends Recipe<SingleRecipeInput>> type : List.<RecipeType<? extends Recipe<SingleRecipeInput>>>of(RecipeType.SMELTING, RecipeType.SMOKING,
                RecipeType.CAMPFIRE_COOKING, ModRecipes.GRILLING.get())) {
            is(helper, process(level, type, chestnut), ModItems.ROASTED_CHESTNUTS.get(), 1);
        }
        Item rice = vectorwing.farmersdelight.common.registry.ModItems.RICE.get();
        cooks(helper, ModItems.MANGO_STICKY_RICE.get(), 1, rice, ModItems.MANGO.get(), vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), Items.SUGAR);
        cooks(helper, ModItems.MANGO_STICKY_RICE.get(), 1, rice, ModItems.MANGO.get(), ModItems.COCONUT_MILK.get(), Items.SUGAR);
        cooks(helper, ModItems.CHESTNUT_RICE.get(), 1, rice, ModItems.CHESTNUT.get(), ModItems.CHESTNUT.get());
        for (Item dish : List.of(ModItems.MANGO_STICKY_RICE.get(), ModItems.CHESTNUT_RICE.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }

    /** 아몬드 쿠키와 호두과자는 빚어 화덕에 굽는다. 견과류는 공용 태그에 든다. */
    @GameTest(template = "empty_5x4x5")
    public static void nutPastriesBake(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        crafts(helper, ModItems.RAW_ALMOND_COOKIE.get(), 4, 0, ModItems.ALMOND.get(), ModItems.ALMOND.get(), ModItems.WHEAT_FLOUR.get(), ModItems.BUTTER.get(), Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_ALMOND_COOKIE.get())), ModItems.ALMOND_COOKIE.get(), 1);
        crafts(helper, ModItems.RAW_WALNUT_PASTRY.get(), 3, 0, ModItems.WALNUT.get(), ModItems.WHEAT_FLOUR.get(), Items.EGG, ModItems.RED_BEAN_PASTE.get());
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_WALNUT_PASTRY.get())), ModItems.WALNUT_PASTRY.get(), 1);
        var nuts = net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "nuts"));
        for (Item nut : List.<Item>of(ModItems.ALMOND.get(), ModItems.WALNUT.get(), ModItems.CHESTNUT.get(), ModItems.PEANUT.get())) {
            helper.assertTrue(new ItemStack(nut).is(nuts), "견과류: " + nut);
        }
        helper.succeed();
    }
}
