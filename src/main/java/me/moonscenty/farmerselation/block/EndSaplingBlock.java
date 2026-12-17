package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 엔드 과일나무 묘목 (설계 문서 7.3·8.1). 엔드 토양(비옥한 엔드 토양 포함)에만 심고, 그 땅에 에너지가 남아 있어야 자란다.
 * 엔드는 어두워서 빛은 따지지 않는다. 다른 차원에서는 위에 엔드 온실 유리가 있어야 한다.
 * 뼛가루는 안 듣고 공허·별빛 비료가 한 단계씩 키운다. 나무가 서면 밑의 엔드 토양은 엔드 돌로 돌아간다 (경작지가 흙이 되듯이).
 */
public class EndSaplingBlock extends SaplingBlock implements DimensionFertilizable {
    public static final MapCodec<EndSaplingBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TreeGrower.CODEC.fieldOf("tree").forGetter(block -> block.treeGrower),
            propertiesCodec()).apply(instance, EndSaplingBlock::new));
    /** 무작위 틱마다 1/GROWTH_CHANCE 확률로 자란다 (바닐라 묘목과 같다). */
    public static final int GROWTH_CHANCE = 7;

    public EndSaplingBlock(TreeGrower grower, Properties properties) {
        super(grower, properties);
    }

    @Override
    public MapCodec<? extends SaplingBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(EndSoilBlock.SOILS);
    }

    /** 밑의 엔드 토양에 에너지가 남아 있고, 엔드(또는 엔드 온실)인지. */
    public static boolean canGrowHere(LevelReader level, BlockPos pos) {
        BlockState soil = level.getBlockState(pos.below());
        return soil.getBlock() instanceof TilledSoilBlock tilled && soil.is(EndSoilBlock.SOILS) && tilled.isCharged(soil)
                && Greenhouse.allowsGrowth(Greenhouse.Climate.END, level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) {
            return;
        }
        if (canGrowHere(level, pos) && random.nextInt(GROWTH_CHANCE) == 0) {
            advanceTree(level, pos, state, random);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return false;
    }

    @Override
    public Greenhouse.Climate climate() {
        return Greenhouse.Climate.END;
    }

    @Override
    public boolean canFertilize(LevelReader level, BlockPos pos, BlockState state) {
        return canGrowHere(level, pos);
    }

    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        advanceTree(level, pos, state, random);
    }
}
