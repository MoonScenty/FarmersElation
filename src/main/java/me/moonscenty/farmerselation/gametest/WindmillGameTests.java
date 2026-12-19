package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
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

/** 풍차 방앗간 구조물 (설계 문서 12.2): 탑과 날개, 물길을 낀 밀·보리 밭, 맷돌과 곡물 상자. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WindmillGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private WindmillGameTests() {
    }

    /** 밭은 물길 덕에 젖은 경작지로 남고 밀·보리가 자라 있으며, 탑 안에 맷돌과 상자, 남쪽 벽 앞에 날개가, 마당 추수 문에 옥수수 다발이 있다. */
    @GameTest(template = "windmill/windmill", timeoutTicks = 100)
    public static void windmillTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            int wheat = 0;
            int barley = 0;
            for (int z = 1; z <= 11; z++) {
                for (int x : new int[]{0, 2, 10, 12}) {
                    BlockState soil = helper.getBlockState(at(x, 0, z));
                    helper.assertTrue(soil.is(Blocks.FARMLAND) && soil.getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE,
                            "젖은 경작지: " + x + "," + z + " " + soil);
                    BlockState crop = helper.getBlockState(at(x, 1, z));
                    wheat += crop.is(Blocks.WHEAT) ? 1 : 0;
                    barley += crop.is(ModBlocks.BARLEY_CROP.get()) ? 1 : 0;
                }
                helper.assertTrue(helper.getBlockState(at(1, 0, z)).is(Blocks.WATER), "서쪽 물길");
                helper.assertTrue(helper.getBlockState(at(11, 0, z)).is(Blocks.WATER), "동쪽 물길");
            }
            helper.assertTrue(wheat >= 14 && barley >= 14, "밀 " + wheat + ", 보리 " + barley);
            helper.assertBlockPresent(ModBlocks.MILLSTONE.get(), at(6, 1, 4));
            helper.assertTrue(helper.getBlockEntity(at(6, 1, 4)) != null, "맷돌 블록 엔티티");
            for (BlockPos sail : List.of(at(7, 10, 7), at(8, 7, 7), at(5, 4, 7), at(2, 9, 7))) {
                helper.assertBlockPresent(Blocks.WHITE_WOOL, sail);
            }
            helper.assertBlockPresent(Blocks.SPRUCE_LOG, at(6, 8, 7));
            helper.assertBlockPresent(Blocks.STRIPPED_SPRUCE_LOG, at(6, 4, 11));
            for (int x : new int[]{5, 7}) {
                helper.assertBlockPresent(ModBlocks.CORN_BUNCH.get(), at(x, 3, 11));
            }
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(5, 1, 3));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.WINDMILL_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 평원·해바라기 평원·사바나에만 나고, 월드 생성 경로로 13x13x13 조각 하나가 지면에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void windmillIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.WINDMILL_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_WINDMILL), "풍차가 난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.FOREST, Biomes.MEADOW, Biomes.DESERT)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_WINDMILL), "풍차가 안 난다: " + biome.location());
        }
        Structure windmill = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.WINDMILL);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = windmill.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() == 13 && box.getZSpan() == 13 && box.getYSpan() == 13, "13x13x13: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 밀가루와 곡물이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void windmillChestHoldsFlourAndGrain(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.WINDMILL_CHEST));
        int flour = 0;
        boolean grain = false;
        for (int i = 0; i < 30; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                flour += stack.is(ModItems.WHEAT_FLOUR.get()) ? 1 : 0;
                grain |= stack.is(Items.WHEAT) || stack.is(ModItems.BARLEY.get());
            }
        }
        helper.assertTrue(grain && flour >= 6, "곡물: " + grain + ", 밀가루 6묶음 이상: " + flour);
        helper.succeed();
    }

    /** 풍차 방앗간 마당에 농부 한 명이 서 있고, 사라지지 않으며, 곧 퇴비통을 일터로 잡는다. */
    @GameTest(template = "windmill/windmill", timeoutTicks = 800)
    public static void windmillHasFarmer(GameTestHelper helper) {
        helper.succeedWhen(() -> {
            var villagers = helper.getEntities(net.minecraft.world.entity.EntityType.VILLAGER);
            helper.assertTrue(villagers.size() == 1, "주민 한 명: " + villagers.size());
            var farmer = villagers.get(0);
            helper.assertTrue(farmer.getVillagerData().getProfession() == net.minecraft.world.entity.npc.VillagerProfession.FARMER
                    && farmer.isPersistenceRequired(), "농부, 사라지지 않음: " + farmer.getVillagerData());
            helper.assertTrue(farmer.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.JOB_SITE).isPresent(),
                    "퇴비통을 일터로 잡는다");
        });
    }
}
