package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.RichSoulSoilBlock;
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
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

/** 영혼 작물: 영혼당근·영혼베리·유령버섯은 비옥한 영혼 흙에서 영혼 기운이 남았을 때만 자라고, 영혼 비료만 듣는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SoulCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();
    private static final BlockPos ROOF = CROP.above();

    /** 작물, 심는 것(= 수확물), 다 자랐을 때 밝기. */
    private record Crop(Supplier<? extends FourStageCropBlock> block, Supplier<? extends Item> seed, int light) {
    }

    private static final List<Crop> CROPS = List.of(
            new Crop(ModBlocks.SOUL_CARROT_CROP, ModItems.SOUL_CARROT, 0),
            new Crop(ModBlocks.SOUL_BERRY_CROP, ModItems.SOUL_BERRY, 7),
            new Crop(ModBlocks.GHOST_MUSHROOM_CROP, ModItems.GHOST_MUSHROOM, 5));

    private SoulCropGameTests() {
    }

    private static BlockState soulSoil(int soul) {
        return ModBlocks.RICH_SOUL_SOIL.get().defaultBlockState().setValue(RichSoulSoilBlock.SOUL, soul);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 비옥한 영혼 흙에만 심긴다. 영혼 흙·영혼 모래·화산 토양·진홍빛 경작지에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulCropsPlantOnlyOnRichSoulSoil(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        for (Crop crop : CROPS) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(crop.seed().get(), 2));
            for (Block wrong : List.of(Blocks.SOUL_SOIL, Blocks.SOUL_SAND, ModBlocks.VOLCANIC_SOIL.get(), ModBlocks.CRIMSON_FARMLAND.get())) {
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, wrong);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockNotPresent(crop.block().get(), CROP);
            }
            helper.setBlock(SOIL, ModBlocks.RICH_SOUL_SOIL.get());
            helper.useBlock(SOIL, player, top);
            helper.assertBlockPresent(crop.block().get(), CROP);
            helper.assertTrue(player.getMainHandItem().getCount() == 1, crop.seed().get() + " 하나가 쓰인다");
        }
        helper.succeed();
    }

    /** 네더 온실 유리 아래에서, 영혼 기운이 빠진 흙에서는 안 자라고 찬 흙에서는 다 자란다. 자랄수록 밝아진다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulCropsGrowOnlyWithSoulAndGlow(GameTestHelper helper) {
        helper.setBlock(ROOF, ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        for (Crop crop : CROPS) {
            helper.setBlock(SOIL, soulSoil(0));
            helper.setBlock(CROP, crop.block().get());
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
            helper.assertTrue(helper.getBlockState(CROP).getLightEmission() == 0, "어린 작물은 빛나지 않는다");

            helper.setBlock(SOIL, soulSoil(RichSoulSoilBlock.MAX_SOUL));
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
            int light = helper.getBlockState(CROP).getLightEmission();
            helper.assertTrue(light == crop.light(), crop.block().get() + " 다 자란 밝기 " + crop.light() + ": " + light);
        }
        helper.succeed();
    }

    /** 다 자라면 수확물을 여럿, 덜 자라면 심은 것 하나만. */
    @GameTest(template = "empty_5x4x5")
    public static void soulCropsHarvest(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(CROP);
        helper.setBlock(SOIL, soulSoil(RichSoulSoilBlock.MAX_SOUL));
        for (Crop crop : CROPS) {
            FourStageCropBlock block = crop.block().get();
            List<ItemStack> ripe = Block.getDrops(block.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
            int count = ripe.stream().filter(s -> s.is(crop.seed().get())).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(count >= 2, "다 자라면 둘 이상: " + ripe);
            List<ItemStack> young = Block.getDrops(block.defaultBlockState(), helper.getLevel(), abs, null);
            helper.assertTrue(young.size() == 1 && young.get(0).is(crop.seed().get()), "덜 자라면 하나: " + young);
        }
        helper.succeed();
    }

    /** 야생 영혼 작물은 영혼 모래·영혼 흙 위에만 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildSoulCropsGrowOnSoulBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos above = helper.absolutePos(CROP);
        for (Block wild : List.of(ModBlocks.WILD_SOUL_CARROT.get(), ModBlocks.WILD_SOUL_BERRY.get(), ModBlocks.WILD_GHOST_MUSHROOM.get())) {
            for (Block ok : List.of(Blocks.SOUL_SAND, Blocks.SOUL_SOIL)) {
                helper.setBlock(SOIL, ok);
                helper.assertTrue(wild.defaultBlockState().canSurvive(level, above), wild + "은 " + ok + " 위에 선다");
            }
            helper.setBlock(SOIL, Blocks.NETHERRACK);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 네더랙 위에 못 선다");
        }
        helper.succeed();
    }

    /** 영혼 비료는 영혼 작물에 듣고 마그마 비료·뼛가루는 안 듣는다. 영혼 비료는 화염고추에 안 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulFertilizerOnlyForSoulCrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.setBlock(ROOF, ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, soulSoil(RichSoulSoilBlock.MAX_SOUL));
        helper.setBlock(CROP, ModBlocks.SOUL_CARROT_CROP.get());
        helper.assertFalse(BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, crop), "뼛가루는 안 듣는다");
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.MAGMA_FERTILIZER.get()), level, crop),
                "마그마 비료는 영혼 작물에 안 듣는다");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SOUL_FERTILIZER.get(), 3));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(crop), Direction.UP, crop, false);
        helper.useBlock(CROP, player, hit);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 1);
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "영혼 비료 하나를 쓴다");

        helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.SOUL_FERTILIZER.get()), level, crop),
                "영혼 비료는 화염고추에 안 듣는다");
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.MAGMA_FERTILIZER.get()), level, crop),
                "마그마 비료는 화염고추에 듣는다");

        helper.assertTrue(ModBlocks.SOUL_GRAPE_VINE.get().soulCrop(), "영혼포도는 영혼 계열");
        helper.assertFalse(ModBlocks.CRIMSON_GRAPE_VINE.get().soulCrop(), "진홍포도는 영혼 계열이 아니다");
        helper.succeed();
    }

    private static ItemStack craft(ServerLevel level, int width, int height, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(width, height, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 영혼 비료 (영혼 모래 + 뼛가루 → 2), 영혼베리 → 영혼 설탕, 영혼베리 파이와 조각. */
    @GameTest(template = "empty_5x4x5")
    public static void soulCropRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack fertilizer = craft(level, 2, 1, List.of(new ItemStack(Items.SOUL_SAND), new ItemStack(Items.BONE_MEAL)));
        helper.assertTrue(fertilizer.is(ModItems.SOUL_FERTILIZER.get()) && fertilizer.getCount() == 2, "영혼 비료 2: " + fertilizer);

        boolean grinds = level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get()).stream()
                .map(holder -> holder.value())
                .anyMatch(r -> r.ingredient().test(new ItemStack(ModItems.SOUL_BERRY.get()))
                        && r.result().is(ModItems.SOUL_SUGAR.get()));
        helper.assertTrue(grinds, "절구: 영혼베리 -> 영혼 설탕");

        ItemStack wheat = new ItemStack(Items.WHEAT);
        ItemStack berry = new ItemStack(ModItems.SOUL_BERRY.get());
        ItemStack sugar = new ItemStack(ModItems.SOUL_SUGAR.get());
        ItemStack pie = craft(level, 3, 3, List.of(wheat, wheat, wheat, berry, berry, berry, sugar,
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get()), sugar));
        helper.assertTrue(pie.is(ModItems.SOUL_BERRY_PIE.get()), "영혼베리 파이: " + pie);
        ItemStack slice = new ItemStack(ModItems.SOUL_BERRY_PIE_SLICE.get());
        ItemStack back = craft(level, 2, 2, List.of(slice, slice, slice, slice));
        helper.assertTrue(back.is(ModItems.SOUL_BERRY_PIE.get()), "조각 넷 -> 파이: " + back);
        helper.assertTrue(level.getRecipeManager().byKey(FarmersElation.id("cutting/soul_berry_pie")).isPresent(), "칼로 자르는 레시피");
        helper.succeed();
    }
}
