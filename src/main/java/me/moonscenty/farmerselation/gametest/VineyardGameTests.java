package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 포도 농장 구조물 (설계 문서 12.2): 틀이 제대로 서고, 월드 생성에 등록되어 있으며, 상자에 포도와 삽목이 든다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VineyardGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private static final BlockPos RED_ROOT = at(1, 1, 1);
    private static final BlockPos CHEST = at(12, 1, 2);
    private static final BlockPos BASKET = at(12, 1, 3);

    private VineyardGameTests() {
    }

    /** 틀을 그대로 놓으면 덩굴이 흙 위에 살아 있고, 익은 덩굴은 거둘 수 있으며, 상자·포도 바구니가 채워져 있고, 헛간 처마에 장식이 매달려 있다. */
    @GameTest(template = "vineyard/vineyard", timeoutTicks = 100)
    public static void vineyardTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(20, () -> {
            for (int z : new int[]{1, 4, 7}) {
                helper.assertTrue(helper.getBlockState(at(1, 1, z)).getBlock() instanceof GrapeVineBlock,
                        "줄 " + z + "의 뿌리 덩굴이 남아 있다");
            }
            helper.assertBlockPresent(ModBlocks.PINK_GRAPE_VINE.get(), at(5, 1, 7));
            helper.assertTrue(helper.getBlockState(RED_ROOT).getValue(GrapeVineBlock.AGE) == GrapeVineBlock.MAX_AGE, "익은 적포도");

            helper.assertBlockPresent(ModBlocks.GARLIC_BRAID.get(), at(10, 2, 2));
            helper.assertBlockPresent(ModBlocks.CHILI_PEPPER_STRING.get(), at(10, 2, 4));

            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(CHEST);
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.VINEYARD_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            GrapeBasketBlockEntity basket = (GrapeBasketBlockEntity) helper.getBlockEntity(BASKET);
            helper.assertTrue(basket.getGrape() == ModItems.RED_GRAPE.get() && basket.getCount() == 24,
                    "바구니에 적포도 24: " + basket.getGrape() + " " + basket.getCount());

            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            helper.useBlock(RED_ROOT, player);
            helper.assertTrue(helper.getBlockState(RED_ROOT).getValue(GrapeVineBlock.AGE) == GrapeVineBlock.SPREAD_AGE, "거두면 AGE 2");
            helper.assertTrue(helper.getEntities(EntityType.ITEM, RED_ROOT, 2.0).stream()
                    .anyMatch(e -> e.getItem().is(ModItems.RED_GRAPE.get())), "적포도가 떨어졌다");
            helper.succeed();
        });
    }

    /** 구조물·배치가 등록되어 있고, 평원·사바나에는 나지만 숲·사막에는 나지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void vineyardIsRegistered(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE).containsKey(ModStructures.VINEYARD), "구조물 등록");
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.VINEYARD_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.SAVANNA)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_VINEYARD), "포도 농장이 난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.FOREST, Biomes.DESERT, Biomes.OCEAN)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_VINEYARD), "포도 농장이 안 난다: " + biome.location());
        }
        Structure vineyard = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.VINEYARD);
        helper.assertTrue(vineyard.biomes().contains(biomes.getHolderOrThrow(Biomes.PLAINS)), "구조물 바이옴에 평원");
        helper.succeed();
    }

    /** 월드 생성 경로(지그소 풀 → 틀)로 구조물을 시작하면 13x4x10 조각 하나가 지면에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void vineyardStartsFromPool(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Structure vineyard = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.VINEYARD);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = vineyard.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(),
                new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() * box.getZSpan() == 130 && box.getYSpan() == 4, "13x4x10: " + box);
        int surface = generator.getFirstFreeHeight(box.getCenter().getX(), box.getCenter().getZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
        helper.assertTrue(box.minY() == surface - 1, "바닥 층이 지면을 대신한다: " + box.minY() + " / 지면 " + surface);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 포도와 품종이 정해진 삽목이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void vineyardChestHoldsGrapesAndCuttings(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.VINEYARD_CHEST));
        boolean grape = false;
        boolean cutting = false;
        for (int i = 0; i < 20; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                grape |= GrapeBasketBlockEntity.isGrape(stack);
                if (stack.is(ModItems.GRAPE_CUTTING.get())) {
                    helper.assertTrue(stack.get(ModDataComponents.GRAPE.get()) != null, "삽목에 품종이 있다");
                    cutting = true;
                }
            }
        }
        helper.assertTrue(grape && cutting, "포도: " + grape + ", 삽목: " + cutting);
        helper.succeed();
    }

    /** 포도 농장 헛간 곁에 농부 한 명이 서 있고, 사라지지 않으며, 곧 퇴비통을 일터로 잡는다. */
    @GameTest(template = "vineyard/vineyard", timeoutTicks = 800)
    public static void vineyardHasFarmer(GameTestHelper helper) {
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
