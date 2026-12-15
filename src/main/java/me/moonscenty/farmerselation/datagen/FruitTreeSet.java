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
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 데이터 생성용 과일나무 묶음: 열매 잎, 묘목, 열매, 나무 모양 키.
 *
 * @param name 이름 (apple → 배치 apple_tree, 바이옴 태그 spawns_apple_tree)
 */
record FruitTreeSet(String name, Supplier<FruitLeavesBlock> leaves, Supplier<? extends Block> sapling,
                    Supplier<? extends Item> fruit, ResourceKey<ConfiguredFeature<?, ?>> tree) {

    static final List<FruitTreeSet> ALL = List.of(
            new FruitTreeSet("apple", ModBlocks.APPLE_LEAVES, ModBlocks.APPLE_SAPLING, () -> Items.APPLE,
                    ModTreeFeatures.APPLE_TREE),
            new FruitTreeSet("orange", ModBlocks.ORANGE_LEAVES, ModBlocks.ORANGE_SAPLING, ModItems.ORANGE,
                    ModTreeFeatures.ORANGE_TREE)
    );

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
