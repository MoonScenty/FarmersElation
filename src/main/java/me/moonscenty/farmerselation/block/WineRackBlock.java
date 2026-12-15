package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 와인 보관대 (설계 문서 5.4). 3x3 칸 오크 선반에 병입 와인을 눕혀 꽂는다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>병입 와인을 들고 앞면 칸을 우클릭: 그 칸에 꽂는다. 차 있으면 첫 빈 칸.</li>
 *   <li>빈손으로 칸을 우클릭: 그 칸의 병을 꺼낸다.</li>
 * </ul>
 * 비교기는 꽂힌 병 수를 읽는다. 기준 방향은 북쪽(앞면 z=0)이고 FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class WineRackBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<WineRackBlock> CODEC = simpleCodec(WineRackBlock::new);

    public WineRackBlock(Properties properties) {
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
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WineRackBlockEntity(pos, state);
    }

    /**
     * 누른 곳의 칸 번호. 블록 상태 모델은 북쪽 기준 모델을 FACING으로 돌린 것이라, 모델 x축은 FACING의 시계 방향
     * 쪽을 향한다 (북쪽이면 동쪽). 칸 경계는 칸막이 가운데(모델 x·y 5.5, 10.5픽셀).
     */
    public static int slotAt(BlockState state, BlockPos pos, Vec3 hit) {
        Direction right = state.getValue(FACING).getClockWise();
        double along = right.getAxis().choose(hit.x - pos.getX(), hit.y - pos.getY(), hit.z - pos.getZ());
        double modelX = right.getAxisDirection() == Direction.AxisDirection.POSITIVE ? along : 1.0 - along;
        double modelY = hit.y - pos.getY();
        return cell(modelY) * WineRackBlockEntity.SIZE + cell(modelX);
    }

    private static int cell(double coordinate) {
        double pixel = coordinate * 16.0;
        return pixel < 5.5 ? 0 : pixel < 10.5 ? 1 : 2;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!WineRackBlockEntity.accepts(stack) || !(level.getBlockEntity(pos) instanceof WineRackBlockEntity rack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (rack.count() >= WineRackBlockEntity.SLOTS) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && rack.insert(stack, slotAt(state, pos, hit.getLocation())) >= 0) {
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.7F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WineRackBlockEntity rack)) {
            return InteractionResult.PASS;
        }
        int slot = slotAt(state, pos, hit.getLocation());
        if (rack.getBottle(slot).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, rack.take(slot));
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WineRackBlockEntity rack) {
            Containers.dropContents(level, pos, rack.getBottles());
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** 꽂힌 병 수에 비례 (9병이면 15). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof WineRackBlockEntity rack
                ? Mth.ceil(rack.count() * 15.0F / WineRackBlockEntity.SLOTS) : 0;
    }
}
