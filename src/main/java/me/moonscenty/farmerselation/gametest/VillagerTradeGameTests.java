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
import net.minecraft.world.entity.npc.VillagerType;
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
        return offers(helper, listings, VillagerType.PLAINS);
    }

    private static List<MerchantOffer> offers(GameTestHelper helper, VillagerTrades.ItemListing[] listings, VillagerType type) {
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(2, 1, 2));
        villager.setVillagerData(villager.getVillagerData().setType(type));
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
        helper.assertTrue(buys(apprentice, ModItems.LOTUS_ROOT.get(), 20) && buys(apprentice, ModItems.CRANBERRY.get(), 20), "견습: 연근과 크랜베리");
        helper.assertTrue(buys(apprentice, ModItems.KIWI.get(), 16) && buys(apprentice, ModItems.BAMBOO_SHOOT.get(), 18)
                && buys(apprentice, ModItems.SUNFLOWER_SEEDS.get(), 24), "견습: 키위, 죽순, 해바라기씨");
        helper.assertTrue(sells(apprentice, ModItems.KIWI_SEEDS.get()) && sells(apprentice, ModItems.MUSKMELON_SEEDS.get()), "견습: 키위와 머스크멜론 씨앗");
        helper.assertTrue(sells(apprentice, ModItems.HOP_SEEDS.get()), "견습: 홉 씨앗");
        helper.assertTrue(sells(apprentice, ModItems.TEA_SEEDS.get()) && sells(apprentice, ModItems.GREEN_COFFEE_BEANS.get()), "견습: 차 씨앗과 커피 생두");
        helper.assertTrue(sells(apprentice, ModItems.EGGPLANT_SEEDS.get()) && sells(apprentice, ModItems.SESAME.get()), "견습: 가지 씨앗과 참깨");
        helper.assertTrue(sells(apprentice, ModItems.MUSTARD_SEED.get()) && sells(apprentice, ModItems.BASIL_SEEDS.get())
                && sells(apprentice, ModItems.CILANTRO_SEEDS.get()), "견습: 향신료 씨앗");
        helper.assertTrue(sells(apprentice, ModItems.SPINACH_SEEDS.get()) && sells(apprentice, ModItems.ZUCCHINI_SEEDS.get()), "견습: 시금치와 애호박 씨앗");
        helper.assertTrue(sells(apprentice, ModItems.LETTUCE_SEEDS.get()) && sells(apprentice, ModItems.BELL_PEPPER_SEEDS.get())
                && sells(apprentice, ModItems.BROCCOLI_SEEDS.get()), "견습: 상추, 파프리카, 브로콜리 씨앗");
        for (Item seeds : List.<Item>of(ModItems.TURNIP_SEEDS.get(), ModItems.CAULIFLOWER_SEEDS.get(), ModItems.ASPARAGUS_SEEDS.get(), ModItems.CELERY_SEEDS.get(),
                ModItems.THYME_SEEDS.get(), ModItems.PARSLEY_SEEDS.get(), ModItems.OREGANO_SEEDS.get())) {
            helper.assertTrue(sells(apprentice, seeds), "견습: " + seeds);
        }
        helper.assertTrue(buys(offers(helper, farmer.get(3)), ModItems.PEACH.get(), 12), "숙련: 복숭아");
        helper.assertTrue(buys(offers(helper, farmer.get(3)), ModItems.GREEN_PLUM.get(), 16), "숙련: 매실");
        helper.assertTrue(buys(offers(helper, farmer.get(3)), ModItems.CINNAMON.get(), 16) && buys(offers(helper, farmer.get(3)), ModItems.VANILLA_BEAN.get(), 12), "숙련: 계피와 바닐라 빈");
        for (Item nut : List.<Item>of(ModItems.ALMOND.get(), ModItems.WALNUT.get(), ModItems.CHESTNUT.get())) {
            helper.assertTrue(buys(offers(helper, farmer.get(3)), nut, 20), "숙련: " + nut);
        }
        for (Item fruit : List.<Item>of(ModItems.LIME.get(), ModItems.PLUM.get(), ModItems.PERSIMMON.get(), ModItems.POMEGRANATE.get(), ModItems.MANGO.get(),
                ModItems.BANANA.get(), ModItems.COCONUT.get())) {
            helper.assertTrue(buys(offers(helper, farmer.get(3)), fruit, 12), "숙련: " + fruit);
        }
        helper.assertTrue(sells(offers(helper, farmer.get(3)), ModItems.SAFFRON_BULB.get()) && buys(offers(helper, farmer.get(4)), ModItems.SAFFRON.get(), 8), "사프란: 숙련이 알뿌리를 팔고 전문가가 꽃술을 산다");
        helper.assertTrue(sellsCutting(offers(helper, farmer.get(4)), ModItems.RED_GRAPE.get()), "전문가: 적포도 삽목");
        helper.assertTrue(sellsCutting(offers(helper, farmer.get(5)), ModItems.GOLDEN_GRAPE.get()), "장인: 황금포도 삽목");
        List<MerchantOffer> butcher = offers(helper, VillagerTrades.TRADES.get(VillagerProfession.BUTCHER).values().stream()
                .flatMap(Arrays::stream).toArray(VillagerTrades.ItemListing[]::new));
        helper.assertFalse(buys(butcher, ModItems.GARLIC.get(), 22), "도축업자는 마늘을 안 산다");
        helper.succeed();
    }

    /**
     * 사막 농부만 사막 작물을 거래한다: 신참은 대추야자 16개, 견습은 무화과를 사고 대추야자 씨·무화과·용과 씨앗을, 숙련은 말린 과일을,
     * 전문가는 꿀 강정을 판다. 평원 농부에게는 사막 작물 거래가 하나도 없다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void onlyDesertFarmerTradesDesertCrops(GameTestHelper helper) {
        var farmer = VillagerTrades.TRADES.get(VillagerProfession.FARMER);
        helper.assertTrue(buys(offers(helper, farmer.get(1), VillagerType.DESERT), ModItems.DATE.get(), 16)
                && buys(offers(helper, farmer.get(1), VillagerType.DESERT), ModItems.ALOE.get(), 12), "사막 신참: 대추야자·알로에");
        List<MerchantOffer> apprentice = offers(helper, farmer.get(2), VillagerType.DESERT);
        helper.assertTrue(buys(apprentice, ModItems.FIG.get(), 14) && sells(apprentice, ModItems.DATE_PIT.get())
                && sells(apprentice, ModItems.FIG_SEEDS.get()) && sells(apprentice, ModItems.DRAGON_FRUIT_SEEDS.get()), "사막 견습: 무화과, 씨앗");
        List<MerchantOffer> journeyman = offers(helper, farmer.get(3), VillagerType.DESERT);
        helper.assertTrue(sells(journeyman, ModItems.DRIED_DATE.get()) && sells(journeyman, ModItems.DRIED_FIG.get()), "사막 숙련: 말린 과일");
        helper.assertTrue(sells(offers(helper, farmer.get(4), VillagerType.DESERT), ModItems.DATE_HONEY_BAR.get()), "사막 전문가: 꿀 강정");
        List<Item> desert = List.of(ModItems.DATE.get(), ModItems.ALOE.get(), ModItems.FIG.get(), ModItems.DRAGON_FRUIT.get(),
                ModItems.DATE_PIT.get(), ModItems.FIG_SEEDS.get(), ModItems.DRAGON_FRUIT_SEEDS.get(), ModItems.DRIED_DATE.get(),
                ModItems.DRIED_FIG.get(), ModItems.DATE_HONEY_BAR.get());
        for (VillagerType type : List.of(VillagerType.PLAINS, VillagerType.SAVANNA, VillagerType.SNOW)) {
            List<MerchantOffer> all = offers(helper, farmer.values().stream().flatMap(Arrays::stream)
                    .toArray(VillagerTrades.ItemListing[]::new), type);
            helper.assertTrue(all.stream().noneMatch(o -> desert.stream().anyMatch(item -> o.getCostA().is(item) || o.getResult().is(item))),
                    "사막이 아닌 농부는 사막 작물을 거래하지 않는다: " + type);
        }
        helper.succeed();
    }

    /** 방랑 상인의 흔한 거래에 과일나무 묘목·삽목·사막 작물 씨앗이, 드문 거래에 화염고추·별빛밀 씨앗이 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void wandererSellsSaplingsAndDimensionSeeds(GameTestHelper helper) {
        List<MerchantOffer> generic = offers(helper, VillagerTrades.WANDERING_TRADER_TRADES.get(1));
        List<MerchantOffer> rare = offers(helper, VillagerTrades.WANDERING_TRADER_TRADES.get(2));
        helper.assertTrue(sells(generic, ModItems.PEACH_SAPLING.get()) && sells(generic, ModItems.OLIVE_SAPLING.get()), "흔한: 묘목");
        helper.assertTrue(sells(generic, ModItems.LIME_SAPLING.get()) && sells(generic, ModItems.PLUM_SAPLING.get())
                && sells(generic, ModItems.PERSIMMON_SAPLING.get()) && sells(generic, ModItems.POMEGRANATE_SAPLING.get()), "흔한: 새 과일나무 묘목");
        helper.assertTrue(sells(generic, ModItems.CINNAMON_SAPLING.get()) && sells(generic, ModItems.VANILLA_POD.get()), "흔한: 계피나무 묘목과 바닐라 꼬투리");
        helper.assertTrue(sells(generic, ModItems.BANANA_SAPLING.get()) && sells(generic, ModItems.COCONUT_SAPLING.get()), "흔한: 열대 나무 묘목");
        helper.assertTrue(sells(generic, ModItems.GREEN_PLUM_SAPLING.get()), "흔한: 매실나무 묘목");
        helper.assertTrue(sells(generic, ModItems.MANGO_SAPLING.get()) && sells(generic, ModItems.ALMOND_SAPLING.get())
                && sells(generic, ModItems.WALNUT_SAPLING.get()) && sells(generic, ModItems.CHESTNUT_SAPLING.get()), "흔한: 망고와 견과류 묘목");
        helper.assertTrue(sellsCutting(generic, ModItems.FROST_GRAPE.get()), "흔한: 서리포도 삽목");
        helper.assertTrue(sells(generic, ModItems.DATE_PIT.get()) && sells(generic, ModItems.FIG_SEEDS.get())
                && sells(generic, ModItems.DRAGON_FRUIT_SEEDS.get()) && sells(generic, ModItems.ALOE.get()), "흔한: 사막 작물 씨앗");
        helper.assertTrue(sells(rare, ModItems.FLAME_PEPPER_SEEDS.get()) && sells(rare, ModItems.STARLIGHT_WHEAT_SEEDS.get()),
                "드문: 차원 씨앗");
        helper.assertFalse(sells(generic, ModItems.FLAME_PEPPER_SEEDS.get()), "차원 씨앗은 흔한 거래에 없다");
        helper.succeed();
    }
}
