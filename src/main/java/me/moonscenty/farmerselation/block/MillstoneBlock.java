package me.moonscenty.farmerselation.block;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 맷돌. 아직은 놓을 수만 있는 블록이고, 제분(milling) 기능은 블록 엔티티와 함께 붙인다.
 * 모델(models/block/millstone.json)은 주둥이가 북쪽, 어처구니가 동쪽을 보는 것이 기준이다.
 * FACING은 주둥이(앞)가 보는 방향으로, 놓을 때 플레이어 쪽을 본다.
 */
public class MillstoneBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<MillstoneBlock> CODEC = simpleCodec(MillstoneBlock::new);

    /** 북쪽 기준 모양을 FACING마다 돌려 둔다. 돌은 모서리 깎기를 무시한 사각기둥으로 잡는다. */
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        double[][] north = {
                {1, 0, 1, 15, 5, 15},   // 아랫돌
                {2, 5, 2, 14, 10, 14},  // 윗돌
                {14, 7, 7, 16, 15, 9},  // 어처구니
        };
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            for (double[] b : north) {
                shape = Shapes.or(shape, rotatedBox(b, facing));
            }
            SHAPES.put(facing, shape.optimize());
        }
    }

    public MillstoneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** 북쪽 기준 상자를 위에서 봤을 때 시계 방향으로 facing까지 돌린다 (블록 상태 모델의 y 회전과 같다). */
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

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
