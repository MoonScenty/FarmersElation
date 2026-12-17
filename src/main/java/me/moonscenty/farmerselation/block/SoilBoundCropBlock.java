package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 차원 경작지({@link TilledSoilBlock})에만 심는 4단계 작물 (설계 문서 8.2). 화염고추(화산 토양), 공허감자(엔드 토양).
 * <ul>
 *   <li>그 땅({@link #soils} 태그, 비옥한 땅 포함) 위에만 심는다. 바닐라 작물과 달리 빛이 없어도 산다 (차원 포도와 같다).</li>
 *   <li>땅에 기운이 남았을 때(1 이상)만 자란다. 다 빠지면 성장이 멈추지만 작물은 그대로 남는다.
 *       기운이 있는 땅은 젖은 경작지처럼 성장 속도를 계산한다 ({@link TilledSoilBlock#canSustainPlant}).</li>
 *   <li>뼛가루는 듣지 않는다. 고향 차원의 비료(마그마 비료, 공허 비료)로만 한 단계씩 자라고, 그것도 기운이 있는 땅에서만 듣는다.</li>
 *   <li>비옥한 땅({@link TilledSoilBlock#isRich()})에서는 무작위 틱을 건너뛰지 않아 1.5배 빨리 자란다.</li>
 *   <li>고향 차원에서만 자란다. 다른 차원에서는 위 16칸 안에 그 차원의 온실 유리가 있어야 한다 ({@link Greenhouse}).</li>
 * </ul>
 */
public class SoilBoundCropBlock extends FourStageCropBlock implements DimensionFertilizable {
    private final TagKey<Block> soils;
    private final Greenhouse.Climate climate;

    public SoilBoundCropBlock(Supplier<? extends ItemLike> seed, TagKey<Block> soils,
                              Greenhouse.Climate climate, Properties properties) {
        super(seed, properties);
        this.soils = soils;
        this.climate = climate;
    }

    /** 이 작물의 고향 차원. */
    @Override
    public Greenhouse.Climate climate() {
        return climate;
    }

    /** 비옥한 영혼 흙에 심는 작물이 영혼 계열이다 (영혼 비료가 듣는다). */
    @Override
    public boolean soulCrop() {
        return soils.equals(RichSoulSoilBlock.SOILS);
    }

    /** 땅에 기운이 있고, 고향 차원이거나 온실 유리 아래인지. 자라기와 뼛가루의 조건. */
    public boolean canGrowHere(BlockGetter level, BlockPos pos) {
        return isSoilCharged(level, pos) && Greenhouse.allowsGrowth(climate, level, pos);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soils) && state.getBlock() instanceof TilledSoilBlock;
    }

    /** 바닐라 작물은 빛 8 이상(또는 하늘)이 있어야 살지만, 차원 작물은 땅만 맞으면 산다. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }

    /** 아래 땅에 기운(열, 에너지)이 남았는지. */
    public boolean isSoilCharged(BlockGetter level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(soils) && below.getBlock() instanceof TilledSoilBlock tilled && tilled.isCharged(below);
    }

    /** 아래 땅이 비옥한 땅인지. */
    private static boolean isOnRichSoil(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos.below()).getBlock() instanceof TilledSoilBlock tilled && tilled.isRich();
    }

    /**
     * 바닐라 작물 성장과 같되 빛 조건 대신 땅의 기운을 본다. 단계가 절반이라 틱의 1/3을 건너뛴다 (사탕무와 같다).
     * 비옥한 땅에서는 건너뛰지 않는다.
     */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if ((!isOnRichSoil(level, pos) && random.nextInt(3) == 0) || !level.isAreaLoaded(pos, 1) || !canGrowHere(level, pos)) {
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

    /** 뼛가루는 차원 작물에 듣지 않는다 (발사기·다른 모드의 뼛가루 효과도). 차원 비료를 쓴다. */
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
        return !isMaxAge(state) && canGrowHere(level, pos);
    }

    /** 뼛가루 한 번과 같은 만큼 자란다 (4단계 작물은 한 단계). */
    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        growCrops(level, pos, state);
    }
}
