package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock;
import me.moonscenty.farmerselation.block.SoilBoundCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 버려진 네더 농장 구조물 (설계 문서 12.2): 틀의 밭·관개로·작물, 등록과 동굴 바닥 배치, 종자 상자. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AbandonedNetherFarmGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private AbandonedNetherFarmGameTests() {
    }

    /** 밭의 화산 토양은 달궈져 있고 작물은 그 위에 살아 있으며, 관개로 앞쪽은 용암이 차 있고 끝은 말라 있다. 상자는 네더 농장 루트 테이블. */
    @GameTest(template = "abandoned_nether_farm/abandoned_nether_farm", timeoutTicks = 100)
    public static void netherFarmTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(20, () -> {
            int soils = 0;
            int crops = 0;
            for (int x : new int[]{1, 2, 3, 4, 6, 7, 8, 9}) {
                for (int z = 1; z <= 7; z++) {
                    BlockState soil = helper.getBlockState(at(x, 0, z));
                    if (soil.getBlock() instanceof VolcanicSoilBlock) {
                        helper.assertTrue(soil.getValue(VolcanicSoilBlock.HEAT) == VolcanicSoilBlock.MAX_HEAT, "달궈진 땅: " + soil);
                        soils++;
                    }
                    if (helper.getBlockState(at(x, 1, z)).getBlock() instanceof SoilBoundCropBlock) {
                        crops++;
                    }
                }
            }
            helper.assertTrue(soils == 50 && crops >= 25, "화산 토양 50, 작물 25 이상: " + soils + ", " + crops);
            helper.assertTrue(helper.getBlockState(at(5, 0, 3)).getValue(LavaIrrigationChannelBlock.FILLED), "관개로에 용암");
            helper.assertFalse(helper.getBlockState(at(5, 0, 7)).getValue(LavaIrrigationChannelBlock.FILLED), "관개로 끝은 마름");
            helper.assertBlockPresent(ModBlocks.ASH_COMPOST.get(), at(8, 1, 9));
            helper.assertBlockPresent(ModBlocks.FLAME_PEPPER_STRING.get(), at(7, 2, 9));
            helper.assertBlockPresent(ModBlocks.FLAME_PEPPER_STRING.get(), at(8, 2, 8));
            helper.assertBlockPresent(ModBlocks.ASH_WHEAT_BUNCH.get(), at(9, 2, 9));
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(9, 1, 9));
            helper.assertTrue(chest.getLootTable() != null
                    && chest.getLootTable().location().equals(ModStructures.ABANDONED_NETHER_FARM_CHEST), "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 네더 황무지·현무암 삼각주에만 나고, 동굴 바닥 구조물로 시작하면 11x5x11 조각 하나가 바닥 층을 땅에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherFarmIsRegisteredAndFindsFloor(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.ABANDONED_NETHER_FARM_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.NETHER_WASTES, Biomes.BASALT_DELTAS)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_ABANDONED_NETHER_FARM), "난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.CRIMSON_FOREST, Biomes.SOUL_SAND_VALLEY, Biomes.PLAINS)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_ABANDONED_NETHER_FARM), "안 난다: " + biome.location());
        }
        Structure farm = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.ABANDONED_NETHER_FARM);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        ChunkPos chunk = new ChunkPos(helper.absolutePos(BlockPos.ZERO));
        StructureStart start = farm.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), chunk, 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() == 11 && box.getZSpan() == 11 && box.getYSpan() == 5, "11x5x11: " + box);
        int surface = generator.getFirstFreeHeight(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        helper.assertTrue(box.minY() == surface - 1, "바닥 층이 땅을 대신한다: " + box.minY() + " / 바닥 " + surface);
        helper.succeed();
    }

    /**
     * 실제 네더 지형: 400청크를 훑으면 네더 황무지·현무암 삼각주의 고른 동굴 바닥 스무 곳 넘게 서고, 늘 용암 바다보다 높고
     * 틀 위가 기반암 천장에 닿지 않는다. 비율은 로그로 남긴다 (배치 격자 16청크 중 한 번 시도와 곱해 실제 밀도가 된다).
     */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void netherFarmFindsRealNetherFloors(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        helper.assertTrue(nether != null, "네더 차원");
        Structure farm = nether.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.ABANDONED_NETHER_FARM);
        ChunkGenerator generator = nether.getChunkSource().getGenerator();
        int tried = 0;
        int found = 0;
        for (int cx = 0; cx < 20; cx++) {
            for (int cz = 0; cz < 20; cz++) {
                tried++;
                StructureStart start = farm.generate(nether.registryAccess(), generator, generator.getBiomeSource(),
                        nether.getChunkSource().randomState(), nether.getStructureManager(), nether.getSeed(),
                        new ChunkPos(cx * 7 - 70, cz * 7 - 70), 0, nether, biome -> biome.is(ModStructures.HAS_ABANDONED_NETHER_FARM));
                if (start.isValid()) {
                    BoundingBox box = start.getPieces().get(0).getBoundingBox();
                    helper.assertTrue(box.minY() >= generator.getSeaLevel() && box.maxY() < 120, "용암 바다 위, 천장 아래: " + box);
                    found++;
                }
            }
        }
        FarmersElation.LOGGER.info("버려진 네더 농장: 네더 {}청크 중 {}곳에 설 자리", tried, found);
        helper.assertTrue(found >= 20, "네더 400청크 중 20곳 이상: " + found);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 화산 토양 작물의 씨앗이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherFarmChestHoldsSeeds(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.ABANDONED_NETHER_FARM_CHEST));
        int seeds = 0;
        for (int i = 0; i < 10; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (stack.getItem() instanceof net.minecraft.world.item.BlockItem block
                        && block.getBlock() instanceof SoilBoundCropBlock) {
                    seeds++;
                }
            }
        }
        helper.assertTrue(seeds >= 10, "10번에 심을 거리 10묶음 이상: " + seeds);
        helper.succeed();
    }
}
