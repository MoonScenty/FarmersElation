package me.moonscenty.farmerselation.block;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;

/**
 * 차원 작물의 온실 규칙 (설계 문서 8.3). 네더 작물 20종(화산 토양·경작지·비옥한 영혼 흙 작물, 줄기 작물, 진홍·영혼포도)은
 * 네더에서만, 엔드 작물 20종과 엔드 과일나무 묘목·열매 잎은 엔드에서만 자란다. 다른 차원에서는 작물 위 {@link #REACH}칸 안에
 * 그 차원의 온실 유리가 있어야 자란다 (뼛가루도 같다). 땅의 열·에너지 같은 나머지 조건은 온실 안에서도 그대로 필요하다.
 * 조건이 안 맞아도 작물은 그대로 남고 성장만 멈춘다. 설정(dimensionalCropsNeedGreenhouse)으로 끌 수 있다.
 */
public final class Greenhouse {
    /** 작물 위로 온실 유리를 찾는 높이. */
    public static final int REACH = 16;

    public enum Climate {
        NETHER(Level.NETHER, "nether_greenhouse_glass"),
        END(Level.END, "end_greenhouse_glass");

        private final ResourceKey<Level> home;
        private final TagKey<Block> glass;

        Climate(ResourceKey<Level> home, String glassTag) {
            this.home = home;
            this.glass = BlockTags.create(FarmersElation.id(glassTag));
        }

        public ResourceKey<Level> home() {
            return home;
        }

        /** 이 차원의 온실 유리 태그 (온실 유리 블록, 데이터팩으로 늘릴 수 있다). */
        public TagKey<Block> glass() {
            return glass;
        }
    }

    private Greenhouse() {
    }

    /** 이 자리에서 그 차원 작물이 자랄 수 있는지: 고향 차원이거나, 위에 그 차원의 온실 유리가 있다. */
    public static boolean allowsGrowth(Climate climate, BlockGetter level, BlockPos pos) {
        if (!CommonConfig.dimensionalCropsNeedGreenhouse()) {
            return true;
        }
        ResourceKey<Level> dimension = dimension(level);
        return dimension == null || dimension == climate.home() || hasGlassAbove(climate, level, pos);
    }

    /** 작물 바로 위부터 {@link #REACH}칸 안에 그 차원의 온실 유리가 있는지. */
    public static boolean hasGlassAbove(Climate climate, BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 1; i <= REACH; i++) {
            cursor.move(0, 1, 0);
            if (level.isOutsideBuildHeight(cursor)) {
                return false;
            }
            if (level.getBlockState(cursor).is(climate.glass())) {
                return true;
            }
        }
        return false;
    }

    /** 차원을 알 수 없는 곳(월드 생성 중의 임시 지형 등)이면 null: 막지 않는다. */
    private static ResourceKey<Level> dimension(BlockGetter level) {
        if (level instanceof Level real) {
            return real.dimension();
        }
        if (level instanceof ServerLevelAccessor accessor) {
            return accessor.getLevel().dimension();
        }
        return null;
    }
}
