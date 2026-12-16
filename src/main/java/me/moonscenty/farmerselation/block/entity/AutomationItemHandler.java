package me.moonscenty.farmerselation.block.entity;

import java.util.function.IntPredicate;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 호퍼·파이프가 보는 장비 칸 (설계 문서 T-15). 장비 안 칸을 그대로 보여 주되 면에 따라 막는다.
 * <ul>
 *   <li>위와 옆 면: 넣기만 한다. 넣을 수 있는 칸과 아이템은 장비가 정한다 (레시피 재료, 용기 등).</li>
 *   <li>아래 면: 꺼내기만 한다. 다 된 결과물 칸만 꺼낸다. 재료는 빠지지 않는다.</li>
 *   <li>면이 없는 접근(null, 다른 모드의 내부 조회): 두 규칙을 다 따른다.</li>
 * </ul>
 * 넣고 빼기는 장비 안 칸에 그대로 맡기므로 손 조작과 같은 칸을 같은 규칙으로 바꾼다 (복제나 손실이 없다).
 */
public final class AutomationItemHandler implements IItemHandler {
    private final IItemHandler inner;
    private final boolean canInsert;
    private final boolean canExtract;
    private final IntPredicate insertSlots;
    private final IntPredicate extractSlots;

    private AutomationItemHandler(IItemHandler inner, @Nullable Direction side, IntPredicate insertSlots,
                                  IntPredicate extractSlots) {
        this.inner = inner;
        this.canInsert = side != Direction.DOWN;
        this.canExtract = side == null || side == Direction.DOWN;
        this.insertSlots = insertSlots;
        this.extractSlots = extractSlots;
    }

    /**
     * @param insertSlots 위·옆에서 넣을 수 있는 칸
     * @param extractSlots 아래에서 꺼낼 수 있는 칸 (그 순간 다 된 결과물만 참이어야 한다)
     */
    public static IItemHandler of(IItemHandler inner, @Nullable Direction side, IntPredicate insertSlots,
                                  IntPredicate extractSlots) {
        return new AutomationItemHandler(inner, side, insertSlots, extractSlots);
    }

    private boolean insertable(int slot) {
        return canInsert && insertSlots.test(slot);
    }

    @Override
    public int getSlots() {
        return inner.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return inner.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return insertable(slot) ? inner.insertItem(slot, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return canExtract && extractSlots.test(slot) ? inner.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return inner.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return insertable(slot) && inner.isItemValid(slot, stack);
    }
}
