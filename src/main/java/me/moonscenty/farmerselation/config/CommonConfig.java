package me.moonscenty.farmerselation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 공통(서버·클라이언트 공유) 설정. 항목은 설계 문서 17.2절을 기준으로 추가한다.
 * 항목마다 lang 파일에 {@code farmerselation.configuration.<key>} 번역 키를 함께 넣는다.
 */
public final class CommonConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // [worldgen]
    static {
        BUILDER.push("worldgen");
    }

    public static final ModConfigSpec.BooleanValue ENABLE_WILD_CROPS = BUILDER
            .comment("Generate wild crops in newly generated chunks.")
            .define("enableWildCrops", true);

    public static final ModConfigSpec.DoubleValue WILD_CROP_FREQUENCY_MULTIPLIER = BUILDER
            .comment("Multiplier for how often wild crop patches generate. 2.0 = twice as often, 0.5 = half as often.")
            .defineInRange("wildCropFrequencyMultiplier", 1.0, 0.0, 10.0);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private CommonConfig() {
    }
}
