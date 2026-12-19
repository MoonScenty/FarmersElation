package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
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
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 와인잔 (설계 문서 5.3: 음용 및 장식). 탁자 위에 놓는 굽 달린 유리잔으로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>빈 잔에 병입 와인을 들고 우클릭: 한 잔 따른다. 병입 와인 한 병은 두 잔이고, 다 따르면 빈 와인병이 남는다.</li>
 *   <li>빈 잔에 숙성 와인(유리병)을 들고 우클릭: 한 잔 따르고 빈 유리병을 돌려받는다.</li>
 *   <li>빈손 우클릭: 그 자리에서 마신다. 효과는 와인 한 잔과 같고 빈 잔이 남는다.</li>
 *   <li>웅크리고 빈손 우클릭: 잔째 든다 (와인이 있으면 와인 한 잔, 없으면 빈 와인잔).</li>
 * </ul>
 * 아래가 받쳐 주지 않으면 떨어진다. 부수면 담긴 그대로(와인 한 잔이나 빈 잔) 떨어진다.
 */
public class WineGlassBlock extends BaseEntityBlock {
    public static final MapCodec<WineGlassBlock> CODEC = simpleCodec(WineGlassBlock::new);
    private static final VoxelShape SHAPE = Block.box(5.5, 0, 5.5, 10.5, 9.5, 10.5);

    public WineGlassBlock(Properties properties) {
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
        return new WineGlassBlockEntity(pos, state);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WineGlassBlockEntity glass) || !glass.canPour(stack)) {
            // 무언가 들고 있으면 잔을 마시거나 집지 않고 든 것을 쓴다 (마시기와 집기는 빈손만).
            return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                    : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            glass.pour(stack);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, pouredRemainder(stack)));
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8F, 1.3F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 한 잔 따르고 남는 것: 숙성 와인은 빈 유리병, 병입 와인은 한 잔 줄어든 병(다 따르면 빈 와인병). */
    public static ItemStack pouredRemainder(ItemStack source) {
        if (!(source.getItem() instanceof AgedWineItem wine) || source.is(ModItems.AGED_WINE.get())) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        int left = wine.servings(source) - 1;
        if (left <= 0) {
            return new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get());
        }
        ItemStack rest = source.copyWithCount(1);
        rest.set(ModDataComponents.SERVINGS.get(), left);
        return rest;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WineGlassBlockEntity glass)) {
            return InteractionResult.PASS;
        }
        if (player.isSecondaryUseActive()) {
            if (!level.isClientSide) {
                ItemHandlerHelper.giveItemToPlayer(player, glass.pickUp());
                level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.6F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!glass.isFilled()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            // 마시는 효과·음식은 들고 마실 때와 똑같이: 한 잔을 꺼내 그대로 마신다 (남는 잔은 놓인 잔이다).
            glass.takeWine().finishUsingItem(level, player);
            level.playSound(null, pos, SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.6F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 담긴 그대로 떨군다: 와인 한 잔 또는 빈 와인잔 (블록 자체 노획표는 비어 있다). */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WineGlassBlockEntity glass) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, glass.getDrop());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
