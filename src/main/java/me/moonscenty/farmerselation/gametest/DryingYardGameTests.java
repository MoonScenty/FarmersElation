package me.moonscenty.farmerselation.gametest;

import java.util.List;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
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

/** 사암 건조장 구조물 (설계 문서 12.2): 사암 담장 안뜰의 건조대 두 줄, 줄무늬 그늘막 창고, 사막 농부. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DryingYardGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private DryingYardGameTests() {
    }

    /**
     * 건조대 열두 개에 대추야자·무화과가 2~4개씩 걸려 있고, 덜 마른 것과 다 마른 것이 섞여 있다. 창고에 압착기·보존 항아리·농산물 상자가 있고,
     * 상자는 건조장 상자이며, 담장 모서리 기둥에 랜턴이 켜져 있다.
     */
    @GameTest(template = "drying_yard/drying_yard", timeoutTicks = 100)
    public static void dryingYardTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(20, () -> {
            int raw = 0;
            int dried = 0;
            for (int z : new int[]{2, 5}) {
                for (int x = 2; x <= 7; x++) {
                    DryingRackBlockEntity rack = (DryingRackBlockEntity) helper.getBlockEntity(at(x, 1, z));
                    int items = 0;
                    for (int slot = 0; slot < DryingRackBlockEntity.SLOTS; slot++) {
                        ItemStack stack = rack.getItem(slot);
                        items += stack.isEmpty() ? 0 : 1;
                        raw += stack.is(ModItems.DATE.get()) || stack.is(ModItems.FIG.get()) ? 1 : 0;
                        dried += stack.is(ModItems.DRIED_DATE.get()) || stack.is(ModItems.DRIED_FIG.get()) ? 1 : 0;
                    }
                    helper.assertTrue(items >= 2 && items <= 4, "건조대 " + x + "," + z + ": " + items);
                }
            }
            helper.assertTrue(raw >= 6 && dried >= 6, "덜 마른 것 " + raw + ", 다 마른 것 " + dried);
            helper.assertBlockPresent(ModBlocks.FOOD_PRESS.get(), at(13, 1, 5));
            helper.assertTrue(helper.getBlockEntity(at(13, 1, 5)) != null, "압착기 블록 엔티티");
            helper.assertBlockPresent(ModBlocks.PRESERVING_JAR.get(), at(12, 1, 7));
            helper.assertBlockPresent(ModBlocks.DATE_CRATE.get(), at(11, 1, 1));
            helper.assertBlockPresent(ModBlocks.FIG_CRATE.get(), at(13, 1, 3));
            helper.assertBlockPresent(Blocks.LANTERN, at(0, 4, 0));
            helper.assertBlockPresent(Blocks.COMPOSTER, at(3, 1, 9));
            for (int z : new int[]{2, 6}) {
                helper.assertBlockPresent(ModBlocks.DRIED_FIG_STRING.get(), at(9, 3, z));
                helper.assertBlockPresent(ModBlocks.DRIED_FIG_STRING.get(), at(9, 2, z));
            }
            for (int z : new int[]{3, 5}) {
                helper.assertBlockPresent(ModBlocks.DATE_BUNCH.get(), at(9, 3, z));
            }
            for (int x : new int[]{5, 9}) {
                helper.assertBlockPresent(ModBlocks.POTTED_ALOE.get(), at(x, 1, 11));
            }
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(13, 1, 4));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.DRYING_YARD_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 사막에만 나고, 월드 생성 경로로 15x6x13 조각 하나가 지면에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingYardIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.DRYING_YARD_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.getHolderOrThrow(Biomes.DESERT).is(ModStructures.HAS_DRYING_YARD), "사막에 난다");
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SAVANNA, Biomes.BADLANDS, Biomes.BEACH)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_DRYING_YARD), "안 난다: " + biome.location());
        }
        Structure yard = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.DRYING_YARD);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = yard.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() * box.getZSpan() == 195 && box.getYSpan() == 6, "15x6x13: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 말린 과일과 갈무리 재료가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingYardChestHoldsDriedFruit(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.DRYING_YARD_CHEST));
        int dried = 0;
        int pantry = 0;
        for (int i = 0; i < 10; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                dried += stack.is(ModItems.DRIED_DATE.get()) || stack.is(ModItems.DRIED_FIG.get()) ? 1 : 0;
                pantry += stack.is(ModItems.DATE_HONEY_BAR.get()) || stack.is(net.minecraft.world.item.Items.SUGAR)
                        || stack.is(net.minecraft.world.item.Items.GLASS_BOTTLE) || stack.is(net.minecraft.world.item.Items.HONEY_BOTTLE)
                        || stack.is(ModItems.DRYING_RACK.get()) ? 1 : 0;
            }
        }
        helper.assertTrue(dried >= 10 && pantry >= 8, "말린 과일 " + dried + "묶음, 갈무리 " + pantry + "묶음");
        helper.succeed();
    }

    /** 건조대 곁에 사막 농부 한 명이 서 있고, 사라지지 않으며, 곧 퇴비통을 일터로 잡는다. */
    @GameTest(template = "drying_yard/drying_yard", timeoutTicks = 800)
    public static void dryingYardHasDesertFarmer(GameTestHelper helper) {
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
