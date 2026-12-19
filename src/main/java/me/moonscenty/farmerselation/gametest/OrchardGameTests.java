package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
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

/** 과수원 구조물 (설계 문서 12.2): 과일나무가 썩지 않고 자라는 잎으로 서 있고, 익은 열매를 딸 수 있으며, 상자에 과일과 묘목이 든다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OrchardGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private OrchardGameTests() {
    }

    /** 나무 여덟 그루의 잎은 모두 나무에 달린 잎(자라는 잎)이고 원목과의 거리가 7보다 짧아 썩지 않는다. 익은 열매 잎은 딸 수 있다. */
    @GameTest(template = "orchard/orchard", timeoutTicks = 100)
    public static void orchardTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            int fruitLeaves = 0;
            BlockPos ripe = null;
            for (int x = 0; x < 15; x++) {
                for (int y = 1; y < 8; y++) {
                    for (int z = 0; z < 15; z++) {
                        BlockPos pos = at(x, y, z);
                        BlockState state = helper.getBlockState(pos);
                        if (state.getBlock() instanceof LeavesBlock) {
                            helper.assertFalse(state.getValue(LeavesBlock.PERSISTENT), "나무에 달린 잎: " + pos);
                            helper.assertTrue(state.getValue(LeavesBlock.DISTANCE) < LeavesBlock.DECAY_DISTANCE, "썩지 않는 거리: " + pos);
                        }
                        if (state.getBlock() instanceof FruitLeavesBlock) {
                            fruitLeaves++;
                            if (ripe == null && state.getValue(FruitLeavesBlock.AGE) == FruitLeavesBlock.MAX_AGE
                                    && state.is(ModBlocks.APPLE_LEAVES.get())) {
                                ripe = pos;
                            }
                        }
                    }
                }
            }
            helper.assertTrue(fruitLeaves >= 60, "열매 잎 60 이상: " + fruitLeaves);
            for (BlockPos trunk : List.of(at(2, 1, 2), at(7, 1, 2), at(2, 1, 7), at(12, 1, 12))) {
                helper.assertBlockPresent(Blocks.OAK_LOG, trunk);
            }
            helper.assertBlockPresent(Blocks.CHERRY_LOG, at(7, 1, 12));
            helper.assertTrue(ripe != null, "익은 사과 잎이 있다");
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            helper.useBlock(ripe, player);
            helper.assertTrue(helper.getBlockState(ripe).getValue(FruitLeavesBlock.AGE) == 0, "따면 잎으로 돌아간다");
            BlockPos picked = ripe;
            helper.assertTrue(helper.getEntities(EntityType.ITEM, picked, 3.0).stream().anyMatch(e -> e.getItem().is(Items.APPLE)),
                    "사과가 떨어졌다");
            helper.assertBlockPresent(ModBlocks.PEACH_CRATE.get(), at(6, 1, 6));
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(7, 1, 6));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.ORCHARD_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 평원·해바라기 평원·초원에만 나고, 월드 생성 경로로 15x8x15 조각 하나가 지면에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void orchardIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.ORCHARD_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_ORCHARD), "과수원이 난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.FOREST, Biomes.SAVANNA, Biomes.DESERT)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_ORCHARD), "과수원이 안 난다: " + biome.location());
        }
        Structure orchard = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.ORCHARD);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = orchard.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() == 15 && box.getZSpan() == 15 && box.getYSpan() == 8, "15x8x15: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 과일과 과일나무 묘목, 가끔 과일주가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void orchardChestHoldsFruitAndSaplings(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.ORCHARD_CHEST));
        int saplings = 0;
        boolean fruit = false;
        boolean fruitWine = false;
        for (int i = 0; i < 40; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (stack.getItem() instanceof net.minecraft.world.item.BlockItem block && block.getBlock() instanceof SaplingBlock) {
                    saplings++;
                }
                fruit |= stack.is(Items.APPLE) || stack.is(ModItems.PEAR.get()) || stack.is(ModItems.PEACH.get());
                fruitWine |= stack.is(ModItems.APPLE_CIDER.get()) || stack.is(ModItems.PEAR_WINE.get()) || stack.is(ModItems.PEACH_WINE.get());
            }
        }
        helper.assertTrue(fruit && saplings >= 40, "과일: " + fruit + ", 묘목 40묶음 이상: " + saplings);
        helper.assertTrue(fruitWine, "40번에 과일주가 나온다");
        helper.succeed();
    }

    /** 과수원 가운데 농부 한 명이 서 있고, 사라지지 않으며, 곧 퇴비통을 일터로 잡는다. */
    @GameTest(template = "orchard/orchard", timeoutTicks = 800)
    public static void orchardHasFarmer(GameTestHelper helper) {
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
