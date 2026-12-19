package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.registry.ModVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 허수아비 (설계 문서 9장). 2칸 높이로 밭 위에도 세운다. 둘레 {@link #RADIUS}칸(17×17), 위아래 {@link #HEIGHT}칸의 밭을 지킨다.
 * <ul>
 *   <li>경작지가 밟혀도 흙으로 돌아가지 않는다 (플레이어와 몹 모두. 차원 경작지도 같은 이벤트를 쓴다).</li>
 *   <li>토끼가 당근을 갉아 먹지 않고, 여우가 열매 덤불을 따 먹지 않는다.</li>
 * </ul>
 * 자리는 관심 지점(POI)으로 찾는다. 주민 일터는 아니다.
 */
public class ScarecrowBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ScarecrowBlock> CODEC = simpleCodec(ScarecrowBlock::new);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** 가운데에서 바깥까지 칸 수 (17×17). */
    public static final int RADIUS = 8;
    public static final int HEIGHT = 4;
    /** 토끼는 이만큼 떨어진 당근까지 노린다 (바닐라 값). 길을 나설 때만 물으므로 그만큼 넓게 본다. */
    private static final int RABBIT_SEARCH = 16;

    private static final VoxelShape LOWER = Shapes.or(Block.box(7, 0, 7, 9, 9, 9), Block.box(4, 9, 4, 12, 16, 12));
    private static final VoxelShape UPPER = Block.box(3, 0, 3, 13, 16, 13);

    public ScarecrowBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    /** 이 자리를 지키는 허수아비가 있는지. reach는 지키는 범위에 더해서 볼 칸 수. */
    public static boolean guards(ServerLevel level, BlockPos pos, int reach) {
        return level.getPoiManager()
                .getInSquare(poi -> poi.is(ModVillagers.SCARECROW_POI.getKey()), pos, RADIUS + reach, PoiManager.Occupancy.ANY)
                .anyMatch(poi -> Math.abs(poi.getPos().getY() - pos.getY()) <= HEIGHT);
    }

    /** 지키는 밭은 밟혀도 그대로다. */
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getLevel() instanceof ServerLevel level && guards(level, event.getPos(), 0)) {
            event.setCanceled(true);
        }
    }

    /** 지키는 밭의 작물을 토끼와 여우가 먹지 못하게 한다. */
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        int reach = event.getEntity() instanceof Rabbit ? RABBIT_SEARCH : event.getEntity() instanceof Fox ? 2 : -1;
        if (reach >= 0 && event.getEntity().level() instanceof ServerLevel level
                && guards(level, event.getEntity().blockPosition(), reach)) {
            event.setCanGrief(false);
        }
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER : UPPER;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
        }
        // 경작지는 윗면이 한 픽셀 낮아 따로 받아 준다.
        return below.isFaceSturdy(level, pos.below(), Direction.UP)
                || below.getBlock() instanceof FarmBlock || below.getBlock() instanceof TilledSoilBlock;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean lower = state.getValue(HALF) == DoubleBlockHalf.LOWER;
        if (direction == (lower ? Direction.UP : Direction.DOWN)) {
            boolean paired = neighborState.is(this) && neighborState.getValue(HALF) != state.getValue(HALF);
            return paired ? state : Blocks.AIR.defaultBlockState();
        }
        if (lower && direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // 크리에이티브에서 윗칸을 부술 때 아랫칸이 아이템을 떨구지 않게 (문과 같다).
        if (!level.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos below = pos.below();
            BlockState lower = level.getBlockState(below);
            if (lower.is(this) && lower.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, 2001, below, Block.getId(lower));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
