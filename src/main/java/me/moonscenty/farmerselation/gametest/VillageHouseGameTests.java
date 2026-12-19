package me.moonscenty.farmerselation.gametest;

import java.util.List;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModVillagers;
import me.moonscenty.farmerselation.world.ModVillageHouses;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 마을 직업 집 (설계 문서 12.9): 바닐라 마을 다섯 종의 집 풀에 와인 양조사 집과 요리사 집이 들어가, 마을이 생길 때 함께 지어진다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VillageHouseGameTests {
    private VillageHouseGameTests() {
    }

    /** 다섯 마을 집 풀마다 두 집이 바닐라 직업 집과 같은 무게(2)로 들어 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void villageHousePoolsHoldNewHouses(GameTestHelper helper) {
        var pools = helper.getLevel().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (String village : ModVillageHouses.VILLAGES) {
            var pool = pools.getOrThrow(ModVillageHouses.housesPool(village));
            for (String profession : ModVillageHouses.PROFESSIONS) {
                int count = ModVillageHouses.count(pool, ModVillageHouses.template(village, profession));
                helper.assertTrue(count == ModVillageHouses.WEIGHT, village + " " + profession + " 무게: " + count);
            }
        }
        // 다시 불러도 두 번 들어가지 않는다.
        ModVillageHouses.addHouses(helper.getLevel().registryAccess());
        int again = ModVillageHouses.count(pools.getOrThrow(ModVillageHouses.housesPool("plains")), ModVillageHouses.template("plains", "chef"));
        helper.assertTrue(again == ModVillageHouses.WEIGHT, "한 번만: " + again);
        helper.succeed();
    }

    /** 집 틀 열 개 모두 바닐라 집과 같은 입구 직소(길과 이어짐), 마을 주민을 부르는 바닥 직소, 직업 일터를 가진다. */
    @GameTest(template = "empty_5x4x5")
    public static void villageHouseTemplatesConnectLikeVanilla(GameTestHelper helper) {
        var manager = helper.getLevel().getStructureManager();
        StructurePlaceSettings settings = new StructurePlaceSettings();
        for (String village : ModVillageHouses.VILLAGES) {
            for (String profession : ModVillageHouses.PROFESSIONS) {
                ResourceLocation id = ModVillageHouses.template(village, profession);
                StructureTemplate template = manager.get(id).orElse(null);
                helper.assertTrue(template != null, "틀: " + id);
                List<StructureTemplate.StructureBlockInfo> jigsaws = template.filterBlocks(BlockPos.ZERO, settings, Blocks.JIGSAW, true);
                var entrance = jigsaws.stream().filter(j -> j.pos().equals(new BlockPos(0, 0, 3))).findFirst().orElse(null);
                helper.assertTrue(entrance != null && "minecraft:building_entrance".equals(entrance.nbt().getString("name"))
                        && "minecraft:building_entrance".equals(entrance.nbt().getString("target"))
                        && entrance.state().getValue(JigsawBlock.ORIENTATION).getSerializedName().equals("west_up"), "입구 직소: " + id);
                helper.assertTrue(jigsaws.stream().anyMatch(j -> ("minecraft:village/" + village + "/villagers").equals(j.nbt().getString("pool"))),
                        "주민 직소: " + id);
                Block workstation = profession.equals("chef") ? ModBlocks.BAKING_OVEN.get() : switch (village) {
                    case "desert" -> ModBlocks.BIRCH_AGING_BARREL.get();
                    case "snowy", "taiga" -> ModBlocks.DARK_OAK_AGING_BARREL.get();
                    default -> ModBlocks.OAK_AGING_BARREL.get();
                };
                helper.assertTrue(template.filterBlocks(BlockPos.ZERO, settings, workstation, false).size() == 1, "일터: " + id);
                helper.assertTrue(template.getSize().equals(new net.minecraft.core.Vec3i(9, 7, 7)), "9x7x7: " + id);
            }
        }
        helper.succeed();
    }

    private static void assertChefHouseDecorated(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            helper.assertBlockPresent(ModBlocks.GARLIC_BRAID.get(), new BlockPos(6, 4, 2));
            helper.assertBlockPresent(ModBlocks.CHILI_PEPPER_STRING.get(), new BlockPos(6, 4, 4));
            helper.assertBlockPresent(ModBlocks.CORN_BUNCH.get(), new BlockPos(0, 4, 1));
            helper.assertBlockPresent(ModBlocks.CORN_BUNCH.get(), new BlockPos(0, 4, 5));
            helper.succeed();
        });
    }

    /** 평원 요리사 집을 놓으면 반죽대 위 마늘 타래, 교반기 위 고추 줄, 길 쪽 처마 양끝 옥수수 다발이 떨어지지 않는다. */
    @GameTest(template = "village/plains/chef_house", timeoutTicks = 100)
    public static void plainsChefHouseKeepsDecorations(GameTestHelper helper) {
        assertChefHouseDecorated(helper);
    }

    /** 사막 요리사 집을 놓으면 반죽대 위 마늘 타래, 교반기 위 고추 줄, 길 쪽 처마 양끝 옥수수 다발이 떨어지지 않는다. */
    @GameTest(template = "village/desert/chef_house", timeoutTicks = 100)
    public static void desertChefHouseKeepsDecorations(GameTestHelper helper) {
        assertChefHouseDecorated(helper);
    }

    /** 사바나 요리사 집을 놓으면 반죽대 위 마늘 타래, 교반기 위 고추 줄, 길 쪽 처마 양끝 옥수수 다발이 떨어지지 않는다. */
    @GameTest(template = "village/savanna/chef_house", timeoutTicks = 100)
    public static void savannaChefHouseKeepsDecorations(GameTestHelper helper) {
        assertChefHouseDecorated(helper);
    }

    /** 눈 마을 요리사 집을 놓으면 반죽대 위 마늘 타래, 교반기 위 고추 줄, 길 쪽 처마 양끝 옥수수 다발이 떨어지지 않는다. */
    @GameTest(template = "village/snowy/chef_house", timeoutTicks = 100)
    public static void snowyChefHouseKeepsDecorations(GameTestHelper helper) {
        assertChefHouseDecorated(helper);
    }

    /** 타이가 요리사 집을 놓으면 반죽대 위 마늘 타래, 교반기 위 고추 줄, 길 쪽 처마 양끝 옥수수 다발이 떨어지지 않는다. */
    @GameTest(template = "village/taiga/chef_house", timeoutTicks = 100)
    public static void taigaChefHouseKeepsDecorations(GameTestHelper helper) {
        assertChefHouseDecorated(helper);
    }

    /** 사막 마을 집 풀에만 사막 작물 밭이 직업 집과 같은 무게로 들어 있고, 틀은 바닐라 집과 같은 입구 직소로 길에 붙는다. */
    @GameTest(template = "empty_5x4x5")
    public static void desertVillagePoolHoldsCropFarm(GameTestHelper helper) {
        var pools = helper.getLevel().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (String village : ModVillageHouses.VILLAGES) {
            int count = ModVillageHouses.count(pools.getOrThrow(ModVillageHouses.housesPool(village)), ModVillageHouses.DESERT_CROP_FARM);
            helper.assertTrue(count == (village.equals("desert") ? ModVillageHouses.WEIGHT : 0), village + " 사막 작물 밭: " + count);
        }
        ModVillageHouses.addHouses(helper.getLevel().registryAccess());
        helper.assertTrue(ModVillageHouses.count(pools.getOrThrow(ModVillageHouses.housesPool("desert")), ModVillageHouses.DESERT_CROP_FARM)
                == ModVillageHouses.WEIGHT, "한 번만");
        StructureTemplate template = helper.getLevel().getStructureManager().get(ModVillageHouses.DESERT_CROP_FARM).orElseThrow();
        var entrance = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW, true).stream()
                .filter(j -> j.pos().equals(new BlockPos(0, 0, 4))).findFirst().orElse(null);
        helper.assertTrue(entrance != null && "minecraft:building_entrance".equals(entrance.nbt().getString("name"))
                && entrance.state().getValue(JigsawBlock.ORIENTATION).getSerializedName().equals("west_up"), "입구 직소");
        helper.assertTrue(template.getSize().equals(new net.minecraft.core.Vec3i(9, 5, 9)), "9x5x9: " + template.getSize());
        helper.succeed();
    }

    /** 사막 작물 밭 틀을 놓으면 사암 위 모래 화단 둘에 사막 작물 넷이 여섯 포기씩 남아 있고, 길 끝에 퇴비통이 있다. */
    @GameTest(template = "village/desert/desert_crop_farm", timeoutTicks = 100)
    public static void desertCropFarmTemplateStands(GameTestHelper helper) {
        helper.runAfterDelay(40, () -> {
            java.util.Map<Block, Integer> crops = new java.util.HashMap<>();
            for (int x = 2; x <= 7; x++) {
                for (int z : new int[]{1, 2, 6, 7}) {
                    helper.assertBlockPresent(Blocks.SAND, new BlockPos(x, 2, z));
                    helper.assertBlockPresent(Blocks.SANDSTONE, new BlockPos(x, 1, z));
                    crops.merge(helper.getBlockState(new BlockPos(x, 3, z)).getBlock(), 1, Integer::sum);
                }
            }
            for (Block crop : List.of(ModBlocks.DATE_CROP.get(), ModBlocks.DRAGON_FRUIT_CROP.get(), ModBlocks.FIG_CROP.get(),
                    ModBlocks.ALOE_CROP.get())) {
                helper.assertTrue(crops.getOrDefault(crop, 0) == 6, crop + " 여섯 포기: " + crops);
            }
            helper.assertBlockPresent(Blocks.COMPOSTER, new BlockPos(8, 2, 4));
            helper.assertBlockPresent(ModBlocks.DATE_BUNCH.get(), new BlockPos(8, 4, 4));
            for (int z : new int[]{2, 6}) {
                helper.assertBlockPresent(ModBlocks.DRIED_FIG_STRING.get(), new BlockPos(8, 4, z));
                helper.assertBlockPresent(ModBlocks.DRIED_FIG_STRING.get(), new BlockPos(8, 3, z));
            }
            helper.assertBlockPresent(ModBlocks.POTTED_ALOE.get(), new BlockPos(1, 3, 0));
            helper.assertBlockPresent(ModBlocks.POTTED_ALOE.get(), new BlockPos(1, 3, 8));
            helper.succeed();
        });
    }

    /** 사막 마을을 여러 번 지어 보면 사막 작물 밭이 실제로 길에 붙어 지어진다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void desertVillageBuildsCropFarm(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        var village = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.VILLAGE_DESERT);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        String farm = ModVillageHouses.DESERT_CROP_FARM.toString();
        int farms = 0;
        int villages = 0;
        for (int i = 0; i < 48 && farms == 0; i++) {
            StructureStart start = village.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                    level.getStructureManager(), level.getSeed() + i * 7919L, new ChunkPos(i * 40, 0), 0, level, biome -> true);
            if (!start.isValid()) {
                continue;
            }
            villages++;
            for (StructurePiece piece : start.getPieces()) {
                farms += piece instanceof PoolElementStructurePiece pooled && pooled.getElement().toString().contains(farm) ? 1 : 0;
            }
        }
        helper.assertTrue(farms > 0, "사막 마을 " + villages + "곳에서 사막 작물 밭 " + farms);
        helper.succeed();
    }

    /** 평원 마을을 여러 번 지어 보면 새 직업 집이 실제로 길에 붙어 지어진다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void plainsVillageBuildsNewHouses(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        var village = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.VILLAGE_PLAINS);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        String vintner = ModVillageHouses.template("plains", "vintner").toString();
        String chef = ModVillageHouses.template("plains", "chef").toString();
        int vintners = 0;
        int chefs = 0;
        int villages = 0;
        for (int i = 0; i < 48 && (vintners == 0 || chefs == 0); i++) {
            StructureStart start = village.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                    level.getStructureManager(), level.getSeed() + i * 7919L, new ChunkPos(i * 40, 0), 0, level, biome -> true);
            if (!start.isValid()) {
                continue;
            }
            villages++;
            for (StructurePiece piece : start.getPieces()) {
                if (piece instanceof PoolElementStructurePiece pooled) {
                    String element = pooled.getElement().toString();
                    vintners += element.contains(vintner) ? 1 : 0;
                    chefs += element.contains(chef) ? 1 : 0;
                }
            }
        }
        helper.assertTrue(vintners > 0 && chefs > 0, "마을 " + villages + "곳에서 양조사 집 " + vintners + ", 요리사 집 " + chefs);
        helper.succeed();
    }

    /**
     * 집을 실제 마을에 지은 모습으로 만든다. 마을에서는 틀의 공기를 놓지 않아 집 둘레가 땅 그대로이고 직소는 계단과 바닥으로 바뀌지만,
     * 시험에서는 둘레가 깊이 2칸 홈으로 비어, 일터를 잡기 전에 문을 열고 나간 주민이 빠져 돌아오지 못한다.
     */
    private static void settleIntoGround(GameTestHelper helper) {
        var blocks = helper.getLevel().holderLookup(Registries.BLOCK);
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 7; z++) {
                BlockPos floor = new BlockPos(x, 1, z);
                if (helper.getBlockState(floor).isAir()) {
                    helper.setBlock(floor, Blocks.DIRT);
                } else if (helper.getBlockState(floor).is(Blocks.JIGSAW)) {
                    JigsawBlockEntity jigsaw = helper.getBlockEntity(floor);
                    try {
                        helper.setBlock(floor, BlockStateParser.parseForBlock(blocks, jigsaw.getFinalState(), false).blockState());
                    } catch (CommandSyntaxException e) {
                        helper.fail("직소의 놓인 뒤 블록: " + jigsaw.getFinalState());
                    }
                }
            }
        }
    }

    private static void becomes(GameTestHelper helper, VillagerProfession profession) {
        settleIntoGround(helper);
        // 틀 바닥(y 0)은 시험 좌표 y 1이다.
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(3, 2, 3));
        villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NONE));
        helper.succeedWhen(() -> helper.assertTrue(villager.getVillagerData().getProfession() == profession,
                "아직 직업: " + villager.getVillagerData().getProfession()));
    }

    /** 평원 와인 양조사 집에 들어온 무직 주민은 숙성통을 잡아 와인 양조사가 된다. */
    @GameTest(template = "village/plains/vintner_house", timeoutTicks = 1200)
    public static void villagerBecomesVintnerInVillageHouse(GameTestHelper helper) {
        becomes(helper, ModVillagers.VINTNER.get());
    }

    /** 사막 요리사 집에 들어온 무직 주민은 화덕을 잡아 요리사가 된다. */
    @GameTest(template = "village/desert/chef_house", timeoutTicks = 1200)
    public static void villagerBecomesChefInVillageHouse(GameTestHelper helper) {
        becomes(helper, ModVillagers.CHEF.get());
    }
}
