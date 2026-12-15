package me.moonscenty.farmerselation.block;

import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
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
 * 압착기. 받침 쟁반 위 쇠테 통을 나무 틀의 쇠 나사로 눌러 기름과 즙을 짠다. 즙은 앞쪽 주둥이로 나온다.
 * 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>짤 재료를 들고 우클릭: 통에 넣는다.</li>
 *   <li>용기(유리병 등)를 들고 우클릭: 주둥이 앞에 놓는다.</li>
 *   <li>빈손 우클릭: 손잡이를 1/4바퀴 돌린다. 짤 것이 없으면 다 짠 것을 꺼낸다.</li>
 *   <li>웅크리고 빈손 우클릭: 다 짠 것, 없으면 용기, 없으면 재료를 꺼낸다.</li>
 * </ul>
 * 동작은 {@link FoodPressBlockEntity} 참고.
 * 블록 상태 모델(models/block/food_press_frame.json)은 나사와 손잡이를 뺀 틀이고, 나사와 손잡이
 * (food_press_screw.json)는 블록 엔티티 렌더러가 돌리며 그린다. 둘 다 북쪽이 기준이고,
 * FACING은 놓을 때 플레이어 쪽(주둥이 쪽)을 본다.
 */
public class FoodPressBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<FoodPressBlock> CODEC = simpleCodec(FoodPressBlock::new);

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {1, 0, 1, 15, 2, 15},          // 쟁반
            new double[] {7, 0.5, 0, 9, 1.5, 1},        // 주둥이
            new double[] {3, 2, 3, 13, 9, 13},          // 통 + 누름판
            new double[] {1, 2, 7, 3, 14, 9},           // 서쪽 기둥
            new double[] {13, 2, 7, 15, 14, 9},         // 동쪽 기둥
            new double[] {1, 12, 6.5, 15, 14, 9.5},     // 가로대
            new double[] {6.5, 9, 6.5, 9.5, 16, 9.5},   // 나사 + 머리
            new double[] {3, 14.5, 7.5, 13, 15.5, 8.5}); // 손잡이

    public FoodPressBlock(Properties properties) {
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
        return new FoodPressBlockEntity(pos, state);
    }

    /** 서버는 할 일이 없다. 클라이언트에서 손잡이를 돌아가게 그린다. */
    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide || type != ModBlockEntities.FOOD_PRESS.get()) {
            return null;
        }
        BlockEntityTicker<FoodPressBlockEntity> ticker = FoodPressBlockEntity::clientTick;
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof FoodPressBlockEntity press)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean ingredient = press.isPressable(stack);
        if (!ingredient && !press.isContainer(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack remainder = ingredient ? press.insertIngredient(stack.copy()) : press.insertContainer(stack.copy());
        int inserted = stack.getCount() - remainder.getCount();
        if (inserted <= 0) {
            // 다른 것이 들어 있거나 가득 찼다. 대신 돌리거나 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(inserted, player);
        if (ingredient) {
            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.5F, 1.4F);
        } else {
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.5F, 1.6F);
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FoodPressBlockEntity press)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            ItemStack taken = press.takeOutput();
            if (taken.isEmpty()) {
                taken = press.takeContainer();
            }
            if (taken.isEmpty()) {
                taken = press.takeInput();
            }
            give(level, pos, player, taken);
        } else if (!press.turn()) {
            give(level, pos, player, press.takeOutput());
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
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FoodPressBlockEntity press) {
            Containers.dropContents(level, pos, press.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
