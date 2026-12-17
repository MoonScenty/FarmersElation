package me.moonscenty.farmerselation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 네더 줄기 작물 (지옥호박, 용암멜론): 바닐라 호박·수박 줄기처럼 다 자라면 옆 빈칸에 열매 블록을 맺는다 (설계 문서 6.3 대형 작물).
 * 규칙은 {@link SoilBoundCropBlock}과 같다: 화산 토양 위에만 심고, 빛 대신 땅이 달궈져 있을 때만 자라고, 뼛가루 대신 마그마 비료만 듣는다.
 * 네더 밖에서는 네더 온실 유리 아래에서만 자란다. 열매는 옆 칸 아래가 {@link #FRUIT_GROUND}(화산 토양, 네더랙, 현무암 등)일 때 맺힌다.
 */
public class NetherStemBlock extends StemBlock implements DimensionFertilizable {
    /** 네더 줄기 작물의 열매가 맺힐 수 있는 바닥. */
    public static final TagKey<Block> FRUIT_GROUND = net.minecraft.tags.BlockTags.create(
            me.moonscenty.farmerselation.FarmersElation.id("nether_fruit_ground"));

    private final ResourceKey<Block> fruit;
    private final ResourceKey<Block> attachedStem;
    private final TagKey<Block> soils;

    public NetherStemBlock(ResourceKey<Block> fruit, ResourceKey<Block> attachedStem, ResourceKey<Item> seed,
                           TagKey<Block> soils, Properties properties) {
        super(fruit, attachedStem, seed, properties);
        this.fruit = fruit;
        this.attachedStem = attachedStem;
        this.soils = soils;
    }

    @Override
    public Greenhouse.Climate climate() {
        return Greenhouse.Climate.NETHER;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(soils) && state.getBlock() instanceof TilledSoilBlock;
    }

    /** 빛이 없어도 땅만 맞으면 산다. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return mayPlaceOn(level.getBlockState(below), level, below);
    }

    /** 땅이 달궈져 있고, 네더이거나 네더 온실 유리 아래인지. */
    public boolean canGrowHere(LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(soils) && below.getBlock() instanceof TilledSoilBlock tilled && tilled.isCharged(below)
                && Greenhouse.allowsGrowth(climate(), level, pos);
    }

    /** 바닐라 줄기와 같되 빛 대신 땅의 기운을 보고, 열매는 네더 바닥에 맺는다. 비옥한 땅에서는 두 번 자란다. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1) || !canGrowHere(level, pos)) {
            return;
        }
        float speed = CropGrowth.speed(state, level, pos);
        boolean rich = level.getBlockState(pos.below()).getBlock() instanceof TilledSoilBlock tilled && tilled.isRich();
        int chances = rich ? 2 : 1;
        for (int i = 0; i < chances; i++) {
            if (CommonHooks.canCropGrow(level, pos, state, random.nextInt((int) (25.0F / speed) + 1) == 0)) {
                grow(level, pos, state, random);
                CommonHooks.fireCropGrowPost(level, pos, state);
                return;
            }
        }
    }

    private void grow(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, age + 1), UPDATE_CLIENTS);
            return;
        }
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos spot = pos.relative(direction);
        if (!level.isEmptyBlock(spot) || !level.getBlockState(spot.below()).is(FRUIT_GROUND)) {
            return;
        }
        var blocks = level.registryAccess().registryOrThrow(Registries.BLOCK);
        var fruitBlock = blocks.getOptional(fruit);
        var attached = blocks.getOptional(attachedStem);
        if (fruitBlock.isPresent() && attached.isPresent()) {
            level.setBlockAndUpdate(spot, fruitBlock.get().defaultBlockState());
            level.setBlockAndUpdate(pos, attached.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direction));
        }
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
        return state.getValue(AGE) < MAX_AGE && canGrowHere(level, pos);
    }

    /** 뼛가루처럼 2~5단계 자란다. 다 자라면 바로 열매를 맺어 본다. */
    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = Math.min(MAX_AGE, state.getValue(AGE) + net.minecraft.util.Mth.nextInt(random, 2, 5));
        BlockState grown = state.setValue(AGE, age);
        level.setBlock(pos, grown, UPDATE_CLIENTS);
        if (age == MAX_AGE) {
            grow(level, pos, grown, random);
        }
    }

    /** CropBlock의 protected 성장 속도 계산(젖은 경작지, 줄 심기 보너스)을 빌려 쓰는 통로 (바닐라 줄기는 같은 패키지라 바로 부른다). */
    private abstract static class CropGrowth extends CropBlock {
        private CropGrowth(Properties properties) {
            super(properties);
        }

        static float speed(BlockState state, BlockGetter level, BlockPos pos) {
            return getGrowthSpeed(state, level, pos);
        }
    }
}
