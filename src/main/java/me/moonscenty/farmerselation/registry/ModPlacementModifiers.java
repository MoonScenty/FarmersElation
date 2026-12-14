package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.world.WildCropRarityFilter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPlacementModifiers {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIERS =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, FarmersElation.MOD_ID);

    /** 설정을 따르는 야생 작물 희귀도 필터. JSON: {"type": "farmerselation:wild_crop_rarity", "chance": 120} */
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<WildCropRarityFilter>> WILD_CROP_RARITY =
            PLACEMENT_MODIFIERS.register("wild_crop_rarity", () -> () -> WildCropRarityFilter.CODEC);

    private ModPlacementModifiers() {
    }

    public static void register(IEventBus modEventBus) {
        PLACEMENT_MODIFIERS.register(modEventBus);
    }
}
