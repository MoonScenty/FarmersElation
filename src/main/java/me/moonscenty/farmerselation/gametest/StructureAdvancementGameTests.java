package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 구조물 발견 발전과제 (설계 문서 12.3): 구조물 안에 들어서면 받고, 열한 곳을 모두 받으면 도전 과제가 끝난다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StructureAdvancementGameTests {
    private static final List<String> NAMES = List.of("vineyard", "winery", "orchard", "windmill", "bakery", "tavern", "oasis_farm", "drying_yard",
            "abandoned_nether_farm", "soul_brewery", "ancient_greenhouse");

    private StructureAdvancementGameTests() {
    }

    private static AdvancementHolder advancement(GameTestHelper helper, ResourceLocation id) {
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(id);
        helper.assertTrue(holder != null, "발전과제가 있다: " + id);
        return holder;
    }

    /** 뿌리 아래 열한 구조물 발전과제와 도전 과제가 있고, 도전 과제는 열한 조건을 모두 요구하며 경험치를 준다. */
    @GameTest(template = "empty_5x4x5")
    public static void structureAdvancementsAreLoaded(GameTestHelper helper) {
        AdvancementHolder root = advancement(helper, FarmersElation.id("root"));
        helper.assertTrue(root.value().parent().isEmpty() && root.value().display().isPresent(), "탭의 뿌리");
        for (String name : NAMES) {
            AdvancementHolder holder = advancement(helper, FarmersElation.id("explore/" + name));
            helper.assertTrue(holder.value().criteria().containsKey("entered"), "들어서는 조건: " + name);
            helper.assertTrue(holder.value().display().orElseThrow().getType() == AdvancementType.TASK, "과제: " + name);
        }
        AdvancementHolder all = advancement(helper, FarmersElation.id("explore/all_structures"));
        helper.assertTrue(all.value().display().orElseThrow().getType() == AdvancementType.CHALLENGE, "도전 과제");
        helper.assertTrue(all.value().requirements().size() == NAMES.size(), "열한 조건을 모두: " + all.value().requirements());
        helper.assertTrue(all.value().criteria().keySet().containsAll(NAMES), "조건 이름: " + all.value().criteria().keySet());
        helper.succeed();
    }

    /** 풍차 방앗간을 월드 생성 경로로 이 청크에 세워 두고 플레이어를 그 안에 세우면 발견 발전과제를 받는다. 밖에서는 못 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void enteringWindmillGrantsAdvancement(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        Structure windmill = access.registryOrThrow(Registries.STRUCTURE).getOrThrow(ModStructures.WINDMILL);
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        ChunkPos chunk = new ChunkPos(helper.absolutePos(BlockPos.ZERO));
        StructureStart start = windmill.generate(access, generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), chunk, 0, level, biome -> true);
        helper.assertTrue(start.isValid(), "풍차 시작");
        BoundingBox box = start.getPieces().get(0).getBoundingBox();
        ChunkAccess startChunk = level.getChunk(chunk.x, chunk.z);
        startChunk.setStartForStructure(windmill, start);
        ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4))
                .forEach(c -> level.getChunk(c.x, c.z).addReferenceForStructure(windmill, chunk.toLong()));

        AdvancementHolder found = advancement(helper, FarmersElation.id("explore/windmill"));
        // 레벨·접속 목록에 넣지 않은 플레이어 (넣으면 다른 모드가 접속 패킷을 보내려다 테스트가 깨진다). 발전과제 진행은 서버 목록이 맡는다.
        ServerPlayer player = new ServerPlayer(level.getServer(), level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "explorer"),
                net.minecraft.server.level.ClientInformation.createDefault());
        player.setPos(box.minX() - 40.5, box.minY() + 2, box.minZ() - 40.5);
        CriteriaTriggers.LOCATION.trigger(player);
        helper.assertFalse(player.getAdvancements().getOrStartProgress(found).isDone(), "밖에서는 못 받는다");
        BlockPos inside = box.getCenter();
        player.setPos(inside.getX() + 0.5, box.minY() + 1, inside.getZ() + 0.5);
        CriteriaTriggers.LOCATION.trigger(player);
        helper.assertTrue(player.getAdvancements().getOrStartProgress(found).isDone(), "안에 들어서면 받는다: " + inside);

        AdvancementHolder all = advancement(helper, FarmersElation.id("explore/all_structures"));
        int xp = player.totalExperience;
        for (String name : NAMES) {
            player.getAdvancements().award(all, name);
        }
        helper.assertTrue(player.getAdvancements().getOrStartProgress(all).isDone(), "열한 곳을 다 찾으면 도전 과제 완료");
        helper.assertTrue(player.totalExperience >= xp + 100, "경험치 100: " + xp + " → " + player.totalExperience);
        helper.succeed();
    }
}
