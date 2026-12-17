package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 차원 경작지에 심는 2칸 작물 (불꽃옥수수). 옥수수({@link TallCropBlock})처럼 자라되 규칙은 {@link SoilBoundCropBlock}과 같다:
 * 그 땅 위에만 심고, 빛 대신 땅의 기운이 남았을 때만 자라고, 뼛가루 대신 고향 차원의 비료만 듣는다.
 * 고향 차원이 아니면 위 16칸 안에 그 차원의 온실 유리가 있어야 한다. 비옥한 땅에서는 틱을 건너뛰지 않는다.
 */
public class SoilBoundTallCropBlock extends TallCropBlock implements DimensionFertilizable {
    private final TagKey<Block> soils;
    private final Greenhouse.Climate climate;

    public SoilBoundTallCropBlock(Supplier<? extends ItemLike> seed, TagKey<Block> soils,
                                  Greenhouse.Climate climate, Properties properties) {
        super(seed, properties);
        this.soils = soils;
        this.climate = climate;
    }

    @Override
    public Greenhouse.Climate climate() {
        return climate;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soils) && state.getBlock() instanceof TilledSoilBlock;
    }

    /** 빛이 없어도 산다. 땅은 {@link #mayPlaceOn}이 본다. */
    @Override
    protected boolean survivesHere(LevelReader level, BlockPos lowerPos) {
        return true;
    }

    /** 땅에 기운이 있고, 고향 차원이거나 온실 유리 아래인지. */
    @Override
    protected boolean canGrowHere(LevelReader level, BlockPos lowerPos) {
        BlockState below = level.getBlockState(lowerPos.below());
        return below.is(soils) && below.getBlock() instanceof TilledSoilBlock tilled && tilled.isCharged(below)
                && Greenhouse.allowsGrowth(climate, level, lowerPos);
    }

    @Override
    protected boolean skipsTick(ServerLevel level, BlockPos pos, RandomSource random) {
        boolean rich = level.getBlockState(pos.below()).getBlock() instanceof TilledSoilBlock tilled && tilled.isRich();
        return !rich && super.skipsTick(level, pos, random);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return false;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return false;
    }

    @Override
    public boolean canFertilize(LevelReader level, BlockPos pos, BlockState state) {
        return canAdvance(level, pos, state);
    }

    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        advance(level, pos, state);
    }
}
