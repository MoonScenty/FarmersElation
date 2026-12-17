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

    // [farming]
    static {
        BUILDER.push("farming");
    }

    public static final ModConfigSpec.BooleanValue VOLCANIC_SOIL_TRAMPLING = BUILDER
            .comment("Jumping or falling onto Volcanic Soil turns it back into Basalt, like vanilla Farmland.")
            .define("volcanicSoilTrampling", true);
    public static final ModConfigSpec.BooleanValue END_SOIL_TRAMPLING = BUILDER
            .comment("Jumping or falling onto End Soil turns it back into End Stone, like vanilla Farmland.")
            .define("endSoilTrampling", true);
    public static final ModConfigSpec.BooleanValue NETHER_FARMLAND_TRAMPLING = BUILDER
            .comment("Jumping or falling onto Crimson or Warped Farmland turns it back into Nylium, like vanilla Farmland.")
            .define("netherFarmlandTrampling", true);
    public static final ModConfigSpec.BooleanValue DIMENSIONAL_CROPS_NEED_GREENHOUSE = BUILDER
            .comment("Nether crops grow only in the Nether and End crops only in the End, unless a matching",
                    "Greenhouse Glass is within 16 blocks above the crop. Turn off to let them grow in any dimension.")
            .define("dimensionalCropsNeedGreenhouse", true);

    static {
        BUILDER.pop();
    }

    // [compatibility]
    static {
        BUILDER.push("compatibility");
    }

    public static final ModConfigSpec.BooleanValue ENABLE_OPTIONAL_MOB_DROPS = BUILDER
            .comment("Striders and Hoglins also drop Strider Meat and Hoglin Ribs. Vanilla drops are kept either way.")
            .define("enableOptionalMobDrops", true);

    static {
        BUILDER.pop();
    }

    /** 스트라이더·호글린이 이 모드의 고기를 더 떨어뜨리는지. 설정이 아직 안 읽혔으면 기본값(켜짐). */
    public static boolean optionalMobDrops() {
        return !SPEC.isLoaded() || ENABLE_OPTIONAL_MOB_DROPS.get();
    }

    /** 화산 토양이 밟히면 현무암으로 돌아가는지. 설정이 아직 안 읽혔으면 기본값(켜짐). */
    public static boolean volcanicSoilTrampling() {
        return !SPEC.isLoaded() || VOLCANIC_SOIL_TRAMPLING.get();
    }

    /** 엔드 토양이 밟히면 엔드 돌로 돌아가는지. 설정이 아직 안 읽혔으면 기본값(켜짐). */
    public static boolean endSoilTrampling() {
        return !SPEC.isLoaded() || END_SOIL_TRAMPLING.get();
    }

    /** 진홍빛·뒤틀린 경작지가 밟히면 나일리움으로 돌아가는지. 설정이 아직 안 읽혔으면 기본값(켜짐). */
    public static boolean netherFarmlandTrampling() {
        return !SPEC.isLoaded() || NETHER_FARMLAND_TRAMPLING.get();
    }

    /** 차원 작물이 고향 차원 밖에서 온실 유리를 요구하는지. 설정이 아직 안 읽혔으면 기본값(켜짐). */
    public static boolean dimensionalCropsNeedGreenhouse() {
        return !SPEC.isLoaded() || DIMENSIONAL_CROPS_NEED_GREENHOUSE.get();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private CommonConfig() {
    }
}
