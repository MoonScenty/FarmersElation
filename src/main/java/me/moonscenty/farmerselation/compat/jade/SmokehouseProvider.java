package me.moonscenty.farmerselation.compat.jade;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.SmokehouseBlockEntity;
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
 * Jade 정보 창: 갈고리마다 [재료] 진행률(%) 또는 "다 훈연됨".
 * 훈연할 것이 있는데 아래에 불 붙은 모닥불이 없으면 알려 준다.
 */
public enum SmokehouseProvider implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, SmokehouseProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.smokehouse. */
    public static final ResourceLocation UID = FarmersElation.id("smokehouse");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".smokehouse.progress";
    private static final String DONE_KEY = "jade." + FarmersElation.MOD_ID + ".smokehouse.done";
    private static final String NO_FIRE_KEY = "jade." + FarmersElation.MOD_ID + ".smokehouse.no_fire";
    private static final int DONE = -1;

    public record Data(List<ItemStack> items, List<Integer> percents, boolean smoked) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::items,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::percents,
                ByteBufCodecs.BOOL, Data::smoked,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        SmokehouseBlockEntity smokehouse = (SmokehouseBlockEntity) accessor.getBlockEntity();
        List<ItemStack> items = new ArrayList<>();
        List<Integer> percents = new ArrayList<>();
        for (int slot = 0; slot < SmokehouseBlockEntity.SLOTS; slot++) {
            ItemStack stack = smokehouse.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            items.add(stack.copy());
            percents.add(smokehouse.isDone(slot) ? DONE : Math.round(smokehouse.getProgressRatio(slot) * 100.0F));
        }
        return new Data(items, percents, SmokehouseBlockEntity.isSmoked(accessor.getLevel(), accessor.getPosition()));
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
        boolean smoking = false;
        for (int i = 0; i < data.items().size(); i++) {
            int percent = data.percents().get(i);
            tooltip.add(helper.smallItem(data.items().get(i)));
            if (percent == DONE) {
                tooltip.append(helper.text(Component.translatable(DONE_KEY).withStyle(ChatFormatting.GREEN)));
            } else {
                smoking = true;
                tooltip.append(helper.text(Component.translatable(PROGRESS_KEY, percent)));
            }
        }
        if (smoking && !data.smoked()) {
            tooltip.add(Component.translatable(NO_FIRE_KEY).withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
