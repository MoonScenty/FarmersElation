package me.moonscenty.farmerselation.datagen;

import java.util.function.BiConsumer;

import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * 익은 열매 잎을 우클릭해 딸 때의 루트 테이블 (farmerselation:harvest/&lt;잎 이름&gt;).
 * 열매 수는 나무마다 다르고 (사과·오렌지 1~2개, 올리브 2~3개), 손에 든 도구의 행운 레벨마다 최대 1개 더.
 * 익은 포도 덩굴(farmerselation:harvest/&lt;덩굴 이름&gt;)은 포도 2~3개, 행운도 같다.
 * 데이터팩으로 바꿀 수 있다.
 */
record ModHarvestLootProvider(HolderLookup.Provider registries) implements LootTableSubProvider {
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            output.accept(tree.leaves().get().harvestLootTable(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(tree.fruit().get())
                            .apply(SetItemCountFunction.setCount(
                                    UniformGenerator.between(tree.minHarvest(), tree.maxHarvest())))
                            .apply(ApplyBonusCount.addUniformBonusCount(fortune, 1)))));
        }
        for (var vine : ModBlocks.GRAPE_VINES) {
            output.accept(vine.get().harvestLootTable(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(vine.get().getGrape())
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3)))
                            .apply(ApplyBonusCount.addUniformBonusCount(fortune, 1)))));
        }
    }
}
