package me.moonscenty.farmerselation;

import com.mojang.logging.LogUtils;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.NyliumFarmlandBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModCapabilities;
import me.moonscenty.farmerselation.registry.ModCreativeTabs;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModLootModifiers;
import me.moonscenty.farmerselation.registry.ModPlacementModifiers;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FarmersElation.MOD_ID)
public final class FarmersElation {
    public static final String MOD_ID = "farmerselation";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FarmersElation(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModPlacementModifiers.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        modEventBus.addListener(ModCapabilities::register);
        // 차원 비료도 뼛가루처럼 발사기로 뿌린다.
        modEventBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.MAGMA_FERTILIZER.get());
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.VOID_FERTILIZER.get());
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.SOUL_FERTILIZER.get());
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.STARLIGHT_FERTILIZER.get());
        }));

        // 괭이로 현무암을 갈면 화산 토양이 된다.
        NeoForge.EVENT_BUS.addListener(VolcanicSoilBlock::tillBasalt);
        NeoForge.EVENT_BUS.addListener(EndSoilBlock::tillEndStone);
        NeoForge.EVENT_BUS.addListener(NyliumFarmlandBlock::tillNylium);
    }

    /** {@code farmerselation:<path>} 형태의 ResourceLocation을 만든다. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
