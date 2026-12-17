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
 * </ul>
 */
public final class NetherWildSoils {
    public static final TagKey<Block> WASTES = FlamePepperCropBlock.WILD_SOIL;
    public static final TagKey<Block> BASALT_DELTAS = BlockTags.create(FarmersElation.id("wild_basalt_deltas_soil"));

    private NetherWildSoils() {
    }
}
