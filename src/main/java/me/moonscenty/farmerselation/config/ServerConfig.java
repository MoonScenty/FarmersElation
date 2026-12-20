package me.moonscenty.farmerselation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 서버(월드별) 설정: {@code serverconfig/farmerselation-server.toml}. NeoForge가 접속한 클라이언트에 그대로 보내 주므로,
 * 클라이언트가 같은 판정을 보여 줘야 하는 규칙(Jade 성장 조건 안내 등)을 여기 둔다.
 * 항목마다 lang 파일에 {@code farmerselation.configuration.<key>} 번역 키를 함께 넣는다.
 */
public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // [farming]
    static {
        BUILDER.push("farming");
    }

    public static final ModConfigSpec.BooleanValue DIMENSIONAL_CROPS_NEED_GREENHOUSE = BUILDER
            .comment("Nether crops grow only in the Nether and End crops only in the End, unless a matching",
                    "Greenhouse Glass is within 16 blocks above the crop. Turn off to let them grow in any dimension.")
            .define("dimensionalCropsNeedGreenhouse", true);

    static {
        BUILDER.pop();
    }

    // [brewing]
    static {
        BUILDER.push("brewing");
    }

    public static final ModConfigSpec.DoubleValue WINE_AGING_SPEED = BUILDER
            .comment("How fast wine ages in aging barrels. 2.0 = twice as fast, 0.5 = half as fast.",
                    "Also applies to the time wine already in a barrel has spent there since it was last filled.",
                    "Bottled wine never ages. Fermenting and cheese aging times are set by each recipe's processing_time instead.")
            .defineInRange("wineAgingSpeed", 1.0, 0.1, 100.0);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private ServerConfig() {
    }

    /**
     * 차원 작물이 고향 차원 밖에서 온실 유리를 요구하는지. 월드에 들어가기 전처럼 설정이 아직 안 읽혔으면 기본값(켜짐).
     */
    public static boolean dimensionalCropsNeedGreenhouse() {
        return !SPEC.isLoaded() || DIMENSIONAL_CROPS_NEED_GREENHOUSE.get();
    }

    /** 숙성통에서 와인이 익는 속도 (%). 설정이 아직 안 읽혔으면 기본값(100). */
    public static int wineAgingPercent() {
        return SPEC.isLoaded() ? (int) Math.round(WINE_AGING_SPEED.get() * 100) : 100;
    }
}
