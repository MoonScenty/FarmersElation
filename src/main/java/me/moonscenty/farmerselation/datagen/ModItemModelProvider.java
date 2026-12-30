package me.moonscenty.farmerselation.datagen;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.item.WineBottleShape;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** 수확물·씨앗은 item/ 텍스처, 야생 작물 아이템은 block/ 텍스처를 그대로 쓴다. */
final class ModItemModelProvider extends ItemModelProvider {
    ModItemModelProvider(PackOutput output, ExistingFileHelper fileHelper) {
        super(output, FarmersElation.MOD_ID, fileHelper);
    }

    @Override
    protected void registerModels() {
        for (CropSet set : CropSet.ALL) {
            basicItem(set.product().get());
            if (!set.seedIsProduct()) {
                basicItem(set.seed().get());
            }
            Item wild = set.wild().get().asItem();
            String name = BuiltInRegistries.ITEM.getKey(wild).getPath();
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
        }

        // 매다는 작물 장식은 블록 텍스처를 아이템 그림으로 쓴다.
        for (Item hanging : List.of(ModItems.DATE_BUNCH.get(), ModItems.DRIED_FIG_STRING.get(), ModItems.GARLIC_BRAID.get(),
                ModItems.CHILI_PEPPER_STRING.get(), ModItems.CORN_BUNCH.get(), ModItems.DRIED_HOPS_BUNCH.get(), ModItems.FLAME_PEPPER_STRING.get(),
                ModItems.BLUE_FLAME_PEPPER_STRING.get(), ModItems.ASH_WHEAT_BUNCH.get(), ModItems.ENDER_PEPPER_STRING.get(),
                ModItems.GALAXY_MUSHROOM_STRING.get(), ModItems.STARLIGHT_WHEAT_BUNCH.get())) {
            String name = BuiltInRegistries.ITEM.getKey(hanging).getPath();
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
        }
        basicItem(ModItems.COOKBOOK.get());
        basicItem(ModItems.WHEAT_FLOUR.get());
        basicItem(ModItems.RAISINS.get());
        basicItem(ModItems.JERKY.get());
        basicItem(ModItems.CHILI_POWDER.get());
        basicItem(ModItems.FLAME_CHILI_POWDER.get());
        basicItem(ModItems.BAKED_VOID_POTATO.get());
        basicItem(ModItems.MAGMA_FERTILIZER.get());
        basicItem(ModItems.FLAME_PEPPER_STEW.get());
        basicItem(ModItems.BAKED_ASH_POTATO.get());
        basicItem(ModItems.ASH_BREAD.get());
        basicItem(ModItems.MAGMA_TOMATO_PASTA.get());
        basicItem(ModItems.INFERNAL_SPICY_STEW.get());
        basicItem(ModItems.BLUE_FLAME_CHILI_POWDER.get());
        basicItem(ModItems.BLUE_FLAME_PEPPER_NOODLES.get());
        basicItem(ModItems.WARPED_SALAD.get());
        basicItem(ModItems.SOUL_FERTILIZER.get());
        basicItem(ModItems.STARLIGHT_FERTILIZER.get());
        basicItem(ModItems.STARLIGHT_LANTERN.get());
        for (var item : java.util.List.of(ModItems.RAW_STRIDER, ModItems.COOKED_STRIDER, ModItems.HOGLIN_RIBS,
                ModItems.MARINATED_HOGLIN_RIBS, ModItems.HOGLIN_BARBECUE, ModItems.VOLCANIC_SALT, ModItems.ASH_FLOUR, ModItems.MAGMA_SYRUP, ModItems.CRIMSON_JAM,
                ModItems.CRIMSON_VINEGAR, ModItems.NETHER_COOKING_OIL, ModItems.SOUL_YEAST, ModItems.WARPED_PICKLE)) {
            basicItem(item.get());
        }
        for (var item : java.util.List.of(ModItems.BLAZE_POPCORN, ModItems.DRIED_INFERNAL_DATE, ModItems.ROASTED_ASH_MUSHROOM,
                ModItems.INFERNAL_PUMPKIN_SLICE, ModItems.INFERNAL_PUMPKIN_SEEDS, ModItems.INFERNAL_PUMPKIN_SOUP,
                ModItems.LAVA_MELON_SLICE, ModItems.LAVA_MELON_SEEDS, ModItems.LAVA_MELON_JUICE,
                ModItems.GRAVITY_PUMPKIN_SLICE, ModItems.GRAVITY_PUMPKIN_SEEDS, ModItems.STARLIGHT_MELON_SLICE, ModItems.STARLIGHT_MELON_SEEDS,
                ModItems.VOID_APPLE, ModItems.STARLIGHT_APPLE,
                ModItems.STARLIGHT_FLOUR, ModItems.VOID_SUGAR, ModItems.CHORUS_SYRUP, ModItems.VOID_VINEGAR, ModItems.STARLIGHT_COOKING_OIL,
                ModItems.ENDER_SPICE, ModItems.CRYSTAL_SALT, ModItems.VOID_YEAST, ModItems.MOONLIGHT_JAM, ModItems.DRAGON_JUICE,
                ModItems.STARLIGHT_CREAM, ModItems.STARLIGHT_HONEY_BOTTLE)) {
            basicItem(item.get());
        }
        basicItem(ModItems.SOUL_SUGAR.get());
        // 보리 음식.
        for (var item : java.util.List.of(ModItems.ROASTED_BARLEY, ModItems.BARLEY_TEA, ModItems.BARLEY_BREAD, ModItems.BARLEY_RICE,
                ModItems.BEEF_BARLEY_SOUP)) {
            basicItem(item.get());
        }
        // 맥주와 과일주, 쌀 술, 벌꿀주와 베리 와인, 매실주와 스파클링 와인.
        for (var item : java.util.List.of(ModItems.WORT, ModItems.DARK_WORT, ModItems.WHEAT_WORT, ModItems.BEER, ModItems.DARK_BEER,
                ModItems.WHEAT_BEER, ModItems.PEAR_JUICE, ModItems.APPLE_CIDER, ModItems.PEAR_WINE, ModItems.PEACH_WINE,
                ModItems.RICE_MASH, ModItems.CLEAR_RICE_MASH, ModItems.MAKGEOLLI, ModItems.CHEONGJU,
                ModItems.MEAD, ModItems.BERRY_JUICE, ModItems.BERRY_WINE,
                ModItems.GREEN_PLUM, ModItems.SUGARED_GREEN_PLUMS, ModItems.GREEN_PLUM_SYRUP, ModItems.GREEN_PLUM_WINE,
                ModItems.SPARKLING_MUST, ModItems.SPARKLING_WINE)) {
            basicItem(item.get());
        }
        // 안주 요리.
        for (var item : java.util.List.of(ModItems.BATTERED_FISH, ModItems.FRIED_FISH, ModItems.DARK_BEER_BEEF_STEW,
                ModItems.CIDER_BRAISED_PORK, ModItems.PEAR_WINE_CHICKEN, ModItems.PEACH_WINE_SALMON, ModItems.BEER_CHEESE_SOUP,
                ModItems.CHEONGJU_COD, ModItems.PAJEON_BATTER, ModItems.PAJEON, ModItems.MEAD_RABBIT, ModItems.BERRY_WINE_LAMB)) {
            basicItem(item.get());
        }
        // 일본 요리.
        for (var item : java.util.List.of(ModItems.ONIGIRI, ModItems.UDON, ModItems.RAMEN, ModItems.BATTERED_PORK, ModItems.TONKATSU,
                ModItems.KATSUDON, ModItems.BATTERED_TEMPURA, ModItems.TEMPURA, ModItems.OYAKODON, ModItems.SOBA)) {
            basicItem(item.get());
        }
        // 중국 요리.
        for (var item : java.util.List.of(ModItems.TOFU, ModItems.MAPO_TOFU, ModItems.SWEET_AND_SOUR_PORK, ModItems.MALATANG,
                ModItems.YANGZHOU_FRIED_RICE, ModItems.JAJANGMYEON)) {
            basicItem(item.get());
        }
        basicItem(ModItems.WHIPPED_CREAM.get());
        basicItem(ModItems.CHOCOLATE.get());
        basicItem(ModItems.CARAMEL.get());
        basicItem(ModItems.RAW_CHOUX.get());
        basicItem(ModItems.CHOUX.get());
        basicItem(ModItems.CREAM_PUFF.get());
        basicItem(ModItems.TIRAMISU.get());
        basicItem(ModItems.STRAWBERRY_SHORTCAKE.get());
        basicItem(ModItems.MILK_ICE_CREAM.get());
        basicItem(ModItems.STRAWBERRY_ICE_CREAM.get());
        basicItem(ModItems.CHOCOLATE_ICE_CREAM.get());
        basicItem(ModItems.CAFE_MOCHA.get());
        basicItem(ModItems.CARAMEL_POPCORN.get());
        // 화덕에 굽는 빵과 디저트, 푸딩.
        for (var item : java.util.List.of(ModItems.RAW_BAGUETTE, ModItems.BAGUETTE, ModItems.RAW_MILK_BREAD, ModItems.MILK_BREAD, ModItems.RAW_PRETZEL, ModItems.PRETZEL,
                ModItems.RAW_BAGEL, ModItems.BAGEL, ModItems.RAW_CHEESECAKE, ModItems.CHEESECAKE, ModItems.RAW_MACARON, ModItems.MACARON, ModItems.CUSTARD_PUDDING)) {
            basicItem(item.get());
        }
        // 차와 커피. 작물, 씨앗, 야생 작물 그림은 작물 묶음에서 만든다.
        for (var item : java.util.List.of(ModItems.GREEN_TEA_LEAVES, ModItems.BLACK_TEA_LEAVES, ModItems.COFFEE_BEANS, ModItems.GROUND_COFFEE, ModItems.GREEN_TEA,
                ModItems.BLACK_TEA, ModItems.MILK_TEA, ModItems.COFFEE, ModItems.CAFE_LATTE)) {
            basicItem(item.get());
        }
        // 고구마, 가지, 땅콩, 참깨, 블루베리로 만드는 것.
        for (var item : java.util.List.of(ModItems.BAKED_SWEET_POTATO, ModItems.CANDIED_SWEET_POTATO, ModItems.SWEET_POTATO_STARCH, ModItems.GLASS_NOODLES,
                ModItems.JAPCHAE, ModItems.GRILLED_EGGPLANT, ModItems.YUXIANG_EGGPLANT, ModItems.ROASTED_PEANUTS,
                ModItems.PEANUT_BUTTER, ModItems.PEANUT_BUTTER_SANDWICH, ModItems.DANDAN_NOODLES, ModItems.SESAME_OIL,
                ModItems.BLUEBERRY_JAM, ModItems.RAW_BLUEBERRY_MUFFIN, ModItems.BLUEBERRY_MUFFIN)) {
            basicItem(item.get());
        }
        // 향신료로 만드는 것.
        for (var item : java.util.List.of(ModItems.BLACK_PEPPER, ModItems.CURRY_POWDER, ModItems.MUSTARD, ModItems.PESTO,
                ModItems.RICE_FLOUR, ModItems.RICE_NOODLES, ModItems.CURRY_RICE, ModItems.KATSU_CURRY,
                ModItems.CARBONARA, ModItems.PESTO_PASTA, ModItems.PHO, ModItems.HONEY_MUSTARD_CHICKEN,
                ModItems.BANH_MI, ModItems.RAW_MARGHERITA_PIZZA, ModItems.MARGHERITA_PIZZA_SLICE, ModItems.MINT_CHOCOLATE_ICE_CREAM,
                ModItems.MINT_TEA)) {
            basicItem(item.get());
        }
        basicItem(ModItems.MARGHERITA_PIZZA.get());
        // 채소와 콩으로 만드는 것.
        for (var item : java.util.List.of(ModItems.GRILLED_ZUCCHINI, ModItems.RAW_ZUCCHINI_JEON, ModItems.ZUCCHINI_JEON, ModItems.SPINACH_SOUP,
                ModItems.SPINACH_CURRY, ModItems.RED_BEAN_PASTE, ModItems.RED_BEAN_PORRIDGE, ModItems.RAW_RED_BEAN_BUN,
                ModItems.RED_BEAN_BUN, ModItems.RAW_BUNGEOPPANG, ModItems.BUNGEOPPANG, ModItems.PATBINGSU,
                ModItems.PEA_SOUP)) {
            basicItem(item.get());
        }
        // 상추, 파프리카, 브로콜리, 귀리, 파인애플, 라즈베리로 만드는 것.
        for (var item : java.util.List.of(ModItems.CAESAR_SALAD, ModItems.BLT_SANDWICH, ModItems.PORK_SSAM, ModItems.RAW_STUFFED_BELL_PEPPER,
                ModItems.STUFFED_BELL_PEPPER, ModItems.BROCCOLI_CHEESE_SOUP, ModItems.OATMEAL, ModItems.RAW_OATMEAL_COOKIE,
                ModItems.OATMEAL_COOKIE, ModItems.PINEAPPLE_JUICE, ModItems.PINEAPPLE_FRIED_RICE, ModItems.RAW_HAWAIIAN_PIZZA,
                ModItems.HAWAIIAN_PIZZA_SLICE, ModItems.RASPBERRY_JAM, ModItems.RASPBERRY_TART)) {
            basicItem(item.get());
        }
        basicItem(ModItems.HAWAIIAN_PIZZA.get());
        // 순무, 콜리플라워, 아스파라거스, 셀러리, 호밀, 블랙베리로 만드는 것.
        for (var item : java.util.List.of(ModItems.RYE_FLOUR, ModItems.RAW_RYE_BREAD, ModItems.RYE_BREAD, ModItems.PASTRAMI_SANDWICH,
                ModItems.POT_AU_FEU, ModItems.MINESTRONE, ModItems.RAW_CAULIFLOWER_GRATIN, ModItems.CAULIFLOWER_GRATIN,
                ModItems.RAW_BACON_WRAPPED_ASPARAGUS, ModItems.BACON_WRAPPED_ASPARAGUS, ModItems.BLACKBERRY_JAM, ModItems.RAW_BLACKBERRY_COBBLER,
                ModItems.BLACKBERRY_COBBLER)) {
            basicItem(item.get());
        }
        // 허브로 만드는 것.
        for (var item : java.util.List.of(ModItems.RAW_ROSEMARY_LAMB_CHOPS, ModItems.ROSEMARY_LAMB_CHOPS, ModItems.CREAM_OF_MUSHROOM_SOUP,
                ModItems.AGLIO_E_OLIO, ModItems.GREEK_SALAD, ModItems.PAELLA,
                ModItems.RAW_LAVENDER_SHORTBREAD, ModItems.LAVENDER_SHORTBREAD, ModItems.LAVENDER_TEA)) {
            basicItem(item.get());
        }
        // 라임, 자두, 감, 석류와 그것으로 만드는 것.
        for (var item : java.util.List.of(ModItems.LIME, ModItems.PLUM, ModItems.PERSIMMON, ModItems.POMEGRANATE,
                ModItems.DRIED_PERSIMMON, ModItems.POMEGRANATE_JUICE, ModItems.PLUM_JAM,
                ModItems.PAD_THAI, ModItems.CEVICHE, ModItems.POMEGRANATE_CHICKEN)) {
            basicItem(item.get());
        }
        // 연근과 크랜베리로 만드는 것.
        for (var item : java.util.List.of(ModItems.BRAISED_LOTUS_ROOT, ModItems.LOTUS_ROOT_CHIPS, ModItems.CRANBERRY_JUICE, ModItems.CRANBERRY_JAM,
                ModItems.RAW_CRANBERRY_SCONE, ModItems.CRANBERRY_SCONE, ModItems.CRANBERRY_CHICKEN)) {
            basicItem(item.get());
        }
        // 망고, 아몬드, 호두, 밤과 그것으로 만드는 것.
        for (var item : java.util.List.of(ModItems.MANGO, ModItems.ALMOND, ModItems.WALNUT, ModItems.CHESTNUT,
                ModItems.MANGO_JUICE, ModItems.MANGO_STICKY_RICE, ModItems.RAW_ALMOND_COOKIE, ModItems.ALMOND_COOKIE,
                ModItems.RAW_WALNUT_PASTRY, ModItems.WALNUT_PASTRY, ModItems.ROASTED_CHESTNUTS, ModItems.CHESTNUT_RICE)) {
            basicItem(item.get());
        }
        // 열대 과일과 머스크멜론, 새 작물로 만드는 것.
        for (var item : java.util.List.of(ModItems.BANANA, ModItems.COCONUT, ModItems.MUSKMELON_SLICE, ModItems.MUSKMELON_SEEDS,
                ModItems.BANANA_MILK, ModItems.RAW_BANANA_BREAD, ModItems.BANANA_BREAD, ModItems.COCONUT_MILK,
                ModItems.GREEN_CURRY, ModItems.KIWI_JUICE, ModItems.BAMBOO_SHOOT_RICE, ModItems.ROASTED_SUNFLOWER_SEEDS,
                ModItems.SUNFLOWER_OIL, ModItems.MUSKMELON_JUICE, ModItems.RAW_MELON_BREAD, ModItems.MELON_BREAD)) {
            basicItem(item.get());
        }
        // 계피와 바닐라.
        for (var item : java.util.List.of(ModItems.VANILLA_POD, ModItems.CINNAMON, ModItems.VANILLA_BEAN, ModItems.RAW_CINNAMON_ROLL,
                ModItems.CINNAMON_ROLL, ModItems.RAW_HOTTEOK, ModItems.HOTTEOK, ModItems.EGG_DIPPED_BREAD,
                ModItems.FRENCH_TOAST, ModItems.SUJEONGGWA, ModItems.VANILLA_ICE_CREAM, ModItems.VANILLA_MILKSHAKE)) {
            basicItem(item.get());
        }
        withExistingParent("cinnamon_sapling", mcLoc("item/generated")).texture("layer0", modLoc("block/cinnamon_sapling"));
        // 사막 작물 요리.
        for (var item : java.util.List.of(ModItems.DRIED_DATE, ModItems.DRIED_FIG, ModItems.DRAGON_FRUIT_JUICE, ModItems.ALOE_JUICE,
                ModItems.FIG_JAM, ModItems.DESERT_FRUIT_SALAD, ModItems.RAW_FIG_TART, ModItems.FIG_TART, ModItems.DATE_HONEY_BAR,
                ModItems.DRAGON_FRUIT_SMOOTHIE, ModItems.DATE_MUTTON_STEW, ModItems.ALOE_CHICKEN_SOUP, ModItems.DRIED_FRUIT_PILAF)) {
            basicItem(item.get());
        }
        basicItem(ModItems.SOUL_MUSHROOM_STEW.get());
        basicItem(ModItems.SOUL_BERRY_PIE.get());
        // 엔드 특산 요리 (설계 문서 7.5). 파이·케이크도 FD처럼 평면 그림.
        for (var item : java.util.List.of(ModItems.VOID_MUSHROOM_STEW, ModItems.GRAVITY_PUMPKIN_SOUP, ModItems.ENDER_PEPPER_FRIED_RICE,
                ModItems.CHORUS_FRUIT_SALAD, ModItems.VOID_POTATO_FRIES, ModItems.RAW_STARLIGHT_CROISSANT, ModItems.STARLIGHT_CROISSANT,
                ModItems.STARLIGHT_BERRY_PIE, ModItems.STARLIGHT_BERRY_PIE_SLICE, ModItems.GALAXY_CAKE, ModItems.GALAXY_CAKE_SLICE,
                ModItems.DRAGON_BERRY_TART, ModItems.STARLIGHT_ICE_CREAM, ModItems.VOID_ICE_CREAM, ModItems.CHORUS_JELLY,
                ModItems.END_SPECIAL_MEAL, ModItems.CHORUS_TOMATO_PASTA, ModItems.GALAXY_MUSHROOM_RISOTTO, ModItems.CRYSTAL_LOTUS_PICKLE)) {
            basicItem(item.get());
        }
        basicItem(ModItems.SOUL_BERRY_PIE_SLICE.get());
        basicItem(ModItems.CRIMSON_APPLE_PIE.get());
        basicItem(ModItems.CRIMSON_APPLE_PIE_SLICE.get());
        basicItem(ModItems.BATTERED_FLAME_PEPPER.get());
        basicItem(ModItems.FLAME_PEPPER_FRITTERS.get());
        // 연회 음식: FD처럼 블록 아이템도 평면 그림.
        basicItem(ModItems.WINE_BRAISED_BEEF_BLOCK.get());
        basicItem(ModItems.WINE_BRAISED_BEEF.get());
        basicItem(ModItems.CHEESE_PLATTER_BLOCK.get());
        basicItem(ModItems.CHEESE_PLATTER.get());
        basicItem(ModItems.SEAFOOD_PLATTER_BLOCK.get());
        basicItem(ModItems.SEAFOOD_PLATTER.get());
        basicItem(ModItems.RAW_ROAST_PIG.get());
        basicItem(ModItems.ROAST_PIG_BLOCK.get());
        basicItem(ModItems.ROAST_PIG.get());
        basicItem(ModItems.VOID_POTATO_SOUP.get());
        basicItem(ModItems.VOID_FERTILIZER.get());
        basicItem(ModItems.ORANGE_JUICE.get());
        basicItem(ModItems.LEMON_JUICE.get());
        basicItem(ModItems.PEACH_JUICE.get());
        basicItem(ModItems.CHERRY_PIE.get());
        basicItem(ModItems.CHERRY_PIE_SLICE.get());
        basicItem(ModItems.PEACH_COMPOTE.get());
        basicItem(ModItems.STEAMED_PEAR.get());
        basicItem(ModItems.SEASONED_NAPA_CABBAGE.get());
        basicItem(ModItems.SEASONED_RADISH.get());
        basicItem(ModItems.KIMCHI.get());
        basicItem(ModItems.KKAKDUGI.get());
        basicItem(ModItems.PICKLING_CUCUMBERS.get());
        basicItem(ModItems.PICKLE.get());
        basicItem(ModItems.MARINATED_BEEF.get());
        basicItem(ModItems.MARINATED_PORK.get());
        basicItem(ModItems.BULGOGI.get());
        basicItem(ModItems.KETCHUP.get());
        basicItem(ModItems.MAYONNAISE.get());
        basicItem(ModItems.RAW_SAUSAGE.get());
        basicItem(ModItems.SAUSAGE.get());
        basicItem(ModItems.HOT_DOG.get());
        basicItem(ModItems.BATTERED_SAUSAGE.get());
        basicItem(ModItems.CORN_DOG.get());
        basicItem(ModItems.POTATO_SALAD.get());
        basicItem(ModItems.OMURICE.get());
        basicItem(ModItems.CHICKEN_MAYO_RICE.get());
        basicItem(ModItems.BUDAE_JJIGAE.get());
        basicItem(ModItems.CORNMEAL.get());
        basicItem(ModItems.POTATO_STARCH.get());
        basicItem(ModItems.BARLEY_FLOUR.get());
        basicItem(ModItems.SOYBEAN_FLOUR.get());
        basicItem(ModItems.HERB_POWDER.get());
        basicItem(ModItems.UDON_NOODLES.get());
        basicItem(ModItems.RAMEN_NOODLES.get());
        basicItem(ModItems.SOMYEON.get());
        basicItem(ModItems.YOGURT.get());
        basicItem(ModItems.CONDENSED_MILK.get());
        basicItem(ModItems.MOZZARELLA.get());
        basicItem(ModItems.CHEDDAR.get());
        basicItem(ModItems.VANILLA_CREAM.get());
        basicItem(ModItems.COCOA_BUTTER.get());
        basicItem(ModItems.COOKIE_DOUGH.get());
        basicItem(ModItems.FRUIT_PUREE.get());
        basicItem(ModItems.CORN_OIL.get());
        basicItem(ModItems.PEANUT_OIL.get());
        basicItem(ModItems.BARBECUE_SAUCE.get());
        basicItem(ModItems.CHILI_SAUCE.get());
        basicItem(ModItems.SALAMI.get());
        basicItem(ModItems.SOY_MILK.get());
        basicItem(ModItems.FRIED_TOFU.get());
        basicItem(ModItems.FRUIT_YOGURT.get());
        basicItem(ModItems.CHEESEBURGER.get());
        basicItem(ModItems.BARBECUE_RIBS.get());
        basicItem(ModItems.YANGNYEOM_CHICKEN.get());
        basicItem(ModItems.KONGGUKSU.get());
        basicItem(ModItems.YUBUCHOBAP.get());
        basicItem(ModItems.INJEOLMI.get());
        basicItem(ModItems.BARLEY_CAKE.get());
        basicItem(ModItems.SEASONED_STEAK.get());
        basicItem(ModItems.GARLIC_BUTTER_STEAK.get());
        basicItem(ModItems.BATTERED_CHEESE.get());
        basicItem(ModItems.CHEESE_STICKS.get());
        basicItem(ModItems.STRAWBERRY_MILKSHAKE.get());
        basicItem(ModItems.CHOCOLATE_MILKSHAKE.get());
        basicItem(ModItems.JEYUK.get());
        for (var item : java.util.List.of(ModItems.SEASONED_WHOLE_CHICKEN, ModItems.ROTISSERIE_CHICKEN, ModItems.RAW_PORCHETTA, ModItems.PORCHETTA,
                ModItems.RAW_KEBAB_MEAT, ModItems.KEBAB_MEAT, ModItems.DONER_KEBAB)) {
            basicItem(item.get());
        }
        basicItem(ModItems.SMOKED_SALMON.get());
        basicItem(ModItems.SMOKED_CHICKEN.get());
        basicItem(ModItems.SMOKED_BEEF.get());
        basicItem(ModItems.BUTTER.get());
        basicItem(ModItems.CHEESE_SLICE.get());
        basicItem(ModItems.FRESH_CHEESE_WHEEL.get());
        basicItem(ModItems.AGED_CHEESE_WHEEL.get());
        basicItem(ModItems.CHEESE_SANDWICH.get());
        basicItem(ModItems.GRILLED_CHEESE_SANDWICH.get());
        basicItem(ModItems.RAW_CHEESE_PIZZA.get());
        basicItem(ModItems.CHEESE_PIZZA.get());
        basicItem(ModItems.CHEESE_PIZZA_SLICE.get());
        basicItem(ModItems.RAW_MUSHROOM_PIZZA.get());
        basicItem(ModItems.MUSHROOM_PIZZA.get());
        basicItem(ModItems.MUSHROOM_PIZZA_SLICE.get());
        basicItem(ModItems.RAW_SMOKED_MEAT_PIZZA.get());
        basicItem(ModItems.SMOKED_MEAT_PIZZA.get());
        basicItem(ModItems.SMOKED_MEAT_PIZZA_SLICE.get());
        basicItem(ModItems.BUTTER_POTATO.get());
        basicItem(ModItems.RAW_NOODLES.get());
        basicItem(ModItems.KALGUKSU.get());
        basicItem(ModItems.BIBIM_GUKSU.get());
        basicItem(ModItems.CREAM_PASTA.get());
        basicItem(ModItems.RAW_LASAGNA.get());
        basicItem(ModItems.LASAGNA.get());
        basicItem(ModItems.RAW_POTATO_GRATIN.get());
        basicItem(ModItems.POTATO_GRATIN.get());
        basicItem(ModItems.STRAWBERRY_JAM.get());
        basicItem(ModItems.CHERRY_JAM.get());
        basicItem(ModItems.PEACH_JAM.get());
        basicItem(ModItems.GRAPE_JAM.get());
        basicItem(ModItems.ORANGE_MARMALADE.get());
        basicItem(ModItems.LEMON_CHEONG.get());
        basicItem(ModItems.JAM_TOAST.get());
        basicItem(ModItems.LEMON_TEA.get());
        basicItem(ModItems.CHEESE_OMELETTE.get());
        basicItem(ModItems.CHEESE_TTEOKBOKKI.get());
        basicItem(ModItems.FRESH_MEJU.get());
        basicItem(ModItems.MEJU.get());
        basicItem(ModItems.DOENJANG.get());
        basicItem(ModItems.GOCHUJANG_BASE.get());
        basicItem(ModItems.GOCHUJANG.get());
        basicItem(ModItems.SOY_SAUCE.get());
        basicItem(ModItems.DOENJANG_JJIGAE.get());
        basicItem(ModItems.TTEOKBOKKI.get());
        basicItem(ModItems.BIBIMBAP.get());
        basicItem(ModItems.SOY_SAUCE_EGG_RICE.get());
        basicItem(ModItems.KIMBAP.get());
        basicItem(ModItems.KIMCHI_JJIGAE.get());
        basicItem(ModItems.KIMCHI_FRIED_RICE.get());
        basicItem(ModItems.APPLE_JUICE.get());
        // 포도즙: 병은 그대로, 과즙(layer1)은 품종 색을 입힌다.
        withExistingParent("grape_juice", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/grape_juice"))
                .texture("layer1", modLoc("item/grape_juice_overlay"));
        // 미숙성 와인: 천 덮개 병(layer0), 품종 색 와인(layer1), 색 없는 거품(layer2).
        withExistingParent("young_wine", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/young_wine"))
                .texture("layer1", modLoc("item/young_wine_overlay"))
                .texture("layer2", modLoc("item/young_wine_foam"));
        basicItem(ModItems.YEAST.get());
        // 숙성 와인: 밀랍 씌운 병(layer0), 품종 색 와인(layer1).
        withExistingParent("aged_wine", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/aged_wine"))
                .texture("layer1", modLoc("item/aged_wine_overlay"));
        // 포도 수확 가위: 도구처럼 손에 쥔다.
        handheldItem(ModItems.PRUNING_SHEARS.get());
        basicItem(ModItems.SEED_POUCH.get());
        basicItem(ModItems.FERTILIZER_POUCH.get());
        handheldItem(ModItems.IRON_SICKLE.get());
        handheldItem(ModItems.FRUIT_PICKER.get());
        handheldItem(ModItems.GOLDEN_SICKLE.get());
        handheldItem(ModItems.DIAMOND_SICKLE.get());
        handheldItem(ModItems.NETHERITE_SICKLE.get());
        // 포도 삽목: 가지(layer0), 품종 색 이름표(layer1).
        withExistingParent("grape_cutting", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/grape_cutting"))
                .texture("layer1", modLoc("item/grape_cutting_tag"));
        basicItem(ModItems.EMPTY_WINE_BOTTLE.get());
        basicItem(ModItems.CORK.get());
        basicItem(ModItems.WINE_GLASS.get());
        basicItem(ModItems.BEER_MUG.get());
        // 와인 한 잔: 유리잔(layer0), 품종 색 와인(layer1).
        withExistingParent("glass_of_wine", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/glass_of_wine"))
                .texture("layer1", modLoc("item/glass_of_wine_wine"));
        // 병입 와인: 품종마다 병 모양이 다른 그림 한 장(색 입히지 않음). 품종이 없으면 초록 병(layer0)에 품종 색 상표(layer1).
        var bottledWine = withExistingParent("bottled_wine", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/bottled_wine"))
                .texture("layer1", modLoc("item/bottled_wine_label"));
        var wineGrapes = WineBottleShape.grapes();
        for (int i = 0; i < wineGrapes.size(); i++) {
            String name = WineBottleShape.modelName(wineGrapes.get(i).get());
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name));
            bottledWine.override().predicate(WineBottleShape.PROPERTY, WineBottleShape.threshold(i))
                    .model(new ModelFile.UncheckedModelFile(modLoc("item/" + name))).end();
        }

        // 과일나무: 묘목은 block/ 텍스처, 열매 잎은 다 익은 잎 모델.
        basicItem(ModItems.ORANGE.get());
        basicItem(ModItems.OLIVE.get());
        basicItem(ModItems.LEMON.get());
        basicItem(ModItems.PEACH.get());
        basicItem(ModItems.PEAR.get());
        basicItem(ModItems.CHERRY.get());
        basicItem(ModItems.OLIVE_OIL.get());
        basicItem(ModItems.POTATO_SLICES.get());
        basicItem(ModItems.FRENCH_FRIES.get());
        basicItem(ModItems.BATTERED_CHICKEN.get());
        basicItem(ModItems.BATTERED_ONION.get());
        basicItem(ModItems.FRIED_CHICKEN.get());
        basicItem(ModItems.ONION_RINGS.get());
        basicItem(ModItems.DONUT.get());
        basicItem(ModItems.POPCORN.get());
        for (var vine : ModBlocks.GRAPE_VINES) {
            basicItem(vine.get().getGrape().asItem());
        }
        // 야생 포도 덤불: 야생 작물처럼 블록 텍스처를 그대로 아이템 그림으로.
        for (GrapeBushSet set : GrapeBushSet.ALL) {
            String name = BuiltInRegistries.ITEM.getKey(set.bush().get().asItem()).getPath();
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
        }
        basicItem(ModItems.RAW_DUMPLING.get());
        basicItem(ModItems.STEAMED_DUMPLING.get());
        basicItem(ModItems.STEAMED_BUN.get());
        basicItem(ModItems.STEAMED_CORN.get());
        basicItem(ModItems.RICE_CAKE.get());
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            String sapling = BuiltInRegistries.BLOCK.getKey(tree.sapling().get()).getPath();
            withExistingParent(sapling, mcLoc("item/generated")).texture("layer0", modLoc("block/" + sapling));
            String leaves = BuiltInRegistries.BLOCK.getKey(tree.leaves().get()).getPath();
            withExistingParent(leaves, modLoc("block/" + leaves + "_stage" + FruitLeavesBlock.MAX_AGE));
        }
    }
}
