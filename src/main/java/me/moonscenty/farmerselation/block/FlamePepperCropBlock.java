package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * 화염고추 작물: 화산 토양에 심는 네더 작물 (설계 문서 6.3, 8.2). 규칙은 {@link SoilBoundCropBlock}:
 * 땅이 달궈져 있을 때(HEAT 1 이상)만 자라고, 뼛가루도 그때만 듣는다. 네더 밖에서는 네더 온실 유리 아래에서만 자란다.
 */
public class FlamePepperCropBlock extends SoilBoundCropBlock {
    /** 야생 화염고추가 나는 땅 (네더 황무지의 네더랙). */
    public static final TagKey<Block> WILD_SOIL = BlockTags.create(FarmersElation.id("wild_flame_pepper_soil"));

    public FlamePepperCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, ModBlocks.VOLCANIC_SOIL, Greenhouse.Climate.NETHER, properties);
    }
}
