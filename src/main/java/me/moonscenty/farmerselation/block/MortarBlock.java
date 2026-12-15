package me.moonscenty.farmerselation.block;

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
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 절구. 작은 돌 그릇에 나무 공이가 비스듬히 꽂혀 있다. 향신료·허브·식재료를 빻는 데 쓴다.
 * 아직은 놓을 수만 있고, 빻기 기능은 블록 엔티티와 함께 붙인다.
 * 모델(models/block/mortar.json)은 북쪽이 기준이고, FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class MortarBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<MortarBlock> CODEC = simpleCodec(MortarBlock::new);

    /** 팔각 그릇(가운데 + 앞뒤) + 그릇 위로 나온 공이 손잡이. */
    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {3, 0, 5, 13, 7, 11},
            new double[] {5, 0, 3, 11, 7, 13},
            new double[] {4, 0, 4, 12, 7, 12},
            new double[] {9, 7, 7, 12, 12, 9});

    public MortarBlock(Properties properties) {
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

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
