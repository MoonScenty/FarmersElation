package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SteamerGameTests {
    private static final BlockPos HEAT = new BlockPos(2, 1, 2);
    private static final BlockPos POS = HEAT.above();

    private SteamerGameTests() {
    }

    /** 모닥불 위에 놓여 있고, 높이는 손잡이까지 11px이다. */
    @GameTest(template = "empty_5x4x5")
    public static void sitsOnCampfire(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.CAMPFIRE);
        helper.setBlock(POS, ModBlocks.STEAMER.get());
        helper.assertBlockPresent(ModBlocks.STEAMER.get(), POS);
        double top = helper.getBlockState(POS)
                .getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty()).max(Direction.Axis.Y);
        helper.assertTrue(Math.abs(top - 11 / 16.0) < 1e-6, "찜기 높이는 11px이어야 한다: " + top * 16);
        helper.succeed();
    }
}
