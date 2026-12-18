package me.moonscenty.farmerselation.datagen;

import java.util.function.BiConsumer;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.world.ModStructures;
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

/** 구조물 상자 루트 테이블. */
record ModChestLootProvider(HolderLookup.Provider registries) implements LootTableSubProvider {
    static final ResourceKey<LootTable> VINEYARD = ResourceKey.create(Registries.LOOT_TABLE, ModStructures.VINEYARD_CHEST);

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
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
