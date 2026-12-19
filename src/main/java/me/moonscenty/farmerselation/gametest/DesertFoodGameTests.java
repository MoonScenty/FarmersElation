package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

/** 사막 작물 요리: 건조대·압착기·보존용 항아리 가공품, 반죽대·화덕 무화과 타르트, 제작대 샐러드·강정·스무디, FD 냄비 요리와 도마 손질. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DesertFoodGameTests {
    private DesertFoodGameTests() {
    }

    private static void assertRecipe(GameTestHelper helper, String id, Item result) {
        var holder = helper.getLevel().getRecipeManager().byKey(FarmersElation.id(id));
        helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
        ItemStack out = holder.get().value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(out.is(result), id + " 결과: " + out);
    }

    private static FoodProperties food(Item item) {
        return new ItemStack(item).get(DataComponents.FOOD);
    }

    /** 말린 대추야자·무화과(건조대), 용과·알로에 주스(압착기), 무화과 잼(보존용 항아리), 무화과 타르트(반죽대 → 화덕). */
    @GameTest(template = "empty_5x4x5")
    public static void desertProcessingRecipes(GameTestHelper helper) {
        assertRecipe(helper, "drying/dried_date", ModItems.DRIED_DATE.get());
        assertRecipe(helper, "drying/dried_fig", ModItems.DRIED_FIG.get());
        assertRecipe(helper, "pressing/dragon_fruit_juice", ModItems.DRAGON_FRUIT_JUICE.get());
        assertRecipe(helper, "pressing/aloe_juice", ModItems.ALOE_JUICE.get());
        assertRecipe(helper, "preserving/fig_jam", ModItems.FIG_JAM.get());
        assertRecipe(helper, "kneading/raw_fig_tart", ModItems.RAW_FIG_TART.get());
        assertRecipe(helper, "baking/fig_tart", ModItems.FIG_TART.get());
        for (Item bottled : List.of(ModItems.DRAGON_FRUIT_JUICE.get(), ModItems.ALOE_JUICE.get(), ModItems.FIG_JAM.get(),
                ModItems.DRAGON_FRUIT_SMOOTHIE.get())) {
            helper.assertTrue(new ItemStack(bottled).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "병이 남는다: " + bottled);
        }
        helper.assertTrue(new ItemStack(ModItems.DRAGON_FRUIT_JUICE.get()).is(Tags.Items.DRINKS_JUICE), "용과 주스는 주스");
        helper.assertTrue(new ItemStack(ModItems.FIG_JAM.get()).is(ItemTags.create(FarmersElation.id("jams"))),
                "무화과 잼은 잼 토스트에 바른다");
        helper.succeed();
    }

    private static CraftResult craft(ServerLevel level, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(3, 3, items);
        RecipeHolder<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElse(null);
        if (recipe == null) {
            return new CraftResult(ItemStack.EMPTY, NonNullList.create());
        }
        return new CraftResult(recipe.value().assemble(grid, level.registryAccess()), recipe.value().getRemainingItems(grid));
    }

    private record CraftResult(ItemStack result, NonNullList<ItemStack> remaining) {
        boolean leaves(Item item) {
            return remaining.stream().anyMatch(s -> s.is(item));
        }
    }

    private static List<ItemStack> grid(ItemStack... items) {
        ItemStack[] cells = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            cells[i] = i < items.length ? items[i] : ItemStack.EMPTY;
        }
        return List.of(cells);
    }

    /** 샐러드(그릇), 강정 셋(꿀병의 빈 병이 남음), 스무디 셋(우유 양동이가 빈 양동이로 남음). */
    @GameTest(template = "empty_5x4x5")
    public static void desertCraftedDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CraftResult salad = craft(level, grid(new ItemStack(ModItems.DRAGON_FRUIT.get()), new ItemStack(ModItems.FIG.get()),
                new ItemStack(ModItems.DATE.get()), new ItemStack(Items.MELON_SLICE), new ItemStack(Items.BOWL)));
        helper.assertTrue(salad.result().is(ModItems.DESERT_FRUIT_SALAD.get()), "사막 과일 샐러드: " + salad.result());

        ItemStack dried = new ItemStack(ModItems.DRIED_DATE.get());
        CraftResult bar = craft(level, grid(dried.copy(), dried.copy(), new ItemStack(Items.HONEY_BOTTLE), new ItemStack(Items.WHEAT)));
        helper.assertTrue(bar.result().is(ModItems.DATE_HONEY_BAR.get()) && bar.result().getCount() == 3, "강정 셋: " + bar.result());
        helper.assertTrue(bar.leaves(Items.GLASS_BOTTLE), "꿀병의 빈 병이 남는다: " + bar.remaining());

        ItemStack fruit = new ItemStack(ModItems.DRAGON_FRUIT.get()), bottle = new ItemStack(Items.GLASS_BOTTLE);
        CraftResult smoothie = craft(level, grid(fruit.copy(), fruit.copy(), new ItemStack(Items.MILK_BUCKET), new ItemStack(Items.SUGAR),
                bottle.copy(), bottle.copy(), bottle.copy()));
        helper.assertTrue(smoothie.result().is(ModItems.DRAGON_FRUIT_SMOOTHIE.get()) && smoothie.result().getCount() == 3,
                "스무디 셋: " + smoothie.result());
        helper.assertTrue(smoothie.leaves(Items.BUCKET), "빈 양동이가 남는다: " + smoothie.remaining());
        helper.succeed();
    }

    /** 말린 과일은 생과보다 든든하고 빨리 먹는다. 샐러드는 영양, 타르트는 편안함, 알로에 주스는 화염 저항 1분, 스무디는 신속 30초. */
    @GameTest(template = "empty_5x4x5")
    public static void desertFoodEffects(GameTestHelper helper) {
        helper.assertTrue(food(ModItems.DRIED_DATE.get()).nutrition() > food(ModItems.DATE.get()).nutrition(), "말린 대추야자가 더 든든하다");
        helper.assertTrue(food(ModItems.DRIED_FIG.get()).nutrition() > food(ModItems.FIG.get()).nutrition(), "말린 무화과가 더 든든하다");
        helper.assertTrue(food(ModItems.DRIED_FIG.get()).eatDurationTicks() < food(ModItems.FIG.get()).eatDurationTicks(), "말린 무화과는 빨리 먹는다");
        helper.assertTrue(food(ModItems.DESERT_FRUIT_SALAD.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.NOURISHMENT)),
                "샐러드는 영양 공급");
        helper.assertTrue(new ItemStack(ModItems.DESERT_FRUIT_SALAD.get()).getCraftingRemainingItem().is(Items.BOWL), "샐러드 그릇이 남는다");
        helper.assertTrue(food(ModItems.FIG_TART.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)),
                "타르트는 편안함");
        helper.assertTrue(food(ModItems.ALOE_JUICE.get()).effects().stream()
                        .anyMatch(e -> e.effect().is(MobEffects.FIRE_RESISTANCE) && e.effect().getDuration() == 1200),
                "알로에 주스는 화염 저항 1분");
        helper.assertTrue(food(ModItems.DRAGON_FRUIT_SMOOTHIE.get()).effects().stream()
                        .anyMatch(e -> e.effect().is(MobEffects.MOVEMENT_SPEED) && e.effect().getDuration() == 600),
                "스무디는 신속 30초");
        helper.succeed();
    }

    private static ItemStack fd(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", name)));
    }

    /** 요리 냄비에 재료를 넣었을 때 나오는 요리. 여섯 칸에 재료를 넣고 레시피를 찾는다. */
    private static ItemStack cook(ServerLevel level, ItemStack... ingredients) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < ingredients.length; i++) {
            pot.setStackInSlot(i, ingredients[i]);
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 냄비 요리 셋이 실제 재료로 찾아지고, FD 닭고기 수프와 헷갈리지 않으며, 그릇이 남고 효과가 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void desertPotDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack date = new ItemStack(ModItems.DRIED_DATE.get()), aloe = new ItemStack(ModItems.ALOE.get());
        ItemStack stew = cook(level, new ItemStack(Items.MUTTON), date.copy(), fd("onion"), new ItemStack(Items.CARROT));
        helper.assertTrue(stew.is(ModItems.DATE_MUTTON_STEW.get()), "대추야자 양고기 스튜: " + stew);
        ItemStack soup = cook(level, fd("chicken_cuts"), aloe.copy(), aloe.copy(), fd("onion"));
        helper.assertTrue(soup.is(ModItems.ALOE_CHICKEN_SOUP.get()), "알로에 닭고기 수프: " + soup);
        ItemStack pilaf = cook(level, fd("rice"), date.copy(), new ItemStack(ModItems.DRIED_FIG.get()), fd("onion"));
        helper.assertTrue(pilaf.is(ModItems.DRIED_FRUIT_PILAF.get()), "말린 과일 필라프: " + pilaf);
        ItemStack fdSoup = cook(level, new ItemStack(Items.CHICKEN), new ItemStack(Items.CARROT), fd("cabbage_leaf"), aloe.copy());
        helper.assertTrue(fdSoup.is(fd("chicken_soup").getItem()), "알로에는 FD 닭고기 수프의 채소로도 쓴다: " + fdSoup);

        for (Item dish : List.of(ModItems.DATE_MUTTON_STEW.get(), ModItems.ALOE_CHICKEN_SOUP.get(), ModItems.DRIED_FRUIT_PILAF.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + dish);
            helper.assertTrue(new ItemStack(dish).is(ModTags.Items.MEALS), "FD 식사 태그: " + dish);
        }
        helper.assertTrue(food(ModItems.DATE_MUTTON_STEW.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)),
                "스튜는 편안함");
        helper.assertTrue(food(ModItems.ALOE_CHICKEN_SOUP.get()).effects().stream().anyMatch(e -> e.effect().is(MobEffects.FIRE_RESISTANCE)),
                "알로에 수프는 화염 저항");
        helper.assertTrue(food(ModItems.DRIED_FRUIT_PILAF.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.NOURISHMENT)),
                "필라프는 영양 공급");
        helper.succeed();
    }

    /** 도마에서 야생 사막 작물을 칼로 썰면 심을 것과 염료가 늘 나온다. 음료와 단것은 FD 태그에 든다. */
    @GameTest(template = "empty_5x4x5")
    public static void desertWildCropCutting(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Map<Item, List<Item>> cuts = Map.of(
                ModItems.WILD_DATE.get(), List.of(ModItems.DATE_PIT.get(), Items.BROWN_DYE),
                ModItems.WILD_DRAGON_FRUIT.get(), List.of(ModItems.DRAGON_FRUIT_SEEDS.get(), Items.MAGENTA_DYE),
                ModItems.WILD_FIG.get(), List.of(ModItems.FIG_SEEDS.get(), Items.PURPLE_DYE),
                ModItems.WILD_ALOE.get(), List.of(ModItems.ALOE.get(), Items.GREEN_DYE));
        cuts.forEach((wild, results) -> {
            var input = new CuttingBoardRecipeInput(new ItemStack(wild), fd("iron_knife"));
            var recipe = level.getRecipeManager().getRecipeFor(ModRecipeTypes.CUTTING.get(), input, level);
            helper.assertTrue(recipe.isPresent(), "도마 레시피가 없다: " + wild);
            List<ItemStack> rolled = recipe.get().value().rollResults(level.random, 0, new RecipeWrapper(new ItemStackHandler(1)));
            for (Item result : results) {
                helper.assertTrue(rolled.stream().anyMatch(s -> s.is(result)), wild + " 손질: " + rolled);
            }
        });
        for (Item drink : List.of(ModItems.DRAGON_FRUIT_JUICE.get(), ModItems.ALOE_JUICE.get(), ModItems.DRAGON_FRUIT_SMOOTHIE.get())) {
            helper.assertTrue(new ItemStack(drink).is(ModTags.Items.DRINKS), "FD 음료 태그: " + drink);
        }
        for (Item sweet : List.of(ModItems.DESERT_FRUIT_SALAD.get(), ModItems.FIG_TART.get(), ModItems.DATE_HONEY_BAR.get())) {
            helper.assertTrue(new ItemStack(sweet).is(ModTags.Items.SWEETS), "FD 단것 태그: " + sweet);
        }
        helper.succeed();
    }
}
