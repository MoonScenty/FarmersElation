package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.world.ScannedFloorStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructureTypes {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, FarmersElation.MOD_ID);

    /** 네더처럼 천장이 막힌 차원의 동굴 바닥에 틀 하나를 놓는 구조물. JSON: {"type": "farmerselation:nether_floor", ...} */
    public static final DeferredHolder<StructureType<?>, StructureType<ScannedFloorStructure>> SCANNED_FLOOR =
            STRUCTURE_TYPES.register("scanned_floor", () -> () -> ScannedFloorStructure.CODEC);

    private ModStructureTypes() {
    }

    public static void register(IEventBus modEventBus) {
        STRUCTURE_TYPES.register(modEventBus);
    }
}
