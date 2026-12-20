package me.moonscenty.farmerselation.block;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;

/** 손에 든 재료를 장비에 쓰는 공통 동작. */
final class HeldItem {
    private HeldItem() {
    }

    /** 하나를 쓰고, 남는 그릇(빈 양동이, 빈 병)이 있으면 돌려받는다. */
    static void useOne(Player player, InteractionHand hand, ItemStack stack) {
        ItemStack container = stack.getCraftingRemainingItem();
        if (container.isEmpty()) {
            stack.consume(1, player);
        } else {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, container));
        }
    }
}
