package me.moonscenty.farmerselation.compat.jade;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.AgingRackBlockEntity;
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
 * Jade 정보 창: 선반 칸마다 [재료] 진행률(%) 또는 "다 숙성됨".
 */
public enum AgingRackProvider implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, AgingRackProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.aging_rack. */
    public static final ResourceLocation UID = FarmersElation.id("aging_rack");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".aging_rack.progress";
    private static final String DONE_KEY = "jade." + FarmersElation.MOD_ID + ".aging_rack.done";
    private static final int DONE = -1;

    public record Data(List<ItemStack> items, List<Integer> percents) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::items,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::percents,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        AgingRackBlockEntity rack = (AgingRackBlockEntity) accessor.getBlockEntity();
        List<ItemStack> items = new ArrayList<>();
        List<Integer> percents = new ArrayList<>();
        for (int slot = 0; slot < AgingRackBlockEntity.SLOTS; slot++) {
            ItemStack stack = rack.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            items.add(stack.copy());
            percents.add(rack.isDone(slot) ? DONE : Math.round(rack.getProgressRatio(slot) * 100.0F));
        }
        return new Data(items, percents);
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
        for (int i = 0; i < data.items().size(); i++) {
            int percent = data.percents().get(i);
            tooltip.add(helper.smallItem(data.items().get(i)));
            if (percent == DONE) {
                tooltip.append(helper.text(Component.translatable(DONE_KEY).withStyle(ChatFormatting.GREEN)));
            } else {
                tooltip.append(helper.text(Component.translatable(PROGRESS_KEY, percent)));
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
