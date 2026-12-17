package me.moonscenty.farmerselation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 열매를 맺은 차원 줄기 ({@link DimensionStemBlock}). 바닐라와 같되 그 땅 위에서 빛 없이 산다. */
public class DimensionAttachedStemBlock extends AttachedStemBlock {
    private final TagKey<Block> soils;

    public DimensionAttachedStemBlock(ResourceKey<Block> stem, ResourceKey<Block> fruit, ResourceKey<Item> seed,
                                   TagKey<Block> soils, Properties properties) {
        super(stem, fruit, seed, properties);
        this.soils = soils;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soils) && state.getBlock() instanceof TilledSoilBlock;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }
}
