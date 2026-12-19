package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 천장에 매다는 농산물 장식 (설계 문서 4.1): 대추야자 송이, 말린 무화과 줄, 마늘 타래, 고추 줄, 옥수수 다발, 말린 홉 다발. 랜턴처럼 위 블록 아랫면 가운데(울타리, 사슬 포함)에
 * 매달리고, 나뭇잎 아래에도 달린다. 위 블록이 사라지면 떨어진다. 줄과 타래처럼 이어 달 수 있는 것은 같은 블록 아래에도 매달린다. 부딪히지 않고 바로 부서진다.
 */
public class HangingProduceBlock extends Block {
    public static final MapCodec<HangingProduceBlock> CODEC = simpleCodec(p -> new HangingProduceBlock(Block.box(4, 2, 4, 12, 16, 12), false, p));

    private final VoxelShape shape;
    private final boolean chains;

    /**
     * @param shape  히트박스
     * @param chains 같은 블록 아래에 이어 달 수 있는지
     */
    public HangingProduceBlock(VoxelShape shape, boolean chains, Properties properties) {
        super(properties);
        this.shape = shape;
        this.chains = chains;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    public boolean chains() {
        return chains;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        // 나뭇잎은 바닐라에서 아무것도 받치지 못하지만, 야자수 왕관에 송이를 달 수 있게 여기서는 허용한다.
        return chains && aboveState.is(this) || aboveState.is(BlockTags.LEAVES)
                || Block.canSupportCenter(level, above, Direction.DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos,
                                     BlockPos neighborPos) {
        return direction == Direction.UP && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
