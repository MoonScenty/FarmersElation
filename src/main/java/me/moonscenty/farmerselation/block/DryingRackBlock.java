package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 건조대. 나무 다리 넷 위에 삼끈 그물을 친 낮은 평상으로, 그물 위 네 칸에 재료를 하나씩 펼쳐 말린다.
 * 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>말릴 재료를 들고 우클릭: 빈 칸에 하나 올린다.</li>
 *   <li>빈손 우클릭: 다 마른 것을 하나 꺼낸다. 웅크리면 다 마른 것이 없을 때 덜 마른 재료를 꺼낸다.</li>
 * </ul>
 * 동작은 {@link DryingRackBlockEntity} 참고. 위에서 보면 대칭이라 방향 상태가 없다.
 */
public class DryingRackBlock extends BaseEntityBlock {
    public static final MapCodec<DryingRackBlock> CODEC = simpleCodec(DryingRackBlock::new);

    /** 그물을 친 틀(y9~10.5)과 네 다리(y0~10.5). */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 9, 1, 15, 10.5, 15),
            Block.box(1, 0, 1, 2.5, 9, 2.5),
            Block.box(13.5, 0, 1, 15, 9, 2.5),
            Block.box(1, 0, 13.5, 2.5, 9, 15),
            Block.box(13.5, 0, 13.5, 15, 9, 15));

    public DryingRackBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    /** BaseEntityBlock은 기본으로 모델을 그리지 않으므로 되돌린다. */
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
        return new DryingRackBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.DRYING_RACK.get(), DryingRackBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack)
                || !rack.isDryable(stack) || !rack.hasEmptySlot()) {
            // 말릴 것이 아니거나 칸이 다 찼다. 대신 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (rack.place(stack.copyWithCount(1))) {
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.7F, 1.2F);
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = rack.takeDried();
        if (taken.isEmpty() && player.isSecondaryUseActive()) {
            taken = rack.takeRaw();
        }
        if (!taken.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 1.4F + 2.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DryingRackBlockEntity rack) {
            Containers.dropContents(level, pos, rack.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
