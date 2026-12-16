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
            // 체리도 작은 열매라 한 번에 더 딴다.
            new FruitTreeSet("cherry", ModBlocks.CHERRY_LEAVES, ModBlocks.CHERRY_SAPLING, ModItems.CHERRY,
                    ModTreeFeatures.CHERRY_TREE, Shape.CHERRY, 2, 3)
    );

    /**
     * 줄기·잎을 빌려 오는 바닐라 나무. 열매 잎 0단계의 모습과 나무에 섞이는 일반 잎도 이 잎이다.
     * OAK은 바닐라 참나무 모양, ACACIA는 바닐라 아카시아를 낮고 작게 줄인 모양 (갈라진 줄기, 납작한 수관).
     * CHERRY는 바닐라 벚나무를 조금 줄인 모양 (가지가 옆으로 뻗고 끝마다 넓은 분홍 수관). 벚나무 잎은 바이옴 색을
     * 입히지 않으므로 이 모양의 열매 잎도 색을 입히지 않는다 ({@link #tinted}).
     */
    enum Shape {
        OAK(Blocks.OAK_LOG, Blocks.OAK_LEAVES),
        ACACIA(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES),
        CHERRY(Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES);

        final Block log;
        final Block baseLeaves;

        Shape(Block log, Block baseLeaves) {
            this.log = log;
            this.baseLeaves = baseLeaves;
        }

        /** 바탕 잎에 바이옴 잎 색을 입히는지. */
        boolean tinted() {
            return this != CHERRY;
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
