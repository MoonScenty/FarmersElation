package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 야생 작물 월드 생성 테스트. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorldgenGameTests {
    private static final String FIELD = "empty_13x3x13";
    private static final int SIZE = 13;

    private WorldgenGameTests() {
    }

    /** 덤불 기능을 잔디밭 가운데에 직접 돌리면 야생 마늘이 심긴다. */
    @GameTest(template = FIELD)
    public static void wildGarlicPatchPlantsOnGrass(GameTestHelper helper) {
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        ServerLevel level = helper.getLevel();
        ConfiguredFeature<?, ?> patch = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, FarmersElation.id("patch_wild_garlic")));
        boolean placed = patch.place(level, level.getChunkSource().getGenerator(), level.random,
                helper.absolutePos(new BlockPos(SIZE / 2, 1, SIZE / 2)));
        helper.assertTrue(placed, "덤불 기능이 아무것도 놓지 않았다");

        int wild = count(helper, ModBlocks.WILD_GARLIC.get());
        helper.assertTrue(wild > 0, "야생 마늘이 하나도 심기지 않았다");
        helper.succeed();
    }

    /** 바이옴 수정자가 서버 시작 때 각 작물의 대표 바이옴에 생성 규칙을 넣었는지. */
    @GameTest(template = FIELD)
    public static void wildCropsAreAddedToTheirBiomes(GameTestHelper helper) {
        Map<ResourceKey<Biome>, String> expected = Map.of(
                Biomes.FOREST, "patch_wild_garlic",
                Biomes.SAVANNA, "patch_wild_chili_pepper",
                Biomes.PLAINS, "patch_wild_corn",
                Biomes.SUNFLOWER_PLAINS, "patch_wild_barley",
                Biomes.RIVER, "patch_wild_soybean",
                Biomes.FLOWER_FOREST, "patch_wild_strawberry");
        expected.forEach((biome, feature) -> helper.assertTrue(hasFeature(helper, biome, feature),
                biome.location() + " 바이옴에 " + feature + "가 없다"));
        // 야생 포도 덤불: 품종마다 다른 바이옴.
        Map<ResourceKey<Biome>, String> grapes = Map.of(
                Biomes.PLAINS, "patch_wild_red_grape",
                Biomes.BIRCH_FOREST, "patch_wild_white_grape",
                Biomes.DARK_FOREST, "patch_wild_black_grape",
                Biomes.CHERRY_GROVE, "patch_wild_pink_grape",
                Biomes.MEADOW, "patch_wild_muscat_grape",
                Biomes.JUNGLE, "patch_wild_golden_grape",
                Biomes.SNOWY_TAIGA, "patch_wild_frost_grape",
                Biomes.TAIGA, "patch_wild_wild_grape");
        grapes.forEach((biome, feature) -> helper.assertTrue(hasFeature(helper, biome, feature),
                biome.location() + " 바이옴에 " + feature + "가 없다"));
        // 네더 작물: 네더 황무지와 현무암 삼각주.
        for (String feature : List.of("patch_wild_flame_pepper", "patch_wild_ash_wheat", "patch_wild_golden_root")) {
            helper.assertTrue(hasFeature(helper, Biomes.NETHER_WASTES, feature), "네더 황무지에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_magma_tomato", "patch_wild_ash_potato")) {
            helper.assertTrue(hasFeature(helper, Biomes.BASALT_DELTAS, feature), "현무암 삼각주에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_crimson_apple", "patch_wild_blood_onion")) {
            helper.assertTrue(hasFeature(helper, Biomes.CRIMSON_FOREST, feature), "진홍빛 숲에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_blaze_corn", "patch_wild_infernal_date", "patch_wild_infernal_pumpkin")) {
            helper.assertTrue(hasFeature(helper, Biomes.NETHER_WASTES, feature), "네더 황무지에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_ash_mushroom", "patch_wild_lava_melon")) {
            helper.assertTrue(hasFeature(helper, Biomes.BASALT_DELTAS, feature), "현무암 삼각주에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_soul_carrot", "patch_wild_soul_berry", "patch_wild_ghost_mushroom")) {
            helper.assertTrue(hasFeature(helper, Biomes.SOUL_SAND_VALLEY, feature), "영혼 모래 골짜기에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_warped_cucumber", "patch_wild_warped_cabbage", "patch_wild_blue_flame_pepper")) {
            helper.assertTrue(hasFeature(helper, Biomes.WARPED_FOREST, feature), "뒤틀린 숲에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_chorus_tomato", "patch_wild_starlight_wheat")) {
            helper.assertTrue(hasFeature(helper, Biomes.END_HIGHLANDS, feature), "엔드 고지에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_moonlight_carrot", "patch_wild_ender_pepper")) {
            helper.assertTrue(hasFeature(helper, Biomes.END_MIDLANDS, feature), "엔드 중부에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_void_rice", "patch_wild_void_berry", "patch_wild_void_mushroom")) {
            helper.assertTrue(hasFeature(helper, Biomes.END_BARRENS, feature), "엔드 불모지에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_starlight_strawberry", "patch_wild_galaxy_mushroom", "patch_wild_starflower_herb")) {
            helper.assertTrue(hasFeature(helper, Biomes.END_HIGHLANDS, feature), "엔드 고지에 " + feature + "가 없다");
        }
        helper.assertTrue(hasFeature(helper, Biomes.END_MIDLANDS, "patch_wild_moonlight_berry"), "엔드 중부에 달빛베리가 없다");
        for (String feature : List.of("patch_wild_gravity_pumpkin", "patch_wild_crystal_lotus_root")) {
            helper.assertTrue(hasFeature(helper, Biomes.END_MIDLANDS, feature), "엔드 중부에 " + feature + "가 없다");
        }
        for (String feature : List.of("patch_wild_starlight_melon", "patch_wild_dragon_berry")) {
            helper.assertTrue(hasFeature(helper, Biomes.END_HIGHLANDS, feature), "엔드 고지에 " + feature + "가 없다");
        }
        helper.assertFalse(hasFeature(helper, Biomes.DESERT, "patch_wild_corn"), "사막에 옥수수가 들어가면 안 된다");
        helper.assertFalse(hasFeature(helper, Biomes.DESERT, "patch_wild_red_grape"), "사막에 포도가 들어가면 안 된다");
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
            for (int z = 0; z < SIZE; z++) {
                if (helper.getBlockState(new BlockPos(x, 1, z)).is(block)) {
                    count++;
                }
            }
        }
        return count;
    }
}
