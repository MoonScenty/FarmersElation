package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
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
public final class WineGlassGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private WineGlassGameTests() {
    }

    private static ItemStack wine(Item drink, Item grape, WineGrade grade) {
        ItemStack stack = GrapeDrinkItem.of(drink, grape);
        stack.set(ModDataComponents.WINE_AGE.get(), grade.ticks());
        return stack;
    }

    /** 병입 와인 한 병은 두 잔: 첫 잔을 따르면 반 병이 남고, 둘째 잔을 따르면 빈 와인병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void bottlePoursTwoGlasses(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_GLASS.get());
        WineGlassBlockEntity glass = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, wine(ModItems.BOTTLED_WINE.get(), ModItems.RED_GRAPE.get(), WineGrade.FINE));

        helper.useBlock(POS, player);
        ItemStack half = player.getMainHandItem();
        helper.assertTrue(glass.isFilled(), "잔이 찬다");
        helper.assertTrue(half.is(ModItems.BOTTLED_WINE.get()) && ModItems.BOTTLED_WINE.get().servings(half) == 1,
                "반 병이 남는다: " + half);
        helper.assertTrue(AgedWineItem.grade(glass.getWine()) == WineGrade.FINE, "잔에 등급이 이어진다");
        helper.assertTrue(glass.getWine().get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(), "품종도 이어진다");

        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().is(ModItems.BOTTLED_WINE.get()), "찬 잔에는 더 못 따른다");

        glass.takeWine();
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().is(ModItems.EMPTY_WINE_BOTTLE.get()), "다 따르면 빈 와인병");
        helper.succeed();
    }

    /** 숙성 와인(유리병)은 한 잔이 되고 빈 유리병이 돌아온다. 미숙성 와인은 따르지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void agedWinePoursOneGlass(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_GLASS.get());
        WineGlassBlockEntity glass = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), ModItems.RED_GRAPE.get()));
        helper.useBlock(POS, player);
        helper.assertTrue(!glass.isFilled(), "미숙성 와인은 따르지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, wine(ModItems.AGED_WINE.get(), ModItems.PINK_GRAPE.get(), WineGrade.AGED));
        helper.useBlock(POS, player);
        helper.assertTrue(glass.isFilled() && player.getMainHandItem().is(Items.GLASS_BOTTLE), "한 잔, 빈 유리병");
        helper.succeed();
    }

    /** 빈손으로 누르면 그 자리에서 마셔 효과를 받고 잔이 빈다. 웅크리면 잔째 들고, 블록은 사라진다. */
    @GameTest(template = "empty_5x4x5")
    public static void drinkInPlaceAndPickUp(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_GLASS.get());
        WineGlassBlockEntity glass = helper.getBlockEntity(POS);
        glass.pour(wine(ModItems.BOTTLED_WINE.get(), ModItems.WHITE_GRAPE.get(), WineGrade.COMMON));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        helper.assertTrue(!glass.isFilled(), "마시면 잔이 빈다");
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "와인 효과를 받는다");
        helper.assertBlockPresent(ModBlocks.WINE_GLASS.get(), POS);

        glass.pour(wine(ModItems.AGED_WINE.get(), ModItems.WHITE_GRAPE.get(), WineGrade.COMMON));
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertTrue(player.getInventory().countItem(ModItems.GLASS_OF_WINE.get()) == 1, "와인 한 잔을 든다");
        helper.assertItemEntityCountIs(ModItems.WINE_GLASS.get(), POS, 2.0, 0);
        helper.assertItemEntityCountIs(ModItems.GLASS_OF_WINE.get(), POS, 2.0, 0);
        helper.assertTrue(ModItems.GLASS_OF_WINE.get().getDefaultInstance().getCraftingRemainingItem().is(ModItems.WINE_GLASS.get()),
                "한 잔을 마시면 빈 와인잔이 남는다");
        helper.succeed();
    }

    /** 찬 잔에 다른 것을 들고 누르면 마시지도, 더 따르지도 않는다. 마시기는 빈손만 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void holdingSomethingDoesNotDrink(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_GLASS.get());
        WineGlassBlockEntity glass = helper.getBlockEntity(POS);
        glass.pour(wine(ModItems.BOTTLED_WINE.get(), ModItems.WHITE_GRAPE.get(), WineGrade.COMMON));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (ItemStack held : List.of(new ItemStack(Items.BREAD),
                wine(ModItems.BOTTLED_WINE.get(), ModItems.RED_GRAPE.get(), WineGrade.COMMON))) {
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
            helper.useBlock(POS, player);
            helper.assertTrue(glass.isFilled() && !player.hasEffect(MobEffects.REGENERATION), "마시지 않는다: " + held);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.assertFalse(glass.isFilled(), "빈손이면 마신다");
        helper.succeed();
    }

    /** 부수면 담긴 그대로 떨어지고, 받침이 없어지면 함께 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsWhatItHolds(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_GLASS.get());
        WineGlassBlockEntity glass = helper.getBlockEntity(POS);
        glass.pour(wine(ModItems.AGED_WINE.get(), ModItems.MUSCAT_GRAPE.get(), WineGrade.COMMON));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.GLASS_OF_WINE.get(), POS, 2.0, 1);
        helper.assertItemEntityCountIs(ModItems.WINE_GLASS.get(), POS, 2.0, 0);

        BlockPos high = POS.above(2);
        helper.setBlock(high.below(), Blocks.OAK_PLANKS);
        helper.setBlock(high, ModBlocks.WINE_GLASS.get());
        helper.setBlock(high.below(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, high);
        helper.assertItemEntityPresent(ModItems.WINE_GLASS.get(), high, 2.0);
        helper.succeed();
    }

    /** 유리 셋 + 유리판 하나 → 와인잔 둘. */
    @GameTest(template = "empty_5x4x5")
    public static void wineGlassRecipe(GameTestHelper helper) {
        ItemStack g = new ItemStack(Items.GLASS);
        ItemStack p = new ItemStack(Items.GLASS_PANE);
        ItemStack e = ItemStack.EMPTY;
        CraftingInput grid = CraftingInput.of(3, 3, List.of(g, e, g, e, g, e, e, p, e));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.WINE_GLASS.get()) && result.getCount() == 2, "와인잔 둘: " + result);
        helper.succeed();
    }
}
