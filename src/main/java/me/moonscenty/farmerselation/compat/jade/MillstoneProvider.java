package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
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
 * Jade 정보 창: [넣은 곡물] → [다 된 가루], 그 아래 진행률(%).
 * 내용물은 클라이언트에 없으므로 서버가 바라보는 플레이어에게만 보내 준다 (바닐라 화로 표시와 같은 방식).
 */
public enum MillstoneProvider implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, MillstoneProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.millstone (번역은 ModLanguageProvider.jade). */
    public static final ResourceLocation UID = FarmersElation.id("millstone");
    /** 진행률 줄의 번역 키. 값은 정수 퍼센트 하나. */
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".millstone.progress";

    public record Data(ItemStack input, ItemStack output, int percent) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::input,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::output,
                ByteBufCodecs.VAR_INT, Data::percent,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        MillstoneBlockEntity millstone = (MillstoneBlockEntity) accessor.getBlockEntity();
        return new Data(millstone.getInput().copy(), millstone.getOutput().copy(),
                Math.round(millstone.getProgressRatio() * 100.0F));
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
        tooltip.add(Component.translatable(PROGRESS_KEY, data.percent()));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
