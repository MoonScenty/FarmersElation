package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/**
 * Jade 정보 창: [통의 재료] [주둥이 앞 용기] → [다 짠 것], 그 아래 "진행률: 50% (2/4번)".
 * 짤 수 있는데 용기만 없으면 빨간 글씨로 알려 준다. 절구와 같은 형식에 용기 칸이 더 있다.
 */
public enum FoodPressProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, FoodPressProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.food_press. */
    public static final ResourceLocation UID = FarmersElation.id("food_press");
    /** 진행률 줄의 번역 키. 값은 퍼센트, 돌린 횟수, 필요한 횟수. */
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".food_press.progress";
    private static final String NO_CONTAINER_KEY = "jade." + FarmersElation.MOD_ID + ".food_press.no_container";

    /**
     * @param turns            지금 맞는 레시피의 돌리는 횟수. 맞는 레시피가 없으면 0.
     * @param missingContainer 짤 수 있는데 받을 용기만 없다.
     */
    public record Data(ItemStack input, ItemStack container, ItemStack output, int progress, int turns,
                       boolean missingContainer) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::input,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::container,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::output,
                ByteBufCodecs.VAR_INT, Data::progress,
                ByteBufCodecs.VAR_INT, Data::turns,
                ByteBufCodecs.BOOL, Data::missingContainer,
                Data::new);

        int percent() {
            return turns <= 0 ? 0 : Math.round(Math.min(1.0F, progress / (float) turns) * 100.0F);
        }

        boolean isEmpty() {
            return input.isEmpty() && container.isEmpty() && output.isEmpty();
        }
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        FoodPressBlockEntity press = (FoodPressBlockEntity) accessor.getBlockEntity();
        return new Data(press.getInput().copy(), press.getContainer().copy(), press.getOutput().copy(),
                press.getProgress(), press.getRequiredTurns(), press.isMissingContainer());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || data.isEmpty()) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.item(data.input()));
        if (!data.container().isEmpty()) {
            tooltip.append(helper.item(data.container()));
        }
        tooltip.append(helper.spacer(4, 0));
        tooltip.append(helper.progress(data.percent() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
        tooltip.append(helper.item(data.output()));
        if (data.turns() > 0) {
            tooltip.add(Component.translatable(PROGRESS_KEY, data.percent(), data.progress(), data.turns()));
        }
        if (data.missingContainer()) {
            tooltip.add(Component.translatable(NO_CONTAINER_KEY).withStyle(ChatFormatting.RED));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
