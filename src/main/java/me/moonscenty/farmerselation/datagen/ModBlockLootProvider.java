package me.moonscenty.farmerselation.datagen;

import java.util.Set;

import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.ItemAbilities;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.PieBlock;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.neoforged.neoforge.common.loot.CanItemPerformAbility;

/**
 * 작물: 다 자라면 수확물 1개 + 씨앗(행운 적용), 덜 자라면 씨앗 1개. 바닐라 밀·사탕무와 같다.
 * 옥수수: 같은 드롭을 아랫칸에서만 굴린다. 한 칸이 부서지면 남은 칸도 드롭과 함께 부서지므로,
 * 조건이 없으면 두 번 떨어진다 (바닐라 키 큰 풀·해바라기도 같은 이유로 half=lower 조건을 건다).
 * 야생 작물: 가위로 캐면 블록 그대로, 아니면 씨앗(행운 적용). Farmer's Delight 야생 작물과 같다.
 */
final class ModBlockLootProvider extends BlockLootSubProvider {
    ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        for (CropSet set : CropSet.ALL) {
            Block crop = set.crop().get();
            if (crop instanceof TallCropBlock) {
                add(crop, tallCropDrops(crop, set.product().get(), set.seed().get()));
            } else {
                add(crop, createCropDrops(crop, set.product().get(), set.seed().get(),
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE))));
            }

            add(set.wild().get(), wildCropDrops(set.wild().get(), set.seed().get()));
        }

        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            add(tree.leaves().get(), fruitLeavesDrops(tree));
            dropSelf(tree.sapling().get());
        }
        // 계피나무: 잎에서 묘목이 나온다. 바닐라 덩굴은 꼬투리 하나, 다 자랐으면 하나 더.
        dropSelf(ModBlocks.CINNAMON_LOG.get());
        dropSelf(ModBlocks.STRIPPED_CINNAMON_LOG.get());
        dropSelf(ModBlocks.CINNAMON_SAPLING.get());
        add(ModBlocks.CINNAMON_LEAVES.get(), block -> createLeavesDrops(block, ModBlocks.CINNAMON_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(ModBlocks.VANILLA_VINE.get(), block -> LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(ModItems.VANILLA_POD.get())
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(me.moonscenty.farmerselation.block.VanillaVineBlock.AGE,
                                                        me.moonscenty.farmerselation.block.VanillaVineBlock.MAX_AGE))))))));
        // 수정나무: 원목은 그대로, 바탕 잎은 가위·섬세한 손길로만 (묘목은 열매 잎에서 나온다), 아니면 가끔 막대기.
        dropSelf(ModBlocks.CRYSTAL_LOG.get());
        for (var block : java.util.List.of(ModBlocks.CRYSTAL_WOOD, ModBlocks.STRIPPED_CRYSTAL_LOG, ModBlocks.STRIPPED_CRYSTAL_WOOD,
                ModBlocks.CRYSTAL_PLANKS, ModBlocks.CRYSTAL_STAIRS, ModBlocks.CRYSTAL_FENCE, ModBlocks.CRYSTAL_FENCE_GATE,
                ModBlocks.CRYSTAL_TRAPDOOR, ModBlocks.CRYSTAL_PRESSURE_PLATE, ModBlocks.CRYSTAL_BUTTON,
                ModBlocks.CRYSTAL_SIGN, ModBlocks.CRYSTAL_HANGING_SIGN)) {
            dropSelf(block.get());
        }
        add(ModBlocks.CRYSTAL_SLAB.get(), this::createSlabItemTable);
        add(ModBlocks.CRYSTAL_DOOR.get(), this::createDoorTable);
        // 엔더 벌통은 그대로 (선반의 병은 블록이 부서질 때 따로 떨어진다).
        dropSelf(ModBlocks.ENDER_HIVE.get());
        add(ModBlocks.CRYSTAL_LEAVES.get(), block -> createSilkTouchOrShearsDispatchTable(block, applyExplosionDecay(block,
                LootItem.lootTableItem(Items.STICK)
                        .apply(SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(1.0F, 2.0F))))
                .when(net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance(0.02F))));

        dropSelf(ModBlocks.MILLSTONE.get());
        dropSelf(ModBlocks.KNEADING_BOARD.get());
        dropSelf(ModBlocks.GRAPE_TRELLIS.get());
        dropSelf(ModBlocks.IRON_TRELLIS.get());
        for (var vine : ModBlocks.GRAPE_VINES) {
            add(vine.get(), grapeVineDrops(vine.get()));
        }
        for (GrapeBushSet set : GrapeBushSet.ALL) {
            add(set.bush().get(), wildCropDrops(set.bush().get(), set.grape().get()));
        }
        dropSelf(ModBlocks.BAKING_OVEN.get());
        dropSelf(ModBlocks.STEAMER.get());
        dropSelf(ModBlocks.DRYING_RACK.get());
        dropSelf(ModBlocks.DATE_BUNCH.get());
        dropSelf(ModBlocks.DRIED_FIG_STRING.get());
        dropSelf(ModBlocks.GARLIC_BRAID.get());
        dropSelf(ModBlocks.CHILI_PEPPER_STRING.get());
        dropSelf(ModBlocks.CORN_BUNCH.get());
        dropSelf(ModBlocks.DRIED_HOPS_BUNCH.get());
        dropSelf(ModBlocks.FLAME_PEPPER_STRING.get());
        dropSelf(ModBlocks.BLUE_FLAME_PEPPER_STRING.get());
        dropSelf(ModBlocks.ASH_WHEAT_BUNCH.get());
        dropSelf(ModBlocks.ENDER_PEPPER_STRING.get());
        dropSelf(ModBlocks.GALAXY_MUSHROOM_STRING.get());
        dropSelf(ModBlocks.STARLIGHT_WHEAT_BUNCH.get());
        dropPottedContents(ModBlocks.POTTED_ALOE.get());
        ModBlocks.POTTED_SAPLINGS.values().forEach(potted -> dropPottedContents(potted.get()));
        dropSelf(ModBlocks.SAPLING_POT.get());
        dropSelf(ModBlocks.LARGE_POT.get());
        dropSelf(ModBlocks.MORTAR.get());
        dropSelf(ModBlocks.FOOD_PRESS.get());
        dropSelf(ModBlocks.DEEP_FRYER.get());
        dropSelf(ModBlocks.FERMENTATION_VAT.get());
        dropSelf(ModBlocks.OAK_AGING_BARREL.get());
        dropSelf(ModBlocks.BIRCH_AGING_BARREL.get());
        dropSelf(ModBlocks.DARK_OAK_AGING_BARREL.get());
        dropSelf(ModBlocks.CRIMSON_AGING_BARREL.get());
        dropSelf(ModBlocks.WARPED_AGING_BARREL.get());
        dropSelf(ModBlocks.CRYSTAL_AGING_BARREL.get());
        dropSelf(ModBlocks.BOTTLING_STATION.get());
        dropSelf(ModBlocks.WINE_RACK.get());
        dropSelf(ModBlocks.SEASONING_SHELF.get());
        dropSelf(ModBlocks.SERVING_PLATE.get());
        dropSelf(ModBlocks.WINE_COOLER.get());
        // 포도 바구니는 담긴 포도째 떨군다 (블록 엔티티의 내용물 컴포넌트를 아이템에 복사).
        add(ModBlocks.GRAPE_BASKET.get(), block -> createSingleItemTable(block)
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ModDataComponents.GRAPE_BASKET_CONTENTS.get())));
        // 농산물 바구니도 담긴 것째 떨군다.
        add(ModBlocks.PRODUCE_BASKET.get(), block -> createSingleItemTable(block)
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(net.minecraft.core.component.DataComponents.CONTAINER)));
        // 와인잔은 블록이 담긴 그대로(와인 한 잔이나 빈 잔) 떨군다 (WineGlassBlock#onRemove).
        add(ModBlocks.WINE_GLASS.get(), noDrop());
        dropSelf(ModBlocks.BEER_MUG.get());
        // FD 파이처럼 부수면 남는 것이 없다 (떠먹거나 칼로 잘라 가져간다).
        add(ModBlocks.CHERRY_PIE.get(), noDrop());
        add(ModBlocks.SOUL_BERRY_PIE.get(), noDrop());
        add(ModBlocks.STARLIGHT_BERRY_PIE.get(), noDrop());
        add(ModBlocks.GALAXY_CAKE.get(), noDrop());
        add(ModBlocks.CRIMSON_APPLE_PIE.get(), noDrop());
        // 줄기 작물: 바닐라 호박·수박과 같다. 지옥호박은 그대로, 용암멜론은 조각 3~7 (행운, 9개까지), 줄기는 씨앗.
        dropSelf(ModBlocks.INFERNAL_PUMPKIN.get());
        add(ModBlocks.LAVA_MELON.get(), block -> createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                LootItem.lootTableItem(ModItems.LAVA_MELON_SLICE.get())
                        .apply(SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(3.0F, 7.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))
                        .apply(net.minecraft.world.level.storage.loot.functions.LimitCount.limitCount(
                                net.minecraft.world.level.storage.loot.IntRange.upperBound(9))))));
        add(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), block -> createStemDrops(block, ModItems.INFERNAL_PUMPKIN_SEEDS.get()));
        add(ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get(), block -> createAttachedStemDrops(block, ModItems.INFERNAL_PUMPKIN_SEEDS.get()));
        add(ModBlocks.LAVA_MELON_STEM.get(), block -> createStemDrops(block, ModItems.LAVA_MELON_SEEDS.get()));
        add(ModBlocks.ATTACHED_LAVA_MELON_STEM.get(), block -> createAttachedStemDrops(block, ModItems.LAVA_MELON_SEEDS.get()));
        // 머스크멜론: 바닐라 수박과 같다.
        add(ModBlocks.MUSKMELON.get(), block -> createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                LootItem.lootTableItem(ModItems.MUSKMELON_SLICE.get())
                        .apply(SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(3.0F, 7.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))
                        .apply(net.minecraft.world.level.storage.loot.functions.LimitCount.limitCount(
                                net.minecraft.world.level.storage.loot.IntRange.upperBound(9))))));
        add(ModBlocks.MUSKMELON_STEM.get(), block -> createStemDrops(block, ModItems.MUSKMELON_SEEDS.get()));
        add(ModBlocks.ATTACHED_MUSKMELON_STEM.get(), block -> createAttachedStemDrops(block, ModItems.MUSKMELON_SEEDS.get()));
        // 엔드 줄기 작물: 중력호박은 그대로, 별빛멜론은 조각 3~7.
        dropSelf(ModBlocks.GRAVITY_PUMPKIN.get());
        add(ModBlocks.STARLIGHT_MELON.get(), block -> createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                LootItem.lootTableItem(ModItems.STARLIGHT_MELON_SLICE.get())
                        .apply(SetItemCountFunction.setCount(net.minecraft.world.level.storage.loot.providers.number.UniformGenerator.between(3.0F, 7.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)))
                        .apply(net.minecraft.world.level.storage.loot.functions.LimitCount.limitCount(
                                net.minecraft.world.level.storage.loot.IntRange.upperBound(9))))));
        add(ModBlocks.GRAVITY_PUMPKIN_STEM.get(), block -> createStemDrops(block, ModItems.GRAVITY_PUMPKIN_SEEDS.get()));
        add(ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(), block -> createAttachedStemDrops(block, ModItems.GRAVITY_PUMPKIN_SEEDS.get()));
        add(ModBlocks.STARLIGHT_MELON_STEM.get(), block -> createStemDrops(block, ModItems.STARLIGHT_MELON_SEEDS.get()));
        add(ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get(), block -> createAttachedStemDrops(block, ModItems.STARLIGHT_MELON_SEEDS.get()));
        dropSelf(ModBlocks.YEAST_CULTIVATOR.get());
        // 화산 토양은 경작지가 흙을 떨구듯 현무암을 떨군다.
        dropOther(ModBlocks.VOLCANIC_SOIL.get(), Blocks.BASALT);
        dropOther(ModBlocks.END_SOIL.get(), Blocks.END_STONE);
        // 엔드 흙 (설계 문서 7.2): 경작지는 갈기 전 돌, 비옥한 엔드 돌·퇴비·등불은 그대로.
        dropOther(ModBlocks.RICH_END_SOIL.get(), ModBlocks.RICH_END_STONE.get());
        dropOther(ModBlocks.VOID_FARMLAND.get(), Blocks.END_STONE);
        dropOther(ModBlocks.STARLIGHT_FARMLAND.get(), Blocks.END_STONE);
        dropSelf(ModBlocks.RICH_END_STONE.get());
        dropSelf(ModBlocks.CHORUS_COMPOST.get());
        dropSelf(ModBlocks.STARLIGHT_LANTERN.get());
        // 네더 흙: 비옥한 화산 토양은 비옥한 현무암, 나일리움 경작지는 나일리움처럼 네더랙이 나온다.
        dropOther(ModBlocks.RICH_VOLCANIC_SOIL.get(), ModBlocks.RICH_BASALT.get());
        dropOther(ModBlocks.CRIMSON_FARMLAND.get(), Blocks.NETHERRACK);
        dropOther(ModBlocks.WARPED_FARMLAND.get(), Blocks.NETHERRACK);
        dropSelf(ModBlocks.RICH_BASALT.get());
        dropSelf(ModBlocks.RICH_SOUL_SOIL.get());
        dropSelf(ModBlocks.ASH_COMPOST.get());
        // 결정은 빈 채로 떨어진다 (충전은 사라진다).
        dropSelf(ModBlocks.END_ENERGY_CRYSTAL.get());
        // 온실 유리는 바닐라 유리와 달리 그냥 부숴도 나온다 (차원 재료로 만든 것이라).
        dropSelf(ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        dropSelf(ModBlocks.END_GREENHOUSE_GLASS.get());
        // 관개로와 수로는 빈 채로 떨어진다 (담긴 용암과 물은 가마솥처럼 사라진다).
        dropSelf(ModBlocks.LAVA_IRRIGATION_CHANNEL.get());
        dropSelf(ModBlocks.IRRIGATION_CHANNEL.get());
        for (StorageBlockSet set : StorageBlockSet.ALL) {
            dropSelf(set.block().get());
        }
        dropSelf(ModBlocks.FERTILIZER_SPREADER.get());
        dropSelf(ModBlocks.COMPOST_BIN.get());
        dropSelf(ModBlocks.SPRINKLER.get());
        add(ModBlocks.SCARECROW.get(), this::createDoorTable);
        dropSelf(ModBlocks.FERMENTATION_JAR.get());
        dropSelf(ModBlocks.GRILL.get());
        dropSelf(ModBlocks.SMOKEHOUSE.get());
        dropSelf(ModBlocks.ROTISSERIE.get());
        dropSelf(ModBlocks.BUTTER_CHURN.get());
        dropSelf(ModBlocks.CHEESE_STATION.get());
        dropSelf(ModBlocks.AGING_RACK.get());
        dropSelf(ModBlocks.FRESH_CHEESE_WHEEL.get());
        dropSelf(ModBlocks.PRESERVING_JAR.get());
        dropSelf(ModBlocks.PASTA_MAKER.get());
        slicedFood(ModBlocks.AGED_CHEESE_WHEEL.get(), ModItems.CHEESE_SLICE.get());
        slicedFood(ModBlocks.CHEESE_PIZZA.get(), ModItems.CHEESE_PIZZA_SLICE.get());
        slicedFood(ModBlocks.MUSHROOM_PIZZA.get(), ModItems.MUSHROOM_PIZZA_SLICE.get());
        slicedFood(ModBlocks.MARGHERITA_PIZZA.get(), ModItems.MARGHERITA_PIZZA_SLICE.get());
        slicedFood(ModBlocks.HAWAIIAN_PIZZA.get(), ModItems.HAWAIIAN_PIZZA_SLICE.get());
        slicedFood(ModBlocks.SMOKED_MEAT_PIZZA.get(), ModItems.SMOKED_MEAT_PIZZA_SLICE.get());
        // 연회 음식: FD 연회 블록처럼 다 찬 채로 부수면 그대로, 떠 간 뒤에는 담았던 그릇만 나온다.
        bowlFeast(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get());
        bowlFeast(ModBlocks.SEAFOOD_PLATTER_BLOCK.get());
        bowlFeast(ModBlocks.ROAST_PIG_BLOCK.get());
        // 치즈 플래터: 다 찬 채로 부수면 그대로, 집어 가기 시작했으면 남은 것도 판도 나오지 않는다 (판은 제작 재료인 반 블록이라 종류를 모른다).
        Block platter = ModBlocks.CHEESE_PLATTER_BLOCK.get();
        add(platter, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(platter)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(FeastBlock.SERVINGS, 4)))
                .add(LootItem.lootTableItem(platter))));
    }

    /** 그릇으로 떠 가는 연회 블록: 다 찬 채 부수면 그대로, 떠 가기 시작했으면 그릇 하나. */
    private void bowlFeast(Block feast) {
        LootItemCondition.Builder full = LootItemBlockStatePropertyCondition.hasBlockStateProperties(feast)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(FeastBlock.SERVINGS, 4));
        add(feast, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).when(full).add(LootItem.lootTableItem(feast)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).when(full.invert())
                        .add(LootItem.lootTableItem(Items.BOWL))));
    }

    /** 칼로 잘라 먹는 블록(숙성 치즈 덩이, 피자): 자르지 않은 채 부수면 그대로, 자르기 시작했으면 남은 조각 수만큼 조각. */
    private void slicedFood(Block block, Item slice) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        for (int bites = 0; bites < 4; bites++) {
            LootItemCondition.Builder at = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                    .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(PieBlock.BITES, bites));
            pool.add(bites == 0 ? LootItem.lootTableItem(block).when(at)
                    : LootItem.lootTableItem(slice).when(at)
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4 - bites))));
        }
        add(block, LootTable.lootTable().withPool(pool));
    }

    /** createCropDrops와 같은 드롭을 아랫칸에서만. */
    private LootTable.Builder tallCropDrops(Block crop, Item product, Item seed) {
        Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        LootItemCondition.Builder lower = LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(TallCropBlock.HALF, DoubleBlockHalf.LOWER));
        LootItemCondition.Builder matureLower = LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(TallCropBlock.HALF, DoubleBlockHalf.LOWER)
                        .hasProperty(TallCropBlock.AGE, TallCropBlock.MAX_AGE));
        return applyExplosionDecay(crop, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(lower)
                        .add(LootItem.lootTableItem(product).when(matureLower).otherwise(LootItem.lootTableItem(seed))))
                .withPool(LootPool.lootPool()
                        .when(matureLower)
                        .add(LootItem.lootTableItem(seed)
                                .apply(ApplyBonusCount.addBonusBinomialDistributionCount(fortune, 0.5714286F, 3)))));
    }

    /**
     * 바닐라 참나무 잎과 같은 드롭(가위·섬세한 손길이면 잎 그대로, 아니면 묘목 1/20과 막대기)에,
     * 익은 잎을 그냥 부수면 열매 1개가 더 떨어진다. 수확(우클릭)보다 적게 주어 수확을 쓰게 한다.
     */
    private LootTable.Builder fruitLeavesDrops(FruitTreeSet tree) {
        FruitLeavesBlock leaves = tree.leaves().get();
        return createLeavesDrops(leaves, tree.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(HAS_SHEARS.or(hasSilkTouch()).invert())
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(leaves)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(FruitLeavesBlock.AGE, FruitLeavesBlock.MAX_AGE)))
                        .add(applyExplosionCondition(leaves, LootItem.lootTableItem(tree.fruit().get()))));
    }

    /** 포도 덩굴: 감겨 있던 지지대는 늘 돌려주고, 익었으면 포도 1개. 송이는 우클릭으로 따는 편이 더 많다. */
    private LootTable.Builder grapeVineDrops(GrapeVineBlock vine) {
        return LootTable.lootTable()
                .withPool(applyExplosionCondition(vine, LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ModBlocks.GRAPE_TRELLIS.get()).when(onIron(vine, false)))
                        .add(LootItem.lootTableItem(ModBlocks.IRON_TRELLIS.get()).when(onIron(vine, true)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(vine)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE)))
                        .add(applyExplosionCondition(vine, LootItem.lootTableItem(vine.getGrape()))));
    }

    private static LootItemBlockStatePropertyCondition.Builder onIron(GrapeVineBlock vine, boolean iron) {
        return LootItemBlockStatePropertyCondition.hasBlockStateProperties(vine)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(GrapeVineBlock.IRON, iron));
    }

    private LootTable.Builder wildCropDrops(Block wild, Item seed) {
        Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        // 바닐라 가위만 보는 HAS_SHEARS 대신, FD처럼 가위 기능(shears_harvest)이 있는 도구를 모두 인정한다.
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(wild)
                        .when(CanItemPerformAbility.canItemPerformAbility(ItemAbilities.SHEARS_HARVEST))
                        .otherwise(applyExplosionDecay(wild, LootItem.lootTableItem(seed)
                                .apply(ApplyBonusCount.addUniformBonusCount(fortune, 2))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(Holder::value).toList();
    }
}
