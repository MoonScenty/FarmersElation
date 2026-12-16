package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 화염고추 작물: 화산 토양에 심는 네더 작물 (설계 문서 6.3, 8.2).
 * <ul>
 *   <li>화산 토양 위에만 심는다. 바닐라 작물과 달리 빛이 없어도 산다 (차원 포도와 같다).</li>
 *   <li>땅이 달궈져 있을 때(HEAT 1 이상)만 자란다. 다 식으면 성장이 멈추지만 작물은 그대로 남는다.
 *       달궈진 화산 토양은 젖은 경작지처럼 성장 속도를 계산한다 ({@link VolcanicSoilBlock#canSustainPlant}).</li>
 *   <li>뼛가루도 달궈진 땅에서만 듣는다.</li>
 * </ul>
 */
public class FlamePepperCropBlock extends FourStageCropBlock {
    /** 야생 화염고추가 나는 땅 (네더 황무지의 네더랙). */
    public static final TagKey<Block> WILD_SOIL = BlockTags.create(FarmersElation.id("wild_flame_pepper_soil"));

    public FlamePepperCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModBlocks.VOLCANIC_SOIL.get());
    }

    /** 바닐라 작물은 빛 8 이상(또는 하늘)이 있어야 살지만, 네더 작물은 땅만 맞으면 산다. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }

    /** 아래 화산 토양이 달궈져 있는지. */
    public static boolean isHeated(BlockGetter level, BlockPos pos) {
        BlockState soil = level.getBlockState(pos.below());
        return soil.is(ModBlocks.VOLCANIC_SOIL.get()) && soil.getValue(VolcanicSoilBlock.HEAT) > 0;
    }

    /** 바닐라 작물 성장과 같되 빛 조건 대신 열 조건을 본다. 단계가 절반이라 틱의 1/3을 건너뛴다 (사탕무와 같다). */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0 || !level.isAreaLoaded(pos, 1) || !isHeated(level, pos)) {
            return;
        }
        int age = getAge(state);
        if (age < getMaxAge()) {
            float speed = getGrowthSpeed(state, level, pos);
            if (CommonHooks.canCropGrow(level, pos, state, random.nextInt((int) (25.0F / speed) + 1) == 0)) {
                level.setBlock(pos, getStateForAge(age + 1), UPDATE_CLIENTS);
                CommonHooks.fireCropGrowPost(level, pos, state);
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return isHeated(level, pos) && super.isValidBonemealTarget(level, pos, state);
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return isHeated(level, pos);
    }
}
