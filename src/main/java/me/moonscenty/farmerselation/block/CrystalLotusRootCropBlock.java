package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 수정연근 (설계 문서 7.3, "결정 주변 재배"): 별빛 경작지에 심는 엔드 작물. 다른 엔드 작물 규칙에 더해,
 * 근처(땅이 원천을 찾는 범위: 가로 4칸, 위로 1칸)에 충전된 엔드 에너지 결정이 있어야 자란다. 결정이 다 닳으면 성장이 멈춘다.
 */
public class CrystalLotusRootCropBlock extends SoilBoundCropBlock {
    public CrystalLotusRootCropBlock(Supplier<? extends ItemLike> seed, TagKey<Block> soils, Properties properties) {
        super(seed, soils, Greenhouse.Climate.END, properties);
    }

    @Override
    public boolean canGrowHere(BlockGetter level, BlockPos pos) {
        return super.canGrowHere(level, pos) && isNearChargedCrystal(level, pos.below());
    }

    /** 땅 칸 soil 둘레에 충전된 엔드 에너지 결정이 있는지. */
    public static boolean isNearChargedCrystal(BlockGetter level, BlockPos soil) {
        for (BlockPos p : TilledSoilBlock.sourceArea(soil)) {
            BlockState state = level.getBlockState(p);
            if (state.getBlock() instanceof EndEnergyCrystalBlock && EndEnergyCrystalBlock.isCharged(state)) {
                return true;
            }
        }
        return false;
    }
}
