package me.moonscenty.farmerselation.datagen;

import java.util.List;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.SeasoningShelfBlockEntity;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import vectorwing.farmersdelight.common.tag.ModTags;

final class ModItemTagsProvider extends ItemTagsProvider {
    /** 압착기에서 베리 주스가 되는 베리 (farmerselation:juice_berries). */
    static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> JUICE_BERRIES = ItemTags.create(FarmersElation.id("juice_berries"));

    /** 계피나무 원목 (껍질 벗긴 것 포함). 정글나무 판자로 켠다. */
    static final TagKey<net.minecraft.world.item.Item> CINNAMON_LOGS = ItemTags.create(me.moonscenty.farmerselation.FarmersElation.id("cinnamon_logs"));
    /** 수정나무 원목·목재 (껍질 벗긴 것 포함). 판자 레시피가 받는다. */
    static final TagKey<net.minecraft.world.item.Item> CRYSTAL_LOGS = ItemTags.create(me.moonscenty.farmerselation.FarmersElation.id("crystal_logs"));
    ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                        CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper fileHelper) {
        super(output, lookup, blockTags, FarmersElation.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (CropSet set : CropSet.ALL) {
            Item product = set.product().get();
            Item seed = set.seed().get();

            // 공용 태그 c:crops/<작물>, c:seeds/<작물>. 다른 모드 레시피가 이 태그로 우리 작물을 받는다.
            TagKey<Item> cropTag = common("crops/" + set.name());
            tag(cropTag).add(product);
            tag(Tags.Items.CROPS).addTag(cropTag);
            if (!set.seedIsProduct()) {
                TagKey<Item> seedTag = common("seeds/" + set.name());
                tag(seedTag).add(seed);
                tag(Tags.Items.SEEDS).addTag(seedTag);
            }

            // 주민이 심고(경작지에 심는 오버월드 작물만), 닭·앵무새가 먹는다.
            if (CropSet.OVERWORLD.contains(set)) {
                tag(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(seed);
            }
            tag(ItemTags.CHICKEN_FOOD).add(seed);
            tag(ItemTags.PARROT_FOOD).add(seed);

            Item wild = set.wild().get().asItem();
            tag(ModTags.Items.WILD_CROPS).add(wild);
            tag(ItemTags.SMALL_FLOWERS).add(wild);
        }

        // 낫: 효율(범위)·행운(2배 확률)·내구성·수선·소실 저주를 인챈트 테이블과 모루에서 붙인다. 공용 도구 태그에도 넣는다.
        for (var tag : List.of(ItemTags.MINING_ENCHANTABLE, ItemTags.MINING_LOOT_ENCHANTABLE,
                ItemTags.DURABILITY_ENCHANTABLE, ItemTags.VANISHING_ENCHANTABLE, Tags.Items.TOOLS)) {
            tag(tag).add(ModItems.IRON_SICKLE.get(), ModItems.GOLDEN_SICKLE.get(), ModItems.DIAMOND_SICKLE.get(),
                    ModItems.NETHERITE_SICKLE.get());
        }

        // 과일 수확기: 행운(열매 더)·내구성·수선·소실 저주.
        for (var tag : List.of(ItemTags.MINING_LOOT_ENCHANTABLE, ItemTags.DURABILITY_ENCHANTABLE,
                ItemTags.VANISHING_ENCHANTABLE, Tags.Items.TOOLS)) {
            tag(tag).add(ModItems.FRUIT_PICKER.get());
        }

        // 포도 수확 가위도 가위다 (공용 태그 c:tools/shear).
        tag(Tags.Items.TOOLS_SHEAR).add(ModItems.PRUNING_SHEARS.get());

        // 포도 바구니에 담는 포도: 품종 포도 열두 가지 (네더 진홍포도·영혼포도, 엔드 공허포도·별빛포도 포함).
        tag(GrapeBasketBlockEntity.GRAPES).add(ModItems.RED_GRAPE.get(), ModItems.WHITE_GRAPE.get(),
                ModItems.BLACK_GRAPE.get(), ModItems.PINK_GRAPE.get(), ModItems.MUSCAT_GRAPE.get(),
                ModItems.GOLDEN_GRAPE.get(), ModItems.FROST_GRAPE.get(), ModItems.WILD_GRAPE.get(),
                ModItems.CRIMSON_GRAPE.get(), ModItems.SOUL_GRAPE.get(), ModItems.VOID_GRAPE.get(),
                ModItems.STARLIGHT_GRAPE.get());

        for (GrapeBushSet set : GrapeBushSet.ALL) {
            tag(ModTags.Items.WILD_CROPS).add(set.bush().get().asItem());
            tag(ItemTags.SMALL_FLOWERS).add(set.bush().get().asItem());
        }

        // 과일나무: 열매 잎·묘목 아이템 태그, 오렌지·올리브는 과일 음식(c:foods/fruit).
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            tag(ItemTags.LEAVES).add(tree.leaves().get().asItem());
            tag(ItemTags.SAPLINGS).add(tree.sapling().get().asItem());
        }
        tag(CINNAMON_LOGS).add(ModItems.CINNAMON_LOG.get(), ModItems.STRIPPED_CINNAMON_LOG.get());
        tag(ItemTags.LOGS_THAT_BURN).addTag(CINNAMON_LOGS);
        tag(Tags.Items.STRIPPED_LOGS).add(ModItems.STRIPPED_CINNAMON_LOG.get());
        tag(ItemTags.LEAVES).add(ModItems.CINNAMON_LEAVES.get());
        tag(ItemTags.SAPLINGS).add(ModItems.CINNAMON_SAPLING.get());
        tag(ItemTags.LOGS).add(ModItems.CRYSTAL_LOG.get());
        tag(ItemTags.LEAVES).add(ModItems.CRYSTAL_LEAVES.get());
        // 수정나무 목재 세트 (블록 태그와 같다).
        tag(CRYSTAL_LOGS).add(ModItems.CRYSTAL_LOG.get(), ModItems.CRYSTAL_WOOD.get(), ModItems.STRIPPED_CRYSTAL_LOG.get(),
                ModItems.STRIPPED_CRYSTAL_WOOD.get());
        tag(ItemTags.LOGS).addTag(CRYSTAL_LOGS);
        tag(Tags.Items.STRIPPED_LOGS).add(ModItems.STRIPPED_CRYSTAL_LOG.get());
        tag(Tags.Items.STRIPPED_WOODS).add(ModItems.STRIPPED_CRYSTAL_WOOD.get());
        tag(ItemTags.PLANKS).add(ModItems.CRYSTAL_PLANKS.get());
        tag(ItemTags.WOODEN_STAIRS).add(ModItems.CRYSTAL_STAIRS.get());
        tag(ItemTags.WOODEN_SLABS).add(ModItems.CRYSTAL_SLAB.get());
        tag(ItemTags.WOODEN_FENCES).add(ModItems.CRYSTAL_FENCE.get());
        tag(Tags.Items.FENCES_WOODEN).add(ModItems.CRYSTAL_FENCE.get());
        tag(ItemTags.FENCE_GATES).add(ModItems.CRYSTAL_FENCE_GATE.get());
        tag(Tags.Items.FENCE_GATES_WOODEN).add(ModItems.CRYSTAL_FENCE_GATE.get());
        tag(ItemTags.WOODEN_DOORS).add(ModItems.CRYSTAL_DOOR.get());
        tag(ItemTags.WOODEN_TRAPDOORS).add(ModItems.CRYSTAL_TRAPDOOR.get());
        tag(ItemTags.WOODEN_PRESSURE_PLATES).add(ModItems.CRYSTAL_PRESSURE_PLATE.get());
        tag(ItemTags.WOODEN_BUTTONS).add(ModItems.CRYSTAL_BUTTON.get());
        tag(ItemTags.NON_FLAMMABLE_WOOD).add(ModItems.CRYSTAL_LOG.get(), ModItems.CRYSTAL_WOOD.get(), ModItems.STRIPPED_CRYSTAL_LOG.get(),
                ModItems.STRIPPED_CRYSTAL_WOOD.get(), ModItems.CRYSTAL_PLANKS.get(), ModItems.CRYSTAL_STAIRS.get(), ModItems.CRYSTAL_SLAB.get(),
                ModItems.CRYSTAL_FENCE.get(), ModItems.CRYSTAL_FENCE_GATE.get(), ModItems.CRYSTAL_DOOR.get(), ModItems.CRYSTAL_TRAPDOOR.get(),
                ModItems.CRYSTAL_PRESSURE_PLATE.get(), ModItems.CRYSTAL_BUTTON.get(), ModItems.CRYSTAL_SIGN.get(),
                ModItems.CRYSTAL_HANGING_SIGN.get());
        tag(ItemTags.SIGNS).add(ModItems.CRYSTAL_SIGN.get());
        tag(ItemTags.HANGING_SIGNS).add(ModItems.CRYSTAL_HANGING_SIGN.get());
        tag(ItemTags.BOATS).add(ModItems.CRYSTAL_BOAT.get());
        tag(ItemTags.CHEST_BOATS).add(ModItems.CRYSTAL_CHEST_BOAT.get());
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.DATE.get(), ModItems.DRAGON_FRUIT.get(), ModItems.FIG.get());
        tag(Tags.Items.FOODS_VEGETABLE).add(ModItems.ALOE.get());
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.ORANGE.get(), ModItems.OLIVE.get(), ModItems.LEMON.get(),
                ModItems.PEACH.get(), ModItems.PEAR.get(), ModItems.CHERRY.get(), ModItems.CRIMSON_APPLE.get(),
                ModItems.VOID_APPLE.get(), ModItems.STARLIGHT_APPLE.get());
        // 차원 특산 요리는 그릇 요리다.
        tag(Tags.Items.FOODS_SOUP).add(ModItems.FLAME_PEPPER_STEW.get(), ModItems.VOID_POTATO_SOUP.get(),
                ModItems.MAGMA_TOMATO_PASTA.get(), ModItems.INFERNAL_SPICY_STEW.get(), ModItems.BLUE_FLAME_PEPPER_NOODLES.get(),
                ModItems.SOUL_MUSHROOM_STEW.get(), ModItems.INFERNAL_PUMPKIN_SOUP.get(),
                ModItems.VOID_MUSHROOM_STEW.get(), ModItems.GRAVITY_PUMPKIN_SOUP.get(), ModItems.ENDER_PEPPER_FRIED_RICE.get(),
                ModItems.END_SPECIAL_MEAL.get(), ModItems.CHORUS_TOMATO_PASTA.get(), ModItems.GALAXY_MUSHROOM_RISOTTO.get(),
                ModItems.WINE_BRAISED_BEEF.get(), ModItems.KIMCHI_JJIGAE.get(), ModItems.DOENJANG_JJIGAE.get(), ModItems.BUDAE_JJIGAE.get());
        // 양념 고기와 구운 고기: 공용 날고기·익힌 고기 태그 (FD 태그와 같다).
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/raw_meat"))).add(ModItems.SEASONED_WHOLE_CHICKEN.get(), ModItems.RAW_PORCHETTA.get(), ModItems.RAW_KEBAB_MEAT.get(), ModItems.RAW_SAUSAGE.get(), ModItems.SEASONED_STEAK.get(), ModItems.MARINATED_BEEF.get(), ModItems.MARINATED_PORK.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/cooked_meat"))).add(ModItems.ROTISSERIE_CHICKEN.get(), ModItems.PORCHETTA.get(), ModItems.KEBAB_MEAT.get(), ModItems.SAUSAGE.get(), ModItems.GARLIC_BUTTER_STEAK.get(), ModItems.BULGOGI.get(), ModItems.JEYUK.get(),
                ModItems.SMOKED_CHICKEN.get(), ModItems.SMOKED_BEEF.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/cooked_fish"))).add(ModItems.SMOKED_SALMON.get());
        // 치즈 제조대 응고제: 레몬즙 (다른 모드가 식초 등을 더할 수 있다).
        tag(CheeseStationBlockEntity.COAGULANTS).add(ModItems.LEMON_JUICE.get());
        // 생면(국수)도 파스타다: FD 파스타 요리에 쓸 수 있다.
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/pasta"))).add(ModItems.RAW_NOODLES.get());
        // 잼: 버터 잼 토스트에 바른다 (과일청은 잼이 아니라 넣지 않는다).
        tag(ItemTags.create(FarmersElation.id("jams"))).add(ModItems.MAGMA_SYRUP.get(), ModItems.CRIMSON_JAM.get(),
                ModItems.CHORUS_SYRUP.get(), ModItems.MOONLIGHT_JAM.get());
        tag(ItemTags.create(FarmersElation.id("jams"))).add(ModItems.STRAWBERRY_JAM.get(), ModItems.CHERRY_JAM.get(),
                ModItems.PEACH_JAM.get(), ModItems.GRAPE_JAM.get(), ModItems.ORANGE_MARMALADE.get(), ModItems.BLUEBERRY_JAM.get(), ModItems.RASPBERRY_JAM.get(), ModItems.BLACKBERRY_JAM.get(), ModItems.PLUM_JAM.get(), ModItems.CRANBERRY_JAM.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/cheese"))).add(ModItems.CHEESE_SLICE.get(), ModItems.MOZZARELLA.get(), ModItems.CHEDDAR.get());
        // 중간 식재료로 만든 요리.
        tag(ModTags.Items.MEALS).add(ModItems.KONGGUKSU.get(), ModItems.CHEESEBURGER.get(), ModItems.BARBECUE_RIBS.get());
        tag(ModTags.Items.SNACKS).add(ModItems.YANGNYEOM_CHICKEN.get(), ModItems.YUBUCHOBAP.get(), ModItems.INJEOLMI.get(), ModItems.BARLEY_CAKE.get());
        tag(ModTags.Items.SWEETS).add(ModItems.FRUIT_YOGURT.get());
        tag(ModTags.Items.DRINKS).add(ModItems.SOY_MILK.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/cooked_meat"))).add(ModItems.SALAMI.get(), ModItems.BARBECUE_RIBS.get());
        // 허브: 절구에 빻으면 허브 가루가 된다.
        tag(ModRecipeProvider.HERBS).add(ModItems.BASIL.get(), ModItems.OREGANO.get(), ModItems.THYME.get(), ModItems.ROSEMARY.get(), ModItems.PARSLEY.get());
        // 퓌레로 으깰 과일: 공통 과일과 오버월드 딸기류. 영혼·공허 베리는 절구에서 설탕이 되므로 뺀다.
        tag(ModRecipeProvider.PUREE_FRUITS).addOptionalTag(Tags.Items.FOODS_FRUIT.location());
        tag(ModRecipeProvider.PUREE_FRUITS).add(ModItems.STRAWBERRY.get(), ModItems.BLUEBERRY.get(), ModItems.RASPBERRY.get(), ModItems.BLACKBERRY.get(), ModItems.CRANBERRY.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/butter"))).add(ModItems.BUTTER.get());
        // 김치 재료: 배추·무는 공용 채소 태그 (다른 모드 샐러드·수프가 받는다).
        tag(Tags.Items.FOODS_VEGETABLE).add(ModItems.SOUL_CARROT.get(), ModItems.NAPA_CABBAGE.get(), ModItems.RADISH.get(), ModItems.CUCUMBER.get(),
                ModItems.MAGMA_TOMATO.get(), ModItems.ASH_POTATO.get(), ModItems.WARPED_CUCUMBER.get(), ModItems.WARPED_CABBAGE.get(),
                ModItems.CHORUS_TOMATO.get(), ModItems.MOONLIGHT_CARROT.get());
        tag(Tags.Items.FOODS_BREAD).add(ModItems.ASH_BREAD.get());
        // 보리 음식: 보리빵은 빵, 수프는 수프. 밥과 수프는 FD 식사, 보리차는 FD 음료.
        tag(Tags.Items.FOODS_BREAD).add(ModItems.BARLEY_BREAD.get(), ModItems.BAGUETTE.get(), ModItems.MILK_BREAD.get(), ModItems.BAGEL.get());
        tag(Tags.Items.FOODS_SOUP).add(ModItems.BEEF_BARLEY_SOUP.get());
        tag(ModTags.Items.MEALS).add(ModItems.BARLEY_RICE.get(), ModItems.BEEF_BARLEY_SOUP.get());
        tag(ModTags.Items.DRINKS).add(ModItems.BARLEY_TEA.get(), ModItems.WORT.get(), ModItems.DARK_WORT.get(),
                ModItems.WHEAT_WORT.get(), ModItems.BEER.get(), ModItems.DARK_BEER.get(), ModItems.WHEAT_BEER.get(),
                ModItems.PEAR_JUICE.get(), ModItems.APPLE_CIDER.get(), ModItems.PEAR_WINE.get(), ModItems.PEACH_WINE.get());
        tag(ModTags.Items.DRINKS).add(ModItems.BERRY_JUICE.get(), ModItems.BERRY_WINE.get(), ModItems.MEAD.get());
        // 매실은 과일, 매실청과 밑술, 새 술은 음료.
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.GREEN_PLUM.get());
        tag(ModTags.Items.DRINKS).add(ModItems.GREEN_PLUM_SYRUP.get(), ModItems.GREEN_PLUM_WINE.get(), ModItems.SPARKLING_MUST.get(), ModItems.SPARKLING_WINE.get());
        tag(ModTags.Items.DRINKS).add(ModItems.RICE_MASH.get(), ModItems.CLEAR_RICE_MASH.get(), ModItems.MAKGEOLLI.get(), ModItems.CHEONGJU.get());
        // 안주 요리: 스튜와 치즈 수프는 수프, 그릇 요리는 FD 식사, 생선튀김과 파전은 FD 간식.
        tag(Tags.Items.FOODS_SOUP).add(ModItems.DARK_BEER_BEEF_STEW.get(), ModItems.BEER_CHEESE_SOUP.get());
        tag(ModTags.Items.MEALS).add(ModItems.DARK_BEER_BEEF_STEW.get(), ModItems.CIDER_BRAISED_PORK.get(), ModItems.BEER_CHEESE_SOUP.get());
        tag(ModTags.Items.MEALS).add(ModItems.PEAR_WINE_CHICKEN.get(), ModItems.PEACH_WINE_SALMON.get(), ModItems.CHEONGJU_COD.get(),
                ModItems.MEAD_RABBIT.get(), ModItems.BERRY_WINE_LAMB.get());
        tag(ModTags.Items.SNACKS).add(ModItems.FRIED_FISH.get(), ModItems.PAJEON.get());
        // 일본 요리: 우동과 라멘은 수프. 주먹밥과 덴푸라는 FD 간식, 나머지는 FD 식사.
        tag(Tags.Items.FOODS_SOUP).add(ModItems.UDON.get(), ModItems.RAMEN.get(), ModItems.SOBA.get());
        tag(ModTags.Items.MEALS).add(ModItems.UDON.get(), ModItems.RAMEN.get(), ModItems.TONKATSU.get(), ModItems.KATSUDON.get(),
                ModItems.OYAKODON.get(), ModItems.SOBA.get());
        tag(ModTags.Items.SNACKS).add(ModItems.ONIGIRI.get(), ModItems.TEMPURA.get(), ModItems.KIMBAP.get());
        // 중국 요리: 마라탕은 수프이고, 셋 다 FD 식사.
        tag(Tags.Items.FOODS_SOUP).add(ModItems.MALATANG.get());
        tag(ModTags.Items.MEALS).add(ModItems.MAPO_TOFU.get(), ModItems.SWEET_AND_SOUR_PORK.get(), ModItems.MALATANG.get(),
                ModItems.YANGZHOU_FRIED_RICE.get(), ModItems.JAJANGMYEON.get());
        // 농산물 상자·곡물 자루: 공용 저장 블록 태그 (c:storage_blocks/<농산물>).
        for (StorageBlockSet set : StorageBlockSet.ALL) {
            tag(set.itemTag()).add(set.block().get().asItem());
            tag(Tags.Items.STORAGE_BLOCKS).addTag(set.itemTag());
        }

        // 주스: 공용 음료 태그 c:drinks/juice (NeoForge가 c:drinks에 넣는다).
        tag(Tags.Items.DRINKS_JUICE).add(ModItems.ORANGE_JUICE.get(), ModItems.APPLE_JUICE.get(), ModItems.GRAPE_JUICE.get(),
                ModItems.LEMON_JUICE.get(), ModItems.PEACH_JUICE.get(), ModItems.PEAR_JUICE.get(), ModItems.BERRY_JUICE.get(), ModItems.PINEAPPLE_JUICE.get(), ModItems.POMEGRANATE_JUICE.get(), ModItems.CRANBERRY_JUICE.get(), ModItems.MANGO_JUICE.get(),
                ModItems.KIWI_JUICE.get(), ModItems.MUSKMELON_JUICE.get());
        tag(Tags.Items.FOODS_PIE).add(ModItems.CHERRY_PIE.get(), ModItems.CHERRY_PIE_SLICE.get(),
                ModItems.SOUL_BERRY_PIE.get(), ModItems.SOUL_BERRY_PIE_SLICE.get(),
                ModItems.CRIMSON_APPLE_PIE.get(), ModItems.CRIMSON_APPLE_PIE_SLICE.get(),
                ModItems.STARLIGHT_BERRY_PIE.get(), ModItems.STARLIGHT_BERRY_PIE_SLICE.get(), ModItems.DRAGON_BERRY_TART.get());
        tag(Tags.Items.FOODS_BREAD).add(ModItems.STARLIGHT_CROISSANT.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/cake"))).add(ModItems.GALAXY_CAKE.get(), ModItems.GALAXY_CAKE_SLICE.get());
        tag(Tags.Items.FOODS_BERRY).add(ModItems.SOUL_BERRY.get(), ModItems.MOONLIGHT_BERRY.get(), ModItems.VOID_BERRY.get(),
                ModItems.STARLIGHT_STRAWBERRY.get(), ModItems.DRAGON_BERRY.get());
        // 네더 몹 드롭: 공용 날고기·익힌 고기 태그.
        tag(Tags.Items.FOODS_RAW_MEAT).add(ModItems.RAW_STRIDER.get(), ModItems.HOGLIN_RIBS.get());
        tag(Tags.Items.FOODS_COOKED_MEAT).add(ModItems.COOKED_STRIDER.get(), ModItems.HOGLIN_BARBECUE.get());
        // 줄기 작물 씨앗: 공용 씨앗 태그, 닭·앵무새 먹이 (바닐라 호박·수박 씨와 같다).
        for (var seed : List.of(ModItems.INFERNAL_PUMPKIN_SEEDS, ModItems.LAVA_MELON_SEEDS,
                ModItems.GRAVITY_PUMPKIN_SEEDS, ModItems.STARLIGHT_MELON_SEEDS, ModItems.MUSKMELON_SEEDS)) {
            TagKey<Item> seedTag = common("seeds/" + seed.getId().getPath().replace("_seeds", ""));
            tag(seedTag).add(seed.get());
            tag(Tags.Items.SEEDS).addTag(seedTag);
            tag(ItemTags.CHICKEN_FOOD).add(seed.get());
            tag(ItemTags.PARROT_FOOD).add(seed.get());
        }
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.INFERNAL_DATE.get(), ModItems.DRIED_INFERNAL_DATE.get(), ModItems.LAVA_MELON_SLICE.get(),
                ModItems.STARLIGHT_MELON_SLICE.get(), ModItems.DRAGON_BERRY.get());
        tag(Tags.Items.FOODS_VEGETABLE).add(ModItems.INFERNAL_PUMPKIN_SLICE.get(), ModItems.GRAVITY_PUMPKIN_SLICE.get(),
                ModItems.CRYSTAL_LOTUS_ROOT.get());
        tag(Tags.Items.DRINKS_JUICE).add(ModItems.LAVA_MELON_JUICE.get(), ModItems.DRAGON_JUICE.get());
        tag(Tags.Items.DRINKS_HONEY).add(ModItems.STARLIGHT_HONEY_BOTTLE.get());
        // 사막 작물 요리: 말린 과일은 과일, 주스는 주스, 무화과 잼은 잼 토스트에 바른다.
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.DRIED_DATE.get(), ModItems.DRIED_FIG.get());
        tag(Tags.Items.DRINKS_JUICE).add(ModItems.DRAGON_FRUIT_JUICE.get(), ModItems.ALOE_JUICE.get());
        tag(Tags.Items.FOODS_PIE).add(ModItems.FIG_TART.get());
        tag(ItemTags.create(FarmersElation.id("jams"))).add(ModItems.FIG_JAM.get());
        // 사막 요리의 FD 음식 분류 (FD가 자기 요리를 나눈 방식과 같다: 과일 샐러드와 파이 조각은 단것).
        tag(ModTags.Items.MEALS).add(ModItems.DATE_MUTTON_STEW.get(), ModItems.ALOE_CHICKEN_SOUP.get(), ModItems.DRIED_FRUIT_PILAF.get());
        tag(ModTags.Items.DRINKS).add(ModItems.DRAGON_FRUIT_JUICE.get(), ModItems.ALOE_JUICE.get(), ModItems.DRAGON_FRUIT_SMOOTHIE.get(),
                ModItems.STRAWBERRY_MILKSHAKE.get(), ModItems.CHOCOLATE_MILKSHAKE.get());
        tag(ModTags.Items.SWEETS).add(ModItems.DESERT_FRUIT_SALAD.get(), ModItems.FIG_TART.get(), ModItems.DATE_HONEY_BAR.get());
        tag(Tags.Items.FOODS_SOUP).add(ModItems.DATE_MUTTON_STEW.get(), ModItems.ALOE_CHICKEN_SOUP.get());
        // 나머지 요리의 FD 음식 분류. 그릇 요리와 고기 요리는 식사, 손에 들고 먹는 것은 간식, 과일 디저트와 과자는 단것.
        // 절임·김치(반찬)와 말린 과일, 날것과 그대로 구운 작물·고기는 FD처럼 넣지 않는다.
        tag(ModTags.Items.MEALS).add(ModItems.FLAME_PEPPER_STEW.get(), ModItems.MAGMA_TOMATO_PASTA.get(),
                ModItems.INFERNAL_SPICY_STEW.get(), ModItems.BLUE_FLAME_PEPPER_NOODLES.get(), ModItems.SOUL_MUSHROOM_STEW.get(),
                ModItems.INFERNAL_PUMPKIN_SOUP.get(), ModItems.WARPED_SALAD.get(), ModItems.HOGLIN_BARBECUE.get(),
                ModItems.VOID_POTATO_SOUP.get(), ModItems.VOID_MUSHROOM_STEW.get(), ModItems.GRAVITY_PUMPKIN_SOUP.get(),
                ModItems.ENDER_PEPPER_FRIED_RICE.get(), ModItems.CHORUS_TOMATO_PASTA.get(),
                ModItems.GALAXY_MUSHROOM_RISOTTO.get(), ModItems.END_SPECIAL_MEAL.get());
        tag(ModTags.Items.MEALS).add(ModItems.WINE_BRAISED_BEEF.get(), ModItems.CHEESE_PLATTER.get(),
                ModItems.SEAFOOD_PLATTER.get(), ModItems.ROAST_PIG.get(), ModItems.KIMCHI_JJIGAE.get(), ModItems.KIMCHI_FRIED_RICE.get(),
                ModItems.DOENJANG_JJIGAE.get(), ModItems.TTEOKBOKKI.get(), ModItems.CHEESE_TTEOKBOKKI.get(),
                ModItems.BIBIMBAP.get(), ModItems.SOY_SAUCE_EGG_RICE.get(), ModItems.BULGOGI.get(), ModItems.JEYUK.get(),
                ModItems.KALGUKSU.get(), ModItems.BIBIM_GUKSU.get(), ModItems.CREAM_PASTA.get(), ModItems.CHEESE_OMELETTE.get(),
                ModItems.LASAGNA.get(), ModItems.POTATO_GRATIN.get(), ModItems.GARLIC_BUTTER_STEAK.get(),
                ModItems.POTATO_SALAD.get(), ModItems.OMURICE.get(), ModItems.CHICKEN_MAYO_RICE.get(), ModItems.BUDAE_JJIGAE.get());
        tag(ModTags.Items.SNACKS).add(ModItems.HOT_DOG.get(), ModItems.CORN_DOG.get(), ModItems.CHEESE_STICKS.get(), ModItems.FRENCH_FRIES.get(), ModItems.FRIED_CHICKEN.get(), ModItems.ONION_RINGS.get(),
                ModItems.POPCORN.get(), ModItems.STEAMED_DUMPLING.get(), ModItems.STEAMED_BUN.get(), ModItems.STEAMED_CORN.get(),
                ModItems.RICE_CAKE.get(), ModItems.JERKY.get(), ModItems.CHEESE_SANDWICH.get(),
                ModItems.GRILLED_CHEESE_SANDWICH.get(), ModItems.JAM_TOAST.get(), ModItems.BUTTER_POTATO.get(),
                ModItems.CHEESE_PIZZA_SLICE.get(), ModItems.MUSHROOM_PIZZA_SLICE.get(), ModItems.SMOKED_MEAT_PIZZA_SLICE.get(),
                ModItems.FLAME_PEPPER_FRITTERS.get(), ModItems.BLAZE_POPCORN.get(), ModItems.VOID_POTATO_FRIES.get(),
                ModItems.STARLIGHT_CROISSANT.get());
        tag(ModTags.Items.SWEETS).add(ModItems.CUSTARD_PUDDING.get(), ModItems.CHEESECAKE.get(), ModItems.MACARON.get(),
                ModItems.CHOCOLATE.get(), ModItems.CARAMEL.get(), ModItems.CREAM_PUFF.get(), ModItems.TIRAMISU.get(), ModItems.STRAWBERRY_SHORTCAKE.get(),
                ModItems.MILK_ICE_CREAM.get(), ModItems.STRAWBERRY_ICE_CREAM.get(), ModItems.CHOCOLATE_ICE_CREAM.get());
        tag(ModTags.Items.SNACKS).add(ModItems.CARAMEL_POPCORN.get());
        tag(ModTags.Items.SNACKS).add(ModItems.PRETZEL.get(), ModItems.BAGEL.get());
        tag(ModTags.Items.SWEETS).add(ModItems.DONUT.get(), ModItems.CHERRY_PIE_SLICE.get(), ModItems.PEACH_COMPOTE.get(),
                ModItems.STEAMED_PEAR.get(), ModItems.SOUL_BERRY_PIE_SLICE.get(), ModItems.CRIMSON_APPLE_PIE_SLICE.get(),
                ModItems.STARLIGHT_BERRY_PIE_SLICE.get(), ModItems.GALAXY_CAKE.get(), ModItems.GALAXY_CAKE_SLICE.get(),
                ModItems.DRAGON_BERRY_TART.get(), ModItems.STARLIGHT_ICE_CREAM.get(), ModItems.VOID_ICE_CREAM.get(),
                ModItems.CHORUS_JELLY.get(), ModItems.CHORUS_FRUIT_SALAD.get());
        tag(ModTags.Items.DRINKS).add(ModItems.GREEN_TEA.get(), ModItems.BLACK_TEA.get(), ModItems.MILK_TEA.get(), ModItems.COFFEE.get(), ModItems.CAFE_LATTE.get(), ModItems.CAFE_MOCHA.get());
        // 새 작물 요리 (설계 문서 11.1). 군고구마, 구운 가지, 볶은 땅콩은 그대로 구운 작물이라 넣지 않는다.
        tag(ModTags.Items.MEALS).add(ModItems.JAPCHAE.get(), ModItems.YUXIANG_EGGPLANT.get(), ModItems.DANDAN_NOODLES.get());
        tag(ModTags.Items.SNACKS).add(ModItems.PEANUT_BUTTER_SANDWICH.get());
        tag(ModTags.Items.SWEETS).add(ModItems.CANDIED_SWEET_POTATO.get(), ModItems.BLUEBERRY_MUFFIN.get());
        // 향신료 요리 (설계 문서 11.1).
        tag(ModTags.Items.MEALS).add(ModItems.CURRY_RICE.get(), ModItems.KATSU_CURRY.get(), ModItems.CARBONARA.get(), ModItems.PESTO_PASTA.get(), ModItems.PHO.get());
        tag(ModTags.Items.SNACKS).add(ModItems.HONEY_MUSTARD_CHICKEN.get(), ModItems.BANH_MI.get(), ModItems.MARGHERITA_PIZZA_SLICE.get());
        tag(ModTags.Items.SWEETS).add(ModItems.MINT_CHOCOLATE_ICE_CREAM.get());
        tag(ModTags.Items.DRINKS).add(ModItems.MINT_TEA.get());
        // 채소와 콩 요리 (설계 문서 11.1). 구운 애호박은 그대로 구운 작물이라 넣지 않는다.
        tag(ModTags.Items.MEALS).add(ModItems.SPINACH_SOUP.get(), ModItems.SPINACH_CURRY.get(), ModItems.RED_BEAN_PORRIDGE.get(), ModItems.PEA_SOUP.get());
        tag(ModTags.Items.SNACKS).add(ModItems.ZUCCHINI_JEON.get());
        tag(ModTags.Items.SWEETS).add(ModItems.RED_BEAN_BUN.get(), ModItems.BUNGEOPPANG.get(), ModItems.PATBINGSU.get());
        // 상추, 파프리카, 브로콜리, 귀리, 파인애플, 라즈베리 요리 (설계 문서 11.1).
        tag(ModTags.Items.MEALS).add(ModItems.CAESAR_SALAD.get(), ModItems.STUFFED_BELL_PEPPER.get(), ModItems.BROCCOLI_CHEESE_SOUP.get(), ModItems.OATMEAL.get(), ModItems.PINEAPPLE_FRIED_RICE.get());
        tag(ModTags.Items.SNACKS).add(ModItems.BLT_SANDWICH.get(), ModItems.PORK_SSAM.get(), ModItems.HAWAIIAN_PIZZA_SLICE.get());
        tag(ModTags.Items.SWEETS).add(ModItems.OATMEAL_COOKIE.get(), ModItems.RASPBERRY_TART.get());
        tag(ModTags.Items.DRINKS).add(ModItems.PINEAPPLE_JUICE.get());
        // 순무, 콜리플라워, 아스파라거스, 셀러리, 호밀, 블랙베리 요리 (설계 문서 11.1).
        tag(Tags.Items.FOODS_BREAD).add(ModItems.RYE_BREAD.get());
        tag(Tags.Items.FOODS_SOUP).add(ModItems.POT_AU_FEU.get(), ModItems.MINESTRONE.get());
        tag(ModTags.Items.MEALS).add(ModItems.POT_AU_FEU.get(), ModItems.MINESTRONE.get(), ModItems.CAULIFLOWER_GRATIN.get());
        tag(ModTags.Items.SNACKS).add(ModItems.PASTRAMI_SANDWICH.get(), ModItems.BACON_WRAPPED_ASPARAGUS.get());
        tag(ModTags.Items.SWEETS).add(ModItems.BLACKBERRY_COBBLER.get());
        // 허브 요리 (설계 문서 11.1).
        tag(Tags.Items.FOODS_SOUP).add(ModItems.CREAM_OF_MUSHROOM_SOUP.get());
        tag(ModTags.Items.MEALS).add(ModItems.CREAM_OF_MUSHROOM_SOUP.get(), ModItems.AGLIO_E_OLIO.get(), ModItems.GREEK_SALAD.get(), ModItems.PAELLA.get());
        tag(ModTags.Items.SNACKS).add(ModItems.ROSEMARY_LAMB_CHOPS.get(), ModItems.PORCHETTA.get(), ModItems.DONER_KEBAB.get());
        tag(ModTags.Items.MEALS).add(ModItems.ROTISSERIE_CHICKEN.get());
        tag(ModTags.Items.SWEETS).add(ModItems.LAVENDER_SHORTBREAD.get());
        tag(ModTags.Items.DRINKS).add(ModItems.LAVENDER_TEA.get());
        // 라임, 자두, 감, 석류와 그 음식 (설계 문서 11.1).
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.LIME.get(), ModItems.PLUM.get(), ModItems.PERSIMMON.get(), ModItems.POMEGRANATE.get(), ModItems.DRIED_PERSIMMON.get());
        tag(ModTags.Items.MEALS).add(ModItems.PAD_THAI.get(), ModItems.CEVICHE.get(), ModItems.POMEGRANATE_CHICKEN.get());
        tag(ModTags.Items.DRINKS).add(ModItems.POMEGRANATE_JUICE.get());
        // 연근과 크랜베리 음식 (설계 문서 11.1).
        tag(ModTags.Items.MEALS).add(ModItems.BRAISED_LOTUS_ROOT.get(), ModItems.CRANBERRY_CHICKEN.get());
        tag(ModTags.Items.SNACKS).add(ModItems.LOTUS_ROOT_CHIPS.get());
        tag(ModTags.Items.SWEETS).add(ModItems.CRANBERRY_SCONE.get());
        tag(ModTags.Items.DRINKS).add(ModItems.CRANBERRY_JUICE.get());
        // 망고, 견과류와 그 음식 (설계 문서 11.1). 견과류는 공용 태그 c:nuts로도 받는다.
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.MANGO.get());
        tag(common("nuts")).add(ModItems.ALMOND.get(), ModItems.WALNUT.get(), ModItems.CHESTNUT.get(), ModItems.PEANUT.get());
        tag(ModTags.Items.MEALS).add(ModItems.CHESTNUT_RICE.get());
        tag(ModTags.Items.SNACKS).add(ModItems.ROASTED_CHESTNUTS.get());
        tag(ModTags.Items.SWEETS).add(ModItems.MANGO_STICKY_RICE.get(), ModItems.ALMOND_COOKIE.get(), ModItems.WALNUT_PASTRY.get());
        tag(ModTags.Items.DRINKS).add(ModItems.MANGO_JUICE.get());
        // 열대 과일, 키위, 죽순, 해바라기씨, 머스크멜론과 그 음식 (설계 문서 11.1).
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.BANANA.get(), ModItems.COCONUT.get(), ModItems.KIWI.get(), ModItems.MUSKMELON_SLICE.get());
        tag(ModTags.Items.MEALS).add(ModItems.GREEN_CURRY.get(), ModItems.BAMBOO_SHOOT_RICE.get());
        tag(ModTags.Items.SNACKS).add(ModItems.ROASTED_SUNFLOWER_SEEDS.get());
        tag(ModTags.Items.SWEETS).add(ModItems.BANANA_BREAD.get(), ModItems.MELON_BREAD.get());
        tag(ModTags.Items.DRINKS).add(ModItems.BANANA_MILK.get(), ModItems.KIWI_JUICE.get(), ModItems.MUSKMELON_JUICE.get());
        // 계피와 바닐라로 만드는 것 (설계 문서 11.1).
        tag(ModTags.Items.SWEETS).add(ModItems.CINNAMON_ROLL.get(), ModItems.HOTTEOK.get(), ModItems.FRENCH_TOAST.get(), ModItems.VANILLA_ICE_CREAM.get());
        tag(ModTags.Items.DRINKS).add(ModItems.SUJEONGGWA.get(), ModItems.VANILLA_MILKSHAKE.get());
        tag(ModTags.Items.DRINKS).add(ModItems.APPLE_JUICE.get(), ModItems.ORANGE_JUICE.get(), ModItems.PEACH_JUICE.get(),
                ModItems.LEMON_JUICE.get(), ModItems.GRAPE_JUICE.get(), ModItems.LEMON_TEA.get(),
                ModItems.LAVA_MELON_JUICE.get(), ModItems.DRAGON_JUICE.get(), ModItems.YOUNG_WINE.get(),
                ModItems.AGED_WINE.get(), ModItems.BOTTLED_WINE.get(), ModItems.GLASS_OF_WINE.get());
        tag(ModTags.Items.PIES).add(ModItems.CHERRY_PIE.get(), ModItems.SOUL_BERRY_PIE.get(), ModItems.CRIMSON_APPLE_PIE.get(),
                ModItems.STARLIGHT_BERRY_PIE.get());
        tag(ModTags.Items.FEASTS).add(ModItems.WINE_BRAISED_BEEF_BLOCK.get(), ModItems.CHEESE_PLATTER_BLOCK.get(),
                ModItems.SEAFOOD_PLATTER_BLOCK.get(), ModItems.ROAST_PIG_BLOCK.get());

        // 튀김솥에 부을 수 있는 식용유.
        tag(DeepFryerBlockEntity.COOKING_OILS).add(ModItems.OLIVE_OIL.get(), ModItems.NETHER_COOKING_OIL.get(),
                ModItems.STARLIGHT_COOKING_OIL.get(), ModItems.SUNFLOWER_OIL.get(), ModItems.CORN_OIL.get(), ModItems.PEANUT_OIL.get());

        // 농산물 바구니에 담을 수 있는 수확물: 작물, 과일, 채소, 열매, 버섯과 상자로 묶는 농산물 모두.
        var produce = tag(me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity.PRODUCE);
        produce.addOptionalTag(Tags.Items.CROPS.location()).addOptionalTag(Tags.Items.FOODS_FRUIT.location())
                .addOptionalTag(Tags.Items.FOODS_VEGETABLE.location()).addOptionalTag(Tags.Items.FOODS_BERRY.location())
                .addOptionalTag(Tags.Items.MUSHROOMS.location())
                .addTag(me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity.GRAPES);
        produce.add(net.minecraft.world.item.Items.PUMPKIN, net.minecraft.world.item.Items.MELON);
        StorageBlockSet.ALL.forEach(set -> produce.add(set.produce().get()));
        // 조미료 선반에 둘 수 있는 조미료: 소금과 설탕, 향신료와 허브, 장과 소스, 기름, 식초, 시럽.
        tag(SeasoningShelfBlockEntity.SEASONINGS).add(net.minecraft.world.item.Items.SUGAR, ModItems.HERB_POWDER.get(), ModItems.CORN_OIL.get(), ModItems.PEANUT_OIL.get(), ModItems.BARBECUE_SAUCE.get(), ModItems.CHILI_SAUCE.get(), ModItems.CONDENSED_MILK.get(), ModItems.BLACK_PEPPER.get(), ModItems.CURRY_POWDER.get(), ModItems.MUSTARD.get(), ModItems.CINNAMON.get(), ModItems.VANILLA_BEAN.get(),
                ModItems.CHILI_POWDER.get(), ModItems.FLAME_CHILI_POWDER.get(), ModItems.BLUE_FLAME_CHILI_POWDER.get(), ModItems.VOLCANIC_SALT.get(), ModItems.CRYSTAL_SALT.get(),
                ModItems.ENDER_SPICE.get(), ModItems.SOUL_SUGAR.get(), ModItems.VOID_SUGAR.get(), ModItems.SESAME.get(), ModItems.OLIVE_OIL.get(),
                ModItems.SESAME_OIL.get(), ModItems.SUNFLOWER_OIL.get(), ModItems.NETHER_COOKING_OIL.get(), ModItems.STARLIGHT_COOKING_OIL.get(), ModItems.CRIMSON_VINEGAR.get(),
                ModItems.VOID_VINEGAR.get(), ModItems.SOY_SAUCE.get(), ModItems.DOENJANG.get(), ModItems.GOCHUJANG.get(), ModItems.KETCHUP.get(),
                ModItems.MAYONNAISE.get(), ModItems.GREEN_PLUM_SYRUP.get(), ModItems.MAGMA_SYRUP.get(), ModItems.CHORUS_SYRUP.get(), ModItems.BASIL.get(),
                ModItems.PARSLEY.get(), ModItems.ROSEMARY.get(), ModItems.THYME.get(), ModItems.OREGANO.get(), ModItems.SAFFRON.get(),
                ModItems.CILANTRO.get(), ModItems.MINT.get(), ModItems.LAVENDER.get());

        // 맥주잔에 따를 수 있는 술과, 따르면 거품이 이는 맥주.
        tag(BeerMugBlockEntity.FOAMY_DRINKS).add(ModItems.BEER.get(), ModItems.WHEAT_BEER.get(), ModItems.DARK_BEER.get());
        tag(BeerMugBlockEntity.MUG_DRINKS).addTag(BeerMugBlockEntity.FOAMY_DRINKS).add(ModItems.APPLE_CIDER.get(), ModItems.PEAR_WINE.get(),
                ModItems.PEACH_WINE.get(), ModItems.MAKGEOLLI.get(), ModItems.CHEONGJU.get(), ModItems.MEAD.get(), ModItems.BERRY_WINE.get(),
                ModItems.GREEN_PLUM_WINE.get(), ModItems.SPARKLING_WINE.get());

        // 딸기, 블루베리, 라즈베리, 블랙베리, 크랜베리는 열매 음식(c:foods/berry)으로도 받는다.
        tag(Tags.Items.FOODS_BERRY).add(ModItems.STRAWBERRY.get(), ModItems.BLUEBERRY.get(), ModItems.RASPBERRY.get(), ModItems.BLACKBERRY.get(), ModItems.CRANBERRY.get());
        // 베리 주스를 짤 수 있는 베리. 드래곤베리와 크랜베리는 주스가 따로 있어 뺀다.
        tag(JUICE_BERRIES).add(net.minecraft.world.item.Items.SWEET_BERRIES, net.minecraft.world.item.Items.GLOW_BERRIES, ModItems.STRAWBERRY.get(), ModItems.SOUL_BERRY.get(),
                ModItems.MOONLIGHT_BERRY.get(), ModItems.VOID_BERRY.get(), ModItems.STARLIGHT_STRAWBERRY.get(), ModItems.BLUEBERRY.get(), ModItems.RASPBERRY.get(), ModItems.BLACKBERRY.get());
    }

    private static TagKey<Item> common(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
    }
}
