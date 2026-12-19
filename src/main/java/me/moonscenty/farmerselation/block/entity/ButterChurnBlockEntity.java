package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 버터 제조기: 우유 한 양동이를 붓고 교반봉을 {@link #CHURNS}번 저으면 버터 {@link #BUTTER_PER_MILK}개가 나온다.
 * <ul>
 *   <li>칸 0(우유): 늘 비어 보이는 넣기 전용 칸. 우유 양동이를 넣으면 우유가 차고 빈 양동이는 칸 2로 간다 (호퍼용).</li>
 *   <li>칸 1(버터)·칸 2(빈 양동이): 꺼내기 전용. 버터 칸이 가득 차면 젓지 못한다.</li>
 * </ul>
 * 저은 횟수는 클라이언트에 보내, 렌더러가 저을 때마다 교반봉을 한 번 내리찍게 한다.
 */
public class ButterChurnBlockEntity extends BlockEntity {
    public static final int MILK = 0;
    public static final int BUTTER = 1;
    public static final int BUCKETS = 2;
    public static final int CHURNS = 8;
    public static final int BUTTER_PER_MILK = 2;
    public static final int MAX_STACK = 16;
    /** 교반봉이 한 번 내려갔다 올라오는 틱 수. */
    public static final int PLUNGE_TICKS = 8;

    private final ItemStackHandler inventory = new FixedItemHandler(3) {
        @Override
        public int getSlotLimit(int slot) {
            return MAX_STACK;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == MILK && stack.is(Items.MILK_BUCKET);
        }

        /** 우유 칸에 넣은 양동이는 담기지 않고 우유로 바뀐다. */
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != MILK) {
                return stack;
            }
            if (stack.isEmpty() || !stack.is(Items.MILK_BUCKET) || hasMilk()
                    || !getStackInSlot(BUCKETS).isEmpty() && getStackInSlot(BUCKETS).getCount() >= MAX_STACK) {
                return stack;
            }
            if (!simulate) {
                pour();
                ItemStack buckets = getStackInSlot(BUCKETS);
                setStackInSlot(BUCKETS, new ItemStack(Items.BUCKET, buckets.getCount() + 1));
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed();
        }
    };
    private boolean milk;
    private int churns;
    /** 클라이언트 전용: 마지막으로 저은 게임 시각 (렌더러 애니메이션). */
    private long plungeStart = Long.MIN_VALUE;

    public ButterChurnBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BUTTER_CHURN.get(), pos, state);
    }

    public boolean hasMilk() {
        return milk;
    }

    public int getChurns() {
        return churns;
    }

    /** 우유를 붓는다 (빈 양동이는 부르는 쪽이 돌려준다). 이미 차 있으면 false. */
    public boolean pour() {
        if (milk) {
            return false;
        }
        milk = true;
        churns = 0;
        changed();
        return true;
    }

    /** 버터 칸에 다 된 버터가 들어갈 자리가 있는지. */
    public boolean hasRoom() {
        return inventory.getStackInSlot(BUTTER).getCount() + BUTTER_PER_MILK <= MAX_STACK;
    }

    /** 한 번 젓는다. 우유가 없거나 버터 칸이 가득 차면 false. 다 저으면 우유가 버터가 된다. */
    public boolean churn() {
        if (!milk || !hasRoom()) {
            return false;
        }
        if (++churns >= CHURNS) {
            milk = false;
            churns = 0;
            ItemStack butter = inventory.getStackInSlot(BUTTER);
            inventory.setStackInSlot(BUTTER, new ItemStack(ModItems.BUTTER.get(), butter.getCount() + BUTTER_PER_MILK));
        }
        changed();
        return true;
    }

    /** 버터를, 없으면 빈 양동이를 한 묶음 꺼낸다. */
    public ItemStack takeOut() {
        ItemStack butter = inventory.extractItem(BUTTER, MAX_STACK, false);
        return butter.isEmpty() ? inventory.extractItem(BUCKETS, MAX_STACK, false) : butter;
    }

    /** 호퍼로 부은 우유에서 남은 빈 양동이. */
    public ItemStack getBuckets() {
        return inventory.getStackInSlot(BUCKETS);
    }

    public ItemStack getButter() {
        return inventory.getStackInSlot(BUTTER);
    }

    /** 호퍼·파이프: 위·옆으로 우유 양동이를 붓고, 아래로 버터와 빈 양동이를 꺼낸다. */
    public IItemHandler automation(@Nullable Direction side) {
        return AutomationItemHandler.of(inventory, side, slot -> slot == MILK, slot -> slot != MILK);
    }

    /** 렌더러: 교반봉이 내려간 깊이 (0~1). 저은 직후 내려갔다 올라온다. */
    public float getPlunge(float partialTick) {
        if (level == null) {
            return 0.0F;
        }
        float t = level.getGameTime() + partialTick - plungeStart;
        if (t < 0 || t > PLUNGE_TICKS) {
            return 0.0F;
        }
        return (float) Math.sin(Math.PI * t / PLUNGE_TICKS);
    }

    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> drops = NonNullList.create();
        drops.add(inventory.getStackInSlot(BUTTER).copy());
        drops.add(inventory.getStackInSlot(BUCKETS).copy());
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
        tag.putBoolean("milk", milk);
        tag.putInt("churns", churns);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int oldChurns = churns;
        boolean oldMilk = milk;
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        milk = tag.getBoolean("milk");
        churns = tag.getInt("churns");
        // 클라이언트: 저은 횟수가 늘었거나 다 저어 우유가 버터가 됐으면 교반봉을 한 번 내리찍는다.
        if (level != null && level.isClientSide && (churns > oldChurns || oldMilk && !milk)) {
            plungeStart = level.getGameTime();
        }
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
