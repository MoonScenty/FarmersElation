package me.moonscenty.farmerselation.world;

import java.util.List;
import java.util.function.Supplier;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/**
 * 주민 거래 (설계 문서 12.6). 농부 주민은 이 모드 작물·과일을 사들이고 씨앗·포도 삽목을 팔며, 숙련부터 구조물 탐험 지도(12.5)를 판다.
 * 방랑 상인은 과일나무 묘목·포도 삽목을 흔히, 네더·엔드 씨앗을 드물게 판다. 모두 그 단계의 거래 후보에 더해진다.
 */
@EventBusSubscriber(modid = FarmersElation.MOD_ID)
public final class ModVillagerTrades {
    /** 농부가 사들이는 것: 단계, 아이템, 에메랄드 하나에 받는 수. 바닐라 농부의 밀·감자 거래와 같은 값 띠. */
    public record Buy(int level, Supplier<? extends Item> item, int count) {
    }

    /** 농부·방랑 상인이 파는 것: 단계(방랑 상인은 0 흔함, 1 드묾), 아이템, 에메랄드 값, 받는 수. 포도 삽목은 품종을 단다. */
    public record Sell(int level, Supplier<? extends Item> item, Supplier<? extends Item> grape, int emeralds, int count) {
        ItemStack stack() {
            ItemStack stack = new ItemStack(item.get(), count);
            if (grape != null) {
                stack.set(ModDataComponents.GRAPE.get(), grape.get());
            }
            return stack;
        }
    }

    public static final List<Buy> FARMER_BUYS = List.of(
            new Buy(1, ModItems.GARLIC, 22), new Buy(1, ModItems.CORN, 20), new Buy(1, ModItems.BARLEY, 20),
            new Buy(1, ModItems.RADISH, 22),
            new Buy(2, ModItems.CUCUMBER, 18), new Buy(2, ModItems.NAPA_CABBAGE, 12), new Buy(2, ModItems.STRAWBERRY, 20),
            new Buy(2, ModItems.CHILI_PEPPER, 22),
            new Buy(3, ModItems.ORANGE, 12), new Buy(3, ModItems.LEMON, 12), new Buy(3, ModItems.PEACH, 12), new Buy(3, ModItems.PEAR, 12),
            new Buy(4, ModItems.CHERRY, 20), new Buy(4, ModItems.OLIVE, 20));

    public static final List<Sell> FARMER_SELLS = List.of(
            new Sell(2, ModItems.CHILI_PEPPER_SEEDS, null, 1, 4), new Sell(2, ModItems.NAPA_CABBAGE_SEEDS, null, 1, 4),
            new Sell(2, ModItems.GREEN_ONION_SEEDS, null, 1, 4), new Sell(2, ModItems.CUCUMBER_SEEDS, null, 1, 4),
            new Sell(4, ModItems.GRAPE_CUTTING, ModItems.RED_GRAPE, 4, 2), new Sell(4, ModItems.GRAPE_CUTTING, ModItems.WHITE_GRAPE, 4, 2),
            new Sell(5, ModItems.GRAPE_CUTTING, ModItems.MUSCAT_GRAPE, 8, 2), new Sell(5, ModItems.GRAPE_CUTTING, ModItems.GOLDEN_GRAPE, 12, 1));

    public static final List<Sell> WANDERER_SELLS = List.of(
            new Sell(0, ModItems.APPLE_SAPLING, null, 5, 1), new Sell(0, ModItems.ORANGE_SAPLING, null, 5, 1),
            new Sell(0, ModItems.LEMON_SAPLING, null, 5, 1), new Sell(0, ModItems.PEACH_SAPLING, null, 5, 1),
            new Sell(0, ModItems.PEAR_SAPLING, null, 5, 1), new Sell(0, ModItems.CHERRY_SAPLING, null, 5, 1),
            new Sell(0, ModItems.OLIVE_SAPLING, null, 5, 1),
            new Sell(0, ModItems.GRAPE_CUTTING, ModItems.BLACK_GRAPE, 3, 2), new Sell(0, ModItems.GRAPE_CUTTING, ModItems.PINK_GRAPE, 3, 2),
            new Sell(0, ModItems.GRAPE_CUTTING, ModItems.FROST_GRAPE, 3, 2),
            new Sell(1, ModItems.FLAME_PEPPER_SEEDS, null, 10, 2), new Sell(1, ModItems.MAGMA_TOMATO_SEEDS, null, 10, 2),
            new Sell(1, ModItems.STARLIGHT_WHEAT_SEEDS, null, 12, 2), new Sell(1, ModItems.CHORUS_TOMATO_SEEDS, null, 12, 2));

    /** 바닐라 농부 값: 사들이기 16회, 파는 것 12회. 주민 경험치는 단계마다 바닐라 값(2, 10, 20, 30, 30)을 따른다. */
    private static final int BUY_USES = 16;
    private static final int SELL_USES = 12;
    private static final int[] XP = {0, 2, 10, 20, 30, 30};

    private ModVillagerTrades() {
    }

    @SubscribeEvent
    public static void addVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER) {
            return;
        }
        var trades = event.getTrades();
        for (Buy buy : FARMER_BUYS) {
            trades.get(buy.level()).add(new VillagerTrades.EmeraldForItems(buy.item().get(), buy.count(), BUY_USES, XP[buy.level()]));
        }
        for (Sell sell : FARMER_SELLS) {
            trades.get(sell.level()).add(new VillagerTrades.ItemsForEmeralds(sell.stack(), sell.emeralds(), sell.count(), SELL_USES,
                    XP[sell.level()] / 2, 0.05F));
        }
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            trades.get(map.level()).add(new VillagerTrades.TreasureMapForEmeralds(map.emeralds(), map.tag(),
                    map.translationKey(), MapDecorationTypes.RED_X, ModStructureMaps.MAX_USES, ModStructureMaps.VILLAGER_XP));
        }
    }

    /** 방랑 상인: 흔한 것은 8회, 드문 것은 4회 판다 (바닐라 방랑 상인의 묘목·희귀 거래와 같은 띠). */
    @SubscribeEvent
    public static void addWandererTrades(WandererTradesEvent event) {
        for (Sell sell : WANDERER_SELLS) {
            boolean rare = sell.level() == 1;
            (rare ? event.getRareTrades() : event.getGenericTrades()).add(new VillagerTrades.ItemsForEmeralds(sell.stack(),
                    sell.emeralds(), sell.count(), rare ? 4 : 8, 1, 0.05F));
        }
    }
}
