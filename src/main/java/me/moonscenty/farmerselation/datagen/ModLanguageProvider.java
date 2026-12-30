package me.moonscenty.farmerselation.datagen;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.compat.info.MachineInfo;
import me.moonscenty.farmerselation.block.GrowthConditions;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** en_us, ko_kr 언어 파일. 같은 키를 두 언어가 빠짐없이 채우도록 한 파일에 나란히 둔다. */
abstract class ModLanguageProvider extends LanguageProvider {
    private static final String CONFIG = FarmersElation.MOD_ID + ".configuration";
    private final String pottedPrefix;

    ModLanguageProvider(PackOutput output, String locale) {
        super(output, FarmersElation.MOD_ID, locale);
        this.pottedPrefix = locale.equals("ko_kr") ? "화분에 심은 " : "Potted ";
    }

    /** 묘목 이름을 넣으면 바닐라 화분에 꽂은 묘목 이름도 같이 넣는다. */
    @Override
    public void add(String key, String value) {
        super.add(key, value);
        String block = "block." + FarmersElation.MOD_ID + ".";
        if (key.startsWith(block) && key.endsWith("_sapling")) {
            super.add(block + "potted_" + key.substring(block.length()), pottedPrefix + value);
        }
    }

    /** 발전과제 제목과 설명: 이름, 제목, 설명 순으로 줄줄이 (root, explore/*, all_structures). */
    protected void advancements(String... nameTitleDescription) {
        for (int i = 0; i < nameTitleDescription.length; i += 3) {
            add(ModAdvancementProvider.titleKey(nameTitleDescription[i]), nameTitleDescription[i + 1]);
            add(ModAdvancementProvider.descriptionKey(nameTitleDescription[i]), nameTitleDescription[i + 2]);
        }
    }

    /** 주민 직업 이름 키 (바닐라는 다른 모드 직업을 entity.minecraft.villager.&lt;모드&gt;.&lt;직업&gt;로 찾는다). */
    static final String VINTNER = "entity.minecraft.villager." + FarmersElation.MOD_ID + ".vintner";
    static final String CHEF = "entity.minecraft.villager." + FarmersElation.MOD_ID + ".chef";

    /** 구조물 탐험 지도 이름: 이름, 지도 이름 순으로 줄줄이 (ModStructureMaps). */
    protected void structureMaps(String... nameAndTitle) {
        for (int i = 0; i < nameAndTitle.length; i += 2) {
            add(me.moonscenty.farmerselation.world.ModStructureMaps.byName(nameAndTitle[i]).translationKey(), nameAndTitle[i + 1]);
        }
    }

    /** 설정 화면의 [worldgen] 항목. */
    protected void worldgenConfig(String section, String enableWildCrops, String frequency) {
        add(CONFIG + ".worldgen", section);
        add(CONFIG + ".enableWildCrops", enableWildCrops);
        add(CONFIG + ".wildCropFrequencyMultiplier", frequency);
    }

    /** 설정 화면의 [farming] 항목. */
    protected void farmingConfig(String section, String volcanicSoilTrampling, String endSoilTrampling,
                                 String netherFarmlandTrampling, String dimensionalCropsNeedGreenhouse) {
        add(CONFIG + ".farming", section);
        add(CONFIG + ".volcanicSoilTrampling", volcanicSoilTrampling);
        add(CONFIG + ".endSoilTrampling", endSoilTrampling);
        add(CONFIG + ".netherFarmlandTrampling", netherFarmlandTrampling);
        add(CONFIG + ".dimensionalCropsNeedGreenhouse", dimensionalCropsNeedGreenhouse);
    }

    /** 설정 화면의 [compatibility] 항목. */
    protected void compatibilityConfig(String section, String optionalMobDrops) {
        add(CONFIG + ".compatibility", section);
        add(CONFIG + ".enableOptionalMobDrops", optionalMobDrops);
    }

    /** Jade 설정 화면의 항목 이름: 장비 이름(MachineInfos의 id)과 글을 번갈아 적는다. */
    protected void jadeConfig(String... names) {
        for (int i = 0; i < names.length; i += 2) {
            add("config.jade.plugin_" + FarmersElation.MOD_ID + "." + names[i], names[i + 1]);
        }
    }

    /** Jade 정보 창의 글. 장비마다 따로 두지 않고 모두 같이 쓴다. Jade가 없어도 키만 남을 뿐이라 늘 넣는다. */
    protected void machineInfo(String empty, String done, String progress, String progressSteps, String gauge) {
        add(MachineInfo.EMPTY_KEY, empty);
        add(MachineInfo.DONE_KEY, done);
        add(MachineInfo.PROGRESS_KEY, progress);
        add(MachineInfo.PROGRESS_STEPS_KEY, progressSteps);
        add(MachineInfo.GAUGE_KEY, gauge);
    }

    /** 발효통의 JEI 화면. */
    protected void brewing(String fermentingTitle, String maxBottles) {
        add("jei." + FarmersElation.MOD_ID + ".fermenting", fermentingTitle);
        add("jei." + FarmersElation.MOD_ID + ".fermenting.bottles", maxBottles);
    }

    /** 숙성통 나무: 와인 설명의 풍미 줄 (BarrelWood 순서: 오크, 자작나무, 짙은 참나무, 진홍빛, 뒤틀린, 수정나무). */
    protected void barrelWoods(String... flavors) {
        BarrelWood[] values = BarrelWood.values();
        for (int i = 0; i < values.length; i++) {
            add(values[i].flavorKey(), flavors[i]);
        }
    }

    /** 숙성통: 빈손 우클릭 안내, 숙성 등급 6개, 와인 툴팁. */
    protected void aging(String empty, String status, String nextShort,
                         String gradeTooltip, String ageTooltip, String... grades) {
        add("message." + FarmersElation.MOD_ID + ".aging_barrel.empty", empty);
        add("message." + FarmersElation.MOD_ID + ".aging_barrel.status", status);
        add("message." + FarmersElation.MOD_ID + ".aging_barrel.next", nextShort);
        add("tooltip." + FarmersElation.MOD_ID + ".wine_grade", gradeTooltip);
        add("tooltip." + FarmersElation.MOD_ID + ".wine_age", ageTooltip);
        WineGrade[] values = WineGrade.values();
        for (int i = 0; i < values.length; i++) {
            add(values[i].translationKey(), grades[i]);
        }
    }

    /** 병입기: 빈손 우클릭 안내. */
    protected void bottling(String needBottle, String needWine, String needCork) {
        add("message." + FarmersElation.MOD_ID + ".bottling_station.need_bottle", needBottle);
        add("message." + FarmersElation.MOD_ID + ".bottling_station.need_wine", needWine);
        add("message." + FarmersElation.MOD_ID + ".bottling_station.need_cork", needCork);
    }

    /** 효모 배양통: 빈손 우클릭 안내. */
    protected void yeastCultivator(String needStarter, String needSugar, String growing) {
        add("message." + FarmersElation.MOD_ID + ".yeast_cultivator.need_starter", needStarter);
        add("message." + FarmersElation.MOD_ID + ".yeast_cultivator.need_sugar", needSugar);
        add("message." + FarmersElation.MOD_ID + ".yeast_cultivator.growing", growing);
    }

    /** 품종별 이름을 받는 도우미들의 품종 순서. */
    private static final java.util.List<net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item>> GRAPES =
            java.util.List.of(ModItems.RED_GRAPE, ModItems.WHITE_GRAPE, ModItems.BLACK_GRAPE, ModItems.PINK_GRAPE,
                    ModItems.MUSCAT_GRAPE, ModItems.GOLDEN_GRAPE, ModItems.FROST_GRAPE, ModItems.WILD_GRAPE,
                    ModItems.CRIMSON_GRAPE, ModItems.SOUL_GRAPE, ModItems.VOID_GRAPE, ModItems.STARLIGHT_GRAPE);

    /** 와인잔: 블록·아이템 이름, 품종별 와인 한 잔, 병에 남은 양. 품종 순서는 {@link #youngWines}와 같다. */
    protected void wineGlass(String glass, String servings, String base, String... names) {
        add(ModItems.WINE_GLASS.get(), glass);
        add("tooltip." + FarmersElation.MOD_ID + ".wine_servings", servings);
        add(ModItems.GLASS_OF_WINE.get(), base);
        var grapes = GRAPES;
        for (int i = 0; i < grapes.size(); i++) {
            add(ModItems.GLASS_OF_WINE.get().varietyDescriptionId(grapes.get(i).get()), names[i]);
        }
    }

    /** 포도 수확 가위와 품종별 삽목. 품종 순서는 {@link #wineGlass}와 같다. */
    protected void pruning(String shears, String base, String... names) {
        add(ModItems.PRUNING_SHEARS.get(), shears);
        add(ModItems.GRAPE_CUTTING.get(), base);
        var grapes = GRAPES;
        for (int i = 0; i < grapes.size(); i++) {
            add(ModItems.GRAPE_CUTTING.get().varietyDescriptionId(grapes.get(i).get()), names[i]);
        }
    }

    /** 포도 바구니: 우클릭 안내, 아이템 설명. */
    protected void grapeBasket(String empty, String other, String full, String contents) {
        add("message." + FarmersElation.MOD_ID + ".grape_basket.empty", empty);
        add("message." + FarmersElation.MOD_ID + ".grape_basket.other_variety", other);
        add("message." + FarmersElation.MOD_ID + ".grape_basket.full", full);
        add("tooltip." + FarmersElation.MOD_ID + ".grape_basket.contents", contents);
    }

    /** 와인 냉각통: 빈손 우클릭 안내, 차가운 와인 설명. */
    protected void wineCooler(String needBottle, String needIce, String chilled) {
        add("message." + FarmersElation.MOD_ID + ".wine_cooler.need_bottle", needBottle);
        add("message." + FarmersElation.MOD_ID + ".wine_cooler.need_ice", needIce);
        add("tooltip." + FarmersElation.MOD_ID + ".wine_chilled", chilled);
    }

    /** 품종별 병입 와인 이름. 순서는 {@link #youngWines}와 같다. */
    protected void bottledWines(String base, String... names) {
        add(ModItems.BOTTLED_WINE.get(), base);
        var grapes = GRAPES;
        for (int i = 0; i < grapes.size(); i++) {
            add(ModItems.BOTTLED_WINE.get().varietyDescriptionId(grapes.get(i).get()), names[i]);
        }
    }

    /** 품종별 숙성 와인 이름. 순서는 {@link #youngWines}와 같다. */
    protected void agedWines(String base, String... names) {
        add(ModItems.AGED_WINE.get(), base);
        var grapes = GRAPES;
        for (int i = 0; i < grapes.size(); i++) {
            add(ModItems.AGED_WINE.get().varietyDescriptionId(grapes.get(i).get()), names[i]);
        }
    }

    /** 드래곤 와인 (드래곤베리 과즙 와인): 미숙성, 숙성, 병입, 한 잔. */
    protected void dragonWines(String young, String aged, String bottled, String glass) {
        Item dragon = ModItems.DRAGON_BERRY.get();
        add(ModItems.YOUNG_WINE.get().varietyDescriptionId(dragon), young);
        add(ModItems.AGED_WINE.get().varietyDescriptionId(dragon), aged);
        add(ModItems.BOTTLED_WINE.get().varietyDescriptionId(dragon), bottled);
        add(ModItems.GLASS_OF_WINE.get().varietyDescriptionId(dragon), glass);
    }

    /** 품종별 미숙성 와인 이름. 순서는 {@link #GRAPES}: 적, 청, 흑, 분홍, 머스캣, 황금, 서리, 야생, 진홍, 영혼, 공허, 별빛. */
    protected void youngWines(String base, String... names) {
        add(ModItems.YOUNG_WINE.get(), base);
        var grapes = GRAPES;
        for (int i = 0; i < grapes.size(); i++) {
            add(ModItems.YOUNG_WINE.get().varietyDescriptionId(grapes.get(i).get()), names[i]);
        }
    }

    /** 건조대와 말린 것, 건조대의 JEI 화면. */
    protected void dryingRack(String rack, String raisins, String jerky, String dryingTitle, String rainNote) {
        add(ModBlocks.DRYING_RACK.get(), rack);
        add(ModItems.RAISINS.get(), raisins);
        add(ModItems.JERKY.get(), jerky);
        add("jei." + FarmersElation.MOD_ID + ".drying", dryingTitle);
        add("jei." + FarmersElation.MOD_ID + ".drying.rain", rainNote);
    }

    /** JEI 레시피 화면. 분류마다 제목과 덧붙이는 글 (처리 시간, 반죽 횟수, 경험치, 물, 빻는 횟수). */
    protected void jei(String millingTitle, String seconds, String kneadingTitle, String kneads,
                       String bakingTitle, String experience, String steamingTitle, String water,
                       String grindingTitle, String pounds, String pressingTitle, String turns,
                       String fryingTitle, String batchesPerBottle) {
        add("jei." + FarmersElation.MOD_ID + ".frying", fryingTitle);
        add("jei." + FarmersElation.MOD_ID + ".frying.oil", batchesPerBottle);
        add("jei." + FarmersElation.MOD_ID + ".pressing", pressingTitle);
        add("jei." + FarmersElation.MOD_ID + ".pressing.turns", turns);
        add("jei." + FarmersElation.MOD_ID + ".grinding", grindingTitle);
        add("jei." + FarmersElation.MOD_ID + ".grinding.pounds", pounds);
        add("jei." + FarmersElation.MOD_ID + ".steaming", steamingTitle);
        add("jei." + FarmersElation.MOD_ID + ".steaming.water", water);
        add("jei." + FarmersElation.MOD_ID + ".baking", bakingTitle);
        add("jei." + FarmersElation.MOD_ID + ".baking.experience", experience);
        add("jei." + FarmersElation.MOD_ID + ".milling", millingTitle);
        add("jei." + FarmersElation.MOD_ID + ".milling.time", seconds);
        add("jei." + FarmersElation.MOD_ID + ".kneading", kneadingTitle);
        add("jei." + FarmersElation.MOD_ID + ".kneading.kneads", kneads);
    }

    /** 크리에이티브 탭과 설정 화면 제목. */
    protected void general(String modName, String configTitle) {
        add("itemGroup." + FarmersElation.MOD_ID, modName);
        add(CONFIG + ".title", configTitle);
        add(CONFIG + ".section." + FarmersElation.MOD_ID + ".common.toml", configTitle);
        add(CONFIG + ".section." + FarmersElation.MOD_ID + ".common.toml.title", configTitle);
    }

    static final class English extends ModLanguageProvider {
        English(PackOutput output) {
            super(output, "en_us");
        }

        @Override
        protected void addTranslations() {
            GuideLang.add(this, false);
            general("Farmer's Elation", "Farmer's Elation Configs");
            add(VINTNER, "Vintner");
            add(CHEF, "Chef");
            structureMaps("orchard", "Orchard Explorer Map", "windmill", "Windmill Explorer Map", "vineyard", "Vineyard Explorer Map",
                    "bakery", "Bakery Explorer Map", "winery", "Winery Explorer Map", "oasis_farm", "Oasis Farm Explorer Map",
                    "drying_yard", "Drying Yard Explorer Map", "tavern", "Tavern Explorer Map");
            advancements(
                    "root", "Farmer's Elation", "Farms, kitchens and breweries across three dimensions",
                    "vineyard", "Follow the Grapes", "Find a vineyard",
                    "winery", "Something Aged", "Find a winery",
                    "tavern", "One for the Road", "Find a tavern",
                    "orchard", "Fenced Fruit", "Find an orchard",
                    "windmill", "Wind-Turned Stone", "Find a windmill",
                    "bakery", "Chimney Smoke", "Find a bakery",
                    "oasis_farm", "Water in the Sand", "Find an oasis farm",
                    "drying_yard", "Sun-Dried", "Find a sandstone drying yard",
                    "abandoned_nether_farm", "Cold Ashes", "Find an abandoned Nether farm",
                    "soul_brewery", "Bottled Souls", "Find a soul brewery",
                    "ancient_greenhouse", "Under Starlit Glass", "Find an ancient greenhouse",
                    "all_structures", "Farmer's Pilgrimage", "Find all eleven farm structures",
                    "new_crops", "Fresh from the Field", "Harvest a new crop",
                    "fruit", "Fruit Picking", "Pick fruit from a fruit tree",
                    "sickle", "Sweeping Harvest", "Obtain a sickle",
                    "farm_tools", "Well-Kept Field", "Obtain a sprinkler, a scarecrow and a seed pouch",
                    "every_field", "Every Field", "Harvest all fifty-two new Overworld crops",
                    "desert_crops", "Grown in Sand", "Harvest a desert crop: date, dragon fruit, fig or aloe",
                    "sun_dried_fruit", "Sweetly Shriveled", "Dry dates or figs on a drying rack",
                    "desert_drink", "A Cool Sip", "Obtain aloe juice, dragon fruit juice or a dragon fruit smoothie",
                    "desert_farmer", "Desert Farmer", "Harvest all four desert crops",
                    "flour", "Finely Ground", "Grind flour in a millstone",
                    "pizza", "Hot from the Oven", "Bake a pizza in the baking oven",
                    "fried", "Golden and Crispy", "Fry something in the deep fryer",
                    "fermented", "Ripening Jars", "Ferment kimchi, pickles, paste or soy sauce",
                    "aged_cheese", "Worth the Wait", "Age a wheel of cheese",
                    "feast", "Set the Table", "Prepare a feast",
                    "every_feast", "Grand Banquet", "Obtain a serving of wine-braised beef, the cheese platter, the seafood platter and the whole roast pig",
                    "barley_food", "Toasty and Nutty", "Obtain a barley food",
                    "barley_kitchen", "The Barley Kitchen", "Obtain roasted barley, barley tea, barley bread, barley rice and beef barley soup",
                    "japanese_dish", "Itadakimasu", "Obtain a Japanese dish",
                    "japanese_table", "A Japanese Table", "Obtain onigiri, udon, soba, ramen, tonkatsu, katsudon, oyakodon, omurice, tempura, curry rice, katsu curry and inari sushi",
                    "every_bread", "Fresh from the Bakery", "Obtain barley bread, a baguette, milk bread, a pretzel, a bagel, a red bean bun and rye bread",
                    "dessert_table", "Room for Dessert", "Obtain a donut, a slice of cherry pie, peach compote, custard pudding, cheesecake, a macaron, a cream puff, tiramisu, strawberry shortcake, a blueberry muffin, bungeoppang, patbingsu, an oatmeal cookie, a raspberry tart, a blackberry cobbler, lavender shortbread, a cranberry scone, an almond cookie, a walnut pastry, a cinnamon roll and french toast",
                    "tea_time", "Tea Time", "Brew green tea, black tea, milk tea, coffee, a cafe latte or a cafe mocha",
                    "barista", "Barista", "Obtain green tea, black tea, milk tea, coffee, a cafe latte, a cafe mocha, mint tea and lavender tea",
                    "rotisserie", "Round and Round", "Roast a whole chicken and a porchetta on a rotisserie, and fill a doner kebab",
                    "western_table", "A Western Table", "Obtain a cheese pizza, cream pasta, a cheese omelette, a grilled cheese sandwich, lasagna, potato gratin, a garlic butter steak, a hot dog, potato salad, a margherita pizza, carbonara, pesto pasta, pea soup, caesar salad, a stuffed bell pepper, broccoli cheese soup, a hawaiian pizza, pot-au-feu, minestrone, cauliflower gratin, a pastrami sandwich, rosemary lamb chops, cream of mushroom soup, aglio e olio, a greek salad, paella, a cheeseburger and barbecue ribs",
                    "chinese_dish", "Wok's Cooking?", "Obtain a Chinese dish",
                    "chinese_table", "A Chinese Table", "Obtain steamed dumplings, steamed buns, mapo tofu, sweet and sour pork, malatang, Yangzhou fried rice, jajangmyeon, Yuxiang eggplant and dandan noodles",
                    "jang", "Crocks in the Sun", "Obtain doenjang, gochujang and soy sauce",
                    "korean_dish", "Have You Eaten?", "Obtain a Korean dish",
                    "kimchi_kitchen", "Never Without Kimchi", "Obtain kimchi, kkakdugi, kimchi jjigae and kimchi fried rice",
                    "rainy_day", "When It Rains", "Obtain pajeon and makgeolli",
                    "korean_table", "A Korean Table", "Obtain all thirty-one Korean dishes, from bibimbap to honey steamed pear",
                    "tavern_dish", "Something to Go with It", "Obtain a dish made with beer, fruit wine, rice wine, mead or berry wine",
                    "tavern_table", "The Tavern Table", "Obtain all ten dishes made with a brewed drink, from beer-battered fish to berry wine lamb",
                    "grapes", "Grape Harvest", "Pick grapes",
                    "bottled_wine", "First Bottling", "Bottle a wine",
                    "vintage_wine", "Vintage", "Obtain a vintage wine (aged 30 days)",
                    "legendary_wine", "A Legend in a Bottle", "Obtain a legendary wine (aged 60 days)",
                    "first_beer", "Foam on Top", "Brew a beer in the fermentation vat",
                    "every_beer", "Light and Dark", "Obtain beer, wheat beer and dark beer",
                    "first_fruit_wine", "Orchard in a Glass", "Ferment fruit juice into apple cider, pear wine, peach wine or green plum wine",
                    "every_fruit_wine", "The Orchard Cellar", "Obtain apple cider, pear wine, peach wine and green plum wine",
                    "first_rice_wine", "Rice in a Bowl, Rice in a Cup", "Ferment rice mash into makgeolli or cheongju",
                    "every_rice_wine", "Cloudy Cup, Clear Cup", "Obtain makgeolli and cheongju",
                    "sparkling_wine", "Bubbling Over", "Ferment sweetened grape must into sparkling wine",
                    "berry_wine", "Out of the Bushes", "Ferment berry juice into berry wine",
                    "mead", "What the Bees Began", "Ferment honey into mead",
                    "every_drink", "The Whole Cellar", "Obtain all twelve drinks brewed in the fermentation vat, from beer to mead",
                    "cheers", "Cheers!", "Pour a drink into a beer mug",
                    "volcanic_soil", "Burning Ground", "Obtain volcanic soil",
                    "nether_crops", "Fields of Fire", "Harvest a Nether crop",
                    "nether_greenhouse", "Glass Against the Heat", "Obtain Nether greenhouse glass",
                    "end_soil", "Soil of the Void", "Obtain End soil",
                    "end_crops", "Starlit Fields", "Harvest an End crop",
                    "end_special_meal", "A Taste of the End", "Cook the End special meal",
                    "end_greenhouse", "Glass Under the Stars", "Obtain End greenhouse glass",
                    "two_greenhouses", "Three Worlds, One Farm", "Obtain both Nether and End greenhouse glass");
            worldgenConfig("World Generation", "Generate Wild Crops", "Wild Crop Frequency Multiplier");
            farmingConfig("Farming", "Trampling Turns Volcanic Soil to Basalt", "Trampling Turns End Soil to End Stone",
                    "Trampling Turns Nether Farmland to Nylium", "Dimensional Crops Need Their Dimension or a Greenhouse");
            compatibilityConfig("Compatibility", "Extra Strider and Hoglin Drops");

            add(ModItems.GARLIC.get(), "Garlic");
            add(ModItems.GARLIC_CLOVE.get(), "Garlic Clove");
            add(ModBlocks.GARLIC_CROP.get(), "Garlic Crop");
            add(ModBlocks.WILD_GARLIC.get(), "Wild Garlic");

            add(ModItems.CHILI_PEPPER.get(), "Chili Pepper");
            add(ModItems.CHILI_PEPPER_SEEDS.get(), "Chili Pepper Seeds");
            add(ModBlocks.CHILI_PEPPER_CROP.get(), "Chili Pepper Crop");
            add(ModBlocks.WILD_CHILI_PEPPER.get(), "Wild Chili Pepper");

            add(ModItems.NAPA_CABBAGE.get(), "Napa Cabbage");
            add(ModItems.NAPA_CABBAGE_SEEDS.get(), "Napa Cabbage Seeds");
            add(ModBlocks.NAPA_CABBAGE_CROP.get(), "Napa Cabbage Crop");
            add(ModBlocks.WILD_NAPA_CABBAGE.get(), "Wild Napa Cabbage");

            add(ModItems.RADISH.get(), "Radish");
            add(ModItems.RADISH_SEEDS.get(), "Radish Seeds");
            add(ModBlocks.RADISH_CROP.get(), "Radish Crop");
            add(ModBlocks.WILD_RADISH.get(), "Wild Radish");

            add(ModItems.GREEN_ONION.get(), "Green Onion");
            add(ModItems.GREEN_ONION_SEEDS.get(), "Green Onion Seeds");
            add(ModBlocks.GREEN_ONION_CROP.get(), "Green Onion Crop");
            add(ModBlocks.WILD_GREEN_ONION.get(), "Wild Green Onion");

            add(ModItems.GINGER.get(), "Ginger");
            add(ModBlocks.GINGER_CROP.get(), "Ginger Crop");
            add(ModBlocks.WILD_GINGER.get(), "Wild Ginger");

            add(ModItems.CUCUMBER.get(), "Cucumber");
            add(ModItems.CUCUMBER_SEEDS.get(), "Cucumber Seeds");
            add(ModBlocks.CUCUMBER_CROP.get(), "Cucumber Crop");
            add(ModItems.HOPS.get(), "Hops");
            add(ModItems.HOP_SEEDS.get(), "Hop Seeds");
            add(ModBlocks.HOPS_CROP.get(), "Hop Bine");
            add(ModItems.DATE.get(), "Date");
            add(ModItems.DATE_PIT.get(), "Date Pit");
            add(ModBlocks.DATE_CROP.get(), "Date Crop");
            add(ModBlocks.WILD_DATE.get(), "Wild Date");
            add(ModItems.DRAGON_FRUIT.get(), "Dragon Fruit");
            add(ModItems.DRAGON_FRUIT_SEEDS.get(), "Dragon Fruit Seeds");
            add(ModBlocks.DRAGON_FRUIT_CROP.get(), "Dragon Fruit Crop");
            add(ModBlocks.WILD_DRAGON_FRUIT.get(), "Wild Dragon Fruit");
            add(ModItems.FIG.get(), "Fig");
            add(ModItems.FIG_SEEDS.get(), "Fig Seeds");
            add(ModBlocks.FIG_CROP.get(), "Fig Crop");
            add(ModBlocks.WILD_FIG.get(), "Wild Fig");
            add(ModItems.ALOE.get(), "Aloe");
            add(ModBlocks.ALOE_CROP.get(), "Aloe Crop");
            add(ModBlocks.WILD_ALOE.get(), "Wild Aloe");
            add(ModItems.DRIED_DATE.get(), "Dried Date");
            add(ModItems.DRIED_FIG.get(), "Dried Fig");
            add(ModItems.DRAGON_FRUIT_JUICE.get(), "Dragon Fruit Juice");
            add(ModItems.ALOE_JUICE.get(), "Aloe Juice");
            add(ModItems.FIG_JAM.get(), "Fig Jam");
            add(ModItems.DESERT_FRUIT_SALAD.get(), "Desert Fruit Salad");
            add(ModItems.RAW_FIG_TART.get(), "Raw Fig Tart");
            add(ModItems.FIG_TART.get(), "Fig Tart");
            add(ModItems.DATE_HONEY_BAR.get(), "Date Honey Bar");
            add(ModItems.DRAGON_FRUIT_SMOOTHIE.get(), "Dragon Fruit Smoothie");
            add(ModItems.DATE_MUTTON_STEW.get(), "Date Mutton Stew");
            add(ModItems.ALOE_CHICKEN_SOUP.get(), "Aloe Chicken Soup");
            add(ModItems.DRIED_FRUIT_PILAF.get(), "Dried Fruit Pilaf");
            add(ModBlocks.WILD_CUCUMBER.get(), "Wild Cucumber");
            add(ModBlocks.WILD_HOPS.get(), "Wild Hops");

            add(ModItems.CORN.get(), "Corn");
            add(ModItems.CORN_KERNELS.get(), "Corn Kernels");
            add(ModBlocks.CORN_CROP.get(), "Corn Crop");
            add(ModBlocks.WILD_CORN.get(), "Wild Corn");

            add(ModItems.BARLEY.get(), "Barley");
            add(ModItems.BARLEY_SEEDS.get(), "Barley Seeds");
            add(ModBlocks.BARLEY_CROP.get(), "Barley Crop");
            add(ModBlocks.WILD_BARLEY.get(), "Wild Barley");
            add(ModItems.ROASTED_BARLEY.get(), "Roasted Barley");
            add(ModItems.BARLEY_TEA.get(), "Barley Tea");
            add(ModItems.BARLEY_BREAD.get(), "Barley Bread");
            add(ModItems.BARLEY_RICE.get(), "Barley Rice");
            add(ModItems.BEEF_BARLEY_SOUP.get(), "Beef Barley Soup");
            add(ModItems.WORT.get(), "Wort");
            add(ModItems.DARK_WORT.get(), "Dark Wort");
            add(ModItems.BEER.get(), "Beer");
            add(ModItems.DARK_BEER.get(), "Dark Beer");
            add(ModItems.WHEAT_WORT.get(), "Wheat Wort");
            add(ModItems.WHEAT_BEER.get(), "Wheat Beer");
            add(ModItems.APPLE_CIDER.get(), "Apple Cider");
            add(ModItems.PEAR_WINE.get(), "Pear Wine");
            add(ModItems.PEACH_WINE.get(), "Peach Wine");
            add(ModItems.BERRY_JUICE.get(), "Berry Juice");
            add(ModItems.BERRY_WINE.get(), "Berry Wine");
            add(ModItems.MEAD.get(), "Mead");
            add(ModItems.RICE_MASH.get(), "Rice Mash");
            add(ModItems.CLEAR_RICE_MASH.get(), "Clear Rice Mash");
            add(ModItems.MAKGEOLLI.get(), "Makgeolli");
            add(ModItems.CHEONGJU.get(), "Cheongju");
            add(ModItems.BATTERED_FISH.get(), "Battered Fish");
            add(ModItems.FRIED_FISH.get(), "Beer-Battered Fish");
            add(ModItems.DARK_BEER_BEEF_STEW.get(), "Dark Beer Beef Stew");
            add(ModItems.CIDER_BRAISED_PORK.get(), "Cider-Braised Pork");
            add(ModItems.PEAR_WINE_CHICKEN.get(), "Pear Wine Chicken");
            add(ModItems.PEACH_WINE_SALMON.get(), "Peach Wine Salmon");
            add(ModItems.MEAD_RABBIT.get(), "Mead-Braised Rabbit");
            add(ModItems.BERRY_WINE_LAMB.get(), "Berry Wine Lamb");
            add(ModItems.BEER_CHEESE_SOUP.get(), "Beer Cheese Soup");
            add(ModItems.CHEONGJU_COD.get(), "Cheongju-Steamed Cod");
            add(ModItems.PAJEON_BATTER.get(), "Pajeon Batter");
            add(ModItems.PAJEON.get(), "Pajeon");
            add(ModItems.OYAKODON.get(), "Oyakodon");
            add(ModItems.SOBA.get(), "Soba");
            add(ModItems.YANGZHOU_FRIED_RICE.get(), "Yangzhou Fried Rice");
            add(ModItems.JAJANGMYEON.get(), "Jajangmyeon");
            add(ModItems.RAW_LASAGNA.get(), "Raw Lasagna");
            add(ModItems.LASAGNA.get(), "Lasagna");
            add(ModItems.RAW_POTATO_GRATIN.get(), "Raw Potato Gratin");
            add(ModItems.POTATO_GRATIN.get(), "Potato Gratin");
            add(ModItems.RAW_BAGUETTE.get(), "Raw Baguette");
            add(ModItems.BAGUETTE.get(), "Baguette");
            add(ModItems.RAW_MILK_BREAD.get(), "Raw Milk Bread");
            add(ModItems.MILK_BREAD.get(), "Milk Bread");
            add(ModItems.RAW_PRETZEL.get(), "Raw Pretzel");
            add(ModItems.PRETZEL.get(), "Pretzel");
            add(ModItems.RAW_BAGEL.get(), "Raw Bagel");
            add(ModItems.BAGEL.get(), "Bagel");
            add(ModItems.RAW_CHEESECAKE.get(), "Raw Cheesecake");
            add(ModItems.CHEESECAKE.get(), "Cheesecake");
            add(ModItems.RAW_MACARON.get(), "Raw Macaron");
            add(ModItems.MACARON.get(), "Macaron");
            add(ModItems.CUSTARD_PUDDING.get(), "Custard Pudding");
            add(ModItems.TEA_LEAVES.get(), "Tea Leaves");
            add(ModItems.TEA_SEEDS.get(), "Tea Seeds");
            add(ModItems.GREEN_TEA_LEAVES.get(), "Green Tea Leaves");
            add(ModItems.BLACK_TEA_LEAVES.get(), "Black Tea Leaves");
            add(ModItems.COFFEE_CHERRIES.get(), "Coffee Cherries");
            add(ModItems.GREEN_COFFEE_BEANS.get(), "Green Coffee Beans");
            add(ModItems.COFFEE_BEANS.get(), "Roasted Coffee Beans");
            add(ModItems.GROUND_COFFEE.get(), "Ground Coffee");
            add(ModItems.GREEN_TEA.get(), "Green Tea");
            add(ModItems.BLACK_TEA.get(), "Black Tea");
            add(ModItems.MILK_TEA.get(), "Milk Tea");
            add(ModItems.COFFEE.get(), "Coffee");
            add(ModItems.CAFE_LATTE.get(), "Cafe Latte");
            add(ModBlocks.TEA_CROP.get(), "Tea Plant");
            add(ModBlocks.WILD_TEA.get(), "Wild Tea");
            add(ModBlocks.COFFEE_CROP.get(), "Coffee Plant");
            add(ModBlocks.WILD_COFFEE.get(), "Wild Coffee");
            add(ModBlocks.TEA_LEAVES_CRATE.get(), "Tea Leaves Crate");
            add(ModBlocks.COFFEE_CHERRIES_CRATE.get(), "Coffee Cherries Crate");
            add(ModItems.SWEET_POTATO.get(), "Sweet Potato");
            add(ModItems.EGGPLANT.get(), "Eggplant");
            add(ModItems.PEANUT.get(), "Peanut");
            add(ModItems.SESAME.get(), "Sesame Seeds");
            add(ModItems.BLUEBERRY.get(), "Blueberry");
            add(ModItems.EGGPLANT_SEEDS.get(), "Eggplant Seeds");
            add(ModItems.BAKED_SWEET_POTATO.get(), "Baked Sweet Potato");
            add(ModItems.CANDIED_SWEET_POTATO.get(), "Candied Sweet Potato");
            add(ModItems.SWEET_POTATO_STARCH.get(), "Sweet Potato Starch");
            add(ModItems.GLASS_NOODLES.get(), "Glass Noodles");
            add(ModItems.JAPCHAE.get(), "Japchae");
            add(ModItems.GRILLED_EGGPLANT.get(), "Grilled Eggplant");
            add(ModItems.YUXIANG_EGGPLANT.get(), "Yuxiang Eggplant");
            add(ModItems.ROASTED_PEANUTS.get(), "Roasted Peanuts");
            add(ModItems.PEANUT_BUTTER.get(), "Peanut Butter");
            add(ModItems.PEANUT_BUTTER_SANDWICH.get(), "Peanut Butter Sandwich");
            add(ModItems.DANDAN_NOODLES.get(), "Dandan Noodles");
            add(ModItems.SESAME_OIL.get(), "Sesame Oil");
            add(ModItems.BLUEBERRY_JAM.get(), "Blueberry Jam");
            add(ModItems.RAW_BLUEBERRY_MUFFIN.get(), "Raw Blueberry Muffin");
            add(ModItems.BLUEBERRY_MUFFIN.get(), "Blueberry Muffin");
            add(ModBlocks.SWEET_POTATO_CROP.get(), "Sweet Potato Plant");
            add(ModBlocks.WILD_SWEET_POTATO.get(), "Wild Sweet Potato");
            add(ModBlocks.SWEET_POTATO_CRATE.get(), "Sweet Potato Crate");
            add(ModBlocks.EGGPLANT_CROP.get(), "Eggplant Plant");
            add(ModBlocks.WILD_EGGPLANT.get(), "Wild Eggplant");
            add(ModBlocks.EGGPLANT_CRATE.get(), "Eggplant Crate");
            add(ModBlocks.PEANUT_CROP.get(), "Peanut Plant");
            add(ModBlocks.WILD_PEANUT.get(), "Wild Peanut");
            add(ModBlocks.PEANUT_CRATE.get(), "Peanut Crate");
            add(ModBlocks.SESAME_CROP.get(), "Sesame Plant");
            add(ModBlocks.WILD_SESAME.get(), "Wild Sesame");
            add(ModBlocks.SESAME_BAG.get(), "Sesame Bag");
            add(ModBlocks.BLUEBERRY_CROP.get(), "Blueberry Bush");
            add(ModBlocks.WILD_BLUEBERRY.get(), "Wild Blueberry");
            add(ModBlocks.BLUEBERRY_CRATE.get(), "Blueberry Crate");
            add(ModItems.PEPPERCORN.get(), "Peppercorns");
            add(ModItems.MUSTARD_SEED.get(), "Mustard Seeds");
            add(ModItems.BASIL.get(), "Basil");
            add(ModItems.MINT.get(), "Mint");
            add(ModItems.CILANTRO.get(), "Cilantro");
            add(ModItems.BASIL_SEEDS.get(), "Basil Seeds");
            add(ModItems.CILANTRO_SEEDS.get(), "Cilantro Seeds");
            add(ModItems.BLACK_PEPPER.get(), "Black Pepper");
            add(ModItems.CURRY_POWDER.get(), "Curry Powder");
            add(ModItems.MUSTARD.get(), "Mustard");
            add(ModItems.PESTO.get(), "Basil Pesto");
            add(ModItems.RICE_FLOUR.get(), "Rice Flour");
            add(ModItems.RICE_NOODLES.get(), "Rice Noodles");
            add(ModItems.CURRY_RICE.get(), "Curry Rice");
            add(ModItems.KATSU_CURRY.get(), "Katsu Curry");
            add(ModItems.CARBONARA.get(), "Carbonara");
            add(ModItems.PESTO_PASTA.get(), "Pesto Pasta");
            add(ModItems.PHO.get(), "Pho");
            add(ModItems.HONEY_MUSTARD_CHICKEN.get(), "Honey Mustard Chicken");
            add(ModItems.BANH_MI.get(), "Banh Mi");
            add(ModItems.RAW_MARGHERITA_PIZZA.get(), "Raw Margherita Pizza");
            add(ModItems.MARGHERITA_PIZZA_SLICE.get(), "Margherita Pizza Slice");
            add(ModItems.MINT_CHOCOLATE_ICE_CREAM.get(), "Mint Chocolate Ice Cream");
            add(ModItems.MINT_TEA.get(), "Mint Tea");
            add(ModBlocks.MARGHERITA_PIZZA.get(), "Margherita Pizza");
            add(ModBlocks.PEPPERCORN_CROP.get(), "Pepper Vine");
            add(ModBlocks.WILD_PEPPERCORN.get(), "Wild Pepper");
            add(ModBlocks.PEPPERCORN_BAG.get(), "Peppercorns Bag");
            add(ModBlocks.MUSTARD_SEED_CROP.get(), "Mustard Plant");
            add(ModBlocks.WILD_MUSTARD_SEED.get(), "Wild Mustard");
            add(ModBlocks.MUSTARD_SEED_BAG.get(), "Mustard Seeds Bag");
            add(ModBlocks.BASIL_CROP.get(), "Basil Plant");
            add(ModBlocks.WILD_BASIL.get(), "Wild Basil");
            add(ModBlocks.BASIL_CRATE.get(), "Basil Crate");
            add(ModBlocks.MINT_CROP.get(), "Mint Plant");
            add(ModBlocks.WILD_MINT.get(), "Wild Mint");
            add(ModBlocks.MINT_CRATE.get(), "Mint Crate");
            add(ModBlocks.CILANTRO_CROP.get(), "Cilantro Plant");
            add(ModBlocks.WILD_CILANTRO.get(), "Wild Cilantro");
            add(ModBlocks.CILANTRO_CRATE.get(), "Cilantro Crate");
            add(ModItems.SPINACH.get(), "Spinach");
            add(ModItems.ZUCCHINI.get(), "Zucchini");
            add(ModItems.RED_BEAN.get(), "Red Beans");
            add(ModItems.PEAS.get(), "Pea Pod");
            add(ModItems.SPINACH_SEEDS.get(), "Spinach Seeds");
            add(ModItems.ZUCCHINI_SEEDS.get(), "Zucchini Seeds");
            add(ModItems.GRILLED_ZUCCHINI.get(), "Grilled Zucchini");
            add(ModItems.RAW_ZUCCHINI_JEON.get(), "Raw Zucchini Jeon");
            add(ModItems.ZUCCHINI_JEON.get(), "Zucchini Jeon");
            add(ModItems.SPINACH_SOUP.get(), "Spinach Doenjang Soup");
            add(ModItems.SPINACH_CURRY.get(), "Spinach Curry");
            add(ModItems.RED_BEAN_PASTE.get(), "Sweet Red Bean Paste");
            add(ModItems.RED_BEAN_PORRIDGE.get(), "Red Bean Porridge");
            add(ModItems.RAW_RED_BEAN_BUN.get(), "Raw Red Bean Bun");
            add(ModItems.RED_BEAN_BUN.get(), "Red Bean Bun");
            add(ModItems.RAW_BUNGEOPPANG.get(), "Raw Bungeoppang");
            add(ModItems.BUNGEOPPANG.get(), "Bungeoppang");
            add(ModItems.PATBINGSU.get(), "Patbingsu");
            add(ModItems.PEA_SOUP.get(), "Pea Soup");
            add(ModBlocks.SPINACH_CROP.get(), "Spinach Plant");
            add(ModBlocks.WILD_SPINACH.get(), "Wild Spinach");
            add(ModBlocks.SPINACH_CRATE.get(), "Spinach Crate");
            add(ModBlocks.ZUCCHINI_CROP.get(), "Zucchini Plant");
            add(ModBlocks.WILD_ZUCCHINI.get(), "Wild Zucchini");
            add(ModBlocks.ZUCCHINI_CRATE.get(), "Zucchini Crate");
            add(ModBlocks.RED_BEAN_CROP.get(), "Red Bean Plant");
            add(ModBlocks.WILD_RED_BEAN.get(), "Wild Red Beans");
            add(ModBlocks.RED_BEAN_BAG.get(), "Red Bean Bag");
            add(ModBlocks.PEAS_CROP.get(), "Pea Plant");
            add(ModBlocks.WILD_PEAS.get(), "Wild Peas");
            add(ModBlocks.PEAS_CRATE.get(), "Pea Crate");
            add(ModItems.LETTUCE.get(), "Lettuce");
            add(ModItems.BELL_PEPPER.get(), "Bell Pepper");
            add(ModItems.BROCCOLI.get(), "Broccoli");
            add(ModItems.OATS.get(), "Oats");
            add(ModItems.PINEAPPLE.get(), "Pineapple");
            add(ModItems.RASPBERRY.get(), "Raspberry");
            add(ModItems.LETTUCE_SEEDS.get(), "Lettuce Seeds");
            add(ModItems.BELL_PEPPER_SEEDS.get(), "Bell Pepper Seeds");
            add(ModItems.BROCCOLI_SEEDS.get(), "Broccoli Seeds");
            add(ModItems.CAESAR_SALAD.get(), "Caesar Salad");
            add(ModItems.BLT_SANDWICH.get(), "BLT Sandwich");
            add(ModItems.PORK_SSAM.get(), "Pork Belly Ssam");
            add(ModItems.RAW_STUFFED_BELL_PEPPER.get(), "Raw Stuffed Bell Pepper");
            add(ModItems.STUFFED_BELL_PEPPER.get(), "Stuffed Bell Pepper");
            add(ModItems.BROCCOLI_CHEESE_SOUP.get(), "Broccoli Cheese Soup");
            add(ModItems.OATMEAL.get(), "Oatmeal");
            add(ModItems.RAW_OATMEAL_COOKIE.get(), "Raw Oatmeal Cookie");
            add(ModItems.OATMEAL_COOKIE.get(), "Oatmeal Cookie");
            add(ModItems.PINEAPPLE_JUICE.get(), "Pineapple Juice");
            add(ModItems.PINEAPPLE_FRIED_RICE.get(), "Pineapple Fried Rice");
            add(ModItems.RAW_HAWAIIAN_PIZZA.get(), "Raw Hawaiian Pizza");
            add(ModItems.HAWAIIAN_PIZZA_SLICE.get(), "Hawaiian Pizza Slice");
            add(ModItems.RASPBERRY_JAM.get(), "Raspberry Jam");
            add(ModItems.RASPBERRY_TART.get(), "Raspberry Tart");
            add(ModBlocks.HAWAIIAN_PIZZA.get(), "Hawaiian Pizza");
            add(ModBlocks.LETTUCE_CROP.get(), "Lettuce Plant");
            add(ModBlocks.WILD_LETTUCE.get(), "Wild Lettuce");
            add(ModBlocks.LETTUCE_CRATE.get(), "Lettuce Crate");
            add(ModBlocks.BELL_PEPPER_CROP.get(), "Bell Pepper Plant");
            add(ModBlocks.WILD_BELL_PEPPER.get(), "Wild Bell Pepper");
            add(ModBlocks.BELL_PEPPER_CRATE.get(), "Bell Pepper Crate");
            add(ModBlocks.BROCCOLI_CROP.get(), "Broccoli Plant");
            add(ModBlocks.WILD_BROCCOLI.get(), "Wild Broccoli");
            add(ModBlocks.BROCCOLI_CRATE.get(), "Broccoli Crate");
            add(ModBlocks.OATS_CROP.get(), "Oat Plant");
            add(ModBlocks.WILD_OATS.get(), "Wild Oats");
            add(ModBlocks.OATS_BAG.get(), "Oat Bag");
            add(ModBlocks.PINEAPPLE_CROP.get(), "Pineapple Plant");
            add(ModBlocks.WILD_PINEAPPLE.get(), "Wild Pineapple");
            add(ModBlocks.PINEAPPLE_CRATE.get(), "Pineapple Crate");
            add(ModBlocks.RASPBERRY_CROP.get(), "Raspberry Bush");
            add(ModBlocks.WILD_RASPBERRY.get(), "Wild Raspberry");
            add(ModBlocks.RASPBERRY_CRATE.get(), "Raspberry Crate");
            add(ModItems.TURNIP.get(), "Turnip");
            add(ModItems.CAULIFLOWER.get(), "Cauliflower");
            add(ModItems.ASPARAGUS.get(), "Asparagus");
            add(ModItems.CELERY.get(), "Celery");
            add(ModItems.RYE.get(), "Rye");
            add(ModItems.BLACKBERRY.get(), "Blackberry");
            add(ModItems.TURNIP_SEEDS.get(), "Turnip Seeds");
            add(ModItems.CAULIFLOWER_SEEDS.get(), "Cauliflower Seeds");
            add(ModItems.ASPARAGUS_SEEDS.get(), "Asparagus Seeds");
            add(ModItems.CELERY_SEEDS.get(), "Celery Seeds");
            add(ModItems.RYE_FLOUR.get(), "Rye Flour");
            add(ModItems.RAW_RYE_BREAD.get(), "Raw Rye Bread");
            add(ModItems.RYE_BREAD.get(), "Rye Bread");
            add(ModItems.PASTRAMI_SANDWICH.get(), "Pastrami Sandwich");
            add(ModItems.POT_AU_FEU.get(), "Pot-au-Feu");
            add(ModItems.MINESTRONE.get(), "Minestrone");
            add(ModItems.RAW_CAULIFLOWER_GRATIN.get(), "Raw Cauliflower Gratin");
            add(ModItems.CAULIFLOWER_GRATIN.get(), "Cauliflower Gratin");
            add(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get(), "Raw Bacon-Wrapped Asparagus");
            add(ModItems.BACON_WRAPPED_ASPARAGUS.get(), "Bacon-Wrapped Asparagus");
            add(ModItems.BLACKBERRY_JAM.get(), "Blackberry Jam");
            add(ModItems.RAW_BLACKBERRY_COBBLER.get(), "Raw Blackberry Cobbler");
            add(ModItems.BLACKBERRY_COBBLER.get(), "Blackberry Cobbler");
            add(ModBlocks.TURNIP_CROP.get(), "Turnip Plant");
            add(ModBlocks.WILD_TURNIP.get(), "Wild Turnip");
            add(ModBlocks.TURNIP_CRATE.get(), "Turnip Crate");
            add(ModBlocks.CAULIFLOWER_CROP.get(), "Cauliflower Plant");
            add(ModBlocks.WILD_CAULIFLOWER.get(), "Wild Cauliflower");
            add(ModBlocks.CAULIFLOWER_CRATE.get(), "Cauliflower Crate");
            add(ModBlocks.ASPARAGUS_CROP.get(), "Asparagus Plant");
            add(ModBlocks.WILD_ASPARAGUS.get(), "Wild Asparagus");
            add(ModBlocks.ASPARAGUS_CRATE.get(), "Asparagus Crate");
            add(ModBlocks.CELERY_CROP.get(), "Celery Plant");
            add(ModBlocks.WILD_CELERY.get(), "Wild Celery");
            add(ModBlocks.CELERY_CRATE.get(), "Celery Crate");
            add(ModBlocks.RYE_CROP.get(), "Rye Plant");
            add(ModBlocks.WILD_RYE.get(), "Wild Rye");
            add(ModBlocks.RYE_BAG.get(), "Rye Bag");
            add(ModBlocks.BLACKBERRY_CROP.get(), "Blackberry Bush");
            add(ModBlocks.WILD_BLACKBERRY.get(), "Wild Blackberry");
            add(ModBlocks.BLACKBERRY_CRATE.get(), "Blackberry Crate");
            add(ModItems.ROSEMARY.get(), "Rosemary");
            add(ModItems.THYME.get(), "Thyme");
            add(ModItems.PARSLEY.get(), "Parsley");
            add(ModItems.OREGANO.get(), "Oregano");
            add(ModItems.SAFFRON.get(), "Saffron");
            add(ModItems.LAVENDER.get(), "Lavender");
            add(ModItems.THYME_SEEDS.get(), "Thyme Seeds");
            add(ModItems.PARSLEY_SEEDS.get(), "Parsley Seeds");
            add(ModItems.OREGANO_SEEDS.get(), "Oregano Seeds");
            add(ModItems.SAFFRON_BULB.get(), "Saffron Bulb");
            add(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get(), "Raw Rosemary Lamb Chops");
            add(ModItems.ROSEMARY_LAMB_CHOPS.get(), "Rosemary Lamb Chops");
            add(ModItems.CREAM_OF_MUSHROOM_SOUP.get(), "Cream of Mushroom Soup");
            add(ModItems.AGLIO_E_OLIO.get(), "Aglio e Olio");
            add(ModItems.GREEK_SALAD.get(), "Greek Salad");
            add(ModItems.PAELLA.get(), "Paella");
            add(ModItems.RAW_LAVENDER_SHORTBREAD.get(), "Raw Lavender Shortbread");
            add(ModItems.LAVENDER_SHORTBREAD.get(), "Lavender Shortbread");
            add(ModItems.LAVENDER_TEA.get(), "Lavender Tea");
            add(ModBlocks.ROSEMARY_CROP.get(), "Rosemary Plant");
            add(ModBlocks.WILD_ROSEMARY.get(), "Wild Rosemary");
            add(ModBlocks.ROSEMARY_CRATE.get(), "Rosemary Crate");
            add(ModBlocks.THYME_CROP.get(), "Thyme Plant");
            add(ModBlocks.WILD_THYME.get(), "Wild Thyme");
            add(ModBlocks.THYME_CRATE.get(), "Thyme Crate");
            add(ModBlocks.PARSLEY_CROP.get(), "Parsley Plant");
            add(ModBlocks.WILD_PARSLEY.get(), "Wild Parsley");
            add(ModBlocks.PARSLEY_CRATE.get(), "Parsley Crate");
            add(ModBlocks.OREGANO_CROP.get(), "Oregano Plant");
            add(ModBlocks.WILD_OREGANO.get(), "Wild Oregano");
            add(ModBlocks.OREGANO_CRATE.get(), "Oregano Crate");
            add(ModBlocks.SAFFRON_CROP.get(), "Saffron Plant");
            add(ModBlocks.WILD_SAFFRON.get(), "Wild Saffron");
            add(ModBlocks.SAFFRON_CRATE.get(), "Saffron Crate");
            add(ModBlocks.LAVENDER_CROP.get(), "Lavender Plant");
            add(ModBlocks.WILD_LAVENDER.get(), "Wild Lavender");
            add(ModBlocks.LAVENDER_CRATE.get(), "Lavender Crate");
            add(ModItems.LIME.get(), "Lime");
            add(ModItems.PLUM.get(), "Plum");
            add(ModItems.PERSIMMON.get(), "Persimmon");
            add(ModItems.POMEGRANATE.get(), "Pomegranate");
            add(ModItems.DRIED_PERSIMMON.get(), "Dried Persimmon");
            add(ModItems.POMEGRANATE_JUICE.get(), "Pomegranate Juice");
            add(ModItems.PLUM_JAM.get(), "Plum Jam");
            add(ModItems.PAD_THAI.get(), "Pad Thai");
            add(ModItems.CEVICHE.get(), "Ceviche");
            add(ModItems.POMEGRANATE_CHICKEN.get(), "Pomegranate Chicken");
            add(ModBlocks.LIME_LEAVES.get(), "Lime Leaves");
            add(ModBlocks.LIME_SAPLING.get(), "Lime Sapling");
            add(ModBlocks.LIME_CRATE.get(), "Lime Crate");
            add(ModBlocks.PLUM_LEAVES.get(), "Plum Leaves");
            add(ModBlocks.PLUM_SAPLING.get(), "Plum Sapling");
            add(ModBlocks.PLUM_CRATE.get(), "Plum Crate");
            add(ModBlocks.PERSIMMON_LEAVES.get(), "Persimmon Leaves");
            add(ModBlocks.PERSIMMON_SAPLING.get(), "Persimmon Sapling");
            add(ModBlocks.PERSIMMON_CRATE.get(), "Persimmon Crate");
            add(ModBlocks.POMEGRANATE_LEAVES.get(), "Pomegranate Leaves");
            add(ModBlocks.POMEGRANATE_SAPLING.get(), "Pomegranate Sapling");
            add(ModBlocks.POMEGRANATE_CRATE.get(), "Pomegranate Crate");
            add(ModItems.LOTUS_ROOT.get(), "Lotus Root");
            add(ModItems.CRANBERRY.get(), "Cranberry");
            add(ModItems.BRAISED_LOTUS_ROOT.get(), "Braised Lotus Root");
            add(ModItems.LOTUS_ROOT_CHIPS.get(), "Lotus Root Chips");
            add(ModItems.CRANBERRY_JUICE.get(), "Cranberry Juice");
            add(ModItems.CRANBERRY_JAM.get(), "Cranberry Jam");
            add(ModItems.RAW_CRANBERRY_SCONE.get(), "Raw Cranberry Scone");
            add(ModItems.CRANBERRY_SCONE.get(), "Cranberry Scone");
            add(ModItems.CRANBERRY_CHICKEN.get(), "Cranberry Chicken");
            add(ModBlocks.LOTUS_ROOT_CROP.get(), "Lotus Root Crop");
            add(ModBlocks.WILD_LOTUS_ROOT.get(), "Wild Lotus Root");
            add(ModBlocks.LOTUS_ROOT_CRATE.get(), "Lotus Root Crate");
            add(ModBlocks.CRANBERRY_CROP.get(), "Cranberry Bush");
            add(ModBlocks.WILD_CRANBERRY.get(), "Wild Cranberry");
            add(ModBlocks.CRANBERRY_CRATE.get(), "Cranberry Crate");
            add(ModItems.MANGO.get(), "Mango");
            add(ModItems.ALMOND.get(), "Almond");
            add(ModItems.WALNUT.get(), "Walnut");
            add(ModItems.CHESTNUT.get(), "Chestnut");
            add(ModItems.MANGO_JUICE.get(), "Mango Juice");
            add(ModItems.MANGO_STICKY_RICE.get(), "Mango Sticky Rice");
            add(ModItems.RAW_ALMOND_COOKIE.get(), "Raw Almond Cookie");
            add(ModItems.ALMOND_COOKIE.get(), "Almond Cookie");
            add(ModItems.RAW_WALNUT_PASTRY.get(), "Raw Walnut Pastry");
            add(ModItems.WALNUT_PASTRY.get(), "Walnut Pastry");
            add(ModItems.ROASTED_CHESTNUTS.get(), "Roasted Chestnuts");
            add(ModItems.CHESTNUT_RICE.get(), "Chestnut Rice");
            add(ModBlocks.MANGO_LEAVES.get(), "Mango Leaves");
            add(ModBlocks.MANGO_SAPLING.get(), "Mango Sapling");
            add(ModBlocks.MANGO_CRATE.get(), "Mango Crate");
            add(ModBlocks.ALMOND_LEAVES.get(), "Almond Leaves");
            add(ModBlocks.ALMOND_SAPLING.get(), "Almond Sapling");
            add(ModBlocks.ALMOND_CRATE.get(), "Almond Crate");
            add(ModBlocks.WALNUT_LEAVES.get(), "Walnut Leaves");
            add(ModBlocks.WALNUT_SAPLING.get(), "Walnut Sapling");
            add(ModBlocks.WALNUT_CRATE.get(), "Walnut Crate");
            add(ModBlocks.CHESTNUT_LEAVES.get(), "Chestnut Leaves");
            add(ModBlocks.CHESTNUT_SAPLING.get(), "Chestnut Sapling");
            add(ModBlocks.CHESTNUT_CRATE.get(), "Chestnut Crate");
            add(ModItems.BANANA.get(), "Banana");
            add(ModItems.COCONUT.get(), "Coconut");
            add(ModItems.KIWI.get(), "Kiwi");
            add(ModItems.KIWI_SEEDS.get(), "Kiwi Seeds");
            add(ModItems.BAMBOO_SHOOT.get(), "Bamboo Shoot");
            add(ModItems.SUNFLOWER_SEEDS.get(), "Sunflower Seeds");
            add(ModItems.MUSKMELON_SLICE.get(), "Muskmelon Slice");
            add(ModItems.MUSKMELON_SEEDS.get(), "Muskmelon Seeds");
            add(ModItems.BANANA_MILK.get(), "Banana Milk");
            add(ModItems.RAW_BANANA_BREAD.get(), "Raw Banana Bread");
            add(ModItems.BANANA_BREAD.get(), "Banana Bread");
            add(ModItems.COCONUT_MILK.get(), "Coconut Milk");
            add(ModItems.GREEN_CURRY.get(), "Green Curry");
            add(ModItems.KIWI_JUICE.get(), "Kiwi Juice");
            add(ModItems.BAMBOO_SHOOT_RICE.get(), "Bamboo Shoot Rice");
            add(ModItems.ROASTED_SUNFLOWER_SEEDS.get(), "Roasted Sunflower Seeds");
            add(ModItems.SUNFLOWER_OIL.get(), "Sunflower Oil");
            add(ModItems.MUSKMELON_JUICE.get(), "Muskmelon Juice");
            add(ModItems.RAW_MELON_BREAD.get(), "Raw Melon Bread");
            add(ModItems.MELON_BREAD.get(), "Melon Bread");
            add(ModBlocks.BANANA_LEAVES.get(), "Banana Leaves");
            add(ModBlocks.BANANA_SAPLING.get(), "Banana Sapling");
            add(ModBlocks.BANANA_CRATE.get(), "Banana Crate");
            add(ModBlocks.COCONUT_LEAVES.get(), "Coconut Leaves");
            add(ModBlocks.COCONUT_SAPLING.get(), "Coconut Sapling");
            add(ModBlocks.COCONUT_CRATE.get(), "Coconut Crate");
            add(ModBlocks.KIWI_CROP.get(), "Kiwi Vine");
            add(ModBlocks.WILD_KIWI.get(), "Wild Kiwi");
            add(ModBlocks.KIWI_CRATE.get(), "Kiwi Crate");
            add(ModBlocks.BAMBOO_SHOOT_CROP.get(), "Bamboo Shoot Crop");
            add(ModBlocks.WILD_BAMBOO_SHOOT.get(), "Wild Bamboo Shoots");
            add(ModBlocks.BAMBOO_SHOOT_CRATE.get(), "Bamboo Shoot Crate");
            add(ModBlocks.SUNFLOWER_SEEDS_CROP.get(), "Sunflower Crop");
            add(ModBlocks.WILD_SUNFLOWER_SEEDS.get(), "Wild Sunflower");
            add(ModBlocks.SUNFLOWER_SEEDS_BAG.get(), "Bag of Sunflower Seeds");
            add(ModBlocks.MUSKMELON.get(), "Muskmelon");
            add(ModBlocks.MUSKMELON_STEM.get(), "Muskmelon Stem");
            add(ModBlocks.ATTACHED_MUSKMELON_STEM.get(), "Attached Muskmelon Stem");
            add(ModItems.CINNAMON.get(), "Cinnamon");
            add(ModItems.VANILLA_POD.get(), "Vanilla Pod");
            add(ModItems.VANILLA_BEAN.get(), "Vanilla Bean");
            add(ModItems.RAW_CINNAMON_ROLL.get(), "Raw Cinnamon Roll");
            add(ModItems.CINNAMON_ROLL.get(), "Cinnamon Roll");
            add(ModItems.RAW_HOTTEOK.get(), "Raw Hotteok");
            add(ModItems.HOTTEOK.get(), "Hotteok");
            add(ModItems.EGG_DIPPED_BREAD.get(), "Egg-Dipped Bread");
            add(ModItems.FRENCH_TOAST.get(), "French Toast");
            add(ModItems.SUJEONGGWA.get(), "Sujeonggwa");
            add(ModItems.VANILLA_ICE_CREAM.get(), "Vanilla Ice Cream");
            add(ModItems.VANILLA_MILKSHAKE.get(), "Vanilla Milkshake");
            add(ModBlocks.CINNAMON_LOG.get(), "Cinnamon Log");
            add(ModBlocks.STRIPPED_CINNAMON_LOG.get(), "Stripped Cinnamon Log");
            add(ModBlocks.CINNAMON_LEAVES.get(), "Cinnamon Leaves");
            add(ModBlocks.CINNAMON_SAPLING.get(), "Cinnamon Sapling");
            add(ModBlocks.VANILLA_VINE.get(), "Vanilla Vine");
            add(ModBlocks.CINNAMON_CRATE.get(), "Cinnamon Crate");
            add(ModBlocks.VANILLA_BEAN_CRATE.get(), "Vanilla Bean Crate");
            add(ModItems.GREEN_PLUM.get(), "Green Plum");
            add(ModItems.SUGARED_GREEN_PLUMS.get(), "Sugared Green Plums");
            add(ModItems.GREEN_PLUM_SYRUP.get(), "Green Plum Syrup");
            add(ModItems.GREEN_PLUM_WINE.get(), "Green Plum Wine");
            add(ModItems.SPARKLING_MUST.get(), "Sparkling Must");
            add(ModItems.SPARKLING_WINE.get(), "Sparkling Wine");
            add(ModBlocks.GREEN_PLUM_LEAVES.get(), "Green Plum Leaves");
            add(ModBlocks.GREEN_PLUM_SAPLING.get(), "Green Plum Sapling");
            add(ModBlocks.GREEN_PLUM_CRATE.get(), "Green Plum Crate");
            add(ModItems.TOFU.get(), "Tofu");
            add(ModItems.MAPO_TOFU.get(), "Mapo Tofu");
            add(ModItems.SWEET_AND_SOUR_PORK.get(), "Sweet and Sour Pork");
            add(ModItems.MALATANG.get(), "Malatang");
            add(ModItems.ONIGIRI.get(), "Onigiri");
            add(ModItems.UDON.get(), "Udon");
            add(ModItems.RAMEN.get(), "Ramen");
            add(ModItems.BATTERED_PORK.get(), "Battered Pork");
            add(ModItems.TONKATSU.get(), "Tonkatsu");
            add(ModItems.KATSUDON.get(), "Katsudon");
            add(ModItems.BATTERED_TEMPURA.get(), "Battered Tempura");
            add(ModItems.TEMPURA.get(), "Tempura");

            add(ModItems.SOYBEAN.get(), "Soybean");
            add(ModBlocks.SOYBEAN_CROP.get(), "Soybean Crop");
            add(ModBlocks.WILD_SOYBEAN.get(), "Wild Soybean");

            add(ModItems.STRAWBERRY.get(), "Strawberry");
            add(ModItems.STRAWBERRY_SEEDS.get(), "Strawberry Seeds");
            add(ModBlocks.STRAWBERRY_CROP.get(), "Strawberry Crop");
            add(ModBlocks.WILD_STRAWBERRY.get(), "Wild Strawberry");

            add(ModItems.WHEAT_FLOUR.get(), "Wheat Flour");
            add(ModItems.CHILI_POWDER.get(), "Chili Powder");
            add(ModItems.ORANGE_JUICE.get(), "Orange Juice");
            add(ModItems.APPLE_JUICE.get(), "Apple Juice");
            add(ModItems.LEMON_JUICE.get(), "Lemon Juice");
            add(ModItems.PEACH_JUICE.get(), "Peach Juice");
            add(ModItems.PEAR_JUICE.get(), "Pear Juice");
            add(ModItems.CHERRY_PIE.get(), "Cherry Pie");
            add(ModItems.CHERRY_PIE_SLICE.get(), "Slice of Cherry Pie");
            add(ModItems.PEACH_COMPOTE.get(), "Peach Compote");
            add(ModItems.STEAMED_PEAR.get(), "Honey Steamed Pear");
            add(ModItems.SEASONED_NAPA_CABBAGE.get(), "Seasoned Napa Cabbage");
            add(ModItems.SEASONED_RADISH.get(), "Seasoned Radish");
            add(ModItems.KIMCHI.get(), "Kimchi");
            add(ModItems.KKAKDUGI.get(), "Kkakdugi");
            add(ModItems.PICKLING_CUCUMBERS.get(), "Pickling Cucumbers");
            add(ModItems.PICKLE.get(), "Pickle");
            add(ModBlocks.GRILL.get(), "Grill");
            add(ModItems.MARINATED_BEEF.get(), "Marinated Beef");
            add(ModItems.MARINATED_PORK.get(), "Gochujang Marinated Pork");
            add(ModItems.BULGOGI.get(), "Bulgogi");
            add(ModItems.WHIPPED_CREAM.get(), "Whipped Cream");
            add(ModItems.CHOCOLATE.get(), "Chocolate");
            add(ModItems.CARAMEL.get(), "Caramel");
            add(ModItems.RAW_CHOUX.get(), "Raw Choux");
            add(ModItems.CHOUX.get(), "Choux");
            add(ModItems.CREAM_PUFF.get(), "Cream Puff");
            add(ModItems.TIRAMISU.get(), "Tiramisu");
            add(ModItems.STRAWBERRY_SHORTCAKE.get(), "Strawberry Shortcake");
            add(ModItems.MILK_ICE_CREAM.get(), "Milk Ice Cream");
            add(ModItems.STRAWBERRY_ICE_CREAM.get(), "Strawberry Ice Cream");
            add(ModItems.CHOCOLATE_ICE_CREAM.get(), "Chocolate Ice Cream");
            add(ModItems.CAFE_MOCHA.get(), "Cafe Mocha");
            add(ModItems.CARAMEL_POPCORN.get(), "Caramel Popcorn");
            add(ModItems.KETCHUP.get(), "Ketchup");
            add(ModItems.MAYONNAISE.get(), "Mayonnaise");
            add(ModItems.RAW_SAUSAGE.get(), "Raw Sausage");
            add(ModItems.SAUSAGE.get(), "Sausage");
            add(ModItems.HOT_DOG.get(), "Hot Dog");
            add(ModItems.BATTERED_SAUSAGE.get(), "Battered Sausage");
            add(ModItems.CORN_DOG.get(), "Corn Dog");
            add(ModItems.POTATO_SALAD.get(), "Potato Salad");
            add(ModItems.OMURICE.get(), "Omurice");
            add(ModItems.CHICKEN_MAYO_RICE.get(), "Chicken Mayo Rice");
            add(ModItems.BUDAE_JJIGAE.get(), "Army Stew");
            add(ModItems.CORNMEAL.get(), "Cornmeal");
            add(ModItems.POTATO_STARCH.get(), "Potato Starch");
            add(ModItems.BARLEY_FLOUR.get(), "Barley Flour");
            add(ModItems.SOYBEAN_FLOUR.get(), "Soybean Flour");
            add(ModItems.HERB_POWDER.get(), "Herb Powder");
            add(ModItems.UDON_NOODLES.get(), "Udon Noodles");
            add(ModItems.RAMEN_NOODLES.get(), "Ramen Noodles");
            add(ModItems.SOMYEON.get(), "Somyeon");
            add(ModItems.YOGURT.get(), "Yogurt");
            add(ModItems.CONDENSED_MILK.get(), "Condensed Milk");
            add(ModItems.MOZZARELLA.get(), "Mozzarella");
            add(ModItems.CHEDDAR.get(), "Cheddar");
            add(ModItems.VANILLA_CREAM.get(), "Vanilla Cream");
            add(ModItems.COCOA_BUTTER.get(), "Cocoa Butter");
            add(ModItems.COOKIE_DOUGH.get(), "Cookie Dough");
            add(ModItems.FRUIT_PUREE.get(), "Fruit Puree");
            add(ModItems.CORN_OIL.get(), "Corn Oil");
            add(ModItems.PEANUT_OIL.get(), "Peanut Oil");
            add(ModItems.BARBECUE_SAUCE.get(), "Barbecue Sauce");
            add(ModItems.CHILI_SAUCE.get(), "Chili Sauce");
            add(ModItems.SALAMI.get(), "Salami");
            add(ModItems.SOY_MILK.get(), "Soy Milk");
            add(ModItems.FRIED_TOFU.get(), "Fried Tofu");
            add(ModItems.FRUIT_YOGURT.get(), "Fruit Yogurt");
            add(ModItems.CHEESEBURGER.get(), "Cheeseburger");
            add(ModItems.BARBECUE_RIBS.get(), "Barbecue Ribs");
            add(ModItems.YANGNYEOM_CHICKEN.get(), "Yangnyeom Chicken");
            add(ModItems.KONGGUKSU.get(), "Kongguksu");
            add(ModItems.YUBUCHOBAP.get(), "Inari Sushi");
            add(ModItems.INJEOLMI.get(), "Injeolmi");
            add(ModItems.BARLEY_CAKE.get(), "Barley Cake");
            add(ModItems.SEASONED_STEAK.get(), "Seasoned Steak");
            add(ModItems.GARLIC_BUTTER_STEAK.get(), "Garlic Butter Steak");
            add(ModItems.BATTERED_CHEESE.get(), "Battered Cheese");
            add(ModItems.CHEESE_STICKS.get(), "Cheese Sticks");
            add(ModItems.STRAWBERRY_MILKSHAKE.get(), "Strawberry Milkshake");
            add(ModItems.CHOCOLATE_MILKSHAKE.get(), "Chocolate Milkshake");
            add(ModItems.JEYUK.get(), "Jeyuk");
            add(ModBlocks.SMOKEHOUSE.get(), "Smokehouse");
            add(ModBlocks.BUTTER_CHURN.get(), "Butter Churn");
            add(ModBlocks.CHEESE_STATION.get(), "Cheese Making Station");
            add(ModBlocks.AGING_RACK.get(), "Aging Rack");
            add(ModItems.BUTTER.get(), "Butter");
            add(ModBlocks.FRESH_CHEESE_WHEEL.get(), "Fresh Cheese Wheel");
            add(ModBlocks.AGED_CHEESE_WHEEL.get(), "Aged Cheese Wheel");
            add(ModItems.CHEESE_SLICE.get(), "Cheese Slice");
            add(ModItems.CHEESE_SANDWICH.get(), "Cheese Sandwich");
            add(ModItems.GRILLED_CHEESE_SANDWICH.get(), "Grilled Cheese Sandwich");
            add(ModItems.RAW_CHEESE_PIZZA.get(), "Raw Cheese Pizza");
            add(ModBlocks.CHEESE_PIZZA.get(), "Cheese Pizza");
            add(ModItems.CHEESE_PIZZA_SLICE.get(), "Cheese Pizza Slice");
            add(ModItems.RAW_MUSHROOM_PIZZA.get(), "Raw Mushroom Pizza");
            add(ModBlocks.MUSHROOM_PIZZA.get(), "Mushroom Pizza");
            add(ModItems.MUSHROOM_PIZZA_SLICE.get(), "Mushroom Pizza Slice");
            add(ModItems.RAW_SMOKED_MEAT_PIZZA.get(), "Raw Smoked Meat Pizza");
            add(ModBlocks.SMOKED_MEAT_PIZZA.get(), "Smoked Meat Pizza");
            add(ModItems.SMOKED_MEAT_PIZZA_SLICE.get(), "Smoked Meat Pizza Slice");
            add(ModItems.BUTTER_POTATO.get(), "Butter Potato");
            add(ModBlocks.PASTA_MAKER.get(), "Pasta Maker");
            add(ModItems.RAW_NOODLES.get(), "Raw Noodles");
            add(ModItems.KALGUKSU.get(), "Kalguksu");
            add(ModItems.BIBIM_GUKSU.get(), "Bibim Guksu");
            add(ModItems.CREAM_PASTA.get(), "Cream Pasta");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making", "Pasta Making");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making.cutter.wide", "Wide cutter");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making.cutter.thin", "Thin cutter");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making.cranks", "%s cranks");
            add(GrowthConditions.CHARGE_KEY, "Soil charge %s/%s");
            add(GrowthConditions.NO_CHARGE_KEY, "Not growing: %s has run dry (needs a source within 4 blocks)");
            add(GrowthConditions.NETHER_GREENHOUSE_KEY, "Not growing: needs Nether Greenhouse Glass within %s blocks above outside the Nether");
            add(GrowthConditions.END_GREENHOUSE_KEY, "Not growing: needs End Greenhouse Glass within %s blocks above outside the End");
            add(GrowthConditions.NO_CRYSTAL_KEY, "Not growing: needs a charged End Energy Crystal within 4 blocks");
            add(ModBlocks.PRESERVING_JAR.get(), "Preserving Jar");
            add(ModItems.STRAWBERRY_JAM.get(), "Strawberry Jam");
            add(ModItems.CHERRY_JAM.get(), "Cherry Jam");
            add(ModItems.PEACH_JAM.get(), "Peach Jam");
            add(ModItems.GRAPE_JAM.get(), "Grape Jam");
            add(ModItems.ORANGE_MARMALADE.get(), "Orange Marmalade");
            add(ModItems.LEMON_CHEONG.get(), "Lemon Cheong");
            add(ModItems.JAM_TOAST.get(), "Jam Toast");
            add(ModItems.LEMON_TEA.get(), "Lemon Tea");
            add("jei." + FarmersElation.MOD_ID + ".preserving", "Preserving");
            add(ModItems.CHEESE_OMELETTE.get(), "Cheese Omelette");
            add(ModItems.CHEESE_TTEOKBOKKI.get(), "Cheese Tteokbokki");
            add("jei." + FarmersElation.MOD_ID + ".aging", "Aging");
            add("jei." + FarmersElation.MOD_ID + ".churning", "Churning");
            add("jei." + FarmersElation.MOD_ID + ".churning.churns", "%s strokes");
            add("jei." + FarmersElation.MOD_ID + ".cheese_making", "Cheese Making");
            add("jei." + FarmersElation.MOD_ID + ".culturing", "Culturing");
            add("jei." + FarmersElation.MOD_ID + ".composting", "Composting");
            add("jei." + FarmersElation.MOD_ID + ".honey_making", "Honey Making");
            add("jei." + FarmersElation.MOD_ID + ".chilling", "Chilling");
            add("jei." + FarmersElation.MOD_ID + ".chilling.ice", "Ice %s, %s s");
            add("jei." + FarmersElation.MOD_ID + ".bottling", "Bottling");
            add("jei." + FarmersElation.MOD_ID + ".wine_aging", "Wine Aging");
            add("jei." + FarmersElation.MOD_ID + ".wine_aging.days", "%s days in oak");
            add("jei." + FarmersElation.MOD_ID + ".info.compost_bin", "Right-click with anything a composter accepts until the bin is full (about 25 crops). Once it has rotted down into organic compost, right-click with an empty hand to take it out.");
            add("jei." + FarmersElation.MOD_ID + ".info.butter", "Pour a milk bucket into a Butter Churn, then right-click it with an empty hand to churn it into butter.");
            add("jei." + FarmersElation.MOD_ID + ".info.fresh_cheese_wheel", "Pour a milk bucket into a Cheese Making Station and add lemon juice. Once the milk has curdled, right-click with an empty hand to take the fresh cheese wheel. Age it on an Aging Rack to get an aged cheese wheel, which can be sliced with a knife.");
            add(ModBlocks.ROTISSERIE.get(), "Rotisserie");
            add(ModItems.SEASONED_WHOLE_CHICKEN.get(), "Seasoned Whole Chicken");
            add(ModItems.ROTISSERIE_CHICKEN.get(), "Rotisserie Chicken");
            add(ModItems.RAW_PORCHETTA.get(), "Raw Porchetta");
            add(ModItems.PORCHETTA.get(), "Porchetta");
            add(ModItems.RAW_KEBAB_MEAT.get(), "Raw Kebab Meat");
            add(ModItems.KEBAB_MEAT.get(), "Kebab Meat");
            add(ModItems.DONER_KEBAB.get(), "Doner Kebab");
            add("jei." + FarmersElation.MOD_ID + ".spit_roasting", "Spit Roasting");
            add(ModItems.SMOKED_SALMON.get(), "Smoked Salmon");
            add(ModItems.SMOKED_CHICKEN.get(), "Smoked Chicken");
            add(ModItems.SMOKED_BEEF.get(), "Smoked Brisket");
            add("jei." + FarmersElation.MOD_ID + ".smoking", "Smoking");
            add("jei." + FarmersElation.MOD_ID + ".grilling", "Grilling");
            add(ModItems.FRESH_MEJU.get(), "Fresh Meju");
            add(ModItems.MEJU.get(), "Meju");
            add(ModItems.DOENJANG.get(), "Doenjang");
            add(ModItems.GOCHUJANG_BASE.get(), "Gochujang Base");
            add(ModItems.GOCHUJANG.get(), "Gochujang");
            add(ModItems.SOY_SAUCE.get(), "Soy Sauce");
            add(ModItems.DOENJANG_JJIGAE.get(), "Doenjang Jjigae");
            add(ModItems.TTEOKBOKKI.get(), "Tteokbokki");
            add(ModItems.BIBIMBAP.get(), "Bibimbap");
            add(ModItems.SOY_SAUCE_EGG_RICE.get(), "Soy Sauce Egg Rice");
            add(ModItems.KIMBAP.get(), "Gimbap");
            add(ModItems.KIMCHI_JJIGAE.get(), "Kimchi Jjigae");
            add(ModItems.KIMCHI_FRIED_RICE.get(), "Kimchi Fried Rice");
            add(ModItems.GRAPE_JUICE.get(), "Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.RED_GRAPE.get()), "Red Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.WHITE_GRAPE.get()), "White Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.BLACK_GRAPE.get()), "Black Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.PINK_GRAPE.get()), "Pink Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.MUSCAT_GRAPE.get()), "Muscat Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.GOLDEN_GRAPE.get()), "Golden Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.FROST_GRAPE.get()), "Frost Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.WILD_GRAPE.get()), "Wild Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.CRIMSON_GRAPE.get()), "Crimson Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.SOUL_GRAPE.get()), "Soul Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.VOID_GRAPE.get()), "Void Grape Juice");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.STARLIGHT_GRAPE.get()), "Starlight Grape Juice");
            dragonWines("Young Dragon Wine", "Dragon Wine", "Bottle of Dragon Wine", "Glass of Dragon Wine");
            youngWines("Young Wine", "Young Red Wine", "Young White Wine", "Young Black Grape Wine", "Young Rosé Wine",
                    "Young Muscat Wine", "Young Golden Wine", "Young Ice Wine", "Young Wild Grape Wine",
                    "Young Crimson Wine", "Young Soul Wine", "Young Void Wine",
                    "Young Starlight Wine");
            add(ModItems.YEAST.get(), "Yeast");
            agedWines("Wine", "Red Wine", "White Wine", "Black Grape Wine", "Rosé Wine", "Muscat Wine", "Golden Wine",
                    "Ice Wine", "Wild Grape Wine", "Crimson Wine", "Soul Wine", "Void Wine", "Starlight Wine");
            bottledWines("Bottle of Wine", "Bottle of Red Wine", "Bottle of White Wine", "Bottle of Black Grape Wine",
                    "Bottle of Rosé Wine", "Bottle of Muscat Wine", "Bottle of Golden Wine", "Bottle of Ice Wine",
                    "Bottle of Wild Grape Wine", "Bottle of Crimson Wine", "Bottle of Soul Wine",
                    "Bottle of Void Wine", "Bottle of Starlight Wine");
            add(ModItems.EMPTY_WINE_BOTTLE.get(), "Empty Wine Bottle");
            add(ModItems.CORK.get(), "Cork");
            add(ModBlocks.APPLE_LEAVES.get(), "Apple Leaves");
            add(ModBlocks.APPLE_SAPLING.get(), "Apple Sapling");
            add(ModItems.ORANGE.get(), "Orange");
            add(ModBlocks.ORANGE_LEAVES.get(), "Orange Leaves");
            add(ModBlocks.ORANGE_SAPLING.get(), "Orange Sapling");
            add(ModItems.OLIVE.get(), "Olive");
            add(ModBlocks.OLIVE_LEAVES.get(), "Olive Leaves");
            add(ModBlocks.OLIVE_SAPLING.get(), "Olive Sapling");
            add(ModItems.LEMON.get(), "Lemon");
            add(ModBlocks.LEMON_LEAVES.get(), "Lemon Leaves");
            add(ModBlocks.LEMON_SAPLING.get(), "Lemon Sapling");
            add(ModItems.PEACH.get(), "Peach");
            add(ModBlocks.PEACH_LEAVES.get(), "Peach Leaves");
            add(ModBlocks.PEACH_SAPLING.get(), "Peach Sapling");
            add(ModItems.PEAR.get(), "Pear");
            add(ModBlocks.PEAR_LEAVES.get(), "Pear Leaves");
            add(ModBlocks.PEAR_SAPLING.get(), "Pear Sapling");
            // 바닐라 벚나무(Cherry Leaves/Sapling)와 겹치지 않게 Sweet Cherry.
            add(ModItems.CHERRY.get(), "Cherry");
            add(ModBlocks.CHERRY_LEAVES.get(), "Sweet Cherry Leaves");
            add(ModBlocks.CHERRY_SAPLING.get(), "Sweet Cherry Sapling");
            add(ModItems.OLIVE_OIL.get(), "Olive Oil");
            add(ModItems.POTATO_SLICES.get(), "Potato Slices");
            add(ModItems.FRENCH_FRIES.get(), "French Fries");
            add(ModItems.BATTERED_CHICKEN.get(), "Battered Chicken");
            add(ModItems.BATTERED_ONION.get(), "Battered Onion");
            add(ModItems.FRIED_CHICKEN.get(), "Fried Chicken");
            add(ModItems.ONION_RINGS.get(), "Onion Rings");
            add(ModItems.DONUT.get(), "Donut");
            add(ModItems.POPCORN.get(), "Popcorn");
            add(ModItems.RAW_DUMPLING.get(), "Raw Dumpling");
            add(ModItems.STEAMED_DUMPLING.get(), "Steamed Dumpling");
            add(ModItems.STEAMED_BUN.get(), "Steamed Bun");
            add(ModItems.STEAMED_CORN.get(), "Steamed Corn");
            add(ModItems.RICE_CAKE.get(), "Rice Cake");
            add(ModBlocks.MILLSTONE.get(), "Millstone");
            add(ModBlocks.KNEADING_BOARD.get(), "Kneading Board");
            add(ModBlocks.GRAPE_TRELLIS.get(), "Grape Trellis");
            add(ModBlocks.IRON_TRELLIS.get(), "Iron Trellis");
            add(ModBlocks.RED_GRAPE_BUSH.get(), "Red Grape Bush");
            add(ModBlocks.WHITE_GRAPE_BUSH.get(), "White Grape Bush");
            add(ModBlocks.BLACK_GRAPE_BUSH.get(), "Black Grape Bush");
            add(ModBlocks.PINK_GRAPE_BUSH.get(), "Pink Grape Bush");
            add(ModBlocks.MUSCAT_GRAPE_BUSH.get(), "Muscat Grape Bush");
            add(ModBlocks.GOLDEN_GRAPE_BUSH.get(), "Golden Grape Bush");
            add(ModBlocks.FROST_GRAPE_BUSH.get(), "Frost Grape Bush");
            add(ModBlocks.WILD_GRAPE_BUSH.get(), "Wild Grape Bush");
            add(ModBlocks.CRIMSON_GRAPE_BUSH.get(), "Crimson Grape Bush");
            add(ModBlocks.SOUL_GRAPE_BUSH.get(), "Soul Grape Bush");
            add(ModBlocks.VOID_GRAPE_BUSH.get(), "Void Grape Bush");
            add(ModBlocks.STARLIGHT_GRAPE_BUSH.get(), "Starlight Grape Bush");
            add(ModItems.RED_GRAPE.get(), "Red Grapes");
            add(ModBlocks.RED_GRAPE_VINE.get(), "Red Grape Vine");
            add(ModItems.WHITE_GRAPE.get(), "White Grapes");
            add(ModBlocks.WHITE_GRAPE_VINE.get(), "White Grape Vine");
            add(ModItems.BLACK_GRAPE.get(), "Black Grapes");
            add(ModBlocks.BLACK_GRAPE_VINE.get(), "Black Grape Vine");
            add(ModItems.PINK_GRAPE.get(), "Pink Grapes");
            add(ModBlocks.PINK_GRAPE_VINE.get(), "Pink Grape Vine");
            add(ModItems.MUSCAT_GRAPE.get(), "Muscat Grapes");
            add(ModBlocks.MUSCAT_GRAPE_VINE.get(), "Muscat Grape Vine");
            add(ModItems.GOLDEN_GRAPE.get(), "Golden Grapes");
            add(ModBlocks.GOLDEN_GRAPE_VINE.get(), "Golden Grape Vine");
            add(ModItems.FROST_GRAPE.get(), "Frost Grapes");
            add(ModBlocks.FROST_GRAPE_VINE.get(), "Frost Grape Vine");
            add(ModItems.WILD_GRAPE.get(), "Wild Grapes");
            add(ModBlocks.WILD_GRAPE_VINE.get(), "Wild Grape Vine");
            add(ModItems.CRIMSON_GRAPE.get(), "Crimson Grapes");
            add(ModBlocks.CRIMSON_GRAPE_VINE.get(), "Crimson Grape Vine");
            add(ModItems.SOUL_GRAPE.get(), "Soul Grapes");
            add(ModBlocks.SOUL_GRAPE_VINE.get(), "Soul Grape Vine");
            add(ModItems.VOID_GRAPE.get(), "Void Grapes");
            add(ModBlocks.VOID_GRAPE_VINE.get(), "Void Grape Vine");
            add(ModItems.STARLIGHT_GRAPE.get(), "Starlight Grapes");
            add(ModBlocks.STARLIGHT_GRAPE_VINE.get(), "Starlight Grape Vine");
            add(ModBlocks.VOLCANIC_SOIL.get(), "Volcanic Soil");
            add(ModBlocks.LAVA_IRRIGATION_CHANNEL.get(), "Lava Irrigation Channel");
            add(ModBlocks.END_SOIL.get(), "End Soil");
            add(ModBlocks.RICH_BASALT.get(), "Rich Basalt");
            add(ModBlocks.RICH_VOLCANIC_SOIL.get(), "Rich Volcanic Soil");
            add(ModBlocks.CRIMSON_FARMLAND.get(), "Crimson Farmland");
            add(ModBlocks.WARPED_FARMLAND.get(), "Warped Farmland");
            add(ModBlocks.RICH_SOUL_SOIL.get(), "Rich Soul Soil");
            add(ModBlocks.ASH_COMPOST.get(), "Ash Compost");
            add(ModBlocks.NETHER_GREENHOUSE_GLASS.get(), "Nether Greenhouse Glass");
            add(ModItems.MAGMA_FERTILIZER.get(), "Magma Fertilizer");
            add(ModItems.SOUL_FERTILIZER.get(), "Soul Fertilizer");
            add(ModItems.VOID_FERTILIZER.get(), "Void Fertilizer");
            add(ModBlocks.END_GREENHOUSE_GLASS.get(), "End Greenhouse Glass");
            add(ModBlocks.END_ENERGY_CRYSTAL.get(), "End Energy Crystal");
            add(ModBlocks.RICH_END_STONE.get(), "Rich End Stone");
            add(ModBlocks.RICH_END_SOIL.get(), "Rich End Soil");
            add(ModBlocks.VOID_FARMLAND.get(), "Void Farmland");
            add(ModBlocks.STARLIGHT_FARMLAND.get(), "Starlight Farmland");
            add(ModBlocks.CHORUS_COMPOST.get(), "Chorus Compost");
            add(ModBlocks.STARLIGHT_LANTERN.get(), "Starlight Lantern");
            add(ModItems.STARLIGHT_FERTILIZER.get(), "Starlight Fertilizer");
            add(ModItems.VOID_POTATO.get(), "Void Potato");
            add(ModItems.BAKED_VOID_POTATO.get(), "Baked Void Potato");
            add(ModItems.VOID_POTATO_SOUP.get(), "Void Potato Soup");
            add(ModItems.FLAME_PEPPER_STEW.get(), "Flame Pepper Stew");
            add(ModItems.BAKED_ASH_POTATO.get(), "Baked Ash Potato");
            add(ModItems.ASH_BREAD.get(), "Ash Bread");
            add(ModItems.MAGMA_TOMATO_PASTA.get(), "Magma Tomato Pasta");
            add(ModItems.INFERNAL_SPICY_STEW.get(), "Infernal Spicy Stew");
            add(ModItems.WINE_BRAISED_BEEF_BLOCK.get(), "Wine-Braised Beef");
            add(ModItems.WINE_BRAISED_BEEF.get(), "Bowl of Wine-Braised Beef");
            add(ModItems.CHEESE_PLATTER_BLOCK.get(), "Cheese Platter");
            add(ModItems.CHEESE_PLATTER.get(), "Cheese Platter Serving");
            add(ModItems.SEAFOOD_PLATTER_BLOCK.get(), "Seafood Platter");
            add(ModItems.SEAFOOD_PLATTER.get(), "Bowl of Seafood Platter");
            add(ModItems.RAW_ROAST_PIG.get(), "Prepared Whole Pig");
            add(ModItems.ROAST_PIG_BLOCK.get(), "Whole Roast Pig");
            add(ModItems.ROAST_PIG.get(), "Bowl of Roast Pig");
            add(ModItems.IRON_SICKLE.get(), "Iron Sickle");
            add(ModItems.FRUIT_PICKER.get(), "Fruit Picker");
            add(ModBlocks.FERTILIZER_SPREADER.get(), "Fertilizer Spreader");
            add(ModBlocks.IRRIGATION_CHANNEL.get(), "Irrigation Channel");
            add(ModBlocks.COMPOST_BIN.get(), "Compost Bin");
            add(ModBlocks.SPRINKLER.get(), "Sprinkler");
            add(ModBlocks.SCARECROW.get(), "Scarecrow");
            add(ModItems.SEED_POUCH.get(), "Seed Pouch");
            add(me.moonscenty.farmerselation.item.PouchItem.CONTENTS_KEY, "%1$s: %2$s/%3$s");
            add(me.moonscenty.farmerselation.item.SeedPouchItem.EMPTY_KEY, "Empty (sneak and use to gather seeds)");
            add(ModItems.FERTILIZER_POUCH.get(), "Fertilizer Pouch");
            add(me.moonscenty.farmerselation.item.FertilizerPouchItem.EMPTY_KEY, "Empty (sneak and use to gather fertilizer)");
            add(ModBlocks.FERMENTATION_JAR.get(), "Fermentation Jar");
            add("jei." + FarmersElation.MOD_ID + ".jar_fermenting", "Jar Fermenting");
            add(ModBlocks.GARLIC_CRATE.get(), "Garlic Crate");
            add(ModBlocks.CHILI_PEPPER_CRATE.get(), "Chili Pepper Crate");
            add(ModBlocks.CORN_CRATE.get(), "Corn Crate");
            add(ModBlocks.STRAWBERRY_CRATE.get(), "Strawberry Crate");
            add(ModBlocks.ORANGE_CRATE.get(), "Orange Crate");
            add(ModBlocks.OLIVE_CRATE.get(), "Olive Crate");
            add(ModBlocks.FLAME_PEPPER_CRATE.get(), "Flame Pepper Crate");
            add(ModBlocks.MAGMA_TOMATO_CRATE.get(), "Magma Tomato Crate");
            add(ModBlocks.ASH_POTATO_CRATE.get(), "Ash Potato Crate");
            add(ModBlocks.GOLDEN_ROOT_CRATE.get(), "Golden Root Crate");
            add(ModBlocks.VOID_POTATO_CRATE.get(), "Void Potato Crate");
            add(ModBlocks.LEMON_CRATE.get(), "Lemon Crate");
            add(ModBlocks.NAPA_CABBAGE_CRATE.get(), "Napa Cabbage Crate");
            add(ModBlocks.RADISH_CRATE.get(), "Radish Crate");
            add(ModBlocks.GREEN_ONION_CRATE.get(), "Green Onion Crate");
            add(ModBlocks.GINGER_CRATE.get(), "Ginger Crate");
            add(ModBlocks.CUCUMBER_CRATE.get(), "Cucumber Crate");
            add(ModBlocks.HOPS_CRATE.get(), "Hops Crate");
            add(ModBlocks.DATE_CRATE.get(), "Date Crate");
            add(ModBlocks.DRAGON_FRUIT_CRATE.get(), "Dragon Fruit Crate");
            add(ModBlocks.FIG_CRATE.get(), "Fig Crate");
            add(ModBlocks.ALOE_CRATE.get(), "Aloe Crate");
            add(ModBlocks.DATE_BUNCH.get(), "Date Bunch");
            add(ModBlocks.DRIED_FIG_STRING.get(), "Dried Fig String");
            add(ModBlocks.GARLIC_BRAID.get(), "Garlic Braid");
            add(ModBlocks.CHILI_PEPPER_STRING.get(), "Chili Pepper String");
            add(ModBlocks.CORN_BUNCH.get(), "Corn Bunch");
            add(ModBlocks.DRIED_HOPS_BUNCH.get(), "Dried Hops Bunch");
            add(ModBlocks.FLAME_PEPPER_STRING.get(), "Flame Pepper String");
            add(ModBlocks.BLUE_FLAME_PEPPER_STRING.get(), "Blue Flame Pepper String");
            add(ModBlocks.ASH_WHEAT_BUNCH.get(), "Ash Wheat Bunch");
            add(ModBlocks.ENDER_PEPPER_STRING.get(), "Ender Pepper String");
            add(ModBlocks.GALAXY_MUSHROOM_STRING.get(), "Galaxy Mushroom String");
            add(ModBlocks.STARLIGHT_WHEAT_BUNCH.get(), "Starlight Wheat Bunch");
            add(ModBlocks.POTTED_ALOE.get(), "Potted Aloe");
            add(ModBlocks.PEACH_CRATE.get(), "Peach Crate");
            add(ModBlocks.PEAR_CRATE.get(), "Pear Crate");
            add(ModBlocks.CHERRY_CRATE.get(), "Cherry Crate");
            add(ModBlocks.BARLEY_BAG.get(), "Barley Bag");
            add(ModItems.GOLDEN_SICKLE.get(), "Golden Sickle");
            add(ModItems.DIAMOND_SICKLE.get(), "Diamond Sickle");
            add(ModItems.NETHERITE_SICKLE.get(), "Netherite Sickle");
            add(ModBlocks.VOID_POTATO_CROP.get(), "Void Potato Crop");
            add(ModBlocks.WILD_VOID_POTATO.get(), "Wild Void Potato");
            add(ModItems.CHORUS_TOMATO.get(), "Chorus Tomato");
            add(ModItems.CHORUS_TOMATO_SEEDS.get(), "Chorus Tomato Seeds");
            add(ModBlocks.CHORUS_TOMATO_CROP.get(), "Chorus Tomato Crop");
            add(ModBlocks.WILD_CHORUS_TOMATO.get(), "Wild Chorus Tomato");
            add(ModItems.MOONLIGHT_CARROT.get(), "Moonlight Carrot");
            add(ModBlocks.MOONLIGHT_CARROT_CROP.get(), "Moonlight Carrot Crop");
            add(ModBlocks.WILD_MOONLIGHT_CARROT.get(), "Wild Moonlight Carrot");
            add(ModItems.STARLIGHT_WHEAT.get(), "Starlight Wheat");
            add(ModItems.STARLIGHT_WHEAT_SEEDS.get(), "Starlight Wheat Seeds");
            add(ModBlocks.STARLIGHT_WHEAT_CROP.get(), "Starlight Wheat Crop");
            add(ModBlocks.WILD_STARLIGHT_WHEAT.get(), "Wild Starlight Wheat");
            add(ModItems.VOID_RICE.get(), "Void Rice");
            add(ModBlocks.VOID_RICE_CROP.get(), "Void Rice Crop");
            add(ModBlocks.WILD_VOID_RICE.get(), "Wild Void Rice");
            add(ModItems.ENDER_PEPPER.get(), "Ender Pepper");
            add(ModItems.ENDER_PEPPER_SEEDS.get(), "Ender Pepper Seeds");
            add(ModBlocks.ENDER_PEPPER_CROP.get(), "Ender Pepper Crop");
            add(ModBlocks.WILD_ENDER_PEPPER.get(), "Wild Ender Pepper");
            add(ModBlocks.CHORUS_TOMATO_CRATE.get(), "Chorus Tomato Crate");
            add(ModBlocks.MOONLIGHT_CARROT_CRATE.get(), "Moonlight Carrot Crate");
            add(ModBlocks.ENDER_PEPPER_CRATE.get(), "Ender Pepper Crate");
            add(ModBlocks.VOID_RICE_BAG.get(), "Void Rice Bag");
            add(ModItems.MOONLIGHT_BERRY.get(), "Moonlight Berry");
            add(ModBlocks.MOONLIGHT_BERRY_CROP.get(), "Moonlight Berry Bush");
            add(ModBlocks.WILD_MOONLIGHT_BERRY.get(), "Wild Moonlight Berry");
            add(ModItems.VOID_BERRY.get(), "Void Berry");
            add(ModBlocks.VOID_BERRY_CROP.get(), "Void Berry Bush");
            add(ModBlocks.WILD_VOID_BERRY.get(), "Wild Void Berry");
            add(ModItems.STARLIGHT_STRAWBERRY.get(), "Starlight Strawberry");
            add(ModItems.STARLIGHT_STRAWBERRY_SEEDS.get(), "Starlight Strawberry Seeds");
            add(ModBlocks.STARLIGHT_STRAWBERRY_CROP.get(), "Starlight Strawberry Crop");
            add(ModBlocks.WILD_STARLIGHT_STRAWBERRY.get(), "Wild Starlight Strawberry");
            add(ModItems.VOID_MUSHROOM.get(), "Void Mushroom");
            add(ModBlocks.VOID_MUSHROOM_CROP.get(), "Void Mushroom Colony");
            add(ModBlocks.WILD_VOID_MUSHROOM.get(), "Wild Void Mushroom");
            add(ModItems.GALAXY_MUSHROOM.get(), "Galaxy Mushroom");
            add(ModBlocks.GALAXY_MUSHROOM_CROP.get(), "Galaxy Mushroom Colony");
            add(ModBlocks.WILD_GALAXY_MUSHROOM.get(), "Wild Galaxy Mushroom");
            add(ModItems.STARFLOWER_HERB.get(), "Starflower Herb");
            add(ModBlocks.STARFLOWER_HERB_CROP.get(), "Starflower Herb Crop");
            add(ModBlocks.WILD_STARFLOWER_HERB.get(), "Wild Starflower Herb");
            add(ModBlocks.MOONLIGHT_BERRY_CRATE.get(), "Moonlight Berry Crate");
            add(ModBlocks.VOID_BERRY_CRATE.get(), "Void Berry Crate");
            add(ModBlocks.STARLIGHT_STRAWBERRY_CRATE.get(), "Starlight Strawberry Crate");
            add(ModBlocks.GRAVITY_PUMPKIN.get(), "Gravity Pumpkin");
            add(ModItems.GRAVITY_PUMPKIN_SLICE.get(), "Gravity Pumpkin Slice");
            add(ModItems.GRAVITY_PUMPKIN_SEEDS.get(), "Gravity Pumpkin Seeds");
            add(ModBlocks.GRAVITY_PUMPKIN_STEM.get(), "Gravity Pumpkin Stem");
            add(ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(), "Attached Gravity Pumpkin Stem");
            add(ModBlocks.STARLIGHT_MELON.get(), "Starlight Melon");
            add(ModItems.STARLIGHT_MELON_SLICE.get(), "Starlight Melon Slice");
            add(ModItems.STARLIGHT_MELON_SEEDS.get(), "Starlight Melon Seeds");
            add(ModBlocks.STARLIGHT_MELON_STEM.get(), "Starlight Melon Stem");
            add(ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get(), "Attached Starlight Melon Stem");
            add(ModItems.CRYSTAL_LOTUS_ROOT.get(), "Crystal Lotus Root");
            add(ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get(), "Crystal Lotus Root Crop");
            add(ModBlocks.WILD_CRYSTAL_LOTUS_ROOT.get(), "Wild Crystal Lotus Root");
            add(ModItems.DRAGON_BERRY.get(), "Dragon Berry");
            add(ModBlocks.DRAGON_BERRY_CROP.get(), "Dragon Berry Bush");
            add(ModBlocks.WILD_DRAGON_BERRY.get(), "Wild Dragon Berry");
            add(ModBlocks.CRYSTAL_LOTUS_ROOT_CRATE.get(), "Crystal Lotus Root Crate");
            add(ModBlocks.DRAGON_BERRY_CRATE.get(), "Dragon Berry Crate");
            add(ModItems.VOID_APPLE.get(), "Void Apple");
            add(ModItems.STARLIGHT_APPLE.get(), "Starlight Apple");
            add(ModBlocks.VOID_APPLE_SAPLING.get(), "Void Apple Sapling");
            add(ModBlocks.VOID_APPLE_LEAVES.get(), "Void Apple Leaves");
            add(ModBlocks.STARLIGHT_APPLE_SAPLING.get(), "Starlight Apple Sapling");
            add(ModBlocks.STARLIGHT_APPLE_LEAVES.get(), "Starlight Apple Leaves");
            add(ModBlocks.CRYSTAL_LOG.get(), "Crystal Log");
            add(ModBlocks.CRYSTAL_LEAVES.get(), "Crystal Leaves");
            add(ModBlocks.CRYSTAL_WOOD.get(), "Crystal Wood");
            add(ModBlocks.STRIPPED_CRYSTAL_LOG.get(), "Stripped Crystal Log");
            add(ModBlocks.STRIPPED_CRYSTAL_WOOD.get(), "Stripped Crystal Wood");
            add(ModBlocks.CRYSTAL_PLANKS.get(), "Crystal Planks");
            add(ModBlocks.CRYSTAL_STAIRS.get(), "Crystal Stairs");
            add(ModBlocks.CRYSTAL_SLAB.get(), "Crystal Slab");
            add(ModBlocks.CRYSTAL_FENCE.get(), "Crystal Fence");
            add(ModBlocks.CRYSTAL_FENCE_GATE.get(), "Crystal Fence Gate");
            add(ModBlocks.CRYSTAL_DOOR.get(), "Crystal Door");
            add(ModBlocks.CRYSTAL_TRAPDOOR.get(), "Crystal Trapdoor");
            add(ModBlocks.CRYSTAL_PRESSURE_PLATE.get(), "Crystal Pressure Plate");
            add(ModBlocks.CRYSTAL_BUTTON.get(), "Crystal Button");
            add(ModBlocks.CRYSTAL_SIGN.get(), "Crystal Sign");
            add(ModBlocks.CRYSTAL_HANGING_SIGN.get(), "Crystal Hanging Sign");
            add(ModItems.CRYSTAL_BOAT.get(), "Crystal Boat");
            add(ModItems.CRYSTAL_CHEST_BOAT.get(), "Crystal Boat with Chest");
            add(ModItems.STARLIGHT_FLOUR.get(), "Starlight Flour");
            add(ModItems.VOID_SUGAR.get(), "Void Sugar");
            add(ModItems.CHORUS_SYRUP.get(), "Chorus Syrup");
            add(ModItems.VOID_VINEGAR.get(), "Void Vinegar");
            add(ModItems.STARLIGHT_COOKING_OIL.get(), "Starlight Cooking Oil");
            add(ModItems.ENDER_SPICE.get(), "Ender Spice");
            add(ModItems.CRYSTAL_SALT.get(), "Crystal Salt");
            add(ModItems.VOID_YEAST.get(), "Void Yeast");
            add(ModItems.MOONLIGHT_JAM.get(), "Moonlight Jam");
            add(ModItems.DRAGON_JUICE.get(), "Dragon Juice");
            add(ModItems.STARLIGHT_CREAM.get(), "Starlight Cream");
            add(ModItems.VOID_MUSHROOM_STEW.get(), "Void Mushroom Stew");
            add(ModItems.GRAVITY_PUMPKIN_SOUP.get(), "Gravity Pumpkin Soup");
            add(ModItems.ENDER_PEPPER_FRIED_RICE.get(), "Ender Pepper Fried Rice");
            add(ModItems.CHORUS_FRUIT_SALAD.get(), "Chorus Fruit Salad");
            add(ModItems.VOID_POTATO_FRIES.get(), "Void Potato Fries");
            add(ModItems.RAW_STARLIGHT_CROISSANT.get(), "Raw Starlight Croissant");
            add(ModItems.STARLIGHT_CROISSANT.get(), "Starlight Croissant");
            add(ModItems.STARLIGHT_BERRY_PIE.get(), "Starlight Berry Pie");
            add(ModItems.STARLIGHT_BERRY_PIE_SLICE.get(), "Slice of Starlight Berry Pie");
            add(ModItems.GALAXY_CAKE.get(), "Galaxy Cake");
            add(ModItems.GALAXY_CAKE_SLICE.get(), "Slice of Galaxy Cake");
            add(ModItems.DRAGON_BERRY_TART.get(), "Dragon Berry Tart");
            add(ModItems.STARLIGHT_ICE_CREAM.get(), "Starlight Ice Cream");
            add(ModItems.VOID_ICE_CREAM.get(), "Void Ice Cream");
            add(ModItems.CHORUS_JELLY.get(), "Chorus Jelly");
            add(ModItems.END_SPECIAL_MEAL.get(), "End Special Set Meal");
            add(ModItems.CHORUS_TOMATO_PASTA.get(), "Chorus Tomato Pasta");
            add(ModItems.GALAXY_MUSHROOM_RISOTTO.get(), "Galaxy Mushroom Risotto");
            add(ModItems.CRYSTAL_LOTUS_PICKLE.get(), "Pickled Crystal Lotus Root");
            add(ModBlocks.ENDER_HIVE.get(), "Ender Hive");
            add("block.farmerselation.ender_hive.end_only", "The Ender Hive can only be placed in the End");
            add(ModItems.STARLIGHT_HONEY_BOTTLE.get(), "Starlight Honey Bottle");
            add(ModItems.FLAME_PEPPER.get(), "Flame Pepper");
            add(ModItems.FLAME_PEPPER_SEEDS.get(), "Flame Pepper Seeds");
            add(ModBlocks.FLAME_PEPPER_CROP.get(), "Flame Pepper Crop");
            add(ModBlocks.WILD_FLAME_PEPPER.get(), "Wild Flame Pepper");
            add(ModItems.MAGMA_TOMATO.get(), "Magma Tomato");
            add(ModItems.MAGMA_TOMATO_SEEDS.get(), "Magma Tomato Seeds");
            add(ModBlocks.MAGMA_TOMATO_CROP.get(), "Magma Tomato Crop");
            add(ModBlocks.WILD_MAGMA_TOMATO.get(), "Wild Magma Tomato");
            add(ModItems.ASH_POTATO.get(), "Ash Potato");
            add(ModBlocks.ASH_POTATO_CROP.get(), "Ash Potato Crop");
            add(ModBlocks.WILD_ASH_POTATO.get(), "Wild Ash Potato");
            add(ModItems.ASH_WHEAT.get(), "Ash Wheat");
            add(ModItems.ASH_WHEAT_SEEDS.get(), "Ash Wheat Seeds");
            add(ModBlocks.ASH_WHEAT_CROP.get(), "Ash Wheat Crop");
            add(ModBlocks.WILD_ASH_WHEAT.get(), "Wild Ash Wheat");
            add(ModItems.GOLDEN_ROOT.get(), "Golden Root");
            add(ModBlocks.GOLDEN_ROOT_CROP.get(), "Golden Root Crop");
            add(ModBlocks.WILD_GOLDEN_ROOT.get(), "Wild Golden Root");
            add(ModItems.RAW_STRIDER.get(), "Raw Strider");
            add(ModItems.COOKED_STRIDER.get(), "Cooked Strider");
            add(ModItems.HOGLIN_RIBS.get(), "Hoglin Ribs");
            add(ModItems.MARINATED_HOGLIN_RIBS.get(), "Marinated Hoglin Ribs");
            add(ModItems.HOGLIN_BARBECUE.get(), "Hoglin Barbecue");
            add(ModItems.VOLCANIC_SALT.get(), "Volcanic Salt");
            add(ModItems.ASH_FLOUR.get(), "Ash Flour");
            add(ModItems.MAGMA_SYRUP.get(), "Magma Syrup");
            add(ModItems.CRIMSON_JAM.get(), "Crimson Jam");
            add(ModItems.CRIMSON_VINEGAR.get(), "Crimson Vinegar");
            add(ModItems.NETHER_COOKING_OIL.get(), "Nether Cooking Oil");
            add(ModItems.SOUL_YEAST.get(), "Soul Yeast");
            add(ModItems.WARPED_PICKLE.get(), "Warped Pickle");
            add(ModItems.BLAZE_CORN.get(), "Blaze Corn");
            add(ModItems.BLAZE_CORN_KERNELS.get(), "Blaze Corn Kernels");
            add(ModBlocks.BLAZE_CORN_CROP.get(), "Blaze Corn Crop");
            add(ModBlocks.WILD_BLAZE_CORN.get(), "Wild Blaze Corn");
            add(ModItems.BLAZE_POPCORN.get(), "Blaze Popcorn");
            add(ModItems.INFERNAL_DATE.get(), "Infernal Date");
            add(ModBlocks.INFERNAL_DATE_CROP.get(), "Infernal Date Bush");
            add(ModBlocks.WILD_INFERNAL_DATE.get(), "Wild Infernal Date");
            add(ModItems.DRIED_INFERNAL_DATE.get(), "Dried Infernal Date");
            add(ModItems.ASH_MUSHROOM.get(), "Ash Mushroom");
            add(ModBlocks.ASH_MUSHROOM_CROP.get(), "Ash Mushroom Colony");
            add(ModBlocks.WILD_ASH_MUSHROOM.get(), "Wild Ash Mushroom");
            add(ModItems.ROASTED_ASH_MUSHROOM.get(), "Roasted Ash Mushroom");
            add(ModBlocks.INFERNAL_PUMPKIN.get(), "Infernal Pumpkin");
            add(ModItems.INFERNAL_PUMPKIN_SLICE.get(), "Infernal Pumpkin Slice");
            add(ModItems.INFERNAL_PUMPKIN_SEEDS.get(), "Infernal Pumpkin Seeds");
            add(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), "Infernal Pumpkin Stem");
            add(ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get(), "Attached Infernal Pumpkin Stem");
            add(ModItems.INFERNAL_PUMPKIN_SOUP.get(), "Infernal Pumpkin Soup");
            add(ModBlocks.LAVA_MELON.get(), "Lava Melon");
            add(ModItems.LAVA_MELON_SLICE.get(), "Lava Melon Slice");
            add(ModItems.LAVA_MELON_SEEDS.get(), "Lava Melon Seeds");
            add(ModBlocks.LAVA_MELON_STEM.get(), "Lava Melon Stem");
            add(ModBlocks.ATTACHED_LAVA_MELON_STEM.get(), "Attached Lava Melon Stem");
            add(ModItems.LAVA_MELON_JUICE.get(), "Lava Melon Juice");
            add(ModBlocks.BLAZE_CORN_CRATE.get(), "Blaze Corn Crate");
            add(ModBlocks.INFERNAL_DATE_CRATE.get(), "Infernal Date Crate");
            add(ModItems.SOUL_CARROT.get(), "Soul Carrot");
            add(ModBlocks.SOUL_CARROT_CROP.get(), "Soul Carrots");
            add(ModBlocks.WILD_SOUL_CARROT.get(), "Wild Soul Carrot");
            add(ModItems.SOUL_BERRY.get(), "Soul Berries");
            add(ModBlocks.SOUL_BERRY_CROP.get(), "Soul Berry Bush");
            add(ModBlocks.WILD_SOUL_BERRY.get(), "Wild Soul Berry");
            add(ModItems.GHOST_MUSHROOM.get(), "Ghost Mushroom");
            add(ModBlocks.GHOST_MUSHROOM_CROP.get(), "Ghost Mushroom Colony");
            add(ModBlocks.WILD_GHOST_MUSHROOM.get(), "Wild Ghost Mushroom");
            add(ModItems.SOUL_SUGAR.get(), "Soul Sugar");
            add(ModItems.SOUL_MUSHROOM_STEW.get(), "Soul Mushroom Stew");
            add(ModItems.CRIMSON_APPLE_PIE.get(), "Crimson Apple Pie");
            add(ModItems.CRIMSON_APPLE_PIE_SLICE.get(), "Slice of Crimson Apple Pie");
            add(ModItems.BATTERED_FLAME_PEPPER.get(), "Battered Flame Pepper");
            add(ModItems.FLAME_PEPPER_FRITTERS.get(), "Flame Pepper Fritters");
            add(ModItems.SOUL_BERRY_PIE.get(), "Soul Berry Pie");
            add(ModItems.SOUL_BERRY_PIE_SLICE.get(), "Slice of Soul Berry Pie");
            add(ModBlocks.SOUL_CARROT_CRATE.get(), "Soul Carrot Crate");
            add(ModBlocks.SOUL_BERRY_CRATE.get(), "Soul Berry Crate");
            add(ModItems.CRIMSON_APPLE.get(), "Crimson Apple");
            add(ModItems.CRIMSON_APPLE_SEEDS.get(), "Crimson Apple Seeds");
            add(ModBlocks.CRIMSON_APPLE_CROP.get(), "Crimson Apple Bush");
            add(ModBlocks.WILD_CRIMSON_APPLE.get(), "Wild Crimson Apple");
            add(ModItems.BLOOD_ONION.get(), "Blood Onion");
            add(ModBlocks.BLOOD_ONION_CROP.get(), "Blood Onion Crop");
            add(ModBlocks.WILD_BLOOD_ONION.get(), "Wild Blood Onion");
            add(ModItems.WARPED_CUCUMBER.get(), "Warped Cucumber");
            add(ModItems.WARPED_CUCUMBER_SEEDS.get(), "Warped Cucumber Seeds");
            add(ModBlocks.WARPED_CUCUMBER_CROP.get(), "Warped Cucumber Crop");
            add(ModBlocks.WILD_WARPED_CUCUMBER.get(), "Wild Warped Cucumber");
            add(ModItems.WARPED_CABBAGE.get(), "Warped Cabbage");
            add(ModItems.WARPED_CABBAGE_SEEDS.get(), "Warped Cabbage Seeds");
            add(ModBlocks.WARPED_CABBAGE_CROP.get(), "Warped Cabbage Crop");
            add(ModBlocks.WILD_WARPED_CABBAGE.get(), "Wild Warped Cabbage");
            add(ModItems.BLUE_FLAME_PEPPER.get(), "Blue Flame Pepper");
            add(ModItems.BLUE_FLAME_PEPPER_SEEDS.get(), "Blue Flame Pepper Seeds");
            add(ModBlocks.BLUE_FLAME_PEPPER_CROP.get(), "Blue Flame Pepper Crop");
            add(ModBlocks.WILD_BLUE_FLAME_PEPPER.get(), "Wild Blue Flame Pepper");
            add(ModItems.BLUE_FLAME_CHILI_POWDER.get(), "Blue Flame Chili Powder");
            add(ModItems.BLUE_FLAME_PEPPER_NOODLES.get(), "Blue Flame Pepper Stir-fried Noodles");
            add(ModItems.WARPED_SALAD.get(), "Warped Vegetable Salad");
            add(ModBlocks.CRIMSON_APPLE_CRATE.get(), "Crimson Apple Crate");
            add(ModBlocks.BLOOD_ONION_CRATE.get(), "Blood Onion Crate");
            add(ModBlocks.WARPED_CUCUMBER_CRATE.get(), "Warped Cucumber Crate");
            add(ModBlocks.WARPED_CABBAGE_CRATE.get(), "Warped Cabbage Crate");
            add(ModBlocks.BLUE_FLAME_PEPPER_CRATE.get(), "Blue Flame Pepper Crate");
            add(ModItems.FLAME_CHILI_POWDER.get(), "Flame Chili Powder");
            add(ModBlocks.BAKING_OVEN.get(), "Baking Oven");
            add(ModBlocks.STEAMER.get(), "Steamer");
            dryingRack("Drying Rack", "Raisins", "Jerky", "Drying",
                    "Stops in the rain");
            add(ModBlocks.MORTAR.get(), "Mortar and Pestle");
            add(ModBlocks.FOOD_PRESS.get(), "Food Press");
            add(ModBlocks.DEEP_FRYER.get(), "Deep Fryer");
            add(ModBlocks.FERMENTATION_VAT.get(), "Fermentation Vat");
            add(ModBlocks.OAK_AGING_BARREL.get(), "Oak Aging Barrel");
            add(ModBlocks.BIRCH_AGING_BARREL.get(), "Birch Aging Barrel");
            add(ModBlocks.DARK_OAK_AGING_BARREL.get(), "Dark Oak Aging Barrel");
            add(ModBlocks.CRIMSON_AGING_BARREL.get(), "Crimson Aging Barrel");
            add(ModBlocks.WARPED_AGING_BARREL.get(), "Warped Aging Barrel");
            add(ModBlocks.CRYSTAL_AGING_BARREL.get(), "Crystal Aging Barrel");
            barrelWoods("Oak aged · Balanced", "Birch aged · Light", "Dark oak aged · Rich", "Crimson aged · Nether spice",
                    "Warped aged · Otherworldly", "Crystal aged · Crystalline");
            add(ModBlocks.BOTTLING_STATION.get(), "Bottling Station");
            add(ModBlocks.SEASONING_SHELF.get(), "Seasoning Shelf");
            add(ModBlocks.SERVING_PLATE.get(), "Serving Plate");
            add(ModBlocks.LARGE_POT.get(), "Large Pot");
            add(ModBlocks.SAPLING_POT.get(), "Sapling Pot");
            add(me.moonscenty.farmerselation.block.SaplingPotBlock.DARK_KEY, "Not growing: too dark");
            add(me.moonscenty.farmerselation.block.SaplingPotBlock.NO_ROOM_KEY, "Not growing: needs an open space above");
            add(ModBlocks.PRODUCE_BASKET.get(), "Produce Basket");
            add(me.moonscenty.farmerselation.block.ProduceBasketBlock.EMPTY_KEY, "The basket is empty");
            add(me.moonscenty.farmerselation.block.ProduceBasketBlock.FULL_KEY, "The basket has no room for this");
            add(ModBlocks.WINE_RACK.get(), "Wine Rack");
            add(ModBlocks.WINE_COOLER.get(), "Wine Cooler");
            add(ModBlocks.GRAPE_BASKET.get(), "Grape Basket");
            pruning("Pruning Shears", "Grape Cutting", "Red Grape Cutting", "White Grape Cutting", "Black Grape Cutting",
                    "Pink Grape Cutting", "Muscat Grape Cutting", "Golden Grape Cutting", "Frost Grape Cutting",
                    "Wild Grape Cutting", "Crimson Grape Cutting", "Soul Grape Cutting",
                    "Void Grape Cutting", "Starlight Grape Cutting");
            grapeBasket("The basket is empty", "Holds another variety", "The basket is full",
                    "%s %s/%s");
            wineCooler("Put in a bottle of wine", "Fill it with ice", "Chilled");
            add(ModItems.BEER_MUG.get(), "Beer Mug");
            wineGlass("Wine Glass", "Servings left: %s/%s", "Glass of Wine",
                    "Glass of Red Wine", "Glass of White Wine", "Glass of Black Grape Wine", "Glass of Rosé Wine",
                    "Glass of Muscat Wine", "Glass of Golden Wine", "Glass of Ice Wine", "Glass of Wild Grape Wine",
                    "Glass of Crimson Wine", "Glass of Soul Wine",
                    "Glass of Void Wine", "Glass of Starlight Wine");
            add(ModBlocks.YEAST_CULTIVATOR.get(), "Yeast Cultivator");
            yeastCultivator("Add a starter (brown mushroom or yeast)", "Feed it sugar", "Growing... (%s sugar left)");
            bottling("Place an empty wine bottle",
                    "Pour aged wine (%s/%s)", "Needs a cork");
            aging("The barrel is empty",
                    "%s %s/%s · %s · %s days", "(%s in %s days)", "Grade: %s", "Aged %s days",
                    "Young", "Common", "Aged", "Fine", "Vintage", "Legendary");
            brewing("Fermenting", "Up to %s bottles");
            jadeConfig("millstone", "Millstone", "kneading_board", "Kneading Board", "mortar", "Mortar and Pestle",
                    "food_press", "Food Press", "pasta_maker", "Pasta Maker", "butter_churn", "Butter Churn",
                    "cheese_station", "Cheese Making Station", "baking_oven", "Baking Oven", "steamer", "Steamer",
                    "deep_fryer", "Deep Fryer", "fermentation_jar", "Fermentation Jar", "preserving_jar", "Preserving Jar",
                    "fermentation_vat", "Fermentation Vat", "yeast_cultivator", "Yeast Cultivator", "compost_bin", "Compost Bin",
                    "ender_hive", "Ender Hive", "drying_rack", "Drying Rack", "aging_rack", "Aging Rack",
                    "smokehouse", "Smokehouse", "rotisserie", "Rotisserie", "grill", "Grill",
                    "wine_cooler", "Wine Cooler", "aging_barrel", "Aging Barrel", "bottling_station", "Bottling Station",
                    "wine_glass", "Wine Glass", "beer_mug", "Beer Mug", "wine_rack", "Wine Rack",
                    "seasoning_shelf", "Seasoning Shelf", "produce_basket", "Produce Basket", "grape_basket", "Grape Basket",
                    "serving_plate", "Serving Plate", "fertilizer_spreader", "Fertilizer Spreader", "sapling_pot", "Sapling Pot",
                    "crop_growth", "Dimensional Crop Growth");
            machineInfo("Empty", "Done", "Progress: %s%%", "Progress: %s%% (%s/%s)", "%s: %s/%s");
            add(MachineInfo.Label.WATER.key(), "Water");
            add(MachineInfo.Label.OIL.key(), "Oil");
            add(MachineInfo.Label.ICE.key(), "Ice");
            add(MachineInfo.Label.FUEL.key(), "Fuel");
            add(MachineInfo.Label.BOTTLES.key(), "Bottles");
            add(MachineInfo.Label.WINE.key(), "Wine");
            add(MachineInfo.Label.CORKS.key(), "Corks");
            add(MachineInfo.Label.YEAST.key(), "Yeast");
            add(MachineInfo.Label.SUGAR.key(), "Sugar");
            add(MachineInfo.Label.HONEY.key(), "Honey");
            add(MachineInfo.Label.SLOTS.key(), "Slots");
            add(MachineInfo.Detail.FIRE.key(), "Fire: %s s left");
            add(MachineInfo.Detail.CUTTER.key(), "Cutter: %s");
            add(MachineInfo.Detail.GRADE.key(), "Grade: %s");
            add(MachineInfo.Detail.NEXT_GRADE.key(), "Progress: %s%% (%s in %s days)");
            add(MachineInfo.Detail.COMPOST.key(), "Filled: %s%%");
            add(MachineInfo.Stopped.NO_HEAT.key(), "Stopped: needs heat below");
            add(MachineInfo.Stopped.NO_CAMPFIRE.key(), "Stopped: needs a lit campfire below");
            add(MachineInfo.Stopped.NO_FUEL.key(), "Stopped: needs fuel");
            add(MachineInfo.Stopped.UNLIT.key(), "Stopped: needs lighting");
            add(MachineInfo.Stopped.NO_WATER.key(), "Stopped: needs water");
            add(MachineInfo.Stopped.NO_OIL.key(), "Stopped: needs more oil");
            add(MachineInfo.Stopped.NO_ICE.key(), "Stopped: needs ice");
            add(MachineInfo.Stopped.NO_STARTER.key(), "Stopped: needs yeast");
            add(MachineInfo.Stopped.NO_COAGULANT.key(), "Stopped: needs a coagulant (lemon juice)");
            add(MachineInfo.Stopped.NO_SUGAR.key(), "Stopped: needs sugar");
            add(MachineInfo.Stopped.FEW_FRUITS.key(), "Stopped: needs more fruit");
            add(MachineInfo.Stopped.NO_CONTAINER.key(), "Stopped: needs a container in front of the spout");
            add(MachineInfo.Stopped.NO_GLASS_BOTTLE.key(), "Stopped: needs a glass bottle");
            add(MachineInfo.Stopped.NO_WINE_BOTTLE.key(), "Stopped: needs an empty wine bottle");
            add(MachineInfo.Stopped.NO_AGED_WINE.key(), "Stopped: needs more aged wine");
            add(MachineInfo.Stopped.NO_CORK.key(), "Stopped: needs a cork");
            add(MachineInfo.Stopped.RAIN.key(), "Stopped: rained on");
            add(MachineInfo.Stopped.REDSTONE.key(), "Stopped: redstone signal");
            jei("Milling", "%s s", "Kneading", "Knead %s times", "Baking", "%s XP", "Steaming", "Water: %s",
                    "Grinding", "Pound %s times", "Pressing", "Turn the handle %s times",
                    "Frying", "%s per oil bottle");
        }
    }

    static final class Korean extends ModLanguageProvider {
        Korean(PackOutput output) {
            super(output, "ko_kr");
        }

        @Override
        protected void addTranslations() {
            GuideLang.add(this, true);
            general("파머스 일레이션", "파머스 일레이션 설정");
            add(VINTNER, "와인 양조사");
            add(CHEF, "요리사");
            structureMaps("orchard", "과수원 탐험 지도", "windmill", "풍차 방앗간 탐험 지도", "vineyard", "포도 농장 탐험 지도",
                    "bakery", "제과점 탐험 지도", "winery", "와인 양조장 탐험 지도", "oasis_farm", "오아시스 농장 탐험 지도",
                    "drying_yard", "사암 건조장 탐험 지도", "tavern", "선술집 탐험 지도");
            advancements(
                    "root", "파머스 일레이션", "세 차원의 밭과 부엌, 양조장",
                    "vineyard", "포도 향기를 따라", "포도 농장을 찾는다",
                    "winery", "오래 묵은 것", "와인 양조장을 찾는다",
                    "tavern", "한잔하고 가세요", "선술집을 찾는다",
                    "orchard", "열매 맺힌 울타리", "과수원을 찾는다",
                    "windmill", "바람이 돌리는 맷돌", "풍차 방앗간을 찾는다",
                    "bakery", "굴뚝 연기", "제과점을 찾는다",
                    "oasis_farm", "모래 속의 물", "오아시스 농장을 찾는다",
                    "drying_yard", "볕에 말린 것", "사암 건조장을 찾는다",
                    "abandoned_nether_farm", "식은 잿더미", "버려진 네더 농장을 찾는다",
                    "soul_brewery", "병에 담긴 영혼", "영혼 양조장을 찾는다",
                    "ancient_greenhouse", "별빛 유리 아래", "고대 온실을 찾는다",
                    "all_structures", "농부의 순례", "농장 구조물 열한 곳을 모두 찾는다",
                    "new_crops", "갓 거둔 것", "새 작물을 거둔다",
                    "fruit", "열매 따기", "과일나무에서 열매를 딴다",
                    "sickle", "한 번에 쓱", "낫을 얻는다",
                    "farm_tools", "잘 돌본 밭", "스프링클러, 허수아비, 종자 주머니를 모두 얻는다",
                    "every_field", "온 들판의 농부", "오버월드 새 작물 쉰두 가지를 모두 거둔다",
                    "desert_crops", "모래에서 거둔 것", "사막 작물(대추야자, 용과, 무화과, 알로에)을 하나 거둔다",
                    "sun_dried_fruit", "달콤하게 쪼그라든", "건조대에서 대추야자나 무화과를 말린다",
                    "desert_drink", "시원한 한 모금", "알로에 주스, 용과 주스, 용과 스무디 중 하나를 얻는다",
                    "desert_farmer", "사막의 농부", "사막 작물 네 가지를 모두 거둔다",
                    "flour", "곱게 간 가루", "맷돌로 가루를 간다",
                    "pizza", "화덕에서 갓 나온", "화덕에서 피자를 굽는다",
                    "fried", "노릇노릇 바삭", "튀김솥에서 튀겨 낸다",
                    "fermented", "익어 가는 항아리", "김치, 피클, 장, 간장 중 하나를 발효시킨다",
                    "aged_cheese", "기다린 보람", "치즈 한 덩이를 숙성시킨다",
                    "feast", "한 상 차림", "연회 요리를 차린다",
                    "every_feast", "대연회", "포도주 소고기찜, 치즈 플래터, 해산물 모둠, 통돼지구이를 한 몫씩 모두 얻는다",
                    "barley_food", "구수한 냄새", "보리 음식을 하나 얻는다",
                    "barley_kitchen", "보리밭 부엌", "볶은 보리, 보리차, 보리빵, 보리밥, 소고기 보리 수프를 모두 얻는다",
                    "japanese_dish", "잘 먹겠습니다", "일본 요리를 하나 얻는다",
                    "japanese_table", "일식 한 상", "주먹밥, 우동, 소바, 라멘, 돈카츠, 가츠동, 오야코동, 오므라이스, 덴푸라, 카레라이스, 돈가스 카레, 유부초밥을 모두 얻는다",
                    "every_bread", "빵 굽는 아침", "보리빵, 바게트, 우유 식빵, 프레첼, 베이글, 단팥빵, 호밀빵을 모두 얻는다",
                    "dessert_table", "디저트 배는 따로", "도넛, 체리 파이 조각, 복숭아 콤포트, 커스터드 푸딩, 치즈케이크, 마카롱, 슈크림, 티라미수, 딸기 생크림 케이크, 블루베리 머핀, 붕어빵, 팥빙수, 귀리 쿠키, 라즈베리 타르트, 블랙베리 코블러, 라벤더 쇼트브레드, 크랜베리 스콘, 아몬드 쿠키, 호두과자, 시나몬 롤, 프렌치 토스트를 모두 얻는다",
                    "tea_time", "차 한잔할까", "녹차, 홍차, 밀크티, 커피, 카페라떼, 카페모카 중 하나를 우린다",
                    "barista", "동네 찻집 주인", "녹차, 홍차, 밀크티, 커피, 카페라떼, 카페모카, 민트차, 라벤더차를 모두 얻는다",
                    "rotisserie", "빙글빙글", "회전식 구이대로 통닭구이와 포르케타를 굽고 도네르 케밥을 만든다",
                    "western_table", "양식 한 상", "치즈 피자, 크림 파스타, 치즈 오믈렛, 치즈 샌드위치 구이, 라자냐, 감자 그라탱, 마늘 버터 스테이크, 핫도그, 감자 샐러드, 마르게리타 피자, 카르보나라, 페스토 파스타, 완두콩 수프, 시저 샐러드, 속 채운 파프리카, 브로콜리 치즈 수프, 하와이안 피자, 포토푀, 미네스트로네, 콜리플라워 그라탱, 파스트라미 샌드위치, 로즈마리 양갈비, 크림 버섯 수프, 알리오 올리오, 그릭 샐러드, 파에야, 치즈버거, 바비큐 폭립을 모두 얻는다",
                    "chinese_dish", "오늘은 중식이다", "중국 요리를 하나 얻는다",
                    "chinese_table", "중식 한 상", "찐만두, 찐빵, 마파두부, 탕수육, 마라탕, 양저우 볶음밥, 짜장면, 어향가지, 탄탄면을 모두 얻는다",
                    "jang", "장 담그는 날", "된장, 고추장, 간장을 모두 얻는다",
                    "korean_dish", "밥은 먹었어?", "한국 요리를 하나 얻는다",
                    "kimchi_kitchen", "김치 없이는 못 살아", "김치, 깍두기, 김치찌개, 김치볶음밥을 모두 얻는다",
                    "rainy_day", "비 오는 날엔", "파전과 막걸리를 모두 얻는다",
                    "korean_table", "한식 한 상", "비빔밥부터 배숙까지 한국 요리 서른한 가지를 모두 얻는다",
                    "tavern_dish", "술에는 안주", "맥주, 과일주, 쌀 술, 벌꿀주, 베리 와인을 넣은 안주 요리를 하나 얻는다",
                    "tavern_table", "선술집 한 상", "맥주 반죽 생선튀김부터 베리 와인 양고기 조림까지 안주 요리 열 가지를 모두 얻는다",
                    "grapes", "포도 수확", "포도를 딴다",
                    "bottled_wine", "첫 병입", "와인을 병에 담는다",
                    "vintage_wine", "빈티지", "빈티지 와인(30일 숙성)을 얻는다",
                    "legendary_wine", "병에 담긴 전설", "전설 와인(60일 숙성)을 얻는다",
                    "first_beer", "거품 한 모금", "발효통에서 맥주를 빚는다",
                    "every_beer", "밝은 잔, 어두운 잔", "맥주, 밀맥주, 흑맥주를 모두 얻는다",
                    "first_fruit_wine", "한 잔의 과수원", "과일 주스나 매실청을 발효시켜 사과주, 배주, 복숭아주, 매실주 중 하나를 빚는다",
                    "every_fruit_wine", "과수원 술 창고", "사과주, 배주, 복숭아주, 매실주를 모두 얻는다",
                    "first_rice_wine", "쌀로 빚은 한 사발", "술밑을 발효시켜 막걸리나 청주를 빚는다",
                    "every_rice_wine", "흐린 술, 맑은 술", "막걸리와 청주를 모두 얻는다",
                    "sparkling_wine", "톡톡 터지는 축배", "포도와 설탕으로 만든 밑술을 발효시켜 스파클링 와인을 빚는다",
                    "berry_wine", "덤불에서 잔으로", "베리 주스를 발효시켜 베리 와인을 빚는다",
                    "mead", "벌이 시작한 술", "꿀을 발효시켜 벌꿀주를 빚는다",
                    "every_drink", "술 익는 마을", "맥주부터 벌꿀주까지 발효통에서 빚는 술 열두 가지를 모두 얻는다",
                    "cheers", "건배!", "맥주잔에 술을 따른다",
                    "volcanic_soil", "타오르는 땅", "화산 토양을 얻는다",
                    "nether_crops", "불의 밭", "네더 작물을 거둔다",
                    "nether_greenhouse", "열기를 막는 유리", "네더 온실 유리를 얻는다",
                    "end_soil", "공허의 흙", "엔드 토양을 얻는다",
                    "end_crops", "별빛 들판", "엔드 작물을 거둔다",
                    "end_special_meal", "엔드의 맛", "엔드 특선 요리를 만든다",
                    "end_greenhouse", "별 아래 유리", "엔드 온실 유리를 얻는다",
                    "two_greenhouses", "세 차원, 한 농장", "네더와 엔드 온실 유리를 모두 갖춘다");
            worldgenConfig("월드 생성", "야생 작물 생성", "야생 작물 생성 빈도 배율");
            farmingConfig("농사", "밟으면 화산 토양이 현무암으로 돌아감", "밟으면 엔드 토양이 엔드 돌로 돌아감",
                    "밟으면 네더 경작지가 나일리움으로 돌아감", "차원 작물은 제 차원이나 온실 유리 아래에서만 자람");
            compatibilityConfig("호환성", "스트라이더·호글린 추가 드롭");

            add(ModItems.GARLIC.get(), "마늘");
            add(ModItems.GARLIC_CLOVE.get(), "마늘쪽");
            add(ModBlocks.GARLIC_CROP.get(), "마늘 작물");
            add(ModBlocks.WILD_GARLIC.get(), "야생 마늘");

            add(ModItems.CHILI_PEPPER.get(), "고추");
            add(ModItems.CHILI_PEPPER_SEEDS.get(), "고추씨");
            add(ModBlocks.CHILI_PEPPER_CROP.get(), "고추 작물");
            add(ModBlocks.WILD_CHILI_PEPPER.get(), "야생 고추");

            add(ModItems.NAPA_CABBAGE.get(), "배추");
            add(ModItems.NAPA_CABBAGE_SEEDS.get(), "배추씨");
            add(ModBlocks.NAPA_CABBAGE_CROP.get(), "배추 작물");
            add(ModBlocks.WILD_NAPA_CABBAGE.get(), "야생 배추");

            add(ModItems.RADISH.get(), "무");
            add(ModItems.RADISH_SEEDS.get(), "무씨");
            add(ModBlocks.RADISH_CROP.get(), "무 작물");
            add(ModBlocks.WILD_RADISH.get(), "야생 무");

            add(ModItems.GREEN_ONION.get(), "대파");
            add(ModItems.GREEN_ONION_SEEDS.get(), "파씨");
            add(ModBlocks.GREEN_ONION_CROP.get(), "대파 작물");
            add(ModBlocks.WILD_GREEN_ONION.get(), "야생 대파");

            add(ModItems.GINGER.get(), "생강");
            add(ModBlocks.GINGER_CROP.get(), "생강 작물");
            add(ModBlocks.WILD_GINGER.get(), "야생 생강");

            add(ModItems.CUCUMBER.get(), "오이");
            add(ModItems.CUCUMBER_SEEDS.get(), "오이씨");
            add(ModBlocks.CUCUMBER_CROP.get(), "오이 작물");
            add(ModItems.HOPS.get(), "홉");
            add(ModItems.HOP_SEEDS.get(), "홉 씨앗");
            add(ModBlocks.HOPS_CROP.get(), "홉 작물");
            add(ModItems.DATE.get(), "대추야자");
            add(ModItems.DATE_PIT.get(), "대추야자 씨");
            add(ModBlocks.DATE_CROP.get(), "대추야자 작물");
            add(ModBlocks.WILD_DATE.get(), "야생 대추야자");
            add(ModItems.DRAGON_FRUIT.get(), "용과");
            add(ModItems.DRAGON_FRUIT_SEEDS.get(), "용과 씨앗");
            add(ModBlocks.DRAGON_FRUIT_CROP.get(), "용과 작물");
            add(ModBlocks.WILD_DRAGON_FRUIT.get(), "야생 용과");
            add(ModItems.FIG.get(), "무화과");
            add(ModItems.FIG_SEEDS.get(), "무화과 씨앗");
            add(ModBlocks.FIG_CROP.get(), "무화과 작물");
            add(ModBlocks.WILD_FIG.get(), "야생 무화과");
            add(ModItems.ALOE.get(), "알로에");
            add(ModBlocks.ALOE_CROP.get(), "알로에 작물");
            add(ModBlocks.WILD_ALOE.get(), "야생 알로에");
            add(ModItems.DRIED_DATE.get(), "말린 대추야자");
            add(ModItems.DRIED_FIG.get(), "말린 무화과");
            add(ModItems.DRAGON_FRUIT_JUICE.get(), "용과 주스");
            add(ModItems.ALOE_JUICE.get(), "알로에 주스");
            add(ModItems.FIG_JAM.get(), "무화과 잼");
            add(ModItems.DESERT_FRUIT_SALAD.get(), "사막 과일 샐러드");
            add(ModItems.RAW_FIG_TART.get(), "무화과 타르트 반죽");
            add(ModItems.FIG_TART.get(), "무화과 타르트");
            add(ModItems.DATE_HONEY_BAR.get(), "대추야자 꿀 강정");
            add(ModItems.DRAGON_FRUIT_SMOOTHIE.get(), "용과 스무디");
            add(ModItems.DATE_MUTTON_STEW.get(), "대추야자 양고기 스튜");
            add(ModItems.ALOE_CHICKEN_SOUP.get(), "알로에 닭고기 수프");
            add(ModItems.DRIED_FRUIT_PILAF.get(), "말린 과일 필라프");
            add(ModBlocks.WILD_CUCUMBER.get(), "야생 오이");
            add(ModBlocks.WILD_HOPS.get(), "야생 홉");

            add(ModItems.CORN.get(), "옥수수");
            add(ModItems.CORN_KERNELS.get(), "옥수수 알");
            add(ModBlocks.CORN_CROP.get(), "옥수수 작물");
            add(ModBlocks.WILD_CORN.get(), "야생 옥수수");

            add(ModItems.BARLEY.get(), "보리");
            add(ModItems.BARLEY_SEEDS.get(), "보리 씨앗");
            add(ModBlocks.BARLEY_CROP.get(), "보리 작물");
            add(ModBlocks.WILD_BARLEY.get(), "야생 보리");
            add(ModItems.ROASTED_BARLEY.get(), "볶은 보리");
            add(ModItems.BARLEY_TEA.get(), "보리차");
            add(ModItems.BARLEY_BREAD.get(), "보리빵");
            add(ModItems.BARLEY_RICE.get(), "보리밥");
            add(ModItems.BEEF_BARLEY_SOUP.get(), "소고기 보리 수프");
            add(ModItems.WORT.get(), "맥즙");
            add(ModItems.DARK_WORT.get(), "흑맥즙");
            add(ModItems.BEER.get(), "맥주");
            add(ModItems.DARK_BEER.get(), "흑맥주");
            add(ModItems.WHEAT_WORT.get(), "밀맥즙");
            add(ModItems.WHEAT_BEER.get(), "밀맥주");
            add(ModItems.APPLE_CIDER.get(), "사과주");
            add(ModItems.PEAR_WINE.get(), "배주");
            add(ModItems.PEACH_WINE.get(), "복숭아주");
            add(ModItems.BERRY_JUICE.get(), "베리 주스");
            add(ModItems.BERRY_WINE.get(), "베리 와인");
            add(ModItems.MEAD.get(), "벌꿀주");
            add(ModItems.RICE_MASH.get(), "술밑");
            add(ModItems.CLEAR_RICE_MASH.get(), "맑은 술밑");
            add(ModItems.MAKGEOLLI.get(), "막걸리");
            add(ModItems.CHEONGJU.get(), "청주");
            add(ModItems.BATTERED_FISH.get(), "맥주 반죽 입힌 생선");
            add(ModItems.FRIED_FISH.get(), "맥주 반죽 생선튀김");
            add(ModItems.DARK_BEER_BEEF_STEW.get(), "흑맥주 소고기 스튜");
            add(ModItems.CIDER_BRAISED_PORK.get(), "사과주 돼지고기 조림");
            add(ModItems.PEAR_WINE_CHICKEN.get(), "배주 닭고기 조림");
            add(ModItems.PEACH_WINE_SALMON.get(), "복숭아주 연어 조림");
            add(ModItems.MEAD_RABBIT.get(), "벌꿀주 토끼 조림");
            add(ModItems.BERRY_WINE_LAMB.get(), "베리 와인 양고기 조림");
            add(ModItems.BEER_CHEESE_SOUP.get(), "밀맥주 치즈 수프");
            add(ModItems.CHEONGJU_COD.get(), "청주 대구찜");
            add(ModItems.PAJEON_BATTER.get(), "파전 반죽");
            add(ModItems.PAJEON.get(), "파전");
            add(ModItems.OYAKODON.get(), "오야코동");
            add(ModItems.SOBA.get(), "소바");
            add(ModItems.YANGZHOU_FRIED_RICE.get(), "양저우 볶음밥");
            add(ModItems.JAJANGMYEON.get(), "짜장면");
            add(ModItems.RAW_LASAGNA.get(), "날 라자냐");
            add(ModItems.LASAGNA.get(), "라자냐");
            add(ModItems.RAW_POTATO_GRATIN.get(), "날 감자 그라탱");
            add(ModItems.POTATO_GRATIN.get(), "감자 그라탱");
            add(ModItems.RAW_BAGUETTE.get(), "날 바게트");
            add(ModItems.BAGUETTE.get(), "바게트");
            add(ModItems.RAW_MILK_BREAD.get(), "날 우유 식빵");
            add(ModItems.MILK_BREAD.get(), "우유 식빵");
            add(ModItems.RAW_PRETZEL.get(), "날 프레첼");
            add(ModItems.PRETZEL.get(), "프레첼");
            add(ModItems.RAW_BAGEL.get(), "날 베이글");
            add(ModItems.BAGEL.get(), "베이글");
            add(ModItems.RAW_CHEESECAKE.get(), "날 치즈케이크");
            add(ModItems.CHEESECAKE.get(), "치즈케이크");
            add(ModItems.RAW_MACARON.get(), "날 마카롱");
            add(ModItems.MACARON.get(), "마카롱");
            add(ModItems.CUSTARD_PUDDING.get(), "커스터드 푸딩");
            add(ModItems.TEA_LEAVES.get(), "찻잎");
            add(ModItems.TEA_SEEDS.get(), "차 씨앗");
            add(ModItems.GREEN_TEA_LEAVES.get(), "녹차 잎");
            add(ModItems.BLACK_TEA_LEAVES.get(), "홍차 잎");
            add(ModItems.COFFEE_CHERRIES.get(), "커피 열매");
            add(ModItems.GREEN_COFFEE_BEANS.get(), "커피 생두");
            add(ModItems.COFFEE_BEANS.get(), "볶은 커피콩");
            add(ModItems.GROUND_COFFEE.get(), "커피 가루");
            add(ModItems.GREEN_TEA.get(), "녹차");
            add(ModItems.BLACK_TEA.get(), "홍차");
            add(ModItems.MILK_TEA.get(), "밀크티");
            add(ModItems.COFFEE.get(), "커피");
            add(ModItems.CAFE_LATTE.get(), "카페라떼");
            add(ModBlocks.TEA_CROP.get(), "차나무");
            add(ModBlocks.WILD_TEA.get(), "야생 차나무");
            add(ModBlocks.COFFEE_CROP.get(), "커피나무");
            add(ModBlocks.WILD_COFFEE.get(), "야생 커피나무");
            add(ModBlocks.TEA_LEAVES_CRATE.get(), "찻잎 상자");
            add(ModBlocks.COFFEE_CHERRIES_CRATE.get(), "커피 열매 상자");
            add(ModItems.SWEET_POTATO.get(), "고구마");
            add(ModItems.EGGPLANT.get(), "가지");
            add(ModItems.PEANUT.get(), "땅콩");
            add(ModItems.SESAME.get(), "참깨");
            add(ModItems.BLUEBERRY.get(), "블루베리");
            add(ModItems.EGGPLANT_SEEDS.get(), "가지 씨앗");
            add(ModItems.BAKED_SWEET_POTATO.get(), "군고구마");
            add(ModItems.CANDIED_SWEET_POTATO.get(), "고구마 맛탕");
            add(ModItems.SWEET_POTATO_STARCH.get(), "고구마 전분");
            add(ModItems.GLASS_NOODLES.get(), "당면");
            add(ModItems.JAPCHAE.get(), "잡채");
            add(ModItems.GRILLED_EGGPLANT.get(), "구운 가지");
            add(ModItems.YUXIANG_EGGPLANT.get(), "어향가지");
            add(ModItems.ROASTED_PEANUTS.get(), "볶은 땅콩");
            add(ModItems.PEANUT_BUTTER.get(), "땅콩버터");
            add(ModItems.PEANUT_BUTTER_SANDWICH.get(), "땅콩버터 샌드위치");
            add(ModItems.DANDAN_NOODLES.get(), "탄탄면");
            add(ModItems.SESAME_OIL.get(), "참기름");
            add(ModItems.BLUEBERRY_JAM.get(), "블루베리잼");
            add(ModItems.RAW_BLUEBERRY_MUFFIN.get(), "날 블루베리 머핀");
            add(ModItems.BLUEBERRY_MUFFIN.get(), "블루베리 머핀");
            add(ModBlocks.SWEET_POTATO_CROP.get(), "고구마");
            add(ModBlocks.WILD_SWEET_POTATO.get(), "야생 고구마");
            add(ModBlocks.SWEET_POTATO_CRATE.get(), "고구마 상자");
            add(ModBlocks.EGGPLANT_CROP.get(), "가지");
            add(ModBlocks.WILD_EGGPLANT.get(), "야생 가지");
            add(ModBlocks.EGGPLANT_CRATE.get(), "가지 상자");
            add(ModBlocks.PEANUT_CROP.get(), "땅콩");
            add(ModBlocks.WILD_PEANUT.get(), "야생 땅콩");
            add(ModBlocks.PEANUT_CRATE.get(), "땅콩 상자");
            add(ModBlocks.SESAME_CROP.get(), "참깨");
            add(ModBlocks.WILD_SESAME.get(), "야생 참깨");
            add(ModBlocks.SESAME_BAG.get(), "참깨 자루");
            add(ModBlocks.BLUEBERRY_CROP.get(), "블루베리");
            add(ModBlocks.WILD_BLUEBERRY.get(), "야생 블루베리");
            add(ModBlocks.BLUEBERRY_CRATE.get(), "블루베리 상자");
            add(ModItems.PEPPERCORN.get(), "통후추");
            add(ModItems.MUSTARD_SEED.get(), "겨자씨");
            add(ModItems.BASIL.get(), "바질");
            add(ModItems.MINT.get(), "민트");
            add(ModItems.CILANTRO.get(), "고수");
            add(ModItems.BASIL_SEEDS.get(), "바질 씨앗");
            add(ModItems.CILANTRO_SEEDS.get(), "고수 씨앗");
            add(ModItems.BLACK_PEPPER.get(), "후춧가루");
            add(ModItems.CURRY_POWDER.get(), "카레 가루");
            add(ModItems.MUSTARD.get(), "머스터드");
            add(ModItems.PESTO.get(), "바질 페스토");
            add(ModItems.RICE_FLOUR.get(), "쌀가루");
            add(ModItems.RICE_NOODLES.get(), "쌀국수 면");
            add(ModItems.CURRY_RICE.get(), "카레라이스");
            add(ModItems.KATSU_CURRY.get(), "돈가스 카레");
            add(ModItems.CARBONARA.get(), "카르보나라");
            add(ModItems.PESTO_PASTA.get(), "페스토 파스타");
            add(ModItems.PHO.get(), "쌀국수");
            add(ModItems.HONEY_MUSTARD_CHICKEN.get(), "허니 머스터드 치킨");
            add(ModItems.BANH_MI.get(), "반미");
            add(ModItems.RAW_MARGHERITA_PIZZA.get(), "날 마르게리타 피자");
            add(ModItems.MARGHERITA_PIZZA_SLICE.get(), "마르게리타 피자 조각");
            add(ModItems.MINT_CHOCOLATE_ICE_CREAM.get(), "민트 초콜릿 아이스크림");
            add(ModItems.MINT_TEA.get(), "민트차");
            add(ModBlocks.MARGHERITA_PIZZA.get(), "마르게리타 피자");
            add(ModBlocks.PEPPERCORN_CROP.get(), "후추");
            add(ModBlocks.WILD_PEPPERCORN.get(), "야생 후추");
            add(ModBlocks.PEPPERCORN_BAG.get(), "통후추 자루");
            add(ModBlocks.MUSTARD_SEED_CROP.get(), "겨자");
            add(ModBlocks.WILD_MUSTARD_SEED.get(), "야생 겨자");
            add(ModBlocks.MUSTARD_SEED_BAG.get(), "겨자씨 자루");
            add(ModBlocks.BASIL_CROP.get(), "바질");
            add(ModBlocks.WILD_BASIL.get(), "야생 바질");
            add(ModBlocks.BASIL_CRATE.get(), "바질 상자");
            add(ModBlocks.MINT_CROP.get(), "민트");
            add(ModBlocks.WILD_MINT.get(), "야생 민트");
            add(ModBlocks.MINT_CRATE.get(), "민트 상자");
            add(ModBlocks.CILANTRO_CROP.get(), "고수");
            add(ModBlocks.WILD_CILANTRO.get(), "야생 고수");
            add(ModBlocks.CILANTRO_CRATE.get(), "고수 상자");
            add(ModItems.SPINACH.get(), "시금치");
            add(ModItems.ZUCCHINI.get(), "애호박");
            add(ModItems.RED_BEAN.get(), "팥");
            add(ModItems.PEAS.get(), "완두콩");
            add(ModItems.SPINACH_SEEDS.get(), "시금치 씨앗");
            add(ModItems.ZUCCHINI_SEEDS.get(), "애호박 씨앗");
            add(ModItems.GRILLED_ZUCCHINI.get(), "구운 애호박");
            add(ModItems.RAW_ZUCCHINI_JEON.get(), "부치지 않은 애호박전");
            add(ModItems.ZUCCHINI_JEON.get(), "애호박전");
            add(ModItems.SPINACH_SOUP.get(), "시금치 된장국");
            add(ModItems.SPINACH_CURRY.get(), "시금치 카레");
            add(ModItems.RED_BEAN_PASTE.get(), "단팥");
            add(ModItems.RED_BEAN_PORRIDGE.get(), "팥죽");
            add(ModItems.RAW_RED_BEAN_BUN.get(), "날 단팥빵");
            add(ModItems.RED_BEAN_BUN.get(), "단팥빵");
            add(ModItems.RAW_BUNGEOPPANG.get(), "날 붕어빵");
            add(ModItems.BUNGEOPPANG.get(), "붕어빵");
            add(ModItems.PATBINGSU.get(), "팥빙수");
            add(ModItems.PEA_SOUP.get(), "완두콩 수프");
            add(ModBlocks.SPINACH_CROP.get(), "시금치");
            add(ModBlocks.WILD_SPINACH.get(), "야생 시금치");
            add(ModBlocks.SPINACH_CRATE.get(), "시금치 상자");
            add(ModBlocks.ZUCCHINI_CROP.get(), "애호박");
            add(ModBlocks.WILD_ZUCCHINI.get(), "야생 애호박");
            add(ModBlocks.ZUCCHINI_CRATE.get(), "애호박 상자");
            add(ModBlocks.RED_BEAN_CROP.get(), "팥");
            add(ModBlocks.WILD_RED_BEAN.get(), "야생 팥");
            add(ModBlocks.RED_BEAN_BAG.get(), "팥 자루");
            add(ModBlocks.PEAS_CROP.get(), "완두콩");
            add(ModBlocks.WILD_PEAS.get(), "야생 완두콩");
            add(ModBlocks.PEAS_CRATE.get(), "완두콩 상자");
            add(ModItems.LETTUCE.get(), "상추");
            add(ModItems.BELL_PEPPER.get(), "파프리카");
            add(ModItems.BROCCOLI.get(), "브로콜리");
            add(ModItems.OATS.get(), "귀리");
            add(ModItems.PINEAPPLE.get(), "파인애플");
            add(ModItems.RASPBERRY.get(), "라즈베리");
            add(ModItems.LETTUCE_SEEDS.get(), "상추 씨앗");
            add(ModItems.BELL_PEPPER_SEEDS.get(), "파프리카 씨앗");
            add(ModItems.BROCCOLI_SEEDS.get(), "브로콜리 씨앗");
            add(ModItems.CAESAR_SALAD.get(), "시저 샐러드");
            add(ModItems.BLT_SANDWICH.get(), "BLT 샌드위치");
            add(ModItems.PORK_SSAM.get(), "삼겹살 쌈");
            add(ModItems.RAW_STUFFED_BELL_PEPPER.get(), "날 속 채운 파프리카");
            add(ModItems.STUFFED_BELL_PEPPER.get(), "속 채운 파프리카");
            add(ModItems.BROCCOLI_CHEESE_SOUP.get(), "브로콜리 치즈 수프");
            add(ModItems.OATMEAL.get(), "오트밀");
            add(ModItems.RAW_OATMEAL_COOKIE.get(), "날 귀리 쿠키");
            add(ModItems.OATMEAL_COOKIE.get(), "귀리 쿠키");
            add(ModItems.PINEAPPLE_JUICE.get(), "파인애플 주스");
            add(ModItems.PINEAPPLE_FRIED_RICE.get(), "파인애플 볶음밥");
            add(ModItems.RAW_HAWAIIAN_PIZZA.get(), "날 하와이안 피자");
            add(ModItems.HAWAIIAN_PIZZA_SLICE.get(), "하와이안 피자 조각");
            add(ModItems.RASPBERRY_JAM.get(), "라즈베리잼");
            add(ModItems.RASPBERRY_TART.get(), "라즈베리 타르트");
            add(ModBlocks.HAWAIIAN_PIZZA.get(), "하와이안 피자");
            add(ModBlocks.LETTUCE_CROP.get(), "상추");
            add(ModBlocks.WILD_LETTUCE.get(), "야생 상추");
            add(ModBlocks.LETTUCE_CRATE.get(), "상추 상자");
            add(ModBlocks.BELL_PEPPER_CROP.get(), "파프리카");
            add(ModBlocks.WILD_BELL_PEPPER.get(), "야생 파프리카");
            add(ModBlocks.BELL_PEPPER_CRATE.get(), "파프리카 상자");
            add(ModBlocks.BROCCOLI_CROP.get(), "브로콜리");
            add(ModBlocks.WILD_BROCCOLI.get(), "야생 브로콜리");
            add(ModBlocks.BROCCOLI_CRATE.get(), "브로콜리 상자");
            add(ModBlocks.OATS_CROP.get(), "귀리");
            add(ModBlocks.WILD_OATS.get(), "야생 귀리");
            add(ModBlocks.OATS_BAG.get(), "귀리 자루");
            add(ModBlocks.PINEAPPLE_CROP.get(), "파인애플");
            add(ModBlocks.WILD_PINEAPPLE.get(), "야생 파인애플");
            add(ModBlocks.PINEAPPLE_CRATE.get(), "파인애플 상자");
            add(ModBlocks.RASPBERRY_CROP.get(), "라즈베리");
            add(ModBlocks.WILD_RASPBERRY.get(), "야생 라즈베리");
            add(ModBlocks.RASPBERRY_CRATE.get(), "라즈베리 상자");
            add(ModItems.TURNIP.get(), "순무");
            add(ModItems.CAULIFLOWER.get(), "콜리플라워");
            add(ModItems.ASPARAGUS.get(), "아스파라거스");
            add(ModItems.CELERY.get(), "셀러리");
            add(ModItems.RYE.get(), "호밀");
            add(ModItems.BLACKBERRY.get(), "블랙베리");
            add(ModItems.TURNIP_SEEDS.get(), "순무 씨앗");
            add(ModItems.CAULIFLOWER_SEEDS.get(), "콜리플라워 씨앗");
            add(ModItems.ASPARAGUS_SEEDS.get(), "아스파라거스 씨앗");
            add(ModItems.CELERY_SEEDS.get(), "셀러리 씨앗");
            add(ModItems.RYE_FLOUR.get(), "호밀가루");
            add(ModItems.RAW_RYE_BREAD.get(), "날 호밀빵");
            add(ModItems.RYE_BREAD.get(), "호밀빵");
            add(ModItems.PASTRAMI_SANDWICH.get(), "파스트라미 샌드위치");
            add(ModItems.POT_AU_FEU.get(), "포토푀");
            add(ModItems.MINESTRONE.get(), "미네스트로네");
            add(ModItems.RAW_CAULIFLOWER_GRATIN.get(), "날 콜리플라워 그라탱");
            add(ModItems.CAULIFLOWER_GRATIN.get(), "콜리플라워 그라탱");
            add(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get(), "날 아스파라거스 베이컨 말이");
            add(ModItems.BACON_WRAPPED_ASPARAGUS.get(), "아스파라거스 베이컨 말이");
            add(ModItems.BLACKBERRY_JAM.get(), "블랙베리잼");
            add(ModItems.RAW_BLACKBERRY_COBBLER.get(), "날 블랙베리 코블러");
            add(ModItems.BLACKBERRY_COBBLER.get(), "블랙베리 코블러");
            add(ModBlocks.TURNIP_CROP.get(), "순무");
            add(ModBlocks.WILD_TURNIP.get(), "야생 순무");
            add(ModBlocks.TURNIP_CRATE.get(), "순무 상자");
            add(ModBlocks.CAULIFLOWER_CROP.get(), "콜리플라워");
            add(ModBlocks.WILD_CAULIFLOWER.get(), "야생 콜리플라워");
            add(ModBlocks.CAULIFLOWER_CRATE.get(), "콜리플라워 상자");
            add(ModBlocks.ASPARAGUS_CROP.get(), "아스파라거스");
            add(ModBlocks.WILD_ASPARAGUS.get(), "야생 아스파라거스");
            add(ModBlocks.ASPARAGUS_CRATE.get(), "아스파라거스 상자");
            add(ModBlocks.CELERY_CROP.get(), "셀러리");
            add(ModBlocks.WILD_CELERY.get(), "야생 셀러리");
            add(ModBlocks.CELERY_CRATE.get(), "셀러리 상자");
            add(ModBlocks.RYE_CROP.get(), "호밀");
            add(ModBlocks.WILD_RYE.get(), "야생 호밀");
            add(ModBlocks.RYE_BAG.get(), "호밀 자루");
            add(ModBlocks.BLACKBERRY_CROP.get(), "블랙베리");
            add(ModBlocks.WILD_BLACKBERRY.get(), "야생 블랙베리");
            add(ModBlocks.BLACKBERRY_CRATE.get(), "블랙베리 상자");
            add(ModItems.ROSEMARY.get(), "로즈마리");
            add(ModItems.THYME.get(), "타임");
            add(ModItems.PARSLEY.get(), "파슬리");
            add(ModItems.OREGANO.get(), "오레가노");
            add(ModItems.SAFFRON.get(), "사프란");
            add(ModItems.LAVENDER.get(), "라벤더");
            add(ModItems.THYME_SEEDS.get(), "타임 씨앗");
            add(ModItems.PARSLEY_SEEDS.get(), "파슬리 씨앗");
            add(ModItems.OREGANO_SEEDS.get(), "오레가노 씨앗");
            add(ModItems.SAFFRON_BULB.get(), "사프란 알뿌리");
            add(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get(), "날 로즈마리 양갈비");
            add(ModItems.ROSEMARY_LAMB_CHOPS.get(), "로즈마리 양갈비");
            add(ModItems.CREAM_OF_MUSHROOM_SOUP.get(), "크림 버섯 수프");
            add(ModItems.AGLIO_E_OLIO.get(), "알리오 올리오");
            add(ModItems.GREEK_SALAD.get(), "그릭 샐러드");
            add(ModItems.PAELLA.get(), "파에야");
            add(ModItems.RAW_LAVENDER_SHORTBREAD.get(), "날 라벤더 쇼트브레드");
            add(ModItems.LAVENDER_SHORTBREAD.get(), "라벤더 쇼트브레드");
            add(ModItems.LAVENDER_TEA.get(), "라벤더차");
            add(ModBlocks.ROSEMARY_CROP.get(), "로즈마리");
            add(ModBlocks.WILD_ROSEMARY.get(), "야생 로즈마리");
            add(ModBlocks.ROSEMARY_CRATE.get(), "로즈마리 상자");
            add(ModBlocks.THYME_CROP.get(), "타임");
            add(ModBlocks.WILD_THYME.get(), "야생 타임");
            add(ModBlocks.THYME_CRATE.get(), "타임 상자");
            add(ModBlocks.PARSLEY_CROP.get(), "파슬리");
            add(ModBlocks.WILD_PARSLEY.get(), "야생 파슬리");
            add(ModBlocks.PARSLEY_CRATE.get(), "파슬리 상자");
            add(ModBlocks.OREGANO_CROP.get(), "오레가노");
            add(ModBlocks.WILD_OREGANO.get(), "야생 오레가노");
            add(ModBlocks.OREGANO_CRATE.get(), "오레가노 상자");
            add(ModBlocks.SAFFRON_CROP.get(), "사프란");
            add(ModBlocks.WILD_SAFFRON.get(), "야생 사프란");
            add(ModBlocks.SAFFRON_CRATE.get(), "사프란 상자");
            add(ModBlocks.LAVENDER_CROP.get(), "라벤더");
            add(ModBlocks.WILD_LAVENDER.get(), "야생 라벤더");
            add(ModBlocks.LAVENDER_CRATE.get(), "라벤더 상자");
            add(ModItems.LIME.get(), "라임");
            add(ModItems.PLUM.get(), "자두");
            add(ModItems.PERSIMMON.get(), "감");
            add(ModItems.POMEGRANATE.get(), "석류");
            add(ModItems.DRIED_PERSIMMON.get(), "곶감");
            add(ModItems.POMEGRANATE_JUICE.get(), "석류 주스");
            add(ModItems.PLUM_JAM.get(), "자두잼");
            add(ModItems.PAD_THAI.get(), "팟타이");
            add(ModItems.CEVICHE.get(), "세비체");
            add(ModItems.POMEGRANATE_CHICKEN.get(), "석류 닭고기 조림");
            add(ModBlocks.LIME_LEAVES.get(), "라임나무 잎");
            add(ModBlocks.LIME_SAPLING.get(), "라임나무 묘목");
            add(ModBlocks.LIME_CRATE.get(), "라임 상자");
            add(ModBlocks.PLUM_LEAVES.get(), "자두나무 잎");
            add(ModBlocks.PLUM_SAPLING.get(), "자두나무 묘목");
            add(ModBlocks.PLUM_CRATE.get(), "자두 상자");
            add(ModBlocks.PERSIMMON_LEAVES.get(), "감나무 잎");
            add(ModBlocks.PERSIMMON_SAPLING.get(), "감나무 묘목");
            add(ModBlocks.PERSIMMON_CRATE.get(), "감 상자");
            add(ModBlocks.POMEGRANATE_LEAVES.get(), "석류나무 잎");
            add(ModBlocks.POMEGRANATE_SAPLING.get(), "석류나무 묘목");
            add(ModBlocks.POMEGRANATE_CRATE.get(), "석류 상자");
            add(ModItems.LOTUS_ROOT.get(), "연근");
            add(ModItems.CRANBERRY.get(), "크랜베리");
            add(ModItems.BRAISED_LOTUS_ROOT.get(), "연근조림");
            add(ModItems.LOTUS_ROOT_CHIPS.get(), "연근 칩");
            add(ModItems.CRANBERRY_JUICE.get(), "크랜베리 주스");
            add(ModItems.CRANBERRY_JAM.get(), "크랜베리잼");
            add(ModItems.RAW_CRANBERRY_SCONE.get(), "날 크랜베리 스콘");
            add(ModItems.CRANBERRY_SCONE.get(), "크랜베리 스콘");
            add(ModItems.CRANBERRY_CHICKEN.get(), "크랜베리 닭고기");
            add(ModBlocks.LOTUS_ROOT_CROP.get(), "연근");
            add(ModBlocks.WILD_LOTUS_ROOT.get(), "야생 연근");
            add(ModBlocks.LOTUS_ROOT_CRATE.get(), "연근 상자");
            add(ModBlocks.CRANBERRY_CROP.get(), "크랜베리");
            add(ModBlocks.WILD_CRANBERRY.get(), "야생 크랜베리");
            add(ModBlocks.CRANBERRY_CRATE.get(), "크랜베리 상자");
            add(ModItems.MANGO.get(), "망고");
            add(ModItems.ALMOND.get(), "아몬드");
            add(ModItems.WALNUT.get(), "호두");
            add(ModItems.CHESTNUT.get(), "밤");
            add(ModItems.MANGO_JUICE.get(), "망고 주스");
            add(ModItems.MANGO_STICKY_RICE.get(), "망고 찹쌀밥");
            add(ModItems.RAW_ALMOND_COOKIE.get(), "날 아몬드 쿠키");
            add(ModItems.ALMOND_COOKIE.get(), "아몬드 쿠키");
            add(ModItems.RAW_WALNUT_PASTRY.get(), "날 호두과자");
            add(ModItems.WALNUT_PASTRY.get(), "호두과자");
            add(ModItems.ROASTED_CHESTNUTS.get(), "군밤");
            add(ModItems.CHESTNUT_RICE.get(), "밤밥");
            add(ModBlocks.MANGO_LEAVES.get(), "망고나무 잎");
            add(ModBlocks.MANGO_SAPLING.get(), "망고나무 묘목");
            add(ModBlocks.MANGO_CRATE.get(), "망고 상자");
            add(ModBlocks.ALMOND_LEAVES.get(), "아몬드나무 잎");
            add(ModBlocks.ALMOND_SAPLING.get(), "아몬드나무 묘목");
            add(ModBlocks.ALMOND_CRATE.get(), "아몬드 상자");
            add(ModBlocks.WALNUT_LEAVES.get(), "호두나무 잎");
            add(ModBlocks.WALNUT_SAPLING.get(), "호두나무 묘목");
            add(ModBlocks.WALNUT_CRATE.get(), "호두 상자");
            add(ModBlocks.CHESTNUT_LEAVES.get(), "밤나무 잎");
            add(ModBlocks.CHESTNUT_SAPLING.get(), "밤나무 묘목");
            add(ModBlocks.CHESTNUT_CRATE.get(), "밤 상자");
            add(ModItems.BANANA.get(), "바나나");
            add(ModItems.COCONUT.get(), "코코넛");
            add(ModItems.KIWI.get(), "키위");
            add(ModItems.KIWI_SEEDS.get(), "키위 씨앗");
            add(ModItems.BAMBOO_SHOOT.get(), "죽순");
            add(ModItems.SUNFLOWER_SEEDS.get(), "해바라기씨");
            add(ModItems.MUSKMELON_SLICE.get(), "머스크멜론 조각");
            add(ModItems.MUSKMELON_SEEDS.get(), "머스크멜론 씨앗");
            add(ModItems.BANANA_MILK.get(), "바나나 우유");
            add(ModItems.RAW_BANANA_BREAD.get(), "날 바나나 빵");
            add(ModItems.BANANA_BREAD.get(), "바나나 빵");
            add(ModItems.COCONUT_MILK.get(), "코코넛 밀크");
            add(ModItems.GREEN_CURRY.get(), "그린 커리");
            add(ModItems.KIWI_JUICE.get(), "키위 주스");
            add(ModItems.BAMBOO_SHOOT_RICE.get(), "죽순밥");
            add(ModItems.ROASTED_SUNFLOWER_SEEDS.get(), "볶은 해바라기씨");
            add(ModItems.SUNFLOWER_OIL.get(), "해바라기씨유");
            add(ModItems.MUSKMELON_JUICE.get(), "머스크멜론 주스");
            add(ModItems.RAW_MELON_BREAD.get(), "날 멜론빵");
            add(ModItems.MELON_BREAD.get(), "멜론빵");
            add(ModBlocks.BANANA_LEAVES.get(), "바나나나무 잎");
            add(ModBlocks.BANANA_SAPLING.get(), "바나나나무 묘목");
            add(ModBlocks.BANANA_CRATE.get(), "바나나 상자");
            add(ModBlocks.COCONUT_LEAVES.get(), "코코넛나무 잎");
            add(ModBlocks.COCONUT_SAPLING.get(), "코코넛나무 묘목");
            add(ModBlocks.COCONUT_CRATE.get(), "코코넛 상자");
            add(ModBlocks.KIWI_CROP.get(), "키위 덩굴");
            add(ModBlocks.WILD_KIWI.get(), "야생 키위");
            add(ModBlocks.KIWI_CRATE.get(), "키위 상자");
            add(ModBlocks.BAMBOO_SHOOT_CROP.get(), "죽순");
            add(ModBlocks.WILD_BAMBOO_SHOOT.get(), "야생 죽순");
            add(ModBlocks.BAMBOO_SHOOT_CRATE.get(), "죽순 상자");
            add(ModBlocks.SUNFLOWER_SEEDS_CROP.get(), "해바라기 작물");
            add(ModBlocks.WILD_SUNFLOWER_SEEDS.get(), "야생 해바라기");
            add(ModBlocks.SUNFLOWER_SEEDS_BAG.get(), "해바라기씨 자루");
            add(ModBlocks.MUSKMELON.get(), "머스크멜론");
            add(ModBlocks.MUSKMELON_STEM.get(), "머스크멜론 줄기");
            add(ModBlocks.ATTACHED_MUSKMELON_STEM.get(), "붙은 머스크멜론 줄기");
            add(ModItems.CINNAMON.get(), "계피");
            add(ModItems.VANILLA_POD.get(), "바닐라 꼬투리");
            add(ModItems.VANILLA_BEAN.get(), "바닐라 빈");
            add(ModItems.RAW_CINNAMON_ROLL.get(), "날 시나몬 롤");
            add(ModItems.CINNAMON_ROLL.get(), "시나몬 롤");
            add(ModItems.RAW_HOTTEOK.get(), "날 호떡");
            add(ModItems.HOTTEOK.get(), "호떡");
            add(ModItems.EGG_DIPPED_BREAD.get(), "달걀물 입힌 빵");
            add(ModItems.FRENCH_TOAST.get(), "프렌치 토스트");
            add(ModItems.SUJEONGGWA.get(), "수정과");
            add(ModItems.VANILLA_ICE_CREAM.get(), "바닐라 아이스크림");
            add(ModItems.VANILLA_MILKSHAKE.get(), "바닐라 밀크셰이크");
            add(ModBlocks.CINNAMON_LOG.get(), "계피나무 원목");
            add(ModBlocks.STRIPPED_CINNAMON_LOG.get(), "껍질 벗긴 계피나무 원목");
            add(ModBlocks.CINNAMON_LEAVES.get(), "계피나무 잎");
            add(ModBlocks.CINNAMON_SAPLING.get(), "계피나무 묘목");
            add(ModBlocks.VANILLA_VINE.get(), "바닐라 덩굴");
            add(ModBlocks.CINNAMON_CRATE.get(), "계피 상자");
            add(ModBlocks.VANILLA_BEAN_CRATE.get(), "바닐라 빈 상자");
            add(ModItems.GREEN_PLUM.get(), "매실");
            add(ModItems.SUGARED_GREEN_PLUMS.get(), "설탕에 재운 매실");
            add(ModItems.GREEN_PLUM_SYRUP.get(), "매실청");
            add(ModItems.GREEN_PLUM_WINE.get(), "매실주");
            add(ModItems.SPARKLING_MUST.get(), "스파클링 밑술");
            add(ModItems.SPARKLING_WINE.get(), "스파클링 와인");
            add(ModBlocks.GREEN_PLUM_LEAVES.get(), "매실나무 잎");
            add(ModBlocks.GREEN_PLUM_SAPLING.get(), "매실나무 묘목");
            add(ModBlocks.GREEN_PLUM_CRATE.get(), "매실 상자");
            add(ModItems.TOFU.get(), "두부");
            add(ModItems.MAPO_TOFU.get(), "마파두부");
            add(ModItems.SWEET_AND_SOUR_PORK.get(), "탕수육");
            add(ModItems.MALATANG.get(), "마라탕");
            add(ModItems.ONIGIRI.get(), "주먹밥");
            add(ModItems.UDON.get(), "우동");
            add(ModItems.RAMEN.get(), "라멘");
            add(ModItems.BATTERED_PORK.get(), "튀김옷 입힌 돼지고기");
            add(ModItems.TONKATSU.get(), "돈카츠");
            add(ModItems.KATSUDON.get(), "가츠동");
            add(ModItems.BATTERED_TEMPURA.get(), "튀김옷 입힌 생선과 채소");
            add(ModItems.TEMPURA.get(), "덴푸라");

            add(ModItems.SOYBEAN.get(), "대두");
            add(ModBlocks.SOYBEAN_CROP.get(), "대두 작물");
            add(ModBlocks.WILD_SOYBEAN.get(), "야생 대두");

            add(ModItems.STRAWBERRY.get(), "딸기");
            add(ModItems.STRAWBERRY_SEEDS.get(), "딸기 씨앗");
            add(ModBlocks.STRAWBERRY_CROP.get(), "딸기 작물");
            add(ModBlocks.WILD_STRAWBERRY.get(), "야생 딸기");

            add(ModItems.WHEAT_FLOUR.get(), "밀가루");
            add(ModItems.CHILI_POWDER.get(), "고춧가루");
            add(ModItems.ORANGE_JUICE.get(), "오렌지 주스");
            add(ModItems.APPLE_JUICE.get(), "사과 주스");
            add(ModItems.LEMON_JUICE.get(), "레몬즙");
            add(ModItems.PEACH_JUICE.get(), "복숭아 주스");
            add(ModItems.PEAR_JUICE.get(), "배 주스");
            add(ModItems.CHERRY_PIE.get(), "체리 파이");
            add(ModItems.CHERRY_PIE_SLICE.get(), "체리 파이 조각");
            add(ModItems.PEACH_COMPOTE.get(), "복숭아 콤포트");
            add(ModItems.STEAMED_PEAR.get(), "배숙");
            add(ModItems.SEASONED_NAPA_CABBAGE.get(), "양념 버무린 배추");
            add(ModItems.SEASONED_RADISH.get(), "양념 버무린 무");
            add(ModItems.KIMCHI.get(), "김치");
            add(ModItems.KKAKDUGI.get(), "깍두기");
            add(ModItems.PICKLING_CUCUMBERS.get(), "피클용 썬 오이");
            add(ModItems.PICKLE.get(), "피클");
            add(ModBlocks.GRILL.get(), "석쇠");
            add(ModItems.MARINATED_BEEF.get(), "간장 양념 소고기");
            add(ModItems.MARINATED_PORK.get(), "고추장 양념 돼지고기");
            add(ModItems.BULGOGI.get(), "불고기");
            add(ModItems.WHIPPED_CREAM.get(), "생크림");
            add(ModItems.CHOCOLATE.get(), "초콜릿");
            add(ModItems.CARAMEL.get(), "캐러멜");
            add(ModItems.RAW_CHOUX.get(), "날 슈");
            add(ModItems.CHOUX.get(), "슈");
            add(ModItems.CREAM_PUFF.get(), "슈크림");
            add(ModItems.TIRAMISU.get(), "티라미수");
            add(ModItems.STRAWBERRY_SHORTCAKE.get(), "딸기 생크림 케이크");
            add(ModItems.MILK_ICE_CREAM.get(), "우유 아이스크림");
            add(ModItems.STRAWBERRY_ICE_CREAM.get(), "딸기 아이스크림");
            add(ModItems.CHOCOLATE_ICE_CREAM.get(), "초콜릿 아이스크림");
            add(ModItems.CAFE_MOCHA.get(), "카페모카");
            add(ModItems.CARAMEL_POPCORN.get(), "캐러멜 팝콘");
            add(ModItems.KETCHUP.get(), "케첩");
            add(ModItems.MAYONNAISE.get(), "마요네즈");
            add(ModItems.RAW_SAUSAGE.get(), "생소시지");
            add(ModItems.SAUSAGE.get(), "구운 소시지");
            add(ModItems.HOT_DOG.get(), "핫도그");
            add(ModItems.BATTERED_SAUSAGE.get(), "튀김옷 입힌 소시지");
            add(ModItems.CORN_DOG.get(), "콘도그");
            add(ModItems.POTATO_SALAD.get(), "감자 샐러드");
            add(ModItems.OMURICE.get(), "오므라이스");
            add(ModItems.CHICKEN_MAYO_RICE.get(), "치킨마요 덮밥");
            add(ModItems.BUDAE_JJIGAE.get(), "부대찌개");
            add(ModItems.CORNMEAL.get(), "옥수수가루");
            add(ModItems.POTATO_STARCH.get(), "감자전분");
            add(ModItems.BARLEY_FLOUR.get(), "보리가루");
            add(ModItems.SOYBEAN_FLOUR.get(), "콩가루");
            add(ModItems.HERB_POWDER.get(), "허브 가루");
            add(ModItems.UDON_NOODLES.get(), "우동면");
            add(ModItems.RAMEN_NOODLES.get(), "라멘면");
            add(ModItems.SOMYEON.get(), "소면");
            add(ModItems.YOGURT.get(), "요구르트");
            add(ModItems.CONDENSED_MILK.get(), "연유");
            add(ModItems.MOZZARELLA.get(), "모차렐라");
            add(ModItems.CHEDDAR.get(), "체다치즈");
            add(ModItems.VANILLA_CREAM.get(), "바닐라 크림");
            add(ModItems.COCOA_BUTTER.get(), "코코아 버터");
            add(ModItems.COOKIE_DOUGH.get(), "쿠키 반죽");
            add(ModItems.FRUIT_PUREE.get(), "과일 퓌레");
            add(ModItems.CORN_OIL.get(), "옥수수유");
            add(ModItems.PEANUT_OIL.get(), "땅콩기름");
            add(ModItems.BARBECUE_SAUCE.get(), "바비큐 소스");
            add(ModItems.CHILI_SAUCE.get(), "칠리소스");
            add(ModItems.SALAMI.get(), "살라미");
            add(ModItems.SOY_MILK.get(), "두유");
            add(ModItems.FRIED_TOFU.get(), "유부");
            add(ModItems.FRUIT_YOGURT.get(), "과일 요구르트");
            add(ModItems.CHEESEBURGER.get(), "치즈버거");
            add(ModItems.BARBECUE_RIBS.get(), "바비큐 폭립");
            add(ModItems.YANGNYEOM_CHICKEN.get(), "양념치킨");
            add(ModItems.KONGGUKSU.get(), "콩국수");
            add(ModItems.YUBUCHOBAP.get(), "유부초밥");
            add(ModItems.INJEOLMI.get(), "인절미");
            add(ModItems.BARLEY_CAKE.get(), "보리개떡");
            add(ModItems.SEASONED_STEAK.get(), "마늘 버터 바른 소고기");
            add(ModItems.GARLIC_BUTTER_STEAK.get(), "마늘 버터 스테이크");
            add(ModItems.BATTERED_CHEESE.get(), "튀김옷 입힌 치즈");
            add(ModItems.CHEESE_STICKS.get(), "치즈스틱");
            add(ModItems.STRAWBERRY_MILKSHAKE.get(), "딸기 밀크셰이크");
            add(ModItems.CHOCOLATE_MILKSHAKE.get(), "초콜릿 밀크셰이크");
            add(ModItems.JEYUK.get(), "제육");
            add(ModBlocks.SMOKEHOUSE.get(), "훈연실");
            add(ModBlocks.BUTTER_CHURN.get(), "버터 제조기");
            add(ModBlocks.CHEESE_STATION.get(), "치즈 제조대");
            add(ModBlocks.AGING_RACK.get(), "숙성 선반");
            add(ModItems.BUTTER.get(), "버터");
            add(ModBlocks.FRESH_CHEESE_WHEEL.get(), "생치즈 덩이");
            add(ModBlocks.AGED_CHEESE_WHEEL.get(), "숙성 치즈 덩이");
            add(ModItems.CHEESE_SLICE.get(), "치즈 조각");
            add(ModItems.CHEESE_SANDWICH.get(), "치즈 샌드위치");
            add(ModItems.GRILLED_CHEESE_SANDWICH.get(), "치즈 샌드위치 구이");
            add(ModItems.RAW_CHEESE_PIZZA.get(), "날 치즈 피자");
            add(ModBlocks.CHEESE_PIZZA.get(), "치즈 피자");
            add(ModItems.CHEESE_PIZZA_SLICE.get(), "치즈 피자 조각");
            add(ModItems.RAW_MUSHROOM_PIZZA.get(), "날 버섯 피자");
            add(ModBlocks.MUSHROOM_PIZZA.get(), "버섯 피자");
            add(ModItems.MUSHROOM_PIZZA_SLICE.get(), "버섯 피자 조각");
            add(ModItems.RAW_SMOKED_MEAT_PIZZA.get(), "날 훈제 고기 피자");
            add(ModBlocks.SMOKED_MEAT_PIZZA.get(), "훈제 고기 피자");
            add(ModItems.SMOKED_MEAT_PIZZA_SLICE.get(), "훈제 고기 피자 조각");
            add(ModItems.BUTTER_POTATO.get(), "버터 감자구이");
            add(ModBlocks.PASTA_MAKER.get(), "제면기");
            add(ModItems.RAW_NOODLES.get(), "생면");
            add(ModItems.KALGUKSU.get(), "칼국수");
            add(ModItems.BIBIM_GUKSU.get(), "비빔국수");
            add(ModItems.CREAM_PASTA.get(), "크림 파스타");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making", "제면");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making.cutter.wide", "넓은 칼날");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making.cutter.thin", "가는 칼날");
            add("jei." + FarmersElation.MOD_ID + ".pasta_making.cranks", "손잡이 %s번");
            add(GrowthConditions.CHARGE_KEY, "땅의 기운 %s/%s");
            add(GrowthConditions.NO_CHARGE_KEY, "자라지 않음: %s의 기운이 다 빠짐 (가로 4칸 안에 원천 필요)");
            add(GrowthConditions.NETHER_GREENHOUSE_KEY, "자라지 않음: 네더 밖에서는 위 %s칸 안에 네더 온실 유리 필요");
            add(GrowthConditions.END_GREENHOUSE_KEY, "자라지 않음: 엔드 밖에서는 위 %s칸 안에 엔드 온실 유리 필요");
            add(GrowthConditions.NO_CRYSTAL_KEY, "자라지 않음: 4칸 안에 충전된 엔드 에너지 결정 필요");
            add(ModBlocks.PRESERVING_JAR.get(), "보존용 항아리");
            add(ModItems.STRAWBERRY_JAM.get(), "딸기잼");
            add(ModItems.CHERRY_JAM.get(), "체리잼");
            add(ModItems.PEACH_JAM.get(), "복숭아잼");
            add(ModItems.GRAPE_JAM.get(), "포도잼");
            add(ModItems.ORANGE_MARMALADE.get(), "오렌지 마멀레이드");
            add(ModItems.LEMON_CHEONG.get(), "레몬청");
            add(ModItems.JAM_TOAST.get(), "버터 잼 토스트");
            add(ModItems.LEMON_TEA.get(), "레몬차");
            add("jei." + FarmersElation.MOD_ID + ".preserving", "잼 담그기");
            add(ModItems.CHEESE_OMELETTE.get(), "치즈 오믈렛");
            add(ModItems.CHEESE_TTEOKBOKKI.get(), "치즈 떡볶이");
            add("jei." + FarmersElation.MOD_ID + ".aging", "숙성");
            add("jei." + FarmersElation.MOD_ID + ".churning", "버터 젓기");
            add("jei." + FarmersElation.MOD_ID + ".churning.churns", "%s번 젓기");
            add("jei." + FarmersElation.MOD_ID + ".cheese_making", "치즈 만들기");
            add("jei." + FarmersElation.MOD_ID + ".culturing", "효모 배양");
            add("jei." + FarmersElation.MOD_ID + ".composting", "퇴비 만들기");
            add("jei." + FarmersElation.MOD_ID + ".honey_making", "별빛 꿀 만들기");
            add("jei." + FarmersElation.MOD_ID + ".chilling", "와인 냉각");
            add("jei." + FarmersElation.MOD_ID + ".chilling.ice", "얼음 %s칸, %s초");
            add("jei." + FarmersElation.MOD_ID + ".bottling", "병입");
            add("jei." + FarmersElation.MOD_ID + ".wine_aging", "와인 숙성");
            add("jei." + FarmersElation.MOD_ID + ".wine_aging.days", "오크통에서 %s일");
            add("jei." + FarmersElation.MOD_ID + ".info.compost_bin", "퇴비통에 넣을 수 있는 것을 들고 우클릭해 가득 채운다 (작물 25개쯤). 다 삭으면 유기 퇴비가 되고, 빈손으로 우클릭해 꺼낸다.");
            add("jei." + FarmersElation.MOD_ID + ".info.butter", "버터 제조기에 우유 양동이를 붓고 빈손으로 우클릭해 저으면 버터가 나온다.");
            add("jei." + FarmersElation.MOD_ID + ".info.fresh_cheese_wheel", "치즈 제조대에 우유 양동이를 붓고 레몬즙을 넣는다. 우유가 엉기면 빈손으로 우클릭해 생치즈 덩이를 꺼낸다. 숙성 선반에서 숙성하면 칼로 잘라 먹는 숙성 치즈 덩이가 된다.");
            add(ModBlocks.ROTISSERIE.get(), "회전식 구이대");
            add(ModItems.SEASONED_WHOLE_CHICKEN.get(), "양념 통닭");
            add(ModItems.ROTISSERIE_CHICKEN.get(), "통닭구이");
            add(ModItems.RAW_PORCHETTA.get(), "날 포르케타");
            add(ModItems.PORCHETTA.get(), "포르케타");
            add(ModItems.RAW_KEBAB_MEAT.get(), "날 케밥 고기");
            add(ModItems.KEBAB_MEAT.get(), "케밥 고기");
            add(ModItems.DONER_KEBAB.get(), "도네르 케밥");
            add("jei." + FarmersElation.MOD_ID + ".spit_roasting", "꼬챙이 구이");
            add(ModItems.SMOKED_SALMON.get(), "훈제 연어");
            add(ModItems.SMOKED_CHICKEN.get(), "훈제 닭");
            add(ModItems.SMOKED_BEEF.get(), "훈제 소고기");
            add("jei." + FarmersElation.MOD_ID + ".smoking", "훈연");
            add("jei." + FarmersElation.MOD_ID + ".grilling", "석쇠 굽기");
            add(ModItems.FRESH_MEJU.get(), "생메주");
            add(ModItems.MEJU.get(), "메주");
            add(ModItems.DOENJANG.get(), "된장");
            add(ModItems.GOCHUJANG_BASE.get(), "고추장 반죽");
            add(ModItems.GOCHUJANG.get(), "고추장");
            add(ModItems.SOY_SAUCE.get(), "간장");
            add(ModItems.DOENJANG_JJIGAE.get(), "된장찌개");
            add(ModItems.TTEOKBOKKI.get(), "떡볶이");
            add(ModItems.BIBIMBAP.get(), "비빔밥");
            add(ModItems.SOY_SAUCE_EGG_RICE.get(), "간장계란밥");
            add(ModItems.KIMBAP.get(), "김밥");
            add(ModItems.KIMCHI_JJIGAE.get(), "김치찌개");
            add(ModItems.KIMCHI_FRIED_RICE.get(), "김치볶음밥");
            add(ModItems.GRAPE_JUICE.get(), "포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.RED_GRAPE.get()), "적포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.WHITE_GRAPE.get()), "청포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.BLACK_GRAPE.get()), "흑포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.PINK_GRAPE.get()), "분홍포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.MUSCAT_GRAPE.get()), "머스캣 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.GOLDEN_GRAPE.get()), "황금포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.FROST_GRAPE.get()), "서리포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.WILD_GRAPE.get()), "야생포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.CRIMSON_GRAPE.get()), "진홍포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.SOUL_GRAPE.get()), "영혼포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.VOID_GRAPE.get()), "공허포도 주스");
            add(ModItems.GRAPE_JUICE.get().varietyDescriptionId(ModItems.STARLIGHT_GRAPE.get()), "별빛포도 주스");
            dragonWines("미숙성 드래곤 와인", "드래곤 와인", "병입 드래곤 와인", "드래곤 와인 한 잔");
            youngWines("미숙성 와인", "미숙성 레드 와인", "미숙성 화이트 와인", "미숙성 흑포도 와인", "미숙성 로제 와인",
                    "미숙성 머스캣 와인", "미숙성 황금 와인", "미숙성 아이스 와인", "미숙성 야생포도 와인",
                    "미숙성 진홍빛 와인", "미숙성 영혼 와인", "미숙성 공허 와인",
                    "미숙성 별빛 와인");
            add(ModItems.YEAST.get(), "효모");
            agedWines("와인", "레드 와인", "화이트 와인", "흑포도 와인", "로제 와인", "머스캣 와인", "황금 와인",
                    "아이스 와인", "야생포도 와인", "진홍빛 와인", "영혼 와인", "공허 와인", "별빛 와인");
            bottledWines("병입 와인", "병입 레드 와인", "병입 화이트 와인", "병입 흑포도 와인", "병입 로제 와인",
                    "병입 머스캣 와인", "병입 황금 와인", "병입 아이스 와인", "병입 야생포도 와인",
                    "병입 진홍빛 와인", "병입 영혼 와인", "병입 공허 와인",
                    "병입 별빛 와인");
            add(ModItems.EMPTY_WINE_BOTTLE.get(), "빈 와인병");
            add(ModItems.CORK.get(), "코르크");
            add(ModBlocks.APPLE_LEAVES.get(), "사과나무 잎");
            add(ModBlocks.APPLE_SAPLING.get(), "사과나무 묘목");
            add(ModItems.ORANGE.get(), "오렌지");
            add(ModBlocks.ORANGE_LEAVES.get(), "오렌지나무 잎");
            add(ModBlocks.ORANGE_SAPLING.get(), "오렌지나무 묘목");
            add(ModItems.OLIVE.get(), "올리브");
            add(ModBlocks.OLIVE_LEAVES.get(), "올리브나무 잎");
            add(ModBlocks.OLIVE_SAPLING.get(), "올리브나무 묘목");
            add(ModItems.LEMON.get(), "레몬");
            add(ModBlocks.LEMON_LEAVES.get(), "레몬나무 잎");
            add(ModBlocks.LEMON_SAPLING.get(), "레몬나무 묘목");
            add(ModItems.PEACH.get(), "복숭아");
            add(ModBlocks.PEACH_LEAVES.get(), "복숭아나무 잎");
            add(ModBlocks.PEACH_SAPLING.get(), "복숭아나무 묘목");
            add(ModItems.PEAR.get(), "배");
            add(ModBlocks.PEAR_LEAVES.get(), "배나무 잎");
            add(ModBlocks.PEAR_SAPLING.get(), "배나무 묘목");
            add(ModItems.CHERRY.get(), "체리");
            add(ModBlocks.CHERRY_LEAVES.get(), "체리나무 잎");
            add(ModBlocks.CHERRY_SAPLING.get(), "체리나무 묘목");
            add(ModItems.OLIVE_OIL.get(), "올리브유");
            add(ModItems.POTATO_SLICES.get(), "감자 조각");
            add(ModItems.FRENCH_FRIES.get(), "감자튀김");
            add(ModItems.BATTERED_CHICKEN.get(), "튀김옷 입힌 닭고기");
            add(ModItems.BATTERED_ONION.get(), "튀김옷 입힌 양파");
            add(ModItems.FRIED_CHICKEN.get(), "프라이드치킨");
            add(ModItems.ONION_RINGS.get(), "양파링");
            add(ModItems.DONUT.get(), "도넛");
            add(ModItems.POPCORN.get(), "팝콘");
            add(ModItems.RAW_DUMPLING.get(), "생만두");
            add(ModItems.STEAMED_DUMPLING.get(), "찐만두");
            add(ModItems.STEAMED_BUN.get(), "찐빵");
            add(ModItems.STEAMED_CORN.get(), "찐 옥수수");
            add(ModItems.RICE_CAKE.get(), "떡");
            add(ModBlocks.MILLSTONE.get(), "맷돌");
            add(ModBlocks.KNEADING_BOARD.get(), "반죽대");
            add(ModBlocks.GRAPE_TRELLIS.get(), "포도 지지대");
            add(ModBlocks.IRON_TRELLIS.get(), "철제 지지대");
            add(ModBlocks.RED_GRAPE_BUSH.get(), "적포도 덤불");
            add(ModBlocks.WHITE_GRAPE_BUSH.get(), "청포도 덤불");
            add(ModBlocks.BLACK_GRAPE_BUSH.get(), "흑포도 덤불");
            add(ModBlocks.PINK_GRAPE_BUSH.get(), "분홍포도 덤불");
            add(ModBlocks.MUSCAT_GRAPE_BUSH.get(), "머스캣 덤불");
            add(ModBlocks.GOLDEN_GRAPE_BUSH.get(), "황금포도 덤불");
            add(ModBlocks.FROST_GRAPE_BUSH.get(), "서리포도 덤불");
            add(ModBlocks.WILD_GRAPE_BUSH.get(), "야생포도 덤불");
            add(ModBlocks.CRIMSON_GRAPE_BUSH.get(), "진홍포도 덤불");
            add(ModBlocks.SOUL_GRAPE_BUSH.get(), "영혼포도 덤불");
            add(ModBlocks.VOID_GRAPE_BUSH.get(), "공허포도 덤불");
            add(ModBlocks.STARLIGHT_GRAPE_BUSH.get(), "별빛포도 덤불");
            add(ModItems.RED_GRAPE.get(), "적포도");
            add(ModBlocks.RED_GRAPE_VINE.get(), "적포도 덩굴");
            add(ModItems.WHITE_GRAPE.get(), "청포도");
            add(ModBlocks.WHITE_GRAPE_VINE.get(), "청포도 덩굴");
            add(ModItems.BLACK_GRAPE.get(), "흑포도");
            add(ModBlocks.BLACK_GRAPE_VINE.get(), "흑포도 덩굴");
            add(ModItems.PINK_GRAPE.get(), "분홍포도");
            add(ModBlocks.PINK_GRAPE_VINE.get(), "분홍포도 덩굴");
            add(ModItems.MUSCAT_GRAPE.get(), "머스캣");
            add(ModBlocks.MUSCAT_GRAPE_VINE.get(), "머스캣 덩굴");
            add(ModItems.GOLDEN_GRAPE.get(), "황금포도");
            add(ModBlocks.GOLDEN_GRAPE_VINE.get(), "황금포도 덩굴");
            add(ModItems.FROST_GRAPE.get(), "서리포도");
            add(ModBlocks.FROST_GRAPE_VINE.get(), "서리포도 덩굴");
            add(ModItems.WILD_GRAPE.get(), "야생포도");
            add(ModBlocks.WILD_GRAPE_VINE.get(), "야생포도 덩굴");
            add(ModItems.CRIMSON_GRAPE.get(), "진홍포도");
            add(ModBlocks.CRIMSON_GRAPE_VINE.get(), "진홍포도 덩굴");
            add(ModItems.SOUL_GRAPE.get(), "영혼포도");
            add(ModBlocks.SOUL_GRAPE_VINE.get(), "영혼포도 덩굴");
            add(ModItems.VOID_GRAPE.get(), "공허포도");
            add(ModBlocks.VOID_GRAPE_VINE.get(), "공허포도 덩굴");
            add(ModItems.STARLIGHT_GRAPE.get(), "별빛포도");
            add(ModBlocks.STARLIGHT_GRAPE_VINE.get(), "별빛포도 덩굴");
            add(ModBlocks.VOLCANIC_SOIL.get(), "화산 토양");
            add(ModBlocks.LAVA_IRRIGATION_CHANNEL.get(), "용암 관개로");
            add(ModBlocks.END_SOIL.get(), "엔드 토양");
            add(ModBlocks.RICH_BASALT.get(), "비옥한 현무암");
            add(ModBlocks.RICH_VOLCANIC_SOIL.get(), "비옥한 화산 토양");
            add(ModBlocks.CRIMSON_FARMLAND.get(), "진홍빛 경작지");
            add(ModBlocks.WARPED_FARMLAND.get(), "뒤틀린 경작지");
            add(ModBlocks.RICH_SOUL_SOIL.get(), "비옥한 영혼 흙");
            add(ModBlocks.ASH_COMPOST.get(), "재 퇴비");
            add(ModBlocks.NETHER_GREENHOUSE_GLASS.get(), "네더 온실 유리");
            add(ModItems.MAGMA_FERTILIZER.get(), "마그마 비료");
            add(ModItems.SOUL_FERTILIZER.get(), "영혼 비료");
            add(ModItems.VOID_FERTILIZER.get(), "공허 비료");
            add(ModBlocks.END_GREENHOUSE_GLASS.get(), "엔드 온실 유리");
            add(ModBlocks.END_ENERGY_CRYSTAL.get(), "엔드 에너지 결정");
            add(ModBlocks.RICH_END_STONE.get(), "비옥한 엔드 돌");
            add(ModBlocks.RICH_END_SOIL.get(), "비옥한 엔드 토양");
            add(ModBlocks.VOID_FARMLAND.get(), "공허 경작지");
            add(ModBlocks.STARLIGHT_FARMLAND.get(), "별빛 경작지");
            add(ModBlocks.CHORUS_COMPOST.get(), "코러스 퇴비");
            add(ModBlocks.STARLIGHT_LANTERN.get(), "별빛 등불");
            add(ModItems.STARLIGHT_FERTILIZER.get(), "별빛 비료");
            add(ModItems.VOID_POTATO.get(), "공허감자");
            add(ModItems.BAKED_VOID_POTATO.get(), "구운 공허감자");
            add(ModItems.VOID_POTATO_SOUP.get(), "공허감자 수프");
            add(ModItems.FLAME_PEPPER_STEW.get(), "화염고추 스튜");
            add(ModItems.BAKED_ASH_POTATO.get(), "잿빛 감자구이");
            add(ModItems.ASH_BREAD.get(), "재밀빵");
            add(ModItems.MAGMA_TOMATO_PASTA.get(), "마그마 토마토 파스타");
            add(ModItems.INFERNAL_SPICY_STEW.get(), "지옥의 매운 스튜");
            add(ModItems.WINE_BRAISED_BEEF_BLOCK.get(), "포도주 소고기찜");
            add(ModItems.WINE_BRAISED_BEEF.get(), "포도주 소고기찜 한 그릇");
            add(ModItems.CHEESE_PLATTER_BLOCK.get(), "치즈 플래터");
            add(ModItems.CHEESE_PLATTER.get(), "치즈 플래터 한 몫");
            add(ModItems.SEAFOOD_PLATTER_BLOCK.get(), "해산물 모둠");
            add(ModItems.SEAFOOD_PLATTER.get(), "해산물 모둠 한 그릇");
            add(ModItems.RAW_ROAST_PIG.get(), "손질한 통돼지");
            add(ModItems.ROAST_PIG_BLOCK.get(), "통돼지구이");
            add(ModItems.ROAST_PIG.get(), "통돼지구이 한 그릇");
            add(ModItems.IRON_SICKLE.get(), "철 낫");
            add(ModItems.FRUIT_PICKER.get(), "과일 수확기");
            add(ModBlocks.FERTILIZER_SPREADER.get(), "비료 살포기");
            add(ModBlocks.IRRIGATION_CHANNEL.get(), "관개 수로");
            add(ModBlocks.COMPOST_BIN.get(), "퇴비 상자");
            add(ModBlocks.SPRINKLER.get(), "스프링클러");
            add(ModBlocks.SCARECROW.get(), "허수아비");
            add(ModItems.SEED_POUCH.get(), "종자 주머니");
            add(me.moonscenty.farmerselation.item.PouchItem.CONTENTS_KEY, "%1$s: %2$s/%3$s");
            add(me.moonscenty.farmerselation.item.SeedPouchItem.EMPTY_KEY, "비어 있음 (웅크리고 사용하면 씨앗을 담음)");
            add(ModItems.FERTILIZER_POUCH.get(), "비료 주머니");
            add(me.moonscenty.farmerselation.item.FertilizerPouchItem.EMPTY_KEY, "비어 있음 (웅크리고 사용하면 비료를 담음)");
            add(ModBlocks.FERMENTATION_JAR.get(), "발효 항아리");
            add("jei." + FarmersElation.MOD_ID + ".jar_fermenting", "항아리 발효");
            add(ModBlocks.GARLIC_CRATE.get(), "마늘 상자");
            add(ModBlocks.CHILI_PEPPER_CRATE.get(), "고추 상자");
            add(ModBlocks.CORN_CRATE.get(), "옥수수 상자");
            add(ModBlocks.STRAWBERRY_CRATE.get(), "딸기 상자");
            add(ModBlocks.ORANGE_CRATE.get(), "오렌지 상자");
            add(ModBlocks.OLIVE_CRATE.get(), "올리브 상자");
            add(ModBlocks.FLAME_PEPPER_CRATE.get(), "화염고추 상자");
            add(ModBlocks.MAGMA_TOMATO_CRATE.get(), "마그마 토마토 상자");
            add(ModBlocks.ASH_POTATO_CRATE.get(), "잿빛 감자 상자");
            add(ModBlocks.GOLDEN_ROOT_CRATE.get(), "황금뿌리 상자");
            add(ModBlocks.VOID_POTATO_CRATE.get(), "공허감자 상자");
            add(ModBlocks.LEMON_CRATE.get(), "레몬 상자");
            add(ModBlocks.NAPA_CABBAGE_CRATE.get(), "배추 상자");
            add(ModBlocks.RADISH_CRATE.get(), "무 상자");
            add(ModBlocks.GREEN_ONION_CRATE.get(), "대파 상자");
            add(ModBlocks.GINGER_CRATE.get(), "생강 상자");
            add(ModBlocks.CUCUMBER_CRATE.get(), "오이 상자");
            add(ModBlocks.HOPS_CRATE.get(), "홉 상자");
            add(ModBlocks.DATE_CRATE.get(), "대추야자 상자");
            add(ModBlocks.DRAGON_FRUIT_CRATE.get(), "용과 상자");
            add(ModBlocks.FIG_CRATE.get(), "무화과 상자");
            add(ModBlocks.ALOE_CRATE.get(), "알로에 상자");
            add(ModBlocks.DATE_BUNCH.get(), "대추야자 송이");
            add(ModBlocks.DRIED_FIG_STRING.get(), "말린 무화과 줄");
            add(ModBlocks.GARLIC_BRAID.get(), "마늘 타래");
            add(ModBlocks.CHILI_PEPPER_STRING.get(), "고추 줄");
            add(ModBlocks.CORN_BUNCH.get(), "옥수수 다발");
            add(ModBlocks.DRIED_HOPS_BUNCH.get(), "말린 홉 다발");
            add(ModBlocks.FLAME_PEPPER_STRING.get(), "화염고추 줄");
            add(ModBlocks.BLUE_FLAME_PEPPER_STRING.get(), "청염고추 줄");
            add(ModBlocks.ASH_WHEAT_BUNCH.get(), "재밀 다발");
            add(ModBlocks.ENDER_PEPPER_STRING.get(), "엔더고추 줄");
            add(ModBlocks.GALAXY_MUSHROOM_STRING.get(), "은하버섯 줄");
            add(ModBlocks.STARLIGHT_WHEAT_BUNCH.get(), "별빛밀 다발");
            add(ModBlocks.POTTED_ALOE.get(), "알로에 화분");
            add(ModBlocks.PEACH_CRATE.get(), "복숭아 상자");
            add(ModBlocks.PEAR_CRATE.get(), "배 상자");
            add(ModBlocks.CHERRY_CRATE.get(), "체리 상자");
            add(ModBlocks.BARLEY_BAG.get(), "보리 자루");
            add(ModItems.GOLDEN_SICKLE.get(), "금 낫");
            add(ModItems.DIAMOND_SICKLE.get(), "다이아몬드 낫");
            add(ModItems.NETHERITE_SICKLE.get(), "네더라이트 낫");
            add(ModBlocks.VOID_POTATO_CROP.get(), "공허감자 작물");
            add(ModBlocks.WILD_VOID_POTATO.get(), "야생 공허감자");
            add(ModItems.CHORUS_TOMATO.get(), "코러스 토마토");
            add(ModItems.CHORUS_TOMATO_SEEDS.get(), "코러스 토마토 씨앗");
            add(ModBlocks.CHORUS_TOMATO_CROP.get(), "코러스 토마토 작물");
            add(ModBlocks.WILD_CHORUS_TOMATO.get(), "야생 코러스 토마토");
            add(ModItems.MOONLIGHT_CARROT.get(), "달빛당근");
            add(ModBlocks.MOONLIGHT_CARROT_CROP.get(), "달빛당근 작물");
            add(ModBlocks.WILD_MOONLIGHT_CARROT.get(), "야생 달빛당근");
            add(ModItems.STARLIGHT_WHEAT.get(), "별빛밀");
            add(ModItems.STARLIGHT_WHEAT_SEEDS.get(), "별빛밀 씨앗");
            add(ModBlocks.STARLIGHT_WHEAT_CROP.get(), "별빛밀 작물");
            add(ModBlocks.WILD_STARLIGHT_WHEAT.get(), "야생 별빛밀");
            add(ModItems.VOID_RICE.get(), "공허쌀");
            add(ModBlocks.VOID_RICE_CROP.get(), "공허쌀 작물");
            add(ModBlocks.WILD_VOID_RICE.get(), "야생 공허쌀");
            add(ModItems.ENDER_PEPPER.get(), "엔더고추");
            add(ModItems.ENDER_PEPPER_SEEDS.get(), "엔더고추 씨앗");
            add(ModBlocks.ENDER_PEPPER_CROP.get(), "엔더고추 작물");
            add(ModBlocks.WILD_ENDER_PEPPER.get(), "야생 엔더고추");
            add(ModBlocks.CHORUS_TOMATO_CRATE.get(), "코러스 토마토 상자");
            add(ModBlocks.MOONLIGHT_CARROT_CRATE.get(), "달빛당근 상자");
            add(ModBlocks.ENDER_PEPPER_CRATE.get(), "엔더고추 상자");
            add(ModBlocks.VOID_RICE_BAG.get(), "공허쌀 자루");
            add(ModItems.MOONLIGHT_BERRY.get(), "달빛베리");
            add(ModBlocks.MOONLIGHT_BERRY_CROP.get(), "달빛베리 덤불");
            add(ModBlocks.WILD_MOONLIGHT_BERRY.get(), "야생 달빛베리");
            add(ModItems.VOID_BERRY.get(), "공허베리");
            add(ModBlocks.VOID_BERRY_CROP.get(), "공허베리 덤불");
            add(ModBlocks.WILD_VOID_BERRY.get(), "야생 공허베리");
            add(ModItems.STARLIGHT_STRAWBERRY.get(), "별빛딸기");
            add(ModItems.STARLIGHT_STRAWBERRY_SEEDS.get(), "별빛딸기 씨앗");
            add(ModBlocks.STARLIGHT_STRAWBERRY_CROP.get(), "별빛딸기 작물");
            add(ModBlocks.WILD_STARLIGHT_STRAWBERRY.get(), "야생 별빛딸기");
            add(ModItems.VOID_MUSHROOM.get(), "공허버섯");
            add(ModBlocks.VOID_MUSHROOM_CROP.get(), "공허버섯 군락");
            add(ModBlocks.WILD_VOID_MUSHROOM.get(), "야생 공허버섯");
            add(ModItems.GALAXY_MUSHROOM.get(), "은하버섯");
            add(ModBlocks.GALAXY_MUSHROOM_CROP.get(), "은하버섯 군락");
            add(ModBlocks.WILD_GALAXY_MUSHROOM.get(), "야생 은하버섯");
            add(ModItems.STARFLOWER_HERB.get(), "별꽃허브");
            add(ModBlocks.STARFLOWER_HERB_CROP.get(), "별꽃허브 작물");
            add(ModBlocks.WILD_STARFLOWER_HERB.get(), "야생 별꽃허브");
            add(ModBlocks.MOONLIGHT_BERRY_CRATE.get(), "달빛베리 상자");
            add(ModBlocks.VOID_BERRY_CRATE.get(), "공허베리 상자");
            add(ModBlocks.STARLIGHT_STRAWBERRY_CRATE.get(), "별빛딸기 상자");
            add(ModBlocks.GRAVITY_PUMPKIN.get(), "중력호박");
            add(ModItems.GRAVITY_PUMPKIN_SLICE.get(), "중력호박 조각");
            add(ModItems.GRAVITY_PUMPKIN_SEEDS.get(), "중력호박씨");
            add(ModBlocks.GRAVITY_PUMPKIN_STEM.get(), "중력호박 줄기");
            add(ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(), "붙은 중력호박 줄기");
            add(ModBlocks.STARLIGHT_MELON.get(), "별빛멜론");
            add(ModItems.STARLIGHT_MELON_SLICE.get(), "별빛멜론 조각");
            add(ModItems.STARLIGHT_MELON_SEEDS.get(), "별빛멜론씨");
            add(ModBlocks.STARLIGHT_MELON_STEM.get(), "별빛멜론 줄기");
            add(ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get(), "붙은 별빛멜론 줄기");
            add(ModItems.CRYSTAL_LOTUS_ROOT.get(), "수정연근");
            add(ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get(), "수정연근 작물");
            add(ModBlocks.WILD_CRYSTAL_LOTUS_ROOT.get(), "야생 수정연근");
            add(ModItems.DRAGON_BERRY.get(), "드래곤베리");
            add(ModBlocks.DRAGON_BERRY_CROP.get(), "드래곤베리 덤불");
            add(ModBlocks.WILD_DRAGON_BERRY.get(), "야생 드래곤베리");
            add(ModBlocks.CRYSTAL_LOTUS_ROOT_CRATE.get(), "수정연근 상자");
            add(ModBlocks.DRAGON_BERRY_CRATE.get(), "드래곤베리 상자");
            add(ModItems.VOID_APPLE.get(), "공허사과");
            add(ModItems.STARLIGHT_APPLE.get(), "별빛사과");
            add(ModBlocks.VOID_APPLE_SAPLING.get(), "공허사과나무 묘목");
            add(ModBlocks.VOID_APPLE_LEAVES.get(), "공허사과나무 잎");
            add(ModBlocks.STARLIGHT_APPLE_SAPLING.get(), "별빛사과나무 묘목");
            add(ModBlocks.STARLIGHT_APPLE_LEAVES.get(), "별빛사과나무 잎");
            add(ModBlocks.CRYSTAL_LOG.get(), "수정나무 원목");
            add(ModBlocks.CRYSTAL_LEAVES.get(), "수정나무 잎");
            add(ModBlocks.CRYSTAL_WOOD.get(), "수정나무 목재");
            add(ModBlocks.STRIPPED_CRYSTAL_LOG.get(), "껍질 벗긴 수정나무 원목");
            add(ModBlocks.STRIPPED_CRYSTAL_WOOD.get(), "껍질 벗긴 수정나무 목재");
            add(ModBlocks.CRYSTAL_PLANKS.get(), "수정나무 판자");
            add(ModBlocks.CRYSTAL_STAIRS.get(), "수정나무 계단");
            add(ModBlocks.CRYSTAL_SLAB.get(), "수정나무 반 블록");
            add(ModBlocks.CRYSTAL_FENCE.get(), "수정나무 울타리");
            add(ModBlocks.CRYSTAL_FENCE_GATE.get(), "수정나무 울타리 문");
            add(ModBlocks.CRYSTAL_DOOR.get(), "수정나무 문");
            add(ModBlocks.CRYSTAL_TRAPDOOR.get(), "수정나무 다락문");
            add(ModBlocks.CRYSTAL_PRESSURE_PLATE.get(), "수정나무 압력판");
            add(ModBlocks.CRYSTAL_BUTTON.get(), "수정나무 버튼");
            add(ModBlocks.CRYSTAL_SIGN.get(), "수정나무 표지판");
            add(ModBlocks.CRYSTAL_HANGING_SIGN.get(), "수정나무 매다는 표지판");
            add(ModItems.CRYSTAL_BOAT.get(), "수정나무 보트");
            add(ModItems.CRYSTAL_CHEST_BOAT.get(), "상자가 실린 수정나무 보트");
            add(ModItems.STARLIGHT_FLOUR.get(), "별빛 밀가루");
            add(ModItems.VOID_SUGAR.get(), "공허 설탕");
            add(ModItems.CHORUS_SYRUP.get(), "코러스 시럽");
            add(ModItems.VOID_VINEGAR.get(), "공허 식초");
            add(ModItems.STARLIGHT_COOKING_OIL.get(), "별빛 식용유");
            add(ModItems.ENDER_SPICE.get(), "엔더 향신료");
            add(ModItems.CRYSTAL_SALT.get(), "수정 소금");
            add(ModItems.VOID_YEAST.get(), "공허 효모");
            add(ModItems.MOONLIGHT_JAM.get(), "달빛 잼");
            add(ModItems.DRAGON_JUICE.get(), "드래곤 과즙");
            add(ModItems.STARLIGHT_CREAM.get(), "별빛 크림");
            add(ModItems.VOID_MUSHROOM_STEW.get(), "공허버섯 스튜");
            add(ModItems.GRAVITY_PUMPKIN_SOUP.get(), "중력호박 수프");
            add(ModItems.ENDER_PEPPER_FRIED_RICE.get(), "엔더고추 볶음밥");
            add(ModItems.CHORUS_FRUIT_SALAD.get(), "코러스 과일 샐러드");
            add(ModItems.VOID_POTATO_FRIES.get(), "공허 감자튀김");
            add(ModItems.RAW_STARLIGHT_CROISSANT.get(), "별빛 크루아상 반죽");
            add(ModItems.STARLIGHT_CROISSANT.get(), "별빛 크루아상");
            add(ModItems.STARLIGHT_BERRY_PIE.get(), "별빛 베리 파이");
            add(ModItems.STARLIGHT_BERRY_PIE_SLICE.get(), "별빛 베리 파이 조각");
            add(ModItems.GALAXY_CAKE.get(), "은하 케이크");
            add(ModItems.GALAXY_CAKE_SLICE.get(), "은하 케이크 조각");
            add(ModItems.DRAGON_BERRY_TART.get(), "드래곤베리 타르트");
            add(ModItems.STARLIGHT_ICE_CREAM.get(), "별빛 아이스크림");
            add(ModItems.VOID_ICE_CREAM.get(), "공허 아이스크림");
            add(ModItems.CHORUS_JELLY.get(), "코러스 젤리");
            add(ModItems.END_SPECIAL_MEAL.get(), "엔드 특선 정식");
            add(ModItems.CHORUS_TOMATO_PASTA.get(), "코러스 토마토 파스타");
            add(ModItems.GALAXY_MUSHROOM_RISOTTO.get(), "은하버섯 리조또");
            add(ModItems.CRYSTAL_LOTUS_PICKLE.get(), "수정연근 절임");
            add(ModBlocks.ENDER_HIVE.get(), "엔더 벌통");
            add("block.farmerselation.ender_hive.end_only", "엔더 벌통은 엔드에서만 놓을 수 있습니다");
            add(ModItems.STARLIGHT_HONEY_BOTTLE.get(), "별빛 꿀");
            add(ModItems.FLAME_PEPPER.get(), "화염고추");
            add(ModItems.FLAME_PEPPER_SEEDS.get(), "화염고추씨");
            add(ModBlocks.FLAME_PEPPER_CROP.get(), "화염고추 작물");
            add(ModBlocks.WILD_FLAME_PEPPER.get(), "야생 화염고추");
            add(ModItems.MAGMA_TOMATO.get(), "마그마 토마토");
            add(ModItems.MAGMA_TOMATO_SEEDS.get(), "마그마 토마토 씨앗");
            add(ModBlocks.MAGMA_TOMATO_CROP.get(), "마그마 토마토 작물");
            add(ModBlocks.WILD_MAGMA_TOMATO.get(), "야생 마그마 토마토");
            add(ModItems.ASH_POTATO.get(), "잿빛 감자");
            add(ModBlocks.ASH_POTATO_CROP.get(), "잿빛 감자 작물");
            add(ModBlocks.WILD_ASH_POTATO.get(), "야생 잿빛 감자");
            add(ModItems.ASH_WHEAT.get(), "재밀");
            add(ModItems.ASH_WHEAT_SEEDS.get(), "재밀 씨앗");
            add(ModBlocks.ASH_WHEAT_CROP.get(), "재밀 작물");
            add(ModBlocks.WILD_ASH_WHEAT.get(), "야생 재밀");
            add(ModItems.GOLDEN_ROOT.get(), "황금뿌리");
            add(ModBlocks.GOLDEN_ROOT_CROP.get(), "황금뿌리 작물");
            add(ModBlocks.WILD_GOLDEN_ROOT.get(), "야생 황금뿌리");
            add(ModItems.RAW_STRIDER.get(), "스트라이더 고기");
            add(ModItems.COOKED_STRIDER.get(), "구운 스트라이더 고기");
            add(ModItems.HOGLIN_RIBS.get(), "호글린 갈비");
            add(ModItems.MARINATED_HOGLIN_RIBS.get(), "양념한 호글린 갈비");
            add(ModItems.HOGLIN_BARBECUE.get(), "호글린 바비큐");
            add(ModItems.VOLCANIC_SALT.get(), "화산 소금");
            add(ModItems.ASH_FLOUR.get(), "재밀가루");
            add(ModItems.MAGMA_SYRUP.get(), "마그마 시럽");
            add(ModItems.CRIMSON_JAM.get(), "진홍빛 잼");
            add(ModItems.CRIMSON_VINEGAR.get(), "진홍빛 식초");
            add(ModItems.NETHER_COOKING_OIL.get(), "네더 식용유");
            add(ModItems.SOUL_YEAST.get(), "영혼 효모");
            add(ModItems.WARPED_PICKLE.get(), "뒤틀린 오이 절임");
            add(ModItems.BLAZE_CORN.get(), "불꽃옥수수");
            add(ModItems.BLAZE_CORN_KERNELS.get(), "불꽃옥수수 알갱이");
            add(ModBlocks.BLAZE_CORN_CROP.get(), "불꽃옥수수 작물");
            add(ModBlocks.WILD_BLAZE_CORN.get(), "야생 불꽃옥수수");
            add(ModItems.BLAZE_POPCORN.get(), "불꽃옥수수 팝콘");
            add(ModItems.INFERNAL_DATE.get(), "지옥대추");
            add(ModBlocks.INFERNAL_DATE_CROP.get(), "지옥대추 덤불");
            add(ModBlocks.WILD_INFERNAL_DATE.get(), "야생 지옥대추");
            add(ModItems.DRIED_INFERNAL_DATE.get(), "말린 지옥대추");
            add(ModItems.ASH_MUSHROOM.get(), "잿빛 버섯");
            add(ModBlocks.ASH_MUSHROOM_CROP.get(), "잿빛 버섯 군락");
            add(ModBlocks.WILD_ASH_MUSHROOM.get(), "야생 잿빛 버섯");
            add(ModItems.ROASTED_ASH_MUSHROOM.get(), "구운 잿빛 버섯");
            add(ModBlocks.INFERNAL_PUMPKIN.get(), "지옥호박");
            add(ModItems.INFERNAL_PUMPKIN_SLICE.get(), "지옥호박 조각");
            add(ModItems.INFERNAL_PUMPKIN_SEEDS.get(), "지옥호박씨");
            add(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), "지옥호박 줄기");
            add(ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get(), "붙은 지옥호박 줄기");
            add(ModItems.INFERNAL_PUMPKIN_SOUP.get(), "지옥호박 수프");
            add(ModBlocks.LAVA_MELON.get(), "용암멜론");
            add(ModItems.LAVA_MELON_SLICE.get(), "용암멜론 조각");
            add(ModItems.LAVA_MELON_SEEDS.get(), "용암멜론씨");
            add(ModBlocks.LAVA_MELON_STEM.get(), "용암멜론 줄기");
            add(ModBlocks.ATTACHED_LAVA_MELON_STEM.get(), "붙은 용암멜론 줄기");
            add(ModItems.LAVA_MELON_JUICE.get(), "용암멜론 주스");
            add(ModBlocks.BLAZE_CORN_CRATE.get(), "불꽃옥수수 상자");
            add(ModBlocks.INFERNAL_DATE_CRATE.get(), "지옥대추 상자");
            add(ModItems.SOUL_CARROT.get(), "영혼당근");
            add(ModBlocks.SOUL_CARROT_CROP.get(), "영혼당근 작물");
            add(ModBlocks.WILD_SOUL_CARROT.get(), "야생 영혼당근");
            add(ModItems.SOUL_BERRY.get(), "영혼베리");
            add(ModBlocks.SOUL_BERRY_CROP.get(), "영혼베리 덤불");
            add(ModBlocks.WILD_SOUL_BERRY.get(), "야생 영혼베리");
            add(ModItems.GHOST_MUSHROOM.get(), "유령버섯");
            add(ModBlocks.GHOST_MUSHROOM_CROP.get(), "유령버섯 군락");
            add(ModBlocks.WILD_GHOST_MUSHROOM.get(), "야생 유령버섯");
            add(ModItems.SOUL_SUGAR.get(), "영혼 설탕");
            add(ModItems.SOUL_MUSHROOM_STEW.get(), "영혼버섯 스튜");
            add(ModItems.CRIMSON_APPLE_PIE.get(), "진홍사과 파이");
            add(ModItems.CRIMSON_APPLE_PIE_SLICE.get(), "진홍사과 파이 조각");
            add(ModItems.BATTERED_FLAME_PEPPER.get(), "튀김옷 입힌 화염고추");
            add(ModItems.FLAME_PEPPER_FRITTERS.get(), "화염고추 튀김");
            add(ModItems.SOUL_BERRY_PIE.get(), "영혼베리 파이");
            add(ModItems.SOUL_BERRY_PIE_SLICE.get(), "영혼베리 파이 조각");
            add(ModBlocks.SOUL_CARROT_CRATE.get(), "영혼당근 상자");
            add(ModBlocks.SOUL_BERRY_CRATE.get(), "영혼베리 상자");
            add(ModItems.CRIMSON_APPLE.get(), "진홍사과");
            add(ModItems.CRIMSON_APPLE_SEEDS.get(), "진홍사과 씨앗");
            add(ModBlocks.CRIMSON_APPLE_CROP.get(), "진홍사과 덤불");
            add(ModBlocks.WILD_CRIMSON_APPLE.get(), "야생 진홍사과");
            add(ModItems.BLOOD_ONION.get(), "핏빛 양파");
            add(ModBlocks.BLOOD_ONION_CROP.get(), "핏빛 양파 작물");
            add(ModBlocks.WILD_BLOOD_ONION.get(), "야생 핏빛 양파");
            add(ModItems.WARPED_CUCUMBER.get(), "뒤틀린 오이");
            add(ModItems.WARPED_CUCUMBER_SEEDS.get(), "뒤틀린 오이씨");
            add(ModBlocks.WARPED_CUCUMBER_CROP.get(), "뒤틀린 오이 작물");
            add(ModBlocks.WILD_WARPED_CUCUMBER.get(), "야생 뒤틀린 오이");
            add(ModItems.WARPED_CABBAGE.get(), "뒤틀린 양배추");
            add(ModItems.WARPED_CABBAGE_SEEDS.get(), "뒤틀린 양배추 씨앗");
            add(ModBlocks.WARPED_CABBAGE_CROP.get(), "뒤틀린 양배추 작물");
            add(ModBlocks.WILD_WARPED_CABBAGE.get(), "야생 뒤틀린 양배추");
            add(ModItems.BLUE_FLAME_PEPPER.get(), "청염고추");
            add(ModItems.BLUE_FLAME_PEPPER_SEEDS.get(), "청염고추씨");
            add(ModBlocks.BLUE_FLAME_PEPPER_CROP.get(), "청염고추 작물");
            add(ModBlocks.WILD_BLUE_FLAME_PEPPER.get(), "야생 청염고추");
            add(ModItems.BLUE_FLAME_CHILI_POWDER.get(), "청염고춧가루");
            add(ModItems.BLUE_FLAME_PEPPER_NOODLES.get(), "청염고추 볶음면");
            add(ModItems.WARPED_SALAD.get(), "뒤틀린 채소 샐러드");
            add(ModBlocks.CRIMSON_APPLE_CRATE.get(), "진홍사과 상자");
            add(ModBlocks.BLOOD_ONION_CRATE.get(), "핏빛 양파 상자");
            add(ModBlocks.WARPED_CUCUMBER_CRATE.get(), "뒤틀린 오이 상자");
            add(ModBlocks.WARPED_CABBAGE_CRATE.get(), "뒤틀린 양배추 상자");
            add(ModBlocks.BLUE_FLAME_PEPPER_CRATE.get(), "청염고추 상자");
            add(ModItems.FLAME_CHILI_POWDER.get(), "화염고춧가루");
            add(ModBlocks.BAKING_OVEN.get(), "화덕");
            add(ModBlocks.STEAMER.get(), "찜기");
            dryingRack("건조대", "건포도", "육포", "건조대 말리기",
                    "비를 맞으면 멈춤");
            add(ModBlocks.MORTAR.get(), "절구");
            add(ModBlocks.FOOD_PRESS.get(), "압착기");
            add(ModBlocks.DEEP_FRYER.get(), "튀김솥");
            add(ModBlocks.FERMENTATION_VAT.get(), "발효통");
            add(ModBlocks.OAK_AGING_BARREL.get(), "오크 숙성통");
            add(ModBlocks.BIRCH_AGING_BARREL.get(), "자작나무 숙성통");
            add(ModBlocks.DARK_OAK_AGING_BARREL.get(), "짙은 참나무 숙성통");
            add(ModBlocks.CRIMSON_AGING_BARREL.get(), "진홍빛 숙성통");
            add(ModBlocks.WARPED_AGING_BARREL.get(), "뒤틀린 숙성통");
            add(ModBlocks.CRYSTAL_AGING_BARREL.get(), "수정나무 숙성통");
            barrelWoods("오크 숙성 · 균형 잡힌 풍미", "자작나무 숙성 · 가벼운 풍미", "짙은 참나무 숙성 · 진한 풍미",
                    "진홍빛 숙성 · 네더의 매운 풍미", "뒤틀린 숙성 · 이계의 풍미", "수정나무 숙성 · 맑은 수정의 풍미");
            add(ModBlocks.BOTTLING_STATION.get(), "병입기");
            add(ModBlocks.SEASONING_SHELF.get(), "조미료 선반");
            add(ModBlocks.SERVING_PLATE.get(), "서빙 접시");
            add(ModBlocks.LARGE_POT.get(), "대형 화분");
            add(ModBlocks.SAPLING_POT.get(), "묘목 화분");
            add(me.moonscenty.farmerselation.block.SaplingPotBlock.DARK_KEY, "자라지 않음: 너무 어두움");
            add(me.moonscenty.farmerselation.block.SaplingPotBlock.NO_ROOM_KEY, "자라지 않음: 위 칸이 비어야 함");
            add(ModBlocks.PRODUCE_BASKET.get(), "농산물 바구니");
            add(me.moonscenty.farmerselation.block.ProduceBasketBlock.EMPTY_KEY, "바구니가 비어 있습니다");
            add(me.moonscenty.farmerselation.block.ProduceBasketBlock.FULL_KEY, "바구니에 담을 자리가 없습니다");
            add(ModBlocks.WINE_RACK.get(), "와인 보관대");
            add(ModBlocks.WINE_COOLER.get(), "와인 냉각통");
            add(ModBlocks.GRAPE_BASKET.get(), "포도 바구니");
            pruning("포도 수확 가위", "포도 삽목", "적포도 삽목", "청포도 삽목", "흑포도 삽목", "분홍포도 삽목",
                    "머스캣 삽목", "황금포도 삽목", "서리포도 삽목", "야생포도 삽목", "진홍포도 삽목",
                    "영혼포도 삽목", "공허포도 삽목", "별빛포도 삽목");
            grapeBasket("바구니가 비어 있어요", "다른 품종의 포도가 담겨 있어요",
                    "바구니가 가득 찼어요", "%s %s/%s개");
            wineCooler("병입 와인을 꽂아 주세요", "얼음을 채워 주세요", "차갑게 식힘");
            add(ModItems.BEER_MUG.get(), "맥주잔");
            wineGlass("와인잔", "남은 양: %s/%s잔", "와인 한 잔",
                    "레드 와인 한 잔", "화이트 와인 한 잔", "흑포도 와인 한 잔", "로제 와인 한 잔",
                    "머스캣 와인 한 잔", "황금 와인 한 잔", "아이스 와인 한 잔", "야생포도 와인 한 잔",
                    "진홍빛 와인 한 잔", "영혼 와인 한 잔", "공허 와인 한 잔",
                    "별빛 와인 한 잔");
            add(ModBlocks.YEAST_CULTIVATOR.get(), "효모 배양통");
            yeastCultivator("씨 효모를 넣어 주세요 (갈색 버섯이나 효모)", "설탕을 먹여 주세요", "효모가 자라는 중 (설탕 %s개 남음)");
            bottling("빈 와인병을 세워 주세요",
                    "숙성 와인을 부어 주세요 (%s/%s)", "코르크가 필요해요");
            aging("통이 비어 있어요",
                    "%s %s/%s병 · %s · %s일", "(%s까지 %s일)", "숙성 등급: %s", "%s일 숙성",
                    "미숙성", "일반", "숙성", "고급", "빈티지", "전설");
            brewing("발효통 발효", "최대 %s병");
            jadeConfig("millstone", "맷돌", "kneading_board", "반죽대", "mortar", "절구",
                    "food_press", "압착기", "pasta_maker", "제면기", "butter_churn", "버터 제조기",
                    "cheese_station", "치즈 제조대", "baking_oven", "화덕", "steamer", "찜기",
                    "deep_fryer", "튀김솥", "fermentation_jar", "발효 항아리", "preserving_jar", "보존용 항아리",
                    "fermentation_vat", "발효통", "yeast_cultivator", "효모 배양통", "compost_bin", "퇴비 상자",
                    "ender_hive", "엔더 벌통", "drying_rack", "건조대", "aging_rack", "숙성 선반",
                    "smokehouse", "훈연실", "rotisserie", "회전식 구이대", "grill", "석쇠",
                    "wine_cooler", "와인 냉각통", "aging_barrel", "숙성통", "bottling_station", "병입기",
                    "wine_glass", "와인잔", "beer_mug", "맥주잔", "wine_rack", "와인 보관대",
                    "seasoning_shelf", "조미료 선반", "produce_basket", "농산물 바구니", "grape_basket", "포도 바구니",
                    "serving_plate", "서빙 접시", "fertilizer_spreader", "비료 살포기", "sapling_pot", "묘목 화분",
                    "crop_growth", "차원 작물 성장");
            machineInfo("비어 있음", "완료", "진행률: %s%%", "진행률: %s%% (%s/%s번)", "%s: %s/%s");
            add(MachineInfo.Label.WATER.key(), "물");
            add(MachineInfo.Label.OIL.key(), "기름");
            add(MachineInfo.Label.ICE.key(), "얼음");
            add(MachineInfo.Label.FUEL.key(), "연료");
            add(MachineInfo.Label.BOTTLES.key(), "병");
            add(MachineInfo.Label.WINE.key(), "와인");
            add(MachineInfo.Label.CORKS.key(), "코르크");
            add(MachineInfo.Label.YEAST.key(), "효모");
            add(MachineInfo.Label.SUGAR.key(), "설탕");
            add(MachineInfo.Label.HONEY.key(), "꿀");
            add(MachineInfo.Label.SLOTS.key(), "칸");
            add(MachineInfo.Detail.FIRE.key(), "불: %s초 남음");
            add(MachineInfo.Detail.CUTTER.key(), "칼날: %s");
            add(MachineInfo.Detail.GRADE.key(), "숙성 등급: %s");
            add(MachineInfo.Detail.NEXT_GRADE.key(), "진행률: %s%% (%s까지 %s일)");
            add(MachineInfo.Detail.COMPOST.key(), "채운 양: %s%%");
            add(MachineInfo.Stopped.NO_HEAT.key(), "멈춤: 아래에 열원 필요");
            add(MachineInfo.Stopped.NO_CAMPFIRE.key(), "멈춤: 아래에 불 붙은 모닥불 필요");
            add(MachineInfo.Stopped.NO_FUEL.key(), "멈춤: 연료 필요");
            add(MachineInfo.Stopped.UNLIT.key(), "멈춤: 불을 붙여야 함");
            add(MachineInfo.Stopped.NO_WATER.key(), "멈춤: 물 필요");
            add(MachineInfo.Stopped.NO_OIL.key(), "멈춤: 기름 더 필요");
            add(MachineInfo.Stopped.NO_ICE.key(), "멈춤: 얼음 필요");
            add(MachineInfo.Stopped.NO_STARTER.key(), "멈춤: 효모 필요");
            add(MachineInfo.Stopped.NO_COAGULANT.key(), "멈춤: 응고제(레몬즙) 필요");
            add(MachineInfo.Stopped.NO_SUGAR.key(), "멈춤: 설탕 필요");
            add(MachineInfo.Stopped.FEW_FRUITS.key(), "멈춤: 과일 더 필요");
            add(MachineInfo.Stopped.NO_CONTAINER.key(), "멈춤: 주둥이 앞에 빈 병 필요");
            add(MachineInfo.Stopped.NO_GLASS_BOTTLE.key(), "멈춤: 빈 유리병 필요");
            add(MachineInfo.Stopped.NO_WINE_BOTTLE.key(), "멈춤: 빈 와인병 필요");
            add(MachineInfo.Stopped.NO_AGED_WINE.key(), "멈춤: 숙성 와인 더 필요");
            add(MachineInfo.Stopped.NO_CORK.key(), "멈춤: 코르크 필요");
            add(MachineInfo.Stopped.RAIN.key(), "멈춤: 비를 맞음");
            add(MachineInfo.Stopped.REDSTONE.key(), "멈춤: 레드스톤 신호를 받음");
            jei("맷돌 제분", "%s초", "반죽대 반죽", "반죽 %s번", "화덕 굽기", "경험치 %s", "찜기 찌기", "물 %s",
                    "절구 빻기", "빻기 %s번", "압착기 압착", "손잡이 %s번 돌리기",
                    "튀김솥 튀기기", "기름 한 병에 %s번");
        }
    }
}
