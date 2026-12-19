package me.moonscenty.farmerselation;

import me.moonscenty.farmerselation.block.ScarecrowBlock;
import com.mojang.logging.LogUtils;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.NyliumFarmlandBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.config.ServerConfig;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModCapabilities;
import me.moonscenty.farmerselation.registry.ModCreativeTabs;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModLootModifiers;
import me.moonscenty.farmerselation.registry.ModItemSubPredicates;
import me.moonscenty.farmerselation.registry.ModMapDecorations;
import me.moonscenty.farmerselation.registry.ModPlacementModifiers;
import me.moonscenty.farmerselation.registry.ModVillagers;
import me.moonscenty.farmerselation.registry.ModStructureTypes;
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
        ModStructureTypes.register(modEventBus);
        ModItemSubPredicates.register(modEventBus);
        ModVillagers.register(modEventBus);
        ModMapDecorations.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        modEventBus.addListener(ModCapabilities::register);
        // 차원 비료도 뼛가루처럼 발사기로 뿌린다.
        modEventBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.MAGMA_FERTILIZER.get());
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.VOID_FERTILIZER.get());
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.SOUL_FERTILIZER.get());
            DimensionFertilizerItem.registerDispenseBehavior(ModItems.STARLIGHT_FERTILIZER.get());
            // 수정나무 보트도 바닐라 보트처럼 발사기가 물 위에 띄운다.
            var crystalBoat = me.moonscenty.farmerselation.registry.ModBoatTypes.CRYSTAL.getValue();
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.CRYSTAL_BOAT.get(),
                    new net.minecraft.core.dispenser.BoatDispenseItemBehavior(crystalBoat));
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.CRYSTAL_CHEST_BOAT.get(),
                    new net.minecraft.core.dispenser.BoatDispenseItemBehavior(crystalBoat, true));
            // 빈 화분에 알로에를 심으면 알로에 화분이 된다.
            ((net.minecraft.world.level.block.FlowerPotBlock) net.minecraft.world.level.block.Blocks.FLOWER_POT)
                    .addPlant(ModBlocks.ALOE_CROP.getId(), ModBlocks.POTTED_ALOE);
            // 이 모드의 묘목도 바닐라 화분에 꽂을 수 있다.
            ModBlocks.POTTED_SAPLINGS.forEach((sapling, potted) ->
                    ((net.minecraft.world.level.block.FlowerPotBlock) net.minecraft.world.level.block.Blocks.FLOWER_POT)
                            .addPlant(sapling.getId(), potted));
        }));
        // 수정나무 표지판을 바닐라 표지판 블록 엔티티에 끼운다 (글 쓰기·렌더러를 그대로 쓴다).
        modEventBus.addListener(net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent.class, event -> {
            event.modify(net.minecraft.world.level.block.entity.BlockEntityType.SIGN,
                    ModBlocks.CRYSTAL_SIGN.get(), ModBlocks.CRYSTAL_WALL_SIGN.get());
            event.modify(net.minecraft.world.level.block.entity.BlockEntityType.HANGING_SIGN,
                    ModBlocks.CRYSTAL_HANGING_SIGN.get(), ModBlocks.CRYSTAL_WALL_HANGING_SIGN.get());
        });

        // 괭이로 현무암을 갈면 화산 토양이 된다.
        NeoForge.EVENT_BUS.addListener(VolcanicSoilBlock::tillBasalt);
        NeoForge.EVENT_BUS.addListener(EndSoilBlock::tillEndStone);
        NeoForge.EVENT_BUS.addListener(NyliumFarmlandBlock::tillNylium);
        // 보조 손에 든 농산물 바구니는 줍는 수확물을 담는다.
        NeoForge.EVENT_BUS.addListener(me.moonscenty.farmerselation.item.ProduceBasketItem::onPickup);
        // 허수아비 둘레의 밭은 밟히지 않고, 토끼와 여우가 먹지 못한다.
        NeoForge.EVENT_BUS.addListener(ScarecrowBlock::onTrample);
        NeoForge.EVENT_BUS.addListener(ScarecrowBlock::onMobGriefing);
    }

    /** {@code farmerselation:<path>} 형태의 ResourceLocation을 만든다. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
