package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 사막 작물 장식 (설계 문서 4.1): 대추야자 송이·말린 무화과 줄은 천장에 매달리고, 빈 화분에 알로에를 심는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DesertDecorGameTests {
    private DesertDecorGameTests() {
    }

    private static boolean survives(GameTestHelper helper, BlockState state, BlockPos pos) {
        return state.canSurvive(helper.getLevel(), helper.absolutePos(pos));
    }

    /** 대추야자 송이는 돌·울타리·나뭇잎 아래에 매달리고, 위가 비면 설 수 없으며, 받치던 블록을 치우면 떨어져 송이째 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void dateBunchHangsFromCeiling(GameTestHelper helper) {
        BlockState bunch = ModBlocks.DATE_BUNCH.get().defaultBlockState();
        helper.assertFalse(survives(helper, bunch, new BlockPos(2, 2, 2)), "위가 비면 매달 수 없다");
        helper.setBlock(new BlockPos(1, 3, 1), Blocks.OAK_FENCE);
        helper.assertTrue(survives(helper, bunch, new BlockPos(1, 2, 1)), "울타리 아래에 매달린다");
        helper.setBlock(new BlockPos(3, 3, 3), Blocks.JUNGLE_LEAVES);
        helper.assertTrue(survives(helper, bunch, new BlockPos(3, 2, 3)), "나뭇잎 아래에 매달린다");
        helper.setBlock(new BlockPos(2, 3, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 2, 2), bunch);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.AIR);
        helper.assertFalse(survives(helper, bunch, new BlockPos(2, 1, 2)), "송이 아래에는 송이를 잇지 못한다");
        helper.setBlock(new BlockPos(2, 3, 2), Blocks.AIR);
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(ModBlocks.DATE_BUNCH.get(), new BlockPos(2, 2, 2));
            helper.assertItemEntityPresent(ModItems.DATE_BUNCH.get(), new BlockPos(2, 2, 2), 2.0);
        });
    }

    /** 말린 무화과 줄은 같은 줄 아래에 이어 달린다. */
    @GameTest(template = "empty_5x4x5")
    public static void driedFigStringChains(GameTestHelper helper) {
        BlockState string = ModBlocks.DRIED_FIG_STRING.get().defaultBlockState();
        helper.setBlock(new BlockPos(2, 3, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 2, 2), string);
        helper.assertTrue(survives(helper, string, new BlockPos(2, 1, 2)), "줄 아래에 줄을 잇는다");
        helper.succeed();
    }

    /** 빈 화분에 알로에를 심으면 알로에 화분이 되고, 부수면 화분과 알로에가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void flowerPotTakesAloe(GameTestHelper helper) {
        FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
        helper.assertTrue(pot.getFullPotsView().get(ModBlocks.ALOE_CROP.getId()).get() == ModBlocks.POTTED_ALOE.get(), "화분에 알로에");
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.POTTED_ALOE.get());
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(ModItems.ALOE.get(), pos, 2.0);
            helper.assertItemEntityPresent(Items.FLOWER_POT, pos, 2.0);
        });
    }
}
