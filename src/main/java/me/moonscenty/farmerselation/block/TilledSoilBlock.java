package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 차원 경작지의 공통 규칙: 돌을 괭이로 갈아 만들고, 바닐라 경작지의 수분 대신 차원의 기운(0~7)을 쓴다.
 * 근처(가로 4칸, 위로 1칸)에 기운의 원천이 있으면 무작위 틱에 7이 되고, 없으면 하나씩 빠진다.
 * 다 빠졌는데 위에 작물이 없거나, 밟히거나(설정으로 끌 수 있다), 위가 막히면 원래 돌로 돌아간다.
 * 경작지(FarmBlock)가 아니라서 바닐라 작물은 심을 수 없다. {@link #crops()} 작물에게만 경작지처럼 보인다.
 * 화산 토양(현무암, 열), 엔드 토양(엔드 돌, 에너지), 진홍빛·뒤틀린 경작지(나일리움, 포자), 비옥한 땅들이 이 틀을 쓴다.
 */
public abstract class TilledSoilBlock extends Block {
    public static final int MAX_CHARGE = 7;
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);

    protected TilledSoilBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(charge(), 0));
    }

    /** 이 땅의 기운 속성 (열, 에너지). 0~{@link #MAX_CHARGE}. */
    protected abstract IntegerProperty charge();

    /** 갈기 전의 돌. 다 빠지거나 밟히면 이것으로 돌아가고, 부수면 이것이 나온다. */
    protected abstract BlockState untilled();

    /** 근처에 기운의 원천이 있는지 (가로 4칸, 같은 높이와 한 칸 위). */
    protected abstract boolean isNearSource(LevelReader level, BlockPos pos);

    /** 이 땅을 경작지처럼 쓰는 작물. */
    protected abstract TagKey<Block> crops();

    /** 밟으면 돌로 돌아가는지 (설정). */
    protected abstract boolean tramples();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(charge());
    }

    /** 지금 남은 기운 (0~{@link #MAX_CHARGE}). */
    public int chargeOf(BlockState state) {
        return state.getValue(charge());
    }

    /** 기운이 가득 찬 상태인지 (빛나는 모델과 빛). */
    public boolean isFull(BlockState state) {
        return state.getValue(charge()) == MAX_CHARGE;
    }

    /** 비옥한 땅인지 (재 퇴비로 만든 땅). 위의 차원 작물이 더 빨리 자란다 ({@link SoilBoundCropBlock}). */
    public boolean isRich() {
        return false;
    }

    /** 기운이 조금이라도 남았는지 (작물이 자라는 조건). */
    public boolean isCharged(BlockState state) {
        return state.getValue(charge()) > 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return !above.isSolid() || above.getBlock() instanceof FenceGateBlock || above.getBlock() instanceof MovingPistonBlock;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().canSurvive(context.getLevel(), context.getClickedPos())
                ? defaultBlockState() : untilled();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
                                     BlockPos pos, BlockPos facingPos) {
        if (facing == Direction.UP && !state.canSurvive(level, pos)) {
            level.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, facing, facingState, level, pos, facingPos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            revert(null, state, level, pos);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int charge = state.getValue(charge());
        if (isNearSource(level, pos)) {
            if (charge < MAX_CHARGE) {
                level.setBlock(pos, state.setValue(charge(), MAX_CHARGE), Block.UPDATE_CLIENTS);
            }
        } else if (charge > 0) {
            level.setBlock(pos, state.setValue(charge(), charge - 1), Block.UPDATE_CLIENTS);
        } else if (!level.getBlockState(pos.above()).is(BlockTags.MAINTAINS_FARMLAND)) {
            revert(null, state, level, pos);
        }
    }

    /** 바닐라 경작지가 물을 찾는 범위와 같다: 가로 4칸, 같은 높이와 한 칸 위. */
    protected static Iterable<BlockPos> sourceArea(BlockPos pos) {
        return BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4));
    }

    /**
     * {@link #crops()} 작물에게는 경작지처럼 보인다: 바닐라 작물 성장 계산이 이 땅을 경작지로 세고,
     * 빛 조건 없이 살 수 있다. 나머지 식물은 원래 규칙대로 (바닐라 작물은 경작지가 아니라 못 심는다).
     */
    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing,
                                    BlockState plant) {
        return facing == Direction.UP && plant.is(crops()) ? TriState.TRUE : TriState.DEFAULT;
    }

    /** 작물의 성장 속도 계산에서 "젖은 경작지"처럼 쳐 주는 조건. */
    @Override
    public boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
        return isCharged(state);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (!level.isClientSide && tramples()
                && CommonHooks.onFarmlandTrample(level, pos, untilled(), fallDistance, entity)) {
            revert(entity, state, level, pos);
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    /** 원래 돌로 되돌린다 (위에 선 것들은 밀어 올린다). */
    public void revert(@Nullable Entity entity, BlockState state, Level level, BlockPos pos) {
        BlockState stone = pushEntitiesUp(state, untilled(), level, pos);
        level.setBlockAndUpdate(pos, stone);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, stone));
    }

    /**
     * 괭이로 돌 윗면이나 옆면을 누르면 이 땅이 된다 (바닐라 흙 갈기와 같은 조건: 아랫면은 안 되고 위가 비어야 한다).
     * 바닐라 HoeItem이 묻는 도구 변형 이벤트에 답한다.
     */
    protected static void till(BlockEvent.BlockToolModificationEvent event, Block stone, BlockState tilled) {
        if (event.getItemAbility() != ItemAbilities.HOE_TILL || !event.getState().is(stone)) {
            return;
        }
        UseOnContext context = event.getContext();
        if (context.getClickedFace() != Direction.DOWN && context.getLevel().getBlockState(event.getPos().above()).isAir()) {
            event.setFinalState(tilled);
        }
    }
}
