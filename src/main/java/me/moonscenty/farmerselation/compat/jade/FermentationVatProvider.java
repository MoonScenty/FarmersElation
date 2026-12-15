package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/**
 * Jade 정보 창: [액체] [효모] → [다 되면 나올 것], 그 아래 진행률(%)과 병 수(n/4).
 * 효모가 필요한데 없으면 빨간 글씨로 알려 준다.
 */
public enum FermentationVatProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, FermentationVatProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.fermentation_vat. */
    public static final ResourceLocation UID = FarmersElation.id("fermentation_vat");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".fermentation_vat.progress";
    private static final String BOTTLES_KEY = "jade." + FarmersElation.MOD_ID + ".fermentation_vat.bottles";
    private static final String NO_STARTER_KEY = "jade." + FarmersElation.MOD_ID + ".fermentation_vat.no_starter";

    public record Data(ItemStack liquid, ItemStack starter, ItemStack result, int percent, boolean missingStarter) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::liquid,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::starter,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::result,
                ByteBufCodecs.VAR_INT, Data::percent,
                ByteBufCodecs.BOOL, Data::missingStarter,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        FermentationVatBlockEntity vat = (FermentationVatBlockEntity) accessor.getBlockEntity();
        return new Data(vat.getLiquid().copy(), vat.getStarter().copy(), vat.getResultPreview(),
                Math.round(vat.getProgressRatio() * 100.0F), vat.isMissingStarter());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || (data.liquid().isEmpty() && data.starter().isEmpty())) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.item(data.liquid()));
        if (!data.starter().isEmpty()) {
            tooltip.append(helper.item(data.starter()));
        }
        if (!data.result().isEmpty()) {
            tooltip.append(helper.spacer(4, 0));
            tooltip.append(helper.progress(data.percent() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
            tooltip.append(helper.item(data.result()));
            tooltip.add(Component.translatable(PROGRESS_KEY, data.percent()));
        }
        tooltip.add(Component.translatable(BOTTLES_KEY, data.liquid().getCount(), FermentationVatBlockEntity.MAX_BOTTLES));
        if (data.missingStarter()) {
            tooltip.add(Component.translatable(NO_STARTER_KEY).withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
