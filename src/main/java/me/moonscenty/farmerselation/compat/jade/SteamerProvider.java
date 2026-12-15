package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.SteamerBlockEntity;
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
 * Jade 정보 창: [찔 재료] → [다 찐 것], 그 아래 진행률(%)과 남은 물(n/8).
 * 뚜껑이 닫혀 있어 안이 안 보이므로, 찔 것이 있는데 멈춰 있으면 왜 멈췄는지(열원 없음, 물 없음)도 알려 준다.
 */
public enum SteamerProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, SteamerProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.steamer. */
    public static final ResourceLocation UID = FarmersElation.id("steamer");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".steamer.progress";
    private static final String WATER_KEY = "jade." + FarmersElation.MOD_ID + ".steamer.water";
    private static final String NO_HEAT_KEY = "jade." + FarmersElation.MOD_ID + ".steamer.no_heat";
    private static final String NO_WATER_KEY = "jade." + FarmersElation.MOD_ID + ".steamer.no_water";

    /** @param heated 아래에 열원이 있는지 (FD 냄비와 같은 판정). */
    public record Data(ItemStack input, ItemStack output, int percent, int water, boolean heated) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::input,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::output,
                ByteBufCodecs.VAR_INT, Data::percent,
                ByteBufCodecs.VAR_INT, Data::water,
                ByteBufCodecs.BOOL, Data::heated,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        SteamerBlockEntity steamer = (SteamerBlockEntity) accessor.getBlockEntity();
        return new Data(steamer.getInput().copy(), steamer.getOutput().copy(),
                Math.round(steamer.getProgressRatio() * 100.0F), steamer.getWater(),
                steamer.isHeated(accessor.getLevel(), accessor.getPosition()));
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
        tooltip.add(Component.translatable(WATER_KEY, data.water(), SteamerBlockEntity.MAX_WATER));
        if (!data.input().isEmpty()) {
            if (!data.heated()) {
                tooltip.add(Component.translatable(NO_HEAT_KEY).withStyle(ChatFormatting.RED));
            }
            if (data.water() <= 0) {
                tooltip.add(Component.translatable(NO_WATER_KEY).withStyle(ChatFormatting.RED));
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
