package me.moonscenty.farmerselation.compat.jade;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/** Jade 정보 창: 와인 n/9병, 꽂힌 병 그림 한 줄. */
public enum WineRackProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, WineRackProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.wine_rack. */
    public static final ResourceLocation UID = FarmersElation.id("wine_rack");
    private static final String COUNT_KEY = "jade." + FarmersElation.MOD_ID + ".wine_rack.count";

    /** @param bottles 꽂힌 병 (빈 칸 제외) */
    public record Data(List<ItemStack> bottles) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC =
                ItemStack.LIST_STREAM_CODEC.map(Data::new, Data::bottles);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        WineRackBlockEntity rack = (WineRackBlockEntity) accessor.getBlockEntity();
        return new Data(rack.getBottles().stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList());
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
        tooltip.add(Component.translatable(COUNT_KEY, data.bottles().size(), WineRackBlockEntity.SLOTS));
        IElementHelper helper = IElementHelper.get();
        for (int i = 0; i < data.bottles().size(); i++) {
            if (i == 0) {
                tooltip.add(helper.item(data.bottles().get(i)));
            } else {
                tooltip.append(helper.item(data.bottles().get(i)));
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
