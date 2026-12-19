package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 사막 작물 (설계 문서 4.3): 대추야자, 용과, 무화과, 알로에. 경작지 대신 모래(모래·붉은 모래)에 바로 심는다.
 * 물이 없어도 되니, 물길 없이 모래밭을 넓히면 물 댄 밀밭만큼 자란다. 성장 규칙은 {@link BareSoilCropBlock}.
 */
public class SandCropBlock extends BareSoilCropBlock {
    public SandCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, properties);
    }

    @Override
    protected boolean isSoil(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.SAND);
    }
}
