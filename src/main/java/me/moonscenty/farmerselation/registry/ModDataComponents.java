package me.moonscenty.farmerselation.registry;

import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 아이템 데이터 컴포넌트. */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FarmersElation.MOD_ID);

    /**
     * 포도 품종 (설계 문서 5.4: 과즙은 품종 정보를 갖는다). 값은 그 품종의 포도 아이템이다
     * (예: {@code "farmerselation:grape": "farmerselation:red_grape"}). 포도즙에서 시작해 와인까지 이어 간다.
     */
    public static final Supplier<DataComponentType<Item>> GRAPE = COMPONENTS.registerComponentType("grape",
            builder -> builder.persistent(BuiltInRegistries.ITEM.byNameCodec())
                    .networkSynchronized(ByteBufCodecs.registry(Registries.ITEM)));

    private ModDataComponents() {
    }

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }
}
