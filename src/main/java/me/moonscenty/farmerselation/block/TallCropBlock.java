package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.TriState;

/**
 * 2칸 높이로 자라는 4단계(age 0~3) 작물. age 1부터 윗칸이 생기고, 두 칸은 같은 age를 가진다. 성장은 아랫칸만 랜덤 틱을 받는다.
 * <p>
 * 우클릭 수확 모드(Right Click Harvest, Harvest with Ease, Quark)와 주민, 벌은 {@link CropBlock}만 작물로 알아본다. 그래서 2칸
 * 식물(DoublePlantBlock)이 아니라 CropBlock을 잇고, 두 칸을 잇는 규칙은 여기에 둔다. 이들은 누른 칸 하나의 age만 바꾸므로
 * {@link #onPlace}가 나머지 칸을 맞춘다.
 */
public class TallCropBlock extends CropBlock {
    public static final int MAX_AGE = 3;
    /** 이 age부터 윗칸이 있다. */
    public static final int DOUBLE_FROM_AGE = 1;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape[] LOWER_SHAPE_BY_AGE = {
            Block.box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    };
    private static final VoxelShape[] UPPER_SHAPE_BY_AGE = {
            Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 11.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0)
    };

    private final Supplier<? extends ItemLike> seed;

    public TallCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(properties);
        this.seed = seed;
        registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, HALF);
    }

    @Override
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seed.get();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = state.getValue(AGE);
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER_SHAPE_BY_AGE[age] : UPPER_SHAPE_BY_AGE[age];
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        // 윗칸이 있는 단계에서 짝이 사라지면 같이 사라진다.
        Direction toOther = state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
        if (isDouble(state.getValue(AGE)) && direction == toOther
                && !(neighborState.is(this) && neighborState.getValue(HALF) != state.getValue(HALF))) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /**
     * 다른 모드나 벌이 한 칸의 age만 바꿨을 때 나머지 칸을 맞춘다. 처음 놓을 때는 건드리지 않는다.
     */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!(level instanceof ServerLevel server) || !oldState.is(this) || state == oldState) {
            return;
        }
        int age = state.getValue(AGE);
        if (oldState.getValue(HALF) == DoubleBlockHalf.LOWER) {
            if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
                matchUpper(server, state, pos, oldState);
            }
        } else if (!isLower(level.getBlockState(pos.below()))) {
            return; // 짝 없는 윗칸은 곧 사라진다
        } else if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            // 벌은 윗칸도 아랫칸 모양으로 키워 놓는다. 윗칸으로 되돌리고 작물 전체를 그 단계로 키운다.
            level.setBlock(pos, oldState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.setBlock(pos.below(), level.getBlockState(pos.below()).setValue(AGE, age), Block.UPDATE_ALL);
        } else if (!isDouble(age)) {
            harvestFromUpper(server, pos.below());
        }
    }

    /** 아랫칸의 age가 바뀌면 윗칸을 만들거나 맞추거나 없앤다. 위가 막혀 있으면 자라지 않은 것으로 되돌린다. */
    private void matchUpper(ServerLevel level, BlockState lower, BlockPos lowerPos, BlockState oldLower) {
        BlockPos above = lowerPos.above();
        if (!isDouble(lower.getValue(AGE))) {
            if (level.getBlockState(above).is(this)) {
                level.setBlock(above, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        } else if (canGrowInto(level, above)) {
            level.setBlock(above, lower.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        } else if (!isDouble(oldLower.getValue(AGE))) {
            level.setBlock(lowerPos, oldLower, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    /**
     * 윗칸을 눌러 거둔 것: 수확 모드는 윗칸을 처음 단계로 되돌리는데, 수확물은 아랫칸에만 있어 아무것도 나오지 않는다. 대신
     * 아랫칸의 수확물을 씨앗 하나를 빼고 내놓고 처음 단계로 되돌린다.
     */
    private void harvestFromUpper(ServerLevel level, BlockPos lowerPos) {
        BlockState lower = level.getBlockState(lowerPos);
        if (isMaxAge(lower)) {
            boolean replanted = false;
            for (ItemStack drop : Block.getDrops(lower, level, lowerPos, null)) {
                if (!replanted && drop.is(seed.get().asItem())) {
                    drop.shrink(1);
                    replanted = true;
                }
                Block.popResource(level, lowerPos, drop);
            }
        }
        level.setBlock(lowerPos, lower.setValue(AGE, 0), Block.UPDATE_ALL);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // 심을 때는 아랫칸 하나만 놓는다.
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        // 윗칸은 자라면서 생긴다.
    }

    /** 윗칸을 부숴도 아랫칸의 수확물이 한 번만 나오게, 두 칸이 다 있을 때 떨군다 (바닐라 2칸 식물과 같다). */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            if (!player.isCreative()) {
                dropResources(state, level, pos, null, player, player.getMainHandItem());
            } else if (state.getValue(HALF) == DoubleBlockHalf.UPPER && isLower(level.getBlockState(pos.below()))) {
                // 크리에이티브에서는 아랫칸이 이웃 갱신으로 부서지며 떨구지 않게 먼저 없앤다.
                BlockState lower = level.getBlockState(pos.below());
                level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, LevelEvent.PARTICLES_DESTROY_BLOCK, pos.below(), Block.getId(lower));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity,
                              ItemStack tool) {
        super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, tool); // 이미 떨궜다
    }

    /** 두 칸이 같은 무작위 모델을 쓴다. */
    @Override
    protected long getSeed(BlockState state, BlockPos pos) {
        return Mth.getSeed(pos.getX(), state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.getY() : pos.getY() - 1, pos.getZ());
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return false;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return isLower(soil);
        }
        if (!survivesHere(level, pos)) {
            return false;
        }
        TriState decision = soil.canSustainPlant(level, below, Direction.UP, state);
        return decision.isDefault() ? mayPlaceOn(soil, level, below) : decision.isTrue();
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof FarmBlock;
    }

    /** 아랫칸이 이 자리에서 살 수 있는지 (땅 말고 다른 조건). 바닐라 작물처럼 빛이 있어야 한다. */
    protected boolean survivesHere(LevelReader level, BlockPos lowerPos) {
        return CropBlock.hasSufficientLight(level, lowerPos);
    }

    /** 아랫칸 자리에서 자랄 수 있는지 (윗칸 자리 말고). 바닐라 작물처럼 빛이 있어야 한다. */
    protected boolean canGrowHere(LevelReader level, BlockPos lowerPos) {
        return CropBlock.hasSufficientLight(level, lowerPos);
    }

    /** 이번 무작위 틱을 건너뛸지. 단계가 절반이라 1/3을 건너뛴다. */
    protected boolean skipsTick(ServerLevel level, BlockPos pos, RandomSource random) {
        return random.nextInt(3) == 0;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && !isMaxAge(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1) || skipsTick(level, pos, random)) {
            return;
        }
        float speed = getGrowthSpeed(state, level, pos);
        boolean chance = random.nextInt((int) (25.0F / speed) + 1) == 0;
        if (CommonHooks.canCropGrow(level, pos, state, chance)) {
            if (grow(level, state, pos, 1)) {
                CommonHooks.fireCropGrowPost(level, pos, state);
            }
        }
    }

    private boolean grow(ServerLevel level, BlockState lowerState, BlockPos lowerPos, int ageIncrement) {
        int age = Math.min(lowerState.getValue(AGE) + ageIncrement, MAX_AGE);
        if (!canGrow(level, lowerPos, lowerState, age)) {
            return false;
        }
        BlockState grown = lowerState.setValue(AGE, age);
        level.setBlock(lowerPos, grown, Block.UPDATE_CLIENTS);
        if (isDouble(age)) {
            // 아이템을 쓰는 동안에는 onPlace가 나중에 불리므로 여기서도 놓는다.
            level.setBlock(lowerPos.above(), grown.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        }
        return true;
    }

    private boolean canGrow(LevelReader level, BlockPos lowerPos, BlockState lowerState, int targetAge) {
        return !isMaxAge(lowerState)
                && canGrowHere(level, lowerPos)
                && (!isDouble(targetAge) || canGrowInto(level, lowerPos.above()));
    }

    private boolean canGrowInto(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(this);
    }

    private boolean isLower(BlockState state) {
        return state.is(this) && state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    private static boolean isDouble(int age) {
        return age >= DOUBLE_FROM_AGE;
    }

    @Nullable
    private LowerHalf getLowerHalf(LevelReader level, BlockPos pos, BlockState state) {
        if (isLower(state)) {
            return new LowerHalf(pos, state);
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return isLower(belowState) ? new LowerHalf(below, belowState) : null;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return canAdvance(level, pos, state);
    }

    /** 이 칸(윗칸이든 아랫칸이든)의 작물을 한 단계 키울 수 있는지. */
    protected boolean canAdvance(LevelReader level, BlockPos pos, BlockState state) {
        LowerHalf lower = getLowerHalf(level, pos, state);
        return lower != null && canGrow(level, lower.pos(), lower.state(), lower.state().getValue(AGE) + 1);
    }

    /** 이 칸의 작물을 한 단계 키운다. */
    protected void advance(ServerLevel level, BlockPos pos, BlockState state) {
        LowerHalf lower = getLowerHalf(level, pos, state);
        if (lower != null) {
            grow(level, lower.state(), lower.pos(), 1);
        }
    }

    /** 뼛가루와 다른 모드의 성장 도구. 한 번에 한 단계. */
    @Override
    public void growCrops(Level level, BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel server) {
            advance(server, pos, state);
        }
    }

    private record LowerHalf(BlockPos pos, BlockState state) {
    }
}
