package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.item.FertilizerPouchItem;
import me.moonscenty.farmerselation.item.ProduceBasketItem;
import me.moonscenty.farmerselation.item.SeedPouchItem;
import java.util.Map;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.Greenhouse;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.ChorusJellyItem;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.item.SickleItem;
import me.moonscenty.farmerselation.item.FruitPickerItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import me.moonscenty.farmerselation.item.GrapeCuttingItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.item.DrinkableItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FarmersElation.MOD_ID);

    /** MoonScenty의 요리책: 작물·나무·재료를 얻는 곳과 만드는 법을 모은 안내서. 크리에이티브 탭의 맨 앞에 둔다. */
    public static final DeferredItem<me.moonscenty.farmerselation.guide.GuideBookItem> COOKBOOK = ITEMS.register("cookbook",
            () -> new me.moonscenty.farmerselation.guide.GuideBookItem(new Item.Properties().stacksTo(1)));

    // 작물별로 수확물 → 씨앗 → 야생 작물 순서. 크리에이티브 탭도 이 순서로 보인다.
    // 블록은 람다 안에서만 읽는다 (ModBlocks와 서로 참조하므로 클래스 초기화 순서 문제 방지).
    public static final DeferredItem<Item> GARLIC = ITEMS.registerSimpleItem("garlic");
    public static final DeferredItem<ItemNameBlockItem> GARLIC_CLOVE = seed("garlic_clove", () -> ModBlocks.GARLIC_CROP.get());
    public static final DeferredItem<BlockItem> WILD_GARLIC = blockItem("wild_garlic", () -> ModBlocks.WILD_GARLIC.get());

    public static final DeferredItem<Item> CHILI_PEPPER = ITEMS.registerSimpleItem("chili_pepper");
    public static final DeferredItem<ItemNameBlockItem> CHILI_PEPPER_SEEDS = seed("chili_pepper_seeds", () -> ModBlocks.CHILI_PEPPER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CHILI_PEPPER = blockItem("wild_chili_pepper", () -> ModBlocks.WILD_CHILI_PEPPER.get());

    public static final DeferredItem<Item> CORN = ITEMS.registerSimpleItem("corn");
    public static final DeferredItem<ItemNameBlockItem> CORN_KERNELS = seed("corn_kernels", () -> ModBlocks.CORN_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CORN = blockItem("wild_corn", () -> ModBlocks.WILD_CORN.get());

    public static final DeferredItem<Item> BARLEY = ITEMS.registerSimpleItem("barley");
    public static final DeferredItem<ItemNameBlockItem> BARLEY_SEEDS = seed("barley_seeds", () -> ModBlocks.BARLEY_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BARLEY = blockItem("wild_barley", () -> ModBlocks.WILD_BARLEY.get());

    /** 대두는 수확물이면서 그대로 심는 씨앗이다. */
    public static final DeferredItem<ItemNameBlockItem> SOYBEAN = seed("soybean", () -> ModBlocks.SOYBEAN_CROP.get());
    public static final DeferredItem<BlockItem> WILD_SOYBEAN = blockItem("wild_soybean", () -> ModBlocks.WILD_SOYBEAN.get());

    /** 딸기는 바로 먹을 수 있다. 수치는 달콤한 열매와 같다. */
    public static final DeferredItem<Item> STRAWBERRY = ITEMS.registerSimpleItem("strawberry",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build()));
    public static final DeferredItem<ItemNameBlockItem> STRAWBERRY_SEEDS = seed("strawberry_seeds", () -> ModBlocks.STRAWBERRY_CROP.get());
    public static final DeferredItem<BlockItem> WILD_STRAWBERRY = blockItem("wild_strawberry", () -> ModBlocks.WILD_STRAWBERRY.get());

    // 김치 재료. 배추는 FD 양배추처럼 날로 먹을 수 있다.
    public static final DeferredItem<Item> NAPA_CABBAGE = ITEMS.registerSimpleItem("napa_cabbage",
            new Item.Properties().food(FoodValues.CABBAGE));
    public static final DeferredItem<ItemNameBlockItem> NAPA_CABBAGE_SEEDS = seed("napa_cabbage_seeds", () -> ModBlocks.NAPA_CABBAGE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_NAPA_CABBAGE = blockItem("wild_napa_cabbage", () -> ModBlocks.WILD_NAPA_CABBAGE.get());

    /** 무: 당근보다 조금 덜 든든하다. */
    public static final DeferredItem<Item> RADISH = ITEMS.registerSimpleItem("radish",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build()));
    public static final DeferredItem<ItemNameBlockItem> RADISH_SEEDS = seed("radish_seeds", () -> ModBlocks.RADISH_CROP.get());
    public static final DeferredItem<BlockItem> WILD_RADISH = blockItem("wild_radish", () -> ModBlocks.WILD_RADISH.get());

    public static final DeferredItem<Item> GREEN_ONION = ITEMS.registerSimpleItem("green_onion");
    public static final DeferredItem<ItemNameBlockItem> GREEN_ONION_SEEDS = seed("green_onion_seeds", () -> ModBlocks.GREEN_ONION_CROP.get());
    public static final DeferredItem<BlockItem> WILD_GREEN_ONION = blockItem("wild_green_onion", () -> ModBlocks.WILD_GREEN_ONION.get());

    /** 생강은 수확물이면서 그대로 심는 씨앗이다. */
    public static final DeferredItem<ItemNameBlockItem> GINGER = seed("ginger", () -> ModBlocks.GINGER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_GINGER = blockItem("wild_ginger", () -> ModBlocks.WILD_GINGER.get());

    /** 오이: 수박 조각처럼 시원하게 조금 배부르다. */
    public static final DeferredItem<Item> CUCUMBER = ITEMS.registerSimpleItem("cucumber",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
    public static final DeferredItem<ItemNameBlockItem> CUCUMBER_SEEDS = seed("cucumber_seeds", () -> ModBlocks.CUCUMBER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CUCUMBER = blockItem("wild_cucumber", () -> ModBlocks.WILD_CUCUMBER.get());

    // 홉: 맥주에 쓴맛과 향을 내는 덩굴 열매. 그대로는 먹지 않는다.
    public static final DeferredItem<Item> HOPS = ITEMS.registerSimpleItem("hops");
    public static final DeferredItem<ItemNameBlockItem> HOP_SEEDS = seed("hop_seeds", () -> ModBlocks.HOPS_CROP.get());
    public static final DeferredItem<BlockItem> WILD_HOPS = blockItem("wild_hops", () -> ModBlocks.WILD_HOPS.get());

    // 차와 커피 (설계 문서 5.7). 찻잎은 찌면 녹차, 말리면 홍차가 된다. 커피 열매에서 나온 생두는 심거나 볶는다.
    public static final DeferredItem<Item> TEA_LEAVES = ITEMS.registerSimpleItem("tea_leaves");
    public static final DeferredItem<ItemNameBlockItem> TEA_SEEDS = seed("tea_seeds", () -> ModBlocks.TEA_CROP.get());
    public static final DeferredItem<BlockItem> WILD_TEA = blockItem("wild_tea", () -> ModBlocks.WILD_TEA.get());
    public static final DeferredItem<Item> GREEN_TEA_LEAVES = ITEMS.registerSimpleItem("green_tea_leaves");
    public static final DeferredItem<Item> BLACK_TEA_LEAVES = ITEMS.registerSimpleItem("black_tea_leaves");
    public static final DeferredItem<Item> COFFEE_CHERRIES = ITEMS.registerSimpleItem("coffee_cherries");
    public static final DeferredItem<ItemNameBlockItem> GREEN_COFFEE_BEANS = seed("green_coffee_beans", () -> ModBlocks.COFFEE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_COFFEE = blockItem("wild_coffee", () -> ModBlocks.WILD_COFFEE.get());
    public static final DeferredItem<Item> COFFEE_BEANS = ITEMS.registerSimpleItem("coffee_beans");
    public static final DeferredItem<Item> GROUND_COFFEE = ITEMS.registerSimpleItem("ground_coffee");

    // 고구마, 가지, 땅콩, 참깨, 블루베리 (설계 문서 4.1). 날고구마는 감자처럼 조금 배부르고, 블루베리는 달콤한 열매와 같다.
    public static final DeferredItem<ItemNameBlockItem> SWEET_POTATO = ITEMS.register("sweet_potato",
            () -> new ItemNameBlockItem(ModBlocks.SWEET_POTATO_CROP.get(), new Item.Properties().food(Foods.POTATO)));
    public static final DeferredItem<BlockItem> WILD_SWEET_POTATO = blockItem("wild_sweet_potato", () -> ModBlocks.WILD_SWEET_POTATO.get());
    public static final DeferredItem<Item> EGGPLANT = ITEMS.registerSimpleItem("eggplant");
    public static final DeferredItem<ItemNameBlockItem> EGGPLANT_SEEDS = seed("eggplant_seeds", () -> ModBlocks.EGGPLANT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_EGGPLANT = blockItem("wild_eggplant", () -> ModBlocks.WILD_EGGPLANT.get());
    public static final DeferredItem<ItemNameBlockItem> PEANUT = ITEMS.register("peanut",
            () -> new ItemNameBlockItem(ModBlocks.PEANUT_CROP.get(), new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())));
    public static final DeferredItem<BlockItem> WILD_PEANUT = blockItem("wild_peanut", () -> ModBlocks.WILD_PEANUT.get());
    public static final DeferredItem<ItemNameBlockItem> SESAME = seed("sesame", () -> ModBlocks.SESAME_CROP.get());
    public static final DeferredItem<BlockItem> WILD_SESAME = blockItem("wild_sesame", () -> ModBlocks.WILD_SESAME.get());
    public static final DeferredItem<ItemNameBlockItem> BLUEBERRY = ITEMS.register("blueberry",
            () -> new ItemNameBlockItem(ModBlocks.BLUEBERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_BLUEBERRY = blockItem("wild_blueberry", () -> ModBlocks.WILD_BLUEBERRY.get());

    // 그 작물로 만드는 재료와 요리 (설계 문서 10장, 11.1).
    /** 군고구마: 구운 감자보다 조금 더 달고 든든하다. */
    public static final DeferredItem<Item> BAKED_SWEET_POTATO = ITEMS.registerSimpleItem("baked_sweet_potato",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    /** 고구마 맛탕: 기름과 설탕에 조려 참깨를 뿌렸다. */
    public static final DeferredItem<Item> CANDIED_SWEET_POTATO = ITEMS.registerSimpleItem("candied_sweet_potato",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.5F).build()));
    public static final DeferredItem<Item> SWEET_POTATO_STARCH = ITEMS.registerSimpleItem("sweet_potato_starch");
    /** 당면: 고구마 전분을 반죽해 뽑은 국수. 잡채에 쓴다. */
    public static final DeferredItem<Item> GLASS_NOODLES = ITEMS.registerSimpleItem("glass_noodles");
    /** 잡채: 당면을 쇠고기, 채소와 함께 간장, 참기름에 볶았다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> JAPCHAE = ITEMS.register("japchae",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> GRILLED_EGGPLANT = ITEMS.registerSimpleItem("grilled_eggplant",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** 어향가지: 가지와 돼지고기를 고추장, 마늘에 볶았다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> YUXIANG_EGGPLANT = ITEMS.register("yuxiang_eggplant",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> ROASTED_PEANUTS = ITEMS.registerSimpleItem("roasted_peanuts",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).fast().build()));
    public static final DeferredItem<Item> PEANUT_BUTTER = ITEMS.registerSimpleItem("peanut_butter",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> PEANUT_BUTTER_SANDWICH = ITEMS.registerSimpleItem("peanut_butter_sandwich",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.7F).build()));
    /** 탄탄면: 고춧가루와 참깨 국물에 비빈 국수. 땅콩과 다진 고기를 얹었다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> DANDAN_NOODLES = ITEMS.register("dandan_noodles",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 참기름: 압착기로 짠다. 향을 내는 기름이라 튀김솥에는 붓지 않는다. */
    public static final DeferredItem<Item> SESAME_OIL = ITEMS.registerSimpleItem("sesame_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> BLUEBERRY_JAM = ITEMS.registerSimpleItem("blueberry_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> RAW_BLUEBERRY_MUFFIN = ITEMS.registerSimpleItem("raw_blueberry_muffin");
    public static final DeferredItem<Item> BLUEBERRY_MUFFIN = ITEMS.registerSimpleItem("blueberry_muffin",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).build()));
    // 향신료 (설계 문서 4.1): 후추, 겨자, 바질, 민트, 고수.
    public static final DeferredItem<ItemNameBlockItem> PEPPERCORN = seed("peppercorn", () -> ModBlocks.PEPPERCORN_CROP.get());
    public static final DeferredItem<BlockItem> WILD_PEPPERCORN = blockItem("wild_peppercorn", () -> ModBlocks.WILD_PEPPERCORN.get());
    public static final DeferredItem<ItemNameBlockItem> MUSTARD_SEED = seed("mustard_seed", () -> ModBlocks.MUSTARD_SEED_CROP.get());
    public static final DeferredItem<BlockItem> WILD_MUSTARD_SEED = blockItem("wild_mustard_seed", () -> ModBlocks.WILD_MUSTARD_SEED.get());
    public static final DeferredItem<Item> BASIL = ITEMS.registerSimpleItem("basil");
    public static final DeferredItem<ItemNameBlockItem> BASIL_SEEDS = seed("basil_seeds", () -> ModBlocks.BASIL_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BASIL = blockItem("wild_basil", () -> ModBlocks.WILD_BASIL.get());
    public static final DeferredItem<ItemNameBlockItem> MINT = seed("mint", () -> ModBlocks.MINT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_MINT = blockItem("wild_mint", () -> ModBlocks.WILD_MINT.get());
    public static final DeferredItem<Item> CILANTRO = ITEMS.registerSimpleItem("cilantro");
    public static final DeferredItem<ItemNameBlockItem> CILANTRO_SEEDS = seed("cilantro_seeds", () -> ModBlocks.CILANTRO_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CILANTRO = blockItem("wild_cilantro", () -> ModBlocks.WILD_CILANTRO.get());

    // 향신료로 만드는 재료와 요리 (설계 문서 10장, 11.1).
    /** 후춧가루: 통후추를 절구에 빻는다. */
    public static final DeferredItem<Item> BLACK_PEPPER = ITEMS.registerSimpleItem("black_pepper");
    /** 카레 가루: 후춧가루, 고춧가루, 생강, 겨자씨를 섞는다. */
    public static final DeferredItem<Item> CURRY_POWDER = ITEMS.registerSimpleItem("curry_powder");
    public static final DeferredItem<Item> MUSTARD = ITEMS.registerSimpleItem("mustard",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> PESTO = ITEMS.registerSimpleItem("pesto",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> RICE_FLOUR = ITEMS.registerSimpleItem("rice_flour");
    public static final DeferredItem<Item> RICE_NOODLES = ITEMS.registerSimpleItem("rice_noodles");
    /** 카레라이스: 쇠고기, 감자, 당근을 카레에 끓여 밥에 얹었다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CURRY_RICE = ITEMS.register("curry_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 돈가스 카레: 카레라이스에 돈카츠를 올렸다. 영양 공급 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> KATSU_CURRY = ITEMS.register("katsu_curry",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(16).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    /** 카르보나라: 베이컨과 달걀, 치즈에 후추를 뿌린 국수. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CARBONARA = ITEMS.register("carbonara",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 페스토 파스타: 바질 페스토에 비빈 국수. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PESTO_PASTA = ITEMS.register("pesto_pasta",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 쌀국수: 쇠고기 국물에 쌀국수 면과 고수를 얹었다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PHO = ITEMS.register("pho",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> HONEY_MUSTARD_CHICKEN = ITEMS.registerSimpleItem("honey_mustard_chicken",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> BANH_MI = ITEMS.registerSimpleItem("banh_mi",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> RAW_MARGHERITA_PIZZA = ITEMS.registerSimpleItem("raw_margherita_pizza");
    public static final DeferredItem<BlockItem> MARGHERITA_PIZZA = ITEMS.register("margherita_pizza",
            () -> new BlockItem(ModBlocks.MARGHERITA_PIZZA.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> MARGHERITA_PIZZA_SLICE = ITEMS.registerSimpleItem("margherita_pizza_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    /** 민트 초콜릿 아이스크림: 신속 30초. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MINT_CHOCOLATE_ICE_CREAM = ITEMS.register("mint_chocolate_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(7).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F)
                            .build()), true));
    /** 민트차: 편안함 1분, 신속 30초. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> MINT_TEA = ITEMS.register("mint_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F).build())));
    // 채소와 콩 (설계 문서 4.1): 시금치, 애호박, 팥, 완두콩.
    public static final DeferredItem<Item> SPINACH = ITEMS.registerSimpleItem("spinach");
    public static final DeferredItem<ItemNameBlockItem> SPINACH_SEEDS = seed("spinach_seeds", () -> ModBlocks.SPINACH_CROP.get());
    public static final DeferredItem<BlockItem> WILD_SPINACH = blockItem("wild_spinach", () -> ModBlocks.WILD_SPINACH.get());
    public static final DeferredItem<Item> ZUCCHINI = ITEMS.registerSimpleItem("zucchini");
    public static final DeferredItem<ItemNameBlockItem> ZUCCHINI_SEEDS = seed("zucchini_seeds", () -> ModBlocks.ZUCCHINI_CROP.get());
    public static final DeferredItem<BlockItem> WILD_ZUCCHINI = blockItem("wild_zucchini", () -> ModBlocks.WILD_ZUCCHINI.get());
    public static final DeferredItem<ItemNameBlockItem> RED_BEAN = seed("red_bean", () -> ModBlocks.RED_BEAN_CROP.get());
    public static final DeferredItem<BlockItem> WILD_RED_BEAN = blockItem("wild_red_bean", () -> ModBlocks.WILD_RED_BEAN.get());
    public static final DeferredItem<ItemNameBlockItem> PEAS = seed("peas", () -> ModBlocks.PEAS_CROP.get());
    public static final DeferredItem<BlockItem> WILD_PEAS = blockItem("wild_peas", () -> ModBlocks.WILD_PEAS.get());

    // 채소와 콩으로 만드는 것 (설계 문서 11.1).
    public static final DeferredItem<Item> GRILLED_ZUCCHINI = ITEMS.registerSimpleItem("grilled_zucchini",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** 애호박전: 애호박에 밀가루와 달걀옷을 입혀 부친다. */
    public static final DeferredItem<Item> RAW_ZUCCHINI_JEON = ITEMS.registerSimpleItem("raw_zucchini_jeon");
    public static final DeferredItem<Item> ZUCCHINI_JEON = ITEMS.registerSimpleItem("zucchini_jeon",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7F).build()));
    /** 시금치 된장국: 된장을 푼 국물에 시금치와 두부를 끓인다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> SPINACH_SOUP = ITEMS.register("spinach_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 시금치 카레: 시금치와 치즈를 카레에 끓여 밥에 얹었다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> SPINACH_CURRY = ITEMS.register("spinach_curry",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 단팥: 팥을 설탕에 조린다. 빵과 팥빙수에 쓰는 재료. */
    public static final DeferredItem<Item> RED_BEAN_PASTE = ITEMS.registerSimpleItem("red_bean_paste");
    /** 팥죽: 팥과 쌀을 끓이고 떡을 띄웠다. 편안함 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> RED_BEAN_PORRIDGE = ITEMS.register("red_bean_porridge",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_RED_BEAN_BUN = ITEMS.registerSimpleItem("raw_red_bean_bun");
    public static final DeferredItem<Item> RED_BEAN_BUN = ITEMS.registerSimpleItem("red_bean_bun",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_BUNGEOPPANG = ITEMS.registerSimpleItem("raw_bungeoppang");
    public static final DeferredItem<Item> BUNGEOPPANG = ITEMS.registerSimpleItem("bungeoppang",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    /** 팥빙수: 시원해서 화염 저항 30초. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PATBINGSU = ITEMS.register("patbingsu",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(8).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600), 1.0F)
                            .build()), true));
    /** 완두콩 수프: 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PEA_SOUP = ITEMS.register("pea_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    // 상추, 파프리카, 브로콜리, 귀리, 파인애플, 라즈베리 (설계 문서 4.1). 파인애플과 라즈베리는 날로 먹는다.
    public static final DeferredItem<Item> LETTUCE = ITEMS.registerSimpleItem("lettuce");
    public static final DeferredItem<ItemNameBlockItem> LETTUCE_SEEDS = seed("lettuce_seeds", () -> ModBlocks.LETTUCE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_LETTUCE = blockItem("wild_lettuce", () -> ModBlocks.WILD_LETTUCE.get());
    public static final DeferredItem<Item> BELL_PEPPER = ITEMS.registerSimpleItem("bell_pepper");
    public static final DeferredItem<ItemNameBlockItem> BELL_PEPPER_SEEDS = seed("bell_pepper_seeds", () -> ModBlocks.BELL_PEPPER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BELL_PEPPER = blockItem("wild_bell_pepper", () -> ModBlocks.WILD_BELL_PEPPER.get());
    public static final DeferredItem<Item> BROCCOLI = ITEMS.registerSimpleItem("broccoli");
    public static final DeferredItem<ItemNameBlockItem> BROCCOLI_SEEDS = seed("broccoli_seeds", () -> ModBlocks.BROCCOLI_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BROCCOLI = blockItem("wild_broccoli", () -> ModBlocks.WILD_BROCCOLI.get());
    public static final DeferredItem<ItemNameBlockItem> OATS = seed("oats", () -> ModBlocks.OATS_CROP.get());
    public static final DeferredItem<BlockItem> WILD_OATS = blockItem("wild_oats", () -> ModBlocks.WILD_OATS.get());
    public static final DeferredItem<ItemNameBlockItem> PINEAPPLE = ITEMS.register("pineapple",
            () -> new ItemNameBlockItem(ModBlocks.PINEAPPLE_CROP.get(), new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build())));
    public static final DeferredItem<BlockItem> WILD_PINEAPPLE = blockItem("wild_pineapple", () -> ModBlocks.WILD_PINEAPPLE.get());
    public static final DeferredItem<ItemNameBlockItem> RASPBERRY = ITEMS.register("raspberry",
            () -> new ItemNameBlockItem(ModBlocks.RASPBERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_RASPBERRY = blockItem("wild_raspberry", () -> ModBlocks.WILD_RASPBERRY.get());

    // 그 작물로 만드는 것 (설계 문서 11.1).
    /** 시저 샐러드: 상추에 치즈와 빵 조각을 얹어 마요네즈에 버무렸다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CAESAR_SALAD = ITEMS.register("caesar_salad",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(9).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> BLT_SANDWICH = ITEMS.registerSimpleItem("blt_sandwich",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    /** 삼겹살 쌈: 구운 돼지고기와 마늘, 고추장을 상추에 싼다. */
    public static final DeferredItem<Item> PORK_SSAM = ITEMS.registerSimpleItem("pork_ssam",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> RAW_STUFFED_BELL_PEPPER = ITEMS.registerSimpleItem("raw_stuffed_bell_pepper");
    public static final DeferredItem<Item> STUFFED_BELL_PEPPER = ITEMS.registerSimpleItem("stuffed_bell_pepper",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    /** 브로콜리 치즈 수프: 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BROCCOLI_CHEESE_SOUP = ITEMS.register("broccoli_cheese_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 오트밀: 귀리를 우유에 끓이고 꿀을 뿌렸다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> OATMEAL = ITEMS.register("oatmeal",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_OATMEAL_COOKIE = ITEMS.registerSimpleItem("raw_oatmeal_cookie");
    public static final DeferredItem<Item> OATMEAL_COOKIE = ITEMS.registerSimpleItem("oatmeal_cookie",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast().build()));
    public static final DeferredItem<DrinkableItem> PINEAPPLE_JUICE = juice("pineapple_juice");
    /** 파인애플 볶음밥: 파인애플과 훈제 햄을 쌀과 볶았다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PINEAPPLE_FRIED_RICE = ITEMS.register("pineapple_fried_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_HAWAIIAN_PIZZA = ITEMS.registerSimpleItem("raw_hawaiian_pizza");
    public static final DeferredItem<BlockItem> HAWAIIAN_PIZZA = ITEMS.register("hawaiian_pizza",
            () -> new BlockItem(ModBlocks.HAWAIIAN_PIZZA.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> HAWAIIAN_PIZZA_SLICE = ITEMS.registerSimpleItem("hawaiian_pizza_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RASPBERRY_JAM = ITEMS.registerSimpleItem("raspberry_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> RASPBERRY_TART = ITEMS.registerSimpleItem("raspberry_tart",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.5F).build()));
    // 순무, 콜리플라워, 아스파라거스, 셀러리, 호밀, 블랙베리 (설계 문서 4.1). 블랙베리는 날로 먹는다.
    public static final DeferredItem<Item> TURNIP = ITEMS.registerSimpleItem("turnip");
    public static final DeferredItem<ItemNameBlockItem> TURNIP_SEEDS = seed("turnip_seeds", () -> ModBlocks.TURNIP_CROP.get());
    public static final DeferredItem<BlockItem> WILD_TURNIP = blockItem("wild_turnip", () -> ModBlocks.WILD_TURNIP.get());
    public static final DeferredItem<Item> CAULIFLOWER = ITEMS.registerSimpleItem("cauliflower");
    public static final DeferredItem<ItemNameBlockItem> CAULIFLOWER_SEEDS = seed("cauliflower_seeds", () -> ModBlocks.CAULIFLOWER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CAULIFLOWER = blockItem("wild_cauliflower", () -> ModBlocks.WILD_CAULIFLOWER.get());
    public static final DeferredItem<Item> ASPARAGUS = ITEMS.registerSimpleItem("asparagus");
    public static final DeferredItem<ItemNameBlockItem> ASPARAGUS_SEEDS = seed("asparagus_seeds", () -> ModBlocks.ASPARAGUS_CROP.get());
    public static final DeferredItem<BlockItem> WILD_ASPARAGUS = blockItem("wild_asparagus", () -> ModBlocks.WILD_ASPARAGUS.get());
    public static final DeferredItem<Item> CELERY = ITEMS.registerSimpleItem("celery");
    public static final DeferredItem<ItemNameBlockItem> CELERY_SEEDS = seed("celery_seeds", () -> ModBlocks.CELERY_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CELERY = blockItem("wild_celery", () -> ModBlocks.WILD_CELERY.get());
    public static final DeferredItem<ItemNameBlockItem> RYE = seed("rye", () -> ModBlocks.RYE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_RYE = blockItem("wild_rye", () -> ModBlocks.WILD_RYE.get());
    public static final DeferredItem<ItemNameBlockItem> BLACKBERRY = ITEMS.register("blackberry",
            () -> new ItemNameBlockItem(ModBlocks.BLACKBERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_BLACKBERRY = blockItem("wild_blackberry", () -> ModBlocks.WILD_BLACKBERRY.get());

    // 그 작물로 만드는 것 (설계 문서 11.1).
    public static final DeferredItem<Item> RYE_FLOUR = ITEMS.registerSimpleItem("rye_flour");
    public static final DeferredItem<Item> RAW_RYE_BREAD = ITEMS.registerSimpleItem("raw_rye_bread");
    public static final DeferredItem<Item> RYE_BREAD = ITEMS.registerSimpleItem("rye_bread",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.7F).build()));
    /** 파스트라미 샌드위치: 호밀빵에 훈제 쇠고기와 치즈, 머스터드. */
    public static final DeferredItem<Item> PASTRAMI_SANDWICH = ITEMS.registerSimpleItem("pastrami_sandwich",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.8F).build()));
    /** 포토푀: 쇠고기와 순무, 셀러리, 뿌리채소를 맑게 끓였다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> POT_AU_FEU = ITEMS.register("pot_au_feu",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 미네스트로네: 파스타를 넣은 토마토 채소 수프. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MINESTRONE = ITEMS.register("minestrone",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_CAULIFLOWER_GRATIN = ITEMS.registerSimpleItem("raw_cauliflower_gratin");
    /** 콜리플라워 그라탱: 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CAULIFLOWER_GRATIN = ITEMS.register("cauliflower_gratin",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_BACON_WRAPPED_ASPARAGUS = ITEMS.registerSimpleItem("raw_bacon_wrapped_asparagus");
    public static final DeferredItem<Item> BACON_WRAPPED_ASPARAGUS = ITEMS.registerSimpleItem("bacon_wrapped_asparagus",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.7F).build()));
    public static final DeferredItem<Item> BLACKBERRY_JAM = ITEMS.registerSimpleItem("blackberry_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> RAW_BLACKBERRY_COBBLER = ITEMS.registerSimpleItem("raw_blackberry_cobbler");
    public static final DeferredItem<Item> BLACKBERRY_COBBLER = ITEMS.registerSimpleItem("blackberry_cobbler",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.5F).build()));
    // 허브 (설계 문서 4.1): 로즈마리, 타임, 파슬리, 오레가노, 사프란, 라벤더. 사프란은 알뿌리를 심어 꽃술을 딴다.
    public static final DeferredItem<ItemNameBlockItem> ROSEMARY = seed("rosemary", () -> ModBlocks.ROSEMARY_CROP.get());
    public static final DeferredItem<BlockItem> WILD_ROSEMARY = blockItem("wild_rosemary", () -> ModBlocks.WILD_ROSEMARY.get());
    public static final DeferredItem<Item> THYME = ITEMS.registerSimpleItem("thyme");
    public static final DeferredItem<ItemNameBlockItem> THYME_SEEDS = seed("thyme_seeds", () -> ModBlocks.THYME_CROP.get());
    public static final DeferredItem<BlockItem> WILD_THYME = blockItem("wild_thyme", () -> ModBlocks.WILD_THYME.get());
    public static final DeferredItem<Item> PARSLEY = ITEMS.registerSimpleItem("parsley");
    public static final DeferredItem<ItemNameBlockItem> PARSLEY_SEEDS = seed("parsley_seeds", () -> ModBlocks.PARSLEY_CROP.get());
    public static final DeferredItem<BlockItem> WILD_PARSLEY = blockItem("wild_parsley", () -> ModBlocks.WILD_PARSLEY.get());
    public static final DeferredItem<Item> OREGANO = ITEMS.registerSimpleItem("oregano");
    public static final DeferredItem<ItemNameBlockItem> OREGANO_SEEDS = seed("oregano_seeds", () -> ModBlocks.OREGANO_CROP.get());
    public static final DeferredItem<BlockItem> WILD_OREGANO = blockItem("wild_oregano", () -> ModBlocks.WILD_OREGANO.get());
    public static final DeferredItem<Item> SAFFRON = ITEMS.registerSimpleItem("saffron");
    public static final DeferredItem<ItemNameBlockItem> SAFFRON_BULB = seed("saffron_bulb", () -> ModBlocks.SAFFRON_CROP.get());
    public static final DeferredItem<BlockItem> WILD_SAFFRON = blockItem("wild_saffron", () -> ModBlocks.WILD_SAFFRON.get());
    public static final DeferredItem<ItemNameBlockItem> LAVENDER = seed("lavender", () -> ModBlocks.LAVENDER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_LAVENDER = blockItem("wild_lavender", () -> ModBlocks.WILD_LAVENDER.get());

    // 허브로 만드는 것 (설계 문서 11.1).
    public static final DeferredItem<Item> RAW_ROSEMARY_LAMB_CHOPS = ITEMS.registerSimpleItem("raw_rosemary_lamb_chops");
    public static final DeferredItem<Item> ROSEMARY_LAMB_CHOPS = ITEMS.registerSimpleItem("rosemary_lamb_chops",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    /** 크림 버섯 수프: 타임으로 향을 냈다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CREAM_OF_MUSHROOM_SOUP = ITEMS.register("cream_of_mushroom_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 알리오 올리오: 마늘과 식용유, 고추에 파슬리를 뿌린 국수. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> AGLIO_E_OLIO = ITEMS.register("aglio_e_olio",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 그릭 샐러드: 토마토, 오이, 올리브, 치즈에 오레가노를 뿌렸다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> GREEK_SALAD = ITEMS.register("greek_salad",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(9).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 파에야: 사프란으로 물들인 쌀에 생선과 파프리카를 얹었다. 영양 공급 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PAELLA = ITEMS.register("paella",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(15).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_LAVENDER_SHORTBREAD = ITEMS.registerSimpleItem("raw_lavender_shortbread");
    public static final DeferredItem<Item> LAVENDER_SHORTBREAD = ITEMS.registerSimpleItem("lavender_shortbread",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
    /** 라벤더차: 편안함 3분. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> LAVENDER_TEA = ITEMS.register("lavender_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F).build())));
    // 라임, 자두, 감, 석류로 만드는 것 (설계 문서 11.1).
    /** 곶감: 건조대에 말린다. 말린 무화과처럼 빨리 먹는다. */
    public static final DeferredItem<Item> DRIED_PERSIMMON = ITEMS.registerSimpleItem("dried_persimmon",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.7F).fast().build()));
    public static final DeferredItem<DrinkableItem> POMEGRANATE_JUICE = juice("pomegranate_juice");
    public static final DeferredItem<Item> PLUM_JAM = ITEMS.registerSimpleItem("plum_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 팟타이: 쌀국수 면을 땅콩, 달걀, 라임과 볶았다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PAD_THAI = ITEMS.register("pad_thai",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 세비체: 생선을 라임즙에 재웠다. 익히지 않는다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CEVICHE = ITEMS.register("ceviche",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 석류 닭고기 조림: 석류 알을 넣어 새콤하게 조렸다. 영양 공급 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> POMEGRANATE_CHICKEN = ITEMS.register("pomegranate_chicken",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    // 연근과 크랜베리 (설계 문서 4.1). 둘 다 거둔 것을 그대로 심고, 크랜베리는 날로 먹는다.
    public static final DeferredItem<ItemNameBlockItem> LOTUS_ROOT = seed("lotus_root", () -> ModBlocks.LOTUS_ROOT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_LOTUS_ROOT = blockItem("wild_lotus_root", () -> ModBlocks.WILD_LOTUS_ROOT.get());
    public static final DeferredItem<ItemNameBlockItem> CRANBERRY = ITEMS.register("cranberry",
            () -> new ItemNameBlockItem(ModBlocks.CRANBERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_CRANBERRY = blockItem("wild_cranberry", () -> ModBlocks.WILD_CRANBERRY.get());

    // 연근과 크랜베리로 만드는 것 (설계 문서 11.1).
    /** 연근조림: 간장과 설탕에 졸이고 참깨를 뿌렸다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BRAISED_LOTUS_ROOT = ITEMS.register("braised_lotus_root",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(9).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> LOTUS_ROOT_CHIPS = ITEMS.registerSimpleItem("lotus_root_chips",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    public static final DeferredItem<DrinkableItem> CRANBERRY_JUICE = juice("cranberry_juice");
    public static final DeferredItem<Item> CRANBERRY_JAM = ITEMS.registerSimpleItem("cranberry_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> RAW_CRANBERRY_SCONE = ITEMS.registerSimpleItem("raw_cranberry_scone");
    public static final DeferredItem<Item> CRANBERRY_SCONE = ITEMS.registerSimpleItem("cranberry_scone",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F).build()));
    /** 크랜베리 닭고기: 크랜베리와 로즈마리를 넣어 새콤하게 익혔다. 영양 공급 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CRANBERRY_CHICKEN = ITEMS.register("cranberry_chicken",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    // 망고, 아몬드, 호두, 밤으로 만드는 것 (설계 문서 11.1).
    public static final DeferredItem<DrinkableItem> MANGO_JUICE = juice("mango_juice");
    /** 망고 찹쌀밥: 우유(또는 코코넛 밀크)와 설탕으로 달게 지은 밥에 망고를 얹었다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MANGO_STICKY_RICE = ITEMS.register("mango_sticky_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> RAW_ALMOND_COOKIE = ITEMS.registerSimpleItem("raw_almond_cookie");
    public static final DeferredItem<Item> ALMOND_COOKIE = ITEMS.registerSimpleItem("almond_cookie",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> RAW_WALNUT_PASTRY = ITEMS.registerSimpleItem("raw_walnut_pastry");
    /** 호두과자: 호두와 단팥을 넣어 구웠다. */
    public static final DeferredItem<Item> WALNUT_PASTRY = ITEMS.registerSimpleItem("walnut_pastry",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build()));
    public static final DeferredItem<Item> ROASTED_CHESTNUTS = ITEMS.registerSimpleItem("roasted_chestnuts",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** 밤밥: 밤을 넣어 지은 밥. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CHESTNUT_RICE = ITEMS.register("chestnut_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    // 키위, 죽순, 해바라기씨, 머스크멜론 (설계 문서 4.1).
    public static final DeferredItem<Item> KIWI = ITEMS.registerSimpleItem("kiwi",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<ItemNameBlockItem> KIWI_SEEDS = seed("kiwi_seeds", () -> ModBlocks.KIWI_CROP.get());
    public static final DeferredItem<BlockItem> WILD_KIWI = blockItem("wild_kiwi", () -> ModBlocks.WILD_KIWI.get());
    public static final DeferredItem<ItemNameBlockItem> BAMBOO_SHOOT = seed("bamboo_shoot", () -> ModBlocks.BAMBOO_SHOOT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BAMBOO_SHOOT = blockItem("wild_bamboo_shoot", () -> ModBlocks.WILD_BAMBOO_SHOOT.get());
    public static final DeferredItem<ItemNameBlockItem> SUNFLOWER_SEEDS = seed("sunflower_seeds", () -> ModBlocks.SUNFLOWER_SEEDS_CROP.get());
    public static final DeferredItem<BlockItem> WILD_SUNFLOWER_SEEDS = blockItem("wild_sunflower_seeds", () -> ModBlocks.WILD_SUNFLOWER_SEEDS.get());
    public static final DeferredItem<BlockItem> MUSKMELON = blockItem("muskmelon", () -> ModBlocks.MUSKMELON.get());
    public static final DeferredItem<Item> MUSKMELON_SLICE = ITEMS.registerSimpleItem("muskmelon_slice",
            new Item.Properties().food(Foods.MELON_SLICE));
    public static final DeferredItem<ItemNameBlockItem> MUSKMELON_SEEDS = seed("muskmelon_seeds", () -> ModBlocks.MUSKMELON_STEM.get());

    // 열대 과일과 키위, 죽순, 해바라기씨, 머스크멜론으로 만드는 것 (설계 문서 11.1).
    public static final DeferredItem<DrinkableItem> BANANA_MILK = juice("banana_milk");
    public static final DeferredItem<Item> RAW_BANANA_BREAD = ITEMS.registerSimpleItem("raw_banana_bread");
    public static final DeferredItem<Item> BANANA_BREAD = ITEMS.registerSimpleItem("banana_bread",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));
    /** 코코넛 밀크: 코코넛 둘을 짠 요리 재료. 빈 병이 남는다. */
    public static final DeferredItem<Item> COCONUT_MILK = ITEMS.registerSimpleItem("coconut_milk",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 그린 커리: 코코넛 밀크에 닭고기와 바질, 고추를 끓였다. 영양 공급 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> GREEN_CURRY = ITEMS.register("green_curry",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<DrinkableItem> KIWI_JUICE = juice("kiwi_juice");
    /** 죽순밥: 죽순과 간장을 넣어 지은 밥. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BAMBOO_SHOOT_RICE = ITEMS.register("bamboo_shoot_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> ROASTED_SUNFLOWER_SEEDS = ITEMS.registerSimpleItem("roasted_sunflower_seeds",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build()));
    /** 해바라기씨유: 올리브유처럼 튀김기 기름으로 쓴다. 빈 병이 남는다. */
    public static final DeferredItem<Item> SUNFLOWER_OIL = ITEMS.registerSimpleItem("sunflower_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<DrinkableItem> MUSKMELON_JUICE = juice("muskmelon_juice");
    public static final DeferredItem<Item> RAW_MELON_BREAD = ITEMS.registerSimpleItem("raw_melon_bread");
    /** 멜론빵: 멜론 무늬 쿠키 껍질을 씌워 구운 일본 빵. */
    public static final DeferredItem<Item> MELON_BREAD = ITEMS.registerSimpleItem("melon_bread",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));
    // 계피와 바닐라 (설계 문서 4.4).
    /** 계피: 계피나무 원목의 껍질을 도끼로 벗기면 나온다. */
    public static final DeferredItem<Item> CINNAMON = ITEMS.registerSimpleItem("cinnamon");
    public static final DeferredItem<BlockItem> CINNAMON_LOG = blockItem("cinnamon_log", () -> ModBlocks.CINNAMON_LOG.get());
    public static final DeferredItem<BlockItem> STRIPPED_CINNAMON_LOG = blockItem("stripped_cinnamon_log", () -> ModBlocks.STRIPPED_CINNAMON_LOG.get());
    public static final DeferredItem<BlockItem> CINNAMON_LEAVES = blockItem("cinnamon_leaves", () -> ModBlocks.CINNAMON_LEAVES.get());
    public static final DeferredItem<BlockItem> CINNAMON_SAPLING = blockItem("cinnamon_sapling", () -> ModBlocks.CINNAMON_SAPLING.get());
    /** 바닐라 꼬투리: 원목 옆면에 심는다. 건조대에 말리면 바닐라 빈이 된다. */
    public static final DeferredItem<ItemNameBlockItem> VANILLA_POD = seed("vanilla_pod", () -> ModBlocks.VANILLA_VINE.get());
    public static final DeferredItem<Item> VANILLA_BEAN = ITEMS.registerSimpleItem("vanilla_bean");

    // 계피와 바닐라로 만드는 것 (설계 문서 11.1).
    public static final DeferredItem<Item> RAW_CINNAMON_ROLL = ITEMS.registerSimpleItem("raw_cinnamon_roll");
    public static final DeferredItem<Item> CINNAMON_ROLL = ITEMS.registerSimpleItem("cinnamon_roll",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_HOTTEOK = ITEMS.registerSimpleItem("raw_hotteok");
    /** 호떡: 계피 설탕과 호두를 넣어 지진 한국 길거리 간식. */
    public static final DeferredItem<Item> HOTTEOK = ITEMS.registerSimpleItem("hotteok",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));
    /** 달걀물 입힌 빵: 구우면 프렌치 토스트. */
    public static final DeferredItem<Item> EGG_DIPPED_BREAD = ITEMS.registerSimpleItem("egg_dipped_bread");
    public static final DeferredItem<Item> FRENCH_TOAST = ITEMS.registerSimpleItem("french_toast",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.7F).build()));
    /** 수정과: 계피와 생강을 달여 곶감을 띄운 한국 음료. 편안함 3분. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> SUJEONGGWA = ITEMS.register("sujeonggwa",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F).build())));
    /** 바닐라 아이스크림: 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> VANILLA_ICE_CREAM = ITEMS.register("vanilla_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(7).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 바닐라 밀크셰이크: 편안함 1분. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> VANILLA_MILKSHAKE = ITEMS.register("vanilla_milkshake",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F).build())));
    /** 녹차: 편안함 3분. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> GREEN_TEA = ITEMS.register("green_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F).build())));
    /** 홍차: 편안함 1분, 재생 5초. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> BLACK_TEA = ITEMS.register("black_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F).build())));
    /** 밀크티: 편안함 3분, 재생 5초. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> MILK_TEA = ITEMS.register("milk_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F).build())));
    /** 커피: 성급함 1분, 신속 1분. 술과 달리 멀미가 없는 대신 짧다. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> COFFEE = ITEMS.register("coffee",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200), 1.0F).build())));
    /** 카페모카: 성급함 1분, 신속 30초. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> CAFE_MOCHA = ITEMS.register("cafe_mocha",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F).build())));
    /** 카페라떼: 성급함 1분. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> CAFE_LATTE = ITEMS.register("cafe_latte",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200), 1.0F).build())));

    // 사막 작물 (설계 문서 4.3). 알로에는 잎을 그대로 심는다.
    /** 대추야자: 작지만 달고 속이 꽉 차 포만감이 크다. */
    public static final DeferredItem<Item> DATE = ITEMS.registerSimpleItem("date",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).fast().build()));
    public static final DeferredItem<ItemNameBlockItem> DATE_PIT = seed("date_pit", () -> ModBlocks.DATE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_DATE = blockItem("wild_date", () -> ModBlocks.WILD_DATE.get());
    /** 용과: 사과와 같은 수치. */
    public static final DeferredItem<Item> DRAGON_FRUIT = ITEMS.registerSimpleItem("dragon_fruit",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()));
    public static final DeferredItem<ItemNameBlockItem> DRAGON_FRUIT_SEEDS = seed("dragon_fruit_seeds", () -> ModBlocks.DRAGON_FRUIT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_DRAGON_FRUIT = blockItem("wild_dragon_fruit", () -> ModBlocks.WILD_DRAGON_FRUIT.get());
    /** 무화과. */
    public static final DeferredItem<Item> FIG = ITEMS.registerSimpleItem("fig",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build()));
    public static final DeferredItem<ItemNameBlockItem> FIG_SEEDS = seed("fig_seeds", () -> ModBlocks.FIG_CROP.get());
    public static final DeferredItem<BlockItem> WILD_FIG = blockItem("wild_fig", () -> ModBlocks.WILD_FIG.get());
    /** 알로에: 배는 거의 안 차지만, 화상을 달래 주어 먹으면 10초 동안 화염 저항. 잎을 그대로 심는다. */
    public static final DeferredItem<ItemNameBlockItem> ALOE = ITEMS.register("aloe", () -> new ItemNameBlockItem(ModBlocks.ALOE_CROP.get(),
            new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200), 1.0F).build())));
    public static final DeferredItem<BlockItem> WILD_ALOE = blockItem("wild_aloe", () -> ModBlocks.WILD_ALOE.get());
    // 사막 작물 요리 (설계 문서 4.1 사막 작물, 11.1).
    /** 말린 대추야자: 건조대에 말린다. 말린 지옥대추처럼 빨리 먹고 생과보다 든든하다. */
    public static final DeferredItem<Item> DRIED_DATE = ITEMS.registerSimpleItem("dried_date",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.7F).fast().build()));
    /** 말린 무화과: 건조대에 말린다. */
    public static final DeferredItem<Item> DRIED_FIG = ITEMS.registerSimpleItem("dried_fig",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).fast().build()));
    /** 용과 주스: 압착기에 용과 둘과 빈 병. 다른 주스와 같은 값. */
    public static final DeferredItem<DrinkableItem> DRAGON_FRUIT_JUICE = juice("dragon_fruit_juice");
    /** 알로에 주스: 압착기에 알로에 둘과 빈 병. 배는 덜 차지만 화염 저항이 잎(10초)보다 긴 1분. */
    public static final DeferredItem<DrinkableItem> ALOE_JUICE = ITEMS.register("aloe_juice",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200), 1.0F).build())));
    /** 무화과 잼: 보존용 항아리. 버터 잼 토스트에 바른다. */
    public static final DeferredItem<Item> FIG_JAM = ITEMS.registerSimpleItem("fig_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 사막 과일 샐러드: 그릇에 용과, 무화과, 대추야자, 수박 조각. 코러스 과일 샐러드처럼 FD 혼합 샐러드 값에 영양 공급 1분. */
    public static final DeferredItem<ConsumableItem> DESERT_FRUIT_SALAD = ITEMS.register("desert_fruit_salad",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 무화과 타르트 반죽: 반죽대에서 밀가루 반죽에 무화과 둘과 설탕을 얹는다. 화덕에 굽는다. */
    public static final DeferredItem<Item> RAW_FIG_TART = ITEMS.registerSimpleItem("raw_fig_tart");
    /** 무화과 타르트: 화덕에 구운 과일 타르트. 파이 한 조각보다 든든하고 FD 편안함 1분. */
    public static final DeferredItem<Item> FIG_TART = ITEMS.registerSimpleItem("fig_tart",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                    .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F).build()));
    /** 대추야자 꿀 강정: 말린 대추야자 둘, 꿀 한 병, 밀을 뭉쳐 셋. 빨리 먹는 휴대 간식. */
    public static final DeferredItem<Item> DATE_HONEY_BAR = ITEMS.registerSimpleItem("date_honey_bar",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).fast().build()));
    /** 용과 스무디: 용과 둘, 우유 한 양동이, 설탕, 빈 병 셋으로 셋. 마시면 신속 30초, 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> DRAGON_FRUIT_SMOOTHIE = ITEMS.register("dragon_fruit_smoothie",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F).build())));
    /** 딸기 밀크셰이크: 재생 5초. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> STRAWBERRY_MILKSHAKE = ITEMS.register("strawberry_milkshake",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F).build())));
    /** 초콜릿 밀크셰이크: 신속 30초. 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> CHOCOLATE_MILKSHAKE = ITEMS.register("chocolate_milkshake",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F).build())));
    /** 대추야자 양고기 스튜: FD 요리 냄비. FD 소고기 스튜와 같은 값에 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> DATE_MUTTON_STEW = ITEMS.register("date_mutton_stew",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 알로에 닭고기 수프: FD 요리 냄비. 편안함 1분에 알로에 주스처럼 화염 저항 1분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> ALOE_CHICKEN_SOUP = ITEMS.register("aloe_chicken_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200), 1.0F)
                            .build()), true));
    /** 말린 과일 필라프: FD 요리 냄비에 쌀과 말린 대추야자·무화과. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> DRIED_FRUIT_PILAF = ITEMS.register("dried_fruit_pilaf",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));

    // 보리 음식 (설계 문서 4.1).
    /** 볶은 보리: 화로·훈연기·모닥불에 볶는다. 보리차를 우린다. */
    public static final DeferredItem<Item> ROASTED_BARLEY = ITEMS.registerSimpleItem("roasted_barley");
    /** 보리차: FD 요리 냄비에 볶은 보리 둘과 빈 병. 배불러도 마시고 편안함 1분, 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> BARLEY_TEA = ITEMS.register("barley_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F).build())));
    /** 보리빵: 보리 셋을 가로로 놓아 굽는다 (바닐라 빵과 같은 제작, 같은 수치). */
    public static final DeferredItem<Item> BARLEY_BREAD = ITEMS.registerSimpleItem("barley_bread",
            new Item.Properties().food(Foods.BREAD));
    /** 보리밥: FD 요리 냄비에 쌀과 보리. 쌀밥보다 든든하고 편안함 1분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BARLEY_RICE = ITEMS.register("barley_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(8).saturationModifier(0.5F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 소고기 보리 수프: FD 요리 냄비. FD 소고기 스튜와 같은 값에 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BEEF_BARLEY_SOUP = ITEMS.register("beef_barley_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));

    // 맥주 (설계 문서 5.6). 요리 냄비에 끓인 맥즙을 발효통에서 효모로 띄운다. 숙성은 하지 않는다.
    /** 맥즙: 보리 둘과 홉을 끓인 달고 쌉싸름한 물. 그냥 마셔도 되고 발효통에 부으면 맥주가 된다. */
    public static final DeferredItem<DrinkableItem> WORT = ITEMS.register("wort",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())));
    /** 흑맥즙: 보리 대신 볶은 보리 둘로 끓인 짙은 맥즙. 흑맥주가 된다. */
    public static final DeferredItem<DrinkableItem> DARK_WORT = ITEMS.register("dark_wort",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())));
    /** 맥주: 발효통에서 띄운 맥즙. 일할 기운이 나 성급함 2분. 술이라 잠깐 어지럽다. */
    public static final DeferredItem<DrinkableItem> BEER = ITEMS.register("beer",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 흑맥주: 흑맥즙을 띄운 든든한 맥주. 저항 45초. 술이라 잠깐 어지럽다. */
    public static final DeferredItem<DrinkableItem> DARK_BEER = ITEMS.register("dark_beer",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 밀맥즙: 보리 대신 밀 둘로 끓인 뿌연 맥즙. 밀맥주가 된다. */
    public static final DeferredItem<DrinkableItem> WHEAT_WORT = ITEMS.register("wheat_wort",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())));
    /** 밀맥주: 밀맥즙을 띄운 가벼운 맥주. 점프 강화 2분. 술이라 잠깐 어지럽다. */
    public static final DeferredItem<DrinkableItem> WHEAT_BEER = ITEMS.register("wheat_beer",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.JUMP, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));

    // 과일주 (설계 문서 5.6). 압착기로 짠 과일 주스를 발효통에서 효모로 띄운다. 맥주처럼 숙성은 하지 않고, 술이라 잠깐 어지럽다.
    /** 사과주: 사과 주스를 띄운 술. 신속 2분. */
    public static final DeferredItem<DrinkableItem> APPLE_CIDER = ITEMS.register("apple_cider",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 배주: 배 주스를 띄운 시원한 술. 화염 저항 2분. */
    public static final DeferredItem<DrinkableItem> PEAR_WINE = ITEMS.register("pear_wine",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 복숭아주: 복숭아 주스를 띄운 술. 흡수 30초 (황금 사과나 빈티지 와인보다 짧다). */
    public static final DeferredItem<DrinkableItem> PEACH_WINE = ITEMS.register("peach_wine",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 30 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));

    // 벌꿀주와 베리 와인 (설계 문서 5.6). 꿀병이나 베리 주스를 발효통에서 효모로 띄운다.
    /** 벌꿀주: 꿀병을 그대로 띄운 술. 재생 20초. */
    public static final DeferredItem<DrinkableItem> MEAD = ITEMS.register("mead",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 20 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 베리 와인: 베리 주스를 띄운 술. 포도 와인과 달리 숙성·병입하지 않는다. 행운 2분. */
    public static final DeferredItem<DrinkableItem> BERRY_WINE = ITEMS.register("berry_wine",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.LUCK, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));

    // 매실주와 스파클링 와인 (설계 문서 5.6).
    /** 설탕에 재운 매실: 매실 셋과 설탕을 병에 담았다. 발효 항아리에서 매실청이 된다. */
    public static final DeferredItem<Item> SUGARED_GREEN_PLUMS = ITEMS.registerSimpleItem("sugared_green_plums",
            new Item.Properties().stacksTo(16));
    /** 매실청: 항아리에서 우러난 새콤달콤한 청. 그냥 마셔도 되고 발효통에 부으면 매실주가 된다. */
    public static final DeferredItem<DrinkableItem> GREEN_PLUM_SYRUP = ITEMS.register("green_plum_syrup",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).alwaysEdible().build())));
    /** 매실주: 매실청을 띄운 술. 속이 든든해 영양 공급 2분. 술이라 잠깐 어지럽다. */
    public static final DeferredItem<DrinkableItem> GREEN_PLUM_WINE = ITEMS.register("green_plum_wine",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 스파클링 밑술: 포도 둘과 설탕을 끓인 달콤한 즙. 품종은 가리지 않는다. 스파클링 와인이 된다. */
    public static final DeferredItem<DrinkableItem> SPARKLING_MUST = ITEMS.register("sparkling_must",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())));
    /** 스파클링 와인: 거품이 이는 가벼운 와인. 포도 와인과 달리 숙성·병입하지 않는다. 느린 낙하 2분. 술이라 잠깐 어지럽다. */
    public static final DeferredItem<DrinkableItem> SPARKLING_WINE = ITEMS.register("sparkling_wine",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));

    // 쌀 술 (설계 문서 5.6). 쌀을 쪄 담근 술밑을 발효통에서 효모로 띄운다. 맥주처럼 숙성은 하지 않고, 술이라 잠깐 어지럽다.
    /** 술밑: 쌀 둘에 밀(누룩)을 섞은 걸쭉한 밑술. 막걸리가 된다. */
    public static final DeferredItem<DrinkableItem> RICE_MASH = ITEMS.register("rice_mash",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())));
    /** 맑은 술밑: 쌀 셋으로만 담근 밑술. 청주가 된다. */
    public static final DeferredItem<DrinkableItem> CLEAR_RICE_MASH = ITEMS.register("clear_rice_mash",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).alwaysEdible().build())));
    /** 막걸리: 뿌옇고 든든한 쌀 술. 편안함 2분. */
    public static final DeferredItem<DrinkableItem> MAKGEOLLI = ITEMS.register("makgeolli",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.5F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));
    /** 청주: 맑게 익은 쌀 술. 눈이 밝아져 야간 투시 2분. */
    public static final DeferredItem<DrinkableItem> CHEONGJU = ITEMS.register("cheongju",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 2 * 60 * 20), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 5 * 20), 1.0F).build())));

    // 안주 요리 (설계 문서 11.1). 술을 넣어 만들지만 끓이거나 튀기면서 술기운이 날아가 어지럽지 않다. 빈 병은 돌려받는다.
    /** 생선에 맥주로 갠 튀김옷을 입혔다. 튀김솥에 넣어 맥주 반죽 생선튀김을 만든다. */
    public static final DeferredItem<Item> BATTERED_FISH = ITEMS.registerSimpleItem("battered_fish");
    /** 맥주 반죽 생선튀김: 익힌 연어(6)보다 튀김옷만큼 더 든든하다. */
    public static final DeferredItem<Item> FRIED_FISH = ITEMS.registerSimpleItem("fried_fish",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).build()));
    /** 흑맥주 소고기 스튜: 소고기와 뿌리채소를 흑맥주에 졸인다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> DARK_BEER_BEEF_STEW = ITEMS.register("dark_beer_beef_stew",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 사과주 돼지고기 조림: 돼지고기와 사과를 사과주에 조린다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CIDER_BRAISED_PORK = ITEMS.register("cider_braised_pork",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 배주 닭고기 조림: 닭고기와 배를 배주에 조린다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PEAR_WINE_CHICKEN = ITEMS.register("pear_wine_chicken",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 복숭아주 연어 조림: 연어와 복숭아를 복숭아주에 조린다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PEACH_WINE_SALMON = ITEMS.register("peach_wine_salmon",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 벌꿀주 토끼 조림: 토끼고기와 당근을 벌꿀주에 조린다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MEAD_RABBIT = ITEMS.register("mead_rabbit",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 베리 와인 양고기 조림: 양고기와 베리를 베리 와인에 조린다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BERRY_WINE_LAMB = ITEMS.register("berry_wine_lamb",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 청주 대구찜: 대구와 무를 청주에 찐다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CHEONGJU_COD = ITEMS.register("cheongju_cod",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 파전 반죽: 밀가루, 달걀, 대파를 막걸리로 갰다. 화로나 훈연기, 모닥불(FD 프라이팬)에 부친다. */
    public static final DeferredItem<Item> PAJEON_BATTER = ITEMS.registerSimpleItem("pajeon_batter");
    /** 파전: 막걸리 반죽으로 바삭하게 부친 대파 부침개. */
    public static final DeferredItem<Item> PAJEON = ITEMS.registerSimpleItem("pajeon",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).build()));
    /** 밀맥주 치즈 수프: 치즈와 버터를 밀맥주에 녹인다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BEER_CHEESE_SOUP = ITEMS.register("beer_cheese_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));

    // 일본 요리 (설계 문서 11.1). 초밥은 FD 대구·연어 초밥을 그대로 쓴다.
    /** 주먹밥: 쌀밥에 익힌 생선을 넣고 김(말린 다시마)으로 싸서 둘. 빨리 먹는 휴대 음식. */
    public static final DeferredItem<Item> ONIGIRI = ITEMS.registerSimpleItem("onigiri",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).fast().build()));
    /** 우동: 생면, 간장, 말린 다시마, 대파를 끓인다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> UDON = ITEMS.register("udon",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 라멘: 생면, 날돼지고기, 달걀, 간장, 대파를 끓인다. 우동보다 든든하고 편안함 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> RAMEN = ITEMS.register("ramen",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    /** 오야코동: 쌀밥에 닭고기와 달걀을 얹은 덮밥. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> OYAKODON = ITEMS.register("oyakodon",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 소바: 생면을 간장과 다시마 국물에 말고 간 무를 얹었다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> SOBA = ITEMS.register("soba",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 돼지고기에 밀가루 튀김옷을 입혔다. 튀김솥에 넣어 돈카츠를 만든다. */
    public static final DeferredItem<Item> BATTERED_PORK = ITEMS.registerSimpleItem("battered_pork");
    /** 돈카츠: 익힌 돼지고기(8)보다 튀김옷만큼 더 든든하다. */
    public static final DeferredItem<Item> TONKATSU = ITEMS.registerSimpleItem("tonkatsu",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    /** 가츠동: 쌀밥에 돈카츠와 달걀을 얹은 덮밥. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> KATSUDON = ITEMS.register("katsudon",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(15).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 생선과 채소에 밀가루 튀김옷을 입혔다. 튀김솥에 넣어 덴푸라를 만든다. */
    public static final DeferredItem<Item> BATTERED_TEMPURA = ITEMS.registerSimpleItem("battered_tempura");
    /** 덴푸라: 생선과 채소 튀김. */
    public static final DeferredItem<Item> TEMPURA = ITEMS.registerSimpleItem("tempura",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.7F).build()));

    // 중국 요리 (설계 문서 11.1). 찐만두와 찐빵은 찜기 항목에 있다.
    /** 두부: 콩을 물에 끓여 굳혔다. 그냥 먹어도 되고 요리 재료로 쓴다. */
    public static final DeferredItem<Item> TOFU = ITEMS.registerSimpleItem("tofu",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).build()));
    /** 마파두부: 두부와 돼지고기를 고춧가루에 볶았다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MAPO_TOFU = ITEMS.register("mapo_tofu",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 탕수육: 돼지고기 튀김(돈카츠)에 새콤달콤한 소스를 부었다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> SWEET_AND_SOUR_PORK = ITEMS.register("sweet_and_sour_pork",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 마라탕: 국수, 두부, 배추, 버섯, 소고기를 얼큰하게 끓였다. 편안함 5분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MALATANG = ITEMS.register("malatang",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));

    /** 양저우 볶음밥: 달걀, 돼지고기, 대파를 간장으로 볶은 밥. 영양 공급 3분. 그릇이 남는다. 기본 볶음밥은 FD 것을 쓴다. */
    public static final DeferredItem<ConsumableItem> YANGZHOU_FRIED_RICE = ITEMS.register("yangzhou_fried_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 짜장면: 볶은 된장 소스를 얹은 국수. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> JAJANGMYEON = ITEMS.register("jajangmyeon",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));

    // 과일나무. 사과는 바닐라 사과를 그대로 쓴다. 오렌지 수치는 사과와 같다.
    public static final DeferredItem<BlockItem> APPLE_SAPLING = blockItem("apple_sapling", () -> ModBlocks.APPLE_SAPLING.get());
    public static final DeferredItem<BlockItem> APPLE_LEAVES = blockItem("apple_leaves", () -> ModBlocks.APPLE_LEAVES.get());
    public static final DeferredItem<Item> ORANGE = ITEMS.registerSimpleItem("orange",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()));
    public static final DeferredItem<BlockItem> ORANGE_SAPLING = blockItem("orange_sapling", () -> ModBlocks.ORANGE_SAPLING.get());
    public static final DeferredItem<BlockItem> ORANGE_LEAVES = blockItem("orange_leaves", () -> ModBlocks.ORANGE_LEAVES.get());
    /** 올리브는 날로 먹으면 쓰고 작아서 배가 조금만 찬다. 주로 압착기로 올리브유를 짠다. */
    public static final DeferredItem<Item> OLIVE = ITEMS.registerSimpleItem("olive",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2F).build()));
    public static final DeferredItem<BlockItem> OLIVE_SAPLING = blockItem("olive_sapling", () -> ModBlocks.OLIVE_SAPLING.get());
    public static final DeferredItem<BlockItem> OLIVE_LEAVES = blockItem("olive_leaves", () -> ModBlocks.OLIVE_LEAVES.get());
    /** 레몬은 시어서 날로는 조금만 배가 찬다. 주로 즙·요리에 쓴다. */
    public static final DeferredItem<Item> LEMON = ITEMS.registerSimpleItem("lemon",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
    public static final DeferredItem<BlockItem> LEMON_SAPLING = blockItem("lemon_sapling", () -> ModBlocks.LEMON_SAPLING.get());
    public static final DeferredItem<BlockItem> LEMON_LEAVES = blockItem("lemon_leaves", () -> ModBlocks.LEMON_LEAVES.get());
    public static final DeferredItem<Item> PEACH = ITEMS.registerSimpleItem("peach",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> PEACH_SAPLING = blockItem("peach_sapling", () -> ModBlocks.PEACH_SAPLING.get());
    public static final DeferredItem<BlockItem> PEACH_LEAVES = blockItem("peach_leaves", () -> ModBlocks.PEACH_LEAVES.get());
    // 라임, 자두, 감, 석류 (설계 문서 4.2). 라임은 레몬처럼 시다.
    public static final DeferredItem<Item> LIME = ITEMS.registerSimpleItem("lime",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
    public static final DeferredItem<BlockItem> LIME_SAPLING = blockItem("lime_sapling", () -> ModBlocks.LIME_SAPLING.get());
    public static final DeferredItem<BlockItem> LIME_LEAVES = blockItem("lime_leaves", () -> ModBlocks.LIME_LEAVES.get());
    public static final DeferredItem<Item> PLUM = ITEMS.registerSimpleItem("plum",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<BlockItem> PLUM_SAPLING = blockItem("plum_sapling", () -> ModBlocks.PLUM_SAPLING.get());
    public static final DeferredItem<BlockItem> PLUM_LEAVES = blockItem("plum_leaves", () -> ModBlocks.PLUM_LEAVES.get());
    public static final DeferredItem<Item> PERSIMMON = ITEMS.registerSimpleItem("persimmon",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> PERSIMMON_SAPLING = blockItem("persimmon_sapling", () -> ModBlocks.PERSIMMON_SAPLING.get());
    public static final DeferredItem<BlockItem> PERSIMMON_LEAVES = blockItem("persimmon_leaves", () -> ModBlocks.PERSIMMON_LEAVES.get());
    public static final DeferredItem<Item> POMEGRANATE = ITEMS.registerSimpleItem("pomegranate",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<BlockItem> POMEGRANATE_SAPLING = blockItem("pomegranate_sapling", () -> ModBlocks.POMEGRANATE_SAPLING.get());
    public static final DeferredItem<BlockItem> POMEGRANATE_LEAVES = blockItem("pomegranate_leaves", () -> ModBlocks.POMEGRANATE_LEAVES.get());
    // 망고와 견과류 (설계 문서 4.2).
    public static final DeferredItem<Item> MANGO = ITEMS.registerSimpleItem("mango",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> MANGO_SAPLING = blockItem("mango_sapling", () -> ModBlocks.MANGO_SAPLING.get());
    public static final DeferredItem<BlockItem> MANGO_LEAVES = blockItem("mango_leaves", () -> ModBlocks.MANGO_LEAVES.get());
    public static final DeferredItem<Item> ALMOND = ITEMS.registerSimpleItem("almond",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> ALMOND_SAPLING = blockItem("almond_sapling", () -> ModBlocks.ALMOND_SAPLING.get());
    public static final DeferredItem<BlockItem> ALMOND_LEAVES = blockItem("almond_leaves", () -> ModBlocks.ALMOND_LEAVES.get());
    public static final DeferredItem<Item> WALNUT = ITEMS.registerSimpleItem("walnut",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> WALNUT_SAPLING = blockItem("walnut_sapling", () -> ModBlocks.WALNUT_SAPLING.get());
    public static final DeferredItem<BlockItem> WALNUT_LEAVES = blockItem("walnut_leaves", () -> ModBlocks.WALNUT_LEAVES.get());
    public static final DeferredItem<Item> CHESTNUT = ITEMS.registerSimpleItem("chestnut",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
    public static final DeferredItem<BlockItem> CHESTNUT_SAPLING = blockItem("chestnut_sapling", () -> ModBlocks.CHESTNUT_SAPLING.get());
    public static final DeferredItem<BlockItem> CHESTNUT_LEAVES = blockItem("chestnut_leaves", () -> ModBlocks.CHESTNUT_LEAVES.get());
    // 열대 나무 열매 (설계 문서 4.2).
    public static final DeferredItem<Item> BANANA = ITEMS.registerSimpleItem("banana",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> BANANA_SAPLING = blockItem("banana_sapling", () -> ModBlocks.BANANA_SAPLING.get());
    public static final DeferredItem<BlockItem> BANANA_LEAVES = blockItem("banana_leaves", () -> ModBlocks.BANANA_LEAVES.get());
    public static final DeferredItem<Item> COCONUT = ITEMS.registerSimpleItem("coconut",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build()));
    public static final DeferredItem<BlockItem> COCONUT_SAPLING = blockItem("coconut_sapling", () -> ModBlocks.COCONUT_SAPLING.get());
    public static final DeferredItem<BlockItem> COCONUT_LEAVES = blockItem("coconut_leaves", () -> ModBlocks.COCONUT_LEAVES.get());
    /** 매실: 덜 익은 푸른 열매라 시다. 설탕에 재워 매실청을 담근다. */
    public static final DeferredItem<Item> GREEN_PLUM = ITEMS.registerSimpleItem("green_plum",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
    public static final DeferredItem<BlockItem> GREEN_PLUM_SAPLING = blockItem("green_plum_sapling", () -> ModBlocks.GREEN_PLUM_SAPLING.get());
    public static final DeferredItem<BlockItem> GREEN_PLUM_LEAVES = blockItem("green_plum_leaves", () -> ModBlocks.GREEN_PLUM_LEAVES.get());
    public static final DeferredItem<Item> PEAR = ITEMS.registerSimpleItem("pear",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build()));
    public static final DeferredItem<BlockItem> PEAR_SAPLING = blockItem("pear_sapling", () -> ModBlocks.PEAR_SAPLING.get());
    public static final DeferredItem<BlockItem> PEAR_LEAVES = blockItem("pear_leaves", () -> ModBlocks.PEAR_LEAVES.get());
    /** 체리는 작아서 배가 조금 차지만 빨리 먹는다 (마른 켈프처럼). 한 번에 2~3개 딴다. */
    public static final DeferredItem<Item> CHERRY = ITEMS.registerSimpleItem("cherry",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).fast().build()));
    public static final DeferredItem<BlockItem> CHERRY_SAPLING = blockItem("cherry_sapling", () -> ModBlocks.CHERRY_SAPLING.get());
    public static final DeferredItem<BlockItem> CHERRY_LEAVES = blockItem("cherry_leaves", () -> ModBlocks.CHERRY_LEAVES.get());
    /**
     * 엔드 과일나무 (설계 문서 7.3). 공허사과는 코러스 열매처럼 먹으면 근처로 순간이동하고 언제든 먹을 수 있다.
     * 별빛사과는 고급 디저트 재료로, 사과보다 든든하고 야간 투시 30초.
     */
    public static final DeferredItem<Item> VOID_APPLE = ITEMS.register("void_apple",
            () -> new net.minecraft.world.item.ChorusFruitItem(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).alwaysEdible().build())));
    public static final DeferredItem<Item> STARLIGHT_APPLE = ITEMS.registerSimpleItem("starlight_apple",
            new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON).food(new FoodProperties.Builder()
                    .nutrition(5).saturationModifier(0.6F)
                    .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 600), 1.0F).build()));
    public static final DeferredItem<BlockItem> CRYSTAL_LOG = blockItem("crystal_log", () -> ModBlocks.CRYSTAL_LOG.get());
    public static final DeferredItem<BlockItem> CRYSTAL_LEAVES = blockItem("crystal_leaves", () -> ModBlocks.CRYSTAL_LEAVES.get());
    // 수정나무 목재 세트.
    public static final DeferredItem<BlockItem> CRYSTAL_WOOD = blockItem("crystal_wood", () -> ModBlocks.CRYSTAL_WOOD.get());
    public static final DeferredItem<BlockItem> STRIPPED_CRYSTAL_LOG = blockItem("stripped_crystal_log", () -> ModBlocks.STRIPPED_CRYSTAL_LOG.get());
    public static final DeferredItem<BlockItem> STRIPPED_CRYSTAL_WOOD = blockItem("stripped_crystal_wood", () -> ModBlocks.STRIPPED_CRYSTAL_WOOD.get());
    public static final DeferredItem<BlockItem> CRYSTAL_PLANKS = blockItem("crystal_planks", () -> ModBlocks.CRYSTAL_PLANKS.get());
    public static final DeferredItem<BlockItem> CRYSTAL_STAIRS = blockItem("crystal_stairs", () -> ModBlocks.CRYSTAL_STAIRS.get());
    public static final DeferredItem<BlockItem> CRYSTAL_SLAB = blockItem("crystal_slab", () -> ModBlocks.CRYSTAL_SLAB.get());
    public static final DeferredItem<BlockItem> CRYSTAL_FENCE = blockItem("crystal_fence", () -> ModBlocks.CRYSTAL_FENCE.get());
    public static final DeferredItem<BlockItem> CRYSTAL_FENCE_GATE = blockItem("crystal_fence_gate", () -> ModBlocks.CRYSTAL_FENCE_GATE.get());
    public static final DeferredItem<BlockItem> CRYSTAL_DOOR = blockItem("crystal_door", () -> ModBlocks.CRYSTAL_DOOR.get());
    public static final DeferredItem<BlockItem> CRYSTAL_TRAPDOOR = blockItem("crystal_trapdoor", () -> ModBlocks.CRYSTAL_TRAPDOOR.get());
    public static final DeferredItem<BlockItem> CRYSTAL_PRESSURE_PLATE = blockItem("crystal_pressure_plate", () -> ModBlocks.CRYSTAL_PRESSURE_PLATE.get());
    public static final DeferredItem<BlockItem> CRYSTAL_BUTTON = blockItem("crystal_button", () -> ModBlocks.CRYSTAL_BUTTON.get());
    public static final DeferredItem<net.minecraft.world.item.SignItem> CRYSTAL_SIGN = ITEMS.register("crystal_sign",
            () -> new net.minecraft.world.item.SignItem(new Item.Properties().stacksTo(16), ModBlocks.CRYSTAL_SIGN.get(), ModBlocks.CRYSTAL_WALL_SIGN.get()));
    public static final DeferredItem<net.minecraft.world.item.HangingSignItem> CRYSTAL_HANGING_SIGN = ITEMS.register("crystal_hanging_sign",
            () -> new net.minecraft.world.item.HangingSignItem(ModBlocks.CRYSTAL_HANGING_SIGN.get(), ModBlocks.CRYSTAL_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));
    /** 수정나무 보트: 보트 종류 farmerselation:crystal 은 META-INF/enumextensions.json 으로 Boat.Type 에 더한다 (ModBoatTypes). */
    public static final DeferredItem<net.minecraft.world.item.BoatItem> CRYSTAL_BOAT = ITEMS.register("crystal_boat",
            () -> new net.minecraft.world.item.BoatItem(false, ModBoatTypes.CRYSTAL.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<net.minecraft.world.item.BoatItem> CRYSTAL_CHEST_BOAT = ITEMS.register("crystal_chest_boat",
            () -> new net.minecraft.world.item.BoatItem(true, ModBoatTypes.CRYSTAL.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> VOID_APPLE_SAPLING = blockItem("void_apple_sapling", () -> ModBlocks.VOID_APPLE_SAPLING.get());
    public static final DeferredItem<BlockItem> VOID_APPLE_LEAVES = blockItem("void_apple_leaves", () -> ModBlocks.VOID_APPLE_LEAVES.get());
    public static final DeferredItem<BlockItem> STARLIGHT_APPLE_SAPLING = blockItem("starlight_apple_sapling",
            () -> ModBlocks.STARLIGHT_APPLE_SAPLING.get());
    public static final DeferredItem<BlockItem> STARLIGHT_APPLE_LEAVES = blockItem("starlight_apple_leaves",
            () -> ModBlocks.STARLIGHT_APPLE_LEAVES.get());

    // 중간 식재료
    public static final DeferredItem<Item> WHEAT_FLOUR = ITEMS.registerSimpleItem("wheat_flour");
    public static final DeferredItem<Item> CHILI_POWDER = ITEMS.registerSimpleItem("chili_powder");
    /** 식용유. 압착기로 짜서 유리병에 받는다. 요리에 쓰면 빈 병이 남는다. 튀김솥이 쓸 기름이다. */
    public static final DeferredItem<Item> OLIVE_OIL = ITEMS.registerSimpleItem("olive_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 감자를 FD 도마에서 칼로 썬 막대. 튀김솥에 넣어 감자튀김을 만든다. */
    public static final DeferredItem<Item> POTATO_SLICES = ITEMS.registerSimpleItem("potato_slices");
    /** 날닭고기에 밀가루 튀김옷을 입혔다. 튀김솥에 넣어 프라이드치킨을 만든다. */
    public static final DeferredItem<Item> BATTERED_CHICKEN = ITEMS.registerSimpleItem("battered_chicken");
    /** 양파를 둥글게 썰어 밀가루 튀김옷을 입혔다. 튀김솥에 넣어 양파링을 만든다. */
    public static final DeferredItem<Item> BATTERED_ONION = ITEMS.registerSimpleItem("battered_onion");
    /** 밀가루 반죽을 펴 만두피로 쓰고 고기나 양배추 소를 넣어 빚었다. 찜기에 쪄서 찐만두를 만든다. */
    public static final DeferredItem<Item> RAW_DUMPLING = ITEMS.registerSimpleItem("raw_dumpling");

    // 튀김. 튀김솥에서 튀긴다.
    /** 감자 하나(조각 둘)와 기름을 써서 구운 감자보다 조금 더 든든하다. */
    public static final DeferredItem<Item> FRENCH_FRIES = ITEMS.registerSimpleItem("french_fries",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.5F).build()));
    /** 익힌 닭고기(6)보다 튀김옷만큼 더 든든하다. */
    public static final DeferredItem<Item> FRIED_CHICKEN = ITEMS.registerSimpleItem("fried_chicken",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).build()));
    public static final DeferredItem<Item> ONION_RINGS = ITEMS.registerSimpleItem("onion_rings",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build()));
    public static final DeferredItem<Item> BATTERED_CHEESE = ITEMS.registerSimpleItem("battered_cheese");
    public static final DeferredItem<Item> CHEESE_STICKS = ITEMS.registerSimpleItem("cheese_sticks",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    /** FD 밀가루 반죽을 그대로 튀겼다. 화덕에 구우면 빵, 튀기면 도넛. */
    public static final DeferredItem<Item> DONUT = ITEMS.registerSimpleItem("donut",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).build()));
    // 화덕에 굽는 빵과 디저트 (설계 문서 11.1). 날것은 반죽대나 제작대에서 빚는다.
    public static final DeferredItem<Item> RAW_BAGUETTE = ITEMS.registerSimpleItem("raw_baguette");
    public static final DeferredItem<Item> BAGUETTE = ITEMS.registerSimpleItem("baguette",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.7F).build()));
    public static final DeferredItem<Item> RAW_MILK_BREAD = ITEMS.registerSimpleItem("raw_milk_bread");
    public static final DeferredItem<Item> MILK_BREAD = ITEMS.registerSimpleItem("milk_bread",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F).build()));
    public static final DeferredItem<Item> RAW_PRETZEL = ITEMS.registerSimpleItem("raw_pretzel");
    public static final DeferredItem<Item> PRETZEL = ITEMS.registerSimpleItem("pretzel",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_BAGEL = ITEMS.registerSimpleItem("raw_bagel");
    public static final DeferredItem<Item> BAGEL = ITEMS.registerSimpleItem("bagel",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_CHEESECAKE = ITEMS.registerSimpleItem("raw_cheesecake");
    public static final DeferredItem<Item> CHEESECAKE = ITEMS.registerSimpleItem("cheesecake",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_MACARON = ITEMS.registerSimpleItem("raw_macaron");
    public static final DeferredItem<Item> MACARON = ITEMS.registerSimpleItem("macaron",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).fast().build()));
    /** 커스터드 푸딩: 달걀과 우유를 냄비에 굳혔다. FD 발광 열매 커스터드처럼 재생 5초. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CUSTARD_PUDDING = ITEMS.register("custard_pudding",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F).build()), true));
    public static final DeferredItem<Item> CARAMEL_POPCORN = ITEMS.registerSimpleItem("caramel_popcorn",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).fast().build()));
    // 생크림, 초콜릿, 캐러멜 (설계 문서 10장)과 그것을 쓰는 디저트.
    public static final DeferredItem<Item> WHIPPED_CREAM = ITEMS.registerSimpleItem("whipped_cream");
    public static final DeferredItem<Item> CHOCOLATE = ITEMS.registerSimpleItem("chocolate",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).fast().build()));
    public static final DeferredItem<Item> CARAMEL = ITEMS.registerSimpleItem("caramel",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast().build()));
    public static final DeferredItem<Item> RAW_CHOUX = ITEMS.registerSimpleItem("raw_choux");
    public static final DeferredItem<Item> CHOUX = ITEMS.registerSimpleItem("choux",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).build()));
    /** 슈크림: 구운 슈에 생크림을 채웠다. */
    public static final DeferredItem<Item> CREAM_PUFF = ITEMS.registerSimpleItem("cream_puff",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).build()));
    /** 티라미수: 커피가 들어 신속 30초. */
    public static final DeferredItem<ConsumableItem> TIRAMISU = ITEMS.register("tiramisu",
            () -> new ConsumableItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F)
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F).build()), true));
    public static final DeferredItem<Item> STRAWBERRY_SHORTCAKE = ITEMS.registerSimpleItem("strawberry_shortcake",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F).build()));
    /** 우유 아이스크림: 편안함 1분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> MILK_ICE_CREAM = ITEMS.register("milk_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 딸기 아이스크림: 재생 5초. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> STRAWBERRY_ICE_CREAM = ITEMS.register("strawberry_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F)
                            .build()), true));
    /** 초콜릿 아이스크림: 신속 30초. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CHOCOLATE_ICE_CREAM = ITEMS.register("chocolate_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600), 1.0F)
                            .build()), true));
    /** 옥수수 알을 튀겨 터뜨렸다. 주전부리라 배는 덜 차지만 빨리 먹는다. */
    public static final DeferredItem<Item> POPCORN = ITEMS.registerSimpleItem("popcorn",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).fast().build()));

    // 포도. 지지대에 심어 덩굴로 키운다 (ModBlocks.GRAPE_VINES). 황금포도는 귀한 만큼 배부르고, 야생포도는 작다.
    public static final DeferredItem<Item> RED_GRAPE = ITEMS.registerSimpleItem("red_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> WHITE_GRAPE = ITEMS.registerSimpleItem("white_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> BLACK_GRAPE = ITEMS.registerSimpleItem("black_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> PINK_GRAPE = ITEMS.registerSimpleItem("pink_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> MUSCAT_GRAPE = ITEMS.registerSimpleItem("muscat_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build()));
    public static final DeferredItem<Item> GOLDEN_GRAPE = ITEMS.registerSimpleItem("golden_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> FROST_GRAPE = ITEMS.registerSimpleItem("frost_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> WILD_GRAPE = ITEMS.registerSimpleItem("wild_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
    /** 진홍포도: 네더 진홍빛 숲 품종. 나일리움 위 지지대에서 키운다. */
    public static final DeferredItem<Item> CRIMSON_GRAPE = ITEMS.registerSimpleItem("crimson_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    /** 영혼포도: 네더 영혼 모래 골짜기 품종. 영혼 모래·흙 위 지지대에서 키운다. */
    public static final DeferredItem<Item> SOUL_GRAPE = ITEMS.registerSimpleItem("soul_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    /** 공허포도: 엔드 품종. 엔드 돌 위 지지대에서 키운다. */
    public static final DeferredItem<Item> VOID_GRAPE = ITEMS.registerSimpleItem("void_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    /** 별빛포도: 엔드 고지 품종. 엔드 돌 위 지지대에서 키운다. */
    public static final DeferredItem<Item> STARLIGHT_GRAPE = ITEMS.registerSimpleItem("starlight_grape",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));

    /**
     * 포도 수확 가위 (설계 문서 5.3: 포도, 삽목 수확). 전정가위. 익은 덩굴을 거두면 포도가 하나 더 나오고 가끔 삽목이 나온다.
     * 바닐라 가위처럼 양털 깎기·거미줄 자르기도 한다.
     */
    public static final DeferredItem<ShearsItem> PRUNING_SHEARS = ITEMS.register("pruning_shears",
            () -> new ShearsItem(new Item.Properties().durability(300)
                    .component(DataComponents.TOOL, ShearsItem.createToolProperties())));
    /**
     * 낫 ({@link SickleItem}): 다 자란 작물을 우클릭하면 둘레(3×3, 효율 레벨마다 한 칸씩 넓게)를 거두고 다시 심는다.
     * 작물마다 30%(행운 레벨마다 10% 더) 확률로 수확물이 두 배. 재질은 내구도·인챈트 잘 붙는 정도만 다르다.
     */
    /** 과일 수확기 ({@link FruitPickerItem}): 8칸 멀리, 둘레 3×3×3의 익은 과일 잎을 한꺼번에 따서 인벤토리로. */
    public static final DeferredItem<FruitPickerItem> FRUIT_PICKER = ITEMS.register("fruit_picker",
            () -> new FruitPickerItem(new Item.Properties().durability(FruitPickerItem.DURABILITY)));
    public static final DeferredItem<SickleItem> IRON_SICKLE = sickle("iron_sickle", Tiers.IRON, new Item.Properties());
    public static final DeferredItem<SickleItem> GOLDEN_SICKLE = sickle("golden_sickle", Tiers.GOLD, new Item.Properties());
    public static final DeferredItem<SickleItem> DIAMOND_SICKLE = sickle("diamond_sickle", Tiers.DIAMOND, new Item.Properties());
    public static final DeferredItem<SickleItem> NETHERITE_SICKLE = sickle("netherite_sickle", Tiers.NETHERITE,
            new Item.Properties().fireResistant());
    /** 포도 삽목: 품종은 데이터 컴포넌트로 갖는다 ({@link GrapeCuttingItem}). */
    public static final DeferredItem<GrapeCuttingItem> GRAPE_CUTTING = ITEMS.register("grape_cutting",
            () -> new GrapeCuttingItem(new Item.Properties()));

    public static final DeferredItem<BlockItem> RED_GRAPE_BUSH = blockItem("red_grape_bush", () -> ModBlocks.RED_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> WHITE_GRAPE_BUSH = blockItem("white_grape_bush", () -> ModBlocks.WHITE_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> BLACK_GRAPE_BUSH = blockItem("black_grape_bush", () -> ModBlocks.BLACK_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> PINK_GRAPE_BUSH = blockItem("pink_grape_bush", () -> ModBlocks.PINK_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> MUSCAT_GRAPE_BUSH = blockItem("muscat_grape_bush", () -> ModBlocks.MUSCAT_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> GOLDEN_GRAPE_BUSH = blockItem("golden_grape_bush", () -> ModBlocks.GOLDEN_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> FROST_GRAPE_BUSH = blockItem("frost_grape_bush", () -> ModBlocks.FROST_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> WILD_GRAPE_BUSH = blockItem("wild_grape_bush", () -> ModBlocks.WILD_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> CRIMSON_GRAPE_BUSH = blockItem("crimson_grape_bush", () -> ModBlocks.CRIMSON_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> SOUL_GRAPE_BUSH = blockItem("soul_grape_bush", () -> ModBlocks.SOUL_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> VOID_GRAPE_BUSH = blockItem("void_grape_bush", () -> ModBlocks.VOID_GRAPE_BUSH.get());
    public static final DeferredItem<BlockItem> STARLIGHT_GRAPE_BUSH = blockItem("starlight_grape_bush", () -> ModBlocks.STARLIGHT_GRAPE_BUSH.get());

    // 찜 요리. 찜기에서 찐다.
    /** 한 번에 둘씩 찐다. FD 만두(요리 냄비)와는 다른 음식이다. */
    public static final DeferredItem<Item> STEAMED_DUMPLING = ITEMS.registerSimpleItem("steamed_dumpling",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** FD 밀가루 반죽을 그대로 쪘다. 화덕에 구우면 빵, 튀기면 도넛, 찌면 찐빵. */
    public static final DeferredItem<Item> STEAMED_BUN = ITEMS.registerSimpleItem("steamed_bun",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> STEAMED_CORN = ITEMS.registerSimpleItem("steamed_corn",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** FD 쌀 둘을 쪄서 친 떡. */
    public static final DeferredItem<Item> RICE_CAKE = ITEMS.registerSimpleItem("rice_cake",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).build()));

    // 음료. 압착기로 과일을 짜서 유리병에 받는다. FD 음료처럼 배가 불러도 마실 수 있고, 마시면 빈 병이 남는다.
    public static final DeferredItem<DrinkableItem> ORANGE_JUICE = juice("orange_juice");
    public static final DeferredItem<DrinkableItem> APPLE_JUICE = juice("apple_juice");
    public static final DeferredItem<DrinkableItem> LEMON_JUICE = juice("lemon_juice");
    public static final DeferredItem<DrinkableItem> PEACH_JUICE = juice("peach_juice");
    public static final DeferredItem<DrinkableItem> PEAR_JUICE = juice("pear_juice");
    public static final DeferredItem<DrinkableItem> BERRY_JUICE = juice("berry_juice");
    /** 포도 주스는 하나뿐이고 품종은 데이터 컴포넌트로 갖는다 ({@link GrapeDrinkItem}). 과즙 색은 포도 껍질 가운데 톤. */
    public static final DeferredItem<GrapeDrinkItem> GRAPE_JUICE = ITEMS.register("grape_juice",
            () -> new GrapeDrinkItem(juiceProperties(), varietyColors(
                    RED_GRAPE, 0xC03A44, WHITE_GRAPE, 0xDFE07A, BLACK_GRAPE, 0x7A3A9E, PINK_GRAPE, 0xEC80A8,
                    MUSCAT_GRAPE, 0xE8E89A, GOLDEN_GRAPE, 0xF6C53C, FROST_GRAPE, 0x96B8E8, WILD_GRAPE, 0x5A4A8C,
                    CRIMSON_GRAPE, 0xB8203A, SOUL_GRAPE, 0x429E9A, VOID_GRAPE, 0x56287A, STARLIGHT_GRAPE, 0x9094D6),
                    0x7A3A9E));
    /**
     * 미숙성 와인: 발효통에서 포도 주스를 발효한 것 (설계 문서 5.4~5.5의 Young 등급). 품종은 주스에서 이어진다.
     * 거친 술이라 마시면 잠깐 멀미가 난다. 색은 품종별 와인 색.
     */
    public static final DeferredItem<GrapeDrinkItem> YOUNG_WINE = ITEMS.register("young_wine",
            () -> new GrapeDrinkItem(new Item.Properties()
                    .craftRemainder(Items.GLASS_BOTTLE)
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 15 * 20), 1.0F).build()),
                    varietyColors(RED_GRAPE, 0x8A1C2C, WHITE_GRAPE, 0xE4D27A, BLACK_GRAPE, 0x4E1230, PINK_GRAPE, 0xE8849A,
                            MUSCAT_GRAPE, 0xF0E294, GOLDEN_GRAPE, 0xEAB33A, FROST_GRAPE, 0xD4E4F4, WILD_GRAPE, 0x6A2448,
                            CRIMSON_GRAPE, 0xA4142C, SOUL_GRAPE, 0x3A8C88, VOID_GRAPE, 0x4A1C6E, STARLIGHT_GRAPE, 0x7A80C8,
                            ModItems.DRAGON_BERRY, 0xA8306E),
                    0x6A1A30));
    /**
     * 숙성 와인: 오크 숙성통에서 일반 등급(3일) 이상 익힌 와인 (설계 문서 5.4~5.5). 품종과 숙성 틱을 갖는다.
     * 코르크에 밀랍을 씌운 병. 색은 미숙성 와인보다 조금 깊다.
     */
    public static final DeferredItem<AgedWineItem> AGED_WINE = ITEMS.register("aged_wine",
            () -> new AgedWineItem(new Item.Properties()
                    .craftRemainder(Items.GLASS_BOTTLE)
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5F).alwaysEdible().build()),
                    varietyColors(RED_GRAPE, 0x6E1022, WHITE_GRAPE, 0xE0BE5A, BLACK_GRAPE, 0x3A0A24, PINK_GRAPE, 0xD86E86,
                            MUSCAT_GRAPE, 0xEACF6E, GOLDEN_GRAPE, 0xE09E22, FROST_GRAPE, 0xE6D88A, WILD_GRAPE, 0x541A3A,
                            CRIMSON_GRAPE, 0x820C20, SOUL_GRAPE, 0x2A6E6A, VOID_GRAPE, 0x3A1458, STARLIGHT_GRAPE, 0x5C62A8,
                            ModItems.DRAGON_BERRY, 0x8A1F5A),
                    0x5A1428));
    /** 빈 와인병: 병입기에 끼워 숙성 와인 두 병을 담는다. 병입 와인을 마시면 돌아온다. */
    public static final DeferredItem<Item> EMPTY_WINE_BOTTLE = ITEMS.registerSimpleItem("empty_wine_bottle");
    /** 코르크: 병입기에서 와인병을 막는다. FD 나무껍질에서 깎는다. */
    public static final DeferredItem<Item> CORK = ITEMS.registerSimpleItem("cork");
    /**
     * 병입 와인: 병입기에서 숙성 와인 두 병을 와인병에 담고 코르크로 막은 것 (설계 문서 5.4). 병입하면 숙성 등급이 고정된다.
     * 상표에 품종 색. 두 병 분량이라 효과 시간이 두 배이고, 마시면 빈 와인병이 남는다.
     */
    public static final DeferredItem<AgedWineItem> BOTTLED_WINE = ITEMS.register("bottled_wine",
            () -> new AgedWineItem(new Item.Properties()
                    .craftRemainder(EMPTY_WINE_BOTTLE.get())
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.5F).alwaysEdible().build()),
                    varietyColors(RED_GRAPE, 0x8A1C2C, WHITE_GRAPE, 0xE0BE5A, BLACK_GRAPE, 0x5A2448, PINK_GRAPE, 0xE07A92,
                            MUSCAT_GRAPE, 0xEACF6E, GOLDEN_GRAPE, 0xF0B030, FROST_GRAPE, 0xB8D4F0, WILD_GRAPE, 0x6A3A6A,
                            CRIMSON_GRAPE, 0x9C1426, SOUL_GRAPE, 0x348A86, VOID_GRAPE, 0x5A2A82, STARLIGHT_GRAPE, 0x6C72B8,
                            ModItems.DRAGON_BERRY, 0xB03A78),
                    0x8A1C2C, 2));
    /** 와인잔: 놓아 두고 병입 와인이나 숙성 와인을 따른다. 와인 한 잔을 마시면 돌아온다. */
    public static final DeferredItem<BlockItem> WINE_GLASS = blockItem("wine_glass", () -> ModBlocks.WINE_GLASS.get());
    /** 맥주잔: 놓아 두고 맥주, 과일주, 쌀 술, 벌꿀주, 베리 와인을 따른다. */
    public static final DeferredItem<BlockItem> BEER_MUG = blockItem("beer_mug", () -> ModBlocks.BEER_MUG.get());
    /** 와인 한 잔: 숙성 와인 한 병 분량. 품종·숙성을 그대로 잇는다. 색은 잔에 비치는 와인 색 (숙성 와인과 같다). */
    public static final DeferredItem<AgedWineItem> GLASS_OF_WINE = ITEMS.register("glass_of_wine",
            () -> new AgedWineItem(new Item.Properties()
                    .craftRemainder(WINE_GLASS.get())
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).alwaysEdible().build()),
                    varietyColors(RED_GRAPE, 0x6E1022, WHITE_GRAPE, 0xE0BE5A, BLACK_GRAPE, 0x3A0A24, PINK_GRAPE, 0xD86E86,
                            MUSCAT_GRAPE, 0xEACF6E, GOLDEN_GRAPE, 0xE09E22, FROST_GRAPE, 0xE6D88A, WILD_GRAPE, 0x541A3A,
                            CRIMSON_GRAPE, 0x820C20, SOUL_GRAPE, 0x2A6E6A, VOID_GRAPE, 0x3A1458, STARLIGHT_GRAPE, 0x5C62A8,
                            ModItems.DRAGON_BERRY, 0x8A1F5A),
                    0x5A1428));
    /** 효모: 발효통에서 발효를 시작하는 재료. 한 통에 하나. */
    public static final DeferredItem<Item> YEAST = ITEMS.registerSimpleItem("yeast");

    /** 건조대에서 말린 것. 건포도는 어느 품종 포도를 말려도 같고, 육포는 날고기를 말린다. 둘 다 빨리 먹는다. */
    public static final DeferredItem<Item> RAISINS = ITEMS.registerSimpleItem("raisins",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).fast().build()));
    public static final DeferredItem<Item> JERKY = ITEMS.registerSimpleItem("jerky",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7F).fast().build()));

    // 네더 농업
    public static final DeferredItem<BlockItem> VOLCANIC_SOIL = blockItem("volcanic_soil", () -> ModBlocks.VOLCANIC_SOIL.get());
    public static final DeferredItem<BlockItem> LAVA_IRRIGATION_CHANNEL = blockItem("lava_irrigation_channel",
            () -> ModBlocks.LAVA_IRRIGATION_CHANNEL.get());
    public static final DeferredItem<BlockItem> NETHER_GREENHOUSE_GLASS = blockItem("nether_greenhouse_glass",
            () -> ModBlocks.NETHER_GREENHOUSE_GLASS.get());
    /** 마그마 비료: 네더 고온성 작물(화염고추, 진홍포도 등)을 뼛가루처럼 키운다. 블레이즈 가루와 뼛가루로 만든다. */
    public static final DeferredItem<DimensionFertilizerItem> MAGMA_FERTILIZER = ITEMS.register("magma_fertilizer",
            () -> new DimensionFertilizerItem(Greenhouse.Climate.NETHER, new Item.Properties()));
    /** 영혼 비료: 네더 영혼 계열 작물(영혼당근, 영혼베리, 유령버섯, 영혼포도)만 키운다. 영혼 모래와 뼛가루로 만든다. */
    public static final DeferredItem<DimensionFertilizerItem> SOUL_FERTILIZER = ITEMS.register("soul_fertilizer",
            () -> new DimensionFertilizerItem(Greenhouse.Climate.NETHER, true, new Item.Properties()));

    // 엔드 농업
    public static final DeferredItem<BlockItem> END_SOIL = blockItem("end_soil", () -> ModBlocks.END_SOIL.get());
    public static final DeferredItem<BlockItem> RICH_BASALT = blockItem("rich_basalt", () -> ModBlocks.RICH_BASALT.get());
    public static final DeferredItem<BlockItem> RICH_VOLCANIC_SOIL = blockItem("rich_volcanic_soil", () -> ModBlocks.RICH_VOLCANIC_SOIL.get());
    public static final DeferredItem<BlockItem> CRIMSON_FARMLAND = blockItem("crimson_farmland", () -> ModBlocks.CRIMSON_FARMLAND.get());
    public static final DeferredItem<BlockItem> WARPED_FARMLAND = blockItem("warped_farmland", () -> ModBlocks.WARPED_FARMLAND.get());
    public static final DeferredItem<BlockItem> RICH_SOUL_SOIL = blockItem("rich_soul_soil", () -> ModBlocks.RICH_SOUL_SOIL.get());
    public static final DeferredItem<BlockItem> ASH_COMPOST = blockItem("ash_compost", () -> ModBlocks.ASH_COMPOST.get());
    public static final DeferredItem<BlockItem> END_ENERGY_CRYSTAL = blockItem("end_energy_crystal",
            () -> ModBlocks.END_ENERGY_CRYSTAL.get());
    public static final DeferredItem<BlockItem> RICH_END_STONE = blockItem("rich_end_stone", () -> ModBlocks.RICH_END_STONE.get());
    public static final DeferredItem<BlockItem> RICH_END_SOIL = blockItem("rich_end_soil", () -> ModBlocks.RICH_END_SOIL.get());
    public static final DeferredItem<BlockItem> VOID_FARMLAND = blockItem("void_farmland", () -> ModBlocks.VOID_FARMLAND.get());
    public static final DeferredItem<BlockItem> STARLIGHT_FARMLAND = blockItem("starlight_farmland", () -> ModBlocks.STARLIGHT_FARMLAND.get());
    public static final DeferredItem<BlockItem> CHORUS_COMPOST = blockItem("chorus_compost", () -> ModBlocks.CHORUS_COMPOST.get());
    public static final DeferredItem<BlockItem> STARLIGHT_LANTERN = blockItem("starlight_lantern", () -> ModBlocks.STARLIGHT_LANTERN.get());
    public static final DeferredItem<BlockItem> ENDER_HIVE = blockItem("ender_hive", () -> ModBlocks.ENDER_HIVE.get());
    /**
     * 별빛 꿀 (설계 문서 7.4): 엔더 벌통에 건 유리병에 담긴다. 꿀병처럼 마시면 독이 풀리고, 꿀병 값에 느린 낙하 30초.
     * 꿀병처럼 공허 설탕 셋이 된다.
     */
    public static final DeferredItem<Item> STARLIGHT_HONEY_BOTTLE = ITEMS.register("starlight_honey_bottle",
            () -> new net.minecraft.world.item.HoneyBottleItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.1F)
                            .effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 600), 1.0F).build())));
    /** 별빛 비료: 엔드 작물을 공허 비료 두 번만큼 키운다 (설계 문서 7.2 고급 성장 촉진). 공허 비료와 발광석 가루로 만든다. */
    public static final DeferredItem<DimensionFertilizerItem> STARLIGHT_FERTILIZER = ITEMS.register("starlight_fertilizer",
            () -> new DimensionFertilizerItem(Greenhouse.Climate.END, false, 2, new Item.Properties()));
    public static final DeferredItem<BlockItem> END_GREENHOUSE_GLASS = blockItem("end_greenhouse_glass",
            () -> ModBlocks.END_GREENHOUSE_GLASS.get());
    /** 공허 비료: 엔드 작물(공허감자, 공허·별빛포도)을 뼛가루처럼 키운다. 엔더 진주와 뼛가루로 만든다. */
    public static final DeferredItem<DimensionFertilizerItem> VOID_FERTILIZER = ITEMS.register("void_fertilizer",
            () -> new DimensionFertilizerItem(Greenhouse.Climate.END, new Item.Properties()));
    /** 공허감자: 감자처럼 그대로 심고, 날로 먹을 수 있다 (수치는 바닐라 감자와 같다). */
    public static final DeferredItem<ItemNameBlockItem> VOID_POTATO = ITEMS.register("void_potato",
            () -> new ItemNameBlockItem(ModBlocks.VOID_POTATO_CROP.get(), new Item.Properties().food(Foods.POTATO)));
    public static final DeferredItem<BlockItem> WILD_VOID_POTATO = blockItem("wild_void_potato",
            () -> ModBlocks.WILD_VOID_POTATO.get());
    /** 구운 공허감자: 엔드의 기본 식량 (설계 문서 7.3). 수치는 바닐라 구운 감자와 같다. */
    /** 엔드 작물 1차 묶음 (설계 문서 7.3). 코러스 토마토·엔더고추는 씨앗을 따로 받는다 (수확물 하나 → 씨앗 둘). */
    public static final DeferredItem<Item> CHORUS_TOMATO = ITEMS.registerSimpleItem("chorus_tomato");
    public static final DeferredItem<ItemNameBlockItem> CHORUS_TOMATO_SEEDS = seed("chorus_tomato_seeds", () -> ModBlocks.CHORUS_TOMATO_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CHORUS_TOMATO = blockItem("wild_chorus_tomato", () -> ModBlocks.WILD_CHORUS_TOMATO.get());
    /** 달빛당근: 당근처럼 그대로 심고 날로 먹는다 (바닐라 당근과 같은 수치). 작물은 은은하게 빛난다. */
    public static final DeferredItem<ItemNameBlockItem> MOONLIGHT_CARROT = ITEMS.register("moonlight_carrot",
            () -> new ItemNameBlockItem(ModBlocks.MOONLIGHT_CARROT_CROP.get(), new Item.Properties().food(Foods.CARROT)));
    public static final DeferredItem<BlockItem> WILD_MOONLIGHT_CARROT = blockItem("wild_moonlight_carrot", () -> ModBlocks.WILD_MOONLIGHT_CARROT.get());
    /** 별빛밀: 엔드 밀가루(별빛 밀가루)의 원료. 씨앗을 따로 받는다. */
    public static final DeferredItem<Item> STARLIGHT_WHEAT = ITEMS.registerSimpleItem("starlight_wheat");
    public static final DeferredItem<ItemNameBlockItem> STARLIGHT_WHEAT_SEEDS = seed("starlight_wheat_seeds", () -> ModBlocks.STARLIGHT_WHEAT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_STARLIGHT_WHEAT = blockItem("wild_starlight_wheat", () -> ModBlocks.WILD_STARLIGHT_WHEAT.get());
    /** 공허쌀: FD 쌀처럼 낟알을 그대로 심는 엔드 곡물. 물 대신 엔드 토양에 심는다. */
    public static final DeferredItem<ItemNameBlockItem> VOID_RICE = seed("void_rice", () -> ModBlocks.VOID_RICE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_VOID_RICE = blockItem("wild_void_rice", () -> ModBlocks.WILD_VOID_RICE.get());
    public static final DeferredItem<Item> ENDER_PEPPER = ITEMS.registerSimpleItem("ender_pepper");
    public static final DeferredItem<ItemNameBlockItem> ENDER_PEPPER_SEEDS = seed("ender_pepper_seeds", () -> ModBlocks.ENDER_PEPPER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_ENDER_PEPPER = blockItem("wild_ender_pepper", () -> ModBlocks.WILD_ENDER_PEPPER.get());
    /**
     * 엔드 작물 2차 묶음 (설계 문서 7.3). 베리 둘은 달콤한 열매, 별빛딸기는 딸기와 같은 수치로 날로 먹는다.
     * 버섯 둘과 별꽃허브는 날로 못 먹고 요리·향신료에 쓴다. 별빛딸기만 씨앗을 따로 받는다 (딸기 하나 → 씨앗 하나).
     */
    public static final DeferredItem<ItemNameBlockItem> MOONLIGHT_BERRY = ITEMS.register("moonlight_berry",
            () -> new ItemNameBlockItem(ModBlocks.MOONLIGHT_BERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_MOONLIGHT_BERRY = blockItem("wild_moonlight_berry", () -> ModBlocks.WILD_MOONLIGHT_BERRY.get());
    public static final DeferredItem<ItemNameBlockItem> VOID_BERRY = ITEMS.register("void_berry",
            () -> new ItemNameBlockItem(ModBlocks.VOID_BERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_VOID_BERRY = blockItem("wild_void_berry", () -> ModBlocks.WILD_VOID_BERRY.get());
    public static final DeferredItem<Item> STARLIGHT_STRAWBERRY = ITEMS.registerSimpleItem("starlight_strawberry",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build()));
    public static final DeferredItem<ItemNameBlockItem> STARLIGHT_STRAWBERRY_SEEDS = seed("starlight_strawberry_seeds",
            () -> ModBlocks.STARLIGHT_STRAWBERRY_CROP.get());
    public static final DeferredItem<BlockItem> WILD_STARLIGHT_STRAWBERRY = blockItem("wild_starlight_strawberry",
            () -> ModBlocks.WILD_STARLIGHT_STRAWBERRY.get());
    public static final DeferredItem<ItemNameBlockItem> VOID_MUSHROOM = seed("void_mushroom", () -> ModBlocks.VOID_MUSHROOM_CROP.get());
    public static final DeferredItem<BlockItem> WILD_VOID_MUSHROOM = blockItem("wild_void_mushroom", () -> ModBlocks.WILD_VOID_MUSHROOM.get());
    /** 은하버섯: 드문 엔드 버섯 (야생은 공허감자의 3분의 1만 난다). */
    public static final DeferredItem<ItemNameBlockItem> GALAXY_MUSHROOM = seed("galaxy_mushroom", () -> ModBlocks.GALAXY_MUSHROOM_CROP.get());
    public static final DeferredItem<BlockItem> WILD_GALAXY_MUSHROOM = blockItem("wild_galaxy_mushroom", () -> ModBlocks.WILD_GALAXY_MUSHROOM.get());
    public static final DeferredItem<ItemNameBlockItem> STARFLOWER_HERB = seed("starflower_herb", () -> ModBlocks.STARFLOWER_HERB_CROP.get());
    public static final DeferredItem<BlockItem> WILD_STARFLOWER_HERB = blockItem("wild_starflower_herb", () -> ModBlocks.WILD_STARFLOWER_HERB.get());
    /**
     * 엔드 작물 3차 묶음 (설계 문서 7.3). 중력호박·별빛멜론은 지옥호박·용암멜론과 같은 수치와 씨앗 수
     * (호박 하나에 씨앗 넷, 조각 하나에 씨앗 하나). 수정연근·드래곤베리는 그대로 심는다.
     */
    public static final DeferredItem<BlockItem> GRAVITY_PUMPKIN = blockItem("gravity_pumpkin", () -> ModBlocks.GRAVITY_PUMPKIN.get());
    public static final DeferredItem<Item> GRAVITY_PUMPKIN_SLICE = ITEMS.registerSimpleItem("gravity_pumpkin_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<ItemNameBlockItem> GRAVITY_PUMPKIN_SEEDS = seed("gravity_pumpkin_seeds", () -> ModBlocks.GRAVITY_PUMPKIN_STEM.get());
    public static final DeferredItem<BlockItem> STARLIGHT_MELON = blockItem("starlight_melon", () -> ModBlocks.STARLIGHT_MELON.get());
    public static final DeferredItem<Item> STARLIGHT_MELON_SLICE = ITEMS.registerSimpleItem("starlight_melon_slice",
            new Item.Properties().food(Foods.MELON_SLICE));
    public static final DeferredItem<ItemNameBlockItem> STARLIGHT_MELON_SEEDS = seed("starlight_melon_seeds", () -> ModBlocks.STARLIGHT_MELON_STEM.get());
    /** 수정연근: 결정 곁에서 자라는 뿌리채소. 날로는 못 먹고 요리에 쓴다. */
    public static final DeferredItem<ItemNameBlockItem> CRYSTAL_LOTUS_ROOT = seed("crystal_lotus_root", () -> ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CRYSTAL_LOTUS_ROOT = blockItem("wild_crystal_lotus_root", () -> ModBlocks.WILD_CRYSTAL_LOTUS_ROOT.get());
    /** 드래곤베리: 최상급 희귀 과일. 언제든 먹을 수 있고 배고픔 4, 재생 5초. */
    public static final DeferredItem<ItemNameBlockItem> DRAGON_BERRY = ITEMS.register("dragon_berry",
            () -> new ItemNameBlockItem(ModBlocks.DRAGON_BERRY_CROP.get(), new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F).build())));
    public static final DeferredItem<BlockItem> WILD_DRAGON_BERRY = blockItem("wild_dragon_berry", () -> ModBlocks.WILD_DRAGON_BERRY.get());
    public static final DeferredItem<Item> BAKED_VOID_POTATO = ITEMS.registerSimpleItem("baked_void_potato",
            new Item.Properties().food(Foods.BAKED_POTATO));
    /**
     * 공허감자 수프 (엔드 특산 요리): FD 조리 냄비에 공허감자 둘, 우유, 튀긴 코러스 열매. FD 수프만큼 든든하고(12, 0.8)
     * 1분 동안 느린 낙하가 붙어 엔드 섬 사이를 건널 때 쓴다. 다 먹으면 그릇이 남는다.
     */
    public static final DeferredItem<ConsumableItem> VOID_POTATO_SOUP = dimensionMeal("void_potato_soup", MobEffects.SLOW_FALLING);
    public static final DeferredItem<Item> FLAME_PEPPER = ITEMS.registerSimpleItem("flame_pepper");
    public static final DeferredItem<ItemNameBlockItem> FLAME_PEPPER_SEEDS = seed("flame_pepper_seeds", () -> ModBlocks.FLAME_PEPPER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_FLAME_PEPPER = blockItem("wild_flame_pepper", () -> ModBlocks.WILD_FLAME_PEPPER.get());
    /**
     * 화염고추 스튜 (네더 특산 요리): FD 조리 냄비에 화염고추 둘, 구운 감자, 진홍 버섯. FD 스튜만큼 든든하고(12, 0.8)
     * 1분 동안 화염 저항이 붙어 네더를 다닐 때 쓴다. 다 먹으면 그릇이 남는다.
     */
    /** 화염고추에 재밀가루 튀김옷을 입혔다. 튀김솥에 넣어 화염고추 튀김을 만든다. */
    public static final DeferredItem<Item> BATTERED_FLAME_PEPPER = ITEMS.registerSimpleItem("battered_flame_pepper");
    /** 화염고추 튀김 (설계 문서 6.5): 양파링보다 조금 든든하고 신속 1분. */
    public static final DeferredItem<Item> FLAME_PEPPER_FRITTERS = ITEMS.registerSimpleItem("flame_pepper_fritters",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SPEED, ModItems.DIMENSION_MEAL_EFFECT_TICKS), 1.0F)
                    .build()));
    public static final DeferredItem<ConsumableItem> FLAME_PEPPER_STEW = dimensionMeal("flame_pepper_stew", MobEffects.FIRE_RESISTANCE);
    /** 화염고추를 절구에 빻은 가루. */
    public static final DeferredItem<Item> FLAME_CHILI_POWDER = ITEMS.registerSimpleItem("flame_chili_powder");

    // 화산 토양 작물 2차 묶음 (설계 문서 6.3, 6.5).
    /** 마그마 토마토: 현무암 삼각주에서 나는 뜨거운 토마토. 날로는 먹지 못하고 요리에 쓴다. */
    public static final DeferredItem<Item> MAGMA_TOMATO = ITEMS.registerSimpleItem("magma_tomato");
    public static final DeferredItem<ItemNameBlockItem> MAGMA_TOMATO_SEEDS = seed("magma_tomato_seeds", () -> ModBlocks.MAGMA_TOMATO_CROP.get());
    public static final DeferredItem<BlockItem> WILD_MAGMA_TOMATO = blockItem("wild_magma_tomato", () -> ModBlocks.WILD_MAGMA_TOMATO.get());
    /** 잿빛 감자: 감자처럼 그대로 심고, 날로 먹을 수 있다 (수치는 바닐라 감자와 같다). */
    public static final DeferredItem<ItemNameBlockItem> ASH_POTATO = ITEMS.register("ash_potato",
            () -> new ItemNameBlockItem(ModBlocks.ASH_POTATO_CROP.get(), new Item.Properties().food(Foods.POTATO)));
    public static final DeferredItem<BlockItem> WILD_ASH_POTATO = blockItem("wild_ash_potato", () -> ModBlocks.WILD_ASH_POTATO.get());
    /** 잿빛 감자구이: 네더의 기본 식량 (설계 문서 6.5). 수치는 바닐라 구운 감자와 같다. */
    public static final DeferredItem<Item> BAKED_ASH_POTATO = ITEMS.registerSimpleItem("baked_ash_potato",
            new Item.Properties().food(Foods.BAKED_POTATO));
    /** 재밀: 네더 황무지의 잿빛 밀. 세 개로 재밀빵을 굽는다. */
    public static final DeferredItem<Item> ASH_WHEAT = ITEMS.registerSimpleItem("ash_wheat");
    public static final DeferredItem<ItemNameBlockItem> ASH_WHEAT_SEEDS = seed("ash_wheat_seeds", () -> ModBlocks.ASH_WHEAT_CROP.get());
    public static final DeferredItem<BlockItem> WILD_ASH_WHEAT = blockItem("wild_ash_wheat", () -> ModBlocks.WILD_ASH_WHEAT.get());
    /** 재밀빵: 재밀 셋을 가로로 놓아 굽는다 (바닐라 빵과 같은 제작, 같은 수치). */
    public static final DeferredItem<Item> ASH_BREAD = ITEMS.registerSimpleItem("ash_bread",
            new Item.Properties().food(Foods.BREAD));
    /** 황금뿌리: 네더 황무지에서 드물게 나는 고급 식재료. 생강처럼 뿌리를 그대로 심는다. */
    public static final DeferredItem<ItemNameBlockItem> GOLDEN_ROOT = ITEMS.register("golden_root",
            () -> new ItemNameBlockItem(ModBlocks.GOLDEN_ROOT_CROP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WILD_GOLDEN_ROOT = blockItem("wild_golden_root", () -> ModBlocks.WILD_GOLDEN_ROOT.get());
    /**
     * 마그마 토마토 파스타 (네더 특산 요리): FD 조리 냄비에 생면, 마그마 토마토 둘, 마늘. 화염고추 스튜처럼 12, 0.8에
     * 1분 동안 화염 저항. 다 먹으면 그릇이 남는다.
     */
    public static final DeferredItem<ConsumableItem> MAGMA_TOMATO_PASTA = dimensionMeal("magma_tomato_pasta", MobEffects.FIRE_RESISTANCE);
    // 네더 숲 작물 (설계 문서 6.3, 6.4, 6.5).
    // 네더 몹 드롭 (설계 문서 6.4): 바닐라 드롭에 더해지고, 설정 enableOptionalMobDrops로 끈다.
    /** 스트라이더 고기: 날로 먹으면 조금, 구우면 든든하다. */
    public static final DeferredItem<Item> RAW_STRIDER = ITEMS.registerSimpleItem("raw_strider",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
    /** 구운 스트라이더 고기: 용암을 걷던 고기라 먹으면 화염 저항 10초. */
    public static final DeferredItem<Item> COOKED_STRIDER = ITEMS.registerSimpleItem("cooked_strider",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F)
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200), 1.0F).build()));
    /** 호글린 갈비 (호글린 특수 부위): 양념해서 석쇠에 구우면 호글린 바비큐. */
    public static final DeferredItem<Item> HOGLIN_RIBS = ITEMS.registerSimpleItem("hoglin_ribs",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    /** 마그마 시럽·화염고춧가루·화산 소금으로 양념한 호글린 갈비. */
    public static final DeferredItem<Item> MARINATED_HOGLIN_RIBS = ITEMS.registerSimpleItem("marinated_hoglin_ribs");
    /** 호글린 바비큐 (설계 문서 6.5 높은 포만감): 불고기보다 든든하다. */
    public static final DeferredItem<Item> HOGLIN_BARBECUE = ITEMS.registerSimpleItem("hoglin_barbecue",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.0F).build()));

    // 네더 가공품 (설계 문서 6.4). 병·항아리에 담긴 것은 쓰고 나면 유리병이 남는다.
    /** 화산 소금: 맷돌에 마그마 블록을 갈아 얻는 네더 광물성 양념. */
    public static final DeferredItem<Item> VOLCANIC_SALT = ITEMS.registerSimpleItem("volcanic_salt");
    /** 재밀가루: 맷돌에 재밀을 간다. 밀가루처럼 반죽대에서 FD 밀가루 반죽이 된다. */
    public static final DeferredItem<Item> ASH_FLOUR = ITEMS.registerSimpleItem("ash_flour");
    /** 마그마 시럽: 보존용 항아리에 마그마 토마토를 졸인다. 잼처럼 토스트에 바른다. */
    public static final DeferredItem<Item> MAGMA_SYRUP = ITEMS.registerSimpleItem("magma_syrup",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 진홍빛 잼: 보존용 항아리에 진홍사과를 졸인다. */
    public static final DeferredItem<Item> CRIMSON_JAM = ITEMS.registerSimpleItem("crimson_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 진홍빛 식초: 발효 항아리에서 진홍포도 주스를 오래 삭힌다. */
    public static final DeferredItem<Item> CRIMSON_VINEGAR = ITEMS.registerSimpleItem("crimson_vinegar",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 네더 식용유: 압착기로 지옥호박씨를 짠다. 올리브유처럼 튀김솥 기름이다. */
    public static final DeferredItem<Item> NETHER_COOKING_OIL = ITEMS.registerSimpleItem("nether_cooking_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 영혼 효모: 유령버섯으로 띄운 효모. 효모처럼 발효통에서 와인 발효를 시작한다. */
    public static final DeferredItem<Item> SOUL_YEAST = ITEMS.registerSimpleItem("soul_yeast");
    /** 뒤틀린 오이 절임 (설계 문서 6.3 뒤틀린 오이의 절임): 진홍빛 식초와 화산 소금에 바로 절인다. 피클처럼 빨리 먹는다. */
    public static final DeferredItem<Item> WARPED_PICKLE = ITEMS.registerSimpleItem("warped_pickle",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5F).fast().build()));

    // 엔드 가공품 (설계 문서 7.4). 네더 가공품과 같은 틀: 병·항아리에 담긴 것은 쓰고 나면 유리병이 남는다.
    /** 별빛 밀가루: 맷돌에 별빛밀을 간다. 밀가루처럼 반죽대에서 FD 밀가루 반죽이 된다. */
    public static final DeferredItem<Item> STARLIGHT_FLOUR = ITEMS.registerSimpleItem("starlight_flour");
    /** 공허 설탕: 공허베리를 절구에 빻은 것. */
    public static final DeferredItem<Item> VOID_SUGAR = ITEMS.registerSimpleItem("void_sugar");
    /** 코러스 시럽: 보존용 항아리에 코러스 열매를 졸인다. 잼처럼 토스트에 바른다. */
    public static final DeferredItem<Item> CHORUS_SYRUP = ITEMS.registerSimpleItem("chorus_syrup",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 공허 식초: 발효 항아리에서 공허포도 주스를 오래 삭힌다. */
    public static final DeferredItem<Item> VOID_VINEGAR = ITEMS.registerSimpleItem("void_vinegar",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 별빛 식용유: 압착기로 별빛멜론씨·별빛밀 씨앗을 짠다. 올리브유처럼 튀김솥 기름이다. */
    public static final DeferredItem<Item> STARLIGHT_COOKING_OIL = ITEMS.registerSimpleItem("starlight_cooking_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 엔더 향신료: 엔더고추와 별꽃허브를 섞은 엔드 양념. */
    public static final DeferredItem<Item> ENDER_SPICE = ITEMS.registerSimpleItem("ender_spice");
    /** 수정 소금: 맷돌에 엔드 돌을 갈아 얻는 결정성 양념. */
    public static final DeferredItem<Item> CRYSTAL_SALT = ITEMS.registerSimpleItem("crystal_salt");
    /** 공허 효모: 공허버섯으로 띄운 효모. 효모처럼 발효통에서 와인 발효를 시작한다. */
    public static final DeferredItem<Item> VOID_YEAST = ITEMS.registerSimpleItem("void_yeast");
    /** 달빛 잼: 보존용 항아리에 달빛베리를 졸인다. */
    public static final DeferredItem<Item> MOONLIGHT_JAM = ITEMS.registerSimpleItem("moonlight_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 드래곤 과즙: 압착기에 드래곤베리 둘. 주스 값에 재생 10초, 흡수 1분. */
    public static final DeferredItem<DrinkableItem> DRAGON_JUICE = ITEMS.register("dragon_juice",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .rarity(net.minecraft.world.item.Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 1200), 1.0F).build())));
    /** 별빛 크림: 우유에 별빛딸기와 공허 설탕을 넣어 거품 낸 크림. 별빛 디저트 재료. */
    public static final DeferredItem<Item> STARLIGHT_CREAM = ITEMS.registerSimpleItem("starlight_cream");

    // 엔드 특산 요리 (설계 문서 7.5). 그릇 요리는 네더 특산 요리와 같은 값(12, 0.8)에 효과 1분.
    /** 공허버섯 스튜: FD 조리 냄비에 공허버섯 둘과 달빛당근. 야간 투시 1분. */
    public static final DeferredItem<ConsumableItem> VOID_MUSHROOM_STEW = dimensionMeal("void_mushroom_stew", MobEffects.NIGHT_VISION);
    /** 중력호박 수프: FD 조리 냄비에 중력호박 조각 둘, 공허감자, FD 우유병. 느린 낙하 1분. */
    public static final DeferredItem<ConsumableItem> GRAVITY_PUMPKIN_SOUP = dimensionMeal("gravity_pumpkin_soup", MobEffects.SLOW_FALLING);
    /** 엔더고추 볶음밥: FD 조리 냄비에 공허쌀, 엔더고추, 달빛당근, 달걀. 신속 1분. */
    public static final DeferredItem<ConsumableItem> ENDER_PEPPER_FRIED_RICE = dimensionMeal("ender_pepper_fried_rice", MobEffects.MOVEMENT_SPEED);
    /** 코러스 과일 샐러드: 그릇에 코러스 열매, 공허사과, 별빛멜론 조각. FD 혼합 샐러드 값(6, 0.6)에 FD 영양 공급 1분. */
    public static final DeferredItem<ConsumableItem> CHORUS_FRUIT_SALAD = ITEMS.register("chorus_fruit_salad",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 공허 감자튀김: 튀김솥에 공허감자 하나. 감자튀김과 같은 기본 식량 (7, 0.5). */
    public static final DeferredItem<Item> VOID_POTATO_FRIES = ITEMS.registerSimpleItem("void_potato_fries",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.5F).build()));
    /** 별빛 크루아상 반죽: 밀가루 반죽, 버터, 별빛 밀가루를 접은 것. 화덕에 굽는다. */
    public static final DeferredItem<Item> RAW_STARLIGHT_CROISSANT = ITEMS.registerSimpleItem("raw_starlight_croissant");
    /** 별빛 크루아상: 화덕에 구운 버터 빵. 빵보다 든든하고(6, 0.6) FD 영양 공급 1분. */
    public static final DeferredItem<Item> STARLIGHT_CROISSANT = ITEMS.registerSimpleItem("starlight_croissant",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                    .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.SHORT_DURATION), 1.0F).build()));
    /** 별빛 베리 파이: 체리 파이와 같은 틀에 별빛딸기 셋, 공허 설탕 둘. 한 조각은 FD 파이 조각 값에 발광 30초. */
    public static final DeferredItem<BlockItem> STARLIGHT_BERRY_PIE = blockItem("starlight_berry_pie", () -> ModBlocks.STARLIGHT_BERRY_PIE.get());
    public static final DeferredItem<Item> STARLIGHT_BERRY_PIE_SLICE = ITEMS.registerSimpleItem("starlight_berry_pie_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast()
                    .effect(() -> new MobEffectInstance(MobEffects.GLOWING, FoodValues.BRIEF_DURATION), 1.0F).build()));
    /** 은하 케이크: 별빛 크림 셋, 공허 설탕 둘, 달걀, 별빛 밀가루 셋. 파이처럼 네 조각, 한 조각은 재생 10초. */
    public static final DeferredItem<BlockItem> GALAXY_CAKE = blockItem("galaxy_cake", () -> ModBlocks.GALAXY_CAKE.get());
    public static final DeferredItem<Item> GALAXY_CAKE_SLICE = ITEMS.registerSimpleItem("galaxy_cake_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast()
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200), 1.0F).build()));
    /** 드래곤베리 타르트: FD 파이 껍질에 드래곤베리 둘과 공허 설탕. 흡수 1분. */
    public static final DeferredItem<Item> DRAGON_BERRY_TART = ITEMS.registerSimpleItem("dragon_berry_tart",
            new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON)
                    .food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, FoodValues.SHORT_DURATION), 1.0F).build()));
    /** 별빛 아이스크림: 그릇에 별빛 크림, 별빛딸기, 얼음. FD 편안함 1분. */
    public static final DeferredItem<ConsumableItem> STARLIGHT_ICE_CREAM = ITEMS.register("starlight_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 공허 아이스크림: 그릇에 별빛 크림, 공허베리, 얼음. 야간 투시 1분. */
    public static final DeferredItem<ConsumableItem> VOID_ICE_CREAM = ITEMS.register("void_ice_cream",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 코러스 젤리: 코러스 시럽, 튀긴 코러스 열매, 공허 설탕으로 둘. 먹으면 코러스 열매의 절반 범위 안으로 순간이동한다. */
    public static final DeferredItem<ChorusJellyItem> CHORUS_JELLY = ITEMS.register("chorus_jelly",
            () -> new ChorusJellyItem(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast().alwaysEdible().build())));
    /**
     * 엔드 특선 정식: FD 조리 냄비에 엔드 작물 여섯 (공허쌀, 공허감자, 달빛당근, 엔더고추, 중력호박 조각, 공허버섯).
     * 가장 든든하고(16, 0.9) 엔드 요리 효과를 모아 3분 간다: 느린 낙하, 야간 투시, 신속, FD 영양 공급.
     */
    public static final DeferredItem<ConsumableItem> END_SPECIAL_MEAL = ITEMS.register("end_special_meal",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(16).saturationModifier(0.9F)
                            .effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, FoodValues.MEDIUM_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, FoodValues.MEDIUM_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, FoodValues.MEDIUM_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 코러스 토마토 파스타: FD 조리 냄비에 생면, 코러스 토마토 둘, 엔더 향신료. 점프 강화 1분. */
    public static final DeferredItem<ConsumableItem> CHORUS_TOMATO_PASTA = dimensionMeal("chorus_tomato_pasta", MobEffects.JUMP);
    /**
     * 은하버섯 리조또: FD 조리 냄비에 공허쌀, 은하버섯 둘, 수정 소금, 우유. 드문 버섯이 든 만큼 든든하고(14, 0.9)
     * 행운이 3분 간다.
     */
    public static final DeferredItem<ConsumableItem> GALAXY_MUSHROOM_RISOTTO = ITEMS.register("galaxy_mushroom_risotto",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.9F)
                            .effect(() -> new MobEffectInstance(MobEffects.LUCK, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()).rarity(net.minecraft.world.item.Rarity.UNCOMMON), true));
    /** 수정연근 절임: 수정연근 둘을 공허 식초와 수정 소금에 바로 절인다. 뒤틀린 오이 절임처럼 빨리 먹고, 저항 30초. */
    public static final DeferredItem<Item> CRYSTAL_LOTUS_PICKLE = ITEMS.registerSimpleItem("crystal_lotus_pickle",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5F).fast()
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, FoodValues.BRIEF_DURATION), 1.0F).build()));
    /** 불꽃옥수수: 옥수수처럼 알갱이를 심는다. 날로는 못 먹는다. */
    public static final DeferredItem<Item> BLAZE_CORN = ITEMS.registerSimpleItem("blaze_corn");
    public static final DeferredItem<ItemNameBlockItem> BLAZE_CORN_KERNELS = seed("blaze_corn_kernels", () -> ModBlocks.BLAZE_CORN_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BLAZE_CORN = blockItem("wild_blaze_corn", () -> ModBlocks.WILD_BLAZE_CORN.get());
    /** 불꽃옥수수 팝콘 (네더 특산 요리): 튀김기에 알갱이 둘. 팝콘보다 조금 든든하고 똑같이 빨리 먹는다. */
    public static final DeferredItem<Item> BLAZE_POPCORN = ITEMS.registerSimpleItem("blaze_popcorn",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).fast().build()));
    /** 지옥대추: 그대로 심는 덤불 열매. 날로 조금 배부르다. */
    public static final DeferredItem<ItemNameBlockItem> INFERNAL_DATE = ITEMS.register("infernal_date",
            () -> new ItemNameBlockItem(ModBlocks.INFERNAL_DATE_CROP.get(),
                    new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build())));
    public static final DeferredItem<BlockItem> WILD_INFERNAL_DATE = blockItem("wild_infernal_date", () -> ModBlocks.WILD_INFERNAL_DATE.get());
    /** 말린 지옥대추 (설계 문서 6.3 건과일): 건조대에 말린다. 건포도처럼 빨리 먹고 더 든든하다. */
    public static final DeferredItem<Item> DRIED_INFERNAL_DATE = ITEMS.registerSimpleItem("dried_infernal_date",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.7F).fast().build()));
    /** 잿빛 버섯: 그대로 심는 현무암 삼각주의 버섯. 날로는 못 먹고 구워 먹는다. */
    public static final DeferredItem<ItemNameBlockItem> ASH_MUSHROOM = ITEMS.register("ash_mushroom",
            () -> new ItemNameBlockItem(ModBlocks.ASH_MUSHROOM_CROP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WILD_ASH_MUSHROOM = blockItem("wild_ash_mushroom", () -> ModBlocks.WILD_ASH_MUSHROOM.get());
    /** 구운 잿빛 버섯: 화로·훈연기·모닥불에 굽는다. 구운 감자와 같은 수치. */
    public static final DeferredItem<Item> ROASTED_ASH_MUSHROOM = ITEMS.registerSimpleItem("roasted_ash_mushroom",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** 지옥호박: 놓는 블록. 칼로 썰면 조각 넷, 씨앗은 호박 하나에 넷. */
    public static final DeferredItem<BlockItem> INFERNAL_PUMPKIN = blockItem("infernal_pumpkin", () -> ModBlocks.INFERNAL_PUMPKIN.get());
    public static final DeferredItem<Item> INFERNAL_PUMPKIN_SLICE = ITEMS.registerSimpleItem("infernal_pumpkin_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build()));
    public static final DeferredItem<ItemNameBlockItem> INFERNAL_PUMPKIN_SEEDS = seed("infernal_pumpkin_seeds", () -> ModBlocks.INFERNAL_PUMPKIN_STEM.get());
    /** 지옥호박 수프 (네더 특산 요리): FD 호박 수프처럼 든든하고 FD 편안함이 3분 간다. */
    public static final DeferredItem<ConsumableItem> INFERNAL_PUMPKIN_SOUP = ITEMS.register("infernal_pumpkin_soup",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 용암멜론: 놓는 블록. 깨면 조각 3~7 (수박과 같다). 조각은 수박 조각과 같은 수치, 씨앗은 조각 하나에 하나. */
    public static final DeferredItem<BlockItem> LAVA_MELON = blockItem("lava_melon", () -> ModBlocks.LAVA_MELON.get());
    public static final DeferredItem<Item> LAVA_MELON_SLICE = ITEMS.registerSimpleItem("lava_melon_slice",
            new Item.Properties().food(Foods.MELON_SLICE));
    public static final DeferredItem<ItemNameBlockItem> LAVA_MELON_SEEDS = seed("lava_melon_seeds", () -> ModBlocks.LAVA_MELON_STEM.get());
    /** 용암멜론 주스 (네더 특산 요리): 압착기에 조각 둘. 주스 값에 화염 저항 20초. */
    public static final DeferredItem<DrinkableItem> LAVA_MELON_JUICE = ITEMS.register("lava_melon_juice",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible()
                            .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400), 1.0F).build())));
    /** 영혼당근: 당근처럼 그대로 심고 날로 먹는다 (바닐라 당근과 같은 수치). */
    public static final DeferredItem<ItemNameBlockItem> SOUL_CARROT = ITEMS.register("soul_carrot",
            () -> new ItemNameBlockItem(ModBlocks.SOUL_CARROT_CROP.get(), new Item.Properties().food(Foods.CARROT)));
    public static final DeferredItem<BlockItem> WILD_SOUL_CARROT = blockItem("wild_soul_carrot", () -> ModBlocks.WILD_SOUL_CARROT.get());
    /** 영혼베리: 달콤한 열매처럼 그대로 심고 날로 먹는다 (바닐라 달콤한 열매와 같은 수치). 덤불은 은은하게 빛난다. */
    public static final DeferredItem<ItemNameBlockItem> SOUL_BERRY = ITEMS.register("soul_berry",
            () -> new ItemNameBlockItem(ModBlocks.SOUL_BERRY_CROP.get(), new Item.Properties().food(Foods.SWEET_BERRIES)));
    public static final DeferredItem<BlockItem> WILD_SOUL_BERRY = blockItem("wild_soul_berry", () -> ModBlocks.WILD_SOUL_BERRY.get());
    /** 유령버섯: 그대로 심는 영혼 계열 버섯. 날로는 못 먹고 스튜에 쓴다. */
    public static final DeferredItem<ItemNameBlockItem> GHOST_MUSHROOM = ITEMS.register("ghost_mushroom",
            () -> new ItemNameBlockItem(ModBlocks.GHOST_MUSHROOM_CROP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WILD_GHOST_MUSHROOM = blockItem("wild_ghost_mushroom", () -> ModBlocks.WILD_GHOST_MUSHROOM.get());
    /** 영혼 설탕: 영혼베리를 절구에 빻은 것. 영혼베리 파이에 설탕 대신 쓴다. */
    public static final DeferredItem<Item> SOUL_SUGAR = ITEMS.registerSimpleItem("soul_sugar");
    /** 영혼버섯 스튜 (네더 특산 요리): FD 조리 냄비에 유령버섯 둘, 영혼당근, 그릇. 12, 0.8에 야간 투시 1분. */
    public static final DeferredItem<ConsumableItem> SOUL_MUSHROOM_STEW = dimensionMeal("soul_mushroom_stew", MobEffects.NIGHT_VISION);
    /** 영혼베리 파이: 체리 파이와 같은 틀. 한 조각은 FD 파이 조각 값에 야간 투시 30초. */
    public static final DeferredItem<BlockItem> SOUL_BERRY_PIE = blockItem("soul_berry_pie", () -> ModBlocks.SOUL_BERRY_PIE.get());
    public static final DeferredItem<Item> SOUL_BERRY_PIE_SLICE = ITEMS.registerSimpleItem("soul_berry_pie_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast()
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(MobEffects.NIGHT_VISION, 600), 1.0F).build()));
    /** 진홍사과 파이: 체리 파이와 같은 틀. 한 조각은 FD 파이 조각 값에 FD 영양 공급 30초 (설계 문서 6.5 포만감). */
    public static final DeferredItem<BlockItem> CRIMSON_APPLE_PIE = blockItem("crimson_apple_pie", () -> ModBlocks.CRIMSON_APPLE_PIE.get());
    public static final DeferredItem<Item> CRIMSON_APPLE_PIE_SLICE = ITEMS.registerSimpleItem("crimson_apple_pie_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast()
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(ModEffects.NOURISHMENT, 600), 1.0F).build()));
    /** 진홍사과: 진홍빛 숲 덤불의 열매. 사과처럼 날로 먹는다. */
    public static final DeferredItem<Item> CRIMSON_APPLE = ITEMS.registerSimpleItem("crimson_apple",
            new Item.Properties().food(Foods.APPLE));
    public static final DeferredItem<ItemNameBlockItem> CRIMSON_APPLE_SEEDS = seed("crimson_apple_seeds", () -> ModBlocks.CRIMSON_APPLE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_CRIMSON_APPLE = blockItem("wild_crimson_apple", () -> ModBlocks.WILD_CRIMSON_APPLE.get());
    /** 핏빛 양파: FD 양파처럼 그대로 심는다. */
    public static final DeferredItem<ItemNameBlockItem> BLOOD_ONION = ITEMS.register("blood_onion",
            () -> new ItemNameBlockItem(ModBlocks.BLOOD_ONION_CROP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WILD_BLOOD_ONION = blockItem("wild_blood_onion", () -> ModBlocks.WILD_BLOOD_ONION.get());
    /** 뒤틀린 오이: 오이처럼 시원하게 조금 배부르다. */
    public static final DeferredItem<Item> WARPED_CUCUMBER = ITEMS.registerSimpleItem("warped_cucumber",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
    public static final DeferredItem<ItemNameBlockItem> WARPED_CUCUMBER_SEEDS = seed("warped_cucumber_seeds", () -> ModBlocks.WARPED_CUCUMBER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_WARPED_CUCUMBER = blockItem("wild_warped_cucumber", () -> ModBlocks.WILD_WARPED_CUCUMBER.get());
    /** 뒤틀린 양배추: FD 양배추와 같은 수치. */
    public static final DeferredItem<Item> WARPED_CABBAGE = ITEMS.registerSimpleItem("warped_cabbage",
            new Item.Properties().food(FoodValues.CABBAGE));
    public static final DeferredItem<ItemNameBlockItem> WARPED_CABBAGE_SEEDS = seed("warped_cabbage_seeds", () -> ModBlocks.WARPED_CABBAGE_CROP.get());
    public static final DeferredItem<BlockItem> WILD_WARPED_CABBAGE = blockItem("wild_warped_cabbage", () -> ModBlocks.WILD_WARPED_CABBAGE.get());
    /** 청염고추: 뒤틀린 숲의 푸른 불꽃 고추. 날로는 못 먹고 요리에 쓴다. */
    public static final DeferredItem<Item> BLUE_FLAME_PEPPER = ITEMS.registerSimpleItem("blue_flame_pepper");
    public static final DeferredItem<ItemNameBlockItem> BLUE_FLAME_PEPPER_SEEDS = seed("blue_flame_pepper_seeds", () -> ModBlocks.BLUE_FLAME_PEPPER_CROP.get());
    public static final DeferredItem<BlockItem> WILD_BLUE_FLAME_PEPPER = blockItem("wild_blue_flame_pepper", () -> ModBlocks.WILD_BLUE_FLAME_PEPPER.get());
    /** 청염고추를 절구에 빻은 가루. */
    public static final DeferredItem<Item> BLUE_FLAME_CHILI_POWDER = ITEMS.registerSimpleItem("blue_flame_chili_powder");
    /** 청염고추 볶음면 (네더 특산 요리): FD 조리 냄비에 생면, 청염고추, 뒤틀린 양배추, 핏빛 양파. 12, 0.8에 신속 1분. */
    public static final DeferredItem<ConsumableItem> BLUE_FLAME_PEPPER_NOODLES = dimensionMeal("blue_flame_pepper_noodles", MobEffects.MOVEMENT_SPEED);
    /** 뒤틀린 채소 샐러드: 그릇에 뒤틀린 양배추, 뒤틀린 오이, 진홍사과. FD 혼합 샐러드처럼 허기를 채운다 (6, 0.6). */
    public static final DeferredItem<ConsumableItem> WARPED_SALAD = ITEMS.register("warped_salad",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()), true));
    /**
     * 지옥의 매운 스튜 (네더 특산 요리): FD 조리 냄비에 화염고추, 마그마 토마토, 잿빛 감자, 황금뿌리. 네더 작물 넷을 모은 만큼
     * 화염 저항이 3분 간다.
     */
    public static final DeferredItem<ConsumableItem> INFERNAL_SPICY_STEW = dimensionMeal("infernal_spicy_stew",
            MobEffects.FIRE_RESISTANCE, ModItems.DIMENSION_MEAL_EFFECT_TICKS * 3);

    // 조리 도구
    public static final DeferredItem<BlockItem> MILLSTONE = blockItem("millstone", () -> ModBlocks.MILLSTONE.get());
    public static final DeferredItem<BlockItem> BAKING_OVEN = blockItem("baking_oven", () -> ModBlocks.BAKING_OVEN.get());
    public static final DeferredItem<BlockItem> STEAMER = blockItem("steamer", () -> ModBlocks.STEAMER.get());
    public static final DeferredItem<BlockItem> DRYING_RACK = blockItem("drying_rack", () -> ModBlocks.DRYING_RACK.get());
    public static final DeferredItem<BlockItem> MORTAR = blockItem("mortar", () -> ModBlocks.MORTAR.get());
    public static final DeferredItem<BlockItem> FOOD_PRESS = blockItem("food_press", () -> ModBlocks.FOOD_PRESS.get());
    public static final DeferredItem<BlockItem> DEEP_FRYER = blockItem("deep_fryer", () -> ModBlocks.DEEP_FRYER.get());
    public static final DeferredItem<BlockItem> KNEADING_BOARD = blockItem("kneading_board", () -> ModBlocks.KNEADING_BOARD.get());
    public static final DeferredItem<BlockItem> GRAPE_TRELLIS = blockItem("grape_trellis", () -> ModBlocks.GRAPE_TRELLIS.get());
    public static final DeferredItem<BlockItem> IRON_TRELLIS = blockItem("iron_trellis", () -> ModBlocks.IRON_TRELLIS.get());
    public static final DeferredItem<BlockItem> FERMENTATION_VAT = blockItem("fermentation_vat", () -> ModBlocks.FERMENTATION_VAT.get());
    public static final DeferredItem<BlockItem> OAK_AGING_BARREL = blockItem("oak_aging_barrel", () -> ModBlocks.OAK_AGING_BARREL.get());
    public static final DeferredItem<BlockItem> BIRCH_AGING_BARREL = blockItem("birch_aging_barrel", () -> ModBlocks.BIRCH_AGING_BARREL.get());
    public static final DeferredItem<BlockItem> DARK_OAK_AGING_BARREL = blockItem("dark_oak_aging_barrel", () -> ModBlocks.DARK_OAK_AGING_BARREL.get());
    public static final DeferredItem<BlockItem> CRIMSON_AGING_BARREL = blockItem("crimson_aging_barrel", () -> ModBlocks.CRIMSON_AGING_BARREL.get());
    public static final DeferredItem<BlockItem> WARPED_AGING_BARREL = blockItem("warped_aging_barrel", () -> ModBlocks.WARPED_AGING_BARREL.get());
    public static final DeferredItem<BlockItem> CRYSTAL_AGING_BARREL = blockItem("crystal_aging_barrel", () -> ModBlocks.CRYSTAL_AGING_BARREL.get());
    public static final DeferredItem<BlockItem> YEAST_CULTIVATOR = blockItem("yeast_cultivator", () -> ModBlocks.YEAST_CULTIVATOR.get());
    public static final DeferredItem<BlockItem> BOTTLING_STATION = blockItem("bottling_station", () -> ModBlocks.BOTTLING_STATION.get());
    /** 포도 바구니: 담긴 포도는 한 개만 쌓인다 (내용물이 아이템마다 달라서). */
    public static final DeferredItem<BlockItem> GRAPE_BASKET = ITEMS.register("grape_basket",
            () -> new BlockItem(ModBlocks.GRAPE_BASKET.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> WINE_COOLER = blockItem("wine_cooler", () -> ModBlocks.WINE_COOLER.get());
    public static final DeferredItem<BlockItem> WINE_RACK = blockItem("wine_rack", () -> ModBlocks.WINE_RACK.get());

    private ModItems() {
    }

    /** 작물 블록을 심는 씨앗. 이름은 블록이 아닌 아이템 이름을 쓴다. */
    private static DeferredItem<ItemNameBlockItem> seed(String name, Supplier<? extends Block> crop) {
        return ITEMS.register(name, () -> new ItemNameBlockItem(crop.get(), new Item.Properties()));
    }

    /** 과일 둘을 짠 주스: 사과 하나보다 조금 더 배부르다. */
    /**
     * 품종 색 표: (포도, 색) 쌍을 차례로 받는다. Map.of는 열 쌍까지라 품종이 늘어도 쓸 수 있게 따로 둔다.
     */
    private static Map<Supplier<? extends Item>, Integer> varietyColors(Object... grapeColorPairs) {
        Map<Supplier<? extends Item>, Integer> colors = new java.util.LinkedHashMap<>();
        for (int i = 0; i < grapeColorPairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            Supplier<? extends Item> grape = (Supplier<? extends Item>) grapeColorPairs[i];
            colors.put(grape, (Integer) grapeColorPairs[i + 1]);
        }
        return Map.copyOf(colors);
    }

    private static DeferredItem<SickleItem> sickle(String name, Tier tier, Item.Properties properties) {
        return ITEMS.register(name, () -> new SickleItem(tier, properties));
    }

    /** 차원 특산 요리 효과가 가는 시간 (1분). */
    public static final int DIMENSION_MEAL_EFFECT_TICKS = 1200;

    /** 차원 특산 요리: FD 그릇 요리(그릇이 남고 16개씩 쌓인다)에 그 차원에서 쓸 효과 하나. 툴팁에 효과가 보인다. */
    private static DeferredItem<ConsumableItem> dimensionMeal(String name, Holder<MobEffect> effect) {
        return dimensionMeal(name, effect, DIMENSION_MEAL_EFFECT_TICKS);
    }

    /** 효과 시간이 다른 차원 특산 요리 (재료를 더 많이 드는 요리). */
    private static DeferredItem<ConsumableItem> dimensionMeal(String name, Holder<MobEffect> effect, int ticks) {
        return ITEMS.register(name, () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                        .effect(() -> new MobEffectInstance(effect, ticks), 1.0F).build()), true));
    }

    private static DeferredItem<DrinkableItem> juice(String name) {
        return ITEMS.register(name, () -> new DrinkableItem(juiceProperties()));
    }

    private static Item.Properties juiceProperties() {
        return new Item.Properties()
                .craftRemainder(Items.GLASS_BOTTLE)
                .stacksTo(16)
                .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.4F).alwaysEdible().build());
    }

    /**
     * 포도주 소고기찜 연회 블록 (FD 조리 냄비에 날소고기 둘, 양파, 마늘, 갈색 버섯, 와인 한 잔, 그릇에 담아).
     * FD 연회 블록처럼 하나씩만 든다.
     */
    public static final DeferredItem<BlockItem> WINE_BRAISED_BEEF_BLOCK = ITEMS.register("wine_braised_beef_block",
            () -> new BlockItem(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get(), new Item.Properties().stacksTo(1)));
    /** 포도주 소고기찜 한 그릇: FD 연회 1인분(통닭 구이 한 접시)과 같은 14, 0.75에 영양 5분. 다 먹으면 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> WINE_BRAISED_BEEF = ITEMS.register("wine_braised_beef",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));

    /** 치즈 플래터 연회 블록 (제작대: 치즈 조각 둘, 포도, 빵 둘, 훈제 소고기, 나무 반 블록). FD 연회 블록처럼 하나씩만 든다. */
    public static final DeferredItem<BlockItem> CHEESE_PLATTER_BLOCK = ITEMS.register("cheese_platter_block",
            () -> new BlockItem(ModBlocks.CHEESE_PLATTER_BLOCK.get(), new Item.Properties().stacksTo(1)));
    /** 치즈 플래터 한 몫: 그릇 없이 손으로 집는다. 12, 0.75에 편안함 5분 (소고기찜은 영양, 플래터는 편안함). */
    public static final DeferredItem<ConsumableItem> CHEESE_PLATTER = ITEMS.register("cheese_platter",
            () -> new ConsumableItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.75F)
                    .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.LONG_DURATION), 1.0F)
                    .build()), true));

    /** 해산물 모둠 연회 블록 (FD 조리 냄비에 대구, 연어, 말린 다시마, 레몬, 버터, 마늘, 그릇에 담아). 하나씩만 든다. */
    public static final DeferredItem<BlockItem> SEAFOOD_PLATTER_BLOCK = ITEMS.register("seafood_platter_block",
            () -> new BlockItem(ModBlocks.SEAFOOD_PLATTER_BLOCK.get(), new Item.Properties().stacksTo(1)));
    /** 해산물 모둠 한 그릇: 12, 0.8에 영양 5분과 수중 호흡 1분. 다 먹으면 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> SEAFOOD_PLATTER = ITEMS.register("seafood_platter",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, 1200), 1.0F)
                            .build()), true));

    /** 손질한 통돼지: 제작대에서 속을 채워 화덕에 통째로 굽는다. 하나씩만 든다. */
    public static final DeferredItem<Item> RAW_ROAST_PIG = ITEMS.registerSimpleItem("raw_roast_pig", new Item.Properties().stacksTo(1));
    /** 통돼지구이 연회 블록. 하나씩만 든다. */
    public static final DeferredItem<BlockItem> ROAST_PIG_BLOCK = ITEMS.register("roast_pig_block",
            () -> new BlockItem(ModBlocks.ROAST_PIG_BLOCK.get(), new Item.Properties().stacksTo(1)));
    /** 통돼지구이 한 접시: 16, 0.8에 영양 5분. 다 먹으면 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> ROAST_PIG = ITEMS.register("roast_pig",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(16).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));

    public static final DeferredItem<BlockItem> FERTILIZER_SPREADER = blockItem("fertilizer_spreader",
            () -> ModBlocks.FERTILIZER_SPREADER.get());
    public static final DeferredItem<BlockItem> IRRIGATION_CHANNEL = blockItem("irrigation_channel", () -> ModBlocks.IRRIGATION_CHANNEL.get());
    public static final DeferredItem<BlockItem> COMPOST_BIN = blockItem("compost_bin", () -> ModBlocks.COMPOST_BIN.get());
    public static final DeferredItem<BlockItem> SEASONING_SHELF = blockItem("seasoning_shelf", () -> ModBlocks.SEASONING_SHELF.get());
    public static final DeferredItem<BlockItem> SERVING_PLATE = blockItem("serving_plate", () -> ModBlocks.SERVING_PLATE.get());
    public static final DeferredItem<BlockItem> SPRINKLER = blockItem("sprinkler", () -> ModBlocks.SPRINKLER.get());
    public static final DeferredItem<BlockItem> SCARECROW = blockItem("scarecrow", () -> ModBlocks.SCARECROW.get());
    /** 종자 주머니 ({@link SeedPouchItem}): 씨앗 한 가지를 256개까지 담고 3×3으로 심는다. */
    public static final DeferredItem<SeedPouchItem> SEED_POUCH = ITEMS.register("seed_pouch",
            () -> new SeedPouchItem(new Item.Properties().stacksTo(1)));
    /** 비료 주머니 ({@link FertilizerPouchItem}): 비료 한 가지를 256개까지 담고 3×3으로 뿌린다. */
    public static final DeferredItem<FertilizerPouchItem> FERTILIZER_POUCH = ITEMS.register("fertilizer_pouch",
            () -> new FertilizerPouchItem(new Item.Properties().stacksTo(1)));
    /** 농산물 바구니 ({@link ProduceBasketItem}): 수확물 아홉 묶음. 보조 손에 들면 줍는 수확물이 담긴다. */
    public static final DeferredItem<ProduceBasketItem> PRODUCE_BASKET = ITEMS.register("produce_basket",
            () -> new ProduceBasketItem(ModBlocks.PRODUCE_BASKET.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> SAPLING_POT = blockItem("sapling_pot", () -> ModBlocks.SAPLING_POT.get());
    public static final DeferredItem<BlockItem> LARGE_POT = blockItem("large_pot", () -> ModBlocks.LARGE_POT.get());
    /** 농산물 상자와 곡물 자루 (설계 문서 9장): 농산물 아홉 개를 블록 하나로. */
    public static final DeferredItem<BlockItem> GARLIC_CRATE = blockItem("garlic_crate", () -> ModBlocks.GARLIC_CRATE.get());
    public static final DeferredItem<BlockItem> CHILI_PEPPER_CRATE = blockItem("chili_pepper_crate", () -> ModBlocks.CHILI_PEPPER_CRATE.get());
    public static final DeferredItem<BlockItem> CORN_CRATE = blockItem("corn_crate", () -> ModBlocks.CORN_CRATE.get());
    public static final DeferredItem<BlockItem> STRAWBERRY_CRATE = blockItem("strawberry_crate", () -> ModBlocks.STRAWBERRY_CRATE.get());
    public static final DeferredItem<BlockItem> ORANGE_CRATE = blockItem("orange_crate", () -> ModBlocks.ORANGE_CRATE.get());
    public static final DeferredItem<BlockItem> OLIVE_CRATE = blockItem("olive_crate", () -> ModBlocks.OLIVE_CRATE.get());
    public static final DeferredItem<BlockItem> FLAME_PEPPER_CRATE = blockItem("flame_pepper_crate", () -> ModBlocks.FLAME_PEPPER_CRATE.get());
    public static final DeferredItem<BlockItem> VOID_POTATO_CRATE = blockItem("void_potato_crate", () -> ModBlocks.VOID_POTATO_CRATE.get());
    public static final DeferredItem<BlockItem> BARLEY_BAG = blockItem("barley_bag", () -> ModBlocks.BARLEY_BAG.get());
    public static final DeferredItem<BlockItem> LEMON_CRATE = blockItem("lemon_crate", () -> ModBlocks.LEMON_CRATE.get());
    public static final DeferredItem<BlockItem> PEACH_CRATE = blockItem("peach_crate", () -> ModBlocks.PEACH_CRATE.get());
    public static final DeferredItem<BlockItem> PEAR_CRATE = blockItem("pear_crate", () -> ModBlocks.PEAR_CRATE.get());
    public static final DeferredItem<BlockItem> CHERRY_CRATE = blockItem("cherry_crate", () -> ModBlocks.CHERRY_CRATE.get());
    public static final DeferredItem<BlockItem> LIME_CRATE = blockItem("lime_crate", () -> ModBlocks.LIME_CRATE.get());
    public static final DeferredItem<BlockItem> PLUM_CRATE = blockItem("plum_crate", () -> ModBlocks.PLUM_CRATE.get());
    public static final DeferredItem<BlockItem> PERSIMMON_CRATE = blockItem("persimmon_crate", () -> ModBlocks.PERSIMMON_CRATE.get());
    public static final DeferredItem<BlockItem> POMEGRANATE_CRATE = blockItem("pomegranate_crate", () -> ModBlocks.POMEGRANATE_CRATE.get());
    public static final DeferredItem<BlockItem> MANGO_CRATE = blockItem("mango_crate", () -> ModBlocks.MANGO_CRATE.get());
    public static final DeferredItem<BlockItem> ALMOND_CRATE = blockItem("almond_crate", () -> ModBlocks.ALMOND_CRATE.get());
    public static final DeferredItem<BlockItem> WALNUT_CRATE = blockItem("walnut_crate", () -> ModBlocks.WALNUT_CRATE.get());
    public static final DeferredItem<BlockItem> CHESTNUT_CRATE = blockItem("chestnut_crate", () -> ModBlocks.CHESTNUT_CRATE.get());
    public static final DeferredItem<BlockItem> BANANA_CRATE = blockItem("banana_crate", () -> ModBlocks.BANANA_CRATE.get());
    public static final DeferredItem<BlockItem> COCONUT_CRATE = blockItem("coconut_crate", () -> ModBlocks.COCONUT_CRATE.get());
    public static final DeferredItem<BlockItem> GREEN_PLUM_CRATE = blockItem("green_plum_crate", () -> ModBlocks.GREEN_PLUM_CRATE.get());
    public static final DeferredItem<BlockItem> CINNAMON_CRATE = blockItem("cinnamon_crate", () -> ModBlocks.CINNAMON_CRATE.get());
    public static final DeferredItem<BlockItem> VANILLA_BEAN_CRATE = blockItem("vanilla_bean_crate", () -> ModBlocks.VANILLA_BEAN_CRATE.get());
    public static final DeferredItem<BlockItem> KIWI_CRATE = blockItem("kiwi_crate", () -> ModBlocks.KIWI_CRATE.get());
    public static final DeferredItem<BlockItem> BAMBOO_SHOOT_CRATE = blockItem("bamboo_shoot_crate", () -> ModBlocks.BAMBOO_SHOOT_CRATE.get());
    public static final DeferredItem<BlockItem> SUNFLOWER_SEEDS_BAG = blockItem("sunflower_seeds_bag", () -> ModBlocks.SUNFLOWER_SEEDS_BAG.get());
    public static final DeferredItem<BlockItem> NAPA_CABBAGE_CRATE = blockItem("napa_cabbage_crate", () -> ModBlocks.NAPA_CABBAGE_CRATE.get());
    public static final DeferredItem<BlockItem> RADISH_CRATE = blockItem("radish_crate", () -> ModBlocks.RADISH_CRATE.get());
    public static final DeferredItem<BlockItem> GREEN_ONION_CRATE = blockItem("green_onion_crate", () -> ModBlocks.GREEN_ONION_CRATE.get());
    public static final DeferredItem<BlockItem> GINGER_CRATE = blockItem("ginger_crate", () -> ModBlocks.GINGER_CRATE.get());
    public static final DeferredItem<BlockItem> CUCUMBER_CRATE = blockItem("cucumber_crate", () -> ModBlocks.CUCUMBER_CRATE.get());
    public static final DeferredItem<BlockItem> HOPS_CRATE = blockItem("hops_crate", () -> ModBlocks.HOPS_CRATE.get());
    public static final DeferredItem<BlockItem> TEA_LEAVES_CRATE = blockItem("tea_leaves_crate", () -> ModBlocks.TEA_LEAVES_CRATE.get());
    public static final DeferredItem<BlockItem> COFFEE_CHERRIES_CRATE = blockItem("coffee_cherries_crate", () -> ModBlocks.COFFEE_CHERRIES_CRATE.get());
    public static final DeferredItem<BlockItem> SWEET_POTATO_CRATE = blockItem("sweet_potato_crate", () -> ModBlocks.SWEET_POTATO_CRATE.get());
    public static final DeferredItem<BlockItem> EGGPLANT_CRATE = blockItem("eggplant_crate", () -> ModBlocks.EGGPLANT_CRATE.get());
    public static final DeferredItem<BlockItem> PEANUT_CRATE = blockItem("peanut_crate", () -> ModBlocks.PEANUT_CRATE.get());
    public static final DeferredItem<BlockItem> SESAME_BAG = blockItem("sesame_bag", () -> ModBlocks.SESAME_BAG.get());
    public static final DeferredItem<BlockItem> BLUEBERRY_CRATE = blockItem("blueberry_crate", () -> ModBlocks.BLUEBERRY_CRATE.get());
    public static final DeferredItem<BlockItem> PEPPERCORN_BAG = blockItem("peppercorn_bag", () -> ModBlocks.PEPPERCORN_BAG.get());
    public static final DeferredItem<BlockItem> MUSTARD_SEED_BAG = blockItem("mustard_seed_bag", () -> ModBlocks.MUSTARD_SEED_BAG.get());
    public static final DeferredItem<BlockItem> BASIL_CRATE = blockItem("basil_crate", () -> ModBlocks.BASIL_CRATE.get());
    public static final DeferredItem<BlockItem> MINT_CRATE = blockItem("mint_crate", () -> ModBlocks.MINT_CRATE.get());
    public static final DeferredItem<BlockItem> CILANTRO_CRATE = blockItem("cilantro_crate", () -> ModBlocks.CILANTRO_CRATE.get());
    public static final DeferredItem<BlockItem> SPINACH_CRATE = blockItem("spinach_crate", () -> ModBlocks.SPINACH_CRATE.get());
    public static final DeferredItem<BlockItem> ZUCCHINI_CRATE = blockItem("zucchini_crate", () -> ModBlocks.ZUCCHINI_CRATE.get());
    public static final DeferredItem<BlockItem> RED_BEAN_BAG = blockItem("red_bean_bag", () -> ModBlocks.RED_BEAN_BAG.get());
    public static final DeferredItem<BlockItem> PEAS_CRATE = blockItem("peas_crate", () -> ModBlocks.PEAS_CRATE.get());
    public static final DeferredItem<BlockItem> LETTUCE_CRATE = blockItem("lettuce_crate", () -> ModBlocks.LETTUCE_CRATE.get());
    public static final DeferredItem<BlockItem> BELL_PEPPER_CRATE = blockItem("bell_pepper_crate", () -> ModBlocks.BELL_PEPPER_CRATE.get());
    public static final DeferredItem<BlockItem> BROCCOLI_CRATE = blockItem("broccoli_crate", () -> ModBlocks.BROCCOLI_CRATE.get());
    public static final DeferredItem<BlockItem> OATS_BAG = blockItem("oats_bag", () -> ModBlocks.OATS_BAG.get());
    public static final DeferredItem<BlockItem> PINEAPPLE_CRATE = blockItem("pineapple_crate", () -> ModBlocks.PINEAPPLE_CRATE.get());
    public static final DeferredItem<BlockItem> RASPBERRY_CRATE = blockItem("raspberry_crate", () -> ModBlocks.RASPBERRY_CRATE.get());
    public static final DeferredItem<BlockItem> TURNIP_CRATE = blockItem("turnip_crate", () -> ModBlocks.TURNIP_CRATE.get());
    public static final DeferredItem<BlockItem> CAULIFLOWER_CRATE = blockItem("cauliflower_crate", () -> ModBlocks.CAULIFLOWER_CRATE.get());
    public static final DeferredItem<BlockItem> ASPARAGUS_CRATE = blockItem("asparagus_crate", () -> ModBlocks.ASPARAGUS_CRATE.get());
    public static final DeferredItem<BlockItem> CELERY_CRATE = blockItem("celery_crate", () -> ModBlocks.CELERY_CRATE.get());
    public static final DeferredItem<BlockItem> RYE_BAG = blockItem("rye_bag", () -> ModBlocks.RYE_BAG.get());
    public static final DeferredItem<BlockItem> BLACKBERRY_CRATE = blockItem("blackberry_crate", () -> ModBlocks.BLACKBERRY_CRATE.get());
    public static final DeferredItem<BlockItem> ROSEMARY_CRATE = blockItem("rosemary_crate", () -> ModBlocks.ROSEMARY_CRATE.get());
    public static final DeferredItem<BlockItem> THYME_CRATE = blockItem("thyme_crate", () -> ModBlocks.THYME_CRATE.get());
    public static final DeferredItem<BlockItem> PARSLEY_CRATE = blockItem("parsley_crate", () -> ModBlocks.PARSLEY_CRATE.get());
    public static final DeferredItem<BlockItem> OREGANO_CRATE = blockItem("oregano_crate", () -> ModBlocks.OREGANO_CRATE.get());
    public static final DeferredItem<BlockItem> SAFFRON_CRATE = blockItem("saffron_crate", () -> ModBlocks.SAFFRON_CRATE.get());
    public static final DeferredItem<BlockItem> LAVENDER_CRATE = blockItem("lavender_crate", () -> ModBlocks.LAVENDER_CRATE.get());
    public static final DeferredItem<BlockItem> LOTUS_ROOT_CRATE = blockItem("lotus_root_crate", () -> ModBlocks.LOTUS_ROOT_CRATE.get());
    public static final DeferredItem<BlockItem> CRANBERRY_CRATE = blockItem("cranberry_crate", () -> ModBlocks.CRANBERRY_CRATE.get());
    public static final DeferredItem<BlockItem> MAGMA_TOMATO_CRATE = blockItem("magma_tomato_crate", () -> ModBlocks.MAGMA_TOMATO_CRATE.get());
    public static final DeferredItem<BlockItem> ASH_POTATO_CRATE = blockItem("ash_potato_crate", () -> ModBlocks.ASH_POTATO_CRATE.get());
    public static final DeferredItem<BlockItem> GOLDEN_ROOT_CRATE = blockItem("golden_root_crate", () -> ModBlocks.GOLDEN_ROOT_CRATE.get());
    public static final DeferredItem<BlockItem> CRIMSON_APPLE_CRATE = blockItem("crimson_apple_crate", () -> ModBlocks.CRIMSON_APPLE_CRATE.get());
    public static final DeferredItem<BlockItem> BLOOD_ONION_CRATE = blockItem("blood_onion_crate", () -> ModBlocks.BLOOD_ONION_CRATE.get());
    public static final DeferredItem<BlockItem> WARPED_CUCUMBER_CRATE = blockItem("warped_cucumber_crate", () -> ModBlocks.WARPED_CUCUMBER_CRATE.get());
    public static final DeferredItem<BlockItem> WARPED_CABBAGE_CRATE = blockItem("warped_cabbage_crate", () -> ModBlocks.WARPED_CABBAGE_CRATE.get());
    public static final DeferredItem<BlockItem> BLUE_FLAME_PEPPER_CRATE = blockItem("blue_flame_pepper_crate", () -> ModBlocks.BLUE_FLAME_PEPPER_CRATE.get());
    public static final DeferredItem<BlockItem> BLAZE_CORN_CRATE = blockItem("blaze_corn_crate", () -> ModBlocks.BLAZE_CORN_CRATE.get());
    public static final DeferredItem<BlockItem> INFERNAL_DATE_CRATE = blockItem("infernal_date_crate", () -> ModBlocks.INFERNAL_DATE_CRATE.get());
    public static final DeferredItem<BlockItem> DATE_CRATE = blockItem("date_crate", () -> ModBlocks.DATE_CRATE.get());
    public static final DeferredItem<BlockItem> DRAGON_FRUIT_CRATE = blockItem("dragon_fruit_crate", () -> ModBlocks.DRAGON_FRUIT_CRATE.get());
    public static final DeferredItem<BlockItem> FIG_CRATE = blockItem("fig_crate", () -> ModBlocks.FIG_CRATE.get());
    public static final DeferredItem<BlockItem> ALOE_CRATE = blockItem("aloe_crate", () -> ModBlocks.ALOE_CRATE.get());
    public static final DeferredItem<BlockItem> DATE_BUNCH = blockItem("date_bunch", () -> ModBlocks.DATE_BUNCH.get());
    public static final DeferredItem<BlockItem> DRIED_FIG_STRING = blockItem("dried_fig_string", () -> ModBlocks.DRIED_FIG_STRING.get());
    public static final DeferredItem<BlockItem> GARLIC_BRAID = blockItem("garlic_braid", () -> ModBlocks.GARLIC_BRAID.get());
    public static final DeferredItem<BlockItem> CHILI_PEPPER_STRING = blockItem("chili_pepper_string", () -> ModBlocks.CHILI_PEPPER_STRING.get());
    public static final DeferredItem<BlockItem> CORN_BUNCH = blockItem("corn_bunch", () -> ModBlocks.CORN_BUNCH.get());
    public static final DeferredItem<BlockItem> DRIED_HOPS_BUNCH = blockItem("dried_hops_bunch", () -> ModBlocks.DRIED_HOPS_BUNCH.get());
    public static final DeferredItem<BlockItem> FLAME_PEPPER_STRING = blockItem("flame_pepper_string", () -> ModBlocks.FLAME_PEPPER_STRING.get());
    public static final DeferredItem<BlockItem> BLUE_FLAME_PEPPER_STRING = blockItem("blue_flame_pepper_string", () -> ModBlocks.BLUE_FLAME_PEPPER_STRING.get());
    public static final DeferredItem<BlockItem> ASH_WHEAT_BUNCH = blockItem("ash_wheat_bunch", () -> ModBlocks.ASH_WHEAT_BUNCH.get());
    public static final DeferredItem<BlockItem> ENDER_PEPPER_STRING = blockItem("ender_pepper_string", () -> ModBlocks.ENDER_PEPPER_STRING.get());
    public static final DeferredItem<BlockItem> GALAXY_MUSHROOM_STRING = blockItem("galaxy_mushroom_string", () -> ModBlocks.GALAXY_MUSHROOM_STRING.get());
    public static final DeferredItem<BlockItem> STARLIGHT_WHEAT_BUNCH = blockItem("starlight_wheat_bunch", () -> ModBlocks.STARLIGHT_WHEAT_BUNCH.get());
    public static final DeferredItem<BlockItem> SOUL_CARROT_CRATE = blockItem("soul_carrot_crate", () -> ModBlocks.SOUL_CARROT_CRATE.get());
    public static final DeferredItem<BlockItem> SOUL_BERRY_CRATE = blockItem("soul_berry_crate", () -> ModBlocks.SOUL_BERRY_CRATE.get());
    public static final DeferredItem<BlockItem> CHORUS_TOMATO_CRATE = blockItem("chorus_tomato_crate", () -> ModBlocks.CHORUS_TOMATO_CRATE.get());
    public static final DeferredItem<BlockItem> MOONLIGHT_CARROT_CRATE = blockItem("moonlight_carrot_crate", () -> ModBlocks.MOONLIGHT_CARROT_CRATE.get());
    public static final DeferredItem<BlockItem> ENDER_PEPPER_CRATE = blockItem("ender_pepper_crate", () -> ModBlocks.ENDER_PEPPER_CRATE.get());
    public static final DeferredItem<BlockItem> VOID_RICE_BAG = blockItem("void_rice_bag", () -> ModBlocks.VOID_RICE_BAG.get());
    public static final DeferredItem<BlockItem> MOONLIGHT_BERRY_CRATE = blockItem("moonlight_berry_crate", () -> ModBlocks.MOONLIGHT_BERRY_CRATE.get());
    public static final DeferredItem<BlockItem> VOID_BERRY_CRATE = blockItem("void_berry_crate", () -> ModBlocks.VOID_BERRY_CRATE.get());
    public static final DeferredItem<BlockItem> STARLIGHT_STRAWBERRY_CRATE = blockItem("starlight_strawberry_crate",
            () -> ModBlocks.STARLIGHT_STRAWBERRY_CRATE.get());
    public static final DeferredItem<BlockItem> CRYSTAL_LOTUS_ROOT_CRATE = blockItem("crystal_lotus_root_crate",
            () -> ModBlocks.CRYSTAL_LOTUS_ROOT_CRATE.get());
    public static final DeferredItem<BlockItem> DRAGON_BERRY_CRATE = blockItem("dragon_berry_crate", () -> ModBlocks.DRAGON_BERRY_CRATE.get());

    /** 체리 파이 (FD 사과 파이와 같다): 놓는 블록, 한 조각은 FD 파이 조각 값 (배고픔 3, 신속 효과). */
    public static final DeferredItem<BlockItem> CHERRY_PIE = blockItem("cherry_pie", () -> ModBlocks.CHERRY_PIE.get());
    public static final DeferredItem<Item> CHERRY_PIE_SLICE = ITEMS.registerSimpleItem("cherry_pie_slice",
            new Item.Properties().food(FoodValues.PIE_SLICE));
    /** 복숭아 콤포트: 설탕 시럽에 졸인 복숭아. FD 과일 샐러드보다 조금 더 든든하다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> PEACH_COMPOTE = ITEMS.register("peach_compote",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F).build()), true));
    /** 배숙: 꿀물에 찐 배. 몸을 덥혀 FD 편안함 효과(추위·허기 저항)가 3분 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> STEAMED_PEAR = ITEMS.register("steamed_pear",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));

    // 김치 (설계 문서 10.1): 배추·무를 양념에 버무려 발효 항아리에서 익힌다.
    public static final DeferredItem<BlockItem> FERMENTATION_JAR = blockItem("fermentation_jar", () -> ModBlocks.FERMENTATION_JAR.get());
    public static final DeferredItem<Item> SEASONED_NAPA_CABBAGE = ITEMS.registerSimpleItem("seasoned_napa_cabbage");
    public static final DeferredItem<Item> SEASONED_RADISH = ITEMS.registerSimpleItem("seasoned_radish");
    /** 김치·깍두기: 반찬이라 조금씩 배부르고 빨리 먹는다. */
    public static final DeferredItem<Item> KIMCHI = ITEMS.registerSimpleItem("kimchi",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).fast().build()));
    public static final DeferredItem<Item> KKAKDUGI = ITEMS.registerSimpleItem("kkakdugi",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).fast().build()));
    /** 피클: 썬 오이를 설탕·마늘과 항아리에 익힌다. 김치처럼 반찬이다. */
    public static final DeferredItem<Item> PICKLING_CUCUMBERS = ITEMS.registerSimpleItem("pickling_cucumbers");
    public static final DeferredItem<Item> PICKLE = ITEMS.registerSimpleItem("pickle",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.5F).fast().build()));
    // 장 담그기: 대두를 쪄 메주를 빚고 말려, 발효 항아리에서 된장·고추장으로 익힌다. 간장은 된장을 짜서 얻는다.
    public static final DeferredItem<Item> FRESH_MEJU = ITEMS.registerSimpleItem("fresh_meju");
    public static final DeferredItem<Item> MEJU = ITEMS.registerSimpleItem("meju");
    public static final DeferredItem<Item> DOENJANG = ITEMS.registerSimpleItem("doenjang");
    public static final DeferredItem<Item> GOCHUJANG_BASE = ITEMS.registerSimpleItem("gochujang_base");
    public static final DeferredItem<Item> GOCHUJANG = ITEMS.registerSimpleItem("gochujang");
    /** 간장: 병에 든 양념. 요리에 쓰면 빈 병이 남는다. */
    public static final DeferredItem<Item> SOY_SAUCE = ITEMS.registerSimpleItem("soy_sauce",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 된장찌개: 김치찌개처럼 몸을 덥혀 FD 편안함 효과가 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> DOENJANG_JJIGAE = ITEMS.register("doenjang_jjigae",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 떡볶이: 떡이 든든하고 FD 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> TTEOKBOKKI = ITEMS.register("tteokbokki",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 비빔밥: 여러 나물·고기·달걀을 고루 먹어 FD 영양 효과가 오래 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BIBIMBAP = ITEMS.register("bibimbap",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    /** 간장계란밥: 간단한 한 그릇. FD 편안함 1분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> SOY_SAUCE_EGG_RICE = ITEMS.register("soy_sauce_egg_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.SHORT_DURATION), 1.0F)
                            .build()), true));
    /** 김밥: 쌀밥에 달걀부침, 당근, 오이를 넣고 김(말린 다시마)으로 만 휴대 음식. 빨리 먹는다. */
    public static final DeferredItem<Item> KIMBAP = ITEMS.registerSimpleItem("kimbap",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).fast().build()));
    // 석쇠: 숯불에 직화로 굽는다. 양념에 재운 고기는 석쇠에서만 굽는다.
    public static final DeferredItem<BlockItem> GRILL = blockItem("grill", () -> ModBlocks.GRILL.get());
    public static final DeferredItem<Item> MARINATED_BEEF = ITEMS.registerSimpleItem("marinated_beef");
    public static final DeferredItem<Item> MARINATED_PORK = ITEMS.registerSimpleItem("marinated_pork");
    /** 불고기·제육: 스테이크보다 조금 든든하다 (양념한 고기). */
    public static final DeferredItem<Item> BULGOGI = ITEMS.registerSimpleItem("bulgogi",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> JEYUK = ITEMS.registerSimpleItem("jeyuk",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8F).build()));
    /** 마늘 버터 스테이크: 소고기에 마늘과 버터를 발라 석쇠에 굽는다. 바닐라 스테이크보다 든든하고 영양 공급 3분. */
    public static final DeferredItem<Item> SEASONED_STEAK = ITEMS.registerSimpleItem("seasoned_steak");
    public static final DeferredItem<ConsumableItem> GARLIC_BUTTER_STEAK = ITEMS.register("garlic_butter_steak",
            () -> new ConsumableItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.9F)
                    .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F).build()), true));
    // 소시지와 소스 (설계 문서 10장), 그것을 쓰는 요리. 소스는 병에 들어 쓰고 나면 빈 병이 남는다.
    public static final DeferredItem<Item> KETCHUP = ITEMS.registerSimpleItem("ketchup",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> MAYONNAISE = ITEMS.registerSimpleItem("mayonnaise",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> RAW_SAUSAGE = ITEMS.registerSimpleItem("raw_sausage",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build()));
    public static final DeferredItem<Item> SAUSAGE = ITEMS.registerSimpleItem("sausage",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7F).build()));
    public static final DeferredItem<Item> HOT_DOG = ITEMS.registerSimpleItem("hot_dog",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    /** 콘도그: 소시지를 막대에 꽂아 튀겼다. 먹고 나면 막대기가 남는다. */
    public static final DeferredItem<Item> BATTERED_SAUSAGE = ITEMS.registerSimpleItem("battered_sausage");
    public static final DeferredItem<Item> CORN_DOG = ITEMS.registerSimpleItem("corn_dog",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).usingConvertsTo(Items.STICK).build()));
    /** 감자 샐러드: 냄비 없이 버무린다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> POTATO_SALAD = ITEMS.register("potato_salad",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(10).saturationModifier(0.7F).build()), true));
    /** 오므라이스: 볶은 밥을 달걀로 덮고 케첩을 뿌렸다. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> OMURICE = ITEMS.register("omurice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(13).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 치킨마요 덮밥: 프라이드치킨과 달걀에 마요네즈. 영양 공급 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CHICKEN_MAYO_RICE = ITEMS.register("chicken_mayo_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 부대찌개: 김치찌개보다 건더기가 많아 편안함이 5분 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BUDAE_JJIGAE = ITEMS.register("budae_jjigae",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(15).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.LONG_DURATION), 1.0F)
                            .build()), true));
    // 중간 식재료 (설계 문서 10장)와 그것을 쓰는 요리 여덟.
    // 가루와 전분: 맷돌에 간다. 허브 가루는 절구에 빻는다.
    public static final DeferredItem<Item> CORNMEAL = ITEMS.registerSimpleItem("cornmeal");
    public static final DeferredItem<Item> POTATO_STARCH = ITEMS.registerSimpleItem("potato_starch");
    public static final DeferredItem<Item> BARLEY_FLOUR = ITEMS.registerSimpleItem("barley_flour");
    public static final DeferredItem<Item> SOYBEAN_FLOUR = ITEMS.registerSimpleItem("soybean_flour");
    public static final DeferredItem<Item> HERB_POWDER = ITEMS.registerSimpleItem("herb_powder");
    // 면: 우동면은 감자전분을 넣어 반죽하고, 라멘면은 달걀을 넣고, 소면은 생면을 말린다.
    public static final DeferredItem<Item> UDON_NOODLES = ITEMS.registerSimpleItem("udon_noodles");
    public static final DeferredItem<Item> RAMEN_NOODLES = ITEMS.registerSimpleItem("ramen_noodles");
    public static final DeferredItem<Item> SOMYEON = ITEMS.registerSimpleItem("somyeon");
    /** 요구르트: 발효 항아리에서 우유병이 그대로 익는다. 먹고 나면 빈 병이 남는다. */
    public static final DeferredItem<Item> YOGURT = ITEMS.registerSimpleItem("yogurt",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).usingConvertsTo(Items.GLASS_BOTTLE).build()));
    public static final DeferredItem<Item> CONDENSED_MILK = ITEMS.registerSimpleItem("condensed_milk",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> MOZZARELLA = ITEMS.registerSimpleItem("mozzarella",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).fast().build()));
    /** 체다치즈: 숙성 치즈 덩이를 도마에서 썬다. */
    public static final DeferredItem<Item> CHEDDAR = ITEMS.registerSimpleItem("cheddar",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).fast().build()));
    public static final DeferredItem<Item> VANILLA_CREAM = ITEMS.registerSimpleItem("vanilla_cream");
    public static final DeferredItem<Item> COCOA_BUTTER = ITEMS.registerSimpleItem("cocoa_butter");
    /** 쿠키 반죽: 화덕에 구우면 바닐라 쿠키가 된다. 날로도 조금 먹는다. */
    public static final DeferredItem<Item> COOKIE_DOUGH = ITEMS.registerSimpleItem("cookie_dough",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).fast().build()));
    public static final DeferredItem<Item> FRUIT_PUREE = ITEMS.registerSimpleItem("fruit_puree",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).fast().build()));
    // 튀김솥에 부을 수 있는 기름.
    public static final DeferredItem<Item> CORN_OIL = ITEMS.registerSimpleItem("corn_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> PEANUT_OIL = ITEMS.registerSimpleItem("peanut_oil",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> BARBECUE_SAUCE = ITEMS.registerSimpleItem("barbecue_sauce",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> CHILI_SAUCE = ITEMS.registerSimpleItem("chili_sauce",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> SALAMI = ITEMS.registerSimpleItem("salami",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F).build()));
    public static final DeferredItem<DrinkableItem> SOY_MILK = juice("soy_milk");
    public static final DeferredItem<Item> FRIED_TOFU = ITEMS.registerSimpleItem("fried_tofu",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5F).build()));
    /** 과일 요구르트: 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> FRUIT_YOGURT = ITEMS.register("fruit_yogurt",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(8).saturationModifier(0.5F)
                            .build()), true));
    public static final DeferredItem<Item> CHEESEBURGER = ITEMS.registerSimpleItem("cheeseburger",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> BARBECUE_RIBS = ITEMS.registerSimpleItem("barbecue_ribs",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.9F).build()));
    /** 양념치킨: 칠리소스와 마늘에 버무렸다. */
    public static final DeferredItem<Item> YANGNYEOM_CHICKEN = ITEMS.registerSimpleItem("yangnyeom_chicken",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.8F).build()));
    /** 콩국수: 두유에 소면을 말았다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> KONGGUKSU = ITEMS.register("kongguksu",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    public static final DeferredItem<Item> YUBUCHOBAP = ITEMS.registerSimpleItem("yubuchobap",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> INJEOLMI = ITEMS.registerSimpleItem("injeolmi",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.5F).build()));
    /** 보리개떡: 보리가루를 쪘다. */
    public static final DeferredItem<Item> BARLEY_CAKE = ITEMS.registerSimpleItem("barley_cake",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).build()));
    // 훈연실: 모닥불 연기로 천천히 익혀, 그냥 구운 것보다 조금 더 든든하다.
    public static final DeferredItem<BlockItem> SMOKEHOUSE = blockItem("smokehouse", () -> ModBlocks.SMOKEHOUSE.get());
    public static final DeferredItem<Item> SMOKED_SALMON = ITEMS.registerSimpleItem("smoked_salmon",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.9F).build()));
    public static final DeferredItem<Item> SMOKED_CHICKEN = ITEMS.registerSimpleItem("smoked_chicken",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> SMOKED_BEEF = ITEMS.registerSimpleItem("smoked_beef",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.9F).build()));
    // 회전식 구이대: 통째로 꽂아 천천히 돌려 굽는 고기. 날것은 먹을 수 없다.
    public static final DeferredItem<BlockItem> ROTISSERIE = blockItem("rotisserie", () -> ModBlocks.ROTISSERIE.get());
    public static final DeferredItem<Item> SEASONED_WHOLE_CHICKEN = ITEMS.registerSimpleItem("seasoned_whole_chicken");
    /** 통닭구이: 겉은 바삭하고 속은 촉촉하다. 영양 3분. */
    public static final DeferredItem<ConsumableItem> ROTISSERIE_CHICKEN = ITEMS.register("rotisserie_chicken",
            () -> new ConsumableItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(14).saturationModifier(0.8F)
                    .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F).build()), true));
    public static final DeferredItem<Item> RAW_PORCHETTA = ITEMS.registerSimpleItem("raw_porchetta");
    /** 포르케타: 허브를 말아 구운 돼지고기. */
    public static final DeferredItem<Item> PORCHETTA = ITEMS.registerSimpleItem("porchetta",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.9F).build()));
    public static final DeferredItem<Item> RAW_KEBAB_MEAT = ITEMS.registerSimpleItem("raw_kebab_meat");
    /** 케밥 고기: 층층이 쌓아 돌려 구운 양고기. 도네르 케밥에 넣는다. */
    public static final DeferredItem<Item> KEBAB_MEAT = ITEMS.registerSimpleItem("kebab_meat",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build()));
    public static final DeferredItem<Item> DONER_KEBAB = ITEMS.registerSimpleItem("doner_kebab",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.9F).build()));
    // 유제품: 버터 제조기·치즈 제조대·숙성 선반, 생치즈·숙성 치즈 덩이 (땅에 놓는다), 치즈 조각과 치즈 샌드위치.
    public static final DeferredItem<BlockItem> BUTTER_CHURN = blockItem("butter_churn", () -> ModBlocks.BUTTER_CHURN.get());
    public static final DeferredItem<BlockItem> CHEESE_STATION = blockItem("cheese_station", () -> ModBlocks.CHEESE_STATION.get());
    public static final DeferredItem<BlockItem> AGING_RACK = blockItem("aging_rack", () -> ModBlocks.AGING_RACK.get());
    public static final DeferredItem<Item> BUTTER = ITEMS.registerSimpleItem("butter");
    public static final DeferredItem<BlockItem> FRESH_CHEESE_WHEEL = ITEMS.register("fresh_cheese_wheel",
            () -> new BlockItem(ModBlocks.FRESH_CHEESE_WHEEL.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<BlockItem> AGED_CHEESE_WHEEL = ITEMS.register("aged_cheese_wheel",
            () -> new BlockItem(ModBlocks.AGED_CHEESE_WHEEL.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> CHEESE_SLICE = ITEMS.registerSimpleItem("cheese_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).fast().build()));
    public static final DeferredItem<Item> CHEESE_SANDWICH = ITEMS.registerSimpleItem("cheese_sandwich",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.6F).build()));
    /** 치즈 샌드위치 구이: 석쇠에 구워 버터와 치즈가 녹았다. */
    public static final DeferredItem<Item> GRILLED_CHEESE_SANDWICH = ITEMS.registerSimpleItem("grilled_cheese_sandwich",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8F).build()));
    // 제면기: 반죽을 넓은 칼날로 뽑으면 FD 생파스타, 가는 칼날로 뽑으면 생면(국수). 면 요리는 FD 조리 냄비에서.
    public static final DeferredItem<BlockItem> PASTA_MAKER = blockItem("pasta_maker", () -> ModBlocks.PASTA_MAKER.get());
    public static final DeferredItem<Item> RAW_NOODLES = ITEMS.registerSimpleItem("raw_noodles");
    /** 칼국수: 따뜻한 국물이라 FD 편안함 효과가 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> KALGUKSU = ITEMS.register("kalguksu",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 비빔국수: FD 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> BIBIM_GUKSU = ITEMS.register("bibim_guksu",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 크림 파스타: FD 미트볼 파스타처럼 든든해 FD 영양 효과가 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CREAM_PASTA = ITEMS.register("cream_pasta",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(14).saturationModifier(0.75F)
                            .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    // 보존용 항아리: 잼과 과일청은 유리병에 떠 담아, 쓰고 나면 유리병이 남는다.
    public static final DeferredItem<BlockItem> PRESERVING_JAR = blockItem("preserving_jar", () -> ModBlocks.PRESERVING_JAR.get());
    public static final DeferredItem<Item> STRAWBERRY_JAM = ITEMS.registerSimpleItem("strawberry_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> CHERRY_JAM = ITEMS.registerSimpleItem("cherry_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> PEACH_JAM = ITEMS.registerSimpleItem("peach_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> GRAPE_JAM = ITEMS.registerSimpleItem("grape_jam",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> ORANGE_MARMALADE = ITEMS.registerSimpleItem("orange_marmalade",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    public static final DeferredItem<Item> LEMON_CHEONG = ITEMS.registerSimpleItem("lemon_cheong",
            new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16));
    /** 버터 잼 토스트: 빵에 버터와 잼을 발랐다. */
    public static final DeferredItem<Item> JAM_TOAST = ITEMS.registerSimpleItem("jam_toast",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).build()));
    /** 레몬차: 레몬청을 물에 타 마신다. 마시면 빈 병이 남는다. */
    public static final DeferredItem<DrinkableItem> LEMON_TEA = ITEMS.register("lemon_tea",
            () -> new DrinkableItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).alwaysEdible().build())));
    // 피자: 반죽대에서 날 치즈 피자를 빚고(버섯·훈제 고기는 조합대에서 얹는다), 화덕에 구워 땅에 놓고 칼로 자른다.
    public static final DeferredItem<Item> RAW_CHEESE_PIZZA = ITEMS.registerSimpleItem("raw_cheese_pizza");
    public static final DeferredItem<BlockItem> CHEESE_PIZZA = ITEMS.register("cheese_pizza",
            () -> new BlockItem(ModBlocks.CHEESE_PIZZA.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> CHEESE_PIZZA_SLICE = ITEMS.registerSimpleItem("cheese_pizza_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_MUSHROOM_PIZZA = ITEMS.registerSimpleItem("raw_mushroom_pizza");
    public static final DeferredItem<BlockItem> MUSHROOM_PIZZA = ITEMS.register("mushroom_pizza",
            () -> new BlockItem(ModBlocks.MUSHROOM_PIZZA.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> MUSHROOM_PIZZA_SLICE = ITEMS.registerSimpleItem("mushroom_pizza_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_SMOKED_MEAT_PIZZA = ITEMS.registerSimpleItem("raw_smoked_meat_pizza");
    public static final DeferredItem<BlockItem> SMOKED_MEAT_PIZZA = ITEMS.register("smoked_meat_pizza",
            () -> new BlockItem(ModBlocks.SMOKED_MEAT_PIZZA.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> SMOKED_MEAT_PIZZA_SLICE = ITEMS.registerSimpleItem("smoked_meat_pizza_slice",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(7).saturationModifier(0.7F).build()));
    // 화덕에 굽는 치즈 요리: 라자냐, 감자 그라탱.
    public static final DeferredItem<Item> RAW_LASAGNA = ITEMS.registerSimpleItem("raw_lasagna");
    /** 라자냐: 면, 토마토 소스, 다진 소고기, 치즈를 켜켜이 쌓아 화덕에 구웠다. 영양 공급 3분. */
    public static final DeferredItem<ConsumableItem> LASAGNA = ITEMS.register("lasagna",
            () -> new ConsumableItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                    .effect(() -> new MobEffectInstance(ModEffects.NOURISHMENT, FoodValues.MEDIUM_DURATION), 1.0F).build()), true));
    public static final DeferredItem<Item> RAW_POTATO_GRATIN = ITEMS.registerSimpleItem("raw_potato_gratin");
    /** 감자 그라탱: 감자에 우유와 치즈를 얹어 화덕에 구웠다. 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> POTATO_GRATIN = ITEMS.register("potato_gratin",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(11).saturationModifier(0.7F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    // 치즈 요리.
    /** 버터 감자구이: 구운 감자보다 훨씬 든든하다. */
    public static final DeferredItem<Item> BUTTER_POTATO = ITEMS.registerSimpleItem("butter_potato",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).build()));
    /** 치즈 오믈렛: FD 조리 냄비에서 달걀 둘에 치즈와 버터를 넣어 부친다. */
    public static final DeferredItem<Item> CHEESE_OMELETTE = ITEMS.registerSimpleItem("cheese_omelette",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8F).build()));
    /** 치즈 떡볶이: 떡볶이에 치즈를 얹어 조금 더 든든하다. FD 편안함 3분. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> CHEESE_TTEOKBOKKI = ITEMS.register("cheese_tteokbokki",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 김치찌개: FD 소고기 스튜만큼 든든하고, 몸을 덥혀 FD 편안함 효과가 간다. 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> KIMCHI_JJIGAE = ITEMS.register("kimchi_jjigae",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(
                    new FoodProperties.Builder().nutrition(12).saturationModifier(0.8F)
                            .effect(() -> new MobEffectInstance(ModEffects.COMFORT, FoodValues.MEDIUM_DURATION), 1.0F)
                            .build()), true));
    /** 김치볶음밥: FD 볶음밥과 같은 값 (영양 효과). 그릇이 남는다. */
    public static final DeferredItem<ConsumableItem> KIMCHI_FRIED_RICE = ITEMS.register("kimchi_fried_rice",
            () -> new ConsumableItem(vectorwing.farmersdelight.common.registry.ModItems.bowlFoodItem(FoodValues.FRIED_RICE), true));

    private static DeferredItem<BlockItem> blockItem(String name, Supplier<? extends Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
