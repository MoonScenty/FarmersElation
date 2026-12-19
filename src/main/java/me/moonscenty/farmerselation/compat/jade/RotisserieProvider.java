package me.moonscenty.farmerselation.compat.jade;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.RotisserieBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/**
 * Jade 정보 창: 꼬챙이 칸마다 [재료] 진행률(%) 또는 "다 구워짐".
 * 구울 것이 있는데 아래에 열원이 없으면 알려 준다.
 */
public enum RotisserieProvider implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, RotisserieProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.rotisserie. */
    public static final ResourceLocation UID = FarmersElation.id("rotisserie");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".rotisserie.progress";
    private static final String DONE_KEY = "jade." + FarmersElation.MOD_ID + ".rotisserie.done";
    private static final String NO_FIRE_KEY = "jade." + FarmersElation.MOD_ID + ".rotisserie.no_fire";
    private static final int DONE = -1;

    public record Data(List<ItemStack> items, List<Integer> percents, boolean heated) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::items,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::percents,
                ByteBufCodecs.BOOL, Data::heated,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        RotisserieBlockEntity rotisserie = (RotisserieBlockEntity) accessor.getBlockEntity();
        List<ItemStack> items = new ArrayList<>();
        List<Integer> percents = new ArrayList<>();
        for (int slot = 0; slot < RotisserieBlockEntity.SLOTS; slot++) {
            ItemStack stack = rotisserie.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            items.add(stack.copy());
            percents.add(rotisserie.isDone(slot) ? DONE : Math.round(rotisserie.getProgressRatio(slot) * 100.0F));
        }
        return new Data(items, percents, rotisserie.isHeated(accessor.getLevel(), accessor.getPosition()));
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        boolean roasting = false;
        for (int i = 0; i < data.items().size(); i++) {
            int percent = data.percents().get(i);
            tooltip.add(helper.smallItem(data.items().get(i)));
            if (percent == DONE) {
                tooltip.append(helper.text(Component.translatable(DONE_KEY).withStyle(ChatFormatting.GREEN)));
            } else {
                roasting = true;
                tooltip.append(helper.text(Component.translatable(PROGRESS_KEY, percent)));
            }
        }
        if (roasting && !data.heated()) {
            tooltip.add(Component.translatable(NO_FIRE_KEY).withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
