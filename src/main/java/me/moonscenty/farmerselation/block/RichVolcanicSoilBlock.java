package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 비옥한 화산 토양 (설계 문서 6.2): 비옥한 현무암(재 퇴비가 삭은 것)을 괭이로 간 화산 토양.
 * 열을 받는 규칙은 화산 토양과 같고, 위의 네더 작물이 1.5배 빨리 자란다. 식거나 밟히면 비옥한 현무암으로 돌아간다.
 */
public class RichVolcanicSoilBlock extends VolcanicSoilBlock {
    public static final MapCodec<RichVolcanicSoilBlock> CODEC = simpleCodec(RichVolcanicSoilBlock::new);

    public RichVolcanicSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected BlockState untilled() {
        return ModBlocks.RICH_BASALT.get().defaultBlockState();
    }

    @Override
    public boolean isRich() {
        return true;
    }
}
