package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * 농산물 상자·곡물 자루 하나: 블록과 그 안에 든 농산물. 공용 태그 이름(c:storage_blocks/&lt;농산물&gt;)에 쓰는 이름.
 *
 * @param crate 상자(나무 상자)면 true, 자루면 false
 */
record StorageBlockSet(String produceName, Supplier<? extends Block> block, Supplier<? extends Item> produce, boolean crate) {
    static final List<StorageBlockSet> ALL = List.of(
            new StorageBlockSet("garlic", ModBlocks.GARLIC_CRATE, ModItems.GARLIC, true),
            new StorageBlockSet("chili_pepper", ModBlocks.CHILI_PEPPER_CRATE, ModItems.CHILI_PEPPER, true),
            new StorageBlockSet("corn", ModBlocks.CORN_CRATE, ModItems.CORN, true),
            new StorageBlockSet("strawberry", ModBlocks.STRAWBERRY_CRATE, ModItems.STRAWBERRY, true),
            new StorageBlockSet("orange", ModBlocks.ORANGE_CRATE, ModItems.ORANGE, true),
            new StorageBlockSet("olive", ModBlocks.OLIVE_CRATE, ModItems.OLIVE, true),
            new StorageBlockSet("flame_pepper", ModBlocks.FLAME_PEPPER_CRATE, ModItems.FLAME_PEPPER, true),
            new StorageBlockSet("void_potato", ModBlocks.VOID_POTATO_CRATE, ModItems.VOID_POTATO, true),
            new StorageBlockSet("lemon", ModBlocks.LEMON_CRATE, ModItems.LEMON, true),
            new StorageBlockSet("peach", ModBlocks.PEACH_CRATE, ModItems.PEACH, true),
            new StorageBlockSet("pear", ModBlocks.PEAR_CRATE, ModItems.PEAR, true),
            new StorageBlockSet("cherry", ModBlocks.CHERRY_CRATE, ModItems.CHERRY, true),
            new StorageBlockSet("lime", ModBlocks.LIME_CRATE, ModItems.LIME, true),
            new StorageBlockSet("plum", ModBlocks.PLUM_CRATE, ModItems.PLUM, true),
            new StorageBlockSet("persimmon", ModBlocks.PERSIMMON_CRATE, ModItems.PERSIMMON, true),
            new StorageBlockSet("pomegranate", ModBlocks.POMEGRANATE_CRATE, ModItems.POMEGRANATE, true),
            new StorageBlockSet("mango", ModBlocks.MANGO_CRATE, ModItems.MANGO, true),
            new StorageBlockSet("almond", ModBlocks.ALMOND_CRATE, ModItems.ALMOND, true),
            new StorageBlockSet("walnut", ModBlocks.WALNUT_CRATE, ModItems.WALNUT, true),
            new StorageBlockSet("chestnut", ModBlocks.CHESTNUT_CRATE, ModItems.CHESTNUT, true),
            new StorageBlockSet("banana", ModBlocks.BANANA_CRATE, ModItems.BANANA, true),
            new StorageBlockSet("coconut", ModBlocks.COCONUT_CRATE, ModItems.COCONUT, true),
            new StorageBlockSet("green_plum", ModBlocks.GREEN_PLUM_CRATE, ModItems.GREEN_PLUM, true),
            new StorageBlockSet("cinnamon", ModBlocks.CINNAMON_CRATE, ModItems.CINNAMON, true),
            new StorageBlockSet("vanilla_bean", ModBlocks.VANILLA_BEAN_CRATE, ModItems.VANILLA_BEAN, true),
            new StorageBlockSet("kiwi", ModBlocks.KIWI_CRATE, ModItems.KIWI, true),
            new StorageBlockSet("bamboo_shoot", ModBlocks.BAMBOO_SHOOT_CRATE, ModItems.BAMBOO_SHOOT, true),
            new StorageBlockSet("sunflower_seeds", ModBlocks.SUNFLOWER_SEEDS_BAG, ModItems.SUNFLOWER_SEEDS, false),
            new StorageBlockSet("napa_cabbage", ModBlocks.NAPA_CABBAGE_CRATE, ModItems.NAPA_CABBAGE, true),
            new StorageBlockSet("radish", ModBlocks.RADISH_CRATE, ModItems.RADISH, true),
            new StorageBlockSet("green_onion", ModBlocks.GREEN_ONION_CRATE, ModItems.GREEN_ONION, true),
            new StorageBlockSet("ginger", ModBlocks.GINGER_CRATE, ModItems.GINGER, true),
            new StorageBlockSet("cucumber", ModBlocks.CUCUMBER_CRATE, ModItems.CUCUMBER, true),
            new StorageBlockSet("hops", ModBlocks.HOPS_CRATE, ModItems.HOPS, true),
            new StorageBlockSet("tea_leaves", ModBlocks.TEA_LEAVES_CRATE, ModItems.TEA_LEAVES, true),
            new StorageBlockSet("coffee_cherries", ModBlocks.COFFEE_CHERRIES_CRATE, ModItems.COFFEE_CHERRIES, true),
            new StorageBlockSet("sweet_potato", ModBlocks.SWEET_POTATO_CRATE, ModItems.SWEET_POTATO, true),
            new StorageBlockSet("eggplant", ModBlocks.EGGPLANT_CRATE, ModItems.EGGPLANT, true),
            new StorageBlockSet("peanut", ModBlocks.PEANUT_CRATE, ModItems.PEANUT, true),
            new StorageBlockSet("sesame", ModBlocks.SESAME_BAG, ModItems.SESAME, false),
            new StorageBlockSet("blueberry", ModBlocks.BLUEBERRY_CRATE, ModItems.BLUEBERRY, true),
            new StorageBlockSet("peppercorn", ModBlocks.PEPPERCORN_BAG, ModItems.PEPPERCORN, false),
            new StorageBlockSet("mustard_seed", ModBlocks.MUSTARD_SEED_BAG, ModItems.MUSTARD_SEED, false),
            new StorageBlockSet("basil", ModBlocks.BASIL_CRATE, ModItems.BASIL, true),
            new StorageBlockSet("mint", ModBlocks.MINT_CRATE, ModItems.MINT, true),
            new StorageBlockSet("cilantro", ModBlocks.CILANTRO_CRATE, ModItems.CILANTRO, true),
            new StorageBlockSet("spinach", ModBlocks.SPINACH_CRATE, ModItems.SPINACH, true),
            new StorageBlockSet("zucchini", ModBlocks.ZUCCHINI_CRATE, ModItems.ZUCCHINI, true),
            new StorageBlockSet("red_bean", ModBlocks.RED_BEAN_BAG, ModItems.RED_BEAN, false),
            new StorageBlockSet("peas", ModBlocks.PEAS_CRATE, ModItems.PEAS, true),
            new StorageBlockSet("lettuce", ModBlocks.LETTUCE_CRATE, ModItems.LETTUCE, true),
            new StorageBlockSet("bell_pepper", ModBlocks.BELL_PEPPER_CRATE, ModItems.BELL_PEPPER, true),
            new StorageBlockSet("broccoli", ModBlocks.BROCCOLI_CRATE, ModItems.BROCCOLI, true),
            new StorageBlockSet("oats", ModBlocks.OATS_BAG, ModItems.OATS, false),
            new StorageBlockSet("pineapple", ModBlocks.PINEAPPLE_CRATE, ModItems.PINEAPPLE, true),
            new StorageBlockSet("raspberry", ModBlocks.RASPBERRY_CRATE, ModItems.RASPBERRY, true),
            new StorageBlockSet("turnip", ModBlocks.TURNIP_CRATE, ModItems.TURNIP, true),
            new StorageBlockSet("cauliflower", ModBlocks.CAULIFLOWER_CRATE, ModItems.CAULIFLOWER, true),
            new StorageBlockSet("asparagus", ModBlocks.ASPARAGUS_CRATE, ModItems.ASPARAGUS, true),
            new StorageBlockSet("celery", ModBlocks.CELERY_CRATE, ModItems.CELERY, true),
            new StorageBlockSet("rye", ModBlocks.RYE_BAG, ModItems.RYE, false),
            new StorageBlockSet("blackberry", ModBlocks.BLACKBERRY_CRATE, ModItems.BLACKBERRY, true),
            new StorageBlockSet("rosemary", ModBlocks.ROSEMARY_CRATE, ModItems.ROSEMARY, true),
            new StorageBlockSet("thyme", ModBlocks.THYME_CRATE, ModItems.THYME, true),
            new StorageBlockSet("parsley", ModBlocks.PARSLEY_CRATE, ModItems.PARSLEY, true),
            new StorageBlockSet("oregano", ModBlocks.OREGANO_CRATE, ModItems.OREGANO, true),
            new StorageBlockSet("saffron", ModBlocks.SAFFRON_CRATE, ModItems.SAFFRON, true),
            new StorageBlockSet("lavender", ModBlocks.LAVENDER_CRATE, ModItems.LAVENDER, true),
            new StorageBlockSet("lotus_root", ModBlocks.LOTUS_ROOT_CRATE, ModItems.LOTUS_ROOT, true),
            new StorageBlockSet("cranberry", ModBlocks.CRANBERRY_CRATE, ModItems.CRANBERRY, true),
            new StorageBlockSet("date", ModBlocks.DATE_CRATE, ModItems.DATE, true),
            new StorageBlockSet("dragon_fruit", ModBlocks.DRAGON_FRUIT_CRATE, ModItems.DRAGON_FRUIT, true),
            new StorageBlockSet("fig", ModBlocks.FIG_CRATE, ModItems.FIG, true),
            new StorageBlockSet("aloe", ModBlocks.ALOE_CRATE, ModItems.ALOE, true),
            new StorageBlockSet("magma_tomato", ModBlocks.MAGMA_TOMATO_CRATE, ModItems.MAGMA_TOMATO, true),
            new StorageBlockSet("ash_potato", ModBlocks.ASH_POTATO_CRATE, ModItems.ASH_POTATO, true),
            new StorageBlockSet("golden_root", ModBlocks.GOLDEN_ROOT_CRATE, ModItems.GOLDEN_ROOT, true),
            new StorageBlockSet("crimson_apple", ModBlocks.CRIMSON_APPLE_CRATE, ModItems.CRIMSON_APPLE, true),
            new StorageBlockSet("blood_onion", ModBlocks.BLOOD_ONION_CRATE, ModItems.BLOOD_ONION, true),
            new StorageBlockSet("warped_cucumber", ModBlocks.WARPED_CUCUMBER_CRATE, ModItems.WARPED_CUCUMBER, true),
            new StorageBlockSet("warped_cabbage", ModBlocks.WARPED_CABBAGE_CRATE, ModItems.WARPED_CABBAGE, true),
            new StorageBlockSet("blue_flame_pepper", ModBlocks.BLUE_FLAME_PEPPER_CRATE, ModItems.BLUE_FLAME_PEPPER, true),
            new StorageBlockSet("blaze_corn", ModBlocks.BLAZE_CORN_CRATE, ModItems.BLAZE_CORN, true),
            new StorageBlockSet("infernal_date", ModBlocks.INFERNAL_DATE_CRATE, ModItems.INFERNAL_DATE, true),
            new StorageBlockSet("soul_carrot", ModBlocks.SOUL_CARROT_CRATE, ModItems.SOUL_CARROT, true),
            new StorageBlockSet("soul_berry", ModBlocks.SOUL_BERRY_CRATE, ModItems.SOUL_BERRY, true),
            new StorageBlockSet("chorus_tomato", ModBlocks.CHORUS_TOMATO_CRATE, ModItems.CHORUS_TOMATO, true),
            new StorageBlockSet("moonlight_carrot", ModBlocks.MOONLIGHT_CARROT_CRATE, ModItems.MOONLIGHT_CARROT, true),
            new StorageBlockSet("ender_pepper", ModBlocks.ENDER_PEPPER_CRATE, ModItems.ENDER_PEPPER, true),
            new StorageBlockSet("moonlight_berry", ModBlocks.MOONLIGHT_BERRY_CRATE, ModItems.MOONLIGHT_BERRY, true),
            new StorageBlockSet("void_berry", ModBlocks.VOID_BERRY_CRATE, ModItems.VOID_BERRY, true),
            new StorageBlockSet("starlight_strawberry", ModBlocks.STARLIGHT_STRAWBERRY_CRATE, ModItems.STARLIGHT_STRAWBERRY, true),
            new StorageBlockSet("crystal_lotus_root", ModBlocks.CRYSTAL_LOTUS_ROOT_CRATE, ModItems.CRYSTAL_LOTUS_ROOT, true),
            new StorageBlockSet("dragon_berry", ModBlocks.DRAGON_BERRY_CRATE, ModItems.DRAGON_BERRY, true),
            new StorageBlockSet("barley", ModBlocks.BARLEY_BAG, ModItems.BARLEY, false),
            new StorageBlockSet("void_rice", ModBlocks.VOID_RICE_BAG, ModItems.VOID_RICE, false));

    private ResourceLocation tagId() {
        return ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + produceName);
    }

    TagKey<Item> itemTag() {
        return TagKey.create(Registries.ITEM, tagId());
    }

    TagKey<Block> blockTag() {
        return TagKey.create(Registries.BLOCK, tagId());
    }
}
