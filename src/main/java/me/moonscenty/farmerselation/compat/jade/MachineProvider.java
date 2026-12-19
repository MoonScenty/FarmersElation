package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.compat.info.MachineInfo;
import me.moonscenty.farmerselation.compat.info.MachineInfos;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
 * Jade 정보 창: 장비가 만든 {@link MachineInfo}를 그대로 그린다. 장비마다 따로 그리지 않으므로 모양이 늘 같다.
 * Jade 설정 항목 키는 config.jade.plugin_farmerselation.이름.
 */
public record MachineProvider(MachineInfos.Entry machine)
        implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, MachineInfo> {
    @Override
    public MachineInfo streamData(BlockAccessor accessor) {
        return machine.describe(accessor.getLevel(), accessor.getPosition(), accessor.getBlockState(), accessor.getBlockEntity());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, MachineInfo> streamCodec() {
        return MachineInfo.STREAM_CODEC;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        // 화덕은 바닐라 화로를 이어받아 Jade의 화로 표시가 먼저 붙는다.
        tooltip.remove(JadeIds.MC_FURNACE);
        decodeFromData(accessor).ifPresent(info -> info.rows().forEach(row -> draw(tooltip, row)));
    }

    private static void draw(ITooltip tooltip, MachineInfo.Row row) {
        IElementHelper helper = IElementHelper.get();
        boolean arrow = row.arrow() != MachineInfo.Row.NO_ARROW;
        boolean text = !row.text().getString().isEmpty();
        if (row.items().isEmpty() && !arrow) {
            tooltip.add(row.text());
            return;
        }
        tooltip.add(row.items().isEmpty() ? helper.item(ItemStack.EMPTY)
                : text ? helper.smallItem(row.items().getFirst()) : helper.item(row.items().getFirst()));
        row.items().stream().skip(1).forEach(stack -> tooltip.append(helper.item(stack)));
        if (arrow) {
            tooltip.append(helper.spacer(4, 0));
            tooltip.append(helper.progress(row.arrow() / 100.0F).translate(new Vec2(-2.0F, 0.0F)));
            tooltip.append(helper.item(row.output()));
        }
        if (text) {
            tooltip.append(helper.text(row.text()));
        }
    }

    /** Jade 화로 표시(우선순위 기본값)보다 나중에 돌아야 그것을 지울 수 있다. */
    @Override
    public int getDefaultPriority() {
        return 5000;
    }

    @Override
    public ResourceLocation getUid() {
        return FarmersElation.id(machine.id());
    }
}
