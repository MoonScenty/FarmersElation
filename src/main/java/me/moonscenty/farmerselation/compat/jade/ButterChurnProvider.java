package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Jade 정보 창: 우유가 있으면 저은 횟수 (n/8), 없으면 "비었음". 다 된 버터 개수. */
public enum ButterChurnProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.butter_churn. */
    public static final ResourceLocation UID = FarmersElation.id("butter_churn");
    private static final String CHURNS_KEY = "jade." + FarmersElation.MOD_ID + ".butter_churn.churns";
    private static final String EMPTY_KEY = "jade." + FarmersElation.MOD_ID + ".butter_churn.empty";
    private static final String BUTTER_KEY = "jade." + FarmersElation.MOD_ID + ".butter_churn.butter";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        ButterChurnBlockEntity churn = (ButterChurnBlockEntity) accessor.getBlockEntity();
        data.putBoolean("milk", churn.hasMilk());
        data.putInt("churns", churn.getChurns());
        data.putInt("butter", churn.getButter().getCount());
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data.getBoolean("milk")) {
            tooltip.add(Component.translatable(CHURNS_KEY, data.getInt("churns"), ButterChurnBlockEntity.CHURNS));
        } else {
            tooltip.add(Component.translatable(EMPTY_KEY));
        }
        if (data.getInt("butter") > 0) {
            tooltip.add(Component.translatable(BUTTER_KEY, data.getInt("butter")));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
