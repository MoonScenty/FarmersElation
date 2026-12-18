package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 요리사 주민 (설계 문서 12.8): 화덕이 일터이고, 무직 주민이 화덕을 찾아 직업을 얻으며, 재료를 사고 요리를 판다. 제과점에 한 명 서 있다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ChefGameTests {
    private ChefGameTests() {
    }

    /** 화덕의 모든 상태가 요리사 일터이고, 일터 태그에 든다. 숙성통은 요리사 일터가 아니다. */
    @GameTest(template = "empty_5x4x5")
    public static void bakingOvenIsChefWorkstation(GameTestHelper helper) {
        var chef = helper.getLevel().registryAccess().registryOrThrow(Registries.POINT_OF_INTEREST_TYPE)
                .getHolderOrThrow(ModVillagers.CHEF_POI.getKey());
        helper.assertTrue(chef.is(PoiTypeTags.ACQUIRABLE_JOB_SITE), "일터 태그");
        for (var state : ModBlocks.BAKING_OVEN.get().getStateDefinition().getPossibleStates()) {
            var poi = PoiTypes.forState(state);
            helper.assertTrue(poi.isPresent() && poi.get().is(ModVillagers.CHEF_POI.getKey()), "일터: " + state);
        }
        helper.assertTrue(ModVillagers.CHEF.get().heldJobSite().test(chef), "요리사의 일터");
        helper.assertFalse(ModVillagers.CHEF.get().heldJobSite().test(PoiTypes.forState(
                ModBlocks.OAK_AGING_BARREL.get().defaultBlockState()).orElseThrow()), "숙성통은 와인 양조사 일터");
        helper.succeed();
    }

    /** 무직 주민 옆에 화덕을 두면 그 주민이 요리사가 된다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 1200)
    public static void villagerBecomesChefAtOven(GameTestHelper helper) {
        // 빈 틀의 바닥은 y 0 바로 아래라, 화덕과 주민을 y 0에 둔다.
        helper.setBlock(new BlockPos(3, 0, 3), ModBlocks.BAKING_OVEN.get());
        Villager villager = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 0, 1));
        villager.setVillagerData(villager.getVillagerData().setProfession(VillagerProfession.NONE));
        helper.succeedWhen(() -> helper.assertTrue(villager.getVillagerData().getProfession() == ModVillagers.CHEF.get(),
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

    private static boolean sells(List<MerchantOffer> offers, Item item) {
        return offers.stream().anyMatch(o -> o.getResult().is(item) && o.getCostA().is(Items.EMERALD));
    }

    /** 신참은 밀가루 12개를 사고 찐빵을 팔며, 숙련은 치즈 피자, 장인은 치즈 플래터 연회 요리를 판다. */
    @GameTest(template = "empty_5x4x5")
    public static void chefTradesIngredientsAndDishes(GameTestHelper helper) {
        var trades = VillagerTrades.TRADES.get(ModVillagers.CHEF.get());
        helper.assertTrue(trades != null, "요리사 거래");
        List<MerchantOffer> novice = offers(helper, trades.get(1));
        helper.assertTrue(novice.stream().anyMatch(o -> o.getCostA().is(ModItems.WHEAT_FLOUR.get()) && o.getCostA().getCount() == 12),
                "신참: 밀가루 12");
        helper.assertTrue(sells(novice, ModItems.STEAMED_BUN.get()), "신참: 찐빵");
        helper.assertTrue(sells(offers(helper, trades.get(3)), ModItems.CHEESE_PIZZA.get()), "숙련: 치즈 피자");
        helper.assertTrue(sells(offers(helper, trades.get(5)), ModItems.CHEESE_PLATTER_BLOCK.get()), "장인: 치즈 플래터");
        helper.succeed();
    }

    /** 제과점에 요리사 한 명이 서 있고, 사라지지 않으며, 곧 화덕을 일터로 잡는다. */
    @GameTest(template = "bakery/bakery", timeoutTicks = 800)
    public static void bakeryHasChef(GameTestHelper helper) {
        helper.succeedWhen(() -> {
            var villagers = helper.getEntities(EntityType.VILLAGER);
            helper.assertTrue(villagers.size() == 1, "주민 한 명: " + villagers.size());
            Villager chef = villagers.get(0);
            helper.assertTrue(chef.getVillagerData().getProfession() == ModVillagers.CHEF.get() && chef.isPersistenceRequired(),
                    "요리사, 사라지지 않음: " + chef.getVillagerData());
            helper.assertTrue(chef.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent(), "화덕을 일터로 잡는다");
        });
    }
}
