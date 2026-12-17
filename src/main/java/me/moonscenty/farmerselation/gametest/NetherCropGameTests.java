package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 네더 작물 2차 묶음 (마그마 토마토, 잿빛 감자, 재밀, 황금뿌리): 화염고추처럼 달궈진 화산 토양에서만 자란다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();

    /** 작물, 심는 아이템, 수확물. 잿빛 감자·황금뿌리는 수확물을 그대로 심는다. */
    private record Crop(Supplier<? extends FourStageCropBlock> block, Supplier<? extends Item> seed, Supplier<? extends Item> product) {
    }

    private static final List<Crop> CROPS = List.of(
            new Crop(ModBlocks.MAGMA_TOMATO_CROP, ModItems.MAGMA_TOMATO_SEEDS, ModItems.MAGMA_TOMATO),
            new Crop(ModBlocks.ASH_POTATO_CROP, ModItems.ASH_POTATO, ModItems.ASH_POTATO),
            new Crop(ModBlocks.ASH_WHEAT_CROP, ModItems.ASH_WHEAT_SEEDS, ModItems.ASH_WHEAT),
            new Crop(ModBlocks.GOLDEN_ROOT_CROP, ModItems.GOLDEN_ROOT, ModItems.GOLDEN_ROOT));

    private NetherCropGameTests() {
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

    /** 넷 다 화산 토양 윗면에만 심긴다. 경작지에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherCropsPlantOnlyOnVolcanicSoil(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        for (Crop crop : CROPS) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(crop.seed().get(), 2));
            helper.setBlock(CROP, Blocks.AIR);
            helper.setBlock(SOIL, Blocks.FARMLAND);
            helper.useBlock(SOIL, player, top);
            helper.assertBlockNotPresent(crop.block().get(), CROP);

            helper.setBlock(SOIL, soil(0));
            helper.useBlock(SOIL, player, top);
            helper.assertBlockPresent(crop.block().get(), CROP);
            helper.assertTrue(player.getMainHandItem().getCount() == 1, crop.seed().get() + " 하나가 쓰인다");
        }
        helper.succeed();
    }

    /** 네더 온실 유리 아래에서, 식은 땅에서는 안 자라고 달궈진 땅에서는 다 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherCropsGrowOnlyOnHeatedSoil(GameTestHelper helper) {
        helper.setBlock(CROP.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        for (Crop crop : CROPS) {
            helper.setBlock(SOIL, soil(0));
            helper.setBlock(CROP, crop.block().get());
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

            helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        }
        helper.succeed();
    }

    /** 다 자라면 수확물(씨앗 작물은 씨앗도), 덜 자라면 심은 것 하나만. */
    @GameTest(template = "empty_5x4x5")
    public static void netherCropsHarvest(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
        BlockPos abs = helper.absolutePos(CROP);
        for (Crop crop : CROPS) {
            FourStageCropBlock block = crop.block().get();
            List<ItemStack> ripe = Block.getDrops(block.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.product().get())), "다 자라면 수확물: " + ripe);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.seed().get())), "다 자라면 심을 것도: " + ripe);
            List<ItemStack> young = Block.getDrops(block.defaultBlockState(), helper.getLevel(), abs, null);
            helper.assertTrue(young.size() == 1 && young.get(0).is(crop.seed().get()), "덜 자라면 하나: " + young);
        }
        helper.succeed();
    }

    /** 야생 마그마 토마토·잿빛 감자는 현무암·흑암, 야생 재밀·황금뿌리는 네더랙 위에만 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildNetherCropsGrowOnTheirBiomeFloor(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos above = helper.absolutePos(CROP);
        for (Block wild : List.of(ModBlocks.WILD_MAGMA_TOMATO.get(), ModBlocks.WILD_ASH_POTATO.get())) {
            for (Block floor : List.of(Blocks.BASALT, Blocks.BLACKSTONE)) {
                helper.setBlock(SOIL, floor);
                helper.assertTrue(wild.defaultBlockState().canSurvive(level, above), wild + " on " + floor);
            }
            helper.setBlock(SOIL, Blocks.NETHERRACK);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 네더랙 위에 못 선다");
        }
        for (Block wild : List.of(ModBlocks.WILD_ASH_WHEAT.get(), ModBlocks.WILD_GOLDEN_ROOT.get())) {
            helper.setBlock(SOIL, Blocks.NETHERRACK);
            helper.assertTrue(wild.defaultBlockState().canSurvive(level, above), wild + " on netherrack");
            helper.setBlock(SOIL, Blocks.BASALT);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 현무암 위에 못 선다");
            helper.setBlock(SOIL, Blocks.DIRT);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 흙 위에 못 선다");
        }
        helper.succeed();
    }

    private static ItemStack craft(ServerLevel level, int width, int height, ItemStack... items) {
        CraftingInput grid = CraftingInput.of(width, height, List.of(items));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 씨앗 제작(마그마 토마토 하나로 둘, 재밀 하나로 하나), 재밀 셋으로 재밀빵, 화로에서 잿빛 감자구이. */
    @GameTest(template = "empty_5x4x5")
    public static void netherCropRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack tomatoSeeds = craft(level, 1, 1, new ItemStack(ModItems.MAGMA_TOMATO.get()));
        helper.assertTrue(tomatoSeeds.is(ModItems.MAGMA_TOMATO_SEEDS.get()) && tomatoSeeds.getCount() == 2, "씨앗 둘: " + tomatoSeeds);
        ItemStack wheatSeeds = craft(level, 1, 1, new ItemStack(ModItems.ASH_WHEAT.get()));
        helper.assertTrue(wheatSeeds.is(ModItems.ASH_WHEAT_SEEDS.get()) && wheatSeeds.getCount() == 1, "씨앗 하나: " + wheatSeeds);
        ItemStack wheat = new ItemStack(ModItems.ASH_WHEAT.get());
        ItemStack bread = craft(level, 3, 1, wheat.copy(), wheat.copy(), wheat.copy());
        helper.assertTrue(bread.is(ModItems.ASH_BREAD.get()), "재밀빵: " + bread);

        SingleRecipeInput potato = new SingleRecipeInput(new ItemStack(ModItems.ASH_POTATO.get()));
        ItemStack baked = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, potato, level)
                .map(recipe -> recipe.value().assemble(potato, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(baked.is(ModItems.BAKED_ASH_POTATO.get()), "잿빛 감자구이: " + baked);
        helper.succeed();
    }
}
