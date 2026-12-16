package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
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

/** Jade 정보 창: 담긴 와인 이름과 등급, 비었으면 "비어 있음". */
public enum WineGlassProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, ItemStack> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.wine_glass. */
    public static final ResourceLocation UID = FarmersElation.id("wine_glass");
    private static final String EMPTY_KEY = "jade." + FarmersElation.MOD_ID + ".wine_glass.empty";
    private static final String GRADE_KEY = "tooltip.farmerselation.wine_grade";

    @Override
    public ItemStack streamData(BlockAccessor accessor) {
        return ((WineGlassBlockEntity) accessor.getBlockEntity()).getWine().copy();
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, ItemStack> streamCodec() {
        return ItemStack.OPTIONAL_STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        ItemStack wine = decodeFromData(accessor).orElse(ItemStack.EMPTY);
        if (wine.isEmpty()) {
            tooltip.add(Component.translatable(EMPTY_KEY).withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(wine.getHoverName());
        tooltip.add(Component.translatable(GRADE_KEY, AgedWineItem.grade(wine).displayName())
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
