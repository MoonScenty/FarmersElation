package me.moonscenty.farmerselation.block.entity;

import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 화덕의 내용물과 불. 굽기와 연료 계산은 바닐라 화로를 그대로 쓰고, 화면 없이 우클릭으로 넣고 꺼낸다.
 * <ul>
 *   <li>칸: 0 굽는 재료(굽는 칸), 1 연료(아궁이), 2 결과. 호퍼로 위에서 재료, 옆에서 연료를 넣고 아래로 결과를 뺄 수 있다.</li>
 *   <li>연료를 태우는 동안 LIT 상태가 켜지고, 맞는 굽기 레시피가 있으면 cookingtime 틱 뒤에 결과가 나온다.</li>
 *   <li>결과 칸이 차면 다 구운 것을 두고 기다린다. 경험치는 손으로 결과를 꺼낼 때 받는다.</li>
 *   <li>굽기가 화로보다 두 배 빠른 대신, 훈연기처럼 연료도 절반만 탄다.</li>
 * </ul>
 * 굽는 칸 안의 재료와 결과를 그리려고 내용물이 바뀔 때마다 클라이언트에 보낸다.
 */
public class BakingOvenBlockEntity extends AbstractFurnaceBlockEntity {
    public static final int INPUT = SLOT_INPUT;
    public static final int FUEL = SLOT_FUEL;
    public static final int RESULT = SLOT_RESULT;

    public BakingOvenBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BAKING_OVEN.get(), pos, state, ModRecipes.BAKING.get());
    }

    /** 바닐라 화로 틱에, 내용물이 바뀌었으면 클라이언트로 보내는 일을 더한다. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, BakingOvenBlockEntity oven) {
        int before = oven.contentsHash();
        AbstractFurnaceBlockEntity.serverTick(level, pos, state, oven);
        if (oven.contentsHash() != before) {
            oven.sync();
        }
    }

    /**
     * 호퍼가 넣을 수 있는지 (바닐라 화로 규칙 위에): 굽는 칸에는 구울 것만, 아궁이에는 연료만.
     * 화로처럼 위로는 굽는 칸, 옆으로는 아궁이, 아래로는 다 구운 것이 나온다.
     */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == INPUT) {
            return isBakeable(stack);
        }
        return super.canPlaceItem(slot, stack);
    }

    /** 굽기 레시피의 재료인지. */
    public boolean isBakeable(ItemStack stack) {
        return level != null && !stack.isEmpty() && level.getRecipeManager()
                .getRecipeFor(ModRecipes.BAKING.get(), new SingleRecipeInput(stack), level).isPresent();
    }

    /** 화덕 연료인지 (바닐라 화로 연료, 굽기 기준 연소 시간이 있는 것). */
    public boolean isOvenFuel(ItemStack stack) {
        return !stack.isEmpty() && stack.getBurnTime(ModRecipes.BAKING.get()) > 0;
    }

    /**
     * 굽는 칸이나 아궁이에 넣고 남은 것을 돌려준다. 구울 수 있는 것은 굽는 칸, 연료는 아궁이로 간다.
     * 칸에 다른 아이템이 있거나 가득 차면 그대로 돌려준다.
     */
    public ItemStack insert(ItemStack stack) {
        int slot = isBakeable(stack) ? INPUT : isOvenFuel(stack) ? FUEL : -1;
        if (slot < 0) {
            return stack;
        }
        ItemStack current = items.get(slot);
        if (current.isEmpty()) {
            int moved = Math.min(stack.getCount(), stack.getMaxStackSize());
            setItem(slot, stack.split(moved));
        } else if (ItemStack.isSameItemSameComponents(current, stack)) {
            int moved = Math.min(stack.getCount(), current.getMaxStackSize() - current.getCount());
            if (moved <= 0) {
                return stack;
            }
            current.grow(moved);
            stack.shrink(moved);
        } else {
            return stack;
        }
        setChanged();
        sync();
        return stack;
    }

    /** 다 구운 것을 꺼낸다. 꺼낸 사람이 그동안 모인 경험치를 받는다. */
    public ItemStack takeResult(Player player) {
        ItemStack taken = removeItem(RESULT, Integer.MAX_VALUE);
        if (!taken.isEmpty()) {
            taken.onCraftedBy(player.level(), player, taken.getCount());
            if (player instanceof ServerPlayer serverPlayer) {
                awardUsedRecipesAndPopExperience(serverPlayer);
            }
            sync();
        }
        return taken;
    }

    /** 굽는 재료, 없으면 연료를 통째로 꺼낸다. */
    public ItemStack takeInputOrFuel() {
        ItemStack taken = removeItem(INPUT, Integer.MAX_VALUE);
        if (taken.isEmpty()) {
            taken = removeItem(FUEL, Integer.MAX_VALUE);
        }
        if (!taken.isEmpty()) {
            sync();
        }
        return taken;
    }

    /** 굽는 진행률 (0~1). 바닐라 화로 데이터(2: 굽은 틱, 3: 다 굽는 데 드는 틱)에서 읽는다. */
    public float getCookingRatio() {
        int total = dataAccess.get(DATA_COOKING_TOTAL_TIME);
        return total <= 0 ? 0.0F : Math.min(1.0F, dataAccess.get(DATA_COOKING_PROGRESS) / (float) total);
    }

    /** 지금 타는 연료가 꺼지기까지 남은 틱. 꺼져 있으면 0. */
    public int getRemainingBurnTicks() {
        return dataAccess.get(DATA_LIT_TIME);
    }

    private int contentsHash() {
        int hash = 1;
        for (ItemStack stack : items) {
            hash = 31 * hash + (stack.isEmpty() ? 0 : stack.getItem().hashCode() * 64 + stack.getCount());
        }
        return hash;
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    protected int getBurnDuration(ItemStack fuel) {
        return super.getBurnDuration(fuel) / 2;
    }

    /** 화덕은 화면이 없다. 블록이 메뉴를 열지 않으므로 불리지 않는다. */
    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
