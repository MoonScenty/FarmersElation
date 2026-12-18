package me.moonscenty.farmerselation.world;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

/** 농부 주민이 숙련 단계부터 이 모드 구조물 탐험 지도를 판다 (설계 문서 12.5). 에메랄드와 나침반 하나를 받는다. */
@EventBusSubscriber(modid = FarmersElation.MOD_ID)
public final class ModVillagerTrades {
    private ModVillagerTrades() {
    }

    @SubscribeEvent
    public static void addTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER) {
            return;
        }
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            event.getTrades().get(map.level()).add(new VillagerTrades.TreasureMapForEmeralds(map.emeralds(), map.tag(),
                    map.translationKey(), MapDecorationTypes.RED_X, ModStructureMaps.MAX_USES, ModStructureMaps.VILLAGER_XP));
        }
    }
}
