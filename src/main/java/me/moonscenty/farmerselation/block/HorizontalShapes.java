package me.moonscenty.farmerselation.block;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 북쪽 기준으로 적은 상자들을 가로 네 방향으로 돌려 둔 히트박스. 블록 상태 모델의 y 회전과 같게 돈다. */
final class HorizontalShapes {
    private HorizontalShapes() {
    }

    /** @param northBoxes {x0, y0, z0, x1, y1, z1} (픽셀 단위, 북쪽 기준) */
    static Map<Direction, VoxelShape> of(double[]... northBoxes) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            for (double[] box : northBoxes) {
                shape = Shapes.or(shape, rotatedBox(box, facing));
            }
            shapes.put(facing, shape.optimize());
        }
        return shapes;
    }

    /** 북쪽 기준 상자를 위에서 봤을 때 시계 방향으로 facing까지 돌린다. */
    private static VoxelShape rotatedBox(double[] b, Direction facing) {
        double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        // get2DDataValue: 남 0, 서 1, 북 2, 동 3 -> 북에서 시계 방향으로 몇 번 돌리는지
        int quarterTurns = (facing.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;
        for (int i = 0; i < quarterTurns; i++) {
            // (x, z) -> (16 - z, x): 90도 시계 방향
            double nx0 = 16 - z1, nx1 = 16 - z0;
            z0 = x0;
            z1 = x1;
            x0 = nx0;
            x1 = nx1;
        }
        return Block.box(x0, b[1], z0, x1, b[4], z1);
    }
}
