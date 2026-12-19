package me.moonscenty.farmerselation.block;

import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity;
import me.moonscenty.farmerselation.item.ProduceBasketItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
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

/**
 * 농산물 바구니 (설계 문서 9장). 여러 수확물을 아홉 묶음까지 섞어 담는 손잡이 바구니로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>수확물을 들고 우클릭: 담을 수 있는 만큼 담는다.</li>
 *   <li>빈손 우클릭: 나중에 담은 칸부터 한 묶음 꺼낸다. 손이 아닌 칸에 들어가 거듭 누를 수 있다.</li>
 *   <li>웅크리고 빈손 우클릭: 인벤토리(단축 칸 빼고)의 수확물을 모두 담는다.</li>
 *   <li>부수면 담긴 것째 아이템이 된다. 보조 손에 들면 줍는 수확물이 바로 담긴다 ({@link ProduceBasketItem}).</li>
 * </ul>
 * 담긴 것은 렌더러가 칸마다 하나씩 그린다. 손잡이는 FACING 방향으로 걸친다.
 */
public class ProduceBasketBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<ProduceBasketBlock> CODEC = simpleCodec(ProduceBasketBlock::new);
    public static final String EMPTY_KEY = "message.farmerselation.produce_basket.empty";
    public static final String FULL_KEY = "message.farmerselation.produce_basket.full";
    /** 아이템 설명에 적는 칸 수. 나머지는 "그 외 n개"로 줄인다. */
    private static final int TOOLTIP_LINES = 5;

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {0.5, 0, 1.5, 15.5, 8, 14.5},   // 바구니와 테
            new double[] {7, 8, 0.5, 9, 13.5, 15.5});    // 손잡이

    public ProduceBasketBlock(Properties properties) {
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
        return new ProduceBasketBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!ProduceBasketBlockEntity.accepts(stack) || !(level.getBlockEntity(pos) instanceof ProduceBasketBlockEntity basket)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            int moved = stack.getCount() - basket.insert(stack.copy()).getCount();
            if (moved > 0) {
                stack.consume(moved, player);
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.8F, 0.9F);
            } else {
                player.displayClientMessage(Component.translatable(FULL_KEY), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        // 빈손일 때만 (다른 물건을 들고 누르면 이리로도 온다).
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof ProduceBasketBlockEntity basket)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            if (ProduceBasketBlockEntity.sweep(player, basket::insert) > 0) {
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.8F, 0.9F);
            }
            return InteractionResult.CONSUME;
        }
        ItemStack taken = basket.takeLast();
        if (taken.isEmpty()) {
            player.displayClientMessage(Component.translatable(EMPTY_KEY), true);
        } else {
            GrapeBasketBlock.giveAvoidingHand(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    /** 담긴 것을 셜커 상자처럼 다섯 줄까지 적는다 (바닐라 번역을 그대로 쓴다). */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int shown = 0;
        int more = 0;
        for (ItemStack inside : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
            if (shown < TOOLTIP_LINES) {
                shown++;
                tooltip.add(Component.translatable("container.shulkerBox.itemCount", inside.getHoverName(), inside.getCount())
                        .withStyle(ChatFormatting.GRAY));
            } else {
                more++;
            }
        }
        if (more > 0) {
            tooltip.add(Component.translatable("container.shulkerBox.more", more).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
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
        return level.getBlockEntity(pos) instanceof ProduceBasketBlockEntity basket ? basket.signal() : 0;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
