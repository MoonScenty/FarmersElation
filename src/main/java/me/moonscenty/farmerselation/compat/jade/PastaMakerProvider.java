package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.block.entity.PastaMakerBlockEntity;
import me.moonscenty.farmerselation.compat.jei.PastaMakingCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Jade 정보 창: 끼운 칼날, 반죽이 있으면 손잡이를 돌린 횟수 (n/m). */
public enum PastaMakerProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.pasta_maker. */
    public static final ResourceLocation UID = FarmersElation.id("pasta_maker");
    private static final String CRANKS_KEY = "jade." + FarmersElation.MOD_ID + ".pasta_maker.cranks";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        PastaMakerBlockEntity maker = (PastaMakerBlockEntity) accessor.getBlockEntity();
        data.putInt("cranks", maker.getCranks());
        data.putInt("required", maker.getRequiredCranks());
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.add(Component.translatable(PastaMakingCategory.CUTTER_KEY
                + accessor.getBlockState().getValue(PastaMakerBlock.CUTTER).getSerializedName()));
        CompoundTag data = accessor.getServerData();
        if (data.getInt("required") > 0) {
            tooltip.add(Component.translatable(CRANKS_KEY, data.getInt("cranks"), data.getInt("required")));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
