package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 주민 거래 (설계 문서 12.6): 농부가 이 모드 작물을 사고 씨앗·삽목을 팔며, 방랑 상인은 묘목·삽목과 드물게 차원 씨앗을 판다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VillagerTradeGameTests {
    private VillagerTradeGameTests() {
    }

    private static List<MerchantOffer> offers(GameTestHelper helper, VillagerTrades.ItemListing[] listings) {
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(2, 1, 2));
        RandomSource random = RandomSource.create(1);
        List<MerchantOffer> out = new ArrayList<>();
        for (VillagerTrades.ItemListing listing : listings) {
            MerchantOffer offer = listing.getOffer(villager, random);
            if (offer != null) {
                out.add(offer);
            }
        }
        villager.discard();
        return out;
    }

    private static boolean buys(List<MerchantOffer> offers, Item item, int count) {
        return offers.stream().anyMatch(o -> o.getCostA().is(item) && o.getCostA().getCount() == count && o.getResult().is(Items.EMERALD));
    }

    private static boolean sellsCutting(List<MerchantOffer> offers, Item grape) {
        return offers.stream().anyMatch(o -> o.getResult().is(ModItems.GRAPE_CUTTING.get())
                && o.getResult().get(ModDataComponents.GRAPE.get()) == grape && o.getCostA().is(Items.EMERALD));
    }

    private static boolean sells(List<MerchantOffer> offers, Item item) {
        return offers.stream().anyMatch(o -> o.getResult().is(item) && o.getCostA().is(Items.EMERALD));
    }

    /** 신참 농부는 마늘 22개에 에메랄드 하나, 견습은 씨앗, 숙련은 과일, 전문가는 적포도 삽목, 장인은 황금포도 삽목을 거래한다. 바닐라 밀 거래는 그대로다. */
    @GameTest(template = "empty_5x4x5")
    public static void farmerTradesModCrops(GameTestHelper helper) {
        var farmer = VillagerTrades.TRADES.get(VillagerProfession.FARMER);
        List<MerchantOffer> novice = offers(helper, farmer.get(1));
        helper.assertTrue(buys(novice, ModItems.GARLIC.get(), 22) && buys(novice, ModItems.CORN.get(), 20), "신참: 마늘·옥수수");
        helper.assertTrue(buys(novice, Items.WHEAT, 20), "바닐라 밀 거래가 남아 있다");
        List<MerchantOffer> apprentice = offers(helper, farmer.get(2));
        helper.assertTrue(sells(apprentice, ModItems.CHILI_PEPPER_SEEDS.get()) && buys(apprentice, ModItems.CUCUMBER.get(), 18),
                "견습: 고추 씨앗 팔기, 오이 사기");
        helper.assertTrue(buys(offers(helper, farmer.get(3)), ModItems.PEACH.get(), 12), "숙련: 복숭아");
        helper.assertTrue(sellsCutting(offers(helper, farmer.get(4)), ModItems.RED_GRAPE.get()), "전문가: 적포도 삽목");
        helper.assertTrue(sellsCutting(offers(helper, farmer.get(5)), ModItems.GOLDEN_GRAPE.get()), "장인: 황금포도 삽목");
        List<MerchantOffer> butcher = offers(helper, VillagerTrades.TRADES.get(VillagerProfession.BUTCHER).values().stream()
                .flatMap(Arrays::stream).toArray(VillagerTrades.ItemListing[]::new));
        helper.assertFalse(buys(butcher, ModItems.GARLIC.get(), 22), "도축업자는 마늘을 안 산다");
        helper.succeed();
    }

    /** 방랑 상인의 흔한 거래에 과일나무 묘목·삽목이, 드문 거래에 화염고추·별빛밀 씨앗이 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void wandererSellsSaplingsAndDimensionSeeds(GameTestHelper helper) {
        List<MerchantOffer> generic = offers(helper, VillagerTrades.WANDERING_TRADER_TRADES.get(1));
        List<MerchantOffer> rare = offers(helper, VillagerTrades.WANDERING_TRADER_TRADES.get(2));
        helper.assertTrue(sells(generic, ModItems.PEACH_SAPLING.get()) && sells(generic, ModItems.OLIVE_SAPLING.get()), "흔한: 묘목");
        helper.assertTrue(sellsCutting(generic, ModItems.FROST_GRAPE.get()), "흔한: 서리포도 삽목");
        helper.assertTrue(sells(rare, ModItems.FLAME_PEPPER_SEEDS.get()) && sells(rare, ModItems.STARLIGHT_WHEAT_SEEDS.get()),
                "드문: 차원 씨앗");
        helper.assertFalse(sells(generic, ModItems.FLAME_PEPPER_SEEDS.get()), "차원 씨앗은 흔한 거래에 없다");
        helper.succeed();
    }
}
