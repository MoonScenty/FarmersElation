package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.GrapeBasketContents;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 포도 바구니에 담긴 포도 (설계 문서 5.3: 포도 보관). 한 품종을 {@link #CAPACITY}개까지 담는다.
 * 담긴 포도는 아이템 컴포넌트로 옮겨 다닌다: 부수면 바구니 아이템에 {@link ModDataComponents#GRAPE_BASKET_CONTENTS}가
 * 붙고(전리품 표의 컴포넌트 복사), 놓으면 다시 바구니에 담긴다. 담긴 양은 클라이언트에 보내 렌더러가 포도 더미 높이를 정한다.
 */
public class GrapeBasketBlockEntity extends BlockEntity {
    /** 바구니에 담을 수 있는 포도 (품종 포도 여덟 가지). */
    public static final TagKey<Item> GRAPES = ItemTags.create(FarmersElation.id("grapes"));
    public static final int CAPACITY = 256;

    @Nullable
    private Item grape;
    private int count;

    public GrapeBasketBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRAPE_BASKET.get(), pos, state);
    }

    public static boolean isGrape(ItemStack stack) {
        return stack.is(GRAPES);
    }

    /** 이 포도를 몇 개 더 담을 수 있는지. 품종이 다르거나 포도가 아니면 0. */
    public int room(ItemStack stack) {
        if (!isGrape(stack) || count > 0 && stack.getItem() != grape) {
            return 0;
        }
        return CAPACITY - count;
    }

    /** 든 포도를 담을 수 있는 만큼 담고, 담은 개수를 돌려준다. */
    public int insert(ItemStack stack) {
        int added = Math.min(stack.getCount(), room(stack));
        if (added > 0) {
            grape = stack.getItem();
            count += added;
            changed();
        }
        return added;
    }

    /** 한 묶음(최대 64개)을 꺼낸다. 비었으면 빈 스택. */
    public ItemStack takeStack() {
        if (count == 0 || grape == null) {
            return ItemStack.EMPTY;
        }
        int taken = Math.min(count, grape.getDefaultMaxStackSize());
        ItemStack out = new ItemStack(grape, taken);
        count -= taken;
        if (count == 0) {
            grape = null;
        }
        changed();
        return out;
    }

    @Nullable
    public Item getGrape() {
        return grape;
    }

    public int getCount() {
        return count;
    }

    /** 담긴 비율 (0~1). 렌더러가 더미 높이로 쓴다. */
    public float getFill() {
        return count / (float) CAPACITY;
    }

    @Nullable
    public GrapeBasketContents contents() {
        return count > 0 && grape != null ? new GrapeBasketContents(grape, count) : null;
    }

    private void set(@Nullable GrapeBasketContents contents) {
        grape = contents == null ? null : contents.grape();
        count = contents == null ? 0 : Math.min(CAPACITY, contents.count());
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // 아이템 ↔ 블록: 놓을 때 아이템의 내용물을 받고, 부술 때(전리품 컴포넌트 복사) 내용물을 내준다.
    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        set(input.get(ModDataComponents.GRAPE_BASKET_CONTENTS.get()));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.GRAPE_BASKET_CONTENTS.get(), contents());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("grape");
        tag.remove("count");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (count > 0 && grape != null) {
            tag.putString("grape", BuiltInRegistries.ITEM.getKey(grape).toString());
            tag.putInt("count", count);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        count = tag.getInt("count");
        grape = count > 0 && tag.contains("grape")
                ? BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("grape"))) : null;
        if (grape == null) {
            count = 0;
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
