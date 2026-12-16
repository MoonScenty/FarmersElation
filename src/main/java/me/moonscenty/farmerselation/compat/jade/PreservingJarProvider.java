package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.PreservingJarBlockEntity;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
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

/** Jade 정보 창: 넣은 과일·설탕 (n/4, 설탕 n/1), 익는 진행률(%), 다 되면 떠낼 수 있는 횟수. */
public enum PreservingJarProvider
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, PreservingJarProvider.Data> {
    INSTANCE;

    /** Jade 설정 항목 키는 config.jade.plugin_farmerselation.preserving_jar. */
    public static final ResourceLocation UID = FarmersElation.id("preserving_jar");
    private static final String PROGRESS_KEY = "jade." + FarmersElation.MOD_ID + ".preserving_jar.progress";

    private static final String SERVINGS_KEY = "jade." + FarmersElation.MOD_ID + ".preserving_jar.servings";
    private static final String NEEDS_KEY = "jade." + FarmersElation.MOD_ID + ".preserving_jar.needs";

    /** 보일 것(잼, 없으면 과일), 진행률(0~100), 떠낼 수 있는 횟수, 넣은 과일 수와 설탕. */
    public record Data(ItemStack item, int percent, int servings, int fruits, boolean sugar) {
        static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, Data::item,
                ByteBufCodecs.VAR_INT, Data::percent,
                ByteBufCodecs.VAR_INT, Data::servings,
                ByteBufCodecs.VAR_INT, Data::fruits,
                ByteBufCodecs.BOOL, Data::sugar,
                Data::new);
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        PreservingJarBlockEntity jar = (PreservingJarBlockEntity) accessor.getBlockEntity();
        if (jar.getServings() > 0) {
            return new Data(jar.getJam().copy(), 100, jar.getServings(), 0, false);
        }
        return new Data(jar.getFruit().copy(), Math.round(jar.getProgressRatio() * 100.0F), 0, jar.getFruit().getCount(),
                jar.hasSugar());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Data data = decodeFromData(accessor).orElse(null);
        if (data == null || data.item().isEmpty()) {
            return;
        }
        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.smallItem(data.item()));
        if (data.servings() > 0) {
            tooltip.append(helper.text(Component.translatable(SERVINGS_KEY, data.servings()).withStyle(ChatFormatting.GREEN)));
        } else if (data.fruits() < PreservingRecipe.FRUITS || !data.sugar()) {
            tooltip.append(helper.text(Component.translatable(NEEDS_KEY, data.fruits(), PreservingRecipe.FRUITS,
                    data.sugar() ? 1 : 0)));
        } else {
            tooltip.append(helper.text(Component.translatable(PROGRESS_KEY, data.percent())));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
