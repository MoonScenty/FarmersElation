package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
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

/** 과일나무 (사과·오렌지·올리브·레몬·복숭아·배·체리): 열매 잎의 수확·성장, 묘목이 자란 나무, 월드 생성 바이옴. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FruitTreeGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final int SIZE = 13;

    private FruitTreeGameTests() {
    }

    private static BlockState leaves(FruitLeavesBlock block, int age, boolean persistent) {
        return block.defaultBlockState().setValue(FruitLeavesBlock.AGE, age).setValue(FruitLeavesBlock.PERSISTENT, persistent);
    }

    /** 익은 잎을 우클릭하면 열매가 떨어지고 잎은 0단계로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void harvestRipeLeaves(GameTestHelper helper) {
        helper.setBlock(POS, leaves(ModBlocks.ORANGE_LEAVES.get(), FruitLeavesBlock.MAX_AGE, true));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 0);
        helper.assertItemEntityPresent(ModItems.ORANGE.get(), POS, 2.0);
        helper.succeed();
    }

    /** 덜 익은 잎은 우클릭해도 아무것도 떨어지지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void unripeLeavesCannotBeHarvested(GameTestHelper helper) {
        helper.setBlock(POS, leaves(ModBlocks.APPLE_LEAVES.get(), 2, true));
        helper.useBlock(POS, helper.makeMockPlayer(GameType.SURVIVAL));
        helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 2);
        helper.assertItemEntityNotPresent(Items.APPLE, POS, 2.0);
        helper.succeed();
    }

    /** 나무에 달린 잎은 뼛가루로 한 단계 자라고, 플레이어가 놓은 잎(장식)은 자라지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void onlyTreeLeavesGrow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FruitLeavesBlock block = ModBlocks.APPLE_LEAVES.get();
        BlockState natural = leaves(block, 0, false);
        helper.assertTrue(block.isValidBonemealTarget(level, helper.absolutePos(POS), natural), "나무 잎은 자라야 한다");
        helper.assertTrue(natural.isRandomlyTicking(), "나무 잎은 무작위 틱을 받아야 한다");
        BlockState placed = leaves(block, 0, true);
        helper.assertFalse(block.isValidBonemealTarget(level, helper.absolutePos(POS), placed), "놓은 잎은 자라면 안 된다");
        helper.assertFalse(placed.isRandomlyTicking(), "놓은 잎은 무작위 틱이 필요 없다");
        helper.assertFalse(block.isValidBonemealTarget(level, helper.absolutePos(POS),
                leaves(block, FruitLeavesBlock.MAX_AGE, false)), "다 익은 잎은 더 자라지 않는다");

        helper.setBlock(POS.below(), Blocks.OAK_LOG);
        helper.setBlock(POS, natural);
        block.performBonemeal(level, level.random, helper.absolutePos(POS), natural);
        helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 1);
        helper.succeed();
    }

    /** 오렌지 묘목은 참나무 원목 줄기에 오렌지 열매 잎이 섞인 나무로 자란다. */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void saplingGrowsFruitTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.ORANGE_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.ORANGE_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    /** 올리브 묘목은 아카시아 원목 줄기에 올리브 열매 잎이 섞인 나무로 자란다 (밑동이 늘 묘목 자리에 선다). */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void oliveSaplingGrowsAcaciaShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.OLIVE_SAPLING.get(), Blocks.ACACIA_LOG, ModBlocks.OLIVE_LEAVES.get(),
                Blocks.ACACIA_LEAVES, Blocks.OAK_LEAVES);
    }

    /** 익은 올리브 잎은 한 번에 올리브 2~3개 (행운 없이). */
    @GameTest(template = "empty_5x4x5")
    public static void oliveHarvestGivesTwoToThree(GameTestHelper helper) {
        helper.setBlock(POS, leaves(ModBlocks.OLIVE_LEAVES.get(), FruitLeavesBlock.MAX_AGE, true));
        helper.useBlock(POS, helper.makeMockPlayer(GameType.SURVIVAL));
        int olives = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new AABB(helper.absolutePos(POS)).inflate(2.0)).stream()
                .filter(e -> e.getItem().is(ModItems.OLIVE.get()))
                .mapToInt(e -> e.getItem().getCount()).sum();
        helper.assertTrue(olives >= 2 && olives <= 3, "올리브 2~3개여야 한다: " + olives);
        helper.succeed();
    }

    /** 사과나무는 숲, 오렌지·올리브나무는 사바나에 생성되고, 서로의 바이옴에는 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void fruitTreesAreAddedToTheirBiomes(GameTestHelper helper) {
        helper.assertTrue(hasFeature(helper, Biomes.FOREST, "apple_tree"), "숲에 사과나무가 없다");
        helper.assertTrue(hasFeature(helper, Biomes.SAVANNA, "orange_tree"), "사바나에 오렌지나무가 없다");
        helper.assertFalse(hasFeature(helper, Biomes.SAVANNA, "apple_tree"), "사바나에 사과나무가 있으면 안 된다");
        helper.assertFalse(hasFeature(helper, Biomes.FOREST, "orange_tree"), "숲에 오렌지나무가 있으면 안 된다");
        helper.assertTrue(hasFeature(helper, Biomes.SAVANNA, "olive_tree"), "사바나에 올리브나무가 없다");
        helper.assertFalse(hasFeature(helper, Biomes.FOREST, "olive_tree"), "숲에 올리브나무가 있으면 안 된다");
        helper.succeed();
    }

    /** 나무 모양과 잎 섞기는 무작위라, 정해진 시드 {@value #TREES}개로 키워 결과가 늘 같게 한다. */
    private static final int TREES = 8;

    /**
     * 묘목을 정해진 시드로 {@link #TREES}번 키운다. 나무마다 묘목 자리에 그 원목이 서고, 열매 잎이 섞이고, 다른 나무 잎은 없다.
     * 잎은 바탕 13 : 열매 7로 섞이니 모두 합하면 바탕 잎이 열매 잎보다 많다 (나무 하나로는 가끔 뒤집힌다).
     */
    private static void assertGrowsInto(GameTestHelper helper, SaplingBlock sapling, Block log, Block fruitLeaves,
                                        Block baseLeaves, Block foreignLeaves) {
        BlockPos center = new BlockPos(SIZE / 2, 1, SIZE / 2);
        ServerLevel level = helper.getLevel();
        int fruit = 0;
        int base = 0;
        for (int seed = 0; seed < TREES; seed++) {
            clear(helper);
            helper.setBlock(center.below(), Blocks.DIRT);
            helper.setBlock(center, sapling);
            sapling.advanceTree(level, helper.absolutePos(center),
                    sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1), RandomSource.create(seed));
            helper.assertBlockPresent(log, center);
            int treeFruit = count(helper, fruitLeaves);
            helper.assertTrue(treeFruit > 0, "열매 잎이 없다 (시드 " + seed + "): " + fruitLeaves);
            helper.assertTrue(count(helper, foreignLeaves) == 0, "다른 나무 잎이 섞이면 안 된다: " + foreignLeaves);
            fruit += treeFruit;
            base += count(helper, baseLeaves);
        }
        helper.assertTrue(base > fruit, "바탕 잎이 열매 잎보다 많아야 한다 (바탕 " + base + ", 열매 " + fruit + ")");
        helper.succeed();
    }

    /** 앞서 키운 나무를 지운다 (바닥 위 전부). */
    private static void clear(GameTestHelper helper) {
        for (int x = 0; x < SIZE; x++) {
            for (int y = 1; y < 12; y++) {
                for (int z = 0; z < SIZE; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
        }
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void lemonSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.LEMON_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.LEMON_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void peachSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.PEACH_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.PEACH_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void pearSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.PEAR_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.PEAR_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void limeSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.LIME_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.LIME_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void plumSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.PLUM_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.PLUM_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void persimmonSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.PERSIMMON_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.PERSIMMON_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void pomegranateSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.POMEGRANATE_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.POMEGRANATE_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void mangoSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.MANGO_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.MANGO_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void almondSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.ALMOND_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.ALMOND_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void walnutSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.WALNUT_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.WALNUT_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void chestnutSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.CHESTNUT_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.CHESTNUT_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void bananaSaplingGrowsJungleTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.BANANA_SAPLING.get(), Blocks.JUNGLE_LOG, ModBlocks.BANANA_LEAVES.get(),
                Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES);
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void coconutSaplingGrowsPalmTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.COCONUT_SAPLING.get(), Blocks.JUNGLE_LOG, ModBlocks.COCONUT_LEAVES.get(),
                Blocks.JUNGLE_LEAVES, Blocks.OAK_LEAVES);
    }

    /** 계피 묘목은 계피나무 원목과 계피나무 잎으로만 된 나무로 자라고, 껍질을 모두 벗겨도 잎은 원목에 붙어 있다. */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void cinnamonSaplingGrowsCinnamonTree(GameTestHelper helper) {
        BlockPos center = new BlockPos(SIZE / 2, 1, SIZE / 2);
        ServerLevel level = helper.getLevel();
        SaplingBlock sapling = ModBlocks.CINNAMON_SAPLING.get();
        helper.setBlock(center.below(), Blocks.DIRT);
        helper.setBlock(center, sapling);
        sapling.advanceTree(level, helper.absolutePos(center), sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1), RandomSource.create(1));
        helper.assertBlockPresent(ModBlocks.CINNAMON_LOG.get(), center);
        int logs = count(helper, ModBlocks.CINNAMON_LOG.get());
        helper.assertTrue(logs >= 5 && logs <= 7, "원목 5~7: " + logs);
        helper.assertTrue(count(helper, ModBlocks.CINNAMON_LEAVES.get()) > 20, "잎");
        helper.assertTrue(count(helper, Blocks.JUNGLE_LEAVES) == 0 && count(helper, Blocks.OAK_LEAVES) == 0, "다른 나무 잎은 없다");
        helper.assertTrue(ModBlocks.STRIPPED_CINNAMON_LOG.get().defaultBlockState().is(net.minecraft.tags.BlockTags.LOGS), "벗겨도 잎이 아는 원목");
        helper.succeed();
    }

    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void greenPlumSaplingGrowsOakShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.GREEN_PLUM_SAPLING.get(), Blocks.OAK_LOG, ModBlocks.GREEN_PLUM_LEAVES.get(),
                Blocks.OAK_LEAVES, Blocks.CHERRY_LEAVES);
    }

    /** 코코넛 묘목은 모래에도 심기지만 다른 묘목은 모래에 못 심는다. */
    @GameTest(template = "empty_5x4x5")
    public static void coconutSaplingSurvivesOnSand(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.SAND);
        helper.assertTrue(ModBlocks.COCONUT_SAPLING.get().defaultBlockState().canSurvive(helper.getLevel(), pos), "모래에 코코넛");
        helper.assertFalse(ModBlocks.BANANA_SAPLING.get().defaultBlockState().canSurvive(helper.getLevel(), pos), "모래에 바나나");
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.GRASS_BLOCK);
        helper.assertTrue(ModBlocks.COCONUT_SAPLING.get().defaultBlockState().canSurvive(helper.getLevel(), pos), "잔디에 코코넛");
        helper.succeed();
    }

    /** 체리 묘목은 벚나무 원목에 분홍 벚나무 잎과 체리 열매 잎이 섞인 나무로 자란다. */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void cherrySaplingGrowsCherryShapedTree(GameTestHelper helper) {
        assertGrowsInto(helper, ModBlocks.CHERRY_SAPLING.get(), Blocks.CHERRY_LOG, ModBlocks.CHERRY_LEAVES.get(),
                Blocks.CHERRY_LEAVES, Blocks.OAK_LEAVES);
    }

    /** 익은 체리 잎은 한 번에 체리 2~3개, 아몬드·호두·밤·바나나·매실도 2~3개, 레몬·복숭아·배·라임·자두·감·석류·망고·코코넛은 1~2개 (행운 없이). */
    @GameTest(template = "empty_5x4x5")
    public static void newFruitHarvestCounts(GameTestHelper helper) {
        record Case(FruitLeavesBlock leaves, net.minecraft.world.item.Item fruit, int min, int max) {
        }
        for (Case c : java.util.List.of(new Case(ModBlocks.CHERRY_LEAVES.get(), ModItems.CHERRY.get(), 2, 3),
                new Case(ModBlocks.LEMON_LEAVES.get(), ModItems.LEMON.get(), 1, 2),
                new Case(ModBlocks.PEACH_LEAVES.get(), ModItems.PEACH.get(), 1, 2),
                new Case(ModBlocks.PEAR_LEAVES.get(), ModItems.PEAR.get(), 1, 2),
                new Case(ModBlocks.LIME_LEAVES.get(), ModItems.LIME.get(), 1, 2),
                new Case(ModBlocks.PLUM_LEAVES.get(), ModItems.PLUM.get(), 1, 2),
                new Case(ModBlocks.PERSIMMON_LEAVES.get(), ModItems.PERSIMMON.get(), 1, 2),
                new Case(ModBlocks.POMEGRANATE_LEAVES.get(), ModItems.POMEGRANATE.get(), 1, 2),
                new Case(ModBlocks.MANGO_LEAVES.get(), ModItems.MANGO.get(), 1, 2),
                new Case(ModBlocks.ALMOND_LEAVES.get(), ModItems.ALMOND.get(), 2, 3),
                new Case(ModBlocks.WALNUT_LEAVES.get(), ModItems.WALNUT.get(), 2, 3),
                new Case(ModBlocks.CHESTNUT_LEAVES.get(), ModItems.CHESTNUT.get(), 2, 3),
                new Case(ModBlocks.BANANA_LEAVES.get(), ModItems.BANANA.get(), 2, 3),
                new Case(ModBlocks.COCONUT_LEAVES.get(), ModItems.COCONUT.get(), 1, 2),
                new Case(ModBlocks.GREEN_PLUM_LEAVES.get(), ModItems.GREEN_PLUM.get(), 2, 3))) {
            helper.setBlock(POS, leaves(c.leaves(), FruitLeavesBlock.MAX_AGE, true));
            helper.useBlock(POS, helper.makeMockPlayer(GameType.SURVIVAL));
            helper.assertBlockProperty(POS, FruitLeavesBlock.AGE, 0);
            var drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2.0));
            int n = drops.stream().filter(e -> e.getItem().is(c.fruit())).mapToInt(e -> e.getItem().getCount()).sum();
            helper.assertTrue(n >= c.min() && n <= c.max(), c.fruit() + " 개수: " + n);
            drops.forEach(ItemEntity::discard);
        }
        helper.succeed();
    }

    /** 배는 숲, 체리·복숭아는 벚나무 숲, 레몬은 사바나. */
    @GameTest(template = "empty_5x4x5")
    public static void newFruitTreesAreAddedToTheirBiomes(GameTestHelper helper) {
        helper.assertTrue(hasFeature(helper, Biomes.FOREST, "pear_tree"), "숲에 배나무가 없다");
        helper.assertTrue(hasFeature(helper, Biomes.CHERRY_GROVE, "cherry_tree"), "벚나무 숲에 체리나무가 없다");
        helper.assertTrue(hasFeature(helper, Biomes.CHERRY_GROVE, "peach_tree"), "벚나무 숲에 복숭아나무가 없다");
        helper.assertTrue(hasFeature(helper, Biomes.SAVANNA, "lemon_tree"), "사바나에 레몬나무가 없다");
        helper.assertFalse(hasFeature(helper, Biomes.FOREST, "cherry_tree"), "숲에 체리나무가 있으면 안 된다");
        helper.assertFalse(hasFeature(helper, Biomes.CHERRY_GROVE, "pear_tree"), "벚나무 숲에 배나무가 있으면 안 된다");
        helper.assertFalse(hasFeature(helper, Biomes.FOREST, "lemon_tree"), "숲에 레몬나무가 있으면 안 된다");
        helper.succeed();
    }

    /** 라임은 정글, 자두는 자작나무 숲, 감은 꽃 숲과 초원, 석류는 사바나 고원과 나무 우거진 악지대. 평원에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void limePlumPersimmonAndPomegranateHaveTheirBiomes(GameTestHelper helper) {
        java.util.Map.<String, java.util.List<ResourceKey<Biome>>>of("lime_tree", java.util.List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE),
                "plum_tree", java.util.List.of(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST),
                "persimmon_tree", java.util.List.of(Biomes.FLOWER_FOREST, Biomes.MEADOW),
                "pomegranate_tree", java.util.List.of(Biomes.SAVANNA_PLATEAU, Biomes.WOODED_BADLANDS)).forEach((tree, biomes) -> {
            for (ResourceKey<Biome> biome : biomes) {
                helper.assertTrue(hasFeature(helper, biome, tree), biome.location() + "에 없다: " + tree);
            }
            helper.assertFalse(hasFeature(helper, Biomes.PLAINS, tree), "평원에 있으면 안 된다: " + tree);
        });
        helper.succeed();
    }

    /** 망고는 듬성한 정글과 대나무 정글, 아몬드는 해바라기 평원과 벚나무 숲, 호두는 어두운 숲, 밤은 숲과 바람 부는 숲. 평원에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void mangoAndNutTreesHaveTheirBiomes(GameTestHelper helper) {
        java.util.Map.<String, java.util.List<ResourceKey<Biome>>>of("mango_tree", java.util.List.of(Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE),
                "almond_tree", java.util.List.of(Biomes.SUNFLOWER_PLAINS, Biomes.CHERRY_GROVE),
                "walnut_tree", java.util.List.of(Biomes.DARK_FOREST),
                "chestnut_tree", java.util.List.of(Biomes.FOREST, Biomes.WINDSWEPT_FOREST)).forEach((tree, biomes) -> {
            for (ResourceKey<Biome> biome : biomes) {
                helper.assertTrue(hasFeature(helper, biome, tree), biome.location() + "에 없다: " + tree);
            }
            helper.assertFalse(hasFeature(helper, Biomes.PLAINS, tree), "평원에 있으면 안 된다: " + tree);
        });
        helper.succeed();
    }

    /** 매실은 벚나무 숲과 초원. 평원에는 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void greenPlumTreesGrowInCherryGrovesAndMeadows(GameTestHelper helper) {
        for (ResourceKey<Biome> biome : java.util.List.of(Biomes.CHERRY_GROVE, Biomes.MEADOW)) {
            helper.assertTrue(hasFeature(helper, biome, "green_plum_tree"), biome.location() + "에 매실나무");
        }
        helper.assertFalse(hasFeature(helper, Biomes.PLAINS, "green_plum_tree"), "평원에는 없다");
        helper.succeed();
    }

    /** 바나나는 정글과 대나무 정글, 코코넛은 해변. */
    @GameTest(template = "empty_5x4x5")
    public static void tropicalTreesHaveTheirBiomes(GameTestHelper helper) {
        for (ResourceKey<Biome> biome : java.util.List.of(Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE)) {
            helper.assertTrue(hasFeature(helper, biome, "banana_tree"), biome.location() + "에 바나나나무");
        }
        helper.assertTrue(hasFeature(helper, Biomes.BEACH, "coconut_tree"), "해변에 코코넛나무");
        helper.assertFalse(hasFeature(helper, Biomes.SNOWY_BEACH, "coconut_tree"), "눈 덮인 해변에는 없다");
        helper.assertFalse(hasFeature(helper, Biomes.PLAINS, "banana_tree") || hasFeature(helper, Biomes.PLAINS, "coconut_tree"), "평원에는 없다");
        helper.succeed();
    }

    /** 계피나무는 정글과 듬성한 정글, 야생 바닐라 덩굴은 정글 세 곳. */
    @GameTest(template = "empty_5x4x5")
    public static void cinnamonAndVanillaHaveTheirBiomes(GameTestHelper helper) {
        for (ResourceKey<Biome> biome : java.util.List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE)) {
            helper.assertTrue(hasFeature(helper, biome, "cinnamon_tree"), biome.location() + "에 계피나무");
        }
        for (ResourceKey<Biome> biome : java.util.List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE)) {
            helper.assertTrue(hasFeature(helper, biome, "wild_vanilla_vine"), biome.location() + "에 바닐라 덩굴");
        }
        helper.assertFalse(hasFeature(helper, Biomes.PLAINS, "cinnamon_tree") || hasFeature(helper, Biomes.PLAINS, "wild_vanilla_vine"), "평원에는 없다");
        helper.succeed();
    }

    private static boolean hasFeature(GameTestHelper helper, ResourceKey<Biome> biome, String feature) {
        ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE, FarmersElation.id(feature));
        Biome value = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(biome);
        return value.getGenerationSettings().features().stream()
                .flatMap(step -> step.stream())
                .anyMatch((Holder<PlacedFeature> holder) -> holder.is(key));
    }

    private static int count(GameTestHelper helper, Block block) {
        int count = 0;
        for (int x = 0; x < SIZE; x++) {
            for (int y = 1; y < 12; y++) {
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
