package me.moonscenty.farmerselation.compat.jade;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/**
 * Jade 정보 창: 그물 위 칸마다 [재료] 진행률(%), 다 마른 것은 "다 말랐음".
 * 말릴 것이 있는데 비를 맞고 있으면 마르지 않는다고 알려 준다.
 */
public enum DryingRackProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, DryingRackProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.drying_rack. */
    public static final ResourceLocation UID = FarmersElation.id("drying_rack");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".drying_rack.progress";
    private static final String DRIED_KEY = "jade." + FarmersElation.MOD_ID + ".drying_rack.dried";
    private static final String RAINED_KEY = "jade." + FarmersElation.MOD_ID + ".drying_rack.rained";
    /** percents에서 다 마른 칸. */
    private static final int DRIED = -1;

    /** 칸마다 재료와 진행률(0~100, 다 마른 것은 -1). rained는 비를 맞아 멈췄는지. */
    public record Data(List<ItemStack> items, List<Integer> percents, boolean rained) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::items,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::percents,
                ByteBufCodecs.BOOL, Data::rained,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        DryingRackBlockEntity rack = (DryingRackBlockEntity) accessor.getBlockEntity();
        List<ItemStack> items = new ArrayList<>();
        List<Integer> percents = new ArrayList<>();
        for (int slot = 0; slot < DryingRackBlockEntity.SLOTS; slot++) {
            ItemStack stack = rack.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            items.add(stack.copy());
            percents.add(rack.isDried(slot) ? DRIED : Math.round(rack.getProgressRatio(slot) * 100.0F));
        }
        return new Data(items, percents, !rack.canDry());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        boolean drying = false;
        for (int i = 0; i < data.items().size(); i++) {
            int percent = data.percents().get(i);
            tooltip.add(helper.smallItem(data.items().get(i)));
            if (percent == DRIED) {
                tooltip.append(helper.text(Component.translatable(DRIED_KEY).withStyle(ChatFormatting.GREEN)));
            } else {
                drying = true;
                tooltip.append(helper.text(Component.translatable(PROGRESS_KEY, percent)));
            }
        }
        if (drying && data.rained()) {
            tooltip.add(Component.translatable(RAINED_KEY).withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
