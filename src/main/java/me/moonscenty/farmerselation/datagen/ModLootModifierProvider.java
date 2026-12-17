package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.loot.OptionalMobDropModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

/** 바닐라 몹 루트 테이블에 이 모드의 추가 테이블을 더하는 전역 루트 수정자 (설계 문서 6.4). */
final class ModLootModifierProvider extends GlobalLootModifierProvider {
    ModLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, FarmersElation.MOD_ID);
    }

    @Override
    protected void start() {
        add("strider_meat", onDeath(EntityType.STRIDER, ModMobDropLootProvider.STRIDER));
        add("hoglin_ribs", onDeath(EntityType.HOGLIN, ModMobDropLootProvider.HOGLIN));
    }

    private static OptionalMobDropModifier onDeath(EntityType<?> entity, ResourceKey<LootTable> extra) {
        return new OptionalMobDropModifier(
                new LootItemCondition[] {LootTableIdCondition.builder(entity.getDefaultLootTable().location()).build()}, extra);
    }
}
