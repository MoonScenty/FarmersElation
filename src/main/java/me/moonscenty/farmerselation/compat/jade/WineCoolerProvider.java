package me.moonscenty.farmerselation.compat.jade;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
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

/** Jade 정보 창: 얼음 n/8, 꽂힌 병마다 [병] 이름 · 다 식음 또는 식히는 진행률. */
public enum WineCoolerProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, WineCoolerProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.wine_cooler. */
    public static final ResourceLocation UID = FarmersElation.id("wine_cooler");
    private static final String ICE_KEY = "jade." + FarmersElation.MOD_ID + ".wine_cooler.ice";
    private static final String CHILLED_KEY = "tooltip." + FarmersElation.MOD_ID + ".wine_chilled";

    /** @param bottles 칸마다 병 (빈 칸은 빈 스택), @param progress 칸마다 식힌 틱 */
    public record Data(int ice, List<ItemStack> bottles, List<Integer> progress) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Data::ice,
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::bottles,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::progress,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        WineCoolerBlockEntity cooler = (WineCoolerBlockEntity) accessor.getBlockEntity();
        return new Data(cooler.getIce(), cooler.getBottles().stream().map(ItemStack::copy).toList(),
                java.util.stream.IntStream.range(0, WineCoolerBlockEntity.SLOTS).map(cooler::getProgress).boxed().toList());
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
        tooltip.add(Component.translatable(ICE_KEY, data.ice(), WineCoolerBlockEntity.MAX_ICE));
        IElementHelper helper = IElementHelper.get();
        for (int i = 0; i < data.bottles().size(); i++) {
            ItemStack bottle = data.bottles().get(i);
            if (bottle.isEmpty()) {
                continue;
            }
            tooltip.add(helper.smallItem(bottle));
            tooltip.append(helper.text(bottle.getHoverName()));
            Component state = AgedWineItem.isChilled(bottle)
                    ? Component.translatable(CHILLED_KEY).withStyle(ChatFormatting.AQUA)
                    : Component.literal(data.progress().get(i) * 100 / WineCoolerBlockEntity.CHILL_TICKS + "%")
                            .withStyle(ChatFormatting.GRAY);
            tooltip.append(helper.text(Component.literal(" · ").append(state)));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
