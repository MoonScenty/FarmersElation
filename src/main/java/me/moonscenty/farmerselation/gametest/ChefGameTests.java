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
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
        helper.assertTrue(sells(offers(helper, trades.get(5)), ModItems.ROAST_PIG_BLOCK.get()), "장인: 통돼지구이");
        helper.succeed();
    }

    /** 중간 식재료(옥수수가루, 모차렐라, 바비큐 소스)를 사고, 그것으로 만드는 새 요리 여덟을 단계에 맞춰 판다. */
    @GameTest(template = "empty_5x4x5")
    public static void chefTradesMiddleIngredientsAndTheirDishes(GameTestHelper helper) {
        var trades = VillagerTrades.TRADES.get(ModVillagers.CHEF.get());
        List<ItemStack> buys = List.of(new ItemStack(ModItems.CORNMEAL.get(), 12), new ItemStack(ModItems.MOZZARELLA.get(), 6),
                new ItemStack(ModItems.BARBECUE_SAUCE.get(), 4));
        List<List<Item>> dishes = List.of(List.of(ModItems.BARLEY_CAKE.get()),
                List.of(ModItems.INJEOLMI.get(), ModItems.YUBUCHOBAP.get(), ModItems.FRUIT_YOGURT.get()),
                List.of(ModItems.KONGGUKSU.get(), ModItems.YANGNYEOM_CHICKEN.get(), ModItems.CHEESEBURGER.get()), List.of(ModItems.BARBECUE_RIBS.get()));
        for (int level = 1; level <= dishes.size(); level++) {
            List<MerchantOffer> offers = offers(helper, trades.get(level));
            for (Item dish : dishes.get(level - 1)) {
                helper.assertTrue(sells(offers, dish), level + "단계에서 판다: " + dish);
            }
            if (level <= buys.size()) {
                ItemStack buy = buys.get(level - 1);
                helper.assertTrue(offers.stream().anyMatch(o -> ItemStack.matches(o.getCostA(), buy) && o.getResult().is(Items.EMERALD)),
                        level + "단계에서 산다: " + buy);
            }
        }
        helper.succeed();
    }

    /** 신참은 볶은 보리 16개를 산다. 보리 음식, 일본 요리, 안주 요리는 단계가 오를수록 큰 요리를 팔고, 볶은 보리는 팔지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void chefSellsBarleyJapaneseAndTavernDishes(GameTestHelper helper) {
        var trades = VillagerTrades.TRADES.get(ModVillagers.CHEF.get());
        helper.assertTrue(offers(helper, trades.get(1)).stream().anyMatch(o -> o.getCostA().is(ModItems.ROASTED_BARLEY.get())
                && o.getCostA().getCount() == 16 && o.getResult().is(Items.EMERALD)), "신참: 볶은 보리 16");
        List<List<Item>> dishes = List.of(
                List.of(ModItems.BARLEY_BREAD.get(), ModItems.BARLEY_TEA.get(), ModItems.PRETZEL.get(), ModItems.BAGEL.get(),
                        ModItems.GREEN_TEA.get(), ModItems.BLACK_TEA.get(), ModItems.COFFEE.get(), ModItems.CARAMEL_POPCORN.get(), ModItems.BAKED_SWEET_POTATO.get(), ModItems.MINT_TEA.get(),
                        ModItems.RED_BEAN_BUN.get(), ModItems.BUNGEOPPANG.get(), ModItems.OATMEAL_COOKIE.get(), ModItems.RYE_BREAD.get(), ModItems.LAVENDER_TEA.get(), ModItems.LOTUS_ROOT_CHIPS.get(),
                        ModItems.ROASTED_CHESTNUTS.get(), ModItems.ALMOND_COOKIE.get(), ModItems.ROASTED_SUNFLOWER_SEEDS.get(), ModItems.BANANA_BREAD.get(), ModItems.HOTTEOK.get()),
                List.of(ModItems.ONIGIRI.get(), ModItems.BARLEY_RICE.get(), ModItems.KIMBAP.get(), ModItems.BAGUETTE.get(),
                        ModItems.MILK_BREAD.get(), ModItems.CUSTARD_PUDDING.get(), ModItems.CHEESE_STICKS.get(),
                        ModItems.STRAWBERRY_MILKSHAKE.get(), ModItems.CHOCOLATE_MILKSHAKE.get(), ModItems.MILK_TEA.get(), ModItems.CAFE_LATTE.get(),
                        ModItems.HOT_DOG.get(), ModItems.CORN_DOG.get(), ModItems.POTATO_SALAD.get(), ModItems.CAFE_MOCHA.get(),
                        ModItems.MILK_ICE_CREAM.get(), ModItems.STRAWBERRY_ICE_CREAM.get(), ModItems.CHOCOLATE_ICE_CREAM.get(),
                        ModItems.PEANUT_BUTTER_SANDWICH.get(), ModItems.BLUEBERRY_MUFFIN.get(), ModItems.CANDIED_SWEET_POTATO.get(), ModItems.BANH_MI.get(), ModItems.MINT_CHOCOLATE_ICE_CREAM.get(),
                        ModItems.ZUCCHINI_JEON.get(), ModItems.PATBINGSU.get(), ModItems.OATMEAL.get(), ModItems.BLT_SANDWICH.get(),
                        ModItems.CAESAR_SALAD.get(), ModItems.PINEAPPLE_JUICE.get(), ModItems.BACON_WRAPPED_ASPARAGUS.get(), ModItems.BLACKBERRY_COBBLER.get(),
                        ModItems.GREEK_SALAD.get(), ModItems.LAVENDER_SHORTBREAD.get(), ModItems.DRIED_PERSIMMON.get(), ModItems.POMEGRANATE_JUICE.get(), ModItems.CRANBERRY_JUICE.get(), ModItems.CRANBERRY_SCONE.get(),
                        ModItems.MANGO_JUICE.get(), ModItems.WALNUT_PASTRY.get(), ModItems.CHESTNUT_RICE.get(), ModItems.BANANA_MILK.get(), ModItems.MELON_BREAD.get(), ModItems.GREEN_PLUM_SYRUP.get(),
                        ModItems.CINNAMON_ROLL.get(), ModItems.FRENCH_TOAST.get(), ModItems.VANILLA_ICE_CREAM.get(), ModItems.VANILLA_MILKSHAKE.get()),
                List.of(ModItems.UDON.get(), ModItems.TONKATSU.get(), ModItems.TEMPURA.get(), ModItems.FRIED_FISH.get(),
                        ModItems.BEER_CHEESE_SOUP.get(), ModItems.PAJEON.get(), ModItems.MAPO_TOFU.get(),
                        ModItems.YANGZHOU_FRIED_RICE.get(), ModItems.SOBA.get(), ModItems.POTATO_GRATIN.get(), ModItems.MACARON.get(), ModItems.OMURICE.get(), ModItems.CREAM_PUFF.get(),
                        ModItems.YUXIANG_EGGPLANT.get(), ModItems.CURRY_RICE.get(), ModItems.PESTO_PASTA.get(), ModItems.HONEY_MUSTARD_CHICKEN.get(),
                        ModItems.SPINACH_SOUP.get(), ModItems.PEA_SOUP.get(), ModItems.RED_BEAN_PORRIDGE.get(),
                        ModItems.PORK_SSAM.get(), ModItems.BROCCOLI_CHEESE_SOUP.get(), ModItems.RASPBERRY_TART.get(),
                        ModItems.MINESTRONE.get(), ModItems.CAULIFLOWER_GRATIN.get(), ModItems.PASTRAMI_SANDWICH.get(), ModItems.CREAM_OF_MUSHROOM_SOUP.get(), ModItems.AGLIO_E_OLIO.get(), ModItems.CEVICHE.get(), ModItems.BRAISED_LOTUS_ROOT.get(), ModItems.MANGO_STICKY_RICE.get(), ModItems.BAMBOO_SHOOT_RICE.get(), ModItems.SUJEONGGWA.get(), ModItems.DONER_KEBAB.get()),
                List.of(ModItems.RAMEN.get(), ModItems.KATSUDON.get(), ModItems.BEEF_BARLEY_SOUP.get(),
                        ModItems.DARK_BEER_BEEF_STEW.get(), ModItems.CIDER_BRAISED_PORK.get(), ModItems.PEAR_WINE_CHICKEN.get(),
                        ModItems.PEACH_WINE_SALMON.get(), ModItems.CHEONGJU_COD.get(),
                        ModItems.SWEET_AND_SOUR_PORK.get(), ModItems.MALATANG.get(), ModItems.MEAD_RABBIT.get(),
                        ModItems.BERRY_WINE_LAMB.get(), ModItems.JAJANGMYEON.get(), ModItems.OYAKODON.get(), ModItems.LASAGNA.get(),
                        ModItems.CHEESECAKE.get(), ModItems.GARLIC_BUTTER_STEAK.get(), ModItems.CHICKEN_MAYO_RICE.get(), ModItems.BUDAE_JJIGAE.get(),
                        ModItems.TIRAMISU.get(), ModItems.STRAWBERRY_SHORTCAKE.get(), ModItems.DANDAN_NOODLES.get(), ModItems.JAPCHAE.get(),
                        ModItems.KATSU_CURRY.get(), ModItems.CARBONARA.get(), ModItems.PHO.get(), ModItems.MARGHERITA_PIZZA.get(), ModItems.SPINACH_CURRY.get(),
                        ModItems.STUFFED_BELL_PEPPER.get(), ModItems.PINEAPPLE_FRIED_RICE.get(), ModItems.HAWAIIAN_PIZZA.get(), ModItems.POT_AU_FEU.get(), ModItems.ROSEMARY_LAMB_CHOPS.get(), ModItems.PAELLA.get(),
                        ModItems.PAD_THAI.get(), ModItems.POMEGRANATE_CHICKEN.get(), ModItems.CRANBERRY_CHICKEN.get(), ModItems.GREEN_CURRY.get(), ModItems.ROTISSERIE_CHICKEN.get()));
        for (int level = 1; level <= dishes.size(); level++) {
            List<MerchantOffer> offers = offers(helper, trades.get(level));
            for (Item dish : dishes.get(level - 1)) {
                helper.assertTrue(sells(offers, dish), level + "단계에서 판다: " + dish);
            }
            helper.assertFalse(sells(offers, ModItems.ROASTED_BARLEY.get()), "볶은 보리는 팔지 않는다: " + level);
        }
        helper.succeed();
    }

    /**
     * 사막 요리사는 신참에 말린 대추야자 10개를 사고 알로에 주스를 팔며, 견습은 용과 스무디, 숙련은 무화과 잼을 사고 무화과 타르트를,
     * 전문가는 사막 과일 샐러드를 판다. 평원 요리사에게는 사막 요리 거래가 하나도 없다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void onlyDesertChefTradesDesertDishes(GameTestHelper helper) {
        var trades = VillagerTrades.TRADES.get(ModVillagers.CHEF.get());
        List<MerchantOffer> novice = offers(helper, trades.get(1), VillagerType.DESERT);
        helper.assertTrue(novice.stream().anyMatch(o -> o.getCostA().is(ModItems.DRIED_DATE.get()) && o.getCostA().getCount() == 10)
                && sells(novice, ModItems.ALOE_JUICE.get()), "사막 신참: 말린 대추야자, 알로에 주스");
        helper.assertTrue(sells(offers(helper, trades.get(2), VillagerType.DESERT), ModItems.DRAGON_FRUIT_SMOOTHIE.get()), "사막 견습: 스무디");
        List<MerchantOffer> journeyman = offers(helper, trades.get(3), VillagerType.DESERT);
        helper.assertTrue(journeyman.stream().anyMatch(o -> o.getCostA().is(ModItems.FIG_JAM.get()) && o.getCostA().getCount() == 4)
                && journeyman.stream().anyMatch(o -> o.getResult().is(ModItems.FIG_TART.get()) && o.getResult().getCount() == 2),
                "사막 숙련: 무화과 잼, 무화과 타르트 2");
        helper.assertTrue(sells(offers(helper, trades.get(4), VillagerType.DESERT), ModItems.DESERT_FRUIT_SALAD.get()), "사막 전문가: 샐러드");
        helper.assertTrue(sells(offers(helper, trades.get(1), VillagerType.DESERT), ModItems.STEAMED_BUN.get()), "사막 요리사도 찐빵을 판다");
        List<Item> desert = List.of(ModItems.DRIED_DATE.get(), ModItems.DRIED_FIG.get(), ModItems.FIG_JAM.get(), ModItems.ALOE_JUICE.get(),
                ModItems.DRAGON_FRUIT_SMOOTHIE.get(), ModItems.FIG_TART.get(), ModItems.DESERT_FRUIT_SALAD.get());
        List<MerchantOffer> plains = offers(helper, trades.values().stream().flatMap(java.util.Arrays::stream)
                .toArray(VillagerTrades.ItemListing[]::new));
        helper.assertTrue(!plains.isEmpty() && plains.stream().noneMatch(o -> desert.stream()
                .anyMatch(item -> o.getCostA().is(item) || o.getResult().is(item))), "평원 요리사는 사막 요리를 거래하지 않는다");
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
