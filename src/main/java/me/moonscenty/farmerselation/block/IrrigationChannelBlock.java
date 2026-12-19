package me.moonscenty.farmerselation.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 관개 수로: 물을 끌어다 밭을 적시는 벽돌 수로 (설계 문서 9장).
 * <ul>
 *   <li>화면 없이: 물 양동이로 누르면 그 칸이 물목(SOURCE)이 되고, 빈 양동이로 누르면 도로 떠낸다.</li>
 *   <li>옆이나 위가 물에 닿은 칸은 양동이 없이도 물을 받는다.</li>
 *   <li>물은 이어진 수로를 따라 {@link #MAX_FLOW}칸까지 흐른다 (FLOW는 남은 거리, 레드스톤 신호처럼 한 칸에 하나씩 준다).
 *       끊기면 그 너머는 마른다. 수로 밖으로 넘치지 않는다.</li>
 *   <li>물이 찬 칸은 {@link #INTERVAL}틱마다 가로 {@link #RADIUS}칸, 같은 높이와 한 칸 아래의 경작지를 적신다 (바닐라 물과 같은 범위).</li>
 *   <li>물이 마르는 차원(네더)에서는 채울 수 없고 흐르지도 않는다.</li>
 * </ul>
 * 모양과 잇는 방식은 {@link LavaIrrigationChannelBlock}과 같지만, 두 수로는 서로 이어지지 않는다.
 */
public class IrrigationChannelBlock extends Block {
    public static final MapCodec<IrrigationChannelBlock> CODEC = simpleCodec(IrrigationChannelBlock::new);
    /** 물목에서 흐르는 거리. 물목 자신이 이 값이고, 0이면 말랐다. */
    public static final int MAX_FLOW = 15;
    /** 적시는 범위 (바닐라 물과 같다). */
    public static final int RADIUS = 4;
    /** 밭을 살피는 간격 (2초). */
    public static final int INTERVAL = 40;
    public static final IntegerProperty FLOW = IntegerProperty.create("flow", 0, MAX_FLOW);
    /** 양동이로 물을 부은 칸. */
    public static final BooleanProperty SOURCE = BooleanProperty.create("source");
    private static final Map<Direction, BooleanProperty> CONNECTIONS = LavaIrrigationChannelBlock.CONNECTIONS;

    public IrrigationChannelBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any().setValue(FLOW, 0).setValue(SOURCE, false);
        for (BooleanProperty side : CONNECTIONS.values()) {
            state = state.setValue(side, false);
        }
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLOW, SOURCE, LavaIrrigationChannelBlock.NORTH, LavaIrrigationChannelBlock.EAST,
                LavaIrrigationChannelBlock.SOUTH, LavaIrrigationChannelBlock.WEST);
    }

    public static boolean isWet(BlockState state) {
        return state.getValue(FLOW) > 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return LavaIrrigationChannelBlock.channelShape(state);
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    // 이어 붙이기: 옆 수로와 옆 물 쪽은 테두리가 열린다.

    private static boolean connects(BlockState neighbor) {
        return neighbor.getBlock() instanceof IrrigationChannelBlock || neighbor.getFluidState().is(FluidTags.WATER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Map.Entry<Direction, BooleanProperty> e : CONNECTIONS.entrySet()) {
            BlockState neighbor = context.getLevel().getBlockState(context.getClickedPos().relative(e.getKey()));
            state = state.setValue(e.getValue(), connects(neighbor));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
                                     BlockPos pos, BlockPos facingPos) {
        BooleanProperty side = CONNECTIONS.get(facing);
        return side != null ? state.setValue(side, connects(facingState)) : state;
    }

    // 물 흐르기

    private static int flowAt(BlockState state, Level level, BlockPos pos) {
        if (level.dimensionType().ultraWarm()) {
            return 0;
        }
        if (state.getValue(SOURCE) || level.getFluidState(pos.above()).is(FluidTags.WATER)) {
            return MAX_FLOW;
        }
        int flow = 0;
        for (Direction direction : CONNECTIONS.keySet()) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (neighbor.getBlock() instanceof IrrigationChannelBlock) {
                flow = Math.max(flow, neighbor.getValue(FLOW) - 1);
            } else if (neighbor.getFluidState().is(FluidTags.WATER)) {
                return MAX_FLOW;
            }
        }
        return flow;
    }

    private void updateFlow(BlockState state, Level level, BlockPos pos) {
        int flow = flowAt(state, level, pos);
        if (flow != state.getValue(FLOW)) {
            // 옆 수로는 이 변화를 받아 저마다 다시 잰다.
            level.setBlock(pos, state.setValue(FLOW, flow), Block.UPDATE_ALL);
        }
        if (flow > 0 && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this)) {
            updateFlow(state, level, pos);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos,
                                   boolean movedByPiston) {
        if (!level.isClientSide) {
            updateFlow(state, level, pos);
        }
    }

    /** 물이 찬 동안 둘레의 마른 경작지를 적신다. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isWet(state)) {
            return;
        }
        level.scheduleTick(pos, this, INTERVAL);
        for (BlockPos soil : BlockPos.betweenClosed(pos.offset(-RADIUS, -1, -RADIUS), pos.offset(RADIUS, 0, RADIUS))) {
            if (!level.isLoaded(soil)) {
                continue;
            }
            BlockState farmland = level.getBlockState(soil);
            if (farmland.getBlock() instanceof FarmBlock && farmland.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                level.setBlock(soil, farmland.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
            }
        }
    }

    // 양동이로 붓고 떠내기

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        boolean source = state.getValue(SOURCE);
        if (stack.is(Items.WATER_BUCKET)) {
            // 이미 물목이거나 물이 마르는 차원이면 옆에 물을 쏟지도 않는다.
            if (source || level.dimensionType().ultraWarm()) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            pour(stack, new ItemStack(Items.BUCKET), state, true, level, pos, player, hand);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.BUCKET) && source) {
            pour(stack, new ItemStack(Items.WATER_BUCKET), state, false, level, pos, player, hand);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private void pour(ItemStack held, ItemStack result, BlockState state, boolean source, Level level, BlockPos pos,
                      Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
        BlockState next = state.setValue(SOURCE, source);
        level.setBlock(pos, next, Block.UPDATE_CLIENTS);
        updateFlow(next, level, pos);
        level.playSound(null, pos, source ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(player, source ? GameEvent.FLUID_PLACE : GameEvent.FLUID_PICKUP, pos);
    }
}
