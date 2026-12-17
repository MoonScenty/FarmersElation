package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 비옥한 엔드 토양 (설계 문서 7.2): 비옥한 엔드 돌(코러스 퇴비가 삭은 것)을 괭이로 간 엔드 토양.
 * 에너지를 받는 규칙은 엔드 토양과 같고, 위의 엔드 작물이 1.5배 빨리 자란다. 다 빠지거나 밟히면 비옥한 엔드 돌로 돌아간다.
 * 공허·별빛 경작지로 바꿀 수는 없다 (퇴비를 들인 땅은 그대로 둔다).
 */
public class RichEndSoilBlock extends EndSoilBlock {
    public static final MapCodec<RichEndSoilBlock> CODEC = simpleCodec(RichEndSoilBlock::new);

    public RichEndSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected BlockState untilled() {
        return ModBlocks.RICH_END_STONE.get().defaultBlockState();
    }

    @Override
    public boolean isRich() {
        return true;
    }

    @Override
    protected boolean infusable() {
        return false;
    }
}
