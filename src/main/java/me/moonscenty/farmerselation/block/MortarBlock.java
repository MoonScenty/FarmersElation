package me.moonscenty.farmerselation.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 절구. 작은 돌 그릇에 나무 공이가 비스듬히 꽂혀 있다. 향신료·허브·식재료를 빻는 데 쓴다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>빻을 재료를 들고 우클릭: 그릇에 넣는다.</li>
 *   <li>빈손 우클릭: 한 번 빻는다. 빻을 것이 없으면 다 빻은 것을 꺼낸다.</li>
 *   <li>웅크리고 빈손 우클릭: 다 빻은 것, 없으면 재료를 꺼낸다.</li>
 * </ul>
 * 동작은 {@link MortarBlockEntity} 참고. 모델(models/block/mortar.json)은 북쪽이 기준이고, FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class MortarBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<MortarBlock> CODEC = simpleCodec(MortarBlock::new);

    /** 팔각 그릇(가운데 + 앞뒤) + 그릇 위로 나온 공이 손잡이. */
    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {3, 0, 5, 13, 7, 11},
            new double[] {5, 0, 3, 11, 7, 13},
            new double[] {4, 0, 4, 12, 7, 12},
            new double[] {9, 7, 7, 12, 12, 9});

    public MortarBlock(Properties properties) {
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
        return new MortarBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof MortarBlockEntity mortar)
                || !mortar.isGrindable(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack remainder = mortar.insert(stack.copy());
        int inserted = stack.getCount() - remainder.getCount();
        if (inserted <= 0) {
            // 다른 재료가 들어 있거나 가득 찼다. 대신 빻거나 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(inserted, player);
        level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.5F, 1.4F);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MortarBlockEntity mortar)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            ItemStack taken = mortar.takeOutput();
            if (taken.isEmpty()) {
                taken = mortar.takeInput();
            }
            give(level, pos, player, taken);
        } else if (!mortar.pound()) {
            give(level, pos, player, mortar.takeOutput());
        }
        return InteractionResult.CONSUME;
    }

    private static void give(Level level, BlockPos pos, Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemHandlerHelper.giveItemToPlayer(player, stack);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                (level.random.nextFloat() - level.random.nextFloat()) * 1.4F + 2.0F);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MortarBlockEntity mortar) {
            Containers.dropContents(level, pos, mortar.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
