package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.SprinklerBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 스프링클러 (설계 문서 9장). 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>물 양동이로 우클릭: 물을 채운다. 한 번 채우면 줄지 않는다 (물웅덩이와 같다).</li>
 *   <li>빈 양동이로 우클릭: 물을 도로 뜬다.</li>
 *   <li>레드스톤 신호를 받으면 멈춘다. 물이 마르는 차원(네더)에서는 채울 수 없고 돌지도 않는다.</li>
 * </ul>
 * 적시는 동작은 {@link SprinklerBlockEntity}.
 */
public class SprinklerBlock extends BaseEntityBlock {
    public static final MapCodec<SprinklerBlock> CODEC = simpleCodec(SprinklerBlock::new);
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4, 0, 4, 12, 1, 12),
            Block.box(6, 1, 6, 10, 9, 10),
            Block.box(1, 9, 1, 15, 11, 15));

    public SprinklerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILLED, false));
    }

    /** 지금 물을 뿌리는지: 물이 있고, 신호가 없고, 물이 마르지 않는 차원. */
    public static boolean isRunning(BlockState state, Level level, BlockPos pos) {
        return state.getValue(FILLED) && !level.dimensionType().ultraWarm() && !level.hasNeighborSignal(pos);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SprinklerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.SPRINKLER.get(), SprinklerBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        boolean filled = state.getValue(FILLED);
        if (stack.is(Items.WATER_BUCKET)) {
            if (filled || level.dimensionType().ultraWarm()) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            swap(stack, new ItemStack(Items.BUCKET), state.setValue(FILLED, true), level, pos, player, hand);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.BUCKET) && filled) {
            swap(stack, new ItemStack(Items.WATER_BUCKET), state.setValue(FILLED, false), level, pos, player, hand);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static void swap(ItemStack held, ItemStack result, BlockState next, Level level, BlockPos pos,
                             Player player, InteractionHand hand) {
        if (level.isClientSide) {
            return;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
        level.setBlock(pos, next, Block.UPDATE_ALL);
        level.playSound(null, pos, next.getValue(FILLED) ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_FILL,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isRunning(state, level, pos)) {
            return;
        }
        // 네 노즐에서 바깥으로 흩는 물방울. 게임 시간에 따라 돈다.
        double turn = level.getGameTime() * 0.2;
        for (int i = 0; i < 8; i++) {
            double angle = turn + i * Math.PI / 4;
            double distance = 0.5 + random.nextDouble() * 2.5;
            level.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.5 + Mth.cos((float) angle) * distance,
                    pos.getY() + 0.9 - distance * 0.15, pos.getZ() + 0.5 + Mth.sin((float) angle) * distance, 0, 0, 0);
        }
        if (random.nextInt(12) == 0) {
            level.playLocalSound(pos, SoundEvents.WEATHER_RAIN, SoundSource.BLOCKS, 0.08F, 1.6F, false);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
