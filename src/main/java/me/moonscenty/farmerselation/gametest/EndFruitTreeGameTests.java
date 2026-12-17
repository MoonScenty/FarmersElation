package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndSaplingBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ChorusFruitItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 엔드 과일나무 (설계 문서 7.3·8.1): 공허사과나무·별빛사과나무. 묘목은 엔드 토양에만 심고 에너지로 자라며,
 * 수정나무 원목·잎에 열매 잎이 섞인 나무가 된다. 열매 잎은 엔드(또는 엔드 온실)에서만 자라고 엔드 비료만 듣는다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndFruitTreeGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final int SIZE = 13;
    private static final int TREES = 8;

    private EndFruitTreeGameTests() {
    }

    private static BlockState soil(int energy) {
        return ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, energy);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times && level.getBlockState(pos).isRandomlyTicking(); i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 엔드 묘목은 엔드 토양(비옥한 엔드 토양 포함)에만 심긴다. 흙·엔드 돌에는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void endSaplingsPlantOnlyOnEndSoil(GameTestHelper helper) {
        for (SaplingBlock sapling : List.of(ModBlocks.VOID_APPLE_SAPLING.get(), ModBlocks.STARLIGHT_APPLE_SAPLING.get())) {
            for (Block ground : List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.END_STONE, ModBlocks.END_SOIL.get(),
                    ModBlocks.RICH_END_SOIL.get())) {
                helper.setBlock(POS.below(), ground);
                boolean ok = sapling.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(POS));
                boolean expected = ground == ModBlocks.END_SOIL.get() || ground == ModBlocks.RICH_END_SOIL.get();
                helper.assertTrue(ok == expected, sapling + " on " + ground + ": " + ok);
            }
        }
        helper.succeed();
    }

    /** 에너지가 빠진 땅이나 엔드 온실 밖에서는 안 자라고, 뼛가루도 안 듣는다. 둘 다 맞으면 별빛 비료 하나로 나무가 선다. */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void endSaplingNeedsEnergyAndEndClimate(GameTestHelper helper) {
        BlockPos center = new BlockPos(SIZE / 2, 1, SIZE / 2);
        BlockPos glass = center.above(13);
        SaplingBlock sapling = ModBlocks.VOID_APPLE_SAPLING.get();
        BlockPos abs = helper.absolutePos(center);
        ServerLevel level = helper.getLevel();

        helper.setBlock(glass, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.setBlock(center.below(), soil(0));
        helper.setBlock(center, sapling);
        randomTicks(helper, center, 400);
        helper.assertBlockPresent(sapling, center);
        helper.assertFalse(sapling.isValidBonemealTarget(level, abs, level.getBlockState(abs)), "뼛가루는 안 듣는다");
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, abs),
                "에너지 없는 땅에서는 비료도 안 듣는다");

        helper.setBlock(center.below(), soil(EndSoilBlock.MAX_ENERGY));
        helper.setBlock(glass, Blocks.AIR);
        helper.assertFalse(EndSaplingBlock.canGrowHere(level, abs), "엔드 온실 밖에서는 안 자란다");

        helper.setBlock(glass, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.STARLIGHT_FERTILIZER.get()), level, abs),
                "별빛 비료");
        helper.assertBlockPresent(ModBlocks.CRYSTAL_LOG.get(), center);
        helper.assertBlockPresent(Blocks.END_STONE, center.below());
        helper.succeed();
    }

    /** 두 묘목 모두 수정나무 원목에 수정나무 잎과 제 열매 잎이 섞인 나무로 자란다. 밑의 엔드 토양은 엔드 돌이 된다. */
    @GameTest(template = "empty_13x3x13", skyAccess = true, timeoutTicks = 200)
    public static void endSaplingsGrowCrystalTrees(GameTestHelper helper) {
        BlockPos center = new BlockPos(SIZE / 2, 1, SIZE / 2);
        ServerLevel level = helper.getLevel();
        record Tree(SaplingBlock sapling, Block fruit, Block other) {
        }
        for (Tree t : List.of(new Tree(ModBlocks.VOID_APPLE_SAPLING.get(), ModBlocks.VOID_APPLE_LEAVES.get(),
                        ModBlocks.STARLIGHT_APPLE_LEAVES.get()),
                new Tree(ModBlocks.STARLIGHT_APPLE_SAPLING.get(), ModBlocks.STARLIGHT_APPLE_LEAVES.get(),
                        ModBlocks.VOID_APPLE_LEAVES.get()))) {
            int fruit = 0;
            int base = 0;
            for (int seed = 0; seed < TREES; seed++) {
                clear(helper);
                helper.setBlock(center.above(13), ModBlocks.END_GREENHOUSE_GLASS.get());
                helper.setBlock(center.below(), soil(EndSoilBlock.MAX_ENERGY));
                helper.setBlock(center, t.sapling());
                t.sapling().advanceTree(level, helper.absolutePos(center),
                        t.sapling().defaultBlockState().setValue(SaplingBlock.STAGE, 1), RandomSource.create(seed));
                helper.assertBlockPresent(ModBlocks.CRYSTAL_LOG.get(), center);
                helper.assertBlockPresent(Blocks.END_STONE, center.below());
                int treeFruit = count(helper, t.fruit());
                helper.assertTrue(treeFruit > 0, "열매 잎이 없다 (시드 " + seed + "): " + t.fruit());
                helper.assertTrue(count(helper, t.other()) == 0 && count(helper, Blocks.OAK_LEAVES) == 0, "다른 잎이 섞였다");
                fruit += treeFruit;
                base += count(helper, ModBlocks.CRYSTAL_LEAVES.get());
            }
            helper.assertTrue(base > fruit, "바탕 잎이 열매 잎보다 많아야 한다 (바탕 " + base + ", 열매 " + fruit + ")");
        }
        clear(helper);
        helper.succeed();
    }

    /** 나무에 달린 엔드 열매 잎은 엔드 온실 밖에서는 안 자라고, 온실 안에서는 자란다. 뼛가루는 안 듣고 공허 비료가 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void endFruitLeavesNeedEndClimate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        FruitLeavesBlock block = ModBlocks.STARLIGHT_APPLE_LEAVES.get();
        BlockState natural = block.defaultBlockState().setValue(FruitLeavesBlock.DISTANCE, 1);
        helper.setBlock(POS.below(), ModBlocks.CRYSTAL_LOG.get());
        helper.setBlock(POS, natural);
        randomTicks(helper, POS, 300);
        helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 0);
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, abs),
                "온실 밖에서는 비료도 안 듣는다");

        helper.setBlock(POS.above(2), ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.assertFalse(block.isValidBonemealTarget(level, abs, natural), "뼛가루는 안 듣는다");
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, abs), "공허 비료");
        helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 1);
        randomTicks(helper, POS, 300);
        helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, FruitLeavesBlock.MAX_AGE);
        helper.assertTrue(helper.getBlockState(POS).getLightEmission() == 6, "익은 별빛사과 잎은 밝기 6");
        helper.assertBlockPresent(block, POS);
        helper.succeed();
    }

    /** 익은 잎을 따면 열매 1~2개. 공허사과는 코러스 열매처럼 순간이동하는 음식, 별빛사과는 야간 투시. */
    @GameTest(template = "empty_5x4x5")
    public static void endApplesHarvestAndEat(GameTestHelper helper) {
        for (var pair : List.of(List.of(ModBlocks.VOID_APPLE_LEAVES.get(), ModItems.VOID_APPLE.get()),
                List.of(ModBlocks.STARLIGHT_APPLE_LEAVES.get(), ModItems.STARLIGHT_APPLE.get()))) {
            FruitLeavesBlock leaves = (FruitLeavesBlock) pair.get(0);
            var fruit = (net.minecraft.world.item.Item) pair.get(1);
            helper.setBlock(POS, leaves.defaultBlockState().setValue(FruitLeavesBlock.AGE, FruitLeavesBlock.MAX_AGE)
                    .setValue(FruitLeavesBlock.PERSISTENT, true));
            helper.useBlock(POS, helper.makeMockPlayer(GameType.SURVIVAL));
            helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 0);
            var drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2.0));
            int n = drops.stream().filter(e -> e.getItem().is(fruit)).mapToInt(e -> e.getItem().getCount()).sum();
            helper.assertTrue(n >= 1 && n <= 2, fruit + " 개수: " + n);
            drops.forEach(ItemEntity::discard);
        }
        helper.assertTrue(ModItems.VOID_APPLE.get() instanceof ChorusFruitItem, "공허사과는 먹으면 순간이동한다");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(10);
        new ItemStack(ModItems.STARLIGHT_APPLE.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "별빛사과는 야간 투시");
        helper.succeed();
    }

    /** 공허사과나무는 엔드 중부, 별빛사과나무는 엔드 고지에 난다. */
    @GameTest(template = "empty_5x4x5")
    public static void endFruitTreesAreAddedToTheirBiomes(GameTestHelper helper) {
        helper.assertTrue(hasFeature(helper, Biomes.END_MIDLANDS, "void_apple_tree"), "엔드 중부에 공허사과나무가 없다");
        helper.assertTrue(hasFeature(helper, Biomes.END_HIGHLANDS, "starlight_apple_tree"), "엔드 고지에 별빛사과나무가 없다");
        helper.assertFalse(hasFeature(helper, Biomes.END_HIGHLANDS, "void_apple_tree"), "엔드 고지에 공허사과나무가 있으면 안 된다");
        helper.assertFalse(hasFeature(helper, Biomes.FOREST, "starlight_apple_tree"), "숲에 별빛사과나무가 있으면 안 된다");
        helper.succeed();
    }

    private static boolean hasFeature(GameTestHelper helper, ResourceKey<Biome> biome, String feature) {
        ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE, FarmersElation.id(feature));
        Biome value = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(biome);
        return value.getGenerationSettings().features().stream()
                .flatMap(step -> step.stream())
                .anyMatch((Holder<PlacedFeature> holder) -> holder.is(key));
    }

    private static void clear(GameTestHelper helper) {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 1; y < 15; y++) {
                for (int z = 0; z < SIZE; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
        }
    }

    private static int count(GameTestHelper helper, Block block) {
        int count = 0;
        for (int x = 0; x < SIZE; x++) {
            for (int y = 1; y < 13; y++) {
                for (int z = 0; z < SIZE; z++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(block)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }
}
