package me.moonscenty.farmerselation.block;

import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;

/** 튀김솥 기름 높이 (픽셀). 렌더러와 기포 파티클이 같이 쓴다. */
public final class DeepFryerRenderHeights {
    /** 솥 바닥 윗면. */
    public static final float FLOOR = 2.0F;
    /** 기름이 가득 찼을 때의 윗면. deep_fryer_oil 모델의 윗면과 같다. */
    public static final float FULL = 6.0F;

    private DeepFryerRenderHeights() {
    }

    /** 기름 양에 따른 기름 윗면 높이. 조금만 있어도 바닥 위로 얇게 보인다. */
    public static float oilSurface(int oil) {
        float ratio = Math.min(1.0F, oil / (float) DeepFryerBlockEntity.MAX_OIL);
        return FLOOR + 0.5F + (FULL - FLOOR - 0.5F) * ratio;
    }
}
