package me.moonscenty.farmerselation.block;

import java.util.EnumMap;
import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 맷돌. 메뉴 없이 우클릭으로 다룬다 (설계 문서 3.3의 분쇄: 재료 투입 후 우클릭).
 * <ul>
 *   <li>곡물을 들고 우클릭: 손에 든 만큼 넣는다.</li>
 *   <li>빈손(또는 넣을 수 없는 것을 든 채) 우클릭: 맷돌을 돌린다. 누르고 있으면 계속 돈다.
 *       더 갈 것이 없으면 대신 다 된 가루를 꺼낸다.</li>
 *   <li>웅크리고 빈손 우클릭: 가루를, 가루가 없으면 넣어 둔 곡물을 꺼낸다.</li>
 * </ul>
 * 모델(models/block/millstone_base.json, millstone_upper.json)은 주둥이가 북쪽,
 * 어처구니가 동쪽을 보는 것이 기준이다. 윗돌은 {@code MillstoneRenderer}가 그린다.
 * FACING은 주둥이(앞)가 보는 방향으로, 놓을 때 플레이어 쪽을 본다.
 */
public class MillstoneBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<MillstoneBlock> CODEC = simpleCodec(MillstoneBlock::new);

    /** 북쪽 기준 모양을 FACING마다 돌려 둔다. 돌은 모서리 깎기를 무시한 사각기둥으로 잡는다. */
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        double[][] north = {
                {1, 0, 1, 15, 5, 15},   // 아랫돌
                {2, 5, 2, 14, 10, 14},  // 윗돌
                {14, 7, 7, 16, 15, 9},  // 어처구니
        };
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            for (double[] b : north) {
                shape = Shapes.or(shape, rotatedBox(b, facing));
            }
            SHAPES.put(facing, shape.optimize());
        }
    }

    public MillstoneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    /** 북쪽 기준 상자를 위에서 봤을 때 시계 방향으로 facing까지 돌린다 (블록 상태 모델의 y 회전과 같다). */
    private static VoxelShape rotatedBox(double[] b, Direction facing) {
        double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        // get2DDataValue: 남 0, 서 1, 북 2, 동 3 -> 북에서 시계 방향으로 몇 번 돌리는지
        int quarterTurns = (facing.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;
        for (int i = 0; i < quarterTurns; i++) {
            // (x, z) -> (16 - z, x): 90도 시계 방향
            double nx0 = 16 - z1, nx1 = 16 - z0;
            z0 = x0;
            z1 = x1;
            x0 = nx0;
            x1 = nx1;
        }
        return Block.box(x0, b[1], z0, x1, b[4], z1);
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof MillstoneBlockEntity millstone)
                || !millstone.isMillable(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack remainder = millstone.insert(stack.copy());
        int inserted = stack.getCount() - remainder.getCount();
        if (inserted <= 0) {
            // 다른 곡물이 들어 있거나 가득 찼다. 대신 맷돌을 돌리거나 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(inserted, player);
        level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8F, 0.8F);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MillstoneBlockEntity millstone)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            ItemStack taken = millstone.takeOutput();
            if (taken.isEmpty()) {
                taken = millstone.takeInput();
            }
            give(level, pos, player, taken);
        } else if (!millstone.crank()) {
            give(level, pos, player, millstone.takeOutput());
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
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MillstoneBlockEntity millstone) {
            Containers.dropContents(level, pos, millstone.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 블록 이벤트를 블록 엔티티로 넘긴다 (BaseEntityBlock과 같다). */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(id, param);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MillstoneBlockEntity(pos, state);
    }

    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.MILLSTONE.get()) {
            return null;
        }
        BlockEntityTicker<MillstoneBlockEntity> ticker = level.isClientSide
                ? MillstoneBlockEntity::clientTick
                : MillstoneBlockEntity::serverTick;
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
