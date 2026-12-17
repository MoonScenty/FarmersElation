package me.moonscenty.farmerselation.datagen;

import java.util.function.BiConsumer;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * 선택적 몹 드롭이 굴리는 추가 루트 테이블 (설계 문서 6.4). 바닐라 테이블은 건드리지 않고,
 * {@link ModLootModifierProvider}의 수정자가 이 테이블을 바닐라 드롭에 더한다.
 */
record ModMobDropLootProvider(HolderLookup.Provider registries) implements LootTableSubProvider {
    /** 스트라이더: 스트라이더 고기 1~2 (약탈 +0~1). 스트라이더는 불에 타지 않아 익은 고기로 떨어지는 일은 없다. */
    static final ResourceKey<LootTable> STRIDER = key("entities/strider_meat");
    /** 호글린: 호글린 갈비 1 (약탈 +0~1). */
    static final ResourceKey<LootTable> HOGLIN = key("entities/hoglin_ribs");

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, FarmersElation.id(path));
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(STRIDER, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.RAW_STRIDER.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1))))));
        output.accept(HOGLIN, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ModItems.HOGLIN_RIBS.get())
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(registries, UniformGenerator.between(0, 1))))));
    }
}
