package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.YeastCultivatorBlock;
import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;

/** Jade 정보 창: 효모 n/8, 설탕 n/8, 다음 효모까지 진행률. 씨 효모가 없으면 빨간 글씨로 알린다. */
public enum YeastCultivatorProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, YeastCultivatorProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.yeast_cultivator. */
    public static final ResourceLocation UID = FarmersElation.id("yeast_cultivator");
    private static final String YEAST_KEY = "jade." + FarmersElation.MOD_ID + ".yeast_cultivator.yeast";
    private static final String SUGAR_KEY = "jade." + FarmersElation.MOD_ID + ".yeast_cultivator.sugar";
    private static final String NEED_STARTER_KEY = "message." + FarmersElation.MOD_ID + ".yeast_cultivator.need_starter";

    public record Data(boolean seeded, int yeast, int sugar, int progress) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Data::seeded,
                ByteBufCodecs.VAR_INT, Data::yeast,
                ByteBufCodecs.VAR_INT, Data::sugar,
                ByteBufCodecs.VAR_INT, Data::progress,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        YeastCultivatorBlockEntity cultivator = (YeastCultivatorBlockEntity) accessor.getBlockEntity();
        return new Data(cultivator.isSeeded(), cultivator.getYeast(), cultivator.getSugar(), cultivator.getProgress());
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
        if (!data.seeded()) {
            tooltip.add(Component.translatable(NEED_STARTER_KEY).withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.add(Component.translatable(YEAST_KEY, data.yeast(), YeastCultivatorBlockEntity.MAX));
        Component sugar = Component.translatable(SUGAR_KEY, data.sugar(), YeastCultivatorBlockEntity.MAX);
        if (data.sugar() > 0 && data.yeast() < YeastCultivatorBlockEntity.MAX) {
            int percent = data.progress() * 100 / YeastCultivatorBlockEntity.TICKS_PER_YEAST;
            sugar = sugar.copy().append(Component.literal(" · " + percent + "%").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(sugar);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
