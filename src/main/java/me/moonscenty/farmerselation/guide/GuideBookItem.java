package me.moonscenty.farmerselation.guide;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.client.GuideScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** 쓰면 차례를, 놓인 장비나 심은 작물에 대고 쓰면 그것의 쪽을 편다. */
public class GuideBookItem extends Item {
    public GuideBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide)
            GuideScreen.openContents();
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(FarmersElation.MOD_ID + ".tooltip.cookbook").withStyle(ChatFormatting.GRAY));
    }

    /** 장비가 먼저 재료를 받지 않도록 블록보다 앞서 처리한다. 작물은 씨앗의 쪽을 편다. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Item clicked = state.getBlock().getCloneItemStack(level, pos, state).getItem();
        if (GuideBook.find(clicked) == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            GuideScreen.open(clicked);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
