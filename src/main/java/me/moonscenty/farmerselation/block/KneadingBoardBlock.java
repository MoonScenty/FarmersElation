package me.moonscenty.farmerselation.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 반죽대. 낮은 나무판 위에 밀대가 놓인 모양으로, 조리대나 탁자 같은 블록 위에 얹어 쓴다.
 * 아직은 놓을 수만 있고, 반죽(kneading) 기능은 블록 엔티티와 함께 붙인다.
 * 모델(models/block/kneading_board.json)은 북쪽이 기준이고, FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class KneadingBoardBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<KneadingBoardBlock> CODEC = simpleCodec(KneadingBoardBlock::new);

    /** 판 + 비스듬한 밀대를 감싸는 상자. */
    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {1, 0, 2, 15, 2, 14},  // 판
            new double[] {2, 2, 6, 14, 5, 11}); // 밀대 (22.5도 기울기를 감싼 상자)

    public KneadingBoardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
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

    /** 아래 블록 윗면 가운데가 받쳐 줘야 놓인다 (FD 도마와 같다). */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    /** 받침이 사라지면 떨어진다. */
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
