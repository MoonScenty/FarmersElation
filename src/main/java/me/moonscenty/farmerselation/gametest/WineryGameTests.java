package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.item.WineGrade;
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

/** 와인 양조장 구조물 (설계 문서 12.2): 틀의 장비와 와인 진열대, 등록, 월드 생성 시작, 상자의 와인. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WineryGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private WineryGameTests() {
    }

    /** 장비가 제자리에 있고, 와인 진열대에는 품종·숙성이 붙은 병입 와인이 꽂혀 있으며, 상자는 와인 상자 루트 테이블을 쓴다. */
    @GameTest(template = "winery/winery", timeoutTicks = 100)
    public static void wineryTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(20, () -> {
            for (int x : new int[]{2, 3, 4}) {
                helper.assertBlockPresent(ModBlocks.OAK_AGING_BARREL.get(), at(x, 1, 2));
            }
            helper.assertBlockPresent(ModBlocks.FOOD_PRESS.get(), at(2, 1, 4));
            helper.assertBlockPresent(ModBlocks.FERMENTATION_VAT.get(), at(2, 1, 5));
            helper.assertBlockPresent(ModBlocks.BOTTLING_STATION.get(), at(8, 1, 4));
            helper.assertBlockPresent(ModBlocks.YEAST_CULTIVATOR.get(), at(8, 1, 5));
            helper.assertBlockPresent(Blocks.SPRUCE_DOOR, at(5, 1, 7));
            // 맥주: 둘째 발효통에 다 된 맥주 세 병, 문 밖에 2칸짜리 홉 두 그루와 홉 상자.
            FermentationVatBlockEntity beer = (FermentationVatBlockEntity) helper.getBlockEntity(at(2, 1, 6));
            helper.assertTrue(beer.getLiquid().is(ModItems.BEER.get()) && beer.getLiquid().getCount() == 3, "맥주 세 병: " + beer.getLiquid());
            for (int x : new int[]{1, 2}) {
                helper.assertBlockPresent(ModBlocks.HOPS_CROP.get(), at(x, 1, 8));
                helper.assertBlockPresent(ModBlocks.HOPS_CROP.get(), at(x, 2, 8));
            }
            helper.assertBlockPresent(ModBlocks.HOPS_CRATE.get(), at(8, 1, 8));
            for (int x : new int[]{3, 5, 7}) {
                helper.assertBlockPresent(ModBlocks.DRIED_HOPS_BUNCH.get(), at(x, 3, 4));
            }

            int bottles = 0;
            for (BlockPos rack : List.of(at(7, 1, 2), at(8, 1, 2), at(7, 2, 2), at(8, 2, 2))) {
                WineRackBlockEntity entity = (WineRackBlockEntity) helper.getBlockEntity(rack);
                for (int slot = 0; slot < WineRackBlockEntity.SLOTS; slot++) {
                    ItemStack bottle = entity.getBottle(slot);
                    if (!bottle.isEmpty()) {
                        helper.assertTrue(bottle.is(ModItems.BOTTLED_WINE.get()) && bottle.get(ModDataComponents.GRAPE.get()) != null
                                && bottle.get(ModDataComponents.WINE_AGE.get()) != null, "품종·숙성이 붙은 병: " + bottle);
                        bottles++;
                    }
                }
            }
            helper.assertTrue(bottles == 9, "진열대 병 9: " + bottles);

            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(8, 1, 6));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.WINERY_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 구조물·배치가 등록되어 있고, 평원·사바나에는 나지만 초원·숲에는 나지 않는다. 월드 생성 경로로 11x8x9 조각 하나가 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void wineryIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.WINERY_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_WINERY), "양조장이 난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.MEADOW, Biomes.FOREST, Biomes.DESERT)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_WINERY), "양조장이 안 난다: " + biome.location());
        }
        Structure winery = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.WINERY);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = winery.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() * box.getZSpan() == 99 && box.getYSpan() == 8, "11x8x9: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 보통 등급 이상의 병입 와인과, 홉이나 맥주, 과일주, 쌀 술이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void wineryChestHoldsWine(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.WINERY_CHEST));
        int wines = 0;
        int brewing = 0;
        int fruitWines = 0;
        int riceWines = 0;
        int meadOrBerry = 0;
        int sparkling = 0;
        for (int i = 0; i < 120; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (stack.is(ModItems.BOTTLED_WINE.get())) {
                    Long age = stack.get(ModDataComponents.WINE_AGE.get());
                    helper.assertTrue(stack.get(ModDataComponents.GRAPE.get()) != null && age != null
                            && age >= WineGrade.COMMON.ticks(), "보통 등급 이상: " + stack);
                    wines++;
                } else if (stack.is(ModItems.HOPS.get()) || stack.is(ModItems.BEER.get()) || stack.is(ModItems.DARK_BEER.get())) {
                    brewing++;
                } else if (stack.is(ModItems.APPLE_CIDER.get()) || stack.is(ModItems.PEAR_WINE.get()) || stack.is(ModItems.PEACH_WINE.get())
                        || stack.is(ModItems.GREEN_PLUM_WINE.get())) {
                    fruitWines++;
                } else if (stack.is(ModItems.MAKGEOLLI.get()) || stack.is(ModItems.CHEONGJU.get())) {
                    riceWines++;
                } else if (stack.is(ModItems.MEAD.get()) || stack.is(ModItems.BERRY_WINE.get())) {
                    meadOrBerry++;
                } else if (stack.is(ModItems.SPARKLING_WINE.get())) {
                    sparkling++;
                }
            }
        }
        helper.assertTrue(wines >= 120, "120번에 와인 120병 이상: " + wines);
        helper.assertTrue(brewing > 0, "120번에 홉이나 맥주가 나온다");
        helper.assertTrue(fruitWines > 0, "120번에 과일주가 나온다");
        helper.assertTrue(riceWines > 0, "120번에 쌀 술이 나온다");
        helper.assertTrue(meadOrBerry > 0, "120번에 벌꿀주나 베리 와인이 나온다");
        helper.assertTrue(sparkling > 0, "120번에 스파클링 와인이 나온다");
        helper.succeed();
    }

    /** 와인 양조사 한 명이 서 있고, 사라지지 않으며, 곧 숙성통을 일터로 잡는다. */
    @GameTest(template = "winery/winery", timeoutTicks = 800)
    public static void wineryHasVintner(GameTestHelper helper) {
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
