package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndFarmlandBlock;
import me.moonscenty.farmerselation.block.GrowthConditions;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 차원 작물 성장 조건 안내 (Jade 정보 창): 남은 땅의 기운, 기운이 다 빠진 땅, 온실 유리, 수정연근의 엔드 에너지 결정.
 * 게임 테스트는 오버월드에서 돌므로 온실 유리가 없으면 차원 작물은 온실 안내가 나온다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GrowthConditionsGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 0, 2);
    private static final BlockPos CROP = SOIL.above();

    private GrowthConditionsGameTests() {
    }

    private static List<String> keys(GameTestHelper helper, BlockPos relative) {
        BlockPos abs = helper.absolutePos(relative);
        return GrowthConditions.describe(helper.getLevel(), abs, helper.getLevel().getBlockState(abs)).stream()
                .map(Component::getContents)
                .map(c -> c instanceof TranslatableContents t ? t.getKey() : c.toString())
                .toList();
    }

    private static void assertKeys(GameTestHelper helper, BlockPos relative, String... expected) {
        List<String> actual = keys(helper, relative);
        helper.assertTrue(actual.equals(List.of(expected)), "안내 줄: 기대 " + List.of(expected) + ", 실제 " + actual);
    }

    private static BlockState volcanic(int heat) {
        return ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, heat);
    }

    /** 화염고추: 온실 유리가 없으면 온실 안내, 땅이 식으면 기운 안내, 다 자라면 기운만 보인다. 오버월드 작물은 안내가 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void soilCropExplainsChargeAndGreenhouse(GameTestHelper helper) {
        helper.setBlock(SOIL, volcanic(VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        assertKeys(helper, CROP, GrowthConditions.CHARGE_KEY, GrowthConditions.NETHER_GREENHOUSE_KEY);

        helper.setBlock(CROP.above(2), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        assertKeys(helper, CROP, GrowthConditions.CHARGE_KEY);

        helper.setBlock(SOIL, volcanic(0));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        assertKeys(helper, CROP, GrowthConditions.CHARGE_KEY, GrowthConditions.NO_CHARGE_KEY);

        CropBlock pepper = ModBlocks.FLAME_PEPPER_CROP.get();
        helper.setBlock(CROP, pepper.getStateForAge(pepper.getMaxAge()));
        assertKeys(helper, CROP, GrowthConditions.CHARGE_KEY);

        // 엔드 온실 유리는 네더 작물에 듣지 않는다.
        helper.setBlock(SOIL, volcanic(VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        helper.setBlock(CROP.above(2), ModBlocks.END_GREENHOUSE_GLASS.get());
        assertKeys(helper, CROP, GrowthConditions.CHARGE_KEY, GrowthConditions.NETHER_GREENHOUSE_KEY);

        helper.setBlock(SOIL, Blocks.FARMLAND);
        helper.setBlock(CROP, ModBlocks.BARLEY_CROP.get());
        assertKeys(helper, CROP);
        helper.succeed();
    }

    /** 불꽃옥수수 윗칸도 아랫칸 밑의 땅을 본다. */
    @GameTest(template = "empty_5x4x5")
    public static void tallCropUpperHalfReadsLowerSoil(GameTestHelper helper) {
        helper.setBlock(SOIL, volcanic(0));
        BlockState lower = ModBlocks.BLAZE_CORN_CROP.get().defaultBlockState().setValue(TallCropBlock.AGE, TallCropBlock.MAX_AGE - 1);
        helper.setBlock(CROP, lower);
        helper.setBlock(CROP.above(), lower.setValue(TallCropBlock.HALF, DoubleBlockHalf.UPPER));
        if (!helper.getBlockState(CROP.above()).is(ModBlocks.BLAZE_CORN_CROP.get())) {
            helper.fail("윗칸이 놓이지 않음: " + helper.getBlockState(CROP.above()));
        }
        assertKeys(helper, CROP.above(), GrowthConditions.CHARGE_KEY, GrowthConditions.NO_CHARGE_KEY,
                GrowthConditions.NETHER_GREENHOUSE_KEY);
        helper.succeed();
    }

    /** 수정연근: 엔드 온실 유리 아래여도 충전된 엔드 에너지 결정이 없으면 알린다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalLotusNeedsChargedCrystal(GameTestHelper helper) {
        helper.setBlock(SOIL, ModBlocks.STARLIGHT_FARMLAND.get().defaultBlockState()
                .setValue(EndFarmlandBlock.Starlight.STARLIGHT, EndFarmlandBlock.MAX_CHARGE));
        helper.setBlock(CROP, ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get());
        helper.setBlock(CROP.above(2), ModBlocks.END_GREENHOUSE_GLASS.get());
        assertKeys(helper, CROP, GrowthConditions.CHARGE_KEY, GrowthConditions.NO_CRYSTAL_KEY);
        helper.succeed();
    }
}
