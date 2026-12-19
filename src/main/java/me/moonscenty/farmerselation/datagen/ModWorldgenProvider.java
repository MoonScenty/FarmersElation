package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import javax.annotation.Nullable;
import java.util.stream.Stream;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FlamePepperCropBlock;
import me.moonscenty.farmerselation.block.NetherWildSoils;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.block.VanillaVineBlock;
import me.moonscenty.farmerselation.world.ModTreeFeatures;
import me.moonscenty.farmerselation.world.WildCropRarityFilter;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.AcaciaFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.CherryFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.CherryTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import me.moonscenty.farmerselation.world.ModStructures;
import me.moonscenty.farmerselation.world.ScannedFloorStructure;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.ConstantHeight;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import vectorwing.farmersdelight.common.registry.ModBiomeFeatures;
import vectorwing.farmersdelight.common.world.configuration.WildCropConfiguration;

/**
 * 야생 작물 월드 생성. Farmer's Delight 야생 작물과 같은 방식이다.
 * <ul>
 *   <li>configured_feature/patch_wild_*: FD의 wild_crop 기능으로 야생 작물과 어울리는 바닐라 식물을 흙 위에 섞어 심는다.</li>
 *   <li>placed_feature/patch_wild_*: 청크당 1/{@value #RARITY} 확률 (설정으로 끄거나 빈도 조절).
 *       야생 포도 덤불({@link GrapeBushSet})도 같은 방식이고, 황금포도만 네 배로 드물다.</li>
 *   <li>neoforge/biome_modifier/wild_*: 바이옴 태그 farmerselation:spawns_wild_* 에 든 바이옴에만 넣는다.
 *       태그는 {@link ModBiomeTagsProvider}가 만들고, 데이터팩으로 바이옴을 바꿀 수 있다.</li>
 * </ul>
 * 과일나무 (설계 문서 4.3, 12.1):
 * <ul>
 *   <li>configured_feature/{apple,orange,olive}_tree: 사과·오렌지는 바닐라 참나무, 올리브는 작은 아카시아 모양.
 *       잎의 약 35%가 열매 잎이고, 단계는 섞여 있다.
 *       묘목이 자랄 때도 이 모양을 쓴다.</li>
 *   <li>placed_feature/*_tree: 청크당 1/{@value #TREE_RARITY} 확률로 한 그루. 묘목이 살 수 있는 땅에만.</li>
 *   <li>neoforge/biome_modifier/*_tree: 바이옴 태그 farmerselation:spawns_*_tree (사과는 숲, 오렌지·올리브는 사바나).</li>
 * </ul>
 */
final class ModWorldgenProvider extends DatapackBuiltinEntriesProvider {
    /** FD 야생 양파·당근과 같은 희귀도. */
    static final int RARITY = 120;
    /** 과일나무 희귀도. 숲·사바나를 조금 걸으면 한 그루쯤 보인다. */
    static final int TREE_RARITY = 6;
    /** 엔드 과일나무: 청크 12개에 하나 꼴. */
    static final int END_TREE_RARITY = 12;

    /**
     * @param name      patch_wild_{name}, spawns_wild_{name} 이름에 쓴다
     * @param companion 야생 작물 사이에 섞여 나는 바닐라 식물
     */
    record WildPatch(String name, Supplier<? extends Block> wild, Block companion, int rarity,
                     @Nullable TagKey<Block> dimensionSoil, boolean layered) {
        WildPatch(String name, Supplier<? extends Block> wild, Block companion) {
            this(name, wild, companion, RARITY, null, false);
        }

        /** 심는 땅: 오버월드는 흙(잔디 포함), 네더·엔드는 그 품종의 땅. */
        TagKey<Block> soil() {
            return dimensionSoil != null ? dimensionSoil : BlockTags.DIRT;
        }

        /** 물속에 나는 야생 작물인지 (야생 연근). 물 밑바닥을 찾아 얕은 물에만 놓는다. */
        boolean aquatic() {
            return wild.get() instanceof LiquidBlockContainer;
        }

        ResourceKey<ConfiguredFeature<?, ?>> configuredFeature() {
            return ResourceKey.create(Registries.CONFIGURED_FEATURE, FarmersElation.id("patch_wild_" + name));
        }

        ResourceKey<PlacedFeature> placedFeature() {
            return ResourceKey.create(Registries.PLACED_FEATURE, FarmersElation.id("patch_wild_" + name));
        }

        ResourceKey<BiomeModifier> biomeModifier() {
            return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, FarmersElation.id("wild_" + name));
        }

        TagKey<Biome> biomeTag() {
            return TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
        }
    }

    /** 야생 작물 + 야생 포도 덤불 (품종마다 하나). */
    static final List<WildPatch> PATCHES = Stream.concat(Stream.of(
            new WildPatch("garlic", ModBlocks.WILD_GARLIC, Blocks.FERN),
            new WildPatch("chili_pepper", ModBlocks.WILD_CHILI_PEPPER, Blocks.SHORT_GRASS),
            new WildPatch("corn", ModBlocks.WILD_CORN, Blocks.SHORT_GRASS),
            new WildPatch("barley", ModBlocks.WILD_BARLEY, Blocks.DANDELION),
            new WildPatch("soybean", ModBlocks.WILD_SOYBEAN, Blocks.SHORT_GRASS),
            new WildPatch("strawberry", ModBlocks.WILD_STRAWBERRY, Blocks.OXEYE_DAISY),
            new WildPatch("napa_cabbage", ModBlocks.WILD_NAPA_CABBAGE, Blocks.FERN),
            new WildPatch("radish", ModBlocks.WILD_RADISH, Blocks.SHORT_GRASS),
            new WildPatch("green_onion", ModBlocks.WILD_GREEN_ONION, Blocks.SHORT_GRASS),
            new WildPatch("ginger", ModBlocks.WILD_GINGER, Blocks.FERN),
            new WildPatch("cucumber", ModBlocks.WILD_CUCUMBER, Blocks.SHORT_GRASS),
            new WildPatch("hops", ModBlocks.WILD_HOPS, Blocks.FERN),
            new WildPatch("tea", ModBlocks.WILD_TEA, Blocks.FERN),
            new WildPatch("coffee", ModBlocks.WILD_COFFEE, Blocks.SHORT_GRASS),
            new WildPatch("sweet_potato", ModBlocks.WILD_SWEET_POTATO, Blocks.SHORT_GRASS),
            new WildPatch("eggplant", ModBlocks.WILD_EGGPLANT, Blocks.SHORT_GRASS),
            new WildPatch("peanut", ModBlocks.WILD_PEANUT, Blocks.SHORT_GRASS),
            new WildPatch("sesame", ModBlocks.WILD_SESAME, Blocks.SHORT_GRASS),
            new WildPatch("blueberry", ModBlocks.WILD_BLUEBERRY, Blocks.FERN),
            new WildPatch("peppercorn", ModBlocks.WILD_PEPPERCORN, Blocks.FERN),
            new WildPatch("mustard_seed", ModBlocks.WILD_MUSTARD_SEED, Blocks.SHORT_GRASS),
            new WildPatch("basil", ModBlocks.WILD_BASIL, Blocks.SHORT_GRASS),
            new WildPatch("mint", ModBlocks.WILD_MINT, Blocks.SHORT_GRASS),
            new WildPatch("cilantro", ModBlocks.WILD_CILANTRO, Blocks.SHORT_GRASS),
            new WildPatch("spinach", ModBlocks.WILD_SPINACH, Blocks.SHORT_GRASS),
            new WildPatch("zucchini", ModBlocks.WILD_ZUCCHINI, Blocks.SHORT_GRASS),
            new WildPatch("red_bean", ModBlocks.WILD_RED_BEAN, Blocks.SHORT_GRASS),
            new WildPatch("peas", ModBlocks.WILD_PEAS, Blocks.SHORT_GRASS),
            new WildPatch("lettuce", ModBlocks.WILD_LETTUCE, Blocks.SHORT_GRASS),
            new WildPatch("bell_pepper", ModBlocks.WILD_BELL_PEPPER, Blocks.SHORT_GRASS),
            new WildPatch("broccoli", ModBlocks.WILD_BROCCOLI, Blocks.SHORT_GRASS),
            new WildPatch("oats", ModBlocks.WILD_OATS, Blocks.SHORT_GRASS),
            new WildPatch("pineapple", ModBlocks.WILD_PINEAPPLE, Blocks.FERN),
            new WildPatch("raspberry", ModBlocks.WILD_RASPBERRY, Blocks.FERN),
            new WildPatch("turnip", ModBlocks.WILD_TURNIP, Blocks.SHORT_GRASS),
            new WildPatch("cauliflower", ModBlocks.WILD_CAULIFLOWER, Blocks.SHORT_GRASS),
            new WildPatch("asparagus", ModBlocks.WILD_ASPARAGUS, Blocks.SHORT_GRASS),
            new WildPatch("celery", ModBlocks.WILD_CELERY, Blocks.SHORT_GRASS),
            new WildPatch("rye", ModBlocks.WILD_RYE, Blocks.SHORT_GRASS),
            new WildPatch("blackberry", ModBlocks.WILD_BLACKBERRY, Blocks.FERN),
            new WildPatch("rosemary", ModBlocks.WILD_ROSEMARY, Blocks.SHORT_GRASS),
            new WildPatch("thyme", ModBlocks.WILD_THYME, Blocks.SHORT_GRASS),
            new WildPatch("parsley", ModBlocks.WILD_PARSLEY, Blocks.SHORT_GRASS),
            new WildPatch("oregano", ModBlocks.WILD_OREGANO, Blocks.SHORT_GRASS),
            new WildPatch("saffron", ModBlocks.WILD_SAFFRON, Blocks.SHORT_GRASS),
            new WildPatch("lavender", ModBlocks.WILD_LAVENDER, Blocks.SHORT_GRASS),
            // 야생 연근은 얕은 물속에 해초와 함께 (늪에는 뭍이 섞여 있어 네 배로 자주), 야생 크랜베리는 뭍에.
            new WildPatch("lotus_root", ModBlocks.WILD_LOTUS_ROOT, Blocks.SEAGRASS, RARITY / 4, null, false),
            new WildPatch("cranberry", ModBlocks.WILD_CRANBERRY, Blocks.FERN),
            new WildPatch("kiwi", ModBlocks.WILD_KIWI, Blocks.FERN),
            new WildPatch("bamboo_shoot", ModBlocks.WILD_BAMBOO_SHOOT, Blocks.FERN),
            new WildPatch("sunflower_seeds", ModBlocks.WILD_SUNFLOWER_SEEDS, Blocks.SHORT_GRASS),
            // 머스크멜론은 열매 그대로 풀밭에 난다.
            new WildPatch("muskmelon", ModBlocks.MUSKMELON, Blocks.SHORT_GRASS),
            // 사막 작물: 모래 위에, 마른 덤불과 함께.
            new WildPatch("date", ModBlocks.WILD_DATE, Blocks.DEAD_BUSH, RARITY, BlockTags.SAND, false),
            new WildPatch("dragon_fruit", ModBlocks.WILD_DRAGON_FRUIT, Blocks.DEAD_BUSH, RARITY, BlockTags.SAND, false),
            new WildPatch("fig", ModBlocks.WILD_FIG, Blocks.DEAD_BUSH, RARITY, BlockTags.SAND, false),
            new WildPatch("aloe", ModBlocks.WILD_ALOE, Blocks.DEAD_BUSH, RARITY, BlockTags.SAND, false),
            // 네더 황무지 한 곳뿐이라 네 배로 자주. 바닐라처럼 네더랙 위 버섯과 섞여, 층마다 바닥에.
            new WildPatch("flame_pepper", ModBlocks.WILD_FLAME_PEPPER, Blocks.RED_MUSHROOM, RARITY / 4,
                    FlamePepperCropBlock.WILD_SOIL, true),
            // 네더 작물 2차 묶음: 바이옴 한 곳씩이라 화염고추처럼 네 배로 자주. 황금뿌리만 고급 식재료라 오버월드 작물만큼 드물다.
            new WildPatch("ash_wheat", ModBlocks.WILD_ASH_WHEAT, Blocks.BROWN_MUSHROOM, RARITY / 4,
                    NetherWildSoils.WASTES, true),
            new WildPatch("golden_root", ModBlocks.WILD_GOLDEN_ROOT, Blocks.RED_MUSHROOM, RARITY,
                    NetherWildSoils.WASTES, true),
            // 현무암 삼각주: 현무암·흑암 위에 갈색 버섯과 섞여.
            new WildPatch("magma_tomato", ModBlocks.WILD_MAGMA_TOMATO, Blocks.BROWN_MUSHROOM, RARITY / 4,
                    NetherWildSoils.BASALT_DELTAS, true),
            new WildPatch("ash_potato", ModBlocks.WILD_ASH_POTATO, Blocks.BROWN_MUSHROOM, RARITY / 4,
                    NetherWildSoils.BASALT_DELTAS, true),
            // 네더 작물 3차 묶음. 지옥호박·용암멜론은 바닐라 호박·수박처럼 열매 블록이 그대로 나고 드물다.
            new WildPatch("blaze_corn", ModBlocks.WILD_BLAZE_CORN, Blocks.RED_MUSHROOM, RARITY / 4,
                    NetherWildSoils.WASTES, true),
            new WildPatch("infernal_date", ModBlocks.WILD_INFERNAL_DATE, Blocks.BROWN_MUSHROOM, RARITY / 4,
                    NetherWildSoils.WASTES, true),
            new WildPatch("infernal_pumpkin", ModBlocks.INFERNAL_PUMPKIN, Blocks.RED_MUSHROOM, RARITY,
                    NetherWildSoils.WASTES, true),
            new WildPatch("ash_mushroom", ModBlocks.WILD_ASH_MUSHROOM, Blocks.BROWN_MUSHROOM, RARITY / 4,
                    NetherWildSoils.BASALT_DELTAS, true),
            new WildPatch("lava_melon", ModBlocks.LAVA_MELON, Blocks.BROWN_MUSHROOM, RARITY,
                    NetherWildSoils.BASALT_DELTAS, true),
            // 네더 숲 작물: 그 숲의 뿌리와 섞여 나일리움 위에.
            // 영혼 모래 골짜기: 바닐라는 작은 풀이 없어 네더 사마귀(영혼 모래 위에서만 산다)와 갈색 버섯을 곁들인다.
            new WildPatch("soul_carrot", ModBlocks.WILD_SOUL_CARROT, Blocks.NETHER_WART, RARITY / 4,
                    NetherWildSoils.SOUL_SAND_VALLEY, true),
            new WildPatch("soul_berry", ModBlocks.WILD_SOUL_BERRY, Blocks.NETHER_WART, RARITY / 4,
                    NetherWildSoils.SOUL_SAND_VALLEY, true),
            new WildPatch("ghost_mushroom", ModBlocks.WILD_GHOST_MUSHROOM, Blocks.BROWN_MUSHROOM, RARITY / 4,
                    NetherWildSoils.SOUL_SAND_VALLEY, true),
            new WildPatch("crimson_apple", ModBlocks.WILD_CRIMSON_APPLE, Blocks.CRIMSON_ROOTS, RARITY / 4,
                    NetherWildSoils.CRIMSON_FOREST, true),
            new WildPatch("blood_onion", ModBlocks.WILD_BLOOD_ONION, Blocks.CRIMSON_ROOTS, RARITY / 4,
                    NetherWildSoils.CRIMSON_FOREST, true),
            new WildPatch("warped_cucumber", ModBlocks.WILD_WARPED_CUCUMBER, Blocks.WARPED_ROOTS, RARITY / 4,
                    NetherWildSoils.WARPED_FOREST, true),
            new WildPatch("warped_cabbage", ModBlocks.WILD_WARPED_CABBAGE, Blocks.WARPED_ROOTS, RARITY / 4,
                    NetherWildSoils.WARPED_FOREST, true),
            new WildPatch("blue_flame_pepper", ModBlocks.WILD_BLUE_FLAME_PEPPER, Blocks.NETHER_SPROUTS, RARITY / 4,
                    NetherWildSoils.WARPED_FOREST, true),
            // 엔드 바깥 섬은 넓어 오버월드 작물과 같은 빈도. 공허포도처럼 엔드 돌 위에 후렴 꽃과 섞여.
            new WildPatch("void_potato", ModBlocks.WILD_VOID_POTATO, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("chorus_tomato", ModBlocks.WILD_CHORUS_TOMATO, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("moonlight_carrot", ModBlocks.WILD_MOONLIGHT_CARROT, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("starlight_wheat", ModBlocks.WILD_STARLIGHT_WHEAT, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("void_rice", ModBlocks.WILD_VOID_RICE, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("ender_pepper", ModBlocks.WILD_ENDER_PEPPER, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("moonlight_berry", ModBlocks.WILD_MOONLIGHT_BERRY, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("void_berry", ModBlocks.WILD_VOID_BERRY, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("starlight_strawberry", ModBlocks.WILD_STARLIGHT_STRAWBERRY, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("void_mushroom", ModBlocks.WILD_VOID_MUSHROOM, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            // 은하버섯은 드물다 (설계 표의 "희귀 식재료").
            new WildPatch("galaxy_mushroom", ModBlocks.WILD_GALAXY_MUSHROOM, Blocks.CHORUS_FLOWER, RARITY * 3,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("starflower_herb", ModBlocks.WILD_STARFLOWER_HERB, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            // 엔드 작물 3차. 중력호박·별빛멜론은 네더 줄기 작물처럼 열매 블록이 그대로 난다. 드래곤베리는 아주 드물다.
            new WildPatch("gravity_pumpkin", ModBlocks.GRAVITY_PUMPKIN, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("starlight_melon", ModBlocks.STARLIGHT_MELON, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("crystal_lotus_root", ModBlocks.WILD_CRYSTAL_LOTUS_ROOT, Blocks.CHORUS_FLOWER, RARITY,
                    GrapeVineBlock.END_SOIL, false),
            new WildPatch("dragon_berry", ModBlocks.WILD_DRAGON_BERRY, Blocks.CHORUS_FLOWER, RARITY * 4,
                    GrapeVineBlock.END_SOIL, false)
    ), GrapeBushSet.ALL.stream().map(set -> new WildPatch(set.name(), set.bush(), set.companion(), set.rarity(), set.dimensionSoil(), set.layered())))
            .toList();

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldgenProvider::configuredFeatures)
            .add(Registries.PLACED_FEATURE, ModWorldgenProvider::placedFeatures)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldgenProvider::biomeModifiers)
            .add(Registries.TEMPLATE_POOL, ModWorldgenProvider::templatePools)
            .add(Registries.STRUCTURE, ModWorldgenProvider::structures)
            .add(Registries.STRUCTURE_SET, ModWorldgenProvider::structureSets);

    ModWorldgenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, BUILDER, Set.of(FarmersElation.MOD_ID));
    }

    /** 지면 구조물: 조각 하나짜리 풀 (지그소 연결 없이 틀 하나를 그대로 놓는다). */
    private static void templatePools(BootstrapContext<StructureTemplatePool> context) {
        Holder<StructureTemplatePool> empty = context.lookup(Registries.TEMPLATE_POOL).getOrThrow(Pools.EMPTY);
        for (SurfaceStructure s : SURFACE_STRUCTURES) {
            context.register(s.pool(), new StructureTemplatePool(empty,
                    List.of(Pair.of(StructurePoolElement.single(s.template().toString()), 1)),
                    StructureTemplatePool.Projection.RIGID));
        }
        for (FloorStructure s : FLOOR_STRUCTURES) {
            context.register(s.pool(), new StructureTemplatePool(empty,
                    List.of(Pair.of(StructurePoolElement.single(s.template().toString()), 1)),
                    StructureTemplatePool.Projection.RIGID));
        }
    }

    /** 지면 구조물: 지표에 맞춰 놓고, 밑을 살짝 메운다 (마을 집처럼 beard_thin). */
    private static void structures(BootstrapContext<Structure> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<StructureTemplatePool> pools = context.lookup(Registries.TEMPLATE_POOL);
        for (SurfaceStructure s : SURFACE_STRUCTURES) {
            context.register(s.structure(), new JigsawStructure(
                    new Structure.StructureSettings(biomes.getOrThrow(s.biomes()), Map.of(),
                            GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.BEARD_THIN),
                    pools.getOrThrow(s.pool()), 1, ConstantHeight.of(VerticalAnchor.absolute(s.startY())), false,
                    Heightmap.Types.WORLD_SURFACE_WG));
        }
        for (FloorStructure s : FLOOR_STRUCTURES) {
            context.register(s.structure(), new ScannedFloorStructure(
                    new Structure.StructureSettings(biomes.getOrThrow(s.biomes()), Map.of(),
                            GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.BEARD_THIN),
                    pools.getOrThrow(s.pool()), ConstantHeight.of(VerticalAnchor.absolute(s.scanFrom())), s.headroom(), s.halfWidth()));
        }
    }

    private static void structureSets(BootstrapContext<StructureSet> context) {
        HolderGetter<Structure> structures = context.lookup(Registries.STRUCTURE);
        for (SurfaceStructure s : SURFACE_STRUCTURES) {
            context.register(s.set(), new StructureSet(structures.getOrThrow(s.structure()),
                    new RandomSpreadStructurePlacement(s.spacing(), s.separation(), RandomSpreadType.LINEAR, s.salt())));
        }
        for (FloorStructure s : FLOOR_STRUCTURES) {
            context.register(s.set(), new StructureSet(structures.getOrThrow(s.structure()),
                    new RandomSpreadStructurePlacement(s.spacing(), s.separation(), RandomSpreadType.LINEAR, s.salt())));
        }
    }

    /**
     * 틀 하나짜리 지면 구조물. spacing 청크 격자마다 한 번 시도하고, 서로 separation 청크 이상 떨어진다 (마을은 34·8).
     * 틀 맨 아래층이 지표 블록 자리에 놓이고, startY만큼 더 올리거나(+) 내린다(-). 땅속 받침층이 있는 틀은 -1.
     */
    record SurfaceStructure(ResourceKey<Structure> structure, ResourceKey<StructureSet> set,
                            ResourceKey<StructureTemplatePool> pool, net.minecraft.resources.ResourceLocation template,
                            TagKey<Biome> biomes, int spacing, int separation, int salt, int startY) {
        SurfaceStructure(ResourceKey<Structure> structure, ResourceKey<StructureSet> set, ResourceKey<StructureTemplatePool> pool,
                         net.minecraft.resources.ResourceLocation template, TagKey<Biome> biomes, int spacing, int separation, int salt) {
            this(structure, set, pool, template, biomes, spacing, separation, salt, 0);
        }
    }

    /**
     * 훑어 찾은 바닥 구조물 ({@link ScannedFloorStructure}): scanFrom 높이에서 아래로 훑어 위가 headroom칸 빈 바닥을 찾고,
     * 틀을 가운데 맞춰 놓으므로 가운데에서 halfWidth칸 떨어진 네 귀퉁이 바닥도 비슷한 높이여야 한다.
     * 바닥이 고르지 않거나 바이옴이 맞지 않으면 그 시도는 건너뛴다.
     */
    record FloorStructure(ResourceKey<Structure> structure, ResourceKey<StructureSet> set,
                          ResourceKey<StructureTemplatePool> pool, net.minecraft.resources.ResourceLocation template,
                          TagKey<Biome> biomes, int scanFrom, int headroom, int halfWidth, int spacing, int separation, int salt) {
    }

    static final List<FloorStructure> FLOOR_STRUCTURES = List.of(
            // 버려진 네더 농장 (11x5x11): 네더에서 시도의 1할 남짓만 서서 2천 청크에 하나꼴.
            new FloorStructure(ModStructures.ABANDONED_NETHER_FARM, ModStructures.ABANDONED_NETHER_FARM_SET,
                    ModStructures.ABANDONED_NETHER_FARM_POOL, ModStructures.ABANDONED_NETHER_FARM_TEMPLATE,
                    ModStructures.HAS_ABANDONED_NETHER_FARM, 100, 5, 5, 16, 6, 1_266_049_883),
            // 고대 온실 (11x6x11): 엔드 바깥 섬 윗면. 공허 위에서는 바닥이 없어 서지 않는다.
            new FloorStructure(ModStructures.ANCIENT_GREENHOUSE, ModStructures.ANCIENT_GREENHOUSE_SET,
                    ModStructures.ANCIENT_GREENHOUSE_POOL, ModStructures.ANCIENT_GREENHOUSE_TEMPLATE,
                    ModStructures.HAS_ANCIENT_GREENHOUSE, 120, 6, 5, 24, 8, 1_559_327_201),
            // 영혼 양조장 (14x8x11): 영혼 모래 골짜기 동굴 바닥. 틀이 커서 고른 바닥이 드물고(네더 전체 시도의 2% 남짓)
            // 골짜기도 좁아, 격자를 촘촘히 해 골짜기 안에서 1천 3백 청크에 하나꼴로 맞춘다.
            new FloorStructure(ModStructures.SOUL_BREWERY, ModStructures.SOUL_BREWERY_SET,
                    ModStructures.SOUL_BREWERY_POOL, ModStructures.SOUL_BREWERY_TEMPLATE,
                    ModStructures.HAS_SOUL_BREWERY, 100, 8, 7, 12, 4, 1_380_664_129));

    static final List<SurfaceStructure> SURFACE_STRUCTURES = List.of(
            new SurfaceStructure(ModStructures.VINEYARD, ModStructures.VINEYARD_SET, ModStructures.VINEYARD_POOL,
                    ModStructures.VINEYARD_TEMPLATE, ModStructures.HAS_VINEYARD, 40, 16, 1_738_291_041),
            new SurfaceStructure(ModStructures.WINERY, ModStructures.WINERY_SET, ModStructures.WINERY_POOL,
                    ModStructures.WINERY_TEMPLATE, ModStructures.HAS_WINERY, 48, 20, 1_904_772_317),
            new SurfaceStructure(ModStructures.ORCHARD, ModStructures.ORCHARD_SET, ModStructures.ORCHARD_POOL,
                    ModStructures.ORCHARD_TEMPLATE, ModStructures.HAS_ORCHARD, 36, 14, 1_472_985_533),
            new SurfaceStructure(ModStructures.WINDMILL, ModStructures.WINDMILL_SET, ModStructures.WINDMILL_POOL,
                    ModStructures.WINDMILL_TEMPLATE, ModStructures.HAS_WINDMILL, 40, 16, 1_627_404_119),
            new SurfaceStructure(ModStructures.BAKERY, ModStructures.BAKERY_SET, ModStructures.BAKERY_POOL,
                    ModStructures.BAKERY_TEMPLATE, ModStructures.HAS_BAKERY, 44, 18, 1_093_518_847),
            new SurfaceStructure(ModStructures.TAVERN, ModStructures.TAVERN_SET, ModStructures.TAVERN_POOL,
                    ModStructures.TAVERN_TEMPLATE, ModStructures.HAS_TAVERN, 46, 18, 1_846_205_693),
            // 오아시스 농장: 사막에만 나서 격자를 조금 촘촘히 한다. 맨 아래 사암 받침층은 땅속에 묻는다.
            new SurfaceStructure(ModStructures.OASIS_FARM, ModStructures.OASIS_FARM_SET, ModStructures.OASIS_FARM_POOL,
                    ModStructures.OASIS_FARM_TEMPLATE, ModStructures.HAS_OASIS_FARM, 32, 12, 1_318_377_401, -1),
            // 사암 건조장: 사막에만 난다. 바닥이 사암이라 받침층이 없다.
            new SurfaceStructure(ModStructures.DRYING_YARD, ModStructures.DRYING_YARD_SET, ModStructures.DRYING_YARD_POOL,
                    ModStructures.DRYING_YARD_TEMPLATE, ModStructures.HAS_DRYING_YARD, 36, 14, 1_602_993_151));

    /** 계피나무 (열매가 없어 {@link FruitTreeSet}에 들지 않는다)와 원목에 붙어 나는 야생 바닐라 덩굴. */
    static final String CINNAMON_TREE = "cinnamon_tree";
    static final String WILD_VANILLA = "wild_vanilla_vine";
    static final TagKey<Biome> SPAWNS_CINNAMON = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_" + CINNAMON_TREE));
    static final TagKey<Biome> SPAWNS_VANILLA = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_" + WILD_VANILLA));

    private static <T> ResourceKey<T> key(ResourceKey<? extends net.minecraft.core.Registry<T>> registry, String name) {
        return ResourceKey.create(registry, FarmersElation.id(name));
    }

    /** 네 방향과 1~3단계를 섞는다. 붙을 원목이 없는 방향이 나오면 놓이지 않는다 (SIMPLE_BLOCK이 버틸 수 있는지 본다). */
    private static BlockStateProvider wildVanilla() {
        SimpleWeightedRandomList.Builder<BlockState> states = SimpleWeightedRandomList.builder();
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            for (int age = 1; age <= VanillaVineBlock.MAX_AGE; age++) {
                states.add(ModBlocks.VANILLA_VINE.get().defaultBlockState().setValue(VanillaVineBlock.FACING, side)
                        .setValue(VanillaVineBlock.AGE, age), age == VanillaVineBlock.MAX_AGE ? 2 : 1);
            }
        }
        return new WeightedStateProvider(states);
    }

    private static void configuredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            context.register(tree.tree(), new ConfiguredFeature<>(Feature.TREE, fruitTree(tree)));
        }
        context.register(ModTreeFeatures.CINNAMON_TREE, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.CINNAMON_LOG.get()),
                new StraightTrunkPlacer(5, 2, 0),
                BlockStateProvider.simple(ModBlocks.CINNAMON_LEAVES.get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build()));
        context.register(key(Registries.CONFIGURED_FEATURE, WILD_VANILLA),
                new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(wildVanilla())));
        for (WildPatch patch : PATCHES) {
            // FD 야생 작물과 같은 값: 64번 시도, 가로 6칸·세로 3칸 범위.
            context.register(patch.configuredFeature(), new ConfiguredFeature<>(ModBiomeFeatures.WILD_CROP.get(),
                    new WildCropConfiguration(64, 6, 3,
                            plantOn(patch, patch.wild().get()), plantOn(patch, patch.companion()), null)));
        }
    }

    private static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            // 엔드 나무 묘목은 엔드 토양에만 심겨서, 묘목이 버티는지 대신 밑이 엔드 돌인지 본다. 엔드 섬은 좁아 더 드물다.
            List<PlacementModifier> placement = tree.shape().end()
                    ? List.of(RarityFilter.onAverageOnceEvery(END_TREE_RARITY), InSquarePlacement.spread(),
                            PlacementUtils.HEIGHTMAP, net.minecraft.world.level.levelgen.placement.BlockPredicateFilter.forPredicate(
                                    BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                            BlockPredicate.matchesBlocks(new Vec3i(0, -1, 0), Blocks.END_STONE))),
                            BiomeFilter.biome())
                    : VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(TREE_RARITY), tree.sapling().get());
            context.register(tree.placedFeature(), new PlacedFeature(configured.getOrThrow(tree.tree()), placement));
        }
        context.register(key(Registries.PLACED_FEATURE, CINNAMON_TREE), new PlacedFeature(configured.getOrThrow(ModTreeFeatures.CINNAMON_TREE),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(TREE_RARITY), ModBlocks.CINNAMON_SAPLING.get())));
        // 바닐라 덩굴(VINES)처럼 높이 64~100에서 여러 번 찔러 본다. 빈 칸 옆에 원목이 있어야만 붙는다.
        context.register(key(Registries.PLACED_FEATURE, WILD_VANILLA), new PlacedFeature(
                configured.getOrThrow(key(Registries.CONFIGURED_FEATURE, WILD_VANILLA)),
                List.of(new WildCropRarityFilter(1), net.minecraft.world.level.levelgen.placement.CountPlacement.of(127), InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(100)),
                        net.minecraft.world.level.levelgen.placement.BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE),
                        BiomeFilter.biome())));
        for (WildPatch patch : PATCHES) {
            // 네더는 천장이 있어 하늘 높이(HEIGHTMAP)로는 지붕 위에 놓이므로, 바닐라 진홍빛 뿌리처럼 층마다 바닥을 찾는다.
            List<PlacementModifier> placement = patch.layered()
                    ? List.of(new WildCropRarityFilter(patch.rarity()), CountOnEveryLayerPlacement.of(1), BiomeFilter.biome())
                    : List.of(new WildCropRarityFilter(patch.rarity()), InSquarePlacement.spread(),
                            patch.aquatic() ? PlacementUtils.HEIGHTMAP_TOP_SOLID : PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
            context.register(patch.placedFeature(), new PlacedFeature(configured.getOrThrow(patch.configuredFeature()),
                    placement));
        }
    }

    private static void biomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            context.register(tree.biomeModifier(), new BiomeModifiers.AddFeaturesBiomeModifier(
                    biomes.getOrThrow(tree.biomeTag()),
                    HolderSet.direct(placed.getOrThrow(tree.placedFeature())),
                    GenerationStep.Decoration.VEGETAL_DECORATION));
        }
        for (String plant : List.of(CINNAMON_TREE, WILD_VANILLA)) {
            context.register(key(NeoForgeRegistries.Keys.BIOME_MODIFIERS, plant), new BiomeModifiers.AddFeaturesBiomeModifier(
                    biomes.getOrThrow(plant.equals(CINNAMON_TREE) ? SPAWNS_CINNAMON : SPAWNS_VANILLA),
                    HolderSet.direct(placed.getOrThrow(key(Registries.PLACED_FEATURE, plant))),
                    GenerationStep.Decoration.VEGETAL_DECORATION));
        }
        for (WildPatch patch : PATCHES) {
            context.register(patch.biomeModifier(), new BiomeModifiers.AddFeaturesBiomeModifier(
                    biomes.getOrThrow(patch.biomeTag()),
                    HolderSet.direct(placed.getOrThrow(patch.placedFeature())),
                    GenerationStep.Decoration.VEGETAL_DECORATION));
        }
    }

    /**
     * 과일나무 모양. 잎은 바탕 나무 잎 13 : 열매 잎 7 (빈 잎 3, 꽃 1, 덜 익음 1, 익음 2)로 섞는다.
     * <ul>
     *   <li>OAK: 바닐라 참나무와 같다 (줄기 4~6칸, 반지름 2 둥근 잎).</li>
     *   <li>ACACIA: 바닐라 아카시아(줄기 5~9칸, 수관 반지름 2)를 줄기 5~6칸, 수관 반지름 1로 낮고 작게 줄였다.
     *       줄기가 비스듬히 휘거나 두 갈래로 갈라지고, 끝마다 납작한 수관이 얹힌다.
     *       휘기 시작하는 높이는 줄기 길이 - 1~4라, 줄기가 4칸이면 밑동부터 휘어 묘목 자리를 비우고 옆에 선다.
     *       그래서 바닐라처럼 줄기를 5칸 이상으로 둔다.</li>
     * </ul>
     */
    private static TreeConfiguration fruitTree(FruitTreeSet tree) {
        FruitTreeSet.Shape shape = tree.shape();
        BlockState fruit = tree.leaves().get().defaultBlockState();
        WeightedStateProvider foliage = new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(shape.baseLeaves().defaultBlockState(), 13)
                .add(fruit.setValue(FruitLeavesBlock.AGE, 0), 3)
                .add(fruit.setValue(FruitLeavesBlock.AGE, 1), 1)
                .add(fruit.setValue(FruitLeavesBlock.AGE, 2), 1)
                .add(fruit.setValue(FruitLeavesBlock.AGE, 3), 2));
        TreeConfiguration.TreeConfigurationBuilder builder = switch (shape) {
            case OAK, JUNGLE -> new TreeConfiguration.TreeConfigurationBuilder(
                    BlockStateProvider.simple(shape.log()),
                    new StraightTrunkPlacer(4, 2, 0),
                    foliage,
                    new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                    new TwoLayersFeatureSize(1, 0, 1));
            // 야자: 곧은 줄기 5~7칸 꼭대기에 반지름 2의 납작한 잎.
            case PALM -> new TreeConfiguration.TreeConfigurationBuilder(
                    BlockStateProvider.simple(shape.log()),
                    new StraightTrunkPlacer(5, 2, 0),
                    foliage,
                    new AcaciaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                    new TwoLayersFeatureSize(1, 0, 1));
            case ACACIA -> new TreeConfiguration.TreeConfigurationBuilder(
                    BlockStateProvider.simple(shape.log()),
                    new ForkingTrunkPlacer(5, 1, 0),
                    foliage,
                    new AcaciaFoliagePlacer(ConstantInt.of(1), ConstantInt.of(0)),
                    new TwoLayersFeatureSize(1, 0, 2));
            // 바닐라 벚나무(줄기 7, 가지 2~4칸, 수관 반지름 4)를 줄기 5, 가지 2~3칸, 수관 반지름 3으로 줄였다.
            case CHERRY -> new TreeConfiguration.TreeConfigurationBuilder(
                    BlockStateProvider.simple(shape.log()),
                    new CherryTrunkPlacer(5, 1, 0,
                            new WeightedListInt(SimpleWeightedRandomList.<IntProvider>builder()
                                    .add(ConstantInt.of(1), 1).add(ConstantInt.of(2), 2).build()),
                            UniformInt.of(2, 3), UniformInt.of(-3, -2), UniformInt.of(-1, 0)),
                    foliage,
                    new CherryFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), ConstantInt.of(4),
                            0.25F, 0.5F, 0.16666667F, 0.33333334F),
                    new TwoLayersFeatureSize(1, 0, 2));
            // 수정나무: 줄기 5~7칸, 반지름 2 둥근 잎. 밑땅은 흙이 아니라 엔드 돌이 된다.
            case CRYSTAL -> new TreeConfiguration.TreeConfigurationBuilder(
                    BlockStateProvider.simple(shape.log()),
                    new StraightTrunkPlacer(5, 2, 0),
                    foliage,
                    new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                    new TwoLayersFeatureSize(1, 0, 1))
                    .dirt(BlockStateProvider.simple(Blocks.END_STONE));
        };
        return builder.ignoreVines().build();
    }

    /** 빈 칸이고 바로 아래가 그 땅(흙 태그는 잔디 포함, 네더는 나일리움)일 때만 블록 하나를 놓는다. */
    private static Holder<PlacedFeature> plantOn(WildPatch patch, Block block) {
        BlockPredicate open = patch.aquatic()
                ? BlockPredicate.allOf(BlockPredicate.matchesBlocks(Blocks.WATER), BlockPredicate.matchesBlocks(new Vec3i(0, 1, 0), Blocks.AIR))
                : BlockPredicate.ONLY_IN_AIR_PREDICATE;
        return PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(block)),
                BlockPredicate.allOf(open, BlockPredicate.matchesTag(new Vec3i(0, -1, 0), patch.soil())));
    }
}
