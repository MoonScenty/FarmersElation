package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BottlingStationBlock;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.item.WineGrade;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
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
 * Jade 정보 창: [고리의 병], 와인 n/2병과 등급, 코르크 n/16, 병입하려면 모자란 것(빨간 글씨).
 */
public enum BottlingStationProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, BottlingStationProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.bottling_station. */
    public static final ResourceLocation UID = FarmersElation.id("bottling_station");
    private static final String WINE_KEY = "jade." + FarmersElation.MOD_ID + ".bottling_station.wine";
    private static final String CORKS_KEY = "jade." + FarmersElation.MOD_ID + ".bottling_station.corks";

    /** @param missing 병입하려면 모자란 것. 다 막았거나 막을 수 있으면 빈 글. */
    public record Data(ItemStack bottle, int servings, long age, int corks, Component missing) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::bottle,
                ByteBufCodecs.VAR_INT, Data::servings,
                ByteBufCodecs.VAR_LONG, Data::age,
                ByteBufCodecs.VAR_INT, Data::corks,
                ComponentSerialization.STREAM_CODEC, Data::missing,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        BottlingStationBlockEntity station = (BottlingStationBlockEntity) accessor.getBlockEntity();
        Component missing = station.hasFinishedBottle() || station.canCork()
                ? Component.empty() : BottlingStationBlock.missing(station);
        return new Data(station.getBottle().copy(), station.getServings(), station.getWineAge(), station.getCorks(),
                missing);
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
        if (!data.bottle().isEmpty()) {
            tooltip.add(helper.item(data.bottle()));
            tooltip.append(helper.text(data.bottle().getHoverName()));
        }
        if (data.servings() > 0) {
            tooltip.add(Component.translatable(WINE_KEY, data.servings(), BottlingStationBlockEntity.SERVINGS,
                    WineGrade.of(data.age()).displayName()));
        }
        tooltip.add(Component.translatable(CORKS_KEY, data.corks(), BottlingStationBlockEntity.MAX_CORKS));
        if (!data.missing().getString().isEmpty()) {
            tooltip.add(data.missing().copy().withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
