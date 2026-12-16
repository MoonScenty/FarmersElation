package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.level.block.Blocks;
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
 * 화산 토양: 현무암을 괭이로 간 네더 경작지 (설계 문서 6.2, 8.2).
 * 바닐라 경작지의 수분 대신 열(HEAT 0~7)을 쓴다. 근처(가로 4칸, 위로 1칸)에 용암이나
 * {@link #HEAT_SOURCES} 블록이 있으면 무작위 틱에 7이 되고, 없으면 하나씩 식는다.
 * 다 식었는데 위에 작물이 없거나, 밟히거나(설정으로 끌 수 있다), 위가 막히면 현무암으로 돌아간다.
 * 경작지(FarmBlock)가 아니라서 바닐라 작물은 심을 수 없다. 네더 작물이 이 땅을 쓴다.
 */
public class VolcanicSoilBlock extends Block {
    public static final MapCodec<VolcanicSoilBlock> CODEC = simpleCodec(VolcanicSoilBlock::new);
    public static final int MAX_HEAT = 7;
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, MAX_HEAT);
    /** 다 달궈진 땅이 내는 빛 (마그마 블록과 같다). */
    public static final int HEATED_LIGHT = 3;
    /** 용암 말고도 땅을 달구는 블록 (마그마 블록, 용암 관개로). 관개로는 용암이 찼을 때만 친다. */
    public static final TagKey<Block> HEAT_SOURCES = BlockTags.create(FarmersElation.id("heat_sources"));
    /** 화산 토양에서 자라는 네더 작물. 바닐라 작물 성장 계산에서 이 땅을 경작지처럼 쳐 준다. */
    public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("volcanic_soil_crops"));
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);

    public VolcanicSoilBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HEAT, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEAT);
    }

    public static boolean isHeated(BlockState state) {
        return state.getValue(HEAT) == MAX_HEAT;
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
                ? defaultBlockState() : basalt();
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
            turnToBasalt(null, state, level, pos);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int heat = state.getValue(HEAT);
        if (isNearHeat(level, pos)) {
            if (heat < MAX_HEAT) {
                level.setBlock(pos, state.setValue(HEAT, MAX_HEAT), Block.UPDATE_CLIENTS);
            }
        } else if (heat > 0) {
            level.setBlock(pos, state.setValue(HEAT, heat - 1), Block.UPDATE_CLIENTS);
        } else if (!level.getBlockState(pos.above()).is(BlockTags.MAINTAINS_FARMLAND)) {
            turnToBasalt(null, state, level, pos);
        }
    }

    /** 바닐라 경작지가 물을 찾는 범위와 같다: 가로 4칸, 같은 높이와 한 칸 위. */
    public static boolean isNearHeat(LevelReader level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (level.getFluidState(p).is(FluidTags.LAVA) || givesHeat(level.getBlockState(p))) {
                return true;
            }
        }
        return false;
    }

    /** 열원 태그에 든 블록인지. 용암 관개로는 비어 있으면 열을 주지 않는다. */
    public static boolean givesHeat(BlockState state) {
        if (!state.is(HEAT_SOURCES)) {
            return false;
        }
        return !(state.getBlock() instanceof LavaIrrigationChannelBlock) || LavaIrrigationChannelBlock.isFilled(state);
    }

    /**
     * 네더 작물({@link #CROPS})에게는 경작지처럼 보인다: 바닐라 작물 성장 계산이 이 땅을 경작지로 세고,
     * 빛 조건 없이 살 수 있다. 나머지 식물은 원래 규칙대로 (바닐라 작물은 경작지가 아니라 못 심는다).
     */
    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing,
                                    BlockState plant) {
        return facing == Direction.UP && plant.is(CROPS) ? TriState.TRUE : TriState.DEFAULT;
    }

    /** 네더 작물의 성장 속도 계산에서 "젖은 경작지"처럼 쳐 주는 조건. */
    @Override
    public boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(HEAT) > 0;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (!level.isClientSide && CommonConfig.volcanicSoilTrampling()
                && CommonHooks.onFarmlandTrample(level, pos, basalt(), fallDistance, entity)) {
            turnToBasalt(entity, state, level, pos);
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    public static void turnToBasalt(@Nullable Entity entity, BlockState state, Level level, BlockPos pos) {
        BlockState basalt = pushEntitiesUp(state, basalt(), level, pos);
        level.setBlockAndUpdate(pos, basalt);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, basalt));
    }

    private static BlockState basalt() {
        return Blocks.BASALT.defaultBlockState();
    }

    /**
     * 괭이로 현무암 윗면이나 옆면을 누르면 화산 토양이 된다 (바닐라 흙 갈기와 같은 조건: 아랫면은 안 되고 위가 비어야 한다).
     * 바닐라 HoeItem이 묻는 도구 변형 이벤트에 답한다.
     */
    public static void tillBasalt(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() != ItemAbilities.HOE_TILL || !event.getState().is(Blocks.BASALT)) {
            return;
        }
        UseOnContext context = event.getContext();
        if (context.getClickedFace() != Direction.DOWN && context.getLevel().getBlockState(event.getPos().above()).isAir()) {
            event.setFinalState(ModBlocks.VOLCANIC_SOIL.get().defaultBlockState());
        }
    }
}
