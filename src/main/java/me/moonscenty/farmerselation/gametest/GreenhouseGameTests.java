package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.Greenhouse;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.block.GrowthConditions;
import me.moonscenty.farmerselation.config.ServerConfig;
import net.minecraft.network.chat.contents.TranslatableContents;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 온실 규칙: 게임 테스트는 오버월드에서 돈다. 네더·엔드 작물은 여기서 그 차원의 온실 유리(위 16칸 안)가 있어야 자란다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GreenhouseGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();
    private static final BlockPos ROOF = CROP.above();

    private GreenhouseGameTests() {
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 그 작물에 맞는 차원 비료 하나를 준다. */
    private static boolean fertilize(GameTestHelper helper) {
        boolean nether = helper.getBlockState(CROP).is(ModBlocks.FLAME_PEPPER_CROP.get());
        ItemStack stack = new ItemStack(nether ? ModItems.MAGMA_FERTILIZER.get() : ModItems.VOID_FERTILIZER.get());
        return DimensionFertilizerItem.fertilize(stack, helper.getLevel(), helper.absolutePos(CROP));
    }

    /** 오버월드의 화염고추: 유리가 없거나 엔드 온실 유리면 자라지도 비료가 듣지도 않는다. 네더 온실 유리 아래에서는 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperNeedsNetherGreenhouseGlass(GameTestHelper helper) {
        helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState()
                .setValue(VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.assertFalse(fertilize(helper), "네더 밖에서는 마그마 비료가 안 듣는다");
        helper.assertBlockPresent(ModBlocks.FLAME_PEPPER_CROP.get(), CROP);

        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

        helper.setBlock(ROOF, ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.assertTrue(fertilize(helper), "네더 온실 유리 아래에서는 마그마 비료가 듣는다");
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.succeed();
    }

    /** 오버월드의 공허감자: 네더 온실 유리로는 안 되고 엔드 온실 유리 아래에서 자란다. 에너지는 온실 안에서도 필요하다. */
    @GameTest(template = "empty_5x4x5")
    public static void voidPotatoNeedsEndGreenhouseGlass(GameTestHelper helper) {
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY));
        helper.setBlock(CROP, ModBlocks.VOID_POTATO_CROP.get());
        helper.setBlock(ROOF, ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get());
        helper.assertFalse(fertilize(helper), "온실 안이어도 에너지 없는 땅에서는 안 된다");

        helper.setBlock(SOIL, ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY));
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.succeed();
    }

    /** 유리는 작물 바로 위부터 16칸 안에 있으면 되고, 17칸 위는 너무 멀다. 사이에 다른 블록이 있어도 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void greenhouseGlassReachesSixteenBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        Block glass = ModBlocks.NETHER_GREENHOUSE_GLASS.get();
        try {
            level.setBlock(crop.above(Greenhouse.REACH + 1), glass.defaultBlockState(), Block.UPDATE_CLIENTS);
            helper.assertFalse(Greenhouse.hasGlassAbove(Greenhouse.Climate.NETHER, level, crop), "17칸 위는 너무 멀다");
            level.setBlock(crop.above(Greenhouse.REACH), glass.defaultBlockState(), Block.UPDATE_CLIENTS);
            helper.assertTrue(Greenhouse.hasGlassAbove(Greenhouse.Climate.NETHER, level, crop), "16칸 위는 닿는다");
            helper.assertFalse(Greenhouse.hasGlassAbove(Greenhouse.Climate.END, level, crop), "네더 유리는 엔드 온실이 아니다");
            helper.assertTrue(Greenhouse.allowsGrowth(Greenhouse.Climate.NETHER, level, crop), "오버월드라도 유리 아래면 된다");
        } finally {
            level.setBlock(crop.above(Greenhouse.REACH), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(crop.above(Greenhouse.REACH + 1), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        helper.succeed();
    }

    /** 차원 포도도 같다: 오버월드의 진홍포도 덩굴은 네더 온실 유리 아래에서만 자라고 비료도 그때만 듣는다. 오버월드 포도는 상관없다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonVineNeedsNetherGreenhouseGlass(GameTestHelper helper) {
        GrapeVineBlock crimson = ModBlocks.CRIMSON_GRAPE_VINE.get();
        helper.assertTrue(crimson.climate() == Greenhouse.Climate.NETHER, "진홍포도는 네더 품종");
        helper.assertTrue(ModBlocks.VOID_GRAPE_VINE.get().climate() == Greenhouse.Climate.END, "공허포도는 엔드 품종");
        helper.assertTrue(ModBlocks.RED_GRAPE_VINE.get().climate() == null, "적포도는 어디서나");

        helper.setBlock(SOIL, Blocks.CRIMSON_NYLIUM);
        helper.setBlock(CROP, crimson.defaultBlockState());
        ServerLevel level = helper.getLevel();
        BlockPos vine = helper.absolutePos(CROP);
        helper.assertFalse(crimson.canFertilize(level, vine, helper.getBlockState(CROP)), "유리 없으면 마그마 비료가 안 듣는다");
        randomTicks(helper, CROP, 200);
        helper.assertBlockProperty(CROP, GrapeVineBlock.AGE, 0);

        helper.setBlock(ROOF, ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        randomTicks(helper, CROP, 200);
        helper.assertTrue(helper.getBlockState(CROP).getValue(GrapeVineBlock.AGE) > 0, "유리 아래에서는 자란다");
        helper.succeed();
    }

    /**
     * 설정(dimensionalCropsNeedGreenhouse)을 끄면 유리 없이도 어느 차원에서나 자란다. 이 설정은 서버 설정이라
     * 접속한 클라이언트도 같은 값을 받고, Jade 성장 조건 안내도 온실 줄을 빼고 보인다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void greenhouseRuleCanBeTurnedOff(GameTestHelper helper) {
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY));
        helper.setBlock(CROP, ModBlocks.VOID_POTATO_CROP.get());
        helper.assertTrue(ServerConfig.SPEC.isLoaded(), "서버 설정이 읽혀 있어야 함");
        helper.assertTrue(greenhouseHint(helper), "설정이 켜져 있으면 온실 안내가 보인다");
        boolean before = ServerConfig.DIMENSIONAL_CROPS_NEED_GREENHOUSE.get();
        ServerConfig.DIMENSIONAL_CROPS_NEED_GREENHOUSE.set(false);
        try {
            helper.assertFalse(greenhouseHint(helper), "설정을 끄면 온실 안내가 없다");
            helper.assertTrue(fertilize(helper), "설정을 끄면 유리 없이도 공허 비료가 듣는다");
        } finally {
            ServerConfig.DIMENSIONAL_CROPS_NEED_GREENHOUSE.set(before);
        }
        helper.succeed();
    }

    private static boolean greenhouseHint(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(CROP);
        return GrowthConditions.describe(helper.getLevel(), abs, helper.getLevel().getBlockState(abs)).stream()
                .anyMatch(line -> line.getContents() instanceof TranslatableContents t
                        && t.getKey().equals(GrowthConditions.END_GREENHOUSE_KEY));
    }

    /** 유리 여덟로 마그마 크림(네더)이나 튀긴 코러스 열매(엔드)를 둘러 여덟 장. 그냥 부숴도 그대로 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void greenhouseGlassRecipesAndDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack g = new ItemStack(Items.GLASS);
        for (var pair : List.of(List.of(Items.MAGMA_CREAM, ModItems.NETHER_GREENHOUSE_GLASS.get()),
                List.of(Items.POPPED_CHORUS_FRUIT, ModItems.END_GREENHOUSE_GLASS.get()))) {
            CraftingInput grid = CraftingInput.of(3, 3, List.of(g, g, g, g, new ItemStack(pair.get(0)), g, g, g, g));
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(pair.get(1)) && result.getCount() == 8, "온실 유리 여덟: " + result);
        }
        BlockState glass = ModBlocks.END_GREENHOUSE_GLASS.get().defaultBlockState();
        List<ItemStack> drops = Block.getDrops(glass, level, helper.absolutePos(ROOF), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.END_GREENHOUSE_GLASS.get()), "그대로 나온다: " + drops);
        helper.succeed();
    }
}
