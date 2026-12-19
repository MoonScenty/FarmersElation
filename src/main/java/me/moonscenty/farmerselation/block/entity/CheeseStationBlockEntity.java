package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.CheeseStationBlock.Contents;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 치즈 제조대: 우유 한 양동이에 응고제(레몬즙 등, {@link #COAGULANTS} 태그)를 넣으면 {@link #CURDLE_TIME}틱 뒤 엉겨
 * 생치즈 덩이 하나가 된다. 통 모습은 블록 상태 {@link CheeseStationBlock#CONTENTS} (빈 통·우유·엉긴 치즈).
 * <ul>
 *   <li>칸 0(넣기): 늘 비어 보이는 넣기 전용 칸. 빈 통에는 우유 양동이, 우유가 찬 통에는 응고제 하나를 받는다.
 *       빈 양동이·빈 병(응고제의 남는 그릇)은 칸 2·3으로 간다 (호퍼용).</li>
 *   <li>칸 1(생치즈 덩이)·칸 2(빈 양동이)·칸 3(빈 병): 꺼내기 전용. 생치즈 덩이를 꺼내면 통이 빈다.</li>
 * </ul>
 */
public class CheeseStationBlockEntity extends BlockEntity {
    public static final TagKey<Item> COAGULANTS = ItemTags.create(FarmersElation.id("cheese_coagulants"));
    public static final int INPUT = 0;
    public static final int CHEESE = 1;
    public static final int BUCKETS = 2;
    public static final int BOTTLES = 3;
    public static final int MAX_STACK = 16;
    /** 응고제를 넣고 엉기기까지 (2분). */
    public static final int CURDLE_TIME = 2400;

    private final ItemStackHandler inventory = new FixedItemHandler(4) {
        @Override
        public int getSlotLimit(int slot) {
            return slot == CHEESE ? 1 : MAX_STACK;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && accepts(stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != INPUT || stack.isEmpty() || !accepts(stack)) {
                return stack;
            }
            ItemStack container = stack.getCraftingRemainingItem();
            if (stack.is(Items.MILK_BUCKET)) {
                container = new ItemStack(Items.BUCKET);
            }
            int returnSlot = container.is(Items.BUCKET) ? BUCKETS : BOTTLES;
            if (!container.isEmpty() && !canReturn(returnSlot, container)) {
                return stack;
            }
            if (!simulate) {
                if (stack.is(Items.MILK_BUCKET)) {
                    pourMilk();
                } else {
                    addCoagulant();
                }
                if (!container.isEmpty()) {
                    ItemStack held = getStackInSlot(returnSlot);
                    setStackInSlot(returnSlot, container.copyWithCount(held.getCount() + 1));
                }
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        protected void onContentsChanged(int slot) {
            // 생치즈 덩이를 꺼냈으면 통이 빈다.
            if (slot == CHEESE && getStackInSlot(CHEESE).isEmpty() && contents() == Contents.CURD) {
                setContents(Contents.EMPTY);
            }
            setChanged();
        }
    };
    private boolean coagulated;
    private int progress;

    public CheeseStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHEESE_STATION.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CheeseStationBlockEntity station) {
        if (!station.coagulated || state.getValue(CheeseStationBlock.CONTENTS) != Contents.MILK) {
            return;
        }
        if (++station.progress >= CURDLE_TIME) {
            station.coagulated = false;
            station.progress = 0;
            station.inventory.setStackInSlot(CHEESE, new ItemStack(ModItems.FRESH_CHEESE_WHEEL.get()));
            station.setContents(Contents.CURD);
        }
        station.setChanged();
    }

    private boolean canReturn(int slot, ItemStack container) {
        ItemStack held = inventory.getStackInSlot(slot);
        return held.isEmpty() || ItemStack.isSameItemSameComponents(held, container) && held.getCount() < MAX_STACK;
    }

    public Contents contents() {
        return getBlockState().getValue(CheeseStationBlock.CONTENTS);
    }

    private void setContents(Contents contents) {
        if (level != null && contents() != contents) {
            level.setBlock(worldPosition, getBlockState().setValue(CheeseStationBlock.CONTENTS, contents), Block.UPDATE_ALL);
        }
    }

    /** 지금 받을 수 있는 것: 빈 통에는 우유 양동이, 응고제를 아직 안 넣은 우유에는 응고제. */
    public boolean accepts(ItemStack stack) {
        return switch (contents()) {
            case EMPTY -> stack.is(Items.MILK_BUCKET);
            case MILK -> !coagulated && stack.is(COAGULANTS);
            case CURD -> false;
        };
    }

    /** 빈 통에 우유를 붓는다 (빈 양동이는 부르는 쪽이 돌려준다). */
    public boolean pourMilk() {
        if (contents() != Contents.EMPTY) {
            return false;
        }
        progress = 0;
        coagulated = false;
        setContents(Contents.MILK);
        setChanged();
        return true;
    }

    /** 우유에 응고제를 넣어 엉기기 시작한다 (남는 그릇은 부르는 쪽이 돌려준다). */
    public boolean addCoagulant() {
        if (contents() != Contents.MILK || coagulated) {
            return false;
        }
        coagulated = true;
        progress = 0;
        setChanged();
        return true;
    }

    /** 호퍼로 부은 것에서 남은 빈 양동이. */
    public ItemStack getBuckets() {
        return inventory.getStackInSlot(BUCKETS);
    }

    /** 호퍼로 부은 응고제에서 남은 빈 병. */
    public ItemStack getEmptyBottles() {
        return inventory.getStackInSlot(BOTTLES);
    }

    public boolean isCoagulated() {
        return coagulated;
    }

    /** 엉기는 진행률 (0~1). */
    public float getProgressRatio() {
        return coagulated ? Math.min(1.0F, progress / (float) CURDLE_TIME) : 0.0F;
    }

    /** 엉긴 치즈를 생치즈 덩이로 꺼낸다 (통이 빈다). 없으면 호퍼로 부은 빈 그릇을 꺼낸다. */
    public ItemStack takeOut() {
        ItemStack cheese = inventory.extractItem(CHEESE, 1, false);
        if (!cheese.isEmpty()) {
            return cheese;
        }
        ItemStack buckets = inventory.extractItem(BUCKETS, MAX_STACK, false);
        return buckets.isEmpty() ? inventory.extractItem(BOTTLES, MAX_STACK, false) : buckets;
    }

    /** 호퍼·파이프: 위·옆으로 우유 양동이와 응고제를 넣고, 아래로 생치즈 덩이와 빈 그릇을 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == INPUT, slot -> slot != INPUT);
    }

    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int slot = CHEESE; slot <= BOTTLES; slot++) {
            drops.add(inventory.getStackInSlot(slot).copy());
        }
        return drops;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putBoolean("coagulated", coagulated);
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        coagulated = tag.getBoolean("coagulated");
        progress = tag.getInt("progress");
    }
}
