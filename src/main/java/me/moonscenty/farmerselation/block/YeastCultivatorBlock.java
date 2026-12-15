package me.moonscenty.farmerselation.block;

import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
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
 * 효모 배양통 (설계 문서 5.3). 유약 바른 옹기 단지로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>갈색 버섯이나 효모를 들고 우클릭: 씨 효모를 넣는다 (처음 한 번).</li>
 *   <li>설탕을 들고 우클릭: 먹이를 넣는다 (8개까지). 설탕 하나가 2분 뒤 효모 하나가 된다.</li>
 *   <li>빈손 우클릭: 다 자란 효모를 모두 거둔다. 없으면 무엇이 모자란지 알려 준다.</li>
 * </ul>
 * 동작은 {@link YeastCultivatorBlockEntity} 참고. 거품은 렌더러가 그린다.
 * 기준 방향은 북쪽(앞, 뚜껑이 들린 쪽)이고 FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class YeastCultivatorBlock extends BaseEntityBlock {
    public static final MapCodec<YeastCultivatorBlock> CODEC = simpleCodec(YeastCultivatorBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final String NEED_STARTER_KEY = "message.farmerselation.yeast_cultivator.need_starter";
    private static final String NEED_SUGAR_KEY = "message.farmerselation.yeast_cultivator.need_sugar";
    private static final String GROWING_KEY = "message.farmerselation.yeast_cultivator.growing";

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {2, 0, 2, 14, 10, 14},      // 몸통
            new double[] {4, 10, 4, 12, 12, 12},     // 아가리 테
            new double[] {3.5, 12, 3, 12.5, 15, 12}); // 들린 뚜껑

    public YeastCultivatorBlock(Properties properties) {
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
        return new YeastCultivatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.YEAST_CULTIVATOR.get(), YeastCultivatorBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof YeastCultivatorBlockEntity cultivator)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (cultivator.canSeed(stack)) {
            if (!level.isClientSide) {
                cultivator.seed();
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (cultivator.canFeed(stack)) {
            if (!level.isClientSide) {
                stack.consume(cultivator.feed(stack.getCount()), player);
                level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.5F, 1.4F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof YeastCultivatorBlockEntity cultivator)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack harvested = cultivator.harvest();
        if (!harvested.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, harvested);
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.BLOCKS, 0.6F, 1.3F);
        } else {
            player.displayClientMessage(status(cultivator), true);
        }
        return InteractionResult.CONSUME;
    }

    /** 거둘 효모가 없을 때 알림: 씨 효모가 없음 / 설탕이 없음 / 자라는 중. */
    public static Component status(YeastCultivatorBlockEntity cultivator) {
        if (!cultivator.isSeeded()) {
            return Component.translatable(NEED_STARTER_KEY);
        }
        if (cultivator.getSugar() == 0) {
            return Component.translatable(NEED_SUGAR_KEY);
        }
        return Component.translatable(GROWING_KEY, cultivator.getSugar());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof YeastCultivatorBlockEntity cultivator) {
            Containers.dropContents(level, pos, cultivator.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 자라는 동안 아가리 위로 기포가 터진다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof YeastCultivatorBlockEntity cultivator) || !cultivator.isGrowing()
                || random.nextInt(3) != 0) {
            return;
        }
        level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + (5.5 + random.nextDouble() * 5.0) / 16.0,
                pos.getY() + 11.5 / 16.0, pos.getZ() + (5.5 + random.nextDouble() * 5.0) / 16.0, 0.0, 0.01, 0.0);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
