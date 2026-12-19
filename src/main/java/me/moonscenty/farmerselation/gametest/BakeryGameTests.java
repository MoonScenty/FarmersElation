package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.CampfireBlock;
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

/** 제과점 구조물 (설계 문서 12.2): 화덕과 굴뚝, 반죽대·버터 교반기, 계산대의 케이크와 파이, 뒤뜰 밀 밭, 상자의 제빵 재료. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BakeryGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private BakeryGameTests() {
    }

    /** 화덕·반죽대·교반기가 블록 엔티티와 함께 서 있고, 계산대의 케이크·파이와 매단 장식이 떨어지지 않으며, 굴뚝 모닥불은 켜져 있고 밭은 젖어 있다. */
    @GameTest(template = "bakery/bakery", timeoutTicks = 100)
    public static void bakeryTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            BlockState oven = helper.getBlockState(at(3, 1, 2));
            helper.assertTrue(oven.is(ModBlocks.BAKING_OVEN.get()) && oven.getValue(BakingOvenBlock.FACING) == Direction.SOUTH,
                    "남쪽을 보는 화덕: " + oven);
            for (BlockPos machine : List.of(at(3, 1, 2), at(5, 1, 2), at(6, 1, 2))) {
                helper.assertTrue(helper.getBlockEntity(machine) != null, "블록 엔티티: " + machine);
            }
            helper.assertBlockPresent(ModBlocks.KNEADING_BOARD.get(), at(5, 1, 2));
            helper.assertBlockPresent(ModBlocks.BUTTER_CHURN.get(), at(6, 1, 2));
            helper.assertBlockPresent(Blocks.CAKE, at(2, 2, 4));
            helper.assertBlockPresent(vectorwing.farmersdelight.common.registry.ModBlocks.APPLE_PIE.get(), at(4, 2, 4));
            helper.assertBlockPresent(ModBlocks.CHERRY_PIE.get(), at(6, 2, 4));
            for (int x : new int[]{2, 8}) {
                helper.assertBlockPresent(ModBlocks.GARLIC_BRAID.get(), at(x, 3, 4));
            }
            for (int x : new int[]{4, 6}) {
                helper.assertBlockPresent(ModBlocks.CHILI_PEPPER_STRING.get(), at(x, 3, 4));
                helper.assertBlockPresent(ModBlocks.CORN_BUNCH.get(), at(x, 2, 8));
            }
            BlockState fire = helper.getBlockState(at(3, 9, 1));
            helper.assertTrue(fire.is(Blocks.CAMPFIRE) && fire.getValue(CampfireBlock.LIT), "굴뚝 모닥불: " + fire);
            int wheat = 0;
            for (int z = 1; z <= 7; z++) {
                for (int x : new int[]{10, 12}) {
                    BlockState soil = helper.getBlockState(at(x, 0, z));
                    helper.assertTrue(soil.is(Blocks.FARMLAND) && soil.getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE,
                            "젖은 경작지: " + soil);
                    wheat += helper.getBlockState(at(x, 1, z)).is(Blocks.WHEAT) ? 1 : 0;
                }
            }
            helper.assertTrue(wheat >= 9, "밀 9 이상: " + wheat);
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(8, 1, 2));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.BAKERY_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 평원·해바라기 평원·초원·눈 덮인 평원에만 나고, 월드 생성 경로로 13x10x11 조각 하나가 지면에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void bakeryIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.BAKERY_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.SNOWY_PLAINS)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_BAKERY), "제과점이 난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.FOREST, Biomes.SAVANNA, Biomes.DESERT)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_BAKERY), "제과점이 안 난다: " + biome.location());
        }
        Structure bakery = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.BAKERY);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = bakery.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() * box.getZSpan() == 143 && box.getYSpan() == 10, "13x10x11: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 밀가루와 구운 것이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void bakeryChestHoldsBakingGoods(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.BAKERY_CHEST));
        int flour = 0;
        int baked = 0;
        for (int i = 0; i < 10; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                flour += stack.is(ModItems.WHEAT_FLOUR.get()) ? 1 : 0;
                baked += stack.is(Items.BREAD) || stack.is(Items.COOKIE) || stack.is(Items.PUMPKIN_PIE)
                        || stack.is(ModItems.CHERRY_PIE.get()) || stack.is(ModItems.CHERRY_PIE_SLICE.get()) ? 1 : 0;
            }
        }
        helper.assertTrue(flour >= 3 && baked >= 10, "밀가루 " + flour + "묶음, 구운 것 " + baked + "묶음");
        helper.succeed();
    }
}
