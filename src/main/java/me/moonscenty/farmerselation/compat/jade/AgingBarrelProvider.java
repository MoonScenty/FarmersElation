package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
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
public enum AgingBarrelProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, AgingBarrelProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.aging_barrel. 나무마다 따로 두지 않는다. */
    public static final ResourceLocation UID = FarmersElation.id("aging_barrel");
    private static final String GRADE_KEY = "jade." + FarmersElation.MOD_ID + ".aging_barrel.grade";
    private static final String NEXT_KEY = "jade." + FarmersElation.MOD_ID + ".aging_barrel.next";

    /** @param wine 지금 떠내면 나올 와인, @param age 숙성 틱, @param toNext 다음 등급까지 남은 게임 시간 틱 */
    public record Data(ItemStack wine, long age, long toNext) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::wine,
                ByteBufCodecs.VAR_LONG, Data::age,
                ByteBufCodecs.VAR_LONG, Data::toNext,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        AgingBarrelBlockEntity barrel = (AgingBarrelBlockEntity) accessor.getBlockEntity();
        return new Data(barrel.bottleNow(barrel.getBottles()), barrel.getAge(), barrel.ticksToNextGrade());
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
            long left = (data.toNext() + WineGrade.TICKS_PER_DAY - 1) / WineGrade.TICKS_PER_DAY;
            tooltip.add(helper.progress(Math.min(1.0F, ratio)));
            tooltip.append(helper.text(Component.translatable(NEXT_KEY, next.displayName(), left)));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
