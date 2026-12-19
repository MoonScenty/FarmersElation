package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 포도 지지대 (설계 문서 5.2, 5.3). 가는 나무 기둥 하나로 서 있다가, 옆에 다른 지지대가 있으면
 * 그쪽으로 가로대 세 줄을 내어 울타리처럼 이어진다. 포도 덩굴은 이 지지대를 타고 자란다.
 * 흙·경작지 바로 위 지지대를 포도로 우클릭하면 그 품종 덩굴({@link GrapeVineBlock})이 된다.
 * <p>
 * 나무로 만든 포도 지지대와 철제 지지대가 이 블록을 함께 쓰고, 서로 이어진다. 철제의 다른 점은 {@link GrapeVineBlock#IRON}에 있다.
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

    /** 포도·삽목 심기: 물에 잠기지 않은 지지대가 그 품종이 뿌리내리는 땅(흙·경작지, 네더 품종은 나일리움) 바로 위에 있어야 한다. 삽목은 한 단계 자란 덩굴로 시작한다. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        GrapeVineBlock vine = GrapeVineBlock.forGrape(stack);
        if (vine == null || state.getValue(WATERLOGGED) || !vine.canRootOn(level.getBlockState(pos.below()))) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            BlockState planted = vine.fromTrellis(state, 0).setValue(GrapeVineBlock.AGE, GrapeVineBlock.plantedAge(stack));
            level.setBlock(pos, planted, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, planted));
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, WATERLOGGED);
    }
}
