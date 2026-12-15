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
 * 압착기. 받침 쟁반 위 쇠테 통을 나무 틀의 쇠 나사로 눌러 기름과 즙을 짠다. 즙은 앞쪽 주둥이로 나온다.
 * 아직은 놓을 수만 있고, 압착 기능은 블록 엔티티와 함께 붙인다.
 * 모델(models/block/food_press.json)은 북쪽이 기준이고, FACING은 놓을 때 플레이어 쪽(주둥이 쪽)을 본다.
 */
public class FoodPressBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<FoodPressBlock> CODEC = simpleCodec(FoodPressBlock::new);

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {1, 0, 1, 15, 2, 15},          // 쟁반
            new double[] {7, 0.5, 0, 9, 1.5, 1},        // 주둥이
            new double[] {3, 2, 3, 13, 9, 13},          // 통 + 누름판
            new double[] {1, 2, 7, 3, 14, 9},           // 서쪽 기둥
            new double[] {13, 2, 7, 15, 14, 9},         // 동쪽 기둥
            new double[] {1, 12, 6.5, 15, 14, 9.5},     // 가로대
            new double[] {6.5, 9, 6.5, 9.5, 16, 9.5},   // 나사 + 머리
            new double[] {3, 14.5, 7.5, 13, 15.5, 8.5}); // 손잡이

    public FoodPressBlock(Properties properties) {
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
