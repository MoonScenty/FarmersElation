package me.moonscenty.farmerselation.block.entity;

import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 효모 배양통의 씨 효모, 먹이(설탕), 다 자란 효모 (설계 문서 5.3: 효모 생산).
 * <ul>
 *   <li>씨 효모: 갈색 버섯이나 효모 하나를 넣으면 배양이 시작된다. 거둬도 남아 계속 쓴다.</li>
 *   <li>설탕 하나는 {@link #TICKS_PER_YEAST}틱이 지나면 효모 하나가 된다. 설탕·효모는 각각 {@link #MAX}개까지.</li>
 *   <li>다 자란 효모가 가득 차면 더 자라지 않는다.</li>
 * </ul>
 * 제작대 효모(버섯+설탕+밀 → 2)보다 씨 효모만 있으면 설탕 하나로 하나씩 꾸준히 얻는 쪽이다.
 * 양은 클라이언트에 보내 렌더러가 거품 높이를 그린다.
 */
public class YeastCultivatorBlockEntity extends BlockEntity {
    public static final int MAX = 8;
    /** 설탕 하나가 효모 하나가 되는 틱 (게임 시간 2분). */
    public static final int TICKS_PER_YEAST = 2400;

    private boolean seeded;
    private int sugar;
    private int yeast;
    private int progress;

    public YeastCultivatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.YEAST_CULTIVATOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, YeastCultivatorBlockEntity cultivator) {
        if (!cultivator.isGrowing()) {
            if (cultivator.progress != 0) {
                cultivator.progress = 0;
                cultivator.setChanged();
            }
            return;
        }
        if (++cultivator.progress >= TICKS_PER_YEAST) {
            cultivator.progress = 0;
            cultivator.sugar--;
            cultivator.yeast++;
            cultivator.changed();
        } else {
            cultivator.setChanged();
        }
    }

    /** 씨 효모가 될 수 있는 것: 갈색 버섯, 효모. */
    public static boolean isStarter(ItemStack stack) {
        return stack.is(Items.BROWN_MUSHROOM) || stack.is(ModItems.YEAST.get());
    }

    public static boolean isFeed(ItemStack stack) {
        return stack.is(Items.SUGAR);
    }

    public boolean isGrowing() {
        return seeded && sugar > 0 && yeast < MAX;
    }

    public boolean canSeed(ItemStack stack) {
        return !seeded && isStarter(stack);
    }

    public void seed() {
        seeded = true;
        changed();
    }

    public boolean canFeed(ItemStack stack) {
        return seeded && isFeed(stack) && sugar < MAX;
    }

    /** 설탕을 넣을 수 있는 만큼 넣고 넣은 개수를 돌려준다. */
    public int feed(int count) {
        int added = Math.min(count, MAX - sugar);
        sugar += added;
        changed();
        return added;
    }

    /** 다 자란 효모를 모두 거둔다. 씨 효모는 남는다. */
    public ItemStack harvest() {
        if (yeast == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack harvested = new ItemStack(ModItems.YEAST.get(), yeast);
        yeast = 0;
        changed();
        return harvested;
    }

    /** 부서질 때 떨굴 것: 다 자란 효모와 씨 효모(효모 하나), 남은 설탕. */
    public NonNullList<ItemStack> getDrops() {
        return NonNullList.of(ItemStack.EMPTY,
                yeast + (seeded ? 1 : 0) > 0 ? new ItemStack(ModItems.YEAST.get(), yeast + (seeded ? 1 : 0)) : ItemStack.EMPTY,
                sugar > 0 ? new ItemStack(Items.SUGAR, sugar) : ItemStack.EMPTY);
    }

    public boolean isSeeded() {
        return seeded;
    }

    public int getSugar() {
        return sugar;
    }

    public int getYeast() {
        return yeast;
    }

    public int getProgress() {
        return progress;
    }

    /** 렌더러용 거품 높이 (0~1): 다 자란 효모와 설탕(먹이)이 많을수록 부푼다. */
    public float getFoam() {
        return Math.min(1.0F, (yeast + sugar * 0.5F) / MAX);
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
        tag.putBoolean("seeded", seeded);
        tag.putInt("sugar", sugar);
        tag.putInt("yeast", yeast);
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        seeded = tag.getBoolean("seeded");
        sugar = tag.getInt("sugar");
        yeast = tag.getInt("yeast");
        progress = tag.getInt("progress");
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
