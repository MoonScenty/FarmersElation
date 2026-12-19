package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.RichSoulSoilBlock;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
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

/** 영혼 양조장 구조물 (설계 문서 12.2): 영혼포도 마당, 영혼 흙 밭, 장비와 와인 진열대, 등록과 네더 바닥 배치, 상자의 영혼 와인. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SoulBreweryGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private SoulBreweryGameTests() {
    }

    /** 영혼포도 덩굴은 영혼 흙·모래에 뿌리내린 채 살아 있고, 모닥불 둘레 영혼 흙은 기운이 차 있으며, 진열대에 영혼 와인이 꽂혀 있다. */
    @GameTest(template = "soul_brewery/soul_brewery", timeoutTicks = 100)
    public static void soulBreweryTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(20, () -> {
            for (BlockPos root : List.of(at(0, 1, 1), at(0, 1, 7), at(2, 1, 2), at(2, 1, 7))) {
                BlockState vine = helper.getBlockState(root);
                helper.assertTrue(vine.is(ModBlocks.SOUL_GRAPE_VINE.get()) && vine.getValue(GrapeVineBlock.DISTANCE) == 0, "뿌리 덩굴: " + vine);
            }
            BlockState fire = helper.getBlockState(at(8, 1, 9));
            helper.assertTrue(fire.is(Blocks.SOUL_CAMPFIRE) && fire.getValue(CampfireBlock.LIT), "영혼 모닥불: " + fire);
            int soils = 0;
            for (int x = 5; x <= 11; x++) {
                for (int z : new int[]{9, 10}) {
                    BlockState soil = helper.getBlockState(at(x, 0, z));
                    if (soil.getBlock() instanceof RichSoulSoilBlock) {
                        helper.assertTrue(soil.getValue(RichSoulSoilBlock.SOUL) == RichSoulSoilBlock.MAX_SOUL, "기운이 찬 영혼 흙: " + soil);
                        soils++;
                    }
                }
            }
            helper.assertTrue(soils == 13, "비옥한 영혼 흙 13: " + soils);
            helper.assertBlockPresent(ModBlocks.CRIMSON_AGING_BARREL.get(), at(5, 1, 3));
            helper.assertBlockPresent(ModBlocks.WARPED_AGING_BARREL.get(), at(6, 1, 3));
            for (BlockPos string : List.of(at(7, 3, 5), at(9, 3, 5), at(5, 3, 9), at(11, 3, 9))) {
                helper.assertBlockPresent(ModBlocks.BLUE_FLAME_PEPPER_STRING.get(), string);
            }
            int bottles = 0;
            for (BlockPos rack : List.of(at(10, 1, 3), at(11, 1, 3), at(10, 2, 3), at(11, 2, 3))) {
                WineRackBlockEntity entity = (WineRackBlockEntity) helper.getBlockEntity(rack);
                for (int slot = 0; slot < WineRackBlockEntity.SLOTS; slot++) {
                    ItemStack bottle = entity.getBottle(slot);
                    if (!bottle.isEmpty()) {
                        var grape = bottle.get(ModDataComponents.GRAPE.get());
                        helper.assertTrue(grape == ModItems.SOUL_GRAPE.get() || grape == ModItems.CRIMSON_GRAPE.get(), "네더 품종: " + bottle);
                        bottles++;
                    }
                }
            }
            helper.assertTrue(bottles == 7, "진열대 병 7: " + bottles);
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(11, 1, 7));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.SOUL_BREWERY_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 영혼 모래 골짜기에만 나고, 바닥 구조물로 시작하면 14x8x11 조각 하나가 바닥 층을 땅에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulBreweryIsRegisteredAndFindsFloor(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.SOUL_BREWERY_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.getHolderOrThrow(Biomes.SOUL_SAND_VALLEY).is(ModStructures.HAS_SOUL_BREWERY), "영혼 모래 골짜기에 난다");
        for (ResourceKey<Biome> biome : List.of(Biomes.NETHER_WASTES, Biomes.CRIMSON_FOREST, Biomes.BASALT_DELTAS, Biomes.PLAINS)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_SOUL_BREWERY), "안 난다: " + biome.location());
        }
        Structure brewery = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.SOUL_BREWERY);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        ChunkPos chunk = new ChunkPos(helper.absolutePos(BlockPos.ZERO));
        StructureStart start = brewery.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), chunk, 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() * box.getZSpan() == 154 && box.getYSpan() == 8, "14x8x11: " + box);
        int surface = generator.getFirstFreeHeight(chunk.getMiddleBlockX(), chunk.getMiddleBlockZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        helper.assertTrue(box.minY() == surface - 1, "바닥 층이 땅을 대신한다: " + box.minY() + " / 바닥 " + surface);
        helper.succeed();
    }

    /** 실제 네더: 400청크를 훑으면 영혼 모래 골짜기의 고른 바닥 몇 곳에 서고, 늘 용암 바다 위·천장 아래이다. 비율은 로그로 남긴다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void soulBreweryFindsRealNetherFloors(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "네더 차원");
        Structure brewery = nether.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.SOUL_BREWERY);
        ChunkGenerator generator = nether.getChunkSource().getGenerator();
        int tried = 0;
        int found = 0;
        for (int cx = 0; cx < 20; cx++) {
            for (int cz = 0; cz < 20; cz++) {
                tried++;
                StructureStart start = brewery.generate(nether.registryAccess(), generator, generator.getBiomeSource(),
                        nether.getChunkSource().randomState(), nether.getStructureManager(), nether.getSeed(),
                        new ChunkPos(cx * 7 - 70, cz * 7 - 70), 0, nether, biome -> biome.is(ModStructures.HAS_SOUL_BREWERY));
                if (start.isValid()) {
                    BoundingBox box = start.getPieces().get(0).getBoundingBox();
                    helper.assertTrue(box.minY() >= generator.getSeaLevel() && box.maxY() < 120, "용암 바다 위, 천장 아래: " + box);
                    found++;
                }
            }
        }
        FarmersElation.LOGGER.info("영혼 양조장: 네더 {}청크 중 {}곳에 설 자리", tried, found);
        helper.assertTrue(found >= 3, "네더 400청크 중 3곳 이상: " + found);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 영혼·진홍포도 병입 와인이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulBreweryChestHoldsSoulWine(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.SOUL_BREWERY_CHEST));
        int wines = 0;
        for (int i = 0; i < 10; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (stack.is(ModItems.BOTTLED_WINE.get())) {
                    var grape = stack.get(ModDataComponents.GRAPE.get());
                    helper.assertTrue(grape == ModItems.SOUL_GRAPE.get() || grape == ModItems.CRIMSON_GRAPE.get(), "네더 품종 와인: " + stack);
                    wines++;
                }
            }
        }
        helper.assertTrue(wines >= 10, "10번에 와인 10병 이상: " + wines);
        helper.succeed();
    }

    /** 영혼 양조장에도 와인 양조사 한 명이 서 있고, 진홍·뒤틀린 숙성통을 일터로 잡는다. */
    @GameTest(template = "soul_brewery/soul_brewery", timeoutTicks = 800)
    public static void soulBreweryHasVintner(GameTestHelper helper) {
        helper.succeedWhen(() -> {
            var villagers = helper.getEntities(net.minecraft.world.entity.EntityType.VILLAGER);
            helper.assertTrue(villagers.size() == 1, "주민 한 명: " + villagers.size());
            var vintner = villagers.get(0);
            helper.assertTrue(vintner.getVillagerData().getProfession() == me.moonscenty.farmerselation.registry.ModVillagers.VINTNER.get()
                    && vintner.isPersistenceRequired(), "와인 양조사, 사라지지 않음: " + vintner.getVillagerData());
            helper.assertTrue(vintner.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE).isPresent(),
                    "숙성통을 일터로 잡는다");
        });
    }
}
