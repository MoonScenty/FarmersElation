package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FoodPressBlock;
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
public final class FoodPressGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private FoodPressGameTests() {
    }

    /** 주둥이는 놓은 방향(앞쪽)에 있고, 기둥은 그 좌우에 있다. 높이는 한 칸이다. */
    @GameTest(template = "empty_5x4x5")
    public static void spoutFacesFront(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get().defaultBlockState().setValue(FoodPressBlock.FACING, Direction.NORTH));
        VoxelShape north = shape(helper);
        helper.assertTrue(north.max(Direction.Axis.Y) == 1.0, "한 칸 높이여야 한다");
        helper.assertTrue(contains(north, 8, 1, 0.5) && !contains(north, 8, 1, 15.5), "북쪽: 주둥이는 북쪽");
        helper.assertTrue(contains(north, 2, 8, 8) && contains(north, 14, 8, 8), "북쪽: 기둥은 동서");

        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get().defaultBlockState().setValue(FoodPressBlock.FACING, Direction.EAST));
        VoxelShape east = shape(helper);
        helper.assertTrue(contains(east, 15.5, 1, 8) && !contains(east, 0.5, 1, 8), "동쪽: 주둥이는 동쪽");
        helper.assertTrue(contains(east, 8, 8, 2) && contains(east, 8, 8, 14), "동쪽: 기둥은 남북");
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
