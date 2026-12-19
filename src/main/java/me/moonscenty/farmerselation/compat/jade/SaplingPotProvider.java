package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.SaplingPotBlock;
import me.moonscenty.farmerselation.block.entity.SaplingPotBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/** Jade 정보 창: 묘목 화분에 심은 묘목, 자란 정도, 자라지 못하는 까닭. 클라이언트에 보낸 자료만 쓴다. */
public enum SaplingPotProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final ResourceLocation UID = FarmersElation.id("sapling_pot");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof SaplingPotBlockEntity pot) || pot.getSapling() == null) {
            return;
        }
        int stage = accessor.getBlockState().getValue(SaplingPotBlock.STAGE);
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.smallItem(new ItemStack(pot.getSapling())));
        tooltip.append(helper.text(pot.getSapling().getName()));
        // 성장도 문구는 Jade가 작물에 쓰는 번역을 그대로 쓴다.
        tooltip.add(Component.translatable("tooltip.jade.crop_growth", stage >= SaplingPotBlock.RIPE
                ? Component.translatable("tooltip.jade.crop_mature") : Component.literal(stage * 100 / SaplingPotBlock.RIPE + "%")));
        Component problem = SaplingPotBlock.problem(accessor.getLevel(), accessor.getPosition(), accessor.getBlockState());
        if (problem != null) {
            tooltip.add(problem.copy().withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
