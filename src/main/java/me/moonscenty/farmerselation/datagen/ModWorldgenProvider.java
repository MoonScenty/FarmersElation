package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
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
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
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
 *   <li>placed_feature/patch_wild_*: 청크당 1/{@value #RARITY} 확률 (설정으로 끄거나 빈도 조절).</li>
 *   <li>neoforge/biome_modifier/wild_*: 바이옴 태그 farmerselation:spawns_wild_* 에 든 바이옴에만 넣는다.
 *       태그는 {@link ModBiomeTagsProvider}가 만들고, 데이터팩으로 바이옴을 바꿀 수 있다.</li>
 * </ul>
 */
final class ModWorldgenProvider extends DatapackBuiltinEntriesProvider {
    /** FD 야생 양파·당근과 같은 희귀도. */
    static final int RARITY = 120;

    /**
     * @param name      patch_wild_{name}, spawns_wild_{name} 이름에 쓴다
     * @param companion 야생 작물 사이에 섞여 나는 바닐라 식물
     */
    record WildPatch(String name, Supplier<? extends Block> wild, Block companion) {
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

    static final List<WildPatch> PATCHES = List.of(
            new WildPatch("garlic", ModBlocks.WILD_GARLIC, Blocks.FERN),
            new WildPatch("chili_pepper", ModBlocks.WILD_CHILI_PEPPER, Blocks.SHORT_GRASS),
            new WildPatch("corn", ModBlocks.WILD_CORN, Blocks.SHORT_GRASS),
            new WildPatch("barley", ModBlocks.WILD_BARLEY, Blocks.DANDELION),
            new WildPatch("soybean", ModBlocks.WILD_SOYBEAN, Blocks.SHORT_GRASS),
            new WildPatch("strawberry", ModBlocks.WILD_STRAWBERRY, Blocks.OXEYE_DAISY)
    );

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldgenProvider::configuredFeatures)
            .add(Registries.PLACED_FEATURE, ModWorldgenProvider::placedFeatures)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldgenProvider::biomeModifiers);

    ModWorldgenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup, BUILDER, Set.of(FarmersElation.MOD_ID));
    }

    private static void configuredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        for (WildPatch patch : PATCHES) {
            // FD 야생 작물과 같은 값: 64번 시도, 가로 6칸·세로 3칸 범위.
            context.register(patch.configuredFeature(), new ConfiguredFeature<>(ModBiomeFeatures.WILD_CROP.get(),
                    new WildCropConfiguration(64, 6, 3,
                            plantOnDirt(patch.wild().get()), plantOnDirt(patch.companion()), null)));
        }
    }

    private static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        for (WildPatch patch : PATCHES) {
            context.register(patch.placedFeature(), new PlacedFeature(configured.getOrThrow(patch.configuredFeature()),
                    List.of(new WildCropRarityFilter(RARITY), InSquarePlacement.spread(),
                            PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        }
    }

    private static void biomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        for (WildPatch patch : PATCHES) {
            context.register(patch.biomeModifier(), new BiomeModifiers.AddFeaturesBiomeModifier(
                    biomes.getOrThrow(patch.biomeTag()),
                    HolderSet.direct(placed.getOrThrow(patch.placedFeature())),
                    GenerationStep.Decoration.VEGETAL_DECORATION));
        }
    }

    /** 빈 칸이고 바로 아래가 흙(minecraft:dirt 태그, 잔디 포함)일 때만 블록 하나를 놓는다. */
    private static Holder<PlacedFeature> plantOnDirt(Block block) {
        return PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(block)),
                BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.matchesTag(new Vec3i(0, -1, 0), BlockTags.DIRT)));
    }
}
