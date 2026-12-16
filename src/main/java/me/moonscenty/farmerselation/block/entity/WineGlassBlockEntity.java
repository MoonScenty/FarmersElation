package me.moonscenty.farmerselation.block.entity;

import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 놓아 둔 와인잔에 담긴 와인 한 잔 (설계 문서 5.4: 완성 와인은 잔에 따르고 섭취). 비었거나, 품종·숙성을 가진
 * 와인 한 잔({@link ModItems#GLASS_OF_WINE}) 하나를 담는다. 클라이언트에 보내 렌더러가 품종 색 와인을 그린다.
 */
public class WineGlassBlockEntity extends BlockEntity {
    private ItemStack wine = ItemStack.EMPTY;
    /** 플레이어가 잔째 들어 갔으면 참: 블록이 사라질 때 따로 떨구지 않는다. 저장하지 않는다. */
    private boolean pickedUp;

    public WineGlassBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINE_GLASS.get(), pos, state);
    }

    /** 잔에 따를 수 있는 와인: 품종이 있는 병입 와인, 숙성 와인. */
    public static boolean isPourable(ItemStack stack) {
        return (stack.is(ModItems.BOTTLED_WINE.get()) || stack.is(ModItems.AGED_WINE.get()))
                && stack.has(ModDataComponents.GRAPE.get());
    }

    public boolean canPour(ItemStack stack) {
        return wine.isEmpty() && isPourable(stack);
    }

    /** 한 잔 따른다. 품종과 숙성 틱, 차가움을 그대로 잇는다. {@link #canPour}가 참일 때만 부른다. */
    public void pour(ItemStack source) {
        ItemStack glass = new ItemStack(ModItems.GLASS_OF_WINE.get());
        glass.set(ModDataComponents.GRAPE.get(), source.get(ModDataComponents.GRAPE.get()));
        glass.set(ModDataComponents.WINE_AGE.get(), source.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L));
        if (source.has(ModDataComponents.CHILLED.get())) {
            glass.set(ModDataComponents.CHILLED.get(), Unit.INSTANCE);
        }
        wine = glass;
        changed();
    }

    /** 담긴 와인을 비운다 (마시거나 잔째 들 때). 비어 있으면 빈 스택. */
    public ItemStack takeWine() {
        ItemStack taken = wine;
        wine = ItemStack.EMPTY;
        if (!taken.isEmpty()) {
            changed();
        }
        return taken;
    }

    public boolean isFilled() {
        return !wine.isEmpty();
    }

    public ItemStack getWine() {
        return wine;
    }

    /** 잔째 든다: 이 잔을 아이템으로 돌려주고, 블록이 사라질 때 다시 떨구지 않게 표시한다. */
    public ItemStack pickUp() {
        ItemStack item = asItem();
        wine = ItemStack.EMPTY;
        pickedUp = true;
        return item;
    }

    /** 블록이 사라질 때 떨굴 것: 잔째 들어 갔으면 없음, 아니면 {@link #asItem()}. */
    public ItemStack getDrop() {
        return pickedUp ? ItemStack.EMPTY : asItem();
    }

    /** 이 잔을 아이템으로: 와인이 있으면 와인 한 잔, 없으면 빈 와인잔. */
    public ItemStack asItem() {
        return isFilled() ? wine.copy() : new ItemStack(ModItems.WINE_GLASS.get());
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
        if (!wine.isEmpty()) {
            tag.put("wine", wine.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        wine = ItemStack.parseOptional(registries, tag.getCompound("wine"));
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
