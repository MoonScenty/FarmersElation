package me.moonscenty.farmerselation.gametest;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 농사·요리·양조·네더·엔드 진행 발전과제 (설계 문서 12.4): 대표 산물을 얻으면 받고, 와인은 숙성 등급을 잰다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ProgressionAdvancementGameTests {
    private static final List<String> IDS = List.of("farming/new_crops", "farming/fruit", "farming/sickle", "farming/every_field",
            "desert/desert_crops", "desert/sun_dried_fruit", "desert/desert_drink", "desert/desert_farmer",
            "cooking/flour", "cooking/pizza", "cooking/fried", "cooking/fermented", "cooking/aged_cheese", "cooking/feast",
            "cooking/barley_food", "cooking/barley_kitchen", "cooking/japanese_dish", "cooking/japanese_table",
            "cooking/jang", "cooking/korean_dish", "cooking/kimchi_kitchen", "cooking/rainy_day", "cooking/korean_table",
            "cooking/tavern_dish", "cooking/tavern_table",
            "brewing/grapes", "brewing/bottled_wine", "brewing/vintage_wine", "brewing/legendary_wine",
            "brewing/first_beer", "brewing/every_beer", "brewing/first_fruit_wine", "brewing/every_fruit_wine",
            "brewing/first_rice_wine", "brewing/every_rice_wine", "brewing/berry_wine", "brewing/sparkling_wine", "brewing/mead", "brewing/every_drink", "brewing/cheers", "cooking/chinese_dish", "cooking/chinese_table", "cooking/western_table", "cooking/rotisserie", "cooking/every_bread", "cooking/dessert_table", "cooking/every_feast", "cooking/tea_time", "cooking/barista",
            "nether/volcanic_soil", "nether/nether_crops", "nether/nether_greenhouse",
            "end/end_soil", "end/end_crops", "end/end_special_meal", "end/end_greenhouse", "end/two_greenhouses");
    private static final List<ItemLike> OVERWORLD_CROPS = List.of(ModItems.GARLIC.get(), ModItems.CHILI_PEPPER.get(), ModItems.CORN.get(),
            ModItems.BARLEY.get(), ModItems.SOYBEAN.get(), ModItems.STRAWBERRY.get(), ModItems.NAPA_CABBAGE.get(), ModItems.RADISH.get(),
            ModItems.GREEN_ONION.get(), ModItems.GINGER.get(), ModItems.CUCUMBER.get(), ModItems.HOPS.get(),
            ModItems.TEA_LEAVES.get(), ModItems.COFFEE_CHERRIES.get(), ModItems.SWEET_POTATO.get(), ModItems.EGGPLANT.get(), ModItems.PEANUT.get(), ModItems.SESAME.get(), ModItems.BLUEBERRY.get(),
            ModItems.PEPPERCORN.get(), ModItems.MUSTARD_SEED.get(), ModItems.BASIL.get(), ModItems.MINT.get(), ModItems.CILANTRO.get(),
            ModItems.SPINACH.get(), ModItems.ZUCCHINI.get(), ModItems.RED_BEAN.get(), ModItems.PEAS.get(),
            ModItems.LETTUCE.get(), ModItems.BELL_PEPPER.get(), ModItems.BROCCOLI.get(), ModItems.OATS.get(), ModItems.PINEAPPLE.get(), ModItems.RASPBERRY.get(),
            ModItems.TURNIP.get(), ModItems.CAULIFLOWER.get(), ModItems.ASPARAGUS.get(), ModItems.CELERY.get(), ModItems.RYE.get(), ModItems.BLACKBERRY.get(),
            ModItems.ROSEMARY.get(), ModItems.THYME.get(), ModItems.PARSLEY.get(), ModItems.OREGANO.get(), ModItems.SAFFRON.get(), ModItems.LAVENDER.get(),
            ModItems.LOTUS_ROOT.get(), ModItems.CRANBERRY.get(), ModItems.KIWI.get(), ModItems.BAMBOO_SHOOT.get(), ModItems.SUNFLOWER_SEEDS.get(), ModItems.MUSKMELON_SLICE.get());

    private ProgressionAdvancementGameTests() {
    }

    private static AdvancementHolder advancement(GameTestHelper helper, String path) {
        ResourceLocation id = FarmersElation.id(path);
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(id);
        helper.assertTrue(holder != null, "발전과제가 있다: " + id);
        return holder;
    }

    /**
     * 레벨·접속 목록에 넣지 않은 플레이어 (넣으면 다른 모드가 접속 패킷을 보내려다 테스트가 깨진다).
     * 레시피 해금 발전과제가 패킷을 보내므로, 바닐라 가짜 플레이어처럼 빈 채널에 물린 연결을 붙인다.
     */
    private static ServerPlayer player(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "farmer");
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), profile,
                net.minecraft.server.level.ClientInformation.createDefault());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(server, connection, player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false));
        return player;
    }

    /** 아이템을 손에 넣은 것처럼 인벤토리 변화 조건을 건드린다. */
    private static void obtain(ServerPlayer player, ItemStack stack) {
        player.getInventory().add(stack.copy());
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
    }

    private static boolean done(ServerPlayer player, AdvancementHolder holder) {
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static ItemStack wine(WineGrade grade) {
        ItemStack bottle = new ItemStack(ModItems.BOTTLED_WINE.get());
        bottle.set(ModDataComponents.GRAPE.get(), ModItems.RED_GRAPE.get());
        bottle.set(ModDataComponents.WINE_AGE.get(), grade.ticks());
        return bottle;
    }

    /** 쉰다섯 발전과제가 모두 있고 부모를 따라가면 탭의 뿌리에 닿는다. */
    @GameTest(template = "empty_5x4x5")
    public static void progressionAdvancementsAreLoaded(GameTestHelper helper) {
        ResourceLocation root = FarmersElation.id("root");
        for (String path : IDS) {
            AdvancementHolder holder = advancement(helper, path);
            helper.assertTrue(holder.value().display().isPresent(), "보이는 발전과제: " + path);
            ResourceLocation at = holder.id();
            for (int depth = 0; depth < 8 && !at.equals(root); depth++) {
                at = advancement(helper, at.getPath()).value().parent().orElseThrow();
            }
            helper.assertTrue(at.equals(root), "뿌리에 닿는다: " + path);
        }
        helper.succeed();
    }

    /** 새 작물 하나로 첫 과제를 받고, 쉰두 가지를 모두 거둬야 도전 과제가 끝나며 경험치 50을 준다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyFieldNeedsAllCrops(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AdvancementHolder first = advancement(helper, "farming/new_crops");
        AdvancementHolder every = advancement(helper, "farming/every_field");
        obtain(player, new ItemStack(ModItems.GARLIC.get()));
        helper.assertTrue(done(player, first), "마늘로 첫 과제");
        for (int i = 1; i < OVERWORLD_CROPS.size() - 1; i++) {
            obtain(player, new ItemStack(OVERWORLD_CROPS.get(i)));
        }
        helper.assertFalse(done(player, every), "하나가 빠지면 아직");
        int xp = player.totalExperience;
        obtain(player, new ItemStack(OVERWORLD_CROPS.get(OVERWORLD_CROPS.size() - 1)));
        helper.assertTrue(done(player, every), "쉰두 가지를 모두");
        helper.assertTrue(player.totalExperience >= xp + 50, "경험치 50");
        helper.succeed();
    }

    /** 사막 작물 하나로 첫 과제를 받고, 네 가지를 모두 거둬야 "사막의 농부"가 끝난다. 말린 무화과와 알로에 주스는 저마다 과제를 준다. */
    @GameTest(template = "empty_5x4x5")
    public static void desertFarmerNeedsAllFourCrops(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AdvancementHolder first = advancement(helper, "desert/desert_crops");
        AdvancementHolder farmer = advancement(helper, "desert/desert_farmer");
        AdvancementHolder dried = advancement(helper, "desert/sun_dried_fruit");
        AdvancementHolder drink = advancement(helper, "desert/desert_drink");
        obtain(player, new ItemStack(ModItems.ALOE.get()));
        helper.assertTrue(done(player, first), "알로에로 첫 과제");
        obtain(player, new ItemStack(ModItems.DATE.get()));
        obtain(player, new ItemStack(ModItems.FIG.get()));
        helper.assertFalse(done(player, farmer) || done(player, dried), "세 가지로는 아직, 생과일은 말린 것이 아니다");
        obtain(player, new ItemStack(ModItems.DRAGON_FRUIT.get()));
        helper.assertTrue(done(player, farmer), "네 가지를 모두");
        obtain(player, new ItemStack(ModItems.DRIED_FIG.get()));
        obtain(player, new ItemStack(ModItems.ALOE_JUICE.get()));
        helper.assertTrue(done(player, dried) && done(player, drink), "말린 무화과, 알로에 주스");
        helper.succeed();
    }

    /** 보리 음식·일본 요리 하나로 첫 과제를 받고, 마지막 하나까지 모두 얻어야 목표가 끝난다. 보리 자체는 보리 음식이 아니다. */
    @GameTest(template = "empty_5x4x5")
    public static void barleyAndJapaneseGoalsNeedEveryDish(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        obtain(player, new ItemStack(ModItems.BARLEY.get()));
        helper.assertFalse(done(player, advancement(helper, "cooking/barley_food")), "보리는 보리 음식이 아니다");
        needsEvery(helper, player, "cooking/barley_food", "cooking/barley_kitchen", List.of(ModItems.ROASTED_BARLEY.get(),
                ModItems.BARLEY_TEA.get(), ModItems.BARLEY_BREAD.get(), ModItems.BARLEY_RICE.get(), ModItems.BEEF_BARLEY_SOUP.get()));
        helper.assertFalse(done(player, advancement(helper, "cooking/japanese_dish")), "보리 음식은 일본 요리가 아니다");
        needsEvery(helper, player, "cooking/japanese_dish", "cooking/japanese_table", List.of(ModItems.ONIGIRI.get(),
                ModItems.UDON.get(), ModItems.RAMEN.get(), ModItems.TONKATSU.get(), ModItems.KATSUDON.get(), ModItems.TEMPURA.get(),
                ModItems.OYAKODON.get(), ModItems.SOBA.get(), ModItems.OMURICE.get(), ModItems.CURRY_RICE.get(), ModItems.KATSU_CURRY.get(), ModItems.YUBUCHOBAP.get()));
        helper.succeed();
    }

    /** 두부나 날만두는 중국 요리가 아니고, 하나로 첫 과제를, 아홉 가지를 모두 얻어야 "중식 한 상"을 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void chineseTableNeedsEveryDish(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemLike other : List.of(ModItems.TOFU.get(), ModItems.RAW_DUMPLING.get(), ModItems.TONKATSU.get())) {
            obtain(player, new ItemStack(other));
            helper.assertFalse(done(player, advancement(helper, "cooking/chinese_dish")), "중국 요리가 아니다: " + other);
        }
        needsEvery(helper, player, "cooking/chinese_dish", "cooking/chinese_table", List.of(ModItems.STEAMED_DUMPLING.get(),
                ModItems.STEAMED_BUN.get(), ModItems.MAPO_TOFU.get(), ModItems.SWEET_AND_SOUR_PORK.get(), ModItems.MALATANG.get(),
                ModItems.YANGZHOU_FRIED_RICE.get(), ModItems.JAJANGMYEON.get(), ModItems.YUXIANG_EGGPLANT.get(), ModItems.DANDAN_NOODLES.get()));
        helper.succeed();
    }

    /** 빵 일곱, 디저트 스물하나를 모두 얻어야 하고, 굽지 않은 것은 치지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void breadAndDessertGoalsNeedWholeSets(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        var sets = java.util.Map.of(
                "cooking/every_bread", List.<ItemLike>of(ModItems.BARLEY_BREAD.get(), ModItems.BAGUETTE.get(), ModItems.MILK_BREAD.get(), ModItems.PRETZEL.get(), ModItems.BAGEL.get(), ModItems.RED_BEAN_BUN.get(), ModItems.RYE_BREAD.get()),
                "cooking/dessert_table", List.<ItemLike>of(ModItems.DONUT.get(), ModItems.CHERRY_PIE_SLICE.get(), ModItems.PEACH_COMPOTE.get(), ModItems.CUSTARD_PUDDING.get(),
                        ModItems.CHEESECAKE.get(), ModItems.MACARON.get(), ModItems.CREAM_PUFF.get(), ModItems.TIRAMISU.get(),
                        ModItems.STRAWBERRY_SHORTCAKE.get(), ModItems.BLUEBERRY_MUFFIN.get(), ModItems.BUNGEOPPANG.get(), ModItems.PATBINGSU.get(),
                        ModItems.OATMEAL_COOKIE.get(), ModItems.RASPBERRY_TART.get(), ModItems.BLACKBERRY_COBBLER.get(), ModItems.LAVENDER_SHORTBREAD.get(),
                        ModItems.CRANBERRY_SCONE.get(), ModItems.ALMOND_COOKIE.get(), ModItems.WALNUT_PASTRY.get(),
                        ModItems.CINNAMON_ROLL.get(), ModItems.FRENCH_TOAST.get()));
        for (ItemLike raw : List.of(ModItems.RAW_BAGUETTE.get(), ModItems.RAW_MACARON.get(), ModItems.RAW_CHEESECAKE.get())) {
            obtain(player, new ItemStack(raw));
        }
        sets.forEach((path, items) -> {
            for (ItemLike item : items) {
                helper.assertFalse(done(player, advancement(helper, path)), path + " 아직: " + item);
                obtain(player, new ItemStack(item));
            }
            helper.assertTrue(done(player, advancement(helper, path)), path + " 모두");
        });
        helper.succeed();
    }

    /** 연회 하나로 "한 상 차림", 네 가지 한 몫씩을 모두 얻어야 "대연회". */
    @GameTest(template = "empty_5x4x5")
    public static void grandBanquetNeedsEveryFeast(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        needsEvery(helper, player, "cooking/feast", "cooking/every_feast", List.of(ModItems.ROAST_PIG.get(), ModItems.WINE_BRAISED_BEEF.get(),
                ModItems.CHEESE_PLATTER.get(), ModItems.SEAFOOD_PLATTER.get()));
        helper.succeed();
    }

    /** 차나 커피 한 잔으로 첫 과제를, 여덟 가지를 모두 얻어야 "동네 찻집 주인". 잎과 콩은 치지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void baristaNeedsEveryCup(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemLike raw : List.of(ModItems.TEA_LEAVES.get(), ModItems.GREEN_TEA_LEAVES.get(), ModItems.BLACK_TEA_LEAVES.get(), ModItems.GROUND_COFFEE.get())) {
            obtain(player, new ItemStack(raw));
        }
        needsEvery(helper, player, "cooking/tea_time", "cooking/barista", List.of(ModItems.GREEN_TEA.get(), ModItems.BLACK_TEA.get(), ModItems.MILK_TEA.get(), ModItems.COFFEE.get(), ModItems.CAFE_LATTE.get(), ModItems.CAFE_MOCHA.get(), ModItems.MINT_TEA.get(), ModItems.LAVENDER_TEA.get()));
        helper.succeed();
    }

    /** 피자로 화덕 과제를 받고, 굽지 않은 라자냐나 그라탱은 치지 않으며, 스물여덟 가지를 모두 얻어야 "양식 한 상"을 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void westernTableNeedsEveryDish(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        obtain(player, new ItemStack(ModItems.RAW_LASAGNA.get()));
        obtain(player, new ItemStack(ModItems.RAW_POTATO_GRATIN.get()));
        needsEvery(helper, player, "cooking/pizza", "cooking/western_table", List.of(ModItems.CHEESE_PIZZA.get(), ModItems.CREAM_PASTA.get(),
                ModItems.CHEESE_OMELETTE.get(), ModItems.GRILLED_CHEESE_SANDWICH.get(), ModItems.LASAGNA.get(), ModItems.POTATO_GRATIN.get(),
                ModItems.GARLIC_BUTTER_STEAK.get(), ModItems.HOT_DOG.get(), ModItems.POTATO_SALAD.get(),
                ModItems.MARGHERITA_PIZZA.get(), ModItems.CARBONARA.get(), ModItems.PESTO_PASTA.get(), ModItems.PEA_SOUP.get(),
                ModItems.CAESAR_SALAD.get(), ModItems.STUFFED_BELL_PEPPER.get(), ModItems.BROCCOLI_CHEESE_SOUP.get(), ModItems.HAWAIIAN_PIZZA.get(),
                ModItems.POT_AU_FEU.get(), ModItems.MINESTRONE.get(), ModItems.CAULIFLOWER_GRATIN.get(), ModItems.PASTRAMI_SANDWICH.get(),
                ModItems.ROSEMARY_LAMB_CHOPS.get(), ModItems.CREAM_OF_MUSHROOM_SOUP.get(), ModItems.AGLIO_E_OLIO.get(), ModItems.GREEK_SALAD.get(), ModItems.PAELLA.get(),
                ModItems.CHEESEBURGER.get(), ModItems.BARBECUE_RIBS.get()));
        helper.succeed();
    }

    /** 김치나 장, 일본 요리는 한국 요리가 아니고, 하나로 첫 과제를, 서른한 가지를 모두 얻어야 "한식 한 상"과 경험치 50을 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void koreanTableNeedsEveryDish(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemLike other : List.of(ModItems.KIMCHI.get(), ModItems.GOCHUJANG.get(), ModItems.UDON.get(), ModItems.PAJEON_BATTER.get(),
                ModItems.MARINATED_PORK.get())) {
            obtain(player, new ItemStack(other));
            helper.assertFalse(done(player, advancement(helper, "cooking/korean_dish")), "한국 요리가 아니다: " + other);
        }
        int xp = player.totalExperience;
        needsEvery(helper, player, "cooking/korean_dish", "cooking/korean_table", List.of(ModItems.BIBIMBAP.get(), ModItems.BULGOGI.get(),
                ModItems.JEYUK.get(), ModItems.KIMCHI_JJIGAE.get(), ModItems.DOENJANG_JJIGAE.get(), ModItems.TTEOKBOKKI.get(),
                ModItems.CHEESE_TTEOKBOKKI.get(), ModItems.KIMCHI_FRIED_RICE.get(), ModItems.SOY_SAUCE_EGG_RICE.get(),
                ModItems.BARLEY_RICE.get(), ModItems.KALGUKSU.get(), ModItems.BIBIM_GUKSU.get(), ModItems.PAJEON.get(),
                ModItems.RICE_CAKE.get(), ModItems.STEAMED_PEAR.get(), ModItems.KIMBAP.get(),
                ModItems.CHICKEN_MAYO_RICE.get(), ModItems.BUDAE_JJIGAE.get(), ModItems.JAPCHAE.get(),
                ModItems.SPINACH_SOUP.get(), ModItems.ZUCCHINI_JEON.get(), ModItems.RED_BEAN_PORRIDGE.get(), ModItems.PORK_SSAM.get(), ModItems.BRAISED_LOTUS_ROOT.get(),
                ModItems.CHESTNUT_RICE.get(), ModItems.SUJEONGGWA.get(), ModItems.HOTTEOK.get(),
                ModItems.YANGNYEOM_CHICKEN.get(), ModItems.KONGGUKSU.get(), ModItems.INJEOLMI.get(), ModItems.BARLEY_CAKE.get()));
        helper.assertTrue(player.totalExperience >= xp + 50, "경험치 50: " + xp + " → " + player.totalExperience);
        helper.succeed();
    }

    /** 장은 셋 다, 김치는 김치 요리까지 넷 다, "비 오는 날엔"은 파전과 막걸리를 함께 얻어야 받는다. 하나씩 빠지면 못 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void jangKimchiAndRainyDayNeedWholeSets(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        needsEvery(helper, player, "cooking/fermented", "cooking/jang",
                List.of(ModItems.DOENJANG.get(), ModItems.GOCHUJANG.get(), ModItems.SOY_SAUCE.get()));
        needsEvery(helper, player, "cooking/fermented", "cooking/kimchi_kitchen", List.of(ModItems.KIMCHI.get(), ModItems.KKAKDUGI.get(),
                ModItems.KIMCHI_JJIGAE.get(), ModItems.KIMCHI_FRIED_RICE.get()));
        obtain(player, new ItemStack(ModItems.CHEONGJU.get()));
        needsEvery(helper, player, "cooking/korean_dish", "cooking/rainy_day", List.of(ModItems.PAJEON.get(), ModItems.MAKGEOLLI.get()));
        helper.succeed();
    }

    /** 맥주잔에 술을 따르면 건배 과제를 받는다. 술이 아닌 것을 들고 누르면 받지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void pouringIntoMugIsCheers(GameTestHelper helper) {
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(2, 1, 2);
        helper.setBlock(pos, me.moonscenty.farmerselation.registry.ModBlocks.BEER_MUG.get());
        net.minecraft.core.BlockPos at = helper.absolutePos(pos);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at),
                net.minecraft.core.Direction.UP, at, false);
        ServerPlayer player = player(helper);
        for (ItemStack stack : List.of(new ItemStack(ModItems.APPLE_JUICE.get()), new ItemStack(ModItems.CHEONGJU.get()))) {
            boolean drink = stack.is(ModItems.CHEONGJU.get());
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            player.gameMode.useItemOn(player, helper.getLevel(), stack, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(done(player, advancement(helper, "brewing/cheers")) == drink, "따라야 건배: " + stack);
        }
        helper.succeed();
    }

    /** 홉이나 맥즙은 맥주가 아니고, 맥주 하나로 첫 과제를, 밀맥주와 흑맥주까지 얻어야 목표를 받는다. 와인과 과일주는 맥주로 치지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void beerGoalNeedsEveryBeer(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemStack notBeer : List.of(new ItemStack(ModItems.HOPS.get()), new ItemStack(ModItems.WORT.get()),
                new ItemStack(ModItems.DARK_WORT.get()), new ItemStack(ModItems.APPLE_CIDER.get()), wine(WineGrade.COMMON))) {
            obtain(player, notBeer);
            helper.assertFalse(done(player, advancement(helper, "brewing/first_beer")), "맥주가 아니다: " + notBeer);
        }
        needsEvery(helper, player, "brewing/first_beer", "brewing/every_beer", List.of(ModItems.BEER.get(), ModItems.WHEAT_BEER.get(),
                ModItems.DARK_BEER.get()));
        ServerPlayer other = player(helper);
        obtain(other, new ItemStack(ModItems.DARK_BEER.get()));
        helper.assertTrue(done(other, advancement(helper, "brewing/first_beer")), "흑맥주로도 첫 과제");
        helper.succeed();
    }

    /** 과일 주스나 맥주, 포도 와인은 과일주가 아니고, 하나로 첫 과제를, 네 가지를 모두 얻어야 목표를 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void fruitWineGoalNeedsAllFour(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemStack other : List.of(new ItemStack(ModItems.APPLE_JUICE.get()), new ItemStack(ModItems.PEAR_JUICE.get()),
                new ItemStack(ModItems.BEER.get()), wine(WineGrade.COMMON))) {
            obtain(player, other);
            helper.assertFalse(done(player, advancement(helper, "brewing/first_fruit_wine")), "과일주가 아니다: " + other);
        }
        needsEvery(helper, player, "brewing/first_fruit_wine", "brewing/every_fruit_wine", List.of(ModItems.APPLE_CIDER.get(),
                ModItems.PEAR_WINE.get(), ModItems.PEACH_WINE.get(), ModItems.GREEN_PLUM_WINE.get()));
        helper.succeed();
    }

    /** 술 자체나 덴푸라, 반죽만 입힌 생선은 안주 요리가 아니고, 하나로 첫 과제를, 열 가지를 모두 얻어야 목표를 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void tavernGoalNeedsEveryDish(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemLike other : List.of(ModItems.BEER.get(), ModItems.PEAR_WINE.get(), ModItems.BATTERED_FISH.get(), ModItems.PAJEON_BATTER.get(),
                ModItems.TEMPURA.get())) {
            obtain(player, new ItemStack(other));
            helper.assertFalse(done(player, advancement(helper, "cooking/tavern_dish")), "안주 요리가 아니다: " + other);
        }
        needsEvery(helper, player, "cooking/tavern_dish", "cooking/tavern_table", List.of(ModItems.FRIED_FISH.get(),
                ModItems.DARK_BEER_BEEF_STEW.get(), ModItems.CIDER_BRAISED_PORK.get(), ModItems.PEAR_WINE_CHICKEN.get(),
                ModItems.PEACH_WINE_SALMON.get(), ModItems.BEER_CHEESE_SOUP.get(), ModItems.CHEONGJU_COD.get(), ModItems.PAJEON.get(),
                ModItems.MEAD_RABBIT.get(), ModItems.BERRY_WINE_LAMB.get()));
        helper.succeed();
    }

    /** 술밑은 아직 술이 아니고, 막걸리 하나로 첫 과제를, 청주까지 얻어야 목표를 받는다. 맥주와 과일주는 쌀 술이 아니다. */
    @GameTest(template = "empty_5x4x5")
    public static void riceWineGoalNeedsBoth(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemLike other : List.of(ModItems.RICE_MASH.get(), ModItems.CLEAR_RICE_MASH.get(), ModItems.BEER.get(), ModItems.PEAR_WINE.get())) {
            obtain(player, new ItemStack(other));
            helper.assertFalse(done(player, advancement(helper, "brewing/first_rice_wine")), "쌀 술이 아니다: " + other);
        }
        needsEvery(helper, player, "brewing/first_rice_wine", "brewing/every_rice_wine",
                List.of(ModItems.MAKGEOLLI.get(), ModItems.CHEONGJU.get()));
        helper.succeed();
    }

    /** 꿀과 베리 주스는 술이 아니고, 벌꿀주와 베리 와인, 스파클링 와인이 저마다 과제를 준다. 열두 가지 술을 모두 얻어야 "술 익는 마을"과 경험치 50을 받고, 포도 와인은 치지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyDrinkNeedsAllTwelve(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        for (ItemStack other : List.of(new ItemStack(net.minecraft.world.item.Items.HONEY_BOTTLE), new ItemStack(ModItems.BERRY_JUICE.get()),
                wine(WineGrade.COMMON))) {
            obtain(player, other);
            helper.assertFalse(done(player, advancement(helper, "brewing/mead")) || done(player, advancement(helper, "brewing/berry_wine")),
                    "벌꿀주도 베리 와인도 아니다: " + other);
        }
        int xp = player.totalExperience;
        needsEvery(helper, player, "brewing/mead", "brewing/every_drink", List.of(ModItems.MEAD.get(), ModItems.BERRY_WINE.get(),
                ModItems.BEER.get(), ModItems.WHEAT_BEER.get(), ModItems.DARK_BEER.get(), ModItems.APPLE_CIDER.get(), ModItems.PEAR_WINE.get(),
                ModItems.PEACH_WINE.get(), ModItems.MAKGEOLLI.get(), ModItems.CHEONGJU.get(), ModItems.GREEN_PLUM_WINE.get(), ModItems.SPARKLING_WINE.get()));
        helper.assertTrue(done(player, advancement(helper, "brewing/berry_wine")), "베리 와인 과제");
        helper.assertTrue(done(player, advancement(helper, "brewing/sparkling_wine")), "스파클링 와인 과제");
        helper.assertTrue(player.totalExperience >= xp + 50, "경험치 50: " + xp + " → " + player.totalExperience);
        helper.succeed();
    }

    private static void needsEvery(GameTestHelper helper, ServerPlayer player, String first, String all, List<ItemLike> dishes) {
        for (int i = 0; i < dishes.size(); i++) {
            helper.assertFalse(done(player, advancement(helper, all)), i + "가지로는 아직: " + all);
            obtain(player, new ItemStack(dishes.get(i)));
            helper.assertTrue(done(player, advancement(helper, first)), "하나로 첫 과제: " + first);
        }
        helper.assertTrue(done(player, advancement(helper, all)), "모두 얻으면: " + all);
    }

    /** 고급 와인으로는 빈티지를 못 받고, 빈티지 와인은 빈티지만, 전설 와인은 전설까지 받는다 (경험치 100). */
    @GameTest(template = "empty_5x4x5")
    public static void wineAdvancementsMeasureGrade(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AdvancementHolder bottled = advancement(helper, "brewing/bottled_wine");
        AdvancementHolder vintage = advancement(helper, "brewing/vintage_wine");
        AdvancementHolder legendary = advancement(helper, "brewing/legendary_wine");
        obtain(player, wine(WineGrade.FINE));
        helper.assertTrue(done(player, bottled) && !done(player, vintage), "고급 와인: 병입만");
        obtain(player, new ItemStack(ModItems.BOTTLED_WINE.get()));
        helper.assertFalse(done(player, vintage), "숙성일 없는 병은 빈티지가 아니다");
        obtain(player, wine(WineGrade.VINTAGE));
        helper.assertTrue(done(player, vintage) && !done(player, legendary), "빈티지 와인: 빈티지까지");
        int xp = player.totalExperience;
        obtain(player, wine(WineGrade.LEGENDARY));
        helper.assertTrue(done(player, legendary), "전설 와인");
        helper.assertTrue(player.totalExperience >= xp + 100, "경험치 100");
        helper.succeed();
    }

    /** 온실 유리 하나로는 "세 차원, 한 농장"을 못 받고, 둘을 모두 갖추면 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void twoGreenhousesNeedsBothGlasses(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AdvancementHolder both = advancement(helper, "end/two_greenhouses");
        obtain(player, new ItemStack(ModItems.NETHER_GREENHOUSE_GLASS.get()));
        helper.assertTrue(done(player, advancement(helper, "nether/nether_greenhouse")) && !done(player, both), "네더 유리만");
        obtain(player, new ItemStack(ModItems.END_GREENHOUSE_GLASS.get()));
        helper.assertTrue(done(player, both), "두 유리 모두");
        helper.succeed();
    }
}
