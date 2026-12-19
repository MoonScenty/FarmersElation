package me.moonscenty.farmerselation.world;

import java.util.Optional;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/**
 * 과일나무 모양(configured_feature)의 키와, 묘목이 그 모양으로 자라게 하는 TreeGrower.
 * 모양 자체는 데이터 생성(ModWorldgenProvider)이 만든다. 월드에 자연 생성되는 나무와 묘목이 자란 나무가 같다.
 */
public final class ModTreeFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> APPLE_TREE = key("apple_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_TREE = key("orange_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OLIVE_TREE = key("olive_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEMON_TREE = key("lemon_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PEACH_TREE = key("peach_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PEAR_TREE = key("pear_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHERRY_TREE = key("cherry_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LIME_TREE = key("lime_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PLUM_TREE = key("plum_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PERSIMMON_TREE = key("persimmon_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> POMEGRANATE_TREE = key("pomegranate_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGO_TREE = key("mango_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALMOND_TREE = key("almond_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WALNUT_TREE = key("walnut_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHESTNUT_TREE = key("chestnut_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BANANA_TREE = key("banana_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COCONUT_TREE = key("coconut_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREEN_PLUM_TREE = key("green_plum_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CINNAMON_TREE = key("cinnamon_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VOID_APPLE_TREE = key("void_apple_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STARLIGHT_APPLE_TREE = key("starlight_apple_tree");

    public static final TreeGrower APPLE = grower("apple", APPLE_TREE);
    public static final TreeGrower ORANGE = grower("orange", ORANGE_TREE);
    public static final TreeGrower OLIVE = grower("olive", OLIVE_TREE);
    public static final TreeGrower LEMON = grower("lemon", LEMON_TREE);
    public static final TreeGrower PEACH = grower("peach", PEACH_TREE);
    public static final TreeGrower PEAR = grower("pear", PEAR_TREE);
    public static final TreeGrower CHERRY = grower("cherry", CHERRY_TREE);
    public static final TreeGrower LIME = grower("lime", LIME_TREE);
    public static final TreeGrower PLUM = grower("plum", PLUM_TREE);
    public static final TreeGrower PERSIMMON = grower("persimmon", PERSIMMON_TREE);
    public static final TreeGrower POMEGRANATE = grower("pomegranate", POMEGRANATE_TREE);
    public static final TreeGrower MANGO = grower("mango", MANGO_TREE);
    public static final TreeGrower ALMOND = grower("almond", ALMOND_TREE);
    public static final TreeGrower WALNUT = grower("walnut", WALNUT_TREE);
    public static final TreeGrower CHESTNUT = grower("chestnut", CHESTNUT_TREE);
    public static final TreeGrower BANANA = grower("banana", BANANA_TREE);
    public static final TreeGrower COCONUT = grower("coconut", COCONUT_TREE);
    public static final TreeGrower GREEN_PLUM = grower("green_plum", GREEN_PLUM_TREE);
    public static final TreeGrower CINNAMON = grower("cinnamon", CINNAMON_TREE);
    public static final TreeGrower VOID_APPLE = grower("void_apple", VOID_APPLE_TREE);
    public static final TreeGrower STARLIGHT_APPLE = grower("starlight_apple", STARLIGHT_APPLE_TREE);

    private ModTreeFeatures() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, FarmersElation.id(name));
    }

    /** 큰 나무(2x2)나 벌집 변형 없이 한 가지 모양으로만 자란다. */
    private static TreeGrower grower(String name, ResourceKey<ConfiguredFeature<?, ?>> tree) {
        return new TreeGrower(FarmersElation.id(name).toString(), Optional.empty(), Optional.of(tree), Optional.empty());
    }
}
