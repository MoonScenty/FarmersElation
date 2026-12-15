package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MortarGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private MortarGameTests() {
    }

    /**
     * 공이 손잡이는 북쪽 기준으로 동쪽 위(x 9~12, y 7~12)에 있다.
     * 남쪽을 보게 놓으면 반 바퀴 돌아 서쪽 위에 있어야 하고, 그릇 가운데 위는 비어 있다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void pestleTurnsWithFacing(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MORTAR.get().defaultBlockState().setValue(MortarBlock.FACING, Direction.NORTH));
        VoxelShape north = shape(helper);
        helper.assertTrue(north.max(Direction.Axis.Y) * 16 > 11.9, "공이까지 높이 12px이어야 한다");
        helper.assertTrue(contains(north, 10.5, 10, 8) && !contains(north, 5.5, 10, 8), "북쪽: 공이는 동쪽 위");

        helper.setBlock(POS, ModBlocks.MORTAR.get().defaultBlockState().setValue(MortarBlock.FACING, Direction.SOUTH));
        VoxelShape south = shape(helper);
        helper.assertTrue(contains(south, 5.5, 10, 8) && !contains(south, 10.5, 10, 8), "남쪽: 공이는 서쪽 위");
        helper.assertTrue(contains(south, 8, 3, 8), "그릇 몸통이 있어야 한다");
        helper.succeed();
    }

    private static VoxelShape shape(GameTestHelper helper) {
        return helper.getBlockState(POS).getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty());
    }

    private static boolean contains(VoxelShape shape, double x, double y, double z) {
        Vec3 point = new Vec3(x / 16, y / 16, z / 16);
        return shape.toAabbs().stream().anyMatch(box -> box.contains(point));
    }
}
