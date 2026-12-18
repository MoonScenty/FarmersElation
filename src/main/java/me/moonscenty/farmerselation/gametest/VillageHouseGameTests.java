package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModVillagers;
import me.moonscenty.farmerselation.world.ModVillageHouses;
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

    private static void becomes(GameTestHelper helper, VillagerProfession profession) {
        // 틀 바닥(y 0)은 시험 좌표 y 1이다. 직소 블록은 시험에선 그대로 남지만 주민 길찾기에는 바닥일 뿐이다.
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
