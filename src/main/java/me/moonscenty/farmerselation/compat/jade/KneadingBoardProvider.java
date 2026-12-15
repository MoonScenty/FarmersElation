package me.moonscenty.farmerselation.compat.jade;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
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
 * Jade 정보 창: [판 위 재료들] → [다 된 반죽], 그 아래 진행률(%)과 반죽 횟수.
 * 맷돌과 같이 서버가 바라보는 플레이어에게 최신 값을 보내 준다.
 */
public enum KneadingBoardProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, KneadingBoardProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.kneading_board. */
    public static final ResourceLocation UID = FarmersElation.id("kneading_board");
    /** 진행률 줄의 번역 키. 값은 퍼센트, 한 반죽 횟수, 필요한 반죽 횟수. */
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".kneading_board.progress";

    /** @param kneads 지금 맞는 레시피의 반죽 횟수. 맞는 레시피가 없으면 0. */
    public record Data(List<ItemStack> ingredients, ItemStack output, int progress, int kneads) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Data::ingredients,
                ItemStack.OPTIONAL_STREAM_CODEC, Data::output,
                ByteBufCodecs.VAR_INT, Data::progress,
                ByteBufCodecs.VAR_INT, Data::kneads,
                Data::new);

        int percent() {
            return kneads <= 0 ? 0 : Math.round(Math.min(1.0F, progress / (float) kneads) * 100.0F);
        }
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        KneadingBoardBlockEntity board = (KneadingBoardBlockEntity) accessor.getBlockEntity();
        List<ItemStack> ingredients = new ArrayList<>();
        for (int slot = 0; slot < KneadingBoardBlockEntity.SLOTS; slot++) {
            if (!board.getIngredient(slot).isEmpty()) {
                ingredients.add(board.getIngredient(slot).copy());
            }
        }
        return new Data(ingredients, board.getOutput().copy(), board.getProgress(), board.getRequiredKneads());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || (data.ingredients().isEmpty() && data.output().isEmpty())) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        if (data.ingredients().isEmpty()) {
            tooltip.add(helper.item(ItemStack.EMPTY));
        } else {
            tooltip.add(helper.item(data.ingredients().getFirst()));
            for (int i = 1; i < data.ingredients().size(); i++) {
                tooltip.append(helper.item(data.ingredients().get(i)));
            }
        }
        tooltip.append(helper.spacer(4, 0));
        tooltip.append(helper.progress(data.percent() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
        tooltip.append(helper.item(data.output()));
        if (data.kneads() > 0) {
            tooltip.add(Component.translatable(PROGRESS_KEY, data.percent(), data.progress(), data.kneads()));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
