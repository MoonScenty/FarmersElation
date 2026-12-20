package me.moonscenty.farmerselation.world;

import java.util.List;
import java.util.function.Supplier;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModVillagers;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/**
 * 주민 거래 (설계 문서 12.6, 12.7, 12.8). 와인 양조사는 포도를 사들이고 양조 재료와 등급별 와인을, 요리사는 재료를 사들이고 요리를 판다. 농부 주민은 이 모드 작물·과일을 사들이고 씨앗·포도 삽목을 팔며, 숙련부터 구조물 탐험 지도(12.5)를 판다.
 * 사막 옷을 입은 농부만 사막 작물을 사들이고 그 씨앗과 말린 과일을 판다. 사막 옷을 입은 요리사만 말린 과일·잼을 사들이고 사막 요리를 판다.
 * 방랑 상인은 과일나무 묘목·포도 삽목·사막 작물 씨앗을 흔히, 네더·엔드 씨앗을 드물게 판다. 모두 그 단계의 거래 후보에 더해진다.
 */
@EventBusSubscriber(modid = FarmersElation.MOD_ID)
public final class ModVillagerTrades {
    /** 농부가 사들이는 것: 단계, 아이템, 에메랄드 하나에 받는 수. 바닐라 농부의 밀·감자 거래와 같은 값 띠. */
    public record Buy(int level, Supplier<? extends Item> item, int count) {
    }

    /** 농부·방랑 상인이 파는 것: 단계(방랑 상인은 0 흔함, 1 드묾), 아이템, 에메랄드 값, 받는 수. 포도 삽목은 품종을 단다. */
    public record Sell(int level, Supplier<? extends Item> item, Supplier<? extends Item> grape, WineGrade grade, int emeralds, int count) {
        public Sell(int level, Supplier<? extends Item> item, Supplier<? extends Item> grape, int emeralds, int count) {
            this(level, item, grape, null, emeralds, count);
        }

        /** 병입 와인 한 병: 그 품종·등급 (숙성 틱은 그 등급이 되는 최솟값). */
        static Sell wine(int level, Supplier<? extends Item> grape, WineGrade grade, int emeralds) {
            return new Sell(level, ModItems.BOTTLED_WINE, grape, grade, emeralds, 1);
        }

        ItemStack stack() {
            ItemStack stack = new ItemStack(item.get(), count);
            if (grape != null) {
                stack.set(ModDataComponents.GRAPE.get(), grape.get());
            }
            if (grade != null) {
                stack.set(ModDataComponents.WINE_AGE.get(), grade.ticks());
            }
            return stack;
        }
    }

    public static final List<Buy> FARMER_BUYS = List.of(
            new Buy(1, ModItems.GARLIC, 22), new Buy(1, ModItems.CORN, 20), new Buy(1, ModItems.BARLEY, 20),
            new Buy(1, ModItems.RADISH, 22),
            new Buy(2, ModItems.CUCUMBER, 18), new Buy(2, ModItems.NAPA_CABBAGE, 12), new Buy(2, ModItems.STRAWBERRY, 20),
            new Buy(2, ModItems.CHILI_PEPPER, 22), new Buy(2, ModItems.TEA_LEAVES, 20), new Buy(2, ModItems.COFFEE_CHERRIES, 18),
            new Buy(1, ModItems.SWEET_POTATO, 24), new Buy(2, ModItems.EGGPLANT, 18), new Buy(2, ModItems.PEANUT, 22), new Buy(2, ModItems.BLUEBERRY, 20),
            new Buy(2, ModItems.PEPPERCORN, 22), new Buy(2, ModItems.BASIL, 20), new Buy(2, ModItems.MINT, 20), new Buy(2, ModItems.CILANTRO, 20),
            new Buy(2, ModItems.SPINACH, 20), new Buy(2, ModItems.ZUCCHINI, 16), new Buy(2, ModItems.RED_BEAN, 22), new Buy(2, ModItems.PEAS, 22),
            new Buy(1, ModItems.OATS, 22), new Buy(2, ModItems.LETTUCE, 20), new Buy(2, ModItems.BELL_PEPPER, 18), new Buy(2, ModItems.BROCCOLI, 18),
            new Buy(3, ModItems.PINEAPPLE, 12), new Buy(2, ModItems.RASPBERRY, 20),
            new Buy(1, ModItems.TURNIP, 22), new Buy(1, ModItems.RYE, 22), new Buy(2, ModItems.CAULIFLOWER, 16), new Buy(2, ModItems.ASPARAGUS, 20),
            new Buy(2, ModItems.CELERY, 20), new Buy(2, ModItems.BLACKBERRY, 20),
            new Buy(2, ModItems.ROSEMARY, 20), new Buy(2, ModItems.THYME, 20), new Buy(2, ModItems.PARSLEY, 20), new Buy(2, ModItems.OREGANO, 20), new Buy(2, ModItems.LAVENDER, 20),
            new Buy(4, ModItems.SAFFRON, 8),
            new Buy(2, ModItems.LOTUS_ROOT, 20), new Buy(2, ModItems.CRANBERRY, 20),
            new Buy(2, ModItems.KIWI, 16), new Buy(2, ModItems.BAMBOO_SHOOT, 18), new Buy(2, ModItems.SUNFLOWER_SEEDS, 24),
            new Buy(3, ModItems.ORANGE, 12), new Buy(3, ModItems.LEMON, 12), new Buy(3, ModItems.PEACH, 12), new Buy(3, ModItems.PEAR, 12),
            new Buy(3, ModItems.LIME, 12), new Buy(3, ModItems.PLUM, 12), new Buy(3, ModItems.PERSIMMON, 12), new Buy(3, ModItems.POMEGRANATE, 12),
            new Buy(3, ModItems.MANGO, 12), new Buy(3, ModItems.ALMOND, 20), new Buy(3, ModItems.WALNUT, 20), new Buy(3, ModItems.CHESTNUT, 20),
            new Buy(3, ModItems.BANANA, 12), new Buy(3, ModItems.COCONUT, 12), new Buy(3, ModItems.GREEN_PLUM, 16),
            new Buy(3, ModItems.CINNAMON, 16), new Buy(3, ModItems.VANILLA_BEAN, 12),
            new Buy(4, ModItems.CHERRY, 20), new Buy(4, ModItems.OLIVE, 20));

    public static final List<Sell> FARMER_SELLS = List.of(
            new Sell(2, ModItems.CHILI_PEPPER_SEEDS, null, 1, 4), new Sell(2, ModItems.NAPA_CABBAGE_SEEDS, null, 1, 4),
            new Sell(2, ModItems.GREEN_ONION_SEEDS, null, 1, 4), new Sell(2, ModItems.CUCUMBER_SEEDS, null, 1, 4),
            new Sell(2, ModItems.KIWI_SEEDS, null, 1, 4), new Sell(2, ModItems.MUSKMELON_SEEDS, null, 1, 4),
            new Sell(2, ModItems.HOP_SEEDS, null, 1, 4), new Sell(2, ModItems.TEA_SEEDS, null, 1, 4), new Sell(2, ModItems.GREEN_COFFEE_BEANS, null, 1, 4),
            new Sell(2, ModItems.EGGPLANT_SEEDS, null, 1, 4), new Sell(2, ModItems.SESAME, null, 1, 4),
            new Sell(2, ModItems.MUSTARD_SEED, null, 1, 4), new Sell(2, ModItems.BASIL_SEEDS, null, 1, 4), new Sell(2, ModItems.CILANTRO_SEEDS, null, 1, 4),
            new Sell(2, ModItems.SPINACH_SEEDS, null, 1, 4), new Sell(2, ModItems.ZUCCHINI_SEEDS, null, 1, 4),
            new Sell(2, ModItems.LETTUCE_SEEDS, null, 1, 4), new Sell(2, ModItems.BELL_PEPPER_SEEDS, null, 1, 4), new Sell(2, ModItems.BROCCOLI_SEEDS, null, 1, 4),
            new Sell(2, ModItems.TURNIP_SEEDS, null, 1, 4), new Sell(2, ModItems.CAULIFLOWER_SEEDS, null, 1, 4), new Sell(2, ModItems.ASPARAGUS_SEEDS, null, 1, 4), new Sell(2, ModItems.CELERY_SEEDS, null, 1, 4),
            new Sell(2, ModItems.THYME_SEEDS, null, 1, 4), new Sell(2, ModItems.PARSLEY_SEEDS, null, 1, 4), new Sell(2, ModItems.OREGANO_SEEDS, null, 1, 4), new Sell(3, ModItems.SAFFRON_BULB, null, 2, 2),
            new Sell(4, ModItems.GRAPE_CUTTING, ModItems.RED_GRAPE, 4, 2), new Sell(4, ModItems.GRAPE_CUTTING, ModItems.WHITE_GRAPE, 4, 2),
            new Sell(5, ModItems.GRAPE_CUTTING, ModItems.MUSCAT_GRAPE, 8, 2), new Sell(5, ModItems.GRAPE_CUTTING, ModItems.GOLDEN_GRAPE, 12, 1));

    /** 사막 농부만 하는 거래 (설계 문서 12.6): 신참·견습은 사막 작물을 사고, 견습은 씨앗을, 숙련은 말린 과일을, 전문가는 꿀 강정을 판다. */
    public static final List<Buy> DESERT_FARMER_BUYS = List.of(
            new Buy(1, ModItems.DATE, 16), new Buy(1, ModItems.ALOE, 12),
            new Buy(2, ModItems.FIG, 14), new Buy(2, ModItems.DRAGON_FRUIT, 10));

    public static final List<Sell> DESERT_FARMER_SELLS = List.of(
            new Sell(2, ModItems.DATE_PIT, null, 1, 4), new Sell(2, ModItems.FIG_SEEDS, null, 1, 4),
            new Sell(2, ModItems.DRAGON_FRUIT_SEEDS, null, 1, 4),
            new Sell(3, ModItems.DRIED_DATE, null, 1, 6), new Sell(3, ModItems.DRIED_FIG, null, 1, 6),
            new Sell(4, ModItems.DATE_HONEY_BAR, null, 1, 3));

    public static final List<Sell> WANDERER_SELLS = List.of(
            new Sell(0, ModItems.APPLE_SAPLING, null, 5, 1), new Sell(0, ModItems.ORANGE_SAPLING, null, 5, 1),
            new Sell(0, ModItems.LEMON_SAPLING, null, 5, 1), new Sell(0, ModItems.PEACH_SAPLING, null, 5, 1),
            new Sell(0, ModItems.PEAR_SAPLING, null, 5, 1), new Sell(0, ModItems.CHERRY_SAPLING, null, 5, 1),
            new Sell(0, ModItems.OLIVE_SAPLING, null, 5, 1),
            new Sell(0, ModItems.LIME_SAPLING, null, 5, 1), new Sell(0, ModItems.PLUM_SAPLING, null, 5, 1),
            new Sell(0, ModItems.PERSIMMON_SAPLING, null, 5, 1), new Sell(0, ModItems.POMEGRANATE_SAPLING, null, 5, 1),
            new Sell(0, ModItems.MANGO_SAPLING, null, 5, 1), new Sell(0, ModItems.ALMOND_SAPLING, null, 5, 1),
            new Sell(0, ModItems.WALNUT_SAPLING, null, 5, 1), new Sell(0, ModItems.CHESTNUT_SAPLING, null, 5, 1),
            new Sell(0, ModItems.BANANA_SAPLING, null, 5, 1), new Sell(0, ModItems.COCONUT_SAPLING, null, 5, 1),
            new Sell(0, ModItems.GREEN_PLUM_SAPLING, null, 5, 1),
            new Sell(0, ModItems.CINNAMON_SAPLING, null, 5, 1), new Sell(0, ModItems.VANILLA_POD, null, 3, 1),
            new Sell(0, ModItems.GRAPE_CUTTING, ModItems.BLACK_GRAPE, 3, 2), new Sell(0, ModItems.GRAPE_CUTTING, ModItems.PINK_GRAPE, 3, 2),
            new Sell(0, ModItems.GRAPE_CUTTING, ModItems.FROST_GRAPE, 3, 2),
            new Sell(0, ModItems.DATE_PIT, null, 2, 3), new Sell(0, ModItems.FIG_SEEDS, null, 2, 3),
            new Sell(0, ModItems.DRAGON_FRUIT_SEEDS, null, 2, 3), new Sell(0, ModItems.ALOE, null, 2, 2),
            new Sell(1, ModItems.FLAME_PEPPER_SEEDS, null, 10, 2), new Sell(1, ModItems.MAGMA_TOMATO_SEEDS, null, 10, 2),
            new Sell(1, ModItems.STARLIGHT_WHEAT_SEEDS, null, 12, 2), new Sell(1, ModItems.CHORUS_TOMATO_SEEDS, null, 12, 2));

    /** 와인 양조사 (설계 문서 12.7): 포도와 홉을 사들이고, 코르크·병·효모·포도즙에서 시작해 맥주 셋, 과일주 넷, 쌀 술 둘, 벌꿀주와 베리 와인, 스파클링 와인, 단계가 오를수록 더 오래 묵은 와인을 판다. */
    public static final List<Buy> VINTNER_BUYS = List.of(
            new Buy(1, ModItems.RED_GRAPE, 20), new Buy(1, ModItems.WHITE_GRAPE, 20),
            new Buy(1, ModItems.HOPS, 20),
            new Buy(2, ModItems.BLACK_GRAPE, 16), new Buy(2, ModItems.PINK_GRAPE, 16),
            new Buy(3, ModItems.MUSCAT_GRAPE, 12), new Buy(4, ModItems.RAISINS, 10));

    public static final List<Sell> VINTNER_SELLS = List.of(
            new Sell(1, ModItems.CORK, null, 1, 6), new Sell(1, ModItems.EMPTY_WINE_BOTTLE, null, 1, 3),
            new Sell(2, ModItems.YEAST, null, 2, 4), new Sell(2, ModItems.GRAPE_JUICE, ModItems.WHITE_GRAPE, 1, 1),
            new Sell(2, ModItems.BEER, null, 1, 1), new Sell(2, ModItems.WHEAT_BEER, null, 1, 1),
            new Sell(2, ModItems.MAKGEOLLI, null, 1, 1), new Sell(3, ModItems.CHEONGJU, null, 2, 1),
            new Sell(3, ModItems.DARK_BEER, null, 2, 1), new Sell(3, ModItems.APPLE_CIDER, null, 2, 1),
            new Sell(4, ModItems.PEAR_WINE, null, 2, 1), new Sell(4, ModItems.PEACH_WINE, null, 2, 1),
            new Sell(3, ModItems.MEAD, null, 2, 1), new Sell(4, ModItems.BERRY_WINE, null, 2, 1),
            new Sell(3, ModItems.GREEN_PLUM_WINE, null, 2, 1), new Sell(4, ModItems.SPARKLING_WINE, null, 3, 1),
            new Sell(2, ModItems.BEER_MUG, null, 1, 2),
            new Sell(3, ModItems.WINE_GLASS, null, 1, 2), Sell.wine(3, ModItems.RED_GRAPE, WineGrade.COMMON, 5),
            Sell.wine(4, ModItems.WHITE_GRAPE, WineGrade.AGED, 10), Sell.wine(4, ModItems.BLACK_GRAPE, WineGrade.AGED, 10),
            Sell.wine(5, ModItems.MUSCAT_GRAPE, WineGrade.FINE, 18), Sell.wine(5, ModItems.GOLDEN_GRAPE, WineGrade.FINE, 24));

    /** 요리사 (설계 문서 12.8): 밀가루·달걀·버터 같은 재료를 사들이고, 간식에서 시작해 단계가 오를수록 큰 요리와 연회 요리를 판다. */
    public static final List<Buy> CHEF_BUYS = List.of(
            new Buy(1, ModItems.WHEAT_FLOUR, 12), new Buy(1, () -> net.minecraft.world.item.Items.EGG, 16),
            new Buy(1, ModItems.ROASTED_BARLEY, 16), new Buy(1, ModItems.CORNMEAL, 12),
            new Buy(2, ModItems.BUTTER, 6), new Buy(2, ModItems.CHILI_POWDER, 24), new Buy(2, ModItems.MOZZARELLA, 6),
            new Buy(3, ModItems.KIMCHI, 4), new Buy(3, ModItems.BARBECUE_SAUCE, 4),
            new Buy(4, ModItems.AGED_CHEESE_WHEEL, 1));

    public static final List<Sell> CHEF_SELLS = List.of(
            new Sell(1, ModItems.STEAMED_BUN, null, 1, 3), new Sell(1, ModItems.POPCORN, null, 1, 4),
            new Sell(1, ModItems.BARLEY_BREAD, null, 1, 4), new Sell(1, ModItems.BARLEY_TEA, null, 1, 1),
            new Sell(1, ModItems.PRETZEL, null, 1, 4), new Sell(1, ModItems.BAGEL, null, 1, 3),
            new Sell(2, ModItems.BAGUETTE, null, 1, 2), new Sell(2, ModItems.MILK_BREAD, null, 1, 2), new Sell(2, ModItems.CUSTARD_PUDDING, null, 1, 1),
            new Sell(3, ModItems.MACARON, null, 2, 5), new Sell(4, ModItems.CHEESECAKE, null, 3, 3),
            new Sell(2, ModItems.CHEESE_STICKS, null, 1, 2), new Sell(2, ModItems.STRAWBERRY_MILKSHAKE, null, 1, 1),
            new Sell(2, ModItems.CHOCOLATE_MILKSHAKE, null, 1, 1), new Sell(4, ModItems.GARLIC_BUTTER_STEAK, null, 4, 1),
            new Sell(1, ModItems.GREEN_TEA, null, 1, 1), new Sell(1, ModItems.BLACK_TEA, null, 1, 1), new Sell(1, ModItems.COFFEE, null, 1, 1),
            new Sell(2, ModItems.MILK_TEA, null, 1, 1), new Sell(2, ModItems.CAFE_LATTE, null, 1, 1),
            new Sell(2, ModItems.HOT_DOG, null, 2, 1), new Sell(2, ModItems.CORN_DOG, null, 1, 1), new Sell(2, ModItems.POTATO_SALAD, null, 2, 1),
            new Sell(3, ModItems.OMURICE, null, 3, 1), new Sell(4, ModItems.CHICKEN_MAYO_RICE, null, 4, 1), new Sell(4, ModItems.BUDAE_JJIGAE, null, 4, 1),
            new Sell(1, ModItems.CARAMEL_POPCORN, null, 1, 3), new Sell(2, ModItems.MILK_ICE_CREAM, null, 1, 1), new Sell(2, ModItems.STRAWBERRY_ICE_CREAM, null, 1, 1),
            new Sell(2, ModItems.CHOCOLATE_ICE_CREAM, null, 1, 1), new Sell(2, ModItems.CAFE_MOCHA, null, 1, 1), new Sell(3, ModItems.CREAM_PUFF, null, 2, 3),
            new Sell(4, ModItems.TIRAMISU, null, 3, 2), new Sell(4, ModItems.STRAWBERRY_SHORTCAKE, null, 3, 2),
            new Sell(1, ModItems.BAKED_SWEET_POTATO, null, 1, 4), new Sell(2, ModItems.PEANUT_BUTTER_SANDWICH, null, 1, 1), new Sell(2, ModItems.BLUEBERRY_MUFFIN, null, 1, 2),
            new Sell(2, ModItems.CANDIED_SWEET_POTATO, null, 1, 2), new Sell(3, ModItems.YUXIANG_EGGPLANT, null, 2, 1),
            new Sell(4, ModItems.DANDAN_NOODLES, null, 3, 1), new Sell(4, ModItems.JAPCHAE, null, 4, 1),
            new Sell(1, ModItems.MINT_TEA, null, 1, 1), new Sell(2, ModItems.BANH_MI, null, 2, 1), new Sell(2, ModItems.MINT_CHOCOLATE_ICE_CREAM, null, 1, 1),
            new Sell(3, ModItems.CURRY_RICE, null, 3, 1), new Sell(3, ModItems.PESTO_PASTA, null, 2, 1), new Sell(3, ModItems.HONEY_MUSTARD_CHICKEN, null, 2, 1),
            new Sell(4, ModItems.KATSU_CURRY, null, 4, 1), new Sell(4, ModItems.CARBONARA, null, 3, 1), new Sell(4, ModItems.PHO, null, 3, 1), new Sell(4, ModItems.MARGHERITA_PIZZA, null, 3, 1),
            new Sell(1, ModItems.RED_BEAN_BUN, null, 1, 2), new Sell(1, ModItems.BUNGEOPPANG, null, 1, 3), new Sell(2, ModItems.ZUCCHINI_JEON, null, 1, 3), new Sell(2, ModItems.PATBINGSU, null, 1, 1),
            new Sell(3, ModItems.SPINACH_SOUP, null, 2, 1), new Sell(3, ModItems.PEA_SOUP, null, 2, 1), new Sell(3, ModItems.RED_BEAN_PORRIDGE, null, 2, 1), new Sell(4, ModItems.SPINACH_CURRY, null, 3, 1),
            new Sell(1, ModItems.OATMEAL_COOKIE, null, 1, 4), new Sell(2, ModItems.OATMEAL, null, 1, 1), new Sell(2, ModItems.BLT_SANDWICH, null, 2, 1), new Sell(2, ModItems.CAESAR_SALAD, null, 2, 1),
            new Sell(2, ModItems.PINEAPPLE_JUICE, null, 1, 1), new Sell(3, ModItems.PORK_SSAM, null, 2, 2), new Sell(3, ModItems.BROCCOLI_CHEESE_SOUP, null, 2, 1), new Sell(3, ModItems.RASPBERRY_TART, null, 2, 2),
            new Sell(4, ModItems.STUFFED_BELL_PEPPER, null, 3, 1), new Sell(4, ModItems.PINEAPPLE_FRIED_RICE, null, 3, 1), new Sell(4, ModItems.HAWAIIAN_PIZZA, null, 4, 1),
            new Sell(1, ModItems.RYE_BREAD, null, 1, 2), new Sell(2, ModItems.BACON_WRAPPED_ASPARAGUS, null, 1, 3), new Sell(2, ModItems.BLACKBERRY_COBBLER, null, 2, 2),
            new Sell(3, ModItems.MINESTRONE, null, 2, 1), new Sell(3, ModItems.CAULIFLOWER_GRATIN, null, 2, 1), new Sell(3, ModItems.PASTRAMI_SANDWICH, null, 3, 1), new Sell(4, ModItems.POT_AU_FEU, null, 4, 1),
            new Sell(1, ModItems.LAVENDER_TEA, null, 1, 1), new Sell(2, ModItems.GREEK_SALAD, null, 2, 1), new Sell(2, ModItems.LAVENDER_SHORTBREAD, null, 1, 4),
            new Sell(3, ModItems.CREAM_OF_MUSHROOM_SOUP, null, 2, 1), new Sell(3, ModItems.AGLIO_E_OLIO, null, 2, 1), new Sell(4, ModItems.ROSEMARY_LAMB_CHOPS, null, 3, 2), new Sell(4, ModItems.PAELLA, null, 4, 1),
            new Sell(2, ModItems.DRIED_PERSIMMON, null, 1, 3), new Sell(2, ModItems.POMEGRANATE_JUICE, null, 1, 1), new Sell(3, ModItems.CEVICHE, null, 2, 1),
            new Sell(4, ModItems.PAD_THAI, null, 3, 1), new Sell(4, ModItems.POMEGRANATE_CHICKEN, null, 4, 1),
            new Sell(1, ModItems.LOTUS_ROOT_CHIPS, null, 1, 4), new Sell(2, ModItems.CRANBERRY_JUICE, null, 1, 1), new Sell(2, ModItems.CRANBERRY_SCONE, null, 1, 2),
            new Sell(3, ModItems.BRAISED_LOTUS_ROOT, null, 2, 1), new Sell(4, ModItems.CRANBERRY_CHICKEN, null, 4, 1),
            new Sell(1, ModItems.ROASTED_CHESTNUTS, null, 1, 4), new Sell(1, ModItems.ALMOND_COOKIE, null, 1, 4), new Sell(2, ModItems.MANGO_JUICE, null, 1, 1), new Sell(2, ModItems.WALNUT_PASTRY, null, 1, 3),
            new Sell(2, ModItems.CHESTNUT_RICE, null, 2, 1), new Sell(3, ModItems.MANGO_STICKY_RICE, null, 2, 1),
            new Sell(1, ModItems.ROASTED_SUNFLOWER_SEEDS, null, 1, 6), new Sell(1, ModItems.BANANA_BREAD, null, 1, 2), new Sell(2, ModItems.BANANA_MILK, null, 1, 1),
            new Sell(2, ModItems.MELON_BREAD, null, 1, 2), new Sell(3, ModItems.BAMBOO_SHOOT_RICE, null, 2, 1), new Sell(4, ModItems.GREEN_CURRY, null, 4, 1),
            new Sell(1, ModItems.HOTTEOK, null, 1, 2), new Sell(2, ModItems.CINNAMON_ROLL, null, 1, 2), new Sell(2, ModItems.FRENCH_TOAST, null, 1, 2),
            new Sell(2, ModItems.VANILLA_ICE_CREAM, null, 1, 1), new Sell(2, ModItems.VANILLA_MILKSHAKE, null, 1, 1), new Sell(3, ModItems.SUJEONGGWA, null, 1, 1),
            new Sell(2, ModItems.GREEN_PLUM_SYRUP, null, 1, 1),
            new Sell(1, ModItems.BARLEY_CAKE, null, 1, 2), new Sell(2, ModItems.INJEOLMI, null, 1, 2), new Sell(2, ModItems.YUBUCHOBAP, null, 1, 2),
            new Sell(2, ModItems.FRUIT_YOGURT, null, 1, 1), new Sell(3, ModItems.KONGGUKSU, null, 2, 1), new Sell(3, ModItems.YANGNYEOM_CHICKEN, null, 3, 1),
            new Sell(3, ModItems.CHEESEBURGER, null, 3, 1), new Sell(4, ModItems.BARBECUE_RIBS, null, 3, 1),
            new Sell(3, ModItems.DONER_KEBAB, null, 2, 1), new Sell(4, ModItems.ROTISSERIE_CHICKEN, null, 4, 1),
            new Sell(2, ModItems.DONUT, null, 1, 2), new Sell(2, ModItems.FRENCH_FRIES, null, 1, 2),
            new Sell(2, ModItems.ONIGIRI, null, 1, 3), new Sell(2, ModItems.BARLEY_RICE, null, 1, 1),
            new Sell(2, ModItems.KIMBAP, null, 1, 2),
            new Sell(3, ModItems.CHEESE_PIZZA, null, 3, 1), new Sell(3, ModItems.FRIED_CHICKEN, null, 2, 1),
            new Sell(3, ModItems.UDON, null, 2, 1), new Sell(3, ModItems.TONKATSU, null, 2, 1), new Sell(3, ModItems.TEMPURA, null, 3, 2),
            new Sell(3, ModItems.FRIED_FISH, null, 3, 2), new Sell(3, ModItems.BEER_CHEESE_SOUP, null, 2, 1),
            new Sell(3, ModItems.PAJEON, null, 3, 2), new Sell(4, ModItems.CHEONGJU_COD, null, 4, 1),
            new Sell(4, ModItems.BULGOGI, null, 4, 1), new Sell(4, ModItems.CHERRY_PIE, null, 5, 1),
            new Sell(4, ModItems.RAMEN, null, 3, 1), new Sell(4, ModItems.KATSUDON, null, 4, 1), new Sell(4, ModItems.BEEF_BARLEY_SOUP, null, 3, 1),
            new Sell(4, ModItems.DARK_BEER_BEEF_STEW, null, 4, 1), new Sell(4, ModItems.CIDER_BRAISED_PORK, null, 4, 1),
            new Sell(3, ModItems.YANGZHOU_FRIED_RICE, null, 2, 1), new Sell(3, ModItems.SOBA, null, 2, 1), new Sell(3, ModItems.POTATO_GRATIN, null, 2, 1),
            new Sell(4, ModItems.JAJANGMYEON, null, 3, 1), new Sell(4, ModItems.OYAKODON, null, 4, 1), new Sell(4, ModItems.LASAGNA, null, 4, 1),
            new Sell(3, ModItems.MAPO_TOFU, null, 2, 1), new Sell(4, ModItems.SWEET_AND_SOUR_PORK, null, 4, 1),
            new Sell(4, ModItems.MALATANG, null, 3, 1),
            new Sell(4, ModItems.PEAR_WINE_CHICKEN, null, 4, 1), new Sell(4, ModItems.PEACH_WINE_SALMON, null, 4, 1),
            new Sell(4, ModItems.MEAD_RABBIT, null, 4, 1), new Sell(4, ModItems.BERRY_WINE_LAMB, null, 4, 1),
            new Sell(5, ModItems.CHEESE_PLATTER_BLOCK, null, 16, 1), new Sell(5, ModItems.WINE_BRAISED_BEEF_BLOCK, null, 16, 1),
            new Sell(5, ModItems.ROAST_PIG_BLOCK, null, 20, 1));

    /** 사막 요리사만 하는 거래 (설계 문서 12.8): 말린 과일과 무화과 잼을 사들이고, 알로에 주스에서 시작해 사막 과일 샐러드까지 판다. */
    public static final List<Buy> DESERT_CHEF_BUYS = List.of(
            new Buy(1, ModItems.DRIED_DATE, 10), new Buy(2, ModItems.DRIED_FIG, 10), new Buy(3, ModItems.FIG_JAM, 4));

    public static final List<Sell> DESERT_CHEF_SELLS = List.of(
            new Sell(1, ModItems.ALOE_JUICE, null, 1, 1), new Sell(2, ModItems.DRAGON_FRUIT_SMOOTHIE, null, 1, 1),
            new Sell(3, ModItems.FIG_TART, null, 1, 2), new Sell(4, ModItems.DESERT_FRUIT_SALAD, null, 2, 1));

    /** 바닐라 농부 값: 사들이기 16회, 파는 것 12회. 주민 경험치는 단계마다 바닐라 값(2, 10, 20, 30, 30)을 따른다. */
    private static final int BUY_USES = 16;
    private static final int SELL_USES = 12;
    private static final int[] XP = {0, 2, 10, 20, 30, 30};

    private ModVillagerTrades() {
    }

    @SubscribeEvent
    public static void addVillagerTrades(VillagerTradesEvent event) {
        var trades = event.getTrades();
        if (event.getType() == ModVillagers.VINTNER.get()) {
            add(trades, VINTNER_BUYS, VINTNER_SELLS);
            return;
        }
        if (event.getType() == ModVillagers.CHEF.get()) {
            add(trades, CHEF_BUYS, CHEF_SELLS);
            add(trades, DESERT_CHEF_BUYS, DESERT_CHEF_SELLS, true);
            return;
        }
        if (event.getType() != VillagerProfession.FARMER) {
            return;
        }
        add(trades, FARMER_BUYS, FARMER_SELLS);
        add(trades, DESERT_FARMER_BUYS, DESERT_FARMER_SELLS, true);
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            trades.get(map.level()).add(new VillagerTrades.TreasureMapForEmeralds(map.emeralds(), map.tag(),
                    map.translationKey(), map.decoration(), ModStructureMaps.MAX_USES, ModStructureMaps.VILLAGER_XP));
        }
    }

    private static void add(it.unimi.dsi.fastutil.ints.Int2ObjectMap<List<VillagerTrades.ItemListing>> trades, List<Buy> buys,
                            List<Sell> sells) {
        add(trades, buys, sells, false);
    }

    private static void add(it.unimi.dsi.fastutil.ints.Int2ObjectMap<List<VillagerTrades.ItemListing>> trades, List<Buy> buys,
                            List<Sell> sells, boolean desertOnly) {
        for (Buy buy : buys) {
            VillagerTrades.ItemListing listing = new VillagerTrades.EmeraldForItems(buy.item().get(), buy.count(), BUY_USES, XP[buy.level()]);
            trades.get(buy.level()).add(desertOnly ? desertOnly(listing) : listing);
        }
        for (Sell sell : sells) {
            VillagerTrades.ItemListing listing = new VillagerTrades.ItemsForEmeralds(sell.stack(), sell.emeralds(), sell.count(), SELL_USES,
                    XP[sell.level()] / 2, 0.05F);
            trades.get(sell.level()).add(desertOnly ? desertOnly(listing) : listing);
        }
    }

    /**
     * 사막 주민에게만 거래를 내놓는다. 다른 주민에게는 거래가 없어(null) 바닐라가 그 후보를 건너뛰고 다른 후보를 뽑으므로,
     * 다른 농부의 거래 수는 줄지 않는다.
     */
    static VillagerTrades.ItemListing desertOnly(VillagerTrades.ItemListing listing) {
        return (trader, random) -> trader instanceof net.minecraft.world.entity.npc.VillagerDataHolder holder
                && holder.getVillagerData().getType() == net.minecraft.world.entity.npc.VillagerType.DESERT
                ? listing.getOffer(trader, random) : null;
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
