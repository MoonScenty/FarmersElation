package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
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
public final class DeepFryerGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private DeepFryerGameTests() {
    }

    /** 바구니 손잡이는 놓은 방향(앞쪽) 테두리 위에 있고, 귀 손잡이는 그 좌우에 있다. 높이는 한 칸이 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void basketHandleFacesFront(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get().defaultBlockState().setValue(DeepFryerBlock.FACING, Direction.NORTH));
        VoxelShape north = shape(helper);
        helper.assertTrue(north.max(Direction.Axis.Y) * 16 < 11, "한 칸보다 낮아야 한다");
        helper.assertTrue(contains(north, 8, 10, 0.5) && !contains(north, 8, 10, 15.5), "북쪽: 손잡이는 북쪽");
        helper.assertTrue(contains(north, 0.5, 5.5, 8) && contains(north, 15.5, 5.5, 8), "북쪽: 귀는 동서");

        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get().defaultBlockState().setValue(DeepFryerBlock.FACING, Direction.EAST));
        VoxelShape east = shape(helper);
        helper.assertTrue(contains(east, 15.5, 10, 8) && !contains(east, 0.5, 10, 8), "동쪽: 손잡이는 동쪽");
        helper.assertTrue(contains(east, 8, 5.5, 0.5) && contains(east, 8, 5.5, 15.5), "동쪽: 귀는 남북");
        helper.succeed();
    }

    /** 부수면 튀김솥 아이템 하나가 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsItself(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.DEEP_FRYER.get(), POS, 2.0, 1);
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
