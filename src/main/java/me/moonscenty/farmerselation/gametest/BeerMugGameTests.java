package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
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

/** 맥주잔: 술 따르기, 그 자리에서 마시기, 병에 도로 담기, 집어 들기와 부수기. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BeerMugGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private BeerMugGameTests() {
    }

    private static BeerMugBlockEntity place(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BEER_MUG.get());
        return helper.getBlockEntity(POS);
    }

    /** 발효통 술 열두 가지는 모두 따를 수 있고 빈 병이 돌아온다. 주스·맥즙·와인은 안 되고, 맥주만 거품이 인다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyVatDrinkPours(GameTestHelper helper) {
        List<Item> beers = List.of(ModItems.BEER.get(), ModItems.WHEAT_BEER.get(), ModItems.DARK_BEER.get());
        List<Item> others = List.of(ModItems.APPLE_CIDER.get(), ModItems.PEAR_WINE.get(), ModItems.PEACH_WINE.get(),
                ModItems.MAKGEOLLI.get(), ModItems.CHEONGJU.get(), ModItems.MEAD.get(), ModItems.BERRY_WINE.get(),
                ModItems.GREEN_PLUM_WINE.get(), ModItems.SPARKLING_WINE.get());
        BeerMugBlockEntity mug = place(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item drink : java.util.stream.Stream.concat(beers.stream(), others.stream()).toList()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(drink));
            helper.useBlock(POS, player);
            helper.assertTrue(mug.getDrink().is(drink), "따라진다: " + drink);
            helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "빈 병: " + player.getMainHandItem());
            helper.assertTrue(mug.getDrink().is(BeerMugBlockEntity.FOAMY_DRINKS) == beers.contains(drink), "거품은 맥주만: " + drink);
            mug.takeDrink();
        }
        for (Item other : List.of(ModItems.APPLE_JUICE.get(), ModItems.WORT.get(), ModItems.YOUNG_WINE.get(), Items.POTION)) {
            helper.assertFalse(mug.canPour(new ItemStack(other)), "안 따라진다: " + other);
        }
        helper.succeed();
    }

    /** 찬 잔에는 더 못 따르고, 빈손으로 누르면 병째 마신 것과 같은 허기와 효과를 받으며 빈 잔이 남는다. 빈 병은 더 생기지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void drinkInPlace(GameTestHelper helper) {
        BeerMugBlockEntity mug = place(helper);
        mug.pour(new ItemStack(ModItems.BEER.get()));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(10);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MEAD.get()));
        helper.useBlock(POS, player);
        helper.assertTrue(mug.getDrink().is(ModItems.BEER.get()) && player.getMainHandItem().is(ModItems.MEAD.get()), "찬 잔에는 못 따른다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.assertFalse(mug.isFilled(), "마시면 잔이 빈다");
        helper.assertBlockPresent(ModBlocks.BEER_MUG.get(), POS);
        helper.assertTrue(player.hasEffect(MobEffects.DIG_SPEED), "맥주 효과");
        helper.assertTrue(player.getFoodData().getFoodLevel() == 14, "허기 4: " + player.getFoodData().getFoodLevel());
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 0, "빈 병이 더 생기지 않는다");
        helper.succeed();
    }

    /** 빈 병으로 잔의 술을 도로 담는다. 찬 잔은 웅크려도 들리지 않고 마시며, 빈 잔은 웅크리면 집힌다. */
    @GameTest(template = "empty_5x4x5")
    public static void bottleItBackAndPickUp(GameTestHelper helper) {
        BeerMugBlockEntity mug = place(helper);
        mug.pour(new ItemStack(ModItems.CHEONGJU.get()));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().is(ModItems.CHEONGJU.get()) && !mug.isFilled(), "병에 도로 담는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.assertBlockPresent(ModBlocks.BEER_MUG.get(), POS);
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.assertTrue(player.getInventory().countItem(ModItems.BEER_MUG.get()) == 1, "맥주잔 하나");
        helper.succeed();
    }

    /** 술이 든 잔을 부수면 빈 잔 하나만 나오고, 받침이 없어지면 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsTheMug(GameTestHelper helper) {
        place(helper).pour(new ItemStack(ModItems.BEER.get()));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.BEER_MUG.get(), POS, 2.0, 1);
        helper.assertItemEntityCountIs(ModItems.BEER.get(), POS, 2.0, 0);

        BlockPos high = POS.above(2);
        helper.setBlock(high.below(), Blocks.OAK_PLANKS);
        helper.setBlock(high, ModBlocks.BEER_MUG.get());
        helper.setBlock(high.below(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, high);
        helper.succeed();
    }

    /** 유리 넷 + 철 조각 둘 → 맥주잔 둘. */
    @GameTest(template = "empty_5x4x5")
    public static void beerMugRecipe(GameTestHelper helper) {
        ItemStack g = new ItemStack(Items.GLASS);
        ItemStack n = new ItemStack(Items.IRON_NUGGET);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(g, g, n, g, g, n));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.BEER_MUG.get()) && result.getCount() == 2, "맥주잔 둘: " + result);
        helper.succeed();
    }
}
