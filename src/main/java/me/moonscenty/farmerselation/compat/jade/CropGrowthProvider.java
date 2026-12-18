package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrowthConditions;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade 정보 창: 차원 작물의 남은 땅의 기운과 모자란 성장 조건 (땅의 기운, 온실 유리, 엔드 에너지 결정).
 * 블록 상태와 주변 블록만 보므로 서버 자료 없이 클라이언트에서 계산한다 ({@link GrowthConditions}).
 */
public enum CropGrowthProvider implements IBlockComponentProvider {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.crop_growth. */
    public static final ResourceLocation UID = FarmersElation.id("crop_growth");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        GrowthConditions.describe(accessor.getLevel(), accessor.getPosition(), accessor.getBlockState())
                .forEach(tooltip::add);
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
