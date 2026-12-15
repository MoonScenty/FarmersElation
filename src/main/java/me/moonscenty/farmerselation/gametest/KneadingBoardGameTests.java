package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class KneadingBoardGameTests {
    private static final BlockPos SUPPORT = new BlockPos(2, 1, 2);
    private static final BlockPos BOARD = SUPPORT.above();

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
}
