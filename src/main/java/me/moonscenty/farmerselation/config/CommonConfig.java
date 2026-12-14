package me.moonscenty.farmerselation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 공통(서버·클라이언트 공유) 설정. 항목은 설계 문서 17.2절을 기준으로 추가한다.
 * 항목마다 lang 파일에 {@code farmerselation.configuration.<key>} 번역 키를 함께 넣는다.
 */
public final class CommonConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec SPEC = BUILDER.build();

    private CommonConfig() {
    }
}
