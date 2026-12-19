package me.moonscenty.farmerselation.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.GrillBlock;
import me.moonscenty.farmerselation.recipe.GrillingRecipe;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 석쇠: 그물 위 네 칸(칸 0~3)과 숯 칸(칸 4).
 * <ul>
 *   <li>불이 붙어 있는 동안 칸마다 따로 굽는다. 석쇠 굽기 레시피가 있으면 그 시간, 없으면 바닐라 모닥불 레시피를
 *       절반 시간({@link #CAMPFIRE_SPEEDUP}배 빠르게)에 굽는다. 다 구워진 것은 타지 않고 그대로 남는다.</li>
 *   <li>숯·석탄 하나가 {@link #BURN_TIME}틱 탄다. 불이 붙어 있으면 굽는 것이 없어도 탄다. 다 타면 불이 꺼진다.</li>
 *   <li>재료를 빼면 그 칸의 진행도가 처음으로 돌아간다.</li>
 * </ul>
 * 그물 위 모습을 그리려고 내용물을 클라이언트에 보낸다 (진행도는 보내지 않는다).
 */
public class GrillBlockEntity extends BlockEntity {
    public static final int SLOTS = 4;
    public static final int FUEL = 4;
    public static final int MAX_FUEL = 16;
    /** 숯 하나가 타는 틱 수 (화로의 석탄과 같다). */
    public static final int BURN_TIME = 1600;
    public static final int CAMPFIRE_SPEEDUP = 2;

    private final ItemStackHandler inventory = new FixedItemHandler(SLOTS + 1) {
        @Override
        public int getSlotLimit(int slot) {
            return slot == FUEL ? MAX_FUEL : 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == FUEL ? isFuel(stack) : isCookable(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (slot < SLOTS) {
                progress[slot] = 0;
            }
            changed();
        }
    };
    private final int[] progress = new int[SLOTS];
    private int burnTime;

    public GrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRILL.get(), pos, state);
    }

    public static boolean isFuel(ItemStack stack) {
        return stack.is(ItemTags.COALS);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity grill) {
        if (!state.getValue(GrillBlock.LIT)) {
            return;
        }
        if (grill.burnTime <= 0) {
            if (grill.inventory.getStackInSlot(FUEL).isEmpty()) {
                level.setBlock(pos, state.setValue(GrillBlock.LIT, false), Block.UPDATE_ALL);
                return;
            }
            grill.inventory.extractItem(FUEL, 1, false);
            grill.burnTime = BURN_TIME;
        }
        grill.burnTime--;
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = grill.getItem(slot);
            Optional<Cook> cook = grill.cookFor(stack);
            if (cook.isEmpty()) {
                continue;
            }
            if (++grill.progress[slot] >= cook.get().time()) {
                grill.inventory.setStackInSlot(slot, cook.get().result()); // 진행도는 onContentsChanged에서 0이 된다
            }
        }
        grill.setChanged();
    }

    /** 굽는 결과와 걸리는 틱 수. */
    public record Cook(ItemStack result, int time) {
    }

    /** 석쇠 굽기 레시피가 먼저, 없으면 모닥불 레시피를 절반 시간에. 구울 수 없으면 비었다. */
    public Optional<Cook> cookFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        var grilling = level.getRecipeManager().getRecipeFor(ModRecipes.GRILLING.get(), input, level);
        if (grilling.isPresent()) {
            GrillingRecipe recipe = grilling.get().value();
            return Optional.of(new Cook(recipe.assemble(input, level.registryAccess()), recipe.processingTime()));
        }
        return level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, input, level)
                .map(holder -> new Cook(holder.value().assemble(input, level.registryAccess()),
                        Math.max(1, holder.value().getCookingTime() / CAMPFIRE_SPEEDUP)));
    }

    public boolean isCookable(ItemStack stack) {
        return cookFor(stack).isPresent();
    }

    public boolean isDone(int slot) {
        return !getItem(slot).isEmpty() && !isCookable(getItem(slot));
    }

    /** 구울 재료 하나를 빈 칸에 올린다. 구울 수 없거나 빈 칸이 없으면 false. */
    public boolean place(ItemStack stack) {
        if (!isCookable(stack)) {
            return false;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (getItem(slot).isEmpty()) {
                inventory.setStackInSlot(slot, stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    public boolean hasEmptySlot() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** 숯을 넣을 수 있는 만큼 넣고 남은 것을 돌려준다. */
    public ItemStack addFuel(ItemStack stack) {
        return inventory.insertItem(FUEL, stack, false);
    }

    /** 숯이 남았는지 (탄 채 남은 불씨 포함). */
    public boolean hasFuel() {
        return burnTime > 0 || !inventory.getStackInSlot(FUEL).isEmpty();
    }

    /** 다 구워진 것을 앞 칸부터 하나 꺼낸다. */
    public ItemStack takeDone() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (isDone(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 덜 구운 재료를 뒤 칸부터 하나 꺼낸다. */
    public ItemStack takeRaw() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            if (!getItem(slot).isEmpty() && !isDone(slot)) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    /** 호퍼·파이프: 위·옆으로 구울 재료(빈 칸에 하나씩)와 숯을 넣고, 아래로 다 구운 것만 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> true, slot -> slot < SLOTS && isDone(slot));
    }

    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    public ItemStack getFuel() {
        return inventory.getStackInSlot(FUEL);
    }

    public int getBurnTime() {
        return burnTime;
    }

    /** 칸의 굽기 진행률 (0~1). 다 구운 것은 1, 빈 칸은 0. */
    public float getProgressRatio(int slot) {
        if (isDone(slot)) {
            return 1.0F;
        }
        return cookFor(getItem(slot)).map(cook -> Math.min(1.0F, progress[slot] / (float) cook.time())).orElse(0.0F);
    }

    /** 부서질 때 떨굴 내용물. */
    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        for (int slot = 0; slot <= FUEL; slot++) {
            drops.add(inventory.getStackInSlot(slot).copy());
        }
        return drops;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putIntArray("progress", progress);
        tag.putInt("burn_time", burnTime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        int[] saved = tag.getIntArray("progress");
        for (int slot = 0; slot < SLOTS; slot++) {
            progress[slot] = slot < saved.length ? saved[slot] : 0;
        }
        burnTime = tag.getInt("burn_time");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("inventory", inventory.serializeNBT(registries));
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
