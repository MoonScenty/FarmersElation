package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluids;

/**
 * 포도 지지대 (설계 문서 5.2, 5.3). 가는 나무 기둥 하나로 서 있다가, 옆에 다른 지지대가 있으면
 * 그쪽으로 가로대 세 줄을 내어 울타리처럼 이어진다. 포도 덩굴은 이 지지대를 타고 자란다.
 * <p>
 * 이어지는 상대는 지지대뿐이다 (울타리나 벽에는 붙지 않는다). 모양은 멀티파트로,
 * models/block/grape_trellis_post(기둥)와 grape_trellis_side(북쪽 가로대)를 방향마다 돌려 붙인다.
 * 물에 잠길 수 있고, 충돌 높이는 한 칸이라 울타리와 달리 올라탈 수 있다.
 */
public class GrapeTrellisBlock extends CrossCollisionBlock {
    public static final MapCodec<GrapeTrellisBlock> CODEC = simpleCodec(GrapeTrellisBlock::new);

    /** 기둥 2px, 가로대 1px. 가로대 꼭대기가 15px라 몸통 높이 16에 가로대 높이 15. */
    public GrapeTrellisBlock(Properties properties) {
        super(2.0F, 1.0F, 16.0F, 15.0F, 16.0F, properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<? extends CrossCollisionBlock> codec() {
        return CODEC;
    }

    /** 이 방향 이웃 블록과 가로대로 이어지는가. */
    public static boolean connectsTo(BlockState neighbor) {
        return neighbor.getBlock() instanceof GrapeTrellisBlock;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return defaultBlockState()
                .setValue(NORTH, connectsTo(level.getBlockState(pos.north())))
                .setValue(EAST, connectsTo(level.getBlockState(pos.east())))
                .setValue(SOUTH, connectsTo(level.getBlockState(pos.south())))
                .setValue(WEST, connectsTo(level.getBlockState(pos.west())))
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (direction.getAxis().isHorizontal()) {
            return state.setValue(PROPERTY_BY_DIRECTION.get(direction), connectsTo(neighborState));
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, WATERLOGGED);
    }
}
