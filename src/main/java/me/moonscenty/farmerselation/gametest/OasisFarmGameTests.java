package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 오아시스 농장 구조물 (설계 문서 12.2): 연못과 야자수, 모래 밭의 사막 작물 넷, 그늘막 아래 건조대와 상자, 사막 농부. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OasisFarmGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓고, 틀 맨 아래는 사암 받침층이라 설계 좌표(y 0 = 모래 바닥)에 y 2를 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 2, z);
    }

    private OasisFarmGameTests() {
    }

    /** 연못 물, 사탕수수, 지워지지 않는 야자수 잎, 네 밭의 작물이 모래 위에 남아 있고, 건조대에 과일이 걸려 있으며 상자는 오아시스 상자다. */
    @GameTest(template = "oasis_farm/oasis_farm", timeoutTicks = 100)
    public static void oasisFarmTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            for (int x = 7; x <= 9; x++) {
                for (int z = 7; z <= 9; z++) {
                    helper.assertTrue(helper.getBlockState(at(x, 0, z)).getFluidState().is(Fluids.WATER), "연못 물: " + x + "," + z);
                }
            }
            helper.assertBlockPresent(Blocks.SUGAR_CANE, at(6, 2, 8));
            BlockState crown = helper.getBlockState(at(6, 8, 5));
            helper.assertTrue(crown.is(Blocks.JUNGLE_LEAVES) && crown.getValue(LeavesBlock.PERSISTENT), "야자수 잎: " + crown);
            helper.assertBlockPresent(Blocks.JUNGLE_LOG, at(5, 1, 5));
            for (BlockPos trunk : List.of(at(6, 7, 5), at(10, 7, 11))) {
                for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                    helper.assertBlockPresent(ModBlocks.DATE_BUNCH.get(), trunk.relative(side));
                }
            }
            helper.assertBlockPresent(ModBlocks.DATE_BUNCH.get(), at(4, 3, 7));
            helper.assertBlockPresent(ModBlocks.DATE_BUNCH.get(), at(4, 3, 9));
            helper.assertBlockPresent(ModBlocks.DRIED_FIG_STRING.get(), at(4, 3, 8));
            helper.assertBlockPresent(ModBlocks.DRIED_FIG_STRING.get(), at(4, 2, 8));
            helper.assertBlockPresent(ModBlocks.POTTED_ALOE.get(), at(1, 2, 8));
            helper.assertBlockPresent(ModBlocks.POTTED_ALOE.get(), at(14, 2, 7));
            Map<Block, int[]> beds = Map.of(ModBlocks.DATE_CROP.get(), new int[]{1, 1}, ModBlocks.DRAGON_FRUIT_CROP.get(), new int[]{11, 1},
                    ModBlocks.FIG_CROP.get(), new int[]{1, 13}, ModBlocks.ALOE_CROP.get(), new int[]{11, 13});
            beds.forEach((crop, corner) -> {
                int count = 0;
                for (int x = corner[0]; x < corner[0] + 5; x++) {
                    for (int z = corner[1]; z < corner[1] + 3; z++) {
                        count += helper.getBlockState(at(x, 1, z)).is(crop) ? 1 : 0;
                        helper.assertBlockPresent(Blocks.SAND, at(x, 0, z));
                    }
                }
                helper.assertTrue(count == 15, crop + " 15포기: " + count);
            });
            DryingRackBlockEntity dates = (DryingRackBlockEntity) helper.getBlockEntity(at(2, 1, 7));
            DryingRackBlockEntity figs = (DryingRackBlockEntity) helper.getBlockEntity(at(3, 1, 7));
            helper.assertTrue(dates.getItem(0).is(ModItems.DATE.get()) && dates.getItem(3).is(ModItems.DATE.get()), "대추야자를 말린다");
            helper.assertTrue(figs.getItem(0).is(ModItems.FIG.get()) && figs.getItem(3).isEmpty(), "무화과 셋을 말린다");
            for (Block crate : List.of(ModBlocks.DATE_CRATE.get(), ModBlocks.DRAGON_FRUIT_CRATE.get(), ModBlocks.FIG_CRATE.get(),
                    ModBlocks.ALOE_CRATE.get())) {
                boolean found = false;
                for (BlockPos pos : List.of(at(14, 1, 7), at(15, 1, 7), at(15, 2, 7), at(15, 1, 8))) {
                    found |= helper.getBlockState(pos).is(crate);
                }
                helper.assertTrue(found, "상자 더미: " + crate);
            }
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(2, 1, 9));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.OASIS_FARM_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 사막에만 나고, 월드 생성 경로로 17x11x17 조각 하나가 받침층을 땅에 묻고 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void oasisFarmIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.OASIS_FARM_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.getHolderOrThrow(Biomes.DESERT).is(ModStructures.HAS_OASIS_FARM), "사막에 난다");
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SAVANNA, Biomes.BADLANDS, Biomes.BEACH)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_OASIS_FARM), "안 난다: " + biome.location());
        }
        Structure oasis = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.OASIS_FARM);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = oasis.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        int surface = generator.getFirstFreeHeight(box.getCenter().getX(), box.getCenter().getZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        helper.assertTrue(box.minY() == surface - 2, "받침층은 지표 아래, 모래 바닥은 지표 자리: " + box.minY() + " / " + surface);
        helper.assertTrue(box.getXSpan() == 17 && box.getZSpan() == 17 && box.getYSpan() == 11, "17x11x17: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 사막 작물 씨앗과 사막 작물 요리가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void oasisChestHoldsDesertGoods(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.OASIS_FARM_CHEST));
        int seeds = 0;
        int foods = 0;
        for (int i = 0; i < 10; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                seeds += stack.is(ModItems.DATE_PIT.get()) || stack.is(ModItems.DRAGON_FRUIT_SEEDS.get()) || stack.is(ModItems.FIG_SEEDS.get())
                        || stack.is(ModItems.ALOE.get()) ? 1 : 0;
                foods += stack.is(ModItems.DRIED_DATE.get()) || stack.is(ModItems.DRIED_FIG.get()) || stack.is(ModItems.DATE_HONEY_BAR.get())
                        || stack.is(ModItems.ALOE_JUICE.get()) || stack.is(ModItems.DRAGON_FRUIT_JUICE.get()) ? 1 : 0;
            }
        }
        helper.assertTrue(seeds >= 5 && foods >= 10, "씨앗 " + seeds + "묶음, 요리 " + foods + "묶음");
        helper.succeed();
    }

    /** 상자 더미 곁에 사막 농부 한 명이 서 있고, 사라지지 않으며, 곧 퇴비통을 일터로 잡는다. */
    @GameTest(template = "oasis_farm/oasis_farm", timeoutTicks = 800)
    public static void oasisFarmHasDesertFarmer(GameTestHelper helper) {
        helper.succeedWhen(() -> {
            var villagers = helper.getEntities(EntityType.VILLAGER);
            helper.assertTrue(villagers.size() == 1, "주민 한 명: " + villagers.size());
            var farmer = villagers.get(0);
            helper.assertTrue(farmer.getVillagerData().getProfession() == VillagerProfession.FARMER
                    && farmer.getVillagerData().getType() == VillagerType.DESERT && farmer.isPersistenceRequired(),
                    "사막 농부, 사라지지 않음: " + farmer.getVillagerData());
            helper.assertTrue(farmer.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent(), "퇴비통을 일터로 잡는다");
        });
    }
}
