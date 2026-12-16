package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FlamePepperCropBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FlamePepperGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();

    private FlamePepperGameTests() {
    }

    private static BlockState soil(int heat) {
        return ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, heat);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 화염고추씨는 화산 토양 윗면에만 심긴다. 경작지에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperSeedsPlantOnlyOnVolcanicSoil(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.FLAME_PEPPER_SEEDS.get(), 2));
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);

        helper.setBlock(SOIL, Blocks.FARMLAND);
        helper.useBlock(SOIL, player, top);
        helper.assertBlockNotPresent(ModBlocks.FLAME_PEPPER_CROP.get(), CROP);

        helper.setBlock(SOIL, soil(0));
        helper.useBlock(SOIL, player, top);
        helper.assertBlockPresent(ModBlocks.FLAME_PEPPER_CROP.get(), CROP);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "씨앗 하나가 쓰인다");
        helper.succeed();
    }

    /** 식은 땅에서는 자라지 않고, 달궈진 땅에서는 자란다. 식은 땅에서도 작물은 살아 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperGrowsOnlyOnHeatedSoil(GameTestHelper helper) {
        // 게임 테스트는 오버월드에서 돈다: 네더 작물은 네더 온실 유리 아래에서 키운다.
        helper.setBlock(CROP.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.assertBlockPresent(ModBlocks.FLAME_PEPPER_CROP.get(), CROP);

        helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.succeed();
    }

    /** 마그마 비료도 달궈진 땅에서만 듣고, 한 번에 한 단계씩 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void bonemealNeedsHeatedSoil(GameTestHelper helper) {
        // 게임 테스트는 오버월드에서 돈다: 네더 작물은 네더 온실 유리 아래에서 키운다.
        helper.setBlock(CROP.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.MAGMA_FERTILIZER.get()), level, crop),
                "식은 땅에서는 마그마 비료가 안 듣는다");
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

        helper.setBlock(SOIL, soil(3));
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.MAGMA_FERTILIZER.get()), level, crop),
                "달궈진 땅에서는 듣는다");
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 1);
        helper.succeed();
    }

    /** 위에 화염고추가 있으면 다 식은 화산 토양이 현무암으로 돌아가지 않는다. 바닐라 밀은 화산 토양에서 못 산다. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperKeepsCooledSoil(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        randomTicks(helper, SOIL, 3);
        helper.assertBlockPresent(ModBlocks.VOLCANIC_SOIL.get(), SOIL);
        helper.assertFalse(Blocks.WHEAT.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(CROP)),
                "밀은 화산 토양에서 못 산다");
        helper.assertFalse(ModBlocks.FLAME_PEPPER_CROP.get().defaultBlockState()
                .canSurvive(helper.getLevel(), helper.absolutePos(new BlockPos(0, 1, 0))), "맨땅(공중)에는 못 산다");
        helper.succeed();
    }

    /** 다 자라면 화염고추와 씨앗, 덜 자라면 씨앗만. 땅이 사라지면 작물이 부서진다. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperHarvest(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
        FlamePepperCropBlock crop = ModBlocks.FLAME_PEPPER_CROP.get();
        BlockPos abs = helper.absolutePos(CROP);
        List<ItemStack> ripe = Block.getDrops(crop.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
        helper.assertTrue(ripe.stream().anyMatch(s -> s.is(ModItems.FLAME_PEPPER.get())), "다 자라면 화염고추: " + ripe);
        helper.assertTrue(ripe.stream().anyMatch(s -> s.is(ModItems.FLAME_PEPPER_SEEDS.get())), "다 자라면 씨앗도: " + ripe);
        List<ItemStack> young = Block.getDrops(crop.defaultBlockState(), helper.getLevel(), abs, null);
        helper.assertTrue(young.size() == 1 && young.get(0).is(ModItems.FLAME_PEPPER_SEEDS.get()), "덜 자라면 씨앗 하나: " + young);

        helper.setBlock(CROP, crop);
        helper.setBlock(SOIL, Blocks.BASALT);
        helper.succeedWhen(() -> helper.assertBlockNotPresent(crop, CROP));
    }

    /** 야생 화염고추는 네더랙 위에만 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildFlamePepperGrowsOnNetherrack(GameTestHelper helper) {
        BlockState wild = ModBlocks.WILD_FLAME_PEPPER.get().defaultBlockState();
        ServerLevel level = helper.getLevel();
        helper.setBlock(SOIL, Blocks.NETHERRACK);
        helper.assertTrue(wild.canSurvive(level, helper.absolutePos(CROP)), "네더랙 위");
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.assertFalse(wild.canSurvive(level, helper.absolutePos(CROP)), "흙 위는 안 된다");
        helper.setBlock(SOIL, soil(0));
        helper.assertFalse(wild.canSurvive(level, helper.absolutePos(CROP)), "화산 토양 위도 안 된다");
        helper.succeed();
    }

    /** 화염고추 하나로 씨앗 둘, 절구에 빻으면 화염고춧가루 둘. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = CraftingInput.of(1, 1, List.of(new ItemStack(ModItems.FLAME_PEPPER.get())));
        ItemStack seeds = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(seeds.is(ModItems.FLAME_PEPPER_SEEDS.get()) && seeds.getCount() == 2, "씨앗 둘: " + seeds);

        boolean grinds = level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get()).stream()
                .map(holder -> holder.value())
                .anyMatch(r -> r.ingredient().test(new ItemStack(ModItems.FLAME_PEPPER.get()))
                        && r.result().is(ModItems.FLAME_CHILI_POWDER.get()) && r.result().getCount() == 2);
        helper.assertTrue(grinds, "절구: 화염고추 -> 화염고춧가루 2");
        helper.succeed();
    }
}
