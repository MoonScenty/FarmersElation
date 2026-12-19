package me.moonscenty.farmerselation.datagen;

import java.util.function.BiConsumer;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.world.ModStructureMaps;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.functions.SetNameFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** 구조물 상자 루트 테이블. 오버월드 구조물 상자에는 다음 구조물 탐험 지도가 가끔 든다 (설계 문서 12.5). */
record ModChestLootProvider(HolderLookup.Provider registries) implements LootTableSubProvider {
    static final ResourceKey<LootTable> VINEYARD = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.VINEYARD_CHEST);
    static final ResourceKey<LootTable> ORCHARD = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.ORCHARD_CHEST);
    static final ResourceKey<LootTable> WINDMILL = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.WINDMILL_CHEST);
    static final ResourceKey<LootTable> BAKERY = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.BAKERY_CHEST);
    static final ResourceKey<LootTable> TAVERN = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.TAVERN_CHEST);
    static final ResourceKey<LootTable> WINERY = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.WINERY_CHEST);
    static final ResourceKey<LootTable> OASIS_FARM = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.OASIS_FARM_CHEST);
    static final ResourceKey<LootTable> DRYING_YARD = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.DRYING_YARD_CHEST);
    static final ResourceKey<LootTable> SOUL_BREWERY = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.SOUL_BREWERY_CHEST);
    static final ResourceKey<LootTable> ANCIENT_GREENHOUSE =
            ResourceKey.create(Registries.LOOT_TABLE, ModStructures.ANCIENT_GREENHOUSE_CHEST);
    static final ResourceKey<LootTable> ABANDONED_NETHER_FARM =
            ResourceKey.create(Registries.LOOT_TABLE, ModStructures.ABANDONED_NETHER_FARM_CHEST);

    /** 상자마다 다음 구조물 지도를 한 장 넣을 수 있게, 지도가 있는 오버월드 구조물 상자에 지도 풀을 덧붙여 내보낸다. */
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        tables((key, builder) -> {
            for (ModStructureMaps map : ModStructureMaps.ALL) {
                if (key.location().equals(FarmersElation.id("chests/" + map.name()))) {
                    builder.withPool(nextMap(ModStructureMaps.byName(map.next())));
                }
            }
            output.accept(key, builder);
        });
    }

    /**
     * 그 구조물 탐험 지도 한 장, {@link ModStructureMaps#CHEST_CHANCE} 확률. 2단 축소, 이미 찾은 구조물은 건너뛴다
     * (바닐라 난파선 지도처럼 빈 지도에 탐험 지도 함수를 건다).
     */
    static LootPool.Builder nextMap(ModStructureMaps map) {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(ModStructureMaps.CHEST_CHANCE))
                .add(LootItem.lootTableItem(Items.MAP)
                        .apply(ExplorationMapFunction.makeExplorationMap().setDestination(map.tag())
                                .setMapDecoration(map.decoration()).setZoom((byte) 2).setSkipKnownStructures(true))
                        .apply(SetNameFunction.setName(Component.translatable(map.translationKey()), SetNameFunction.Target.ITEM_NAME)));
    }

    private void tables(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        // 포도 농장: 오버월드 포도와 그 삽목, 와인 병·코르크, 가끔 가지치기 가위. 와인은 숙성통에서 직접 담그게 둔다.
        output.accept(VINEYARD, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.RED_GRAPE.get(), 2, 6, 10))
                        .add(count(ModItems.WHITE_GRAPE.get(), 2, 6, 10))
                        .add(count(ModItems.BLACK_GRAPE.get(), 2, 5, 6))
                        .add(count(ModItems.PINK_GRAPE.get(), 2, 5, 6))
                        .add(count(ModItems.MUSCAT_GRAPE.get(), 2, 5, 6))
                        .add(count(ModItems.EMPTY_WINE_BOTTLE.get(), 1, 3, 8))
                        .add(count(ModItems.CORK.get(), 1, 4, 8))
                        .add(count(Items.BREAD, 1, 3, 5)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 2))
                        .add(cutting(ModItems.RED_GRAPE.get(), 4))
                        .add(cutting(ModItems.WHITE_GRAPE.get(), 4))
                        .add(cutting(ModItems.BLACK_GRAPE.get(), 2))
                        .add(cutting(ModItems.PINK_GRAPE.get(), 2))
                        .add(cutting(ModItems.MUSCAT_GRAPE.get(), 2))
                        .add(cutting(ModItems.GOLDEN_GRAPE.get(), 1)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModItems.PRUNING_SHEARS.get()).setWeight(1))
                        .add(net.minecraft.world.level.storage.loot.entries.EmptyLootItem.emptyItem().setWeight(3))));
        winery(output);
        // 사암 건조장: 말린 과일 위주 3~5묶음 (말린 대추야자·무화과, 생과일과 씨앗, 무화과 잼), 갈무리 1~2묶음 (강정, 설탕, 병, 꿀, 드물게 건조대).
        output.accept(DRYING_YARD, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.DRIED_DATE.get(), 2, 6, 8))
                        .add(count(ModItems.DRIED_FIG.get(), 2, 6, 8))
                        .add(count(ModItems.DATE.get(), 2, 5, 5))
                        .add(count(ModItems.FIG.get(), 2, 5, 5))
                        .add(count(ModItems.FIG_JAM.get(), 1, 2, 3))
                        .add(count(ModItems.DATE_PIT.get(), 2, 4, 3))
                        .add(count(ModItems.FIG_SEEDS.get(), 2, 4, 3)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 2))
                        .add(count(ModItems.DATE_HONEY_BAR.get(), 1, 3, 5))
                        .add(count(Items.SUGAR, 2, 5, 4))
                        .add(count(Items.GLASS_BOTTLE, 2, 4, 4))
                        .add(count(Items.HONEY_BOTTLE, 1, 2, 2))
                        .add(count(ModItems.DRYING_RACK.get(), 1, 1, 1))));
        // 오아시스 농장: 사막 작물 3~5묶음 (씨앗·수확물), 사막 작물 요리 1~2개 (말린 과일, 주스, 강정), 뼛가루.
        output.accept(OASIS_FARM, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.DATE.get(), 2, 6, 8))
                        .add(count(ModItems.DATE_PIT.get(), 2, 5, 8))
                        .add(count(ModItems.DRAGON_FRUIT.get(), 1, 4, 6))
                        .add(count(ModItems.DRAGON_FRUIT_SEEDS.get(), 2, 5, 6))
                        .add(count(ModItems.FIG.get(), 2, 5, 6))
                        .add(count(ModItems.FIG_SEEDS.get(), 2, 5, 6))
                        .add(count(ModItems.ALOE.get(), 1, 4, 6))
                        .add(count(Items.BONE_MEAL, 2, 6, 4)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 2))
                        .add(count(ModItems.DRIED_DATE.get(), 2, 6, 6))
                        .add(count(ModItems.DRIED_FIG.get(), 2, 6, 6))
                        .add(count(ModItems.DATE_HONEY_BAR.get(), 1, 3, 4))
                        .add(count(ModItems.ALOE_JUICE.get(), 1, 2, 3))
                        .add(count(ModItems.DRAGON_FRUIT_JUICE.get(), 1, 2, 3))));
        // 제과점: 재료 3~5묶음 (밀가루, FD 밀가루 반죽, 효모, 버터, 설탕, 달걀, 우유), 구운 것 2~3개 (빵, 쿠키, 파이).
        output.accept(BAKERY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.WHEAT_FLOUR.get(), 2, 6, 10))
                        .add(count(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), 1, 4, 8))
                        .add(count(ModItems.YEAST.get(), 1, 3, 6))
                        .add(count(ModItems.BUTTER.get(), 1, 3, 6))
                        .add(count(ModItems.COFFEE_BEANS.get(), 2, 4, 3))
                        .add(count(ModItems.BLACK_TEA_LEAVES.get(), 2, 4, 3))
                        .add(count(Items.SUGAR, 2, 6, 8))
                        .add(count(Items.EGG, 2, 5, 6))
                        .add(count(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), 1, 3, 4)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 3))
                        .add(count(Items.BREAD, 1, 4, 10))
                        .add(count(Items.COOKIE, 3, 8, 6))
                        .add(count(vectorwing.farmersdelight.common.registry.ModItems.HONEY_COOKIE.get(), 2, 6, 4))
                        .add(count(vectorwing.farmersdelight.common.registry.ModItems.SWEET_BERRY_COOKIE.get(), 2, 6, 4))
                        .add(count(vectorwing.farmersdelight.common.registry.ModItems.APPLE_PIE.get(), 1, 1, 2))
                        .add(count(ModItems.CHERRY_PIE.get(), 1, 1, 2))
                        .add(count(ModItems.CHERRY_PIE_SLICE.get(), 1, 3, 3))
                        .add(count(ModItems.BAGUETTE.get(), 1, 2, 4))
                        .add(count(ModItems.MILK_BREAD.get(), 1, 2, 3))
                        .add(count(ModItems.PRETZEL.get(), 2, 4, 4))
                        .add(count(ModItems.BAGEL.get(), 2, 4, 4))
                        .add(count(ModItems.MACARON.get(), 2, 5, 2))
                        .add(count(ModItems.BLUEBERRY_MUFFIN.get(), 1, 3, 3))
                        .add(count(ModItems.CREAM_PUFF.get(), 1, 3, 3))
                        .add(count(ModItems.CHOCOLATE.get(), 1, 3, 3))
                        .add(count(Items.PUMPKIN_PIE, 1, 2, 3))));
        // 선술집: 술 2~4묶음 (맥주가 흔하고 과일주와 쌀 술, 벌꿀주, 베리 와인, 스파클링 와인은 가끔), 안주 요리 1~2묶음, 술과 안주 재료 2~3묶음.
        output.accept(TAVERN, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 4))
                        .add(count(ModItems.BEER.get(), 1, 3, 8))
                        .add(count(ModItems.WHEAT_BEER.get(), 1, 2, 6))
                        .add(count(ModItems.DARK_BEER.get(), 1, 2, 5))
                        .add(count(ModItems.APPLE_CIDER.get(), 1, 2, 4))
                        .add(count(ModItems.PEAR_WINE.get(), 1, 2, 3))
                        .add(count(ModItems.PEACH_WINE.get(), 1, 2, 3))
                        .add(count(ModItems.MAKGEOLLI.get(), 1, 2, 4))
                        .add(count(ModItems.CHEONGJU.get(), 1, 2, 3))
                        .add(count(ModItems.MEAD.get(), 1, 2, 4))
                        .add(count(ModItems.BERRY_WINE.get(), 1, 2, 3))
                        .add(count(ModItems.GREEN_PLUM_WINE.get(), 1, 2, 3))
                        .add(count(ModItems.SPARKLING_WINE.get(), 1, 2, 2)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 2))
                        .add(count(ModItems.FRIED_FISH.get(), 2, 4, 8))
                        .add(count(ModItems.PAJEON.get(), 2, 4, 8))
                        .add(count(ModItems.BEER_CHEESE_SOUP.get(), 1, 1, 3))
                        .add(count(ModItems.DARK_BEER_BEEF_STEW.get(), 1, 1, 2))
                        .add(count(ModItems.CIDER_BRAISED_PORK.get(), 1, 1, 2))
                        .add(count(ModItems.PEAR_WINE_CHICKEN.get(), 1, 1, 2))
                        .add(count(ModItems.PEACH_WINE_SALMON.get(), 1, 1, 2))
                        .add(count(ModItems.MEAD_RABBIT.get(), 1, 1, 2))
                        .add(count(ModItems.BERRY_WINE_LAMB.get(), 1, 1, 2))
                        .add(count(ModItems.CHEONGJU_COD.get(), 1, 1, 2)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(2, 3))
                        .add(count(ModItems.HOPS.get(), 2, 6, 8))
                        .add(count(ModItems.HOP_SEEDS.get(), 2, 4, 5))
                        .add(count(ModItems.BARLEY.get(), 3, 8, 8))
                        .add(count(ModItems.YEAST.get(), 1, 3, 8))
                        .add(count(vectorwing.farmersdelight.common.registry.ModItems.RICE.get(), 3, 8, 6))
                        .add(count(Items.GLASS_BOTTLE, 2, 5, 6))));
        // 풍차 방앗간: 밀가루·밀·보리·씨앗·빵 3~5묶음, 옥수수 알갱이와 재밀가루는 가끔 (멀리서 온 곡물), 뼛가루.
        output.accept(WINDMILL, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.WHEAT_FLOUR.get(), 2, 6, 10))
                        .add(count(Items.WHEAT, 3, 8, 10))
                        .add(count(ModItems.BARLEY.get(), 3, 8, 8))
                        .add(count(Items.WHEAT_SEEDS, 2, 6, 6))
                        .add(count(ModItems.BARLEY_SEEDS.get(), 2, 6, 6))
                        .add(count(Items.BREAD, 1, 4, 6))
                        .add(count(ModItems.CORN_KERNELS.get(), 1, 4, 3))
                        .add(count(ModItems.ASH_FLOUR.get(), 1, 3, 1))
                        .add(count(Items.BONE_MEAL, 2, 5, 4))));
        // 과수원: 과일 3~5묶음 (가끔 그 과일로 빚은 술), 과일나무 묘목 1~2개 (올리브는 사바나 나무라 드묾), 뼛가루, 가끔 가지치기 가위.
        output.accept(ORCHARD, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(Items.APPLE, 2, 6, 10))
                        .add(count(ModItems.PEAR.get(), 2, 5, 8))
                        .add(count(ModItems.PEACH.get(), 2, 5, 8))
                        .add(count(ModItems.ORANGE.get(), 2, 5, 6))
                        .add(count(ModItems.LEMON.get(), 2, 5, 6))
                        .add(count(ModItems.CHERRY.get(), 3, 8, 6))
                        .add(count(ModItems.APPLE_CIDER.get(), 1, 2, 3))
                        .add(count(ModItems.PEAR_WINE.get(), 1, 2, 2))
                        .add(count(ModItems.PEACH_WINE.get(), 1, 2, 2))
                        .add(count(Items.BONE_MEAL, 2, 6, 6)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 2))
                        .add(count(ModItems.APPLE_SAPLING.get(), 1, 1, 4))
                        .add(count(ModItems.PEAR_SAPLING.get(), 1, 1, 3))
                        .add(count(ModItems.PEACH_SAPLING.get(), 1, 1, 3))
                        .add(count(ModItems.ORANGE_SAPLING.get(), 1, 1, 2))
                        .add(count(ModItems.LEMON_SAPLING.get(), 1, 1, 2))
                        .add(count(ModItems.CHERRY_SAPLING.get(), 1, 1, 2))
                        .add(count(ModItems.OLIVE_SAPLING.get(), 1, 1, 1)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModItems.PRUNING_SHEARS.get()).setWeight(1))
                        .add(net.minecraft.world.level.storage.loot.entries.EmptyLootItem.emptyItem().setWeight(3))));
        // 영혼 양조장: 영혼·진홍포도 병입 와인 1~3병 (보통이 흔하고 숙성은 가끔, 영혼포도 고급은 드묾), 영혼 효모, 영혼·진홍포도와 삽목,
        // 영혼 작물 수확물, 병·코르크.
        output.accept(SOUL_BREWERY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 3))
                        .add(wine(ModItems.SOUL_GRAPE.get(), WineGrade.COMMON, 8))
                        .add(wine(ModItems.CRIMSON_GRAPE.get(), WineGrade.COMMON, 4))
                        .add(wine(ModItems.SOUL_GRAPE.get(), WineGrade.AGED, 3))
                        .add(wine(ModItems.SOUL_GRAPE.get(), WineGrade.FINE, 1)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.SOUL_YEAST.get(), 1, 3, 8))
                        .add(count(ModItems.SOUL_GRAPE.get(), 2, 6, 10))
                        .add(count(ModItems.CRIMSON_GRAPE.get(), 2, 5, 5))
                        .add(count(ModItems.SOUL_CARROT.get(), 1, 4, 6))
                        .add(count(ModItems.SOUL_BERRY.get(), 1, 4, 6))
                        .add(count(ModItems.GHOST_MUSHROOM.get(), 1, 3, 4))
                        .add(count(ModItems.EMPTY_WINE_BOTTLE.get(), 2, 4, 8))
                        .add(count(ModItems.CORK.get(), 2, 6, 8)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 2))
                        .add(cutting(ModItems.SOUL_GRAPE.get(), 3))
                        .add(cutting(ModItems.CRIMSON_GRAPE.get(), 1))));
        // 버려진 네더 농장: 화산 토양 작물의 씨앗·수확물 (황금뿌리·지옥호박·용암멜론 씨앗은 드묾), 재 퇴비, 화산 소금, 가끔 용암 관개로.
        output.accept(ABANDONED_NETHER_FARM, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.FLAME_PEPPER_SEEDS.get(), 2, 5, 10))
                        .add(count(ModItems.MAGMA_TOMATO_SEEDS.get(), 2, 5, 10))
                        .add(count(ModItems.ASH_WHEAT_SEEDS.get(), 2, 5, 10))
                        .add(count(ModItems.ASH_POTATO.get(), 1, 4, 8))
                        .add(count(ModItems.BLAZE_CORN_KERNELS.get(), 1, 3, 5))
                        .add(count(ModItems.INFERNAL_DATE.get(), 1, 3, 5))
                        .add(count(ModItems.ASH_MUSHROOM.get(), 1, 3, 5))
                        .add(count(ModItems.GOLDEN_ROOT.get(), 1, 2, 2))
                        .add(count(ModItems.INFERNAL_PUMPKIN_SEEDS.get(), 1, 2, 2))
                        .add(count(ModItems.LAVA_MELON_SEEDS.get(), 1, 2, 2)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 3))
                        .add(count(ModItems.ASH_COMPOST.get(), 1, 3, 6))
                        .add(count(ModItems.VOLCANIC_SALT.get(), 2, 6, 6))
                        .add(count(ModItems.ASH_FLOUR.get(), 1, 4, 4))
                        .add(count(Items.MAGMA_BLOCK, 1, 3, 4))
                        .add(count(ModItems.LAVA_IRRIGATION_CHANNEL.get(), 1, 2, 2))));
        // 고대 온실: 엔드 작물 씨앗·수확물 (은하버섯·중력호박·별빛멜론 씨앗·수정연근·드래곤베리는 드묾), 공허·별빛 비료,
        // 코러스 퇴비, 가끔 엔드 과일나무 묘목이나 엔드 온실 유리.
        output.accept(ANCIENT_GREENHOUSE, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.CHORUS_TOMATO_SEEDS.get(), 2, 5, 10))
                        .add(count(ModItems.STARLIGHT_WHEAT_SEEDS.get(), 2, 5, 10))
                        .add(count(ModItems.ENDER_PEPPER_SEEDS.get(), 2, 4, 8))
                        .add(count(ModItems.MOONLIGHT_CARROT.get(), 1, 4, 8))
                        .add(count(ModItems.VOID_RICE.get(), 1, 4, 8))
                        .add(count(ModItems.VOID_POTATO.get(), 1, 4, 8))
                        .add(count(ModItems.STARLIGHT_STRAWBERRY_SEEDS.get(), 1, 3, 5))
                        .add(count(ModItems.MOONLIGHT_BERRY.get(), 1, 3, 5))
                        .add(count(ModItems.VOID_BERRY.get(), 1, 3, 5))
                        .add(count(ModItems.STARFLOWER_HERB.get(), 1, 3, 4))
                        .add(count(ModItems.GALAXY_MUSHROOM.get(), 1, 2, 2))
                        .add(count(ModItems.GRAVITY_PUMPKIN_SEEDS.get(), 1, 2, 2))
                        .add(count(ModItems.STARLIGHT_MELON_SEEDS.get(), 1, 2, 2))
                        .add(count(ModItems.CRYSTAL_LOTUS_ROOT.get(), 1, 2, 2))
                        .add(count(ModItems.DRAGON_BERRY.get(), 1, 1, 1)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 3))
                        .add(count(ModItems.VOID_FERTILIZER.get(), 2, 6, 8))
                        .add(count(ModItems.STARLIGHT_FERTILIZER.get(), 1, 3, 4))
                        .add(count(ModItems.CHORUS_COMPOST.get(), 1, 3, 6))
                        .add(count(Items.CHORUS_FRUIT, 2, 6, 6))
                        .add(count(ModItems.VOID_APPLE_SAPLING.get(), 1, 1, 2))
                        .add(count(ModItems.STARLIGHT_APPLE_SAPLING.get(), 1, 1, 2))
                        .add(count(ModItems.END_GREENHOUSE_GLASS.get(), 2, 6, 3))));
    }

    /** 와인 양조장: 병입 와인 1~3병 (보통 등급이 흔하고 숙성 등급이 가끔, 고급은 드묾), 양조 재료와 병·코르크, 홉과 맥주, 드물게 과일주와 쌀 술. */
    private void winery(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(WINERY, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 3))
                        .add(wine(ModItems.RED_GRAPE.get(), WineGrade.COMMON, 6))
                        .add(wine(ModItems.WHITE_GRAPE.get(), WineGrade.COMMON, 6))
                        .add(wine(ModItems.PINK_GRAPE.get(), WineGrade.COMMON, 3))
                        .add(wine(ModItems.RED_GRAPE.get(), WineGrade.AGED, 3))
                        .add(wine(ModItems.MUSCAT_GRAPE.get(), WineGrade.AGED, 2))
                        .add(wine(ModItems.BLACK_GRAPE.get(), WineGrade.FINE, 1)))
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5))
                        .add(count(ModItems.EMPTY_WINE_BOTTLE.get(), 2, 4, 10))
                        .add(count(ModItems.CORK.get(), 2, 6, 10))
                        .add(count(ModItems.YEAST.get(), 1, 3, 8))
                        .add(grapeDrink(ModItems.GRAPE_JUICE.get(), ModItems.RED_GRAPE.get(), 5))
                        .add(grapeDrink(ModItems.GRAPE_JUICE.get(), ModItems.WHITE_GRAPE.get(), 5))
                        .add(grapeDrink(ModItems.YOUNG_WINE.get(), ModItems.RED_GRAPE.get(), 3))
                        .add(count(ModItems.RED_GRAPE.get(), 2, 6, 6))
                        .add(count(ModItems.WHITE_GRAPE.get(), 2, 6, 6))
                        .add(count(ModItems.HOPS.get(), 2, 6, 6))
                        .add(count(ModItems.HOP_SEEDS.get(), 2, 4, 4))
                        .add(count(ModItems.BEER.get(), 1, 2, 4))
                        .add(count(ModItems.DARK_BEER.get(), 1, 2, 2))
                        .add(count(ModItems.WHEAT_BEER.get(), 1, 2, 3))
                        .add(count(ModItems.APPLE_CIDER.get(), 1, 2, 2))
                        .add(count(ModItems.PEAR_WINE.get(), 1, 1, 1))
                        .add(count(ModItems.PEACH_WINE.get(), 1, 1, 1))
                        .add(count(ModItems.MAKGEOLLI.get(), 1, 2, 2))
                        .add(count(ModItems.CHEONGJU.get(), 1, 1, 2))
                        .add(count(ModItems.MEAD.get(), 1, 2, 2))
                        .add(count(ModItems.BERRY_WINE.get(), 1, 2, 2))
                        .add(count(ModItems.GREEN_PLUM_WINE.get(), 1, 1, 1))
                        .add(count(ModItems.SPARKLING_WINE.get(), 1, 2, 3))));
    }

    /** 그 품종·등급의 병입 와인 한 병 (숙성 틱은 그 등급이 되는 최솟값, 오크 숙성으로 친다). */
    private static LootPoolSingletonContainer.Builder<?> wine(Item grape, WineGrade grade, int weight) {
        return LootItem.lootTableItem(ModItems.BOTTLED_WINE.get()).setWeight(weight)
                .apply(SetComponentsFunction.setComponent(ModDataComponents.GRAPE.get(), grape))
                .apply(SetComponentsFunction.setComponent(ModDataComponents.WINE_AGE.get(), grade.ticks()));
    }

    /** 그 품종의 포도즙·햇와인 한 병. */
    private static LootPoolSingletonContainer.Builder<?> grapeDrink(Item drink, Item grape, int weight) {
        return LootItem.lootTableItem(drink).setWeight(weight)
                .apply(SetComponentsFunction.setComponent(ModDataComponents.GRAPE.get(), grape));
    }

    private static LootPoolSingletonContainer.Builder<?> count(Item item, int min, int max, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
    }

    /** 그 품종 삽목 1~2개. */
    private static LootPoolSingletonContainer.Builder<?> cutting(Item grape, int weight) {
        return LootItem.lootTableItem(ModItems.GRAPE_CUTTING.get()).setWeight(weight)
                .apply(SetComponentsFunction.setComponent(ModDataComponents.GRAPE.get(), grape))
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)));
    }
}
