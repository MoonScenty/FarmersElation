package me.moonscenty.farmerselation.block;

import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.item.GrapeBasketContents;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
 * 포도 바구니 (설계 문서 5.3: 포도 보관). 버들가지로 엮은 낮은 수확 바구니로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>포도를 들고 우클릭: 든 포도를 담을 수 있는 만큼 담는다 (한 품종, 256개까지).</li>
 *   <li>빈손 우클릭: 한 묶음(64개)씩 꺼낸다. 꺼낸 포도는 손이 아닌 칸에 들어가 거듭 눌러 계속 꺼낼 수 있다.
 *       비었으면 안내한다.</li>
 *   <li>부수면 담긴 포도째 바구니 아이템이 된다. 아이템 설명에 품종과 개수가 나온다.</li>
 * </ul>
 * 동작은 {@link GrapeBasketBlockEntity} 참고. 포도 더미는 렌더러가 담긴 양만큼 높이를 바꿔 그린다.
 * 손잡이가 동서에 달린 모양이고 FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class GrapeBasketBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<GrapeBasketBlock> CODEC = simpleCodec(GrapeBasketBlock::new);

    private static final String EMPTY_KEY = "message.farmerselation.grape_basket.empty";
    private static final String OTHER_KEY = "message.farmerselation.grape_basket.other_variety";
    private static final String FULL_KEY = "message.farmerselation.grape_basket.full";
    private static final String CONTENTS_KEY = "tooltip.farmerselation.grape_basket.contents";

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {1.5, 0, 1.5, 14.5, 8.5, 14.5},  // 바구니와 테
            new double[] {0.5, 4.5, 5.5, 15.5, 8, 10.5}); // 손잡이

    public GrapeBasketBlock(Properties properties) {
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
        return new GrapeBasketBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!GrapeBasketBlockEntity.isGrape(stack) || !(level.getBlockEntity(pos) instanceof GrapeBasketBlockEntity basket)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            int room = basket.room(stack);
            if (room > 0) {
                int added = basket.insert(stack);
                stack.consume(added, player);
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.8F, 0.9F);
            } else {
                // 담을 수 없을 때도 빈손 동작(꺼내기)으로 넘기지 않는다.
                player.displayClientMessage(Component.translatable(
                        basket.getCount() >= GrapeBasketBlockEntity.CAPACITY ? FULL_KEY : OTHER_KEY), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrapeBasketBlockEntity basket)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = basket.takeStack();
        if (taken.isEmpty()) {
            player.displayClientMessage(Component.translatable(EMPTY_KEY), true);
        } else {
            giveAvoidingHand(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
        }
        return InteractionResult.CONSUME;
    }

    /**
     * 꺼낸 포도를 손(고른 칸)이 아닌 칸에 넣는다. 손에 들어가면 다음 우클릭이 '포도를 들고 누르기'가 되어
     * 도로 담기기 때문이다. 같은 포도 묶음에 먼저 채우고, 빈 칸에 넣고, 그래도 남으면 손이나 바닥으로 준다.
     */
    private static void giveAvoidingHand(Player player, ItemStack stack) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.items.size() && !stack.isEmpty(); i++) {
            ItemStack slot = inventory.items.get(i);
            if (i != inventory.selected && ItemStack.isSameItemSameComponents(slot, stack)
                    && slot.getCount() < slot.getMaxStackSize()) {
                int moved = Math.min(stack.getCount(), slot.getMaxStackSize() - slot.getCount());
                slot.grow(moved);
                stack.shrink(moved);
            }
        }
        for (int i = 0; i < inventory.items.size() && !stack.isEmpty(); i++) {
            if (i != inventory.selected && inventory.items.get(i).isEmpty()) {
                inventory.items.set(i, stack.copy());
                stack.setCount(0);
            }
        }
        if (!stack.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, stack);
        }
        inventory.setChanged();
    }

    /** 바구니 아이템 설명: "레드 포도 128/256개". */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GrapeBasketContents contents = stack.get(ModDataComponents.GRAPE_BASKET_CONTENTS.get());
        if (contents != null) {
            tooltip.add(Component.translatable(CONTENTS_KEY, contents.grape().getDescription(), contents.count(),
                    GrapeBasketBlockEntity.CAPACITY).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** 담긴 양에 비례 (256개면 15). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof GrapeBasketBlockEntity basket
                ? Mth.ceil(basket.getCount() * 15.0F / GrapeBasketBlockEntity.CAPACITY) : 0;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
