package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 2칸 높이로 자라는 4단계(age 0~3) 작물. age 1부터 윗칸이 생기고, 두 칸은 같은 age를 가진다.
 * 바닐라 벌레잡이풀 작물(PitcherCropBlock)과 같은 방식이다. 성장은 아랫칸만 랜덤 틱을 받는다.
 */
public class TallCropBlock extends DoublePlantBlock implements BonemealableBlock {
    public static final int MAX_AGE = 3;
    /** 이 age부터 윗칸이 있다. */
    public static final int DOUBLE_FROM_AGE = 1;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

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
        builder.add(AGE);
        super.createBlockStateDefinition(builder);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = state.getValue(AGE);
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? LOWER_SHAPE_BY_AGE[age] : UPPER_SHAPE_BY_AGE[age];
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (isDouble(state.getValue(AGE))) {
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // 심을 때는 아랫칸 하나만 놓는다.
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        // DoublePlantBlock은 여기서 윗칸을 같이 놓지만, 작물은 자라면서 윗칸이 생긴다.
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return false;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (isLower(state) && !survivesHere(level, pos)) {
            return false;
        }
        return super.canSurvive(state, level, pos);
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
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(seed.get());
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
        float speed = CropGrowth.speed(state, level, pos);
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

    private static boolean isMaxAge(BlockState state) {
        return state.getValue(AGE) >= MAX_AGE;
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

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        advance(level, pos, state);
    }

    private record LowerHalf(BlockPos pos, BlockState state) {
    }

    /** CropBlock의 protected 성장 속도 계산(물 댄 경작지, 줄 심기 보너스)을 빌려 쓰기 위한 통로. */
    private abstract static class CropGrowth extends CropBlock {
        private CropGrowth(Properties properties) {
            super(properties);
        }

        static float speed(BlockState state, BlockGetter level, BlockPos pos) {
            return getGrowthSpeed(state, level, pos);
        }
    }
}
