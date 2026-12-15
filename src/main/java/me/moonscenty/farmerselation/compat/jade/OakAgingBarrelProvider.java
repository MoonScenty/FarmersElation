package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.OakAgingBarrelBlockEntity;
import me.moonscenty.farmerselation.item.WineGrade;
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

/**
 * Jade 정보 창: [지금 떠내면 나올 와인 n병], 등급과 숙성일, 다음 등급까지의 진행 막대와 남은 날.
 */
public enum OakAgingBarrelProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, OakAgingBarrelProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.oak_aging_barrel. */
    public static final ResourceLocation UID = FarmersElation.id("oak_aging_barrel");
    private static final String GRADE_KEY = "jade." + FarmersElation.MOD_ID + ".oak_aging_barrel.grade";
    private static final String NEXT_KEY = "jade." + FarmersElation.MOD_ID + ".oak_aging_barrel.next";

    public record Data(ItemStack wine, long age) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::wine,
                ByteBufCodecs.VAR_LONG, Data::age,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        OakAgingBarrelBlockEntity barrel = (OakAgingBarrelBlockEntity) accessor.getBlockEntity();
        return new Data(barrel.bottleNow(barrel.getBottles()), barrel.getAge());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || data.wine().isEmpty()) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        WineGrade grade = WineGrade.of(data.age());
        tooltip.add(helper.item(data.wine()));
        tooltip.append(helper.text(data.wine().getHoverName()));
        tooltip.add(Component.translatable(GRADE_KEY, grade.displayName(), data.age() / WineGrade.TICKS_PER_DAY));
        WineGrade next = grade.next();
        if (next != null) {
            float ratio = (data.age() - grade.ticks()) / (float) (next.ticks() - grade.ticks());
            long left = (next.ticks() - data.age() + WineGrade.TICKS_PER_DAY - 1) / WineGrade.TICKS_PER_DAY;
            tooltip.add(helper.progress(Math.min(1.0F, ratio)));
            tooltip.append(helper.text(Component.translatable(NEXT_KEY, next.displayName(), left)));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
