package me.moonscenty.farmerselation.block;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * 네더 야생 작물이 나는 땅 (설계 문서 6.3). 바이옴마다 바닥 블록이 달라서 태그로 나눈다.
 * <ul>
 *   <li>{@link #WASTES}: 네더 황무지의 네더랙. 화염고추·재밀·황금뿌리.</li>
 *   <li>{@link #BASALT_DELTAS}: 현무암 삼각주의 현무암·흑암. 마그마 토마토·잿빛 감자.</li>
 *   <li>{@link #CRIMSON_FOREST}: 진홍빛 숲의 진홍빛 나일리움. 진홍사과·핏빛 양파.</li>
 *   <li>{@link #WARPED_FOREST}: 뒤틀린 숲의 뒤틀린 나일리움. 뒤틀린 오이·뒤틀린 양배추·청염고추.</li>
 *   <li>{@link #SOUL_SAND_VALLEY}: 영혼 모래 골짜기의 영혼 모래·영혼 흙 (바닐라 영혼 불 바닥 태그). 영혼당근·영혼베리·유령버섯.</li>
 * </ul>
 */
public final class NetherWildSoils {
    public static final TagKey<Block> WASTES = FlamePepperCropBlock.WILD_SOIL;
    public static final TagKey<Block> BASALT_DELTAS = BlockTags.create(FarmersElation.id("wild_basalt_deltas_soil"));
    public static final TagKey<Block> CRIMSON_FOREST = BlockTags.create(FarmersElation.id("wild_crimson_forest_soil"));
    public static final TagKey<Block> WARPED_FOREST = BlockTags.create(FarmersElation.id("wild_warped_forest_soil"));
    public static final TagKey<Block> SOUL_SAND_VALLEY = BlockTags.SOUL_FIRE_BASE_BLOCKS;

    private NetherWildSoils() {
    }
}
