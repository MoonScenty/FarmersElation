package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.SaplingPotBlock;
import me.moonscenty.farmerselation.block.entity.FertilizerSpreaderBlockEntity;
import me.moonscenty.farmerselation.block.entity.SaplingPotBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 묘목 화분: 심기, 키우기, 거두기, 도로 빼기, 엔드 과일나무 조건과 바닐라 화분 (설계 문서 9장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SaplingPotGameTests {
    private static final BlockPos POT = new BlockPos(2, 1, 2);

    private SaplingPotGameTests() {
    }

    private static int stage(GameTestHelper helper) {
        return helper.getBlockState(POT).getValue(SaplingPotBlock.STAGE);
    }

    private static SaplingPotBlockEntity plant(GameTestHelper helper, Block sapling, int stage) {
        helper.setBlock(POT, ModBlocks.SAPLING_POT.get().defaultBlockState().setValue(SaplingPotBlock.STAGE, stage));
        SaplingPotBlockEntity pot = helper.getBlockEntity(POT);
        pot.setSapling(sapling);
        return pot;
    }

    /** 열매 잎이 있는 나무 스무 가지를 모두 심을 수 있고, 저마다 열매를 낸다. 다른 묘목은 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyFruitTreeBearsFruit(GameTestHelper helper) {
        int trees = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof FruitLeavesBlock leaves)) {
                continue;
            }
            trees++;
            var id = BuiltInRegistries.BLOCK.getKey(leaves);
            Block sapling = BuiltInRegistries.BLOCK.get(id.withPath(path -> path.replace("_leaves", "_sapling")));
            helper.assertTrue(SaplingPotBlock.leavesOf(sapling) == leaves, "묘목에서 열매 잎으로: " + id);
            plant(helper, sapling, SaplingPotBlock.RIPE);
            List<ItemStack> fruit = SaplingPotBlock.harvest(helper.getBlockState(POT), helper.getLevel(), helper.absolutePos(POT), null, ItemStack.EMPTY);
            helper.assertTrue(!fruit.isEmpty() && !fruit.get(0).isEmpty(), "열매가 나온다: " + id);
            helper.assertTrue(stage(helper) == SaplingPotBlock.TREE, "잎으로 돌아간다");
            ((SaplingPotBlockEntity) helper.getBlockEntity(POT)).setSapling(null);
        }
        helper.assertTrue(trees == 20, "과일나무 스무 가지: " + trees);
        helper.assertTrue(SaplingPotBlock.leavesOf(Blocks.OAK_SAPLING) == null && SaplingPotBlock.leavesOf(ModBlocks.CINNAMON_SAPLING.get()) == null
                && SaplingPotBlock.leavesOf(Blocks.OAK_LEAVES) == null, "열매 없는 나무는 심지 못한다");
        helper.succeed();
    }

    /** 묘목을 심고 뼛가루로 키워 열매를 딴다. 웅크리고 빈손으로 누르면 묘목이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void plantGrowHarvestAndTakeBack(GameTestHelper helper) {
        helper.setBlock(POT, ModBlocks.SAPLING_POT.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ORANGE_SAPLING.get(), 2));
        helper.useBlock(POT, player);
        helper.assertTrue(stage(helper) == SaplingPotBlock.SAPLING && player.getMainHandItem().getCount() == 1, "묘목 하나를 심는다");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 64));
        for (int i = 0; i < 60 && stage(helper) < SaplingPotBlock.RIPE; i++) {
            helper.useBlock(POT, player);
        }
        helper.assertTrue(stage(helper) == SaplingPotBlock.RIPE, "뼛가루로 다 익는다: " + stage(helper));
        helper.assertTrue(helper.getBlockState(POT).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POT)) == 15, "익으면 비교기 15");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POT, player);
        helper.assertItemEntityPresent(ModItems.ORANGE.get(), POT, 2.0);
        helper.assertTrue(stage(helper) == SaplingPotBlock.TREE, "따면 잎으로 돌아간다");
        helper.useBlock(POT, player);
        helper.assertTrue(stage(helper) == SaplingPotBlock.TREE, "익지 않았으면 아무 일도 없다");
        player.setShiftKeyDown(true);
        helper.useBlock(POT, player);
        helper.assertTrue(stage(helper) == 0 && player.getInventory().countItem(ModItems.ORANGE_SAPLING.get()) == 1, "묘목을 도로 뺀다");
        helper.succeed();
    }

    /** 위가 막히면 묘목이 나무가 되지 못한다. 엔드 과일나무는 온실 유리 아래에서 공허 비료로만 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void needsRoomAndEndTreesNeedGreenhouse(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(POT);
        plant(helper, ModBlocks.APPLE_SAPLING.get(), SaplingPotBlock.SAPLING);
        ItemStack boneMeal = new ItemStack(Items.BONE_MEAL);
        helper.assertTrue(FertilizerSpreaderBlockEntity.accepts(helper.getLevel(), at, boneMeal), "뼛가루가 듣는다 (살포기·비료 주머니도)");
        helper.setBlock(POT.above(), Blocks.STONE);
        helper.assertTrue(SaplingPotBlock.problem(helper.getLevel(), at, helper.getBlockState(POT)) != null
                && !FertilizerSpreaderBlockEntity.accepts(helper.getLevel(), at, boneMeal), "위가 막히면 자라지 않는다");
        helper.setBlock(POT.above(), Blocks.AIR);

        plant(helper, ModBlocks.VOID_APPLE_SAPLING.get(), SaplingPotBlock.SAPLING);
        ItemStack voidFertilizer = new ItemStack(ModItems.VOID_FERTILIZER.get());
        helper.assertFalse(FertilizerSpreaderBlockEntity.accepts(helper.getLevel(), at, voidFertilizer), "엔드 밖에서는 자라지 않는다");
        helper.setBlock(POT.above(2), ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.assertFalse(FertilizerSpreaderBlockEntity.accepts(helper.getLevel(), at, boneMeal), "뼛가루는 듣지 않는다");
        helper.assertTrue(FertilizerSpreaderBlockEntity.accepts(helper.getLevel(), at, voidFertilizer), "온실 유리 아래에서는 공허 비료가 듣는다");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, voidFertilizer);
        helper.useBlock(POT, player);
        helper.assertTrue(stage(helper) == SaplingPotBlock.TREE, "공허 비료로 자란다");
        plant(helper, ModBlocks.APPLE_SAPLING.get(), SaplingPotBlock.SAPLING);
        helper.assertFalse(FertilizerSpreaderBlockEntity.accepts(helper.getLevel(), at, new ItemStack(ModItems.VOID_FERTILIZER.get())), "오버월드 나무에 공허 비료는 안 듣는다");
        helper.succeed();
    }

    /** 부수면 화분과 묘목이 나온다. 벽돌 다섯과 흙으로 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void dropsSaplingAndRecipe(GameTestHelper helper) {
        ItemStack b = new ItemStack(Items.BRICK);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(b, new ItemStack(Items.DIRT), b, b, b, b));
        var found = helper.getLevel().getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(found.size() == 1 && found.get(0).value().assemble(grid, helper.getLevel().registryAccess()).is(ModItems.SAPLING_POT.get()), "제작: " + found);
        plant(helper, ModBlocks.CHERRY_SAPLING.get(), 4);
        helper.getLevel().destroyBlock(helper.absolutePos(POT), true);
        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(ModItems.SAPLING_POT.get(), POT, 2.0);
            helper.assertItemEntityPresent(ModItems.CHERRY_SAPLING.get(), POT, 2.0);
        });
    }

    /** 바닐라 화분에도 이 모드의 묘목을 모두 꽂을 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void flowerPotsTakeEverySapling(GameTestHelper helper) {
        helper.assertTrue(ModBlocks.POTTED_SAPLINGS.size() == 21, "묘목 스물한 가지: " + ModBlocks.POTTED_SAPLINGS.size());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ModBlocks.POTTED_SAPLINGS.forEach((sapling, potted) -> {
            helper.setBlock(POT, Blocks.FLOWER_POT);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(sapling.get()));
            helper.useBlock(POT, player);
            BlockState state = helper.getBlockState(POT);
            helper.assertTrue(state.is(potted.get()) && ((FlowerPotBlock) state.getBlock()).getPotted() == sapling.get(), "화분에 꽂는다: " + sapling.getId());
        });
        helper.succeed();
    }
}
