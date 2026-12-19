package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModVillagers;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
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

/** 선술집 구조물 (설계 문서 12.2): 화덕과 요리 냄비, 술이 담긴 발효통 셋, 술판과 탁자, 처마 밑 홉, 상자의 술과 안주. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TavernGameTests {
    /** 게임 테스트는 구조물 블록 위 한 칸에 틀을 놓으므로, 틀 좌표에 y 1을 더한다. */
    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y + 1, z);
    }

    private TavernGameTests() {
    }

    /** 장비와 상자가 블록 엔티티와 함께 서 있고, 술판·탁자·매단 장식·홉이 떨어지지 않으며, 굴뚝 모닥불은 켜져 있다. 맥주통에서 빈 병으로 맥주를 뜬다. */
    @GameTest(template = "tavern/tavern", timeoutTicks = 100)
    public static void tavernTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            helper.assertBlockPresent(vectorwing.farmersdelight.common.registry.ModBlocks.STOVE.get(), at(2, 1, 2));
            helper.assertBlockPresent(vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get(), at(2, 2, 2));
            helper.assertBlockPresent(ModBlocks.BAKING_OVEN.get(), at(3, 1, 2));
            helper.assertBlockPresent(ModBlocks.OAK_AGING_BARREL.get(), at(8, 1, 2));
            for (BlockPos machine : List.of(at(2, 1, 2), at(2, 2, 2), at(3, 1, 2), at(8, 1, 2))) {
                helper.assertTrue(helper.getBlockEntity(machine) != null, "블록 엔티티: " + machine);
            }
            List<Item> drinks = List.of(ModItems.BEER.get(), ModItems.APPLE_CIDER.get(), ModItems.MAKGEOLLI.get());
            for (int i = 0; i < drinks.size(); i++) {
                FermentationVatBlockEntity vat = helper.getBlockEntity(at(5 + i, 1, 2));
                helper.assertTrue(vat.getLiquid().is(drinks.get(i)) && vat.hasFinishedLiquid(), "다 된 술: " + vat.getLiquid());
            }
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            helper.useBlock(at(5, 1, 2), player);
            helper.assertTrue(player.getInventory().countItem(ModItems.BEER.get()) == 1, "빈 병으로 맥주를 뜬다");

            helper.assertBlockPresent(ModBlocks.CHEESE_PLATTER_BLOCK.get(), at(4, 2, 4));
            helper.assertBlockPresent(Blocks.CANDLE, at(2, 2, 4));
            var mugs = java.util.Map.of(at(3, 2, 4), ModItems.DARK_BEER.get(), at(5, 2, 4), ModItems.BEER.get(),
                    at(9, 2, 5), ModItems.BERRY_WINE.get(), at(9, 2, 9), ModItems.WHEAT_BEER.get());
            mugs.forEach((pos, drink) -> {
                helper.assertBlockPresent(ModBlocks.BEER_MUG.get(), pos);
                me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity mug = helper.getBlockEntity(pos);
                helper.assertTrue(mug.getDrink().is(drink), "잔에 든 술: " + mug.getDrink());
            });
            for (int x : new int[]{3, 6, 9}) {
                helper.assertBlockPresent(Blocks.LANTERN, at(x, 3, 4));
            }
            for (int x : new int[]{2, 10}) {
                helper.assertBlockPresent(ModBlocks.GARLIC_BRAID.get(), at(x, 3, 4));
            }
            for (int x : new int[]{4, 8}) {
                helper.assertBlockPresent(ModBlocks.DRIED_HOPS_BUNCH.get(), at(x, 3, 4));
            }
            for (int x : new int[]{5, 7}) {
                helper.assertBlockPresent(ModBlocks.CHILI_PEPPER_STRING.get(), at(x, 3, 4));
                helper.assertBlockPresent(ModBlocks.CORN_BUNCH.get(), at(x, 2, 8));
            }
            for (int x : new int[]{1, 2}) {
                helper.assertBlockPresent(ModBlocks.HOPS_CROP.get(), at(x, 1, 8));
                helper.assertBlockPresent(ModBlocks.HOPS_CROP.get(), at(x, 2, 8));
            }
            BlockState fire = helper.getBlockState(at(3, 9, 1));
            helper.assertTrue(fire.is(Blocks.CAMPFIRE) && fire.getValue(CampfireBlock.LIT), "굴뚝 모닥불: " + fire);
            ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at(9, 1, 2));
            helper.assertTrue(chest.getLootTable() != null && chest.getLootTable().location().equals(ModStructures.TAVERN_CHEST),
                    "상자 루트 테이블: " + chest.getLootTable());
            helper.succeed();
        });
    }

    /** 와인 양조사와 요리사가 한 명씩 있고, 사라지지 않으며, 숙성통과 화덕을 일터로 잡는다. */
    @GameTest(template = "tavern/tavern", timeoutTicks = 800)
    public static void tavernHasVintnerAndChef(GameTestHelper helper) {
        helper.succeedWhen(() -> {
            List<Villager> villagers = helper.getEntities(EntityType.VILLAGER);
            helper.assertTrue(villagers.size() == 2, "주민 둘: " + villagers.size());
            for (var profession : List.of(ModVillagers.VINTNER.get(), ModVillagers.CHEF.get())) {
                Villager villager = villagers.stream().filter(v -> v.getVillagerData().getProfession() == profession).findFirst().orElse(null);
                helper.assertTrue(villager != null && villager.isPersistenceRequired(), "사라지지 않는 주민: " + profession);
                helper.assertTrue(villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent(), "일터를 잡는다: " + profession);
            }
        });
    }

    /** 평원·해바라기 평원·사바나·눈 덮인 평원에만 나고, 월드 생성 경로로 13x10x11 조각 하나가 지면에 맞춰 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void tavernIsRegisteredAndStarts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        helper.assertTrue(access.registryOrThrow(Registries.STRUCTURE_SET).containsKey(ModStructures.TAVERN_SET), "배치 등록");
        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA, Biomes.SNOWY_PLAINS)) {
            helper.assertTrue(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_TAVERN), "선술집이 난다: " + biome.location());
        }
        for (ResourceKey<Biome> biome : List.of(Biomes.FOREST, Biomes.MEADOW, Biomes.DESERT)) {
            helper.assertFalse(biomes.getHolderOrThrow(biome).is(ModStructures.HAS_TAVERN), "선술집이 안 난다: " + biome.location());
        }
        Structure tavern = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.TAVERN);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        StructureStart start = tavern.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new ChunkPos(helper.absolutePos(BlockPos.ZERO)), 0, level, biome -> true);
        helper.assertTrue(start.isValid() && start.getPieces().size() == 1, "조각 하나: " + start.getPieces());
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        helper.assertTrue(box.getXSpan() * box.getZSpan() == 143 && box.getYSpan() == 10, "13x10x11: " + box);
        helper.succeed();
    }

    /** 상자를 여러 번 굴리면 굴릴 때마다 술과 안주가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void tavernChestHoldsDrinksAndDishes(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ModStructures.TAVERN_CHEST));
        List<Item> drinks = List.of(ModItems.BEER.get(), ModItems.WHEAT_BEER.get(), ModItems.DARK_BEER.get(), ModItems.APPLE_CIDER.get(),
                ModItems.PEAR_WINE.get(), ModItems.PEACH_WINE.get(), ModItems.MAKGEOLLI.get(), ModItems.CHEONGJU.get(),
                ModItems.MEAD.get(), ModItems.BERRY_WINE.get(), ModItems.GREEN_PLUM_WINE.get(), ModItems.SPARKLING_WINE.get());
        List<Item> dishes = List.of(ModItems.FRIED_FISH.get(), ModItems.PAJEON.get(), ModItems.BEER_CHEESE_SOUP.get(),
                ModItems.DARK_BEER_BEEF_STEW.get(), ModItems.CIDER_BRAISED_PORK.get(), ModItems.PEAR_WINE_CHICKEN.get(),
                ModItems.PEACH_WINE_SALMON.get(), ModItems.CHEONGJU_COD.get(),
                ModItems.MEAD_RABBIT.get(), ModItems.BERRY_WINE_LAMB.get());
        for (int i = 0; i < 40; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            List<ItemStack> stacks = table.getRandomItems(params);
            helper.assertTrue(stacks.stream().filter(s -> drinks.contains(s.getItem())).count() >= 2, "술 2묶음 이상: " + stacks);
            helper.assertTrue(stacks.stream().anyMatch(s -> dishes.contains(s.getItem())), "안주 요리: " + stacks);
        }
        helper.succeed();
    }
}
