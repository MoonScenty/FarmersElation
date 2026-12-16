package me.moonscenty.farmerselation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.WildCropBlock;

/**
 * 네더 야생 작물 (진홍포도 덤불 등). FD 야생 작물과 같지만 흙·모래 대신 나일리움(진홍빛·뒤틀린 숲 바닥) 위에 선다.
 * 뼛가루로 번지는 것도 FD와 같다 (이웃 나일리움 위로).
 */
public class NetherWildCropBlock extends WildCropBlock {
    public NetherWildCropBlock(Holder<MobEffect> stewEffect, int stewSeconds, Properties properties) {
        super(stewEffect, stewSeconds, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.NYLIUM);
    }
}
