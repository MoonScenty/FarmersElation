package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 버터 제조기 (설계 문서 3장): 우유를 저어 버터를 만든다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>우유 양동이를 들고 우클릭: 우유를 붓고 빈 양동이를 돌려받는다.</li>
 *   <li>빈손 우클릭: 다 된 버터가 있으면 꺼내고, 없으면 교반봉을 한 번 젓는다
 *       ({@link ButterChurnBlockEntity#CHURNS}번 저으면 버터 둘).</li>
 * </ul>
 */
public class ButterChurnBlock extends BaseEntityBlock {
    public static final MapCodec<ButterChurnBlock> CODEC = simpleCodec(ButterChurnBlock::new);
    /** 팔각 통과 뚜껑, 위로 나온 교반봉 손잡이. */
    private static final VoxelShape SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 13, 13), Block.box(7, 13, 7, 9, 16, 9));

    public ButterChurnBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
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
        return new ButterChurnBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.MILK_BUCKET) || !(level.getBlockEntity(pos) instanceof ButterChurnBlockEntity churn)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (churn.hasMilk()) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && churn.pour()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ButterChurnBlockEntity churn)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!churn.getButter().isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, churn.takeOut());
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.4F);
        } else if (churn.churn()) {
            level.playSound(null, pos, SoundEvents.SLIME_BLOCK_STEP, SoundSource.BLOCKS, 0.7F,
                    0.8F + level.random.nextFloat() * 0.3F);
        } else if (!churn.hasMilk()) {
            ItemStack buckets = churn.takeOut(); // 호퍼로 부은 빈 양동이가 남았으면 꺼낸다
            if (!buckets.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, buckets);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ButterChurnBlockEntity churn) {
            Containers.dropContents(level, pos, churn.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
