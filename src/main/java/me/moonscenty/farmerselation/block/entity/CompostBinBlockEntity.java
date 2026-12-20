package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.CompostBinBlock;
import me.moonscenty.farmerselation.recipe.CompostingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import vectorwing.farmersdelight.common.registry.ModItems;

/**
 * 퇴비 상자 속 (설계 문서 9장). 넣은 것의 퇴비 값(바닐라 퇴비통 확률)을 백분율 그대로 더해 {@link #CAPACITY}가 되면 가득 찬다.
 * 가득 차면 레시피({@link CompostingRecipe})의 시간 동안 삭아 유기 퇴비가 된다. 넣은 물건 자체는 남기지 않는다.
 */
public class CompostBinBlockEntity extends BlockEntity {
    /** 가득 차는 양. 작물(65%) 25개, 씨앗(30%) 54개쯤. */
    public static final int CAPACITY = 1600;
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;

    private int amount;
    private int progress;
    /** 다 삭은 퇴비. 아직이면 빈 스택. */
    private ItemStack output = ItemStack.EMPTY;

    public CompostBinBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPOST_BIN.get(), pos, state);
    }

    /** 하나를 넣으면 차는 양. 퇴비가 될 수 없으면 0. */
    public static int value(ItemStack stack) {
        return stack.isEmpty() ? 0 : Math.max(0, Math.round(ComposterBlock.getValue(stack) * 100));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CompostBinBlockEntity bin) {
        if (state.getValue(CompostBinBlock.CONTENTS) != CompostBinBlock.Contents.FULL) {
            return;
        }
        CompostingRecipe recipe = recipe(level);
        if (recipe == null) {
            return;
        }
        if (++bin.progress >= recipe.processingTime()) {
            bin.output = recipe.result().copy();
            bin.changed();
        }
        bin.setChanged();
    }

    @Nullable
    private static CompostingRecipe recipe(@Nullable Level level) {
        return ModRecipes.first(level, ModRecipes.COMPOSTING.get(), r -> true);
    }

    /** 넣을 수 있는 개수 (많아야 count). 가득 찼으면 0. */
    public int accepts(ItemStack stack, int count) {
        int value = value(stack);
        return value == 0 || amount >= CAPACITY ? 0 : Math.min(count, (CAPACITY - amount + value - 1) / value);
    }

    /** 채운다. 들고 있는 것은 부르는 쪽에서 줄인다. 넘치는 양은 버린다. */
    public void add(ItemStack stack, int count) {
        amount = Math.min(CAPACITY, amount + value(stack) * count);
        changed();
    }

    public int getAmount() {
        return amount;
    }

    /** 삭은 정도 (0~1). 가득 차야 삭기 시작한다. */
    public float getProgressRatio() {
        CompostingRecipe recipe = recipe(level);
        return !output.isEmpty() ? 1.0F : recipe == null ? 0.0F : Math.min(1.0F, progress / (float) recipe.processingTime());
    }

    /** 다 삭은 유기 퇴비. 아직이면 빈 것. */
    public ItemStack getOutput() {
        return output;
    }

    /** 다 삭은 퇴비를 많아야 count개 꺼낸다. 다 꺼내면 상자가 빈다. */
    public ItemStack takeOut(int count) {
        ItemStack out = output.split(count);
        if (!out.isEmpty() && output.isEmpty()) {
            amount = 0;
            progress = 0;
        }
        changed();
        return out;
    }

    private CompostBinBlock.Contents contents() {
        if (!output.isEmpty()) {
            return CompostBinBlock.Contents.READY;
        }
        if (amount >= CAPACITY) {
            return CompostBinBlock.Contents.FULL;
        }
        // 조금이라도 들었으면 첫 단계부터 보인다.
        return amount == 0 ? CompostBinBlock.Contents.EMPTY : CompostBinBlock.Contents.values()[1 + amount * 3 / CAPACITY];
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            if (state.getValue(CompostBinBlock.CONTENTS) != contents()) {
                level.setBlock(worldPosition, state.setValue(CompostBinBlock.CONTENTS, contents()), Block.UPDATE_ALL);
            }
        }
    }

    /** 호퍼·파이프: 위·옆에서 퇴비거리를 넣고, 아래로 다 삭은 퇴비를 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(handler, side, slot -> slot == INPUT, slot -> slot == OUTPUT);
    }

    /** 넣는 칸은 늘 비어 보이고(바로 퇴비가 된다), 꺼내는 칸에는 다 삭은 퇴비가 보인다. */
    private final IItemHandler handler = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == OUTPUT ? getOutput() : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            int count = slot == INPUT ? accepts(stack, stack.getCount()) : 0;
            if (count == 0) {
                return stack;
            }
            if (!simulate) {
                add(stack, count);
            }
            return stack.copyWithCount(stack.getCount() - count);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != OUTPUT || amount <= 0) {
                return ItemStack.EMPTY;
            }
            return simulate ? output.copyWithCount(Math.min(amount, output.getCount())) : takeOut(amount);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && value(stack) > 0;
        }
    };

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("amount", amount);
        tag.putInt("progress", progress);
        if (!output.isEmpty()) {
            tag.put("output", output.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        amount = tag.getInt("amount");
        progress = tag.getInt("progress");
        output = ItemStack.parseOptional(registries, tag.getCompound("output"));
        if (output.isEmpty() && getBlockState().getValue(CompostBinBlock.CONTENTS) == CompostBinBlock.Contents.READY) {
            output = new ItemStack(ModItems.ORGANIC_COMPOST.get()); // 레시피 타입이 되기 전에 다 삭은 상자
        }
    }
}
