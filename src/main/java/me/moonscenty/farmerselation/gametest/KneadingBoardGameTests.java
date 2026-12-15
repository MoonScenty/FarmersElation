package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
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
public final class KneadingBoardGameTests {
    private static final BlockPos SUPPORT = new BlockPos(2, 1, 2);
    private static final BlockPos BOARD = SUPPORT.above();
    private static final Supplier<Item> DOUGH_ITEM = vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH;

    private KneadingBoardGameTests() {
    }

    /** 단단한 블록 위에는 놓이고, 공중에는 못 놓이며, 받침을 치우면 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void needsSupportBelow(GameTestHelper helper) {
        var board = ModBlocks.KNEADING_BOARD.get().defaultBlockState();
        helper.assertFalse(board.canSurvive(helper.getLevel(), helper.absolutePos(BOARD)),
                "받침 없이는 놓일 수 없어야 한다");

        helper.setBlock(SUPPORT, Blocks.STONE);
        helper.assertTrue(board.canSurvive(helper.getLevel(), helper.absolutePos(BOARD)),
                "돌 위에는 놓일 수 있어야 한다");
        helper.setBlock(BOARD, board);

        helper.setBlock(SUPPORT, Blocks.AIR);
        helper.assertBlockNotPresent(ModBlocks.KNEADING_BOARD.get(), BOARD);
        helper.succeed();
    }

    /**
     * 밀가루 3개와 물 양동이를 올리고 6번 반죽하면 빵 반죽 2개가 되고 빈 양동이를 돌려받는다.
     * 밀가루 1개는 남고, 반죽할 것이 없을 때 빈손 우클릭하면 반죽을 꺼낸다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void playerKneadsWheatDough(GameTestHelper helper) {
        KneadingBoardBlockEntity board = placeBoard(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WHEAT_FLOUR.get(), 3));
        helper.useBlock(BOARD, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(BOARD, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "든 재료를 모두 올려야 한다");
        helper.assertTrue(board.getRequiredKneads() == KneadingRecipe.DEFAULT_KNEADS,
                "맞는 레시피의 반죽 횟수가 보여야 한다: " + board.getRequiredKneads());

        for (int i = 1; i < KneadingRecipe.DEFAULT_KNEADS; i++) {
            helper.useBlock(BOARD, player);
        }
        helper.assertTrue(board.getOutput().isEmpty() && board.getProgress() == KneadingRecipe.DEFAULT_KNEADS - 1,
                "마지막 반죽 전에는 결과가 없어야 한다: " + board.getProgress());
        helper.useBlock(BOARD, player);

        helper.assertTrue(board.getOutput().is(DOUGH_ITEM.get()) && board.getOutput().getCount() == 2,
                "빵 반죽 2개가 판에 있어야 한다: " + board.getOutput());
        helper.assertTrue(board.getIngredient(0).is(ModItems.WHEAT_FLOUR.get()) && board.getIngredient(0).getCount() == 1,
                "밀가루 1개는 남아야 한다: " + board.getIngredient(0));
        helper.assertTrue(board.getIngredient(1).isEmpty(), "물 양동이는 쓰여야 한다: " + board.getIngredient(1));
        helper.assertTrue(player.getInventory().countItem(Items.BUCKET) == 1, "빈 양동이를 돌려받아야 한다");
        helper.assertTrue(board.getRequiredKneads() == 0 && board.getProgressRatio() == 0.0F,
                "밀가루 1개로는 맞는 레시피가 없어야 한다");

        helper.useBlock(BOARD, player);
        helper.assertTrue(player.getInventory().countItem(DOUGH_ITEM.get()) == 2, "빈손 우클릭으로 반죽을 꺼내야 한다");
        helper.assertTrue(board.getOutput().isEmpty(), "결과 칸이 비어야 한다");
        helper.succeed();
    }

    /** 재료가 아닌 것은 올라가지 않고, 웅크리고 우클릭하면 마지막에 올린 재료부터 돌려받는다. 재료가 바뀌면 진행도가 처음으로. */
    @GameTest(template = "empty_5x4x5")
    public static void sneakTakesIngredientsBack(GameTestHelper helper) {
        KneadingBoardBlockEntity board = placeBoard(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT, 4));
        helper.useBlock(BOARD, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 4 && board.getIngredient(0).isEmpty(),
                "흙은 판에 올라가면 안 된다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WHEAT_FLOUR.get(), 2));
        helper.useBlock(BOARD, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(BOARD, player);
        helper.useBlock(BOARD, player);
        helper.assertTrue(board.getProgress() == 1, "한 번 반죽해야 한다: " + board.getProgress());

        player.setShiftKeyDown(true);
        helper.useBlock(BOARD, player);
        helper.assertTrue(player.getInventory().countItem(Items.WATER_BUCKET) == 1, "물 양동이를 먼저 돌려받아야 한다");
        // 돌려받은 양동이는 손에 들린다. 게임에서는 웅크린 채 물건을 들고 누르면 블록을 쓰지 않지만,
        // 테스트 도우미는 그 규칙을 따르지 않으므로 손을 비워 둔다.
        player.getInventory().clearContent();
        helper.assertTrue(board.getProgress() == 0, "재료가 바뀌면 진행도가 0이어야 한다");
        helper.useBlock(BOARD, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.WHEAT_FLOUR.get()) == 2, "밀가루도 돌려받아야 한다");
        helper.succeed();
    }

    /** 부서지면 판 위의 재료와 결과도 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsContents(GameTestHelper helper) {
        KneadingBoardBlockEntity board = placeBoard(helper);
        board.insert(new ItemStack(ModItems.WHEAT_FLOUR.get(), 5));
        helper.getLevel().destroyBlock(helper.absolutePos(BOARD), true);
        helper.assertItemEntityCountIs(ModItems.WHEAT_FLOUR.get(), BOARD, 1.5, 5);
        helper.assertItemEntityPresent(ModItems.KNEADING_BOARD.get(), BOARD, 1.5);
        helper.succeed();
    }

    /** 막대기 하나를 나무 반 블록 세 개 위에 놓으면 반죽대가 나온다. 반 블록 나무 종류는 섞여도 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void kneadingBoardIsCraftable(GameTestHelper helper) {
        ItemStack stick = new ItemStack(Items.STICK);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(
                ItemStack.EMPTY, stick, ItemStack.EMPTY,
                new ItemStack(Items.OAK_SLAB), new ItemStack(Items.BIRCH_SLAB), new ItemStack(Items.SPRUCE_SLAB)));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.KNEADING_BOARD.get()) && result.getCount() == 1,
                "반죽대 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    private static KneadingBoardBlockEntity placeBoard(GameTestHelper helper) {
        helper.setBlock(SUPPORT, Blocks.STONE);
        helper.setBlock(BOARD, ModBlocks.KNEADING_BOARD.get());
        return helper.getBlockEntity(BOARD);
    }
}
