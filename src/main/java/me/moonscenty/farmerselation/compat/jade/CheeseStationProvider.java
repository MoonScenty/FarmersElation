package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Jade 정보 창: 우유만 있으면 "응고제가 필요하다", 엉기는 중이면 진행률(%), 다 엉겼으면 "다 엉김". */
public enum CheeseStationProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.cheese_station. */
    public static final ResourceLocation UID = FarmersElation.id("cheese_station");
    private static final String NEEDS_KEY = "jade." + FarmersElation.MOD_ID + ".cheese_station.needs_coagulant";
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".cheese_station.progress";
    private static final String DONE_KEY = "jade." + FarmersElation.MOD_ID + ".cheese_station.done";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        CheeseStationBlockEntity station = (CheeseStationBlockEntity) accessor.getBlockEntity();
        data.putBoolean("coagulated", station.isCoagulated());
        data.putInt("percent", Math.round(station.getProgressRatio() * 100.0F));
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        switch (accessor.getBlockState().getValue(CheeseStationBlock.CONTENTS)) {
            case MILK -> tooltip.add(data.getBoolean("coagulated")
                    ? Component.translatable(PROGRESS_KEY, data.getInt("percent"))
                    : Component.translatable(NEEDS_KEY).withStyle(ChatFormatting.YELLOW));
            case CURD -> tooltip.add(Component.translatable(DONE_KEY).withStyle(ChatFormatting.GREEN));
            case EMPTY -> { }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
