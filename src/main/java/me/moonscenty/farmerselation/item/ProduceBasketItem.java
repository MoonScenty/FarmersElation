package me.moonscenty.farmerselation.item;

import me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 들고 다니는 농산물 바구니 ({@link me.moonscenty.farmerselation.block.ProduceBasketBlock}).
 * <ul>
 *   <li>보조 손에 들고 있으면 줍는 수확물이 인벤토리 대신 바구니에 담긴다. 넘친 것은 평소대로 줍는다.</li>
 *   <li>웅크리고 허공에 우클릭하면 인벤토리(단축 칸 빼고)의 수확물을 모두 담는다.</li>
 *   <li>담긴 바구니는 셜커 상자나 꾸러미에 넣지 못한다.</li>
 * </ul>
 */
public class ProduceBasketItem extends BlockItem {
    public ProduceBasketItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** 바구니 아이템에 담고 남은 것을 돌려준다. 수확물이 아니면 그대로 돌려준다. */
    public static ItemStack insert(ItemStack basket, ItemStack stack) {
        if (!ProduceBasketBlockEntity.accepts(stack)) {
            return stack;
        }
        NonNullList<ItemStack> slots = NonNullList.withSize(ProduceBasketBlockEntity.SLOTS, ItemStack.EMPTY);
        basket.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(slots);
        ItemStack left = ItemHandlerHelper.insertItemStacked(new ItemStackHandler(slots), stack, false);
        if (left.getCount() != stack.getCount()) {
            basket.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(slots));
        }
        return left;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack basket = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive() || ProduceBasketBlockEntity.sweep(player, stack -> insert(basket, stack)) == 0) {
            return InteractionResultHolder.pass(basket);
        }
        player.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 0.8F, 0.9F);
        return InteractionResultHolder.sidedSuccess(basket, level.isClientSide);
    }

    @Override
    public boolean canFitInsideContainerItems(ItemStack stack) {
        return !stack.has(DataComponents.CONTAINER);
    }

    /** 줍기 직전 (서버에서만 불린다): 보조 손의 바구니에 먼저 담는다. */
    public static void onPickup(ItemEntityPickupEvent.Pre event) {
        Player player = event.getPlayer();
        ItemStack basket = player.getOffhandItem();
        if (event.canPickup().isFalse() || !(basket.getItem() instanceof ProduceBasketItem)) {
            return;
        }
        ItemEntity entity = event.getItemEntity();
        ItemStack stack = entity.getItem();
        // 바닐라가 주울 수 있다고 보는 때만: 던진 직후이거나 다른 사람 몫이면 건드리지 않는다.
        boolean free = !entity.hasPickUpDelay() && (entity.getTarget() == null || entity.getTarget().equals(player.getUUID()));
        if (!free && !event.canPickup().isTrue()) {
            return;
        }
        int moved = stack.getCount() - insert(basket, stack.copy()).getCount();
        if (moved == 0) {
            return;
        }
        player.take(entity, moved);
        stack.shrink(moved);
        if (stack.isEmpty()) {
            entity.discard();
            event.setCanPickup(TriState.FALSE);
        }
    }
}
