package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 사막 작물 (설계 문서 4.3): 대추야자, 용과, 무화과, 알로에. 경작지 대신 모래(모래·붉은 모래)에 바로 심는다.
 * <ul>
 *   <li>물이 없어도 된다: 모래 한 칸을 젖은 경작지 한 칸처럼 쳐서 성장 속도를 계산한다 (바닐라 작물 공식에서 젖은 경작지 3, 이웃 1/4).
 *       그래서 물길 없이 모래밭을 넓히면 물 댄 밀밭만큼 자란다. 바닐라처럼 줄 사이를 비울 필요는 없다.</li>
 *   <li>햇볕은 바닐라 작물과 같다: 밝기 8 이상(또는 하늘)이어야 살고, 9 이상이어야 자란다.</li>
 *   <li>단계가 4단계라 사탕무처럼 틱의 1/3을 건너뛰고, 뼛가루는 한 단계씩 듣는다 ({@link FourStageCropBlock}).</li>
 * </ul>
 */
public class SandCropBlock extends FourStageCropBlock {
    public SandCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.SAND);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return (level.getRawBrightness(pos, 0) >= 8 || level.canSeeSky(pos)) && mayPlaceOn(level.getBlockState(below), level, below);
    }

    /** 바닐라 작물 성장 공식에서 아래 모래를 젖은 경작지로 친 값. 혼자 심으면 4, 모래밭 가운데면 10. */
    public static float growthSpeed(BlockGetter level, BlockPos pos) {
        float speed = 1.0F;
        BlockPos below = pos.below();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(below.offset(dx, 0, dz)).is(BlockTags.SAND)) {
                    speed += dx == 0 && dz == 0 ? 3.0F : 0.75F;
                }
            }
        }
        return speed;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0 || !level.isAreaLoaded(pos, 1) || level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        int age = getAge(state);
        if (age < getMaxAge()) {
            float speed = growthSpeed(level, pos);
            if (CommonHooks.canCropGrow(level, pos, state, random.nextInt((int) (25.0F / speed) + 1) == 0)) {
                level.setBlock(pos, getStateForAge(age + 1), UPDATE_CLIENTS);
                CommonHooks.fireCropGrowPost(level, pos, state);
            }
        }
    }
}
