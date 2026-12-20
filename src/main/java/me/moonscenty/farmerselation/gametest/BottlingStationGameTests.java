package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineBottleShape;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BottlingStationGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private BottlingStationGameTests() {
    }

    private static ItemStack agedWine(Item grape, WineGrade grade, int count) {
        ItemStack wine = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), grape).copyWithCount(count);
        wine.set(ModDataComponents.WINE_AGE.get(), grade.ticks());
        return wine;
    }

    /** 빈 와인병 → 고급 레드 와인 두 병 → 코르크 → 레버. 병입 레드 와인이 나오고 등급이 고정된다. */
    @GameTest(template = "empty_5x4x5")
    public static void bottlesAgedWineWithCork(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BOTTLING_STATION.get());
        BottlingStationBlockEntity station = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get(), 2));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(station.hasEmptyBottle() && player.getMainHandItem().getCount() == 1, "병은 하나만 선다");

        player.setItemInHand(InteractionHand.MAIN_HAND, agedWine(ModItems.RED_GRAPE.get(), WineGrade.FINE, 3));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(station.getServings() == station.getRequiredServings(), "두 병이면 가득 찬다");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "넘치는 한 병은 남는다");
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 2, "빈 유리병 둘을 돌려받는다");

        player.getInventory().clearContent();
        helper.useBlock(POS, player);
        helper.assertTrue(station.hasEmptyBottle() && station.getServings() == 2, "코르크 없이는 막지 못한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CORK.get(), 20));
        helper.useBlock(POS, player);
        helper.assertTrue(station.getCorks() == BottlingStationBlockEntity.MAX_CORKS, "코르크는 16개까지");
        helper.assertTrue(player.getMainHandItem().getCount() == 4, "남는 코르크는 손에 남는다");

        player.getInventory().clearContent();
        helper.useBlock(POS, player);
        helper.assertTrue(station.hasFinishedBottle(), "레버를 누르면 병입 와인이 된다");
        helper.assertTrue(station.getCorks() == 15, "코르크 하나를 쓴다");

        helper.useBlock(POS, player);
        ItemStack bottled = player.getInventory().getItem(0);
        helper.assertTrue(bottled.is(ModItems.BOTTLED_WINE.get()), "병입 와인을 꺼낸다: " + bottled);
        helper.assertTrue(bottled.get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(), "품종이 이어진다");
        helper.assertTrue(AgedWineItem.grade(bottled) == WineGrade.FINE, "등급이 고정된다");
        helper.assertTrue(bottled.getCraftingRemainingItem().is(ModItems.EMPTY_WINE_BOTTLE.get()), "마시면 빈 와인병");
        helper.assertTrue(station.getBottle().isEmpty(), "고리가 빈다");
        helper.succeed();
    }

    /** 다른 품종은 섞이지 않고, 숙성은 덜 익은 쪽을 따른다. 미숙성 와인과 주스는 병입하지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sameVarietyAndYoungerGradeWins(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BOTTLING_STATION.get());
        BottlingStationBlockEntity station = helper.getBlockEntity(POS);
        helper.assertTrue(!station.canPour(agedWine(ModItems.RED_GRAPE.get(), WineGrade.AGED, 1)), "병이 없으면 못 붓는다");
        station.placeBottle(new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get()));
        helper.assertTrue(!station.canPour(GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), ModItems.RED_GRAPE.get())),
                "미숙성 와인은 병입하지 않는다");
        station.pour(agedWine(ModItems.RED_GRAPE.get(), WineGrade.VINTAGE, 1));
        helper.assertTrue(!station.canPour(agedWine(ModItems.WHITE_GRAPE.get(), WineGrade.VINTAGE, 1)), "다른 품종은 안 된다");
        station.pour(agedWine(ModItems.RED_GRAPE.get(), WineGrade.COMMON, 1));
        helper.assertTrue(WineGrade.of(station.getWineAge()) == WineGrade.COMMON, "덜 익은 쪽 등급을 따른다");
        helper.succeed();
    }

    /** 넣을 수 없을 때 재료를 든 채 눌러도 빈손 동작(레버 누르기, 병 꺼내기)이 일어나지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void heldIngredientsNeverFallThrough(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BOTTLING_STATION.get());
        BottlingStationBlockEntity station = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        station.placeBottle(new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get()));
        station.pour(agedWine(ModItems.RED_GRAPE.get(), WineGrade.AGED, 1));
        station.pour(agedWine(ModItems.RED_GRAPE.get(), WineGrade.AGED, 1));
        station.addCorks(new ItemStack(ModItems.CORK.get(), BottlingStationBlockEntity.MAX_CORKS));

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CORK.get(), 3));
        helper.useBlock(POS, player);
        helper.assertTrue(station.hasEmptyBottle() && station.getCorks() == BottlingStationBlockEntity.MAX_CORKS,
                "코르크가 가득할 때 코르크를 들고 눌러도 레버가 눌리지 않는다");
        player.setItemInHand(InteractionHand.MAIN_HAND, agedWine(ModItems.RED_GRAPE.get(), WineGrade.AGED, 1));
        helper.useBlock(POS, player);
        helper.assertTrue(station.hasEmptyBottle() && player.getMainHandItem().getCount() == 1,
                "와인이 가득할 때 와인을 들고 눌러도 막히지 않는다");

        station.cork();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get()));
        helper.useBlock(POS, player);
        helper.assertTrue(station.hasFinishedBottle(), "빈 와인병을 들고 눌러도 다 된 병이 빠지지 않는다");
        helper.assertTrue(player.getInventory().countItem(ModItems.BOTTLED_WINE.get()) == 0, "손에 들어오지 않는다");
        helper.succeed();
    }

    /** 부수면 병, 부어 둔 와인(숙성 와인 병으로), 코르크가 떨어진다. 와인이 든 빈 병은 웅크려도 꺼내지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingReturnsEverything(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BOTTLING_STATION.get());
        BottlingStationBlockEntity station = helper.getBlockEntity(POS);
        station.placeBottle(new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get()));
        station.pour(agedWine(ModItems.PINK_GRAPE.get(), WineGrade.AGED, 1));
        station.addCorks(new ItemStack(ModItems.CORK.get(), 5));
        helper.assertTrue(station.takeBottle().isEmpty(), "와인이 든 병은 꺼내지 않는다");

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityPresent(ModItems.EMPTY_WINE_BOTTLE.get(), POS, 2.0);
        helper.assertItemEntityPresent(ModItems.AGED_WINE.get(), POS, 2.0);
        helper.assertItemEntityCountIs(ModItems.CORK.get(), POS, 2.0, 5);
        helper.assertItemEntityPresent(ModItems.BOTTLING_STATION.get(), POS, 2.0);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.succeed();
    }

    /** 병입기, 빈 와인병(유리 넷 → 셋), 코르크(FD 나무껍질 → 넷) 제작법. */
    @GameTest(template = "empty_5x4x5")
    public static void bottlingRecipes(GameTestHelper helper) {
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        ItemStack s = new ItemStack(Items.STICK);
        ItemStack p = new ItemStack(Items.OAK_SLAB);
        ItemStack e = ItemStack.EMPTY;
        ItemStack station = craft(helper, CraftingInput.of(3, 3, List.of(i, i, e, i, s, e, p, p, p)));
        helper.assertTrue(station.is(ModItems.BOTTLING_STATION.get()), "병입기가 나와야 한다: " + station);

        ItemStack g = new ItemStack(Items.GLASS);
        ItemStack bottles = craft(helper, CraftingInput.of(3, 3, List.of(e, g, e, g, e, g, e, g, e)));
        helper.assertTrue(bottles.is(ModItems.EMPTY_WINE_BOTTLE.get()) && bottles.getCount() == 3,
                "빈 와인병 셋이 나와야 한다: " + bottles);

        ItemStack corks = craft(helper, CraftingInput.of(1, 1,
                List.of(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.TREE_BARK.get()))));
        helper.assertTrue(corks.is(ModItems.CORK.get()) && corks.getCount() == 4, "코르크 넷이 나와야 한다: " + corks);
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, CraftingInput grid) {
        return helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 병입 와인은 품종마다 다른 병 모양 번호를 갖고, 품종마다 병 그림과 모델이 있다. 품종이 없으면 기본 병(0). */
    @GameTest(template = "empty_5x4x5")
    public static void eachVarietyHasItsOwnBottleShape(GameTestHelper helper) {
        helper.assertTrue(WineBottleShape.value(new ItemStack(ModItems.BOTTLED_WINE.get())) == 0F, "품종 없는 병은 기본 병");
        java.util.Set<Float> seen = new java.util.HashSet<>();
        for (var grape : WineBottleShape.grapes()) {
            float value = WineBottleShape.value(GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), grape.get()));
            helper.assertTrue(value > 0F && value <= 1F && seen.add(value), "품종마다 다른 병 번호: " + grape.getId());
            String name = WineBottleShape.modelName(grape.get());
            helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/textures/item/" + name + ".png") != null,
                    "병 그림이 있어야 함: " + name);
            helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/models/item/" + name + ".json") != null,
                    "병 모델이 있어야 함: " + name);
        }
        helper.succeed();
    }
}
