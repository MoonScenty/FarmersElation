package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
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
 * Jade 정보 창: [빻을 재료] → [다 빻은 것], 그 아래 "진행률: 50% (2/4번)". 반죽대와 같은 형식이다.
 */
public enum MortarProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, MortarProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.mortar. */
    public static final ResourceLocation UID = FarmersElation.id("mortar");
    /** 진행률 줄의 번역 키. 값은 퍼센트, 빻은 횟수, 필요한 횟수. */
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".mortar.progress";

    /** @param pounds 지금 맞는 레시피의 빻는 횟수. 맞는 레시피가 없으면 0. */
    public record Data(ItemStack input, ItemStack output, int progress, int pounds) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::input,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::output,
                ByteBufCodecs.VAR_INT, Data::progress,
                ByteBufCodecs.VAR_INT, Data::pounds,
                Data::new);

        int percent() {
            return pounds <= 0 ? 0 : Math.round(Math.min(1.0F, progress / (float) pounds) * 100.0F);
        }
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        MortarBlockEntity mortar = (MortarBlockEntity) accessor.getBlockEntity();
        return new Data(mortar.getInput().copy(), mortar.getOutput().copy(), mortar.getProgress(),
                mortar.getRequiredPounds());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || (data.input().isEmpty() && data.output().isEmpty())) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.item(data.input()));
        tooltip.append(helper.spacer(4, 0));
        tooltip.append(helper.progress(data.percent() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
        tooltip.append(helper.item(data.output()));
        if (data.pounds() > 0) {
            tooltip.add(Component.translatable(PROGRESS_KEY, data.percent(), data.progress(), data.pounds()));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
