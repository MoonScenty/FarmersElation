package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.SaplingPotBlock;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 묘목 화분에 심은 묘목. 자란 단계는 블록 상태({@link SaplingPotBlock#STAGE})에 있다. */
public class SaplingPotBlockEntity extends BlockEntity {
    @Nullable
    private Block sapling;

    public SaplingPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAPLING_POT.get(), pos, state);
    }

    @Nullable
    public Block getSapling() {
        return sapling;
    }

    /** 이 나무의 열매 잎. 비었으면 null. */
    @Nullable
    public FruitLeavesBlock getLeaves() {
        return sapling == null ? null : SaplingPotBlock.leavesOf(sapling);
    }

    public void setSapling(@Nullable Block sapling) {
        this.sapling = sapling;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (sapling != null) {
            tag.putString("sapling", BuiltInRegistries.BLOCK.getKey(sapling).toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("sapling"));
        sapling = id != null && tag.contains("sapling") ? BuiltInRegistries.BLOCK.getOptional(id).orElse(null) : null;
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
