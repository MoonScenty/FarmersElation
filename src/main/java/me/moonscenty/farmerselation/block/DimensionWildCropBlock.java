package me.moonscenty.farmerselation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.WildCropBlock;

/**
 * 차원(네더·엔드) 야생 작물 (진홍포도·영혼포도·공허포도 덤불). FD 야생 작물과 같지만 흙·모래 대신 그 품종의 땅 위에 선다
 * (진홍포도는 나일리움, 영혼포도는 영혼 모래·흙, 공허포도는 엔드 돌). 뼛가루로 번지는 것도 FD와 같다 (이웃한 같은 땅 위로).
 */
public class DimensionWildCropBlock extends WildCropBlock {
    private final TagKey<Block> soil;

    public DimensionWildCropBlock(TagKey<Block> soil, Holder<MobEffect> stewEffect, int stewSeconds, Properties properties) {
        super(stewEffect, stewSeconds, properties);
        this.soil = soil;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soil);
    }
}
