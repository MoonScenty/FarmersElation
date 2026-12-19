package me.moonscenty.farmerselation.gametest;

import java.util.Map;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.world.ModStructureMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 구조물 탐험 지도 (설계 문서 12.5): 지도 태그, 농부 주민 거래, 구조물 상자의 다음 구조물 지도. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StructureMapGameTests {
    private StructureMapGameTests() {
    }

    /** 지도 여덟 장의 구조물 태그가 저마다 그 구조물 하나를 가리킨다. */
    @GameTest(template = "empty_5x4x5")
    public static void mapTagsPointAtStructures(GameTestHelper helper) {
        Registry<Structure> structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        helper.assertTrue(ModStructureMaps.ALL.size() == 8, "오버월드 구조물 여덟");
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            var tagged = structures.getTag(map.tag()).orElseThrow();
            helper.assertTrue(tagged.size() == 1 && tagged.get(0).is(map.structure()), "태그 " + map.tag().location() + ": " + tagged);
        }
        helper.succeed();
    }

    /** 농부 주민은 숙련에 과수원·풍차·사암 건조장, 전문가에 포도 농장·제과점·오아시스 농장, 장인에 와인 양조장·선술집 지도를 판다. 다른 단계와 다른 직업에는 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void farmerSellsStructureMaps(GameTestHelper helper) {
        var farmer = VillagerTrades.TRADES.get(VillagerProfession.FARMER);
        Map<Integer, Integer> expected = Map.of(1, 0, 2, 0, 3, 3, 4, 3, 5, 2);
        expected.forEach((level, count) -> {
            long maps = farmer.get(level.intValue()).length == 0 ? 0
                    : java.util.Arrays.stream(farmer.get(level.intValue()))
                    .filter(listing -> listing instanceof VillagerTrades.TreasureMapForEmeralds).count();
            helper.assertTrue(maps == count, "농부 " + level + "단계 지도 " + count + ": " + maps);
        });
        long butcherMaps = VillagerTrades.TRADES.get(VillagerProfession.BUTCHER).values().stream()
                .flatMap(java.util.Arrays::stream).filter(listing -> listing instanceof VillagerTrades.TreasureMapForEmeralds).count();
        helper.assertTrue(butcherMaps == 0, "도축업자는 안 판다");
        helper.succeed();
    }

    /** 포도 농장 상자를 여러 번 굴리면 와인 양조장 지도가 나온다 (30%). 다른 구조물 지도는 안 나온다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void vineyardChestHoldsWineryMap(GameTestHelper helper) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, FarmersElation.id("chests/vineyard")));
        String winery = ModStructureMaps.byName("winery").translationKey();
        int maps = 0;
        for (int i = 0; i < 40; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST);
            for (ItemStack stack : table.getRandomItems(params)) {
                if (stack.is(Items.MAP) || stack.is(Items.FILLED_MAP)) {
                    Component name = stack.get(DataComponents.ITEM_NAME);
                    helper.assertTrue(name != null && name.getContents() instanceof TranslatableContents key && key.getKey().equals(winery),
                            "와인 양조장 지도: " + name);
                    maps++;
                }
            }
        }
        helper.assertTrue(maps >= 4 && maps <= 24, "40번에 지도 4~24장 (30%): " + maps);
        helper.succeed();
    }

    /**
     * 지도 여덟 장마다 제 표시(대표 산물 모양)를 단다: 표시 종류가 등록되어 있고 그림 파일이 있으며, 바닐라 저택 표시처럼
     * 탐험 지도 표시이고 액자 지도에도 보이며 지도 아이템 무늬를 서로 다른 색으로 물들인다. 농부 거래와 구조물 상자 지도 모두 이 표시를 쓴다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void structureMapsUseOwnMarkers(GameTestHelper helper) throws ReflectiveOperationException {
        var types = helper.getLevel().registryAccess().registryOrThrow(Registries.MAP_DECORATION_TYPE);
        java.util.Set<Integer> colors = new java.util.HashSet<>();
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            var decoration = map.decoration();
            helper.assertTrue(decoration != null && types.containsKey(FarmersElation.id(map.name())), "표시 등록: " + map.name());
            var type = decoration.value();
            helper.assertTrue(type.assetId().equals(FarmersElation.id(map.name())) && type.explorationMapElement()
                    && type.showOnItemFrame() && type.hasMapColor() && !type.trackCount(), "표시 설정: " + map.name());
            colors.add(type.mapColor());
            helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/textures/map/decorations/" + map.name() + ".png") != null,
                    "표시 그림: " + map.name());
        }
        helper.assertTrue(colors.size() == ModStructureMaps.ALL.size(), "지도 색이 저마다 다르다: " + colors);

        // 농부 거래 지도: 장인 단계의 와인 양조장 지도는 와인병 표시를 단다.
        java.lang.reflect.Field destinationType = VillagerTrades.TreasureMapForEmeralds.class.getDeclaredField("destinationType");
        destinationType.setAccessible(true);
        java.util.Set<Object> traded = new java.util.HashSet<>();
        for (var listing : VillagerTrades.TRADES.get(VillagerProfession.FARMER).values().stream().flatMap(java.util.Arrays::stream).toList()) {
            if (listing instanceof VillagerTrades.TreasureMapForEmeralds treasure) {
                traded.add(((net.minecraft.core.Holder<?>) destinationType.get(treasure)).value());
            }
        }
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            helper.assertTrue(traded.contains(map.decoration().value()), "거래 지도 표시: " + map.name());
        }
        helper.assertFalse(traded.contains(net.minecraft.world.level.saveddata.maps.MapDecorationTypes.RED_X.value()), "빨간 X는 안 쓴다");

        // 구조물 상자 지도: 포도 농장 상자의 다음 지도(와인 양조장)는 와인병 표시를 단다.
        LootTable table = helper.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, FarmersElation.id("chests/vineyard")));
        String json = LootTable.DIRECT_CODEC.encodeStart(helper.getLevel().registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), table)
                .getOrThrow().toString();
        helper.assertTrue(json.contains("\"decoration\":\"farmerselation:winery\"") && !json.contains("red_x"), "상자 지도 표시: " + json.length());
        helper.succeed();
    }
}
