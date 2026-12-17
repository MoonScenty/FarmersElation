package me.moonscenty.farmerselation.registry;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.loot.OptionalMobDropModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** 전역 루트 수정자 종류. */
public final class ModLootModifiers {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, FarmersElation.MOD_ID);

    public static final Supplier<MapCodec<OptionalMobDropModifier>> OPTIONAL_MOB_DROP =
            SERIALIZERS.register("optional_mob_drop", () -> OptionalMobDropModifier.CODEC);

    private ModLootModifiers() {
    }

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}
