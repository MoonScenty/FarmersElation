package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.MillstoneBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MillstoneGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private MillstoneGameTests() {
    }

    /**
     * 히트박스가 모델과 같이 돈다. 모델은 앞(주둥이)이 북쪽일 때 어처구니가 동쪽이므로,
     * 앞을 동쪽으로 돌리면 어처구니는 남쪽 가장자리(z 14~16)에 붙고 높이 15까지 올라온다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void shapeRotatesWithFacing(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MILLSTONE.get().defaultBlockState().setValue(MillstoneBlock.FACING, Direction.EAST));
        var state = helper.getBlockState(POS);
        var handle = state.getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty())
                .toAabbs().stream()
                .filter(box -> box.maxY > 10 / 16.0)
                .findFirst()
                .orElse(null);
        helper.assertTrue(handle != null, "어처구니 히트박스가 없다");
        AABB expected = new AABB(7 / 16.0, 7 / 16.0, 14 / 16.0, 9 / 16.0, 15 / 16.0, 1.0);
        helper.assertTrue(handle != null && handle.minX <= expected.minX && handle.maxX >= expected.maxX
                        && handle.maxZ == 1.0 && handle.minZ <= expected.minZ && handle.maxY == expected.maxY,
                "동쪽을 보는 맷돌의 어처구니가 남쪽에 있어야 한다: " + handle);
        helper.succeed();
    }
}
