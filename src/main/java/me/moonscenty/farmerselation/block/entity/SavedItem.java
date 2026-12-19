package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** 이름으로 저장한 아이템을 읽는다. */
final class SavedItem {
    private SavedItem() {
    }

    /** 없거나, 이름이 깨졌거나, 지워진 모드의 아이템이면 null (예외를 내면 블록 엔티티가 통째로 사라진다). */
    @Nullable
    static Item read(CompoundTag tag, String key) {
        ResourceLocation id = tag.contains(key) ? ResourceLocation.tryParse(tag.getString(key)) : null;
        return id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
    }
}
