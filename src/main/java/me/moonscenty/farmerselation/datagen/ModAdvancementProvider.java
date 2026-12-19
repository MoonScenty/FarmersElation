package me.moonscenty.farmerselation.datagen;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.advancement.WineGradePredicate;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModItemSubPredicates;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 이 모드의 발전과제 탭. 뿌리는 들어오자마자 받는다.
 * <ul>
 *   <li>탐험 (설계 문서 12.3): 구조물 열 곳은 처음 들어서면 받고, 모두 찾으면 도전 과제(경험치 100).
 *       구조물 안에 섰는지는 바닐라 위치 조건(structure)으로 잰다.</li>
 *   <li>농사·요리·양조·네더·엔드 (설계 문서 12.4): 진행 단계마다 대표 산물을 얻으면 받는다.</li>
 * </ul>
 */
final class ModAdvancementProvider extends AdvancementProvider {
    static final ResourceLocation ROOT = FarmersElation.id("root");
    static final ResourceLocation ALL_STRUCTURES = FarmersElation.id("explore/all_structures");

    /** 구조물 발전과제: 이름(발전과제 explore/이름, 번역 키), 구조물, 아이콘, 부모 이름 (null이면 뿌리). 순서가 탭의 배치 순서. */
    record Discovery(String name, ResourceKey<Structure> structure, Supplier<? extends ItemLike> icon, String parent) {
        ResourceLocation id() {
            return FarmersElation.id("explore/" + name);
        }
    }

    static final List<Discovery> DISCOVERIES = List.of(
            new Discovery("vineyard", ModStructures.VINEYARD, ModItems.RED_GRAPE, null),
            new Discovery("winery", ModStructures.WINERY, ModItems.BOTTLED_WINE, "vineyard"),
            new Discovery("tavern", ModStructures.TAVERN, ModItems.BEER, "winery"),
            new Discovery("orchard", ModStructures.ORCHARD, ModItems.PEACH, null),
            new Discovery("windmill", ModStructures.WINDMILL, ModItems.MILLSTONE, null),
            new Discovery("bakery", ModStructures.BAKERY, ModItems.CHERRY_PIE, "windmill"),
            new Discovery("oasis_farm", ModStructures.OASIS_FARM, ModItems.DATE, null),
            new Discovery("drying_yard", ModStructures.DRYING_YARD, ModItems.DRIED_DATE, "oasis_farm"),
            new Discovery("abandoned_nether_farm", ModStructures.ABANDONED_NETHER_FARM, ModItems.ASH_POTATO, null),
            new Discovery("soul_brewery", ModStructures.SOUL_BREWERY, ModItems.SOUL_GRAPE, "abandoned_nether_farm"),
            new Discovery("ancient_greenhouse", ModStructures.ANCIENT_GREENHOUSE, ModItems.STARLIGHT_APPLE, null));

    ModAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper fileHelper) {
        super(output, registries, fileHelper, List.of(ModAdvancementProvider::generate));
    }

    static String titleKey(String name) {
        return "advancements." + FarmersElation.MOD_ID + "." + name + ".title";
    }

    static String descriptionKey(String name) {
        return "advancements." + FarmersElation.MOD_ID + "." + name + ".description";
    }

    private static void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper fileHelper) {
        HolderGetter<Structure> structures = registries.lookupOrThrow(Registries.STRUCTURE);
        AdvancementHolder root = net.minecraft.advancements.Advancement.Builder.advancement()
                .display(ModItems.RED_GRAPE.get(), Component.translatable(titleKey("root")), Component.translatable(descriptionKey("root")),
                        ResourceLocation.withDefaultNamespace("textures/block/rooted_dirt.png"), AdvancementType.TASK, false, false, false)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(saver, ROOT, fileHelper);
        Map<String, AdvancementHolder> saved = new LinkedHashMap<>();
        Map<String, Criterion<PlayerTrigger.TriggerInstance>> criteria = new LinkedHashMap<>();
        for (Discovery discovery : DISCOVERIES) {
            Criterion<PlayerTrigger.TriggerInstance> entered = PlayerTrigger.TriggerInstance.located(
                    LocationPredicate.Builder.inStructure(structures.getOrThrow(discovery.structure())));
            criteria.put(discovery.name(), entered);
            AdvancementHolder parent = discovery.parent() == null ? root : saved.get(discovery.parent());
            saved.put(discovery.name(), net.minecraft.advancements.Advancement.Builder.advancement()
                    .parent(parent)
                    .display(discovery.icon().get(), Component.translatable(titleKey(discovery.name())),
                            Component.translatable(descriptionKey(discovery.name())), null, AdvancementType.TASK, true, true, false)
                    .addCriterion("entered", entered)
                    .save(saver, discovery.id(), fileHelper));
        }
        progression(root, saver, fileHelper);
        var all = net.minecraft.advancements.Advancement.Builder.advancement()
                .parent(saved.get("ancient_greenhouse"))
                .display(Items.FILLED_MAP, Component.translatable(titleKey("all_structures")),
                        Component.translatable(descriptionKey("all_structures")), null, AdvancementType.CHALLENGE, true, true, false)
                .rewards(AdvancementRewards.Builder.experience(100))
                .requirements(AdvancementRequirements.Strategy.AND);
        criteria.forEach(all::addCriterion);
        all.save(saver, ALL_STRUCTURES, fileHelper);
    }

    /** 얻으면 받는 발전과제 하나 (아무거나 하나). id는 갈래/이름, 번역 키는 이름. */
    private static AdvancementHolder obtain(AdvancementHolder parent, String branch, String name, ItemLike icon, AdvancementType type,
                                            int xp, Consumer<AdvancementHolder> saver, ExistingFileHelper fileHelper,
                                            ItemPredicate.Builder... any) {
        var builder = net.minecraft.advancements.Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, Component.translatable(titleKey(name)), Component.translatable(descriptionKey(name)), null, type,
                        true, true, false)
                .requirements(AdvancementRequirements.Strategy.OR);
        for (int i = 0; i < any.length; i++) {
            builder.addCriterion("has_" + i, InventoryChangeTrigger.TriggerInstance.hasItems(any[i]));
        }
        if (xp > 0) {
            builder.rewards(AdvancementRewards.Builder.experience(xp));
        }
        return builder.save(saver, FarmersElation.id(branch + "/" + name), fileHelper);
    }

    /** 모두 얻어야 받는 발전과제. 조건 이름은 아이템 이름. */
    private static AdvancementHolder obtainAll(AdvancementHolder parent, String branch, String name, ItemLike icon, AdvancementType type,
                                               int xp, Consumer<AdvancementHolder> saver, ExistingFileHelper fileHelper,
                                               List<Supplier<? extends ItemLike>> all) {
        var builder = net.minecraft.advancements.Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, Component.translatable(titleKey(name)), Component.translatable(descriptionKey(name)), null, type,
                        true, true, false)
                .requirements(AdvancementRequirements.Strategy.AND);
        for (Supplier<? extends ItemLike> item : all) {
            builder.addCriterion(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item.get().asItem()).getPath(),
                    InventoryChangeTrigger.TriggerInstance.hasItems(item.get()));
        }
        if (xp > 0) {
            builder.rewards(AdvancementRewards.Builder.experience(xp));
        }
        return builder.save(saver, FarmersElation.id(branch + "/" + name), fileHelper);
    }

    private static ItemPredicate.Builder anyOf(ItemLike... items) {
        return ItemPredicate.Builder.item().of(items);
    }

    @SafeVarargs
    private static ItemLike[] items(Supplier<? extends ItemLike>... items) {
        ItemLike[] out = new ItemLike[items.length];
        for (int i = 0; i < items.length; i++) {
            out[i] = items[i].get();
        }
        return out;
    }

    /** 와인 등급 이상의 병입 와인. */
    private static ItemPredicate.Builder wineAtLeast(WineGrade grade) {
        return ItemPredicate.Builder.item().of(ModItems.BOTTLED_WINE.get())
                .withSubPredicate(ModItemSubPredicates.WINE_GRADE.get(), new WineGradePredicate(grade));
    }

    /** 오버월드 새 작물 (설계 문서 4장). 모두 모으는 도전 과제에도 쓴다. */
    static List<Supplier<? extends ItemLike>> overworldCrops() {
        return List.of(ModItems.GARLIC, ModItems.CHILI_PEPPER, ModItems.CORN, ModItems.BARLEY, ModItems.SOYBEAN, ModItems.STRAWBERRY,
                ModItems.NAPA_CABBAGE, ModItems.RADISH, ModItems.GREEN_ONION, ModItems.GINGER, ModItems.CUCUMBER, ModItems.HOPS,
                ModItems.TEA_LEAVES, ModItems.COFFEE_CHERRIES, ModItems.SWEET_POTATO, ModItems.EGGPLANT, ModItems.PEANUT, ModItems.SESAME, ModItems.BLUEBERRY,
                ModItems.PEPPERCORN, ModItems.MUSTARD_SEED, ModItems.BASIL, ModItems.MINT, ModItems.CILANTRO,
                ModItems.SPINACH, ModItems.ZUCCHINI, ModItems.RED_BEAN, ModItems.PEAS,
                ModItems.LETTUCE, ModItems.BELL_PEPPER, ModItems.BROCCOLI, ModItems.OATS, ModItems.PINEAPPLE, ModItems.RASPBERRY,
                ModItems.TURNIP, ModItems.CAULIFLOWER, ModItems.ASPARAGUS, ModItems.CELERY, ModItems.RYE, ModItems.BLACKBERRY,
                ModItems.ROSEMARY, ModItems.THYME, ModItems.PARSLEY, ModItems.OREGANO, ModItems.SAFFRON, ModItems.LAVENDER,
                ModItems.LOTUS_ROOT, ModItems.CRANBERRY, ModItems.KIWI, ModItems.BAMBOO_SHOOT, ModItems.SUNFLOWER_SEEDS, ModItems.MUSKMELON_SLICE);
    }

    /** 사막 작물 (설계 문서 4장): 모래 밭에서 자라는 넷. 모두 모으는 목표에도 쓴다. */
    static List<Supplier<? extends ItemLike>> desertCrops() {
        return List.of(ModItems.DATE, ModItems.DRAGON_FRUIT, ModItems.FIG, ModItems.ALOE);
    }

    /** 보리 음식 (설계 문서 4.1). 하나면 과제, 모두면 목표. */
    static List<Supplier<? extends ItemLike>> barleyFoods() {
        return List.of(ModItems.ROASTED_BARLEY, ModItems.BARLEY_TEA, ModItems.BARLEY_BREAD, ModItems.BARLEY_RICE,
                ModItems.BEEF_BARLEY_SOUP);
    }

    /** 술을 넣은 안주 요리 (설계 문서 11.1). 하나면 과제, 모두면 목표. */
    static List<Supplier<? extends ItemLike>> tavernDishes() {
        return List.of(ModItems.FRIED_FISH, ModItems.DARK_BEER_BEEF_STEW, ModItems.CIDER_BRAISED_PORK, ModItems.PEAR_WINE_CHICKEN,
                ModItems.PEACH_WINE_SALMON, ModItems.BEER_CHEESE_SOUP, ModItems.CHEONGJU_COD, ModItems.PAJEON,
                ModItems.MEAD_RABBIT, ModItems.BERRY_WINE_LAMB);
    }

    /** 일본 요리 (설계 문서 11.1). 하나면 과제, 모두면 목표. */
    static List<Supplier<? extends ItemLike>> japaneseDishes() {
        return List.of(ModItems.ONIGIRI, ModItems.UDON, ModItems.RAMEN, ModItems.TONKATSU, ModItems.KATSUDON, ModItems.TEMPURA,
                ModItems.OYAKODON, ModItems.SOBA, ModItems.OMURICE, ModItems.CURRY_RICE, ModItems.KATSU_CURRY, ModItems.YUBUCHOBAP);
    }

    /** 오버월드 재료로 굽는 빵 (설계 문서 11.1). 모두면 목표. */
    static List<Supplier<? extends ItemLike>> breads() {
        return List.of(ModItems.BARLEY_BREAD, ModItems.BAGUETTE, ModItems.MILK_BREAD, ModItems.PRETZEL, ModItems.BAGEL, ModItems.RED_BEAN_BUN, ModItems.RYE_BREAD);
    }

    /** 디저트 (설계 문서 11.1). 모두면 목표. */
    static List<Supplier<? extends ItemLike>> desserts() {
        return List.of(ModItems.DONUT, ModItems.CHERRY_PIE_SLICE, ModItems.PEACH_COMPOTE, ModItems.CUSTARD_PUDDING, ModItems.CHEESECAKE, ModItems.MACARON,
                ModItems.CREAM_PUFF, ModItems.TIRAMISU, ModItems.STRAWBERRY_SHORTCAKE, ModItems.BLUEBERRY_MUFFIN, ModItems.BUNGEOPPANG, ModItems.PATBINGSU,
                ModItems.OATMEAL_COOKIE, ModItems.RASPBERRY_TART, ModItems.BLACKBERRY_COBBLER, ModItems.LAVENDER_SHORTBREAD,
                ModItems.CRANBERRY_SCONE, ModItems.ALMOND_COOKIE, ModItems.WALNUT_PASTRY, ModItems.CINNAMON_ROLL, ModItems.FRENCH_TOAST);
    }

    /** 중국 요리 (설계 문서 11.1). 하나면 과제, 모두면 목표. 두부는 재료라 치지 않는다. */
    static List<Supplier<? extends ItemLike>> chineseDishes() {
        return List.of(ModItems.STEAMED_DUMPLING, ModItems.STEAMED_BUN, ModItems.MAPO_TOFU, ModItems.SWEET_AND_SOUR_PORK, ModItems.MALATANG,
                ModItems.YANGZHOU_FRIED_RICE, ModItems.JAJANGMYEON, ModItems.YUXIANG_EGGPLANT, ModItems.DANDAN_NOODLES);
    }

    /** 한국 요리 (설계 문서 11.1). 하나면 과제, 모두면 도전. */
    static List<Supplier<? extends ItemLike>> koreanDishes() {
        return List.of(ModItems.BIBIMBAP, ModItems.BULGOGI, ModItems.JEYUK, ModItems.KIMCHI_JJIGAE, ModItems.DOENJANG_JJIGAE,
                ModItems.TTEOKBOKKI, ModItems.CHEESE_TTEOKBOKKI, ModItems.KIMCHI_FRIED_RICE, ModItems.SOY_SAUCE_EGG_RICE,
                ModItems.BARLEY_RICE, ModItems.KALGUKSU, ModItems.BIBIM_GUKSU, ModItems.PAJEON, ModItems.RICE_CAKE, ModItems.STEAMED_PEAR,
                ModItems.KIMBAP, ModItems.CHICKEN_MAYO_RICE, ModItems.BUDAE_JJIGAE, ModItems.JAPCHAE, ModItems.SPINACH_SOUP, ModItems.ZUCCHINI_JEON, ModItems.RED_BEAN_PORRIDGE, ModItems.PORK_SSAM, ModItems.BRAISED_LOTUS_ROOT,
                ModItems.CHESTNUT_RICE, ModItems.SUJEONGGWA, ModItems.HOTTEOK, ModItems.YANGNYEOM_CHICKEN, ModItems.KONGGUKSU,
                ModItems.INJEOLMI, ModItems.BARLEY_CAKE);
    }

    /** 장 (설계 문서 11.1). 셋 다면 목표. */
    static List<Supplier<? extends ItemLike>> jang() {
        return List.of(ModItems.DOENJANG, ModItems.GOCHUJANG, ModItems.SOY_SAUCE);
    }

    /** 김치와 김치로 만든 요리. 모두면 목표. */
    static List<Supplier<? extends ItemLike>> kimchiFoods() {
        return List.of(ModItems.KIMCHI, ModItems.KKAKDUGI, ModItems.KIMCHI_JJIGAE, ModItems.KIMCHI_FRIED_RICE);
    }

    /** 맥주 (설계 문서 5.6). 하나면 과제, 모두면 목표. 맥즙은 아직 술이 아니라 치지 않는다. */
    static List<Supplier<? extends ItemLike>> beers() {
        return List.of(ModItems.BEER, ModItems.WHEAT_BEER, ModItems.DARK_BEER);
    }

    /** 과일주 (설계 문서 5.6). 하나면 과제, 모두면 목표. */
    static List<Supplier<? extends ItemLike>> fruitWines() {
        return List.of(ModItems.APPLE_CIDER, ModItems.PEAR_WINE, ModItems.PEACH_WINE, ModItems.GREEN_PLUM_WINE);
    }

    /** 쌀 술 (설계 문서 5.6). 하나면 과제, 둘 다면 목표. 술밑은 아직 술이 아니라 치지 않는다. */
    static List<Supplier<? extends ItemLike>> riceWines() {
        return List.of(ModItems.MAKGEOLLI, ModItems.CHEONGJU);
    }

    /** 발효통에서 바로 떠 마시는 술 열두 가지 (설계 문서 5.6). 포도 와인은 숙성 갈래가 따로 있어 뺀다. */
    static List<Supplier<? extends ItemLike>> vatDrinks() {
        List<Supplier<? extends ItemLike>> drinks = new java.util.ArrayList<>(beers());
        drinks.addAll(fruitWines());
        drinks.addAll(riceWines());
        drinks.add(ModItems.BERRY_WINE);
        drinks.add(ModItems.SPARKLING_WINE);
        drinks.add(ModItems.MEAD);
        return List.copyOf(drinks);
    }

    /**
     * 농사·요리 진행 발전과제 (설계 문서 12.4, 2장 진행 단계를 따른다). 갈래마다 뿌리에서 뻗는다.
     * 대부분 아이템을 얻으면 받고, 와인 등급은 {@link WineGradePredicate}로 잰다.
     */
    private static void progression(AdvancementHolder root, Consumer<AdvancementHolder> saver, ExistingFileHelper fh) {
        AdvancementType task = AdvancementType.TASK;
        AdvancementType goal = AdvancementType.GOAL;
        AdvancementType challenge = AdvancementType.CHALLENGE;
        // 농사
        AdvancementHolder crops = obtain(root, "farming", "new_crops", ModItems.CORN.get(), task, 0, saver, fh,
                anyOf(overworldCrops().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        AdvancementHolder fruit = obtain(crops, "farming", "fruit", ModItems.ORANGE.get(), task, 0, saver, fh,
                anyOf(items(ModItems.ORANGE, ModItems.OLIVE, ModItems.LEMON, ModItems.PEACH, ModItems.PEAR, ModItems.CHERRY,
                        ModItems.LIME, ModItems.PLUM, ModItems.PERSIMMON, ModItems.POMEGRANATE,
                        ModItems.MANGO, ModItems.ALMOND, ModItems.WALNUT, ModItems.CHESTNUT, ModItems.BANANA, ModItems.COCONUT, ModItems.GREEN_PLUM)));
        obtain(crops, "farming", "sickle", ModItems.IRON_SICKLE.get(), task, 0, saver, fh,
                anyOf(items(ModItems.IRON_SICKLE, ModItems.GOLDEN_SICKLE, ModItems.DIAMOND_SICKLE, ModItems.NETHERITE_SICKLE)));
        obtainAll(crops, "farming", "farm_tools", ModItems.SCARECROW.get(), goal, 0, saver, fh,
                List.of(ModItems.SPRINKLER, ModItems.SCARECROW, ModItems.SEED_POUCH));
        obtainAll(crops, "farming", "every_field", ModItems.BARLEY_BAG.get(), challenge, 50, saver, fh, overworldCrops());

        // 사막: 사막 작물 하나로 시작해, 말린 과일·사막 음료와 네 가지를 모두 거두는 목표로 뻗는다.
        AdvancementHolder desertCrops = obtain(root, "desert", "desert_crops", ModItems.DATE.get(), task, 0, saver, fh,
                anyOf(desertCrops().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtain(desertCrops, "desert", "sun_dried_fruit", ModItems.DRIED_FIG.get(), task, 0, saver, fh,
                anyOf(items(ModItems.DRIED_DATE, ModItems.DRIED_FIG)));
        obtain(desertCrops, "desert", "desert_drink", ModItems.ALOE_JUICE.get(), task, 0, saver, fh,
                anyOf(items(ModItems.ALOE_JUICE, ModItems.DRAGON_FRUIT_JUICE, ModItems.DRAGON_FRUIT_SMOOTHIE)));
        obtainAll(desertCrops, "desert", "desert_farmer", ModItems.DRAGON_FRUIT.get(), goal, 0, saver, fh, desertCrops());

        // 요리
        AdvancementHolder flour = obtain(root, "cooking", "flour", ModItems.WHEAT_FLOUR.get(), task, 0, saver, fh,
                anyOf(ModItems.WHEAT_FLOUR.get(), ModItems.ASH_FLOUR.get(), ModItems.STARLIGHT_FLOUR.get()));
        AdvancementHolder pizza = obtain(flour, "cooking", "pizza", ModItems.CHEESE_PIZZA.get(), task, 0, saver, fh,
                anyOf(items(ModItems.CHEESE_PIZZA, ModItems.MUSHROOM_PIZZA, ModItems.SMOKED_MEAT_PIZZA, ModItems.MARGHERITA_PIZZA, ModItems.HAWAIIAN_PIZZA)));
        obtain(flour, "cooking", "fried", ModItems.FRIED_CHICKEN.get(), task, 0, saver, fh,
                anyOf(items(ModItems.FRENCH_FRIES, ModItems.FRIED_CHICKEN, ModItems.TONKATSU, ModItems.TEMPURA, ModItems.FRIED_FISH,
                        ModItems.ONION_RINGS, ModItems.DONUT, ModItems.POPCORN, ModItems.CHEESE_STICKS, ModItems.CORN_DOG)));
        AdvancementHolder fermented = obtain(root, "cooking", "fermented", ModItems.KIMCHI.get(), task, 0, saver, fh,
                anyOf(items(ModItems.KIMCHI, ModItems.KKAKDUGI, ModItems.PICKLE, ModItems.DOENJANG, ModItems.GOCHUJANG,
                        ModItems.SOY_SAUCE)));
        AdvancementHolder cheese = obtain(fermented, "cooking", "aged_cheese", ModItems.AGED_CHEESE_WHEEL.get(), task, 0, saver, fh,
                anyOf(ModItems.AGED_CHEESE_WHEEL.get()));
        AdvancementHolder feast = obtain(cheese, "cooking", "feast", ModItems.CHEESE_PLATTER.get(), goal, 0, saver, fh,
                anyOf(items(ModItems.WINE_BRAISED_BEEF, ModItems.CHEESE_PLATTER, ModItems.SEAFOOD_PLATTER, ModItems.ROAST_PIG)));
        obtainAll(feast, "cooking", "every_feast", ModItems.ROAST_PIG_BLOCK.get(), challenge, 50, saver, fh,
                List.of(ModItems.WINE_BRAISED_BEEF, ModItems.CHEESE_PLATTER, ModItems.SEAFOOD_PLATTER, ModItems.ROAST_PIG));
        // 차와 커피도 새 작물에서 뻗는다.
        AdvancementHolder tea = obtain(crops, "cooking", "tea_time", ModItems.GREEN_TEA.get(), task, 0, saver, fh,
                anyOf(items(ModItems.GREEN_TEA, ModItems.BLACK_TEA, ModItems.MILK_TEA, ModItems.COFFEE, ModItems.CAFE_LATTE, ModItems.CAFE_MOCHA, ModItems.MINT_TEA, ModItems.LAVENDER_TEA)));
        obtainAll(tea, "cooking", "barista", ModItems.COFFEE.get(), goal, 0, saver, fh, List.of(ModItems.GREEN_TEA, ModItems.BLACK_TEA, ModItems.MILK_TEA, ModItems.COFFEE, ModItems.CAFE_LATTE, ModItems.CAFE_MOCHA, ModItems.MINT_TEA, ModItems.LAVENDER_TEA));
        // 보리 음식은 새 작물에서, 일본 요리는 간장이 드는 발효에서 뻗는다.
        AdvancementHolder barley = obtain(crops, "cooking", "barley_food", ModItems.BARLEY_BREAD.get(), task, 0, saver, fh,
                anyOf(barleyFoods().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(barley, "cooking", "barley_kitchen", ModItems.BEEF_BARLEY_SOUP.get(), goal, 0, saver, fh, barleyFoods());
        AdvancementHolder japanese = obtain(fermented, "cooking", "japanese_dish", ModItems.ONIGIRI.get(), task, 0, saver, fh,
                anyOf(japaneseDishes().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(japanese, "cooking", "japanese_table", ModItems.RAMEN.get(), goal, 0, saver, fh, japaneseDishes());
        // 빵과 디저트: 빵 일곱은 밀가루에서, 디저트 스물하나는 빵에서 뻗는다.
        AdvancementHolder breads = obtainAll(flour, "cooking", "every_bread", ModItems.BAGUETTE.get(), goal, 0, saver, fh, breads());
        obtainAll(breads, "cooking", "dessert_table", ModItems.CUSTARD_PUDDING.get(), goal, 0, saver, fh, desserts());
        // 서양 요리는 화덕에 굽는 피자에서 뻗는다.
        obtainAll(pizza, "cooking", "western_table", ModItems.LASAGNA.get(), goal, 0, saver, fh, List.of(ModItems.CHEESE_PIZZA, ModItems.CREAM_PASTA,
                ModItems.CHEESE_OMELETTE, ModItems.GRILLED_CHEESE_SANDWICH, ModItems.LASAGNA, ModItems.POTATO_GRATIN, ModItems.GARLIC_BUTTER_STEAK,
                ModItems.HOT_DOG, ModItems.POTATO_SALAD, ModItems.MARGHERITA_PIZZA, ModItems.CARBONARA, ModItems.PESTO_PASTA, ModItems.PEA_SOUP,
                ModItems.CAESAR_SALAD, ModItems.STUFFED_BELL_PEPPER, ModItems.BROCCOLI_CHEESE_SOUP, ModItems.HAWAIIAN_PIZZA,
                ModItems.POT_AU_FEU, ModItems.MINESTRONE, ModItems.CAULIFLOWER_GRATIN, ModItems.PASTRAMI_SANDWICH,
                ModItems.ROSEMARY_LAMB_CHOPS, ModItems.CREAM_OF_MUSHROOM_SOUP, ModItems.AGLIO_E_OLIO, ModItems.GREEK_SALAD, ModItems.PAELLA,
                ModItems.CHEESEBURGER, ModItems.BARBECUE_RIBS));
        // 회전식 구이대로 굽는 셋.
        obtainAll(pizza, "cooking", "rotisserie", ModItems.ROTISSERIE_CHICKEN.get(), goal, 0, saver, fh,
                List.of(ModItems.ROTISSERIE_CHICKEN, ModItems.PORCHETTA, ModItems.DONER_KEBAB));
        // 중국 요리는 만두피와 빵 반죽이 드는 밀가루에서 뻗는다.
        AdvancementHolder chinese = obtain(flour, "cooking", "chinese_dish", ModItems.STEAMED_DUMPLING.get(), task, 0, saver, fh,
                anyOf(chineseDishes().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(chinese, "cooking", "chinese_table", ModItems.MAPO_TOFU.get(), goal, 0, saver, fh, chineseDishes());
        // 한국 요리도 장과 김치가 드는 발효에서 뻗는다. 김치, 비 오는 날 파전과 막걸리를 거쳐 한식 한 상으로 모인다.
        obtainAll(fermented, "cooking", "jang", ModItems.DOENJANG.get(), goal, 0, saver, fh, jang());
        AdvancementHolder korean = obtain(fermented, "cooking", "korean_dish", ModItems.KIMCHI_JJIGAE.get(), task, 0, saver, fh,
                anyOf(koreanDishes().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(korean, "cooking", "kimchi_kitchen", ModItems.KIMCHI_FRIED_RICE.get(), goal, 0, saver, fh, kimchiFoods());
        obtainAll(korean, "cooking", "rainy_day", ModItems.PAJEON.get(), task, 0, saver, fh, List.of(ModItems.PAJEON, ModItems.MAKGEOLLI));
        obtainAll(korean, "cooking", "korean_table", ModItems.BIBIMBAP.get(), challenge, 50, saver, fh, koreanDishes());

        // 양조
        AdvancementHolder grapes = obtain(root, "brewing", "grapes", ModItems.BLACK_GRAPE.get(), task, 0, saver, fh,
                anyOf(items(ModItems.RED_GRAPE, ModItems.WHITE_GRAPE, ModItems.BLACK_GRAPE, ModItems.PINK_GRAPE, ModItems.MUSCAT_GRAPE,
                        ModItems.GOLDEN_GRAPE, ModItems.FROST_GRAPE, ModItems.CRIMSON_GRAPE, ModItems.SOUL_GRAPE, ModItems.VOID_GRAPE,
                        ModItems.STARLIGHT_GRAPE)));
        AdvancementHolder wine = obtain(grapes, "brewing", "bottled_wine", ModItems.BOTTLED_WINE.get(), task, 0, saver, fh,
                anyOf(ModItems.BOTTLED_WINE.get()));
        AdvancementHolder vintage = obtain(wine, "brewing", "vintage_wine", ModItems.WINE_RACK.get(), goal, 0, saver, fh,
                wineAtLeast(WineGrade.VINTAGE));
        obtain(vintage, "brewing", "legendary_wine", ModItems.CRYSTAL_AGING_BARREL.get(), challenge, 100, saver, fh,
                wineAtLeast(WineGrade.LEGENDARY));
        // 스파클링 와인은 숙성 없이 발효통에서 바로 뜨므로 포도에서 뻗는다.
        obtain(grapes, "brewing", "sparkling_wine", ModItems.SPARKLING_WINE.get(), task, 0, saver, fh, anyOf(ModItems.SPARKLING_WINE.get()));
        // 맥주는 포도가 아니라 홉과 보리로 빚으므로 새 작물에서 뻗는다.
        AdvancementHolder beer = obtain(crops, "brewing", "first_beer", ModItems.BEER.get(), task, 0, saver, fh,
                anyOf(beers().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(beer, "brewing", "every_beer", ModItems.DARK_BEER.get(), goal, 0, saver, fh, beers());
        // 안주 요리는 첫 맥주에서 뻗는다.
        AdvancementHolder tavern = obtain(beer, "cooking", "tavern_dish", ModItems.FRIED_FISH.get(), task, 0, saver, fh,
                anyOf(tavernDishes().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(tavern, "cooking", "tavern_table", ModItems.DARK_BEER_BEEF_STEW.get(), goal, 0, saver, fh, tavernDishes());
        // 과일주는 과일나무 열매에서 뻗는다.
        AdvancementHolder fruitWine = obtain(fruit, "brewing", "first_fruit_wine", ModItems.APPLE_CIDER.get(), task, 0, saver, fh,
                anyOf(fruitWines().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(fruitWine, "brewing", "every_fruit_wine", ModItems.PEACH_WINE.get(), goal, 0, saver, fh, fruitWines());
        // 쌀 술은 맥주처럼 새 작물에서 뻗는다.
        AdvancementHolder riceWine = obtain(crops, "brewing", "first_rice_wine", ModItems.MAKGEOLLI.get(), task, 0, saver, fh,
                anyOf(riceWines().stream().map(Supplier::get).toArray(ItemLike[]::new)));
        obtainAll(riceWine, "brewing", "every_rice_wine", ModItems.CHEONGJU.get(), goal, 0, saver, fh, riceWines());
        // 베리 와인은 과일주에서, 벌꿀주는 새 작물에서 뻗고, 벌꿀주 끝에서 열두 가지 술을 모두 모은다.
        obtain(fruitWine, "brewing", "berry_wine", ModItems.BERRY_WINE.get(), task, 0, saver, fh, anyOf(ModItems.BERRY_WINE.get()));
        AdvancementHolder mead = obtain(crops, "brewing", "mead", ModItems.MEAD.get(), task, 0, saver, fh, anyOf(ModItems.MEAD.get()));
        obtainAll(mead, "brewing", "every_drink", ModItems.FERMENTATION_VAT.get(), challenge, 50, saver, fh, vatDrinks());

        // 맥주잔에 술을 따르면 받는다. 어느 술이든 된다.
        net.minecraft.advancements.Advancement.Builder.advancement()
                .parent(beer)
                .display(ModItems.BEER_MUG.get(), Component.translatable(titleKey("cheers")), Component.translatable(descriptionKey("cheers")),
                        null, task, true, true, false)
                .addCriterion("poured", net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                        net.minecraft.advancements.critereon.LocationPredicate.Builder.location().setBlock(
                                net.minecraft.advancements.critereon.BlockPredicate.Builder.block().of(
                                        me.moonscenty.farmerselation.registry.ModBlocks.BEER_MUG.get())),
                        ItemPredicate.Builder.item().of(me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity.MUG_DRINKS)))
                .save(saver, FarmersElation.id("brewing/cheers"), fh);

        // 네더
        AdvancementHolder volcanic = obtain(root, "nether", "volcanic_soil", ModItems.VOLCANIC_SOIL.get(), task, 0, saver, fh,
                anyOf(ModItems.VOLCANIC_SOIL.get()));
        AdvancementHolder netherCrops = obtain(volcanic, "nether", "nether_crops", ModItems.FLAME_PEPPER.get(), task, 0, saver, fh,
                anyOf(items(ModItems.FLAME_PEPPER, ModItems.MAGMA_TOMATO, ModItems.ASH_POTATO, ModItems.ASH_WHEAT, ModItems.BLAZE_CORN,
                        ModItems.INFERNAL_DATE, ModItems.ASH_MUSHROOM, ModItems.INFERNAL_PUMPKIN, ModItems.LAVA_MELON,
                        ModItems.SOUL_CARROT, ModItems.SOUL_BERRY, ModItems.GHOST_MUSHROOM, ModItems.CRIMSON_APPLE,
                        ModItems.BLOOD_ONION, ModItems.WARPED_CUCUMBER, ModItems.WARPED_CABBAGE, ModItems.BLUE_FLAME_PEPPER)));
        obtain(netherCrops, "nether", "nether_greenhouse", ModItems.NETHER_GREENHOUSE_GLASS.get(), task,
                0, saver, fh, anyOf(ModItems.NETHER_GREENHOUSE_GLASS.get()));

        // 엔드
        AdvancementHolder endSoil = obtain(root, "end", "end_soil", ModItems.END_SOIL.get(), task, 0, saver, fh,
                anyOf(ModItems.END_SOIL.get()));
        AdvancementHolder endCrops = obtain(endSoil, "end", "end_crops", ModItems.VOID_POTATO.get(), task, 0, saver, fh,
                anyOf(items(ModItems.VOID_POTATO, ModItems.CHORUS_TOMATO, ModItems.MOONLIGHT_CARROT, ModItems.STARLIGHT_WHEAT,
                        ModItems.VOID_RICE, ModItems.ENDER_PEPPER, ModItems.MOONLIGHT_BERRY, ModItems.VOID_BERRY,
                        ModItems.STARLIGHT_STRAWBERRY, ModItems.VOID_MUSHROOM, ModItems.GALAXY_MUSHROOM, ModItems.STARFLOWER_HERB,
                        ModItems.GRAVITY_PUMPKIN, ModItems.STARLIGHT_MELON, ModItems.CRYSTAL_LOTUS_ROOT, ModItems.DRAGON_BERRY,
                        ModItems.VOID_APPLE, ModItems.STARLIGHT_APPLE)));
        obtain(endCrops, "end", "end_special_meal", ModItems.END_SPECIAL_MEAL.get(), goal, 0, saver, fh,
                anyOf(ModItems.END_SPECIAL_MEAL.get()));
        AdvancementHolder endGlass = obtain(endCrops, "end", "end_greenhouse", ModItems.END_GREENHOUSE_GLASS.get(), task, 0, saver, fh,
                anyOf(ModItems.END_GREENHOUSE_GLASS.get()));

        // 최종: 두 차원 온실 유리를 모두 갖춘다
        net.minecraft.advancements.Advancement.Builder.advancement()
                .parent(endGlass)
                .display(ModItems.END_GREENHOUSE_GLASS.get(), Component.translatable(titleKey("two_greenhouses")),
                        Component.translatable(descriptionKey("two_greenhouses")), null, goal, true, true, false)
                .addCriterion("nether_glass", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.NETHER_GREENHOUSE_GLASS.get()))
                .addCriterion("end_glass", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.END_GREENHOUSE_GLASS.get()))
                .requirements(AdvancementRequirements.Strategy.AND)
                .save(saver, FarmersElation.id("end/two_greenhouses"), fh);
    }
}
