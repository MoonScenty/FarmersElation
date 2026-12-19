package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 데이터 생성용 작물 묶음: 작물 블록, 수확물, 씨앗, 야생 작물.
 *
 * @param name 태그 이름에 쓰는 작물 이름 (예: c:crops/garlic)
 */
record CropSet(String name, Supplier<? extends Block> crop, Supplier<? extends Item> product,
               Supplier<? extends Item> seed, Supplier<? extends Block> wild) {

    static final List<CropSet> OVERWORLD = List.of(
            new CropSet("garlic", ModBlocks.GARLIC_CROP, ModItems.GARLIC, ModItems.GARLIC_CLOVE, ModBlocks.WILD_GARLIC),
            new CropSet("chili_pepper", ModBlocks.CHILI_PEPPER_CROP, ModItems.CHILI_PEPPER, ModItems.CHILI_PEPPER_SEEDS, ModBlocks.WILD_CHILI_PEPPER),
            new CropSet("corn", ModBlocks.CORN_CROP, ModItems.CORN, ModItems.CORN_KERNELS, ModBlocks.WILD_CORN),
            new CropSet("barley", ModBlocks.BARLEY_CROP, ModItems.BARLEY, ModItems.BARLEY_SEEDS, ModBlocks.WILD_BARLEY),
            new CropSet("soybean", ModBlocks.SOYBEAN_CROP, ModItems.SOYBEAN, ModItems.SOYBEAN, ModBlocks.WILD_SOYBEAN),
            new CropSet("strawberry", ModBlocks.STRAWBERRY_CROP, ModItems.STRAWBERRY, ModItems.STRAWBERRY_SEEDS, ModBlocks.WILD_STRAWBERRY),
            new CropSet("napa_cabbage", ModBlocks.NAPA_CABBAGE_CROP, ModItems.NAPA_CABBAGE, ModItems.NAPA_CABBAGE_SEEDS, ModBlocks.WILD_NAPA_CABBAGE),
            new CropSet("radish", ModBlocks.RADISH_CROP, ModItems.RADISH, ModItems.RADISH_SEEDS, ModBlocks.WILD_RADISH),
            new CropSet("green_onion", ModBlocks.GREEN_ONION_CROP, ModItems.GREEN_ONION, ModItems.GREEN_ONION_SEEDS, ModBlocks.WILD_GREEN_ONION),
            new CropSet("ginger", ModBlocks.GINGER_CROP, ModItems.GINGER, ModItems.GINGER, ModBlocks.WILD_GINGER),
            new CropSet("cucumber", ModBlocks.CUCUMBER_CROP, ModItems.CUCUMBER, ModItems.CUCUMBER_SEEDS, ModBlocks.WILD_CUCUMBER),
            new CropSet("hops", ModBlocks.HOPS_CROP, ModItems.HOPS, ModItems.HOP_SEEDS, ModBlocks.WILD_HOPS),
            new CropSet("tea", ModBlocks.TEA_CROP, ModItems.TEA_LEAVES, ModItems.TEA_SEEDS, ModBlocks.WILD_TEA),
            new CropSet("coffee", ModBlocks.COFFEE_CROP, ModItems.COFFEE_CHERRIES, ModItems.GREEN_COFFEE_BEANS, ModBlocks.WILD_COFFEE),
            new CropSet("sweet_potato", ModBlocks.SWEET_POTATO_CROP, ModItems.SWEET_POTATO, ModItems.SWEET_POTATO, ModBlocks.WILD_SWEET_POTATO),
            new CropSet("eggplant", ModBlocks.EGGPLANT_CROP, ModItems.EGGPLANT, ModItems.EGGPLANT_SEEDS, ModBlocks.WILD_EGGPLANT),
            new CropSet("peanut", ModBlocks.PEANUT_CROP, ModItems.PEANUT, ModItems.PEANUT, ModBlocks.WILD_PEANUT),
            new CropSet("sesame", ModBlocks.SESAME_CROP, ModItems.SESAME, ModItems.SESAME, ModBlocks.WILD_SESAME),
            new CropSet("blueberry", ModBlocks.BLUEBERRY_CROP, ModItems.BLUEBERRY, ModItems.BLUEBERRY, ModBlocks.WILD_BLUEBERRY),
            new CropSet("peppercorn", ModBlocks.PEPPERCORN_CROP, ModItems.PEPPERCORN, ModItems.PEPPERCORN, ModBlocks.WILD_PEPPERCORN),
            new CropSet("mustard_seed", ModBlocks.MUSTARD_SEED_CROP, ModItems.MUSTARD_SEED, ModItems.MUSTARD_SEED, ModBlocks.WILD_MUSTARD_SEED),
            new CropSet("basil", ModBlocks.BASIL_CROP, ModItems.BASIL, ModItems.BASIL_SEEDS, ModBlocks.WILD_BASIL),
            new CropSet("mint", ModBlocks.MINT_CROP, ModItems.MINT, ModItems.MINT, ModBlocks.WILD_MINT),
            new CropSet("cilantro", ModBlocks.CILANTRO_CROP, ModItems.CILANTRO, ModItems.CILANTRO_SEEDS, ModBlocks.WILD_CILANTRO),
            new CropSet("spinach", ModBlocks.SPINACH_CROP, ModItems.SPINACH, ModItems.SPINACH_SEEDS, ModBlocks.WILD_SPINACH),
            new CropSet("zucchini", ModBlocks.ZUCCHINI_CROP, ModItems.ZUCCHINI, ModItems.ZUCCHINI_SEEDS, ModBlocks.WILD_ZUCCHINI),
            new CropSet("red_bean", ModBlocks.RED_BEAN_CROP, ModItems.RED_BEAN, ModItems.RED_BEAN, ModBlocks.WILD_RED_BEAN),
            new CropSet("peas", ModBlocks.PEAS_CROP, ModItems.PEAS, ModItems.PEAS, ModBlocks.WILD_PEAS),
            new CropSet("lettuce", ModBlocks.LETTUCE_CROP, ModItems.LETTUCE, ModItems.LETTUCE_SEEDS, ModBlocks.WILD_LETTUCE),
            new CropSet("bell_pepper", ModBlocks.BELL_PEPPER_CROP, ModItems.BELL_PEPPER, ModItems.BELL_PEPPER_SEEDS, ModBlocks.WILD_BELL_PEPPER),
            new CropSet("broccoli", ModBlocks.BROCCOLI_CROP, ModItems.BROCCOLI, ModItems.BROCCOLI_SEEDS, ModBlocks.WILD_BROCCOLI),
            new CropSet("oats", ModBlocks.OATS_CROP, ModItems.OATS, ModItems.OATS, ModBlocks.WILD_OATS),
            new CropSet("pineapple", ModBlocks.PINEAPPLE_CROP, ModItems.PINEAPPLE, ModItems.PINEAPPLE, ModBlocks.WILD_PINEAPPLE),
            new CropSet("raspberry", ModBlocks.RASPBERRY_CROP, ModItems.RASPBERRY, ModItems.RASPBERRY, ModBlocks.WILD_RASPBERRY),
            new CropSet("turnip", ModBlocks.TURNIP_CROP, ModItems.TURNIP, ModItems.TURNIP_SEEDS, ModBlocks.WILD_TURNIP),
            new CropSet("cauliflower", ModBlocks.CAULIFLOWER_CROP, ModItems.CAULIFLOWER, ModItems.CAULIFLOWER_SEEDS, ModBlocks.WILD_CAULIFLOWER),
            new CropSet("asparagus", ModBlocks.ASPARAGUS_CROP, ModItems.ASPARAGUS, ModItems.ASPARAGUS_SEEDS, ModBlocks.WILD_ASPARAGUS),
            new CropSet("celery", ModBlocks.CELERY_CROP, ModItems.CELERY, ModItems.CELERY_SEEDS, ModBlocks.WILD_CELERY),
            new CropSet("rye", ModBlocks.RYE_CROP, ModItems.RYE, ModItems.RYE, ModBlocks.WILD_RYE),
            new CropSet("blackberry", ModBlocks.BLACKBERRY_CROP, ModItems.BLACKBERRY, ModItems.BLACKBERRY, ModBlocks.WILD_BLACKBERRY),
            new CropSet("rosemary", ModBlocks.ROSEMARY_CROP, ModItems.ROSEMARY, ModItems.ROSEMARY, ModBlocks.WILD_ROSEMARY),
            new CropSet("thyme", ModBlocks.THYME_CROP, ModItems.THYME, ModItems.THYME_SEEDS, ModBlocks.WILD_THYME),
            new CropSet("parsley", ModBlocks.PARSLEY_CROP, ModItems.PARSLEY, ModItems.PARSLEY_SEEDS, ModBlocks.WILD_PARSLEY),
            new CropSet("oregano", ModBlocks.OREGANO_CROP, ModItems.OREGANO, ModItems.OREGANO_SEEDS, ModBlocks.WILD_OREGANO),
            new CropSet("saffron", ModBlocks.SAFFRON_CROP, ModItems.SAFFRON, ModItems.SAFFRON_BULB, ModBlocks.WILD_SAFFRON),
            new CropSet("lavender", ModBlocks.LAVENDER_CROP, ModItems.LAVENDER, ModItems.LAVENDER, ModBlocks.WILD_LAVENDER),
            new CropSet("kiwi", ModBlocks.KIWI_CROP, ModItems.KIWI, ModItems.KIWI_SEEDS, ModBlocks.WILD_KIWI),
            new CropSet("bamboo_shoot", ModBlocks.BAMBOO_SHOOT_CROP, ModItems.BAMBOO_SHOOT, ModItems.BAMBOO_SHOOT, ModBlocks.WILD_BAMBOO_SHOOT),
            new CropSet("sunflower_seeds", ModBlocks.SUNFLOWER_SEEDS_CROP, ModItems.SUNFLOWER_SEEDS, ModItems.SUNFLOWER_SEEDS, ModBlocks.WILD_SUNFLOWER_SEEDS)
    );

    /**
     * 네더 작물: 화산 토양에 심는다. 야생 작물은 네더 황무지(화염고추·재밀·황금뿌리)와 현무암 삼각주(마그마 토마토·잿빛 감자)에 난다.
     * 잿빛 감자·황금뿌리는 수확물을 그대로 심는다.
     */
    static final List<CropSet> NETHER = List.of(
            new CropSet("flame_pepper", ModBlocks.FLAME_PEPPER_CROP, ModItems.FLAME_PEPPER, ModItems.FLAME_PEPPER_SEEDS, ModBlocks.WILD_FLAME_PEPPER),
            new CropSet("magma_tomato", ModBlocks.MAGMA_TOMATO_CROP, ModItems.MAGMA_TOMATO, ModItems.MAGMA_TOMATO_SEEDS, ModBlocks.WILD_MAGMA_TOMATO),
            new CropSet("ash_potato", ModBlocks.ASH_POTATO_CROP, ModItems.ASH_POTATO, ModItems.ASH_POTATO, ModBlocks.WILD_ASH_POTATO),
            new CropSet("ash_wheat", ModBlocks.ASH_WHEAT_CROP, ModItems.ASH_WHEAT, ModItems.ASH_WHEAT_SEEDS, ModBlocks.WILD_ASH_WHEAT),
            new CropSet("golden_root", ModBlocks.GOLDEN_ROOT_CROP, ModItems.GOLDEN_ROOT, ModItems.GOLDEN_ROOT, ModBlocks.WILD_GOLDEN_ROOT)
    );

    /** 진홍빛 숲 작물: 진홍빛 경작지에 심는다. 야생 작물은 진홍빛 숲에 난다. 핏빛 양파는 수확물을 그대로 심는다. */
    static final List<CropSet> CRIMSON_FOREST = List.of(
            new CropSet("crimson_apple", ModBlocks.CRIMSON_APPLE_CROP, ModItems.CRIMSON_APPLE, ModItems.CRIMSON_APPLE_SEEDS, ModBlocks.WILD_CRIMSON_APPLE),
            new CropSet("blood_onion", ModBlocks.BLOOD_ONION_CROP, ModItems.BLOOD_ONION, ModItems.BLOOD_ONION, ModBlocks.WILD_BLOOD_ONION)
    );

    /** 뒤틀린 숲 작물: 뒤틀린 경작지에 심는다. 야생 작물은 뒤틀린 숲에 난다. */
    static final List<CropSet> WARPED_FOREST = List.of(
            new CropSet("warped_cucumber", ModBlocks.WARPED_CUCUMBER_CROP, ModItems.WARPED_CUCUMBER, ModItems.WARPED_CUCUMBER_SEEDS, ModBlocks.WILD_WARPED_CUCUMBER),
            new CropSet("warped_cabbage", ModBlocks.WARPED_CABBAGE_CROP, ModItems.WARPED_CABBAGE, ModItems.WARPED_CABBAGE_SEEDS, ModBlocks.WILD_WARPED_CABBAGE),
            new CropSet("blue_flame_pepper", ModBlocks.BLUE_FLAME_PEPPER_CROP, ModItems.BLUE_FLAME_PEPPER, ModItems.BLUE_FLAME_PEPPER_SEEDS, ModBlocks.WILD_BLUE_FLAME_PEPPER)
    );

    /** 화산 토양 작물 3차 묶음: 불꽃옥수수(2칸), 지옥대추·잿빛 버섯(그대로 심는다). 줄기 작물(지옥호박·용암멜론)은 따로 다룬다. */
    static final List<CropSet> NETHER_LATE = List.of(
            new CropSet("blaze_corn", ModBlocks.BLAZE_CORN_CROP, ModItems.BLAZE_CORN, ModItems.BLAZE_CORN_KERNELS, ModBlocks.WILD_BLAZE_CORN),
            new CropSet("infernal_date", ModBlocks.INFERNAL_DATE_CROP, ModItems.INFERNAL_DATE, ModItems.INFERNAL_DATE, ModBlocks.WILD_INFERNAL_DATE),
            new CropSet("ash_mushroom", ModBlocks.ASH_MUSHROOM_CROP, ModItems.ASH_MUSHROOM, ModItems.ASH_MUSHROOM, ModBlocks.WILD_ASH_MUSHROOM)
    );

    /** 영혼 작물: 비옥한 영혼 흙에 심는다. 셋 다 수확물을 그대로 심는다. 야생 작물은 영혼 모래 골짜기에 난다. */
    static final List<CropSet> SOUL = List.of(
            new CropSet("soul_carrot", ModBlocks.SOUL_CARROT_CROP, ModItems.SOUL_CARROT, ModItems.SOUL_CARROT, ModBlocks.WILD_SOUL_CARROT),
            new CropSet("soul_berry", ModBlocks.SOUL_BERRY_CROP, ModItems.SOUL_BERRY, ModItems.SOUL_BERRY, ModBlocks.WILD_SOUL_BERRY),
            new CropSet("ghost_mushroom", ModBlocks.GHOST_MUSHROOM_CROP, ModItems.GHOST_MUSHROOM, ModItems.GHOST_MUSHROOM, ModBlocks.WILD_GHOST_MUSHROOM)
    );

    /**
     * 엔드 작물: 엔드 토양에 심는다. 야생 작물은 엔드 바깥 섬에 난다.
     * 공허감자·달빛당근·공허쌀·베리 둘·버섯 둘·별꽃허브는 수확물을 그대로 심는다.
     */
    static final List<CropSet> END = List.of(
            new CropSet("void_potato", ModBlocks.VOID_POTATO_CROP, ModItems.VOID_POTATO, ModItems.VOID_POTATO, ModBlocks.WILD_VOID_POTATO),
            new CropSet("chorus_tomato", ModBlocks.CHORUS_TOMATO_CROP, ModItems.CHORUS_TOMATO, ModItems.CHORUS_TOMATO_SEEDS, ModBlocks.WILD_CHORUS_TOMATO),
            new CropSet("moonlight_carrot", ModBlocks.MOONLIGHT_CARROT_CROP, ModItems.MOONLIGHT_CARROT, ModItems.MOONLIGHT_CARROT, ModBlocks.WILD_MOONLIGHT_CARROT),
            new CropSet("starlight_wheat", ModBlocks.STARLIGHT_WHEAT_CROP, ModItems.STARLIGHT_WHEAT, ModItems.STARLIGHT_WHEAT_SEEDS, ModBlocks.WILD_STARLIGHT_WHEAT),
            new CropSet("void_rice", ModBlocks.VOID_RICE_CROP, ModItems.VOID_RICE, ModItems.VOID_RICE, ModBlocks.WILD_VOID_RICE),
            new CropSet("ender_pepper", ModBlocks.ENDER_PEPPER_CROP, ModItems.ENDER_PEPPER, ModItems.ENDER_PEPPER_SEEDS, ModBlocks.WILD_ENDER_PEPPER),
            new CropSet("moonlight_berry", ModBlocks.MOONLIGHT_BERRY_CROP, ModItems.MOONLIGHT_BERRY, ModItems.MOONLIGHT_BERRY, ModBlocks.WILD_MOONLIGHT_BERRY),
            new CropSet("void_berry", ModBlocks.VOID_BERRY_CROP, ModItems.VOID_BERRY, ModItems.VOID_BERRY, ModBlocks.WILD_VOID_BERRY),
            new CropSet("starlight_strawberry", ModBlocks.STARLIGHT_STRAWBERRY_CROP, ModItems.STARLIGHT_STRAWBERRY,
                    ModItems.STARLIGHT_STRAWBERRY_SEEDS, ModBlocks.WILD_STARLIGHT_STRAWBERRY),
            new CropSet("void_mushroom", ModBlocks.VOID_MUSHROOM_CROP, ModItems.VOID_MUSHROOM, ModItems.VOID_MUSHROOM, ModBlocks.WILD_VOID_MUSHROOM),
            new CropSet("galaxy_mushroom", ModBlocks.GALAXY_MUSHROOM_CROP, ModItems.GALAXY_MUSHROOM, ModItems.GALAXY_MUSHROOM, ModBlocks.WILD_GALAXY_MUSHROOM),
            new CropSet("starflower_herb", ModBlocks.STARFLOWER_HERB_CROP, ModItems.STARFLOWER_HERB, ModItems.STARFLOWER_HERB, ModBlocks.WILD_STARFLOWER_HERB)
    );

    /**
     * 엔드 경작지 작물 (엔드 작물 3차): 수정연근은 별빛 경작지, 드래곤베리는 공허 경작지에 심는다. 둘 다 그대로 심는다.
     * 줄기 작물(중력호박·별빛멜론)은 따로 다룬다.
     */
    static final List<CropSet> END_FARMLAND = List.of(
            new CropSet("crystal_lotus_root", ModBlocks.CRYSTAL_LOTUS_ROOT_CROP, ModItems.CRYSTAL_LOTUS_ROOT, ModItems.CRYSTAL_LOTUS_ROOT,
                    ModBlocks.WILD_CRYSTAL_LOTUS_ROOT),
            new CropSet("dragon_berry", ModBlocks.DRAGON_BERRY_CROP, ModItems.DRAGON_BERRY, ModItems.DRAGON_BERRY, ModBlocks.WILD_DRAGON_BERRY)
    );

    /** 사막 작물: 모래에 바로 심는다. 알로에는 잎을 그대로 심는다. 야생 작물은 사막(알로에는 악지도) 모래 위에 난다. */
    static final List<CropSet> DESERT = List.of(
            new CropSet("date", ModBlocks.DATE_CROP, ModItems.DATE, ModItems.DATE_PIT, ModBlocks.WILD_DATE),
            new CropSet("dragon_fruit", ModBlocks.DRAGON_FRUIT_CROP, ModItems.DRAGON_FRUIT, ModItems.DRAGON_FRUIT_SEEDS, ModBlocks.WILD_DRAGON_FRUIT),
            new CropSet("fig", ModBlocks.FIG_CROP, ModItems.FIG, ModItems.FIG_SEEDS, ModBlocks.WILD_FIG),
            new CropSet("aloe", ModBlocks.ALOE_CROP, ModItems.ALOE, ModItems.ALOE, ModBlocks.WILD_ALOE)
    );

    /** 물가 작물: 연근은 얕은 물속에, 크랜베리는 젖은 흙에 심는다. 둘 다 거둔 것을 그대로 심는다. 경작지가 아니라 주민은 심지 못한다. */
    static final List<CropSet> WETLAND = List.of(
            new CropSet("lotus_root", ModBlocks.LOTUS_ROOT_CROP, ModItems.LOTUS_ROOT, ModItems.LOTUS_ROOT, ModBlocks.WILD_LOTUS_ROOT),
            new CropSet("cranberry", ModBlocks.CRANBERRY_CROP, ModItems.CRANBERRY, ModItems.CRANBERRY, ModBlocks.WILD_CRANBERRY)
    );

    static final List<CropSet> ALL = java.util.stream.Stream.of(OVERWORLD, WETLAND, DESERT, NETHER, NETHER_LATE, CRIMSON_FOREST, WARPED_FOREST, SOUL, END,
            END_FARMLAND).flatMap(List::stream).toList();

    /** 수확물을 그대로 심는 작물인지 (대두, 생강, 잿빛 감자, 황금뿌리, 공허감자). */
    boolean seedIsProduct() {
        return seed.get() == product.get();
    }
}
