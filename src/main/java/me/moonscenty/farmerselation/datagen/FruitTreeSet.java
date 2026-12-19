package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.world.ModTreeFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 데이터 생성용 과일나무 묶음: 열매 잎, 묘목, 열매, 나무 모양 키, 바탕 나무, 한 번에 따는 열매 수.
 *
 * @param name       이름 (apple → 배치 apple_tree, 바이옴 태그 spawns_apple_tree)
 * @param shape      줄기·잎을 빌려 오는 바닐라 나무와 그 모양
 * @param minHarvest 익은 잎 하나를 딸 때 최소 열매 수 (행운 전)
 * @param maxHarvest 최대 열매 수 (행운 전)
 */
record FruitTreeSet(String name, Supplier<FruitLeavesBlock> leaves, Supplier<? extends Block> sapling,
                    Supplier<? extends Item> fruit, ResourceKey<ConfiguredFeature<?, ?>> tree, Shape shape,
                    int minHarvest, int maxHarvest) {

    static final List<FruitTreeSet> ALL = List.of(
            new FruitTreeSet("apple", ModBlocks.APPLE_LEAVES, ModBlocks.APPLE_SAPLING, () -> Items.APPLE,
                    ModTreeFeatures.APPLE_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("orange", ModBlocks.ORANGE_LEAVES, ModBlocks.ORANGE_SAPLING, ModItems.ORANGE,
                    ModTreeFeatures.ORANGE_TREE, Shape.OAK, 1, 2),
            // 올리브는 작은 열매라 한 번에 더 많이 딴다 (압착기에 4개가 든다).
            new FruitTreeSet("olive", ModBlocks.OLIVE_LEAVES, ModBlocks.OLIVE_SAPLING, ModItems.OLIVE,
                    ModTreeFeatures.OLIVE_TREE, Shape.ACACIA, 2, 3),
            new FruitTreeSet("lemon", ModBlocks.LEMON_LEAVES, ModBlocks.LEMON_SAPLING, ModItems.LEMON,
                    ModTreeFeatures.LEMON_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("peach", ModBlocks.PEACH_LEAVES, ModBlocks.PEACH_SAPLING, ModItems.PEACH,
                    ModTreeFeatures.PEACH_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("pear", ModBlocks.PEAR_LEAVES, ModBlocks.PEAR_SAPLING, ModItems.PEAR,
                    ModTreeFeatures.PEAR_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("lime", ModBlocks.LIME_LEAVES, ModBlocks.LIME_SAPLING, ModItems.LIME,
                    ModTreeFeatures.LIME_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("plum", ModBlocks.PLUM_LEAVES, ModBlocks.PLUM_SAPLING, ModItems.PLUM,
                    ModTreeFeatures.PLUM_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("persimmon", ModBlocks.PERSIMMON_LEAVES, ModBlocks.PERSIMMON_SAPLING, ModItems.PERSIMMON,
                    ModTreeFeatures.PERSIMMON_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("pomegranate", ModBlocks.POMEGRANATE_LEAVES, ModBlocks.POMEGRANATE_SAPLING, ModItems.POMEGRANATE,
                    ModTreeFeatures.POMEGRANATE_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("mango", ModBlocks.MANGO_LEAVES, ModBlocks.MANGO_SAPLING, ModItems.MANGO,
                    ModTreeFeatures.MANGO_TREE, Shape.OAK, 1, 2),
            new FruitTreeSet("almond", ModBlocks.ALMOND_LEAVES, ModBlocks.ALMOND_SAPLING, ModItems.ALMOND,
                    ModTreeFeatures.ALMOND_TREE, Shape.OAK, 2, 3),
            new FruitTreeSet("walnut", ModBlocks.WALNUT_LEAVES, ModBlocks.WALNUT_SAPLING, ModItems.WALNUT,
                    ModTreeFeatures.WALNUT_TREE, Shape.OAK, 2, 3),
            new FruitTreeSet("chestnut", ModBlocks.CHESTNUT_LEAVES, ModBlocks.CHESTNUT_SAPLING, ModItems.CHESTNUT,
                    ModTreeFeatures.CHESTNUT_TREE, Shape.OAK, 2, 3),
            new FruitTreeSet("banana", ModBlocks.BANANA_LEAVES, ModBlocks.BANANA_SAPLING, ModItems.BANANA,
                    ModTreeFeatures.BANANA_TREE, Shape.JUNGLE, 2, 3),
            new FruitTreeSet("coconut", ModBlocks.COCONUT_LEAVES, ModBlocks.COCONUT_SAPLING, ModItems.COCONUT,
                    ModTreeFeatures.COCONUT_TREE, Shape.PALM, 1, 2),
            new FruitTreeSet("green_plum", ModBlocks.GREEN_PLUM_LEAVES, ModBlocks.GREEN_PLUM_SAPLING, ModItems.GREEN_PLUM,
                    ModTreeFeatures.GREEN_PLUM_TREE, Shape.OAK, 2, 3),
            // 체리도 작은 열매라 한 번에 더 딴다.
            new FruitTreeSet("cherry", ModBlocks.CHERRY_LEAVES, ModBlocks.CHERRY_SAPLING, ModItems.CHERRY,
                    ModTreeFeatures.CHERRY_TREE, Shape.CHERRY, 2, 3),
            // 엔드 과일나무 (설계 문서 7.3): 수정나무 원목·잎으로 서고, 엔드 돌 위에 난다.
            new FruitTreeSet("void_apple", ModBlocks.VOID_APPLE_LEAVES, ModBlocks.VOID_APPLE_SAPLING, ModItems.VOID_APPLE,
                    ModTreeFeatures.VOID_APPLE_TREE, Shape.CRYSTAL, 1, 2),
            new FruitTreeSet("starlight_apple", ModBlocks.STARLIGHT_APPLE_LEAVES, ModBlocks.STARLIGHT_APPLE_SAPLING,
                    ModItems.STARLIGHT_APPLE, ModTreeFeatures.STARLIGHT_APPLE_TREE, Shape.CRYSTAL, 1, 2)
    );

    /**
     * 줄기·잎을 빌려 오는 바닐라 나무. 열매 잎 0단계의 모습과 나무에 섞이는 일반 잎도 이 잎이다.
     * OAK은 바닐라 참나무 모양, ACACIA는 바닐라 아카시아를 낮고 작게 줄인 모양 (갈라진 줄기, 납작한 수관).
     * JUNGLE은 참나무 모양의 작은 정글나무 (바나나). PALM은 곧고 긴 정글나무 줄기 꼭대기에만 납작한 잎이 얹힌 야자 (코코넛).
     * CHERRY는 바닐라 벚나무를 조금 줄인 모양 (가지가 옆으로 뻗고 끝마다 넓은 분홍 수관). 벚나무 잎은 바이옴 색을
     * 입히지 않으므로 이 모양의 열매 잎도 색을 입히지 않는다 ({@link #tinted}).
     * CRYSTAL은 엔드의 수정나무 (참나무보다 한두 칸 큰 줄기, 둥근 잎). 색을 입히지 않고, 엔드 돌 위에만 난다 ({@link #end}).
     */
    enum Shape {
        OAK(() -> Blocks.OAK_LOG, () -> Blocks.OAK_LEAVES),
        JUNGLE(() -> Blocks.JUNGLE_LOG, () -> Blocks.JUNGLE_LEAVES),
        PALM(() -> Blocks.JUNGLE_LOG, () -> Blocks.JUNGLE_LEAVES),
        ACACIA(() -> Blocks.ACACIA_LOG, () -> Blocks.ACACIA_LEAVES),
        CHERRY(() -> Blocks.CHERRY_LOG, () -> Blocks.CHERRY_LEAVES),
        CRYSTAL(() -> ModBlocks.CRYSTAL_LOG.get(), () -> ModBlocks.CRYSTAL_LEAVES.get());

        private final Supplier<Block> log;
        private final Supplier<Block> baseLeaves;

        Shape(Supplier<Block> log, Supplier<Block> baseLeaves) {
            this.log = log;
            this.baseLeaves = baseLeaves;
        }

        Block log() {
            return log.get();
        }

        Block baseLeaves() {
            return baseLeaves.get();
        }

        /** 바탕 잎에 바이옴 잎 색을 입히는지. */
        boolean tinted() {
            return this == OAK || this == JUNGLE || this == PALM || this == ACACIA;
        }

        /** 엔드 나무인지 (엔드 돌 위에 나고, 서면 밑땅이 엔드 돌이 된다). */
        boolean end() {
            return this == CRYSTAL;
        }
    }

    ResourceKey<PlacedFeature> placedFeature() {
        return ResourceKey.create(Registries.PLACED_FEATURE, FarmersElation.id(name + "_tree"));
    }

    ResourceKey<BiomeModifier> biomeModifier() {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, FarmersElation.id(name + "_tree"));
    }

    TagKey<Biome> biomeTag() {
        return TagKey.create(Registries.BIOME, FarmersElation.id("spawns_" + name + "_tree"));
    }
}
