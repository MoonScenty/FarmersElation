package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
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
import snownee.jade.api.JadeIds;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElementHelper;

/**
 * Jade 정보 창: [굽는 재료][연료] → [다 구운 것], 그 아래 진행률(%)과 남은 불 시간(초).
 * 화덕은 바닐라 화로를 이어받아 Jade의 화로 표시도 붙는데, 진행률이 없어 맷돌·반죽대와 모양이 다르다.
 * 그래서 이 표시가 그 뒤에 돌면서 화로 표시를 지우고 같은 형식으로 다시 그린다.
 */
public enum BakingOvenProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, BakingOvenProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.baking_oven. */
    public static final ResourceLocation UID = FarmersElation.id("baking_oven");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".baking_oven.progress";
    private static final String FUEL_KEY = "jade." + FarmersElation.MOD_ID + ".baking_oven.fuel";

    /** @param burnTicks 지금 타고 있는 연료가 꺼지기까지 남은 틱. 꺼져 있으면 0. */
    public record Data(ItemStack input, ItemStack fuel, ItemStack result, int percent, int burnTicks) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::input,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::fuel,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::result,
                ByteBufCodecs.VAR_INT, Data::percent,
                ByteBufCodecs.VAR_INT, Data::burnTicks,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        BakingOvenBlockEntity oven = (BakingOvenBlockEntity) accessor.getBlockEntity();
        return new Data(oven.getItem(BakingOvenBlockEntity.INPUT).copy(), oven.getItem(BakingOvenBlockEntity.FUEL).copy(),
                oven.getItem(BakingOvenBlockEntity.RESULT).copy(), Math.round(oven.getCookingRatio() * 100.0F),
                oven.getRemainingBurnTicks());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        tooltip.remove(JadeIds.MC_FURNACE);
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || (data.input().isEmpty() && data.fuel().isEmpty() && data.result().isEmpty())) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.item(data.input()));
        tooltip.append(helper.item(data.fuel()));
        tooltip.append(helper.spacer(4, 0));
        tooltip.append(helper.progress(data.percent() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
        tooltip.append(helper.item(data.result()));
        if (!data.input().isEmpty()) {
            tooltip.add(Component.translatable(PROGRESS_KEY, data.percent()));
        }
        if (data.burnTicks() > 0) {
            tooltip.add(Component.translatable(FUEL_KEY, (data.burnTicks() + 19) / 20));
        }
    }

    /** Jade 화로 표시(우선순위 기본값)보다 나중에 돌아야 그것을 지울 수 있다. */
    @Override
    public int getDefaultPriority() {
        return 5000;
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
