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
 * 튀김솥. 짧은 다리 위 무쇠 솥에 반투명 기름이 차 있고, 철망 바구니가 잠겨 있다. 찜기처럼 열원 위에 올려 쓴다.
 * 아직은 놓을 수만 있고, 튀기기 기능은 블록 엔티티와 함께 붙인다.
 * 모델은 솥(deep_fryer_pot), 기름(deep_fryer_oil, 반투명), 바구니(deep_fryer_basket, 철망)를
 * 묶은 composite이고 북쪽이 기준이다. FACING은 놓을 때 플레이어 쪽(바구니 손잡이 쪽)을 본다.
 */
public class DeepFryerBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DeepFryerBlock> CODEC = simpleCodec(DeepFryerBlock::new);

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {2, 0, 2, 14, 9, 14},       // 솥 (다리 포함)
            new double[] {0, 5, 6, 16, 6, 10},       // 동서 귀 손잡이
            new double[] {7, 9, 0, 9, 10.5, 4.5});   // 바구니 손잡이

    public DeepFryerBlock(Properties properties) {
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
