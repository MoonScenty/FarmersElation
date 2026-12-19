package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndEnergyCrystalBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.SoilBoundCropBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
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

/** 고대 온실 구조물 (설계 문서 12.2): 틀의 밭·결정·작물, 등록과 바닥 맞춤, 실제 엔드 섬 위 배치, 종자 상자. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AncientGreenhouseGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private AncientGreenhouseGameTests() {
    }

    /** 엔드 토양은 에너지가 차 있고 작물이 그 위에 살아 있으며, 가운데 결정은 충전이 둘 남아 있다. */
    @GameTest(template = "ancient_greenhouse/ancient_greenhouse", timeoutTicks = 100)
    public static void greenhouseTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(20, () -> {
            int soils = 0;
            int crops = 0;
            for (int x = 2; x <= 8; x++) {
                for (int z : new int[]{2, 3, 7, 8}) {
                    BlockState soil = helper.getBlockState(at(x, 0, z));
                    if (soil.getBlock() instanceof EndSoilBlock) {
                        helper.assertTrue(soil.getValue(EndSoilBlock.ENERGY) == EndSoilBlock.MAX_ENERGY, "에너지가 찬 땅: " + soil);
                        soils++;
                    }
                    if (helper.getBlockState(at(x, 1, z)).getBlock() instanceof SoilBoundCropBlock) {
                        crops++;
                    }
                }
            }
            helper.assertTrue(soils == 25 && crops >= 15, "엔드 토양 25, 작물 15 이상: " + soils + ", " + crops);
            BlockState crystal = helper.getBlockState(at(5, 1, 5));
            helper.assertTrue(crystal.is(ModBlocks.END_ENERGY_CRYSTAL.get()) && crystal.getValue(EndEnergyCrystalBlock.CHARGE) == 2,
                    "충전 둘 남은 결정: " + crystal);
            helper.assertBlockPresent(ModBlocks.CRYSTAL_DOOR.get(), at(5, 1, 10));
            for (int y : new int[]{4, 3}) {
                helper.assertBlockPresent(ModBlocks.ENDER_PEPPER_STRING.get(), at(5, y, 3));
                helper.assertBlockPresent(ModBlocks.GALAXY_MUSHROOM_STRING.get(), at(5, y, 7));
            }
            for (int x : new int[]{1, 9}) {
                helper.assertBlockPresent(ModBlocks.STARLIGHT_WHEAT_BUNCH.get(), at(x, 4, 5));
            }
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(1, 1, 9));
            helper.assertTrue(chest.getLootTable() != null
                    && chest.getLootTable().location().equals(ModStructures.ANCIENT_GREENHOUSE_CHEST), "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 엔드 고지·중부에만 나고, 바닥 구조물로 시작하면 11x6x11 조각 하나가 바닥 층을 땅에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void greenhouseIsRegisteredAndFindsFloor(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.ANCIENT_GREENHOUSE_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_ANCIENT_GREENHOUSE), "난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.THE_END, Biomes.SMALL_END_ISLANDS, Biomes.END_BARRENS, Biomes.PLAINS)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_ANCIENT_GREENHOUSE), "안 난다: " + biome.location());
        }
        Structure greenhouse = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.ANCIENT_GREENHOUSE);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        ChunkPos chunk = new ChunkPos(helper.absolutePos(BlockPos.ZERO));
        StructureStart start = greenhouse.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), chunk, 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() == 11 && box.getZSpan() == 11 && box.getYSpan() == 6, "11x6x11: " + box);
        int surface = generator.getFirstFreeHeight(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        helper.assertTrue(box.minY() == surface - 1, "바닥 층이 땅을 대신한다: " + box.minY() + " / 바닥 " + surface);
        helper.succeed();
    }

    /** 실제 엔드 바깥 섬: 400청크를 훑으면 섬 윗면 여러 곳에 서고, 늘 섬 위(높이 40 이상)이다. 비율은 로그로 남긴다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void greenhouseFindsRealEndIslands(GameTestHelper helper) {
        ServerLevel end = helper.getLevel().getServer().getLevel(Level.END);
        helper.assertTrue(end != null, "엔드 차원");
        Structure greenhouse = end.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.ANCIENT_GREENHOUSE);
        ChunkGenerator generator = end.getChunkSource().getGenerator();
        int tried = 0;
        int found = 0;
        for (int cx = 0; cx < 20; cx++) {
            for (int cz = 0; cz < 20; cz++) {
                tried++;
                StructureStart start = greenhouse.generate(end.registryAccess(), generator, generator.getBiomeSource(),
                        end.getChunkSource().randomState(), end.getStructureManager(), end.getSeed(),
                        new ChunkPos(100 + cx * 7, cz * 7 - 70), 0, end, biome -> biome.is(ModStructures.HAS_ANCIENT_GREENHOUSE));
                if (start.isValid()) {
                    BoundingBox box = start.getPieces().get(0).getBoundingBox();
                    helper.assertTrue(box.minY() >= 40, "섬 위: " + box);
                    found++;
                }
            }
        }
        FarmersElation.LOGGER.info("고대 온실: 엔드 바깥 섬 {}청크 중 {}곳에 설 자리", tried, found);
        helper.assertTrue(found >= 20, "엔드 400청크 중 20곳 이상: " + found);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 엔드 작물의 심을 거리가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void greenhouseChestHoldsSeeds(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.ANCIENT_GREENHOUSE_CHEST));
        int seeds = 0;
        for (int i = 0; i < 10; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (stack.getItem() instanceof BlockItem block && block.getBlock() instanceof SoilBoundCropBlock) {
                    seeds++;
                }
            }
        }
        helper.assertTrue(seeds >= 10, "10번에 심을 거리 10묶음 이상: " + seeds);
        helper.succeed();
    }
}
