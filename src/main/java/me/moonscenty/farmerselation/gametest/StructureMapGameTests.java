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

    /** 지도 다섯 장의 구조물 태그가 저마다 그 구조물 하나를 가리킨다. */
    @GameTest(template = "empty_5x4x5")
    public static void mapTagsPointAtStructures(GameTestHelper helper) {
        Registry<Structure> structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        helper.assertTrue(ModStructureMaps.ALL.size() == 5, "오버월드 구조물 다섯");
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            var tagged = structures.getTag(map.tag()).orElseThrow();
            helper.assertTrue(tagged.size() == 1 && tagged.get(0).is(map.structure()), "태그 " + map.tag().location() + ": " + tagged);
        }
        helper.succeed();
    }

    /** 농부 주민은 숙련에 과수원·풍차, 전문가에 포도 농장·제과점, 장인에 와인 양조장 지도를 판다. 다른 단계와 다른 직업에는 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void farmerSellsStructureMaps(GameTestHelper helper) {
        var farmer = VillagerTrades.TRADES.get(VillagerProfession.FARMER);
        Map<Integer, Integer> expected = Map.of(1, 0, 2, 0, 3, 2, 4, 2, 5, 1);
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
}
