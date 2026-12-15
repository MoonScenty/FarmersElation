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

/** 과일나무 (사과·오렌지·올리브): 열매 잎의 수확·성장, 묘목이 자란 나무, 월드 생성 바이옴. */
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

    /**
     * 오렌지 묘목은 참나무 원목 줄기에 오렌지 열매 잎이 섞인 나무로 자란다.
     * 테스트 틀은 3칸 높이라 천장(방벽)을 열어야 나무가 들어간다.
     */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void saplingGrowsFruitTree(GameTestHelper helper) {
        BlockPos center = new BlockPos(SIZE / 2, 1, SIZE / 2);
        helper.setBlock(center.below(), Blocks.DIRT);
        helper.setBlock(center, ModBlocks.ORANGE_SAPLING.get());
        ServerLevel level = helper.getLevel();
        SaplingBlock sapling = ModBlocks.ORANGE_SAPLING.get();
        sapling.advanceTree(level, helper.absolutePos(center),
                sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1), level.random);

        helper.assertBlockPresent(Blocks.OAK_LOG, center);
        int fruit = count(helper, ModBlocks.ORANGE_LEAVES.get());
        int oak = count(helper, Blocks.OAK_LEAVES);
        helper.assertTrue(fruit > 0, "열매 잎이 없다");
        helper.assertTrue(oak > fruit, "참나무 잎이 열매 잎보다 많아야 한다 (참나무 " + oak + ", 열매 " + fruit + ")");
        helper.succeed();
    }

    /** 올리브 묘목은 아카시아 원목 줄기에 올리브 열매 잎이 섞인 나무로 자란다. */
    @GameTest(template = "empty_13x3x13", skyAccess = true)
    public static void oliveSaplingGrowsAcaciaShapedTree(GameTestHelper helper) {
        BlockPos center = new BlockPos(SIZE / 2, 1, SIZE / 2);
        helper.setBlock(center.below(), Blocks.DIRT);
        helper.setBlock(center, ModBlocks.OLIVE_SAPLING.get());
        ServerLevel level = helper.getLevel();
        SaplingBlock sapling = ModBlocks.OLIVE_SAPLING.get();
        sapling.advanceTree(level, helper.absolutePos(center),
                sapling.defaultBlockState().setValue(SaplingBlock.STAGE, 1), level.random);

        helper.assertBlockPresent(Blocks.ACACIA_LOG, center);
        int fruit = count(helper, ModBlocks.OLIVE_LEAVES.get());
        int acacia = count(helper, Blocks.ACACIA_LEAVES);
        helper.assertTrue(fruit > 0, "올리브 열매 잎이 없다");
        helper.assertTrue(acacia > fruit, "아카시아 잎이 열매 잎보다 많아야 한다 (아카시아 " + acacia + ", 열매 " + fruit + ")");
        helper.assertTrue(count(helper, Blocks.OAK_LEAVES) == 0, "올리브나무에 참나무 잎이 섞이면 안 된다");
        helper.succeed();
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
