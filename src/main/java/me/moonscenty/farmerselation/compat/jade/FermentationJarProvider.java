package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity;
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

/** Jade 정보 창: 익는 중이면 [재료] 진행률(%), 다 익었으면 [김치] "다 익었음". */
public enum FermentationJarProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, FermentationJarProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.fermentation_jar. */
    public static final ResourceLocation UID = FarmersElation.id("fermentation_jar");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".fermentation_jar.progress";
    private static final String READY_KEY = "jade." + FarmersElation.MOD_ID + ".fermentation_jar.ready";

    /** 보일 것(다 익은 것, 없으면 재료)과 진행률(0~100). ready는 다 익었는지. */
    public record Data(ItemStack item, int percent, boolean ready) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::item,
                ByteBufCodecs.VAR_INT, Data::percent,
                ByteBufCodecs.BOOL, Data::ready,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        FermentationJarBlockEntity jar = (FermentationJarBlockEntity) accessor.getBlockEntity();
        if (!jar.getOutput().isEmpty()) {
            return new Data(jar.getOutput().copy(), 100, true);
        }
        return new Data(jar.getInput().copy(), Math.round(jar.getProgressRatio() * 100.0F), false);
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || data.item().isEmpty()) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.smallItem(data.item()));
        tooltip.append(helper.text(data.ready()
                ? Component.translatable(READY_KEY).withStyle(ChatFormatting.GREEN)
                : Component.translatable(PROGRESS_KEY, data.percent())));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
