package me.moonscenty.farmerselation.block;

import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 병입기 (설계 문서 5.3~5.4). 나무 받침판 위 레버식 코르크 압입기로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>빈 와인병을 들고 우클릭: 고리에 세운다.</li>
 *   <li>코르크를 들고 우클릭: 코르크 상자에 넣는다 (16개까지).</li>
 *   <li>숙성 와인을 들고 우클릭: 와인병에 한 병씩 붓고 빈 유리병을 돌려받는다. 같은 품종 두 병이면 가득 찬다.</li>
 *   <li>빈손 우클릭: 다 막은 병이 있으면 꺼낸다. 가득 찬 병이면 레버를 눌러 코르크로 막는다.
 *       웅크리고 누르면 아직 붓지 않은 빈 와인병을 꺼낸다. 그 밖에는 무엇이 모자란지 알려 준다.</li>
 * </ul>
 * 동작은 {@link BottlingStationBlockEntity} 참고. 누름대와 레버, 고리 안 병은 렌더러가 그린다.
 * 기준 방향은 북쪽(앞쪽, 레버 손잡이 쪽)이고 FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class BottlingStationBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<BottlingStationBlock> CODEC = simpleCodec(BottlingStationBlock::new);

    private static final String NEED_BOTTLE_KEY = "message.farmerselation.bottling_station.need_bottle";
    private static final String NEED_WINE_KEY = "message.farmerselation.bottling_station.need_wine";
    private static final String NEED_CORK_KEY = "message.farmerselation.bottling_station.need_cork";

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {1, 0, 1, 15, 2, 15},       // 받침판
            new double[] {6, 2, 11, 10, 15, 15},     // 기둥
            new double[] {7, 11.5, 6, 9, 15, 12},    // 팔과 누름대
            new double[] {6, 2, 6, 10, 11, 10},      // 고리와 병 자리
            new double[] {2, 2, 9, 6, 5, 13},        // 코르크 상자
            new double[] {9.75, 10, 1.5, 11.25, 15, 12.5}); // 레버

    public BottlingStationBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BottlingStationBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide || type != ModBlockEntities.BOTTLING_STATION.get()) {
            return null;
        }
        BlockEntityTicker<BottlingStationBlockEntity> ticker = BottlingStationBlockEntity::clientTick;
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof BottlingStationBlockEntity station)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (station.canPlaceBottle(stack)) {
            if (!level.isClientSide) {
                station.placeBottle();
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (station.canAddCork(stack)) {
            if (!level.isClientSide) {
                stack.consume(station.addCorks(stack.getCount()), player);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (station.canPour(stack)) {
            if (!level.isClientSide) {
                station.pour(stack);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.9F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ModItems.EMPTY_WINE_BOTTLE.get()) || stack.is(ModItems.CORK.get())
                || BottlingStationBlockEntity.isAgedWine(stack)) {
            // 넣을 수 없을 때(자리가 찼거나 품종이 다를 때) 병입기 재료를 든 채 누르면 빈손 동작(병 꺼내기,
            // 레버 누르기)으로 넘기지 않고 무엇이 모자란지만 알린다.
            if (!level.isClientSide && !station.hasFinishedBottle()) {
                player.displayClientMessage(missing(station), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof BottlingStationBlockEntity station)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (station.hasFinishedBottle() || (player.isSecondaryUseActive() && station.hasEmptyBottle())) {
            ItemStack taken = station.takeBottle();
            if (!taken.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, taken);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.4F);
                return InteractionResult.CONSUME;
            }
        }
        if (station.canCork()) {
            station.cork();
            level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.4F, 1.6F);
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.8F, 1.2F);
            return InteractionResult.CONSUME;
        }
        station.press();
        level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.3F, 1.8F);
        player.displayClientMessage(missing(station), true);
        return InteractionResult.CONSUME;
    }

    /** 병입하려면 무엇이 모자란지. */
    public static Component missing(BottlingStationBlockEntity station) {
        if (!station.hasEmptyBottle()) {
            return Component.translatable(NEED_BOTTLE_KEY);
        }
        if (station.getServings() < BottlingStationBlockEntity.SERVINGS) {
            return Component.translatable(NEED_WINE_KEY, station.getServings(), BottlingStationBlockEntity.SERVINGS);
        }
        return Component.translatable(NEED_CORK_KEY);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BottlingStationBlockEntity station) {
            Containers.dropContents(level, pos, station.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 블록 이벤트(누름대 움직임)를 블록 엔티티로 넘긴다. */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(id, param);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
