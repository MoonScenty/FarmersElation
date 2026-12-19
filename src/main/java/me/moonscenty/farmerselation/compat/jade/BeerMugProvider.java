package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;

/** Jade 정보 창: 담긴 술 이름, 비었으면 "비어 있음". */
public enum BeerMugProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, ItemStack> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.beer_mug. */
    public static final ResourceLocation UID = FarmersElation.id("beer_mug");
    private static final String EMPTY_KEY = "jade." + FarmersElation.MOD_ID + ".beer_mug.empty";

    @Override
    public ItemStack streamData(BlockAccessor accessor) {
        return ((BeerMugBlockEntity) accessor.getBlockEntity()).getDrink().copy();
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ItemStack> streamCodec() {
        return ItemStack.OPTIONAL_STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        ItemStack drink = decodeFromData(accessor).orElse(ItemStack.EMPTY);
        tooltip.add(drink.isEmpty()
                ? Component.translatable(EMPTY_KEY).withStyle(ChatFormatting.GRAY)
                : drink.getHoverName());
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
