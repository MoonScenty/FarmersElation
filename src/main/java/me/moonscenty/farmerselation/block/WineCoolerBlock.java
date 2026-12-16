package me.moonscenty.farmerselation.block;

import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 와인 냉각통 (설계 문서 5.3). 은빛 얼음 양동이로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>얼음·꽁꽁 언 얼음·푸른 얼음을 들고 우클릭: 얼음을 채운다 (8칸까지).</li>
 *   <li>병입 와인을 들고 우클릭: 얼음에 꽂는다 (두 병까지). 1분 뒤 얼음 한 칸을 써서 차가운 와인이 된다.</li>
 *   <li>빈손 우클릭: 병을 꺼낸다 (다 식은 병부터). 비었으면 무엇이 모자란지 알려 준다.</li>
 * </ul>
 * 동작은 {@link WineCoolerBlockEntity} 참고. 얼음과 병은 렌더러가 그린다. 부수면 병은 떨어지고 얼음은 녹아 없어진다.
 * 기준 방향은 북쪽이고 손잡이가 동서에 달려 있다. FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class WineCoolerBlock extends BaseEntityBlock {
    public static final MapCodec<WineCoolerBlock> CODEC = simpleCodec(WineCoolerBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final String NEED_BOTTLE_KEY = "message.farmerselation.wine_cooler.need_bottle";
    private static final String NEED_ICE_KEY = "message.farmerselation.wine_cooler.need_ice";

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {2.5, 0, 2.5, 13.5, 11, 13.5},   // 양동이
            new double[] {1.5, 6.5, 6, 14.5, 10, 10});    // 손잡이

    public WineCoolerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WineCoolerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.WINE_COOLER.get(), WineCoolerBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (cooler.canAddIce(stack)) {
            if (!level.isClientSide) {
                cooler.addIce(stack);
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7F, 1.5F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (cooler.canInsert(stack)) {
            if (!level.isClientSide) {
                cooler.insert(stack);
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.GLASS_HIT, SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (WineCoolerBlockEntity.accepts(stack) || WineCoolerBlockEntity.iceValue(stack) > 0) {
            // 가득 찼을 때 병이나 얼음을 든 채 누르면 빈손 동작(병 꺼내기)으로 넘기지 않는다.
            return ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = cooler.take();
        if (!taken.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.2F);
        } else {
            player.displayClientMessage(Component.translatable(cooler.getIce() > 0 ? NEED_BOTTLE_KEY : NEED_ICE_KEY), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler) {
            Containers.dropContents(level, pos, cooler.getBottles());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 식히는 동안 얼음 위로 냉기(눈송이)가 피어오른다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler) || !cooler.isChilling()
                || random.nextInt(4) != 0) {
            return;
        }
        level.addParticle(ParticleTypes.SNOWFLAKE, pos.getX() + (4.0 + random.nextDouble() * 8.0) / 16.0,
                pos.getY() + 10.0 / 16.0, pos.getZ() + (4.0 + random.nextDouble() * 8.0) / 16.0, 0.0, 0.02, 0.0);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
