package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 작물 성장 테스트. ./gradlew runGameTestServer 로 실행한다.
 * 구조물은 빈 5x4x5 (data/farmerselation/structure/empty_5x4x5.nbt)이고, 블록은 테스트가 직접 놓는다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CropGameTests {
    /** @GameTestHolder의 네임스페이스(farmerselation:)가 자동으로 붙는다. */
    private static final String EMPTY = "empty_5x4x5";
    private static final BlockPos SOIL = new BlockPos(2, 0, 2);
    private static final BlockPos LOWER = SOIL.above();
    private static final BlockPos UPPER = LOWER.above();

    private CropGameTests() {
    }

    /** 4단계 작물은 뼛가루 한 번에 한 단계씩, 세 번이면 다 자란다. 다 자란 걸 부수면 수확물이 나온다. */
    @GameTest(template = EMPTY)
    public static void fourStageCropsGrowOneStagePerBonemeal(GameTestHelper helper) {
        List<FourStageCropBlock> crops = List.of(ModBlocks.GARLIC_CROP.get(), ModBlocks.CHILI_PEPPER_CROP.get(),
                ModBlocks.BARLEY_CROP.get(), ModBlocks.SOYBEAN_CROP.get(), ModBlocks.STRAWBERRY_CROP.get());
        for (int i = 0; i < crops.size(); i++) {
            FourStageCropBlock crop = crops.get(i);
            BlockPos soil = new BlockPos(i % 5, 0, i / 5 * 2);
            BlockPos plant = soil.above();
            helper.setBlock(soil, Blocks.FARMLAND);
            helper.setBlock(plant, crop);
            for (int age = 1; age <= FourStageCropBlock.MAX_AGE; age++) {
                bonemeal(helper, plant);
                helper.assertBlockProperty(plant, FourStageCropBlock.AGE, age);
            }
            helper.assertFalse(crop.isValidBonemealTarget(helper.getLevel(), helper.absolutePos(plant),
                    helper.getBlockState(plant)), "다 자란 작물에 뼛가루를 또 쓸 수 있으면 안 된다");
        }
        breakWithDrops(helper, new BlockPos(0, 1, 0));
        helper.assertItemEntityPresent(ModItems.GARLIC.get(), new BlockPos(0, 1, 0), 2.0);
        helper.succeed();
    }

    /** 옥수수는 age 1부터 윗칸이 생기고, 두 칸이 같은 age로 자란다. 윗칸에 뼛가루를 써도 자란다. */
    @GameTest(template = EMPTY)
    public static void cornGrowsIntoTwoBlocks(GameTestHelper helper) {
        plantCorn(helper);
        helper.assertBlockNotPresent(ModBlocks.CORN_CROP.get(), UPPER);

        bonemeal(helper, LOWER);
        assertCorn(helper, 1);

        bonemeal(helper, UPPER);
        bonemeal(helper, UPPER);
        assertCorn(helper, TallCropBlock.MAX_AGE);
        helper.assertFalse(ModBlocks.CORN_CROP.get().isValidBonemealTarget(helper.getLevel(),
                helper.absolutePos(UPPER), helper.getBlockState(UPPER)), "다 자란 옥수수에 뼛가루를 또 쓸 수 있으면 안 된다");
        helper.succeed();
    }

    /** 위가 막혀 있으면 윗칸이 생기는 1단계로 넘어가지 못한다. */
    @GameTest(template = EMPTY)
    public static void cornDoesNotGrowWhenBlockedAbove(GameTestHelper helper) {
        plantCorn(helper);
        helper.setBlock(UPPER, Blocks.STONE);
        helper.assertFalse(ModBlocks.CORN_CROP.get().isValidBonemealTarget(helper.getLevel(),
                helper.absolutePos(LOWER), helper.getBlockState(LOWER)), "위가 막힌 옥수수가 자라면 안 된다");
        helper.succeed();
    }

    /** 다 자란 옥수수의 윗칸을 부수면 아랫칸도 사라지고, 수확물은 한 번만 떨어진다. */
    @GameTest(template = EMPTY)
    public static void breakingCornUpperRemovesBothHalves(GameTestHelper helper) {
        plantCorn(helper);
        for (int i = 0; i < TallCropBlock.MAX_AGE; i++) {
            bonemeal(helper, LOWER);
        }
        breakWithDrops(helper, UPPER);
        helper.assertBlockNotPresent(ModBlocks.CORN_CROP.get(), UPPER);
        helper.assertBlockNotPresent(ModBlocks.CORN_CROP.get(), LOWER);
        helper.assertItemEntityCountIs(ModItems.CORN.get(), LOWER, 3.0, 1);
        helper.succeed();
    }

    private static void plantCorn(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.FARMLAND);
        helper.setBlock(LOWER, ModBlocks.CORN_CROP.get());
    }

    private static void assertCorn(GameTestHelper helper, int age) {
        helper.assertBlockProperty(LOWER, TallCropBlock.HALF, DoubleBlockHalf.LOWER);
        helper.assertBlockProperty(LOWER, TallCropBlock.AGE, age);
        helper.assertBlockProperty(UPPER, TallCropBlock.HALF, DoubleBlockHalf.UPPER);
        helper.assertBlockProperty(UPPER, TallCropBlock.AGE, age);
    }

    /** GameTestHelper.destroyBlock은 드롭이 없어서, 드롭이 나오게 직접 부순다. */
    private static void breakWithDrops(GameTestHelper helper, BlockPos relative) {
        helper.getLevel().destroyBlock(helper.absolutePos(relative), true);
    }

    /** 뼛가루 아이템을 쓰는 것과 같은 경로(BonemealableBlock)로 한 번 키운다. */
    /** 수확물 1개를 작업대에 놓으면 씨앗이 정해진 개수만큼 나온다. 대두는 수확물이 곧 씨앗이라 없다. */
    @GameTest(template = EMPTY)
    public static void productsCraftIntoSeeds(GameTestHelper helper) {
        Map<Item, ItemStack> expected = Map.of(
                ModItems.GARLIC.get(), new ItemStack(ModItems.GARLIC_CLOVE.get(), 4),
                ModItems.CHILI_PEPPER.get(), new ItemStack(ModItems.CHILI_PEPPER_SEEDS.get(), 2),
                ModItems.CORN.get(), new ItemStack(ModItems.CORN_KERNELS.get(), 2),
                ModItems.BARLEY.get(), new ItemStack(ModItems.BARLEY_SEEDS.get(), 1),
                ModItems.STRAWBERRY.get(), new ItemStack(ModItems.STRAWBERRY_SEEDS.get(), 1));
        ServerLevel level = helper.getLevel();
        expected.forEach((product, seeds) -> {
            CraftingInput grid = CraftingInput.of(1, 1, List.of(new ItemStack(product)));
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(ItemStack.isSameItemSameComponents(result, seeds) && result.getCount() == seeds.getCount(),
                    product + " -> " + seeds + " 이어야 하는데 " + result);
        });
        helper.succeed();
    }

    private static void bonemeal(GameTestHelper helper, BlockPos relative) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BonemealableBlock block)
                || !block.isValidBonemealTarget(level, pos, state)) {
            helper.fail("뼛가루를 쓸 수 없는 상태: " + state, relative);
            return;
        }
        block.performBonemeal(level, level.random, pos, state);
    }
}
