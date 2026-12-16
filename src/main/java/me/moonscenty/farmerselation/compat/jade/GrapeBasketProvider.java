package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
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

/** Jade 정보 창: [포도] 품종 이름 · n/256개. */
public enum GrapeBasketProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, GrapeBasketProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.grape_basket. */
    public static final ResourceLocation UID = FarmersElation.id("grape_basket");
    private static final String COUNT_KEY = "jade." + FarmersElation.MOD_ID + ".grape_basket.count";

    /** @param grape 담긴 포도 한 개 (비었으면 빈 스택), @param count 개수 */
    public record Data(ItemStack grape, int count) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::grape,
                ByteBufCodecs.VAR_INT, Data::count,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        GrapeBasketBlockEntity basket = (GrapeBasketBlockEntity) accessor.getBlockEntity();
        return new Data(basket.getGrape() == null ? ItemStack.EMPTY : new ItemStack(basket.getGrape()), basket.getCount());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || data.grape().isEmpty()) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.smallItem(data.grape()));
        tooltip.append(helper.text(data.grape().getHoverName()));
        tooltip.append(helper.text(Component.literal(" · ").append(Component.translatable(COUNT_KEY, data.count(),
                GrapeBasketBlockEntity.CAPACITY))));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
