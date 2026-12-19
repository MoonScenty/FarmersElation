package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 와인 양조사 주민 (설계 문서 12.7): 숙성통 여섯 종이 일터이고, 무직 주민이 숙성통을 찾아 직업을 얻으며, 포도를 사고 와인을 판다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VintnerGameTests {
    private VintnerGameTests() {
    }

    /** 숙성통 여섯 종의 모든 상태가 와인 양조사 일터이고, 일터는 무직 주민이 찾아가는 일터 태그에 든다. */
    @GameTest(template = "empty_5x4x5")
    public static void agingBarrelsAreVintnerWorkstations(GameTestHelper helper) {
        var poiTypes = helper.getLevel().registryAccess().registryOrThrow(Registries.POINT_OF_INTEREST_TYPE);
        var vintner = poiTypes.getHolderOrThrow(ModVillagers.VINTNER_POI.getKey());
        helper.assertTrue(vintner.is(PoiTypeTags.ACQUIRABLE_JOB_SITE), "일터 태그");
        for (Block barrel : List.<Block>of(ModBlocks.OAK_AGING_BARREL.get(), ModBlocks.BIRCH_AGING_BARREL.get(),
                ModBlocks.DARK_OAK_AGING_BARREL.get(), ModBlocks.CRIMSON_AGING_BARREL.get(), ModBlocks.WARPED_AGING_BARREL.get(),
                ModBlocks.CRYSTAL_AGING_BARREL.get())) {
            for (var state : barrel.getStateDefinition().getPossibleStates()) {
                var poi = PoiTypes.forState(state);
                helper.assertTrue(poi.isPresent() && poi.get().is(ModVillagers.VINTNER_POI.getKey()), "일터: " + state);
            }
        }
        helper.assertTrue(ModVillagers.VINTNER.get().heldJobSite().test(vintner), "와인 양조사의 일터");
        helper.succeed();
    }

    /** 무직 주민 옆에 참나무 숙성통을 두면 그 주민이 와인 양조사가 된다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 1200)
    public static void villagerBecomesVintnerAtAgingBarrel(GameTestHelper helper) {
        // 빈 틀의 바닥은 y 0 바로 아래라, 통과 주민을 y 0에 둔다.
        helper.setBlock(new BlockPos(3, 0, 3), ModBlocks.OAK_AGING_BARREL.get());
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 0, 1));
        villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NONE));
        helper.succeedWhen(() -> helper.assertTrue(villager.getVillagerData().getProfession() == ModVillagers.VINTNER.get(),
                "아직 직업: " + villager.getVillagerData().getProfession()));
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

    private static boolean sellsWine(List<MerchantOffer> offers, Item grape, WineGrade grade) {
        return offers.stream().anyMatch(o -> o.getResult().is(ModItems.BOTTLED_WINE.get()) && o.getCostA().is(Items.EMERALD)
                && o.getResult().get(ModDataComponents.GRAPE.get()) == grape
                && Long.valueOf(grade.ticks()).equals(o.getResult().get(ModDataComponents.WINE_AGE.get())));
    }

    /** 신참은 적포도 20개를 사고 코르크를 팔며, 숙련은 보통 적포도 와인, 장인은 고급 황금포도 와인을 판다. */
    @GameTest(template = "empty_5x4x5")
    public static void vintnerTradesGrapesAndWine(GameTestHelper helper) {
        var trades = VillagerTrades.TRADES.get(ModVillagers.VINTNER.get());
        helper.assertTrue(trades != null, "와인 양조사 거래");
        List<MerchantOffer> novice = offers(helper, trades.get(1));
        helper.assertTrue(novice.stream().anyMatch(o -> o.getCostA().is(ModItems.RED_GRAPE.get()) && o.getCostA().getCount() == 20),
                "신참: 적포도 20");
        helper.assertTrue(novice.stream().anyMatch(o -> o.getResult().is(ModItems.CORK.get())), "신참: 코르크");
        helper.assertTrue(sellsWine(offers(helper, trades.get(3)), ModItems.RED_GRAPE.get(), WineGrade.COMMON), "숙련: 보통 적포도 와인");
        helper.assertTrue(sellsWine(offers(helper, trades.get(5)), ModItems.GOLDEN_GRAPE.get(), WineGrade.FINE), "장인: 고급 황금포도 와인");
        helper.succeed();
    }

    /** 신참은 홉 20개를 사고, 견습은 맥주·밀맥주·막걸리를 에메랄드 하나에, 숙련은 흑맥주·사과주·청주를, 전문가는 배주·복숭아주를 둘에 판다. */
    @GameTest(template = "empty_5x4x5")
    public static void vintnerTradesHopsBeerFruitAndRiceWine(GameTestHelper helper) {
        var trades = VillagerTrades.TRADES.get(ModVillagers.VINTNER.get());
        helper.assertTrue(offers(helper, trades.get(1)).stream().anyMatch(o -> o.getCostA().is(ModItems.HOPS.get())
                && o.getCostA().getCount() == 20 && o.getResult().is(Items.EMERALD)), "신참: 홉 20");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(2)), ModItems.BEER.get(), 1), "견습: 맥주");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(3)), ModItems.DARK_BEER.get(), 2), "숙련: 흑맥주");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(2)), ModItems.WHEAT_BEER.get(), 1), "견습: 밀맥주");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(3)), ModItems.APPLE_CIDER.get(), 2), "숙련: 사과주");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(2)), ModItems.MAKGEOLLI.get(), 1), "견습: 막걸리");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(3)), ModItems.CHEONGJU.get(), 2), "숙련: 청주");
        List<MerchantOffer> expert = offers(helper, trades.get(4));
        helper.assertTrue(sellsDrink(expert, ModItems.PEAR_WINE.get(), 2) && sellsDrink(expert, ModItems.PEACH_WINE.get(), 2), "전문가: 배주·복숭아주");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(3)), ModItems.MEAD.get(), 2) && sellsDrink(expert, ModItems.BERRY_WINE.get(), 2), "숙련 벌꿀주, 전문가 베리 와인");
        helper.assertTrue(sellsDrink(offers(helper, trades.get(3)), ModItems.GREEN_PLUM_WINE.get(), 2) && sellsDrink(expert, ModItems.SPARKLING_WINE.get(), 3), "숙련 매실주, 전문가 스파클링 와인");
        helper.succeed();
    }

    private static boolean sellsDrink(List<MerchantOffer> offers, Item drink, int emeralds) {
        return offers.stream().anyMatch(o -> o.getResult().is(drink) && o.getCostA().is(Items.EMERALD)
                && o.getCostA().getCount() == emeralds);
    }
}
