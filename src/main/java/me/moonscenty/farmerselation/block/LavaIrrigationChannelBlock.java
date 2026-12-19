package me.moonscenty.farmerselation.block;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 용암 관개로: 용암을 담아 두고 열만 주변 화산 토양에 전하는 돌 수로 (설계 문서 6.2, 8.2).
 * <ul>
 *   <li>화면 없이: 용암 양동이로 누르면 채워지고, 빈 양동이로 누르면 다시 떠낸다 (가마솥과 같다).</li>
 *   <li>찬 동안만 열원이다 ({@link VolcanicSoilBlock#givesHeat}). 진짜 용암과 달리 흐르거나 불을 붙이지 않는다.</li>
 *   <li>옆 칸도 관개로면 그쪽 테두리가 열려 수로가 이어진다 (NORTH·EAST·SOUTH·WEST).</li>
 *   <li>화산 토양과 같은 높이(15)라 밭 사이에 묻으면 윗면이 맞는다. 부수면 담긴 용암은 사라진다 (가마솥과 같다).</li>
 * </ul>
 */
public class LavaIrrigationChannelBlock extends Block {
    public static final MapCodec<LavaIrrigationChannelBlock> CODEC = simpleCodec(LavaIrrigationChannelBlock::new);
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    /** 북·동·남·서 차례로 돈다 (데이터젠 결과가 매번 같도록 순서가 정해진 맵). */
    public static final Map<Direction, BooleanProperty> CONNECTIONS = Util.make(new EnumMap<>(Direction.class), map -> {
        map.put(Direction.NORTH, NORTH);
        map.put(Direction.EAST, EAST);
        map.put(Direction.SOUTH, SOUTH);
        map.put(Direction.WEST, WEST);
    });
    /** 용암이 찬 관개로의 밝기 (용암과 같다). */
    public static final int FILLED_LIGHT = 15;

    private static final VoxelShape BODY = Shapes.or(Block.box(0, 0, 0, 16, 10, 16),
            Block.box(0, 10, 0, 3, 15, 3), Block.box(13, 10, 0, 16, 15, 3),
            Block.box(0, 10, 13, 3, 15, 16), Block.box(13, 10, 13, 16, 15, 16));
    private static final Map<Direction, VoxelShape> RIMS = Map.of(
            Direction.NORTH, Block.box(3, 10, 0, 13, 15, 3), Direction.SOUTH, Block.box(3, 10, 13, 13, 15, 16),
            Direction.WEST, Block.box(0, 10, 3, 3, 15, 13), Direction.EAST, Block.box(13, 10, 3, 16, 15, 13));
    /** 찬 용암 위에는 설 수 있다 (높이 13). 빈 관개로는 바닥(10)까지 빠진다. */
    private static final VoxelShape LAVA = Block.box(0, 10, 0, 16, 13, 16);

    public LavaIrrigationChannelBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILLED, false)
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED, NORTH, EAST, SOUTH, WEST);
    }

    public static boolean isFilled(BlockState state) {
        return state.getValue(FILLED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return channelShape(state);
    }

    /** 이어지지 않은 쪽만 테두리가 선 수로 모양 ({@link IrrigationChannelBlock}도 같이 쓴다). */
    static VoxelShape channelShape(BlockState state) {
        VoxelShape shape = BODY;
        for (Map.Entry<Direction, BooleanProperty> e : CONNECTIONS.entrySet()) {
            if (!state.getValue(e.getValue())) {
                shape = Shapes.or(shape, RIMS.get(e.getKey()));
            }
        }
        return shape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = getShape(state, level, pos, context);
        return isFilled(state) ? Shapes.or(shape, LAVA) : shape;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    // 이어 붙이기

    private static boolean connects(BlockState neighbor) {
        return neighbor.getBlock() instanceof LavaIrrigationChannelBlock;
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

    // 양동이로 채우고 떠내기

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.LAVA_BUCKET) && !isFilled(state)) {
            setFilled(state, level, pos, player, true);
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.BUCKET) && isFilled(state)) {
            setFilled(state, level, pos, player, false);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.LAVA_BUCKET)));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static void setFilled(BlockState state, Level level, BlockPos pos, Player player, boolean filled) {
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(FILLED, filled), Block.UPDATE_ALL);
            level.gameEvent(player, filled ? GameEvent.FLUID_PLACE : GameEvent.FLUID_PICKUP, pos);
        }
    }
}
