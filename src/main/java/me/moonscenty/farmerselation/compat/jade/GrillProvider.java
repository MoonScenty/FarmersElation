package me.moonscenty.farmerselation.compat.jade;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrillBlock;
import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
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
 * Jade 정보 창: 남은 숯 개수, 그물 위 칸마다 [재료] 진행률(%) 또는 "다 구워짐".
 * 구울 것이 있는데 불이 꺼져 있으면 알려 준다.
 */
public enum GrillProvider implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, GrillProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.grill. */
    public static final ResourceLocation UID = FarmersElation.id("grill");
    private static final String FUEL_KEY = "jade." + FarmersElation.MOD_ID + ".grill.fuel";
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".grill.progress";
    private static final String DONE_KEY = "jade." + FarmersElation.MOD_ID + ".grill.done";
    private static final String UNLIT_KEY = "jade." + FarmersElation.MOD_ID + ".grill.unlit";
    private static final int DONE = -1;

    public record Data(List<ItemStack> items, List<Integer> percents, int fuel, boolean lit) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::items,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Data::percents,
                ByteBufCodecs.VAR_INT, Data::fuel,
                ByteBufCodecs.BOOL, Data::lit,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        GrillBlockEntity grill = (GrillBlockEntity) accessor.getBlockEntity();
        List<ItemStack> items = new ArrayList<>();
        List<Integer> percents = new ArrayList<>();
        for (int slot = 0; slot < GrillBlockEntity.SLOTS; slot++) {
            ItemStack stack = grill.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            items.add(stack.copy());
            percents.add(grill.isDone(slot) ? DONE : Math.round(grill.getProgressRatio(slot) * 100.0F));
        }
        return new Data(items, percents, grill.getFuel().getCount(), accessor.getBlockState().getValue(GrillBlock.LIT));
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
        tooltip.add(Component.translatable(FUEL_KEY, data.fuel()));
        IElementHelper helper = IElementHelper.get();
        boolean cooking = false;
        for (int i = 0; i < data.items().size(); i++) {
            int percent = data.percents().get(i);
            tooltip.add(helper.smallItem(data.items().get(i)));
            if (percent == DONE) {
                tooltip.append(helper.text(Component.translatable(DONE_KEY).withStyle(ChatFormatting.GREEN)));
            } else {
                cooking = true;
                tooltip.append(helper.text(Component.translatable(PROGRESS_KEY, percent)));
            }
        }
        if (cooking && !data.lit()) {
            tooltip.add(Component.translatable(UNLIT_KEY).withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
