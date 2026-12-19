package me.moonscenty.farmerselation.block.entity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 칸 수가 바뀌지 않는 장비 보관함. 기본 ItemStackHandler는 저장된 칸 수를 그대로 따르므로,
 * 칸을 늘린 새 버전에서 옛 월드를 열면 없는 칸을 읽다가 게임이 멈춘다. 여기서는 늘 지금 칸 수를 쓴다.
 */
public class FixedItemHandler extends ItemStackHandler {
    public FixedItemHandler(int slots) {
        super(slots);
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        CompoundTag withoutSize = tag.copy();
        withoutSize.remove("Size");
        super.deserializeNBT(registries, withoutSize);
    }
}
