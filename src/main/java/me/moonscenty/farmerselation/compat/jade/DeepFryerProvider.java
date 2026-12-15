package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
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
 * Jade 정보 창: [바구니의 재료] → [다 튀긴 것], 그 아래 진행률(%)과 남은 기름(n/8).
 * 튀길 것이 있는데 멈춰 있으면 왜 멈췄는지(열원 없음, 기름 모자람)도 알려 준다. 찜기와 같은 형식이다.
 */
public enum DeepFryerProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, DeepFryerProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.deep_fryer. */
    public static final ResourceLocation UID = FarmersElation.id("deep_fryer");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".deep_fryer.progress";
    private static final String OIL_KEY = "jade." + FarmersElation.MOD_ID + ".deep_fryer.oil";
    private static final String NO_HEAT_KEY = "jade." + FarmersElation.MOD_ID + ".deep_fryer.no_heat";
    private static final String NO_OIL_KEY = "jade." + FarmersElation.MOD_ID + ".deep_fryer.no_oil";

    /**
     * @param heated     아래에 열원이 있는지 (FD 냄비와 같은 판정).
     * @param missingOil 지금 재료를 튀길 기름이 모자라다.
     */
    public record Data(ItemStack input, ItemStack output, int percent, int oil, boolean heated,
                       boolean missingOil) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::input,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::output,
                ByteBufCodecs.VAR_INT, Data::percent,
                ByteBufCodecs.VAR_INT, Data::oil,
                ByteBufCodecs.BOOL, Data::heated,
                ByteBufCodecs.BOOL, Data::missingOil,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        DeepFryerBlockEntity fryer = (DeepFryerBlockEntity) accessor.getBlockEntity();
        return new Data(fryer.getInput().copy(), fryer.getOutput().copy(),
                Math.round(fryer.getProgressRatio() * 100.0F), fryer.getOil(),
                fryer.isHeated(accessor.getLevel(), accessor.getPosition()), fryer.isMissingOil());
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
        if (!data.input().isEmpty() || !data.output().isEmpty()) {
            tooltip.add(helper.item(data.input()));
            tooltip.append(helper.spacer(4, 0));
            tooltip.append(helper.progress(data.percent() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
            tooltip.append(helper.item(data.output()));
        }
        if (!data.input().isEmpty()) {
            tooltip.add(Component.translatable(PROGRESS_KEY, data.percent()));
        }
        tooltip.add(Component.translatable(OIL_KEY, data.oil(), DeepFryerBlockEntity.MAX_OIL));
        if (!data.input().isEmpty()) {
            if (!data.heated()) {
                tooltip.add(Component.translatable(NO_HEAT_KEY).withStyle(ChatFormatting.RED));
            }
            if (data.missingOil()) {
                tooltip.add(Component.translatable(NO_OIL_KEY).withStyle(ChatFormatting.RED));
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
