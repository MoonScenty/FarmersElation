package me.moonscenty.farmerselation.block;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.block.entity.SeasoningShelfBlockEntity;
import net.minecraft.Util;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 조미료 선반 (설계 문서 3.2). 벽에 붙이는 얇은 두 줄 선반으로, 여섯 칸에 조미료를 한 묶음씩 둔다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>조미료를 들고 칸을 우클릭: 든 만큼 그 칸에 둔다. 다른 것이 있으면 같은 조미료가 있는 칸, 없으면 첫 빈 칸.</li>
 *   <li>빈손으로 칸을 우클릭: 그 칸을 통째로 집는다. 웅크리면 하나만 집는다.</li>
 *   <li>호퍼로 위·옆에서 채우고 아래로 꺼낸다. 비교기는 찬 정도를 읽는다.</li>
 * </ul>
 * 기준 방향은 북쪽(앞면)이고 뒤판이 벽에 붙는다.
 */
public class SeasoningShelfBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<SeasoningShelfBlock> CODEC = simpleCodec(SeasoningShelfBlock::new);
    private static final Map<Direction, VoxelShape> SHAPES = Util.make(new EnumMap<>(Direction.class), map -> {
        map.put(Direction.NORTH, Block.box(0, 0, 10, 16, 16, 16));
        map.put(Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 6));
        map.put(Direction.WEST, Block.box(10, 0, 0, 16, 16, 16));
        map.put(Direction.EAST, Block.box(0, 0, 0, 6, 16, 16));
    });

    public SeasoningShelfBlock(Properties properties) {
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

    /** 벽을 눌러 놓으면 그 벽에 등을 대고, 바닥이나 천장이면 놓는 사람을 본다. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SeasoningShelfBlockEntity(pos, state);
    }

    /** 누른 곳의 칸 번호: 아래 줄 0~2, 위 줄 3~5. 줄 안에서는 모델 x가 작은 쪽부터 ({@link WineRackBlock#slotAt}과 같다). */
    public static int slotAt(BlockState state, BlockPos pos, Vec3 hit) {
        Direction right = state.getValue(FACING).getClockWise();
        double along = right.getAxis().choose(hit.x - pos.getX(), hit.y - pos.getY(), hit.z - pos.getZ());
        double modelX = right.getAxisDirection() == Direction.AxisDirection.POSITIVE ? along : 1.0 - along;
        int column = Math.clamp((int) (modelX * SeasoningShelfBlockEntity.COLUMNS), 0, SeasoningShelfBlockEntity.COLUMNS - 1);
        return (hit.y - pos.getY() < 0.5 ? 0 : SeasoningShelfBlockEntity.COLUMNS) + column;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!SeasoningShelfBlockEntity.accepts(stack) || !(level.getBlockEntity(pos) instanceof SeasoningShelfBlockEntity shelf)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack left = shelf.insert(stack.copy(), slotAt(state, pos, hit.getLocation()));
            if (left.getCount() == stack.getCount()) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, left);
            }
            level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_INSERT, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof SeasoningShelfBlockEntity shelf)) {
            return InteractionResult.PASS;
        }
        int slot = slotAt(state, pos, hit.getLocation());
        if (shelf.getItem(slot).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, shelf.take(slot, player.isSecondaryUseActive() ? 1 : 64));
            level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SeasoningShelfBlockEntity shelf) {
            for (int slot = 0; slot < SeasoningShelfBlockEntity.SLOTS; slot++) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), shelf.getItem(slot).copy());
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SeasoningShelfBlockEntity shelf ? shelf.signal() : 0;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
