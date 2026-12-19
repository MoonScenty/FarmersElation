package me.moonscenty.farmerselation.block.entity;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 맥주잔에 담긴 술 한 병. 클라이언트에 보내 렌더러가 술 색과 맥주 거품을 그린다. */
public class BeerMugBlockEntity extends BlockEntity {
    /** 맥주잔에 따를 수 있는 술 (farmerselation:mug_drinks): 발효통에서 바로 떠 마시는 술. */
    public static final TagKey<Item> MUG_DRINKS = ItemTags.create(FarmersElation.id("mug_drinks"));
    /** 따르면 거품이 이는 술 (farmerselation:foamy_drinks): 맥주 셋. */
    public static final TagKey<Item> FOAMY_DRINKS = ItemTags.create(FarmersElation.id("foamy_drinks"));

    private ItemStack drink = ItemStack.EMPTY;

    public BeerMugBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BEER_MUG.get(), pos, state);
    }

    public boolean canPour(ItemStack stack) {
        return drink.isEmpty() && stack.is(MUG_DRINKS);
    }

    /** 한 병을 따른다. {@link #canPour}가 참일 때만 부른다. */
    public void pour(ItemStack stack) {
        drink = stack.copyWithCount(1);
        changed();
    }

    /** 담긴 술을 비운다 (마시거나 병에 다시 담을 때). 비어 있으면 빈 스택. */
    public ItemStack takeDrink() {
        ItemStack taken = drink;
        drink = ItemStack.EMPTY;
        if (!taken.isEmpty()) {
            changed();
        }
        return taken;
    }

    public ItemStack getDrink() {
        return drink;
    }

    public boolean isFilled() {
        return !drink.isEmpty();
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
        if (!drink.isEmpty()) {
            tag.put("drink", drink.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        drink = ItemStack.parseOptional(registries, tag.getCompound("drink"));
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
