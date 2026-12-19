package me.moonscenty.farmerselation.client;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.GrapeCuttingItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineBottleShape;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.FoliageColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** 클라이언트 전용 등록. 전용 서버에서는 불리지 않는다. */
@EventBusSubscriber(modid = FarmersElation.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    /** 병입 와인: 품종 번호로 품종별 병 모양 모델을 고른다 ({@link WineBottleShape}). */
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.BOTTLED_WINE.get(), WineBottleShape.PROPERTY,
                    (stack, level, entity, seed) -> WineBottleShape.value(stack));
            // 수정나무 표지판 그림을 표지판 아틀라스 목록에 더한다.
            net.minecraft.client.renderer.Sheets.addWoodType(me.moonscenty.farmerselation.registry.ModBlocks.CRYSTAL_WOOD_TYPE);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.MILLSTONE.get(), MillstoneRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.KNEADING_BOARD.get(), KneadingBoardRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DRYING_RACK.get(), DryingRackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GRILL.get(), GrillRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SMOKEHOUSE.get(), SmokehouseRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ROTISSERIE.get(), RotisserieRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BUTTER_CHURN.get(), ButterChurnRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PASTA_MAKER.get(), PastaMakerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.AGING_RACK.get(), AgingRackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BAKING_OVEN.get(), BakingOvenRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MORTAR.get(), MortarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FOOD_PRESS.get(), FoodPressRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DEEP_FRYER.get(), DeepFryerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FERMENTATION_VAT.get(), FermentationVatRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BOTTLING_STATION.get(), BottlingStationRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WINE_RACK.get(), WineRackRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SEASONING_SHELF.get(), SeasoningShelfRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SERVING_PLATE.get(), ServingPlateRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WINE_GLASS.get(), WineGlassRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BEER_MUG.get(), BeerMugRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WINE_COOLER.get(), WineCoolerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GRAPE_BASKET.get(), GrapeBasketRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.PRODUCE_BASKET.get(), ProduceBasketRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SAPLING_POT.get(), SaplingPotRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.YEAST_CULTIVATOR.get(), YeastCultivatorRenderer::new);
    }

    /** 블록 상태가 쓰지 않는 맷돌 윗돌, 압착기 나사, 튀김솥 기름·바구니, 발효통 액체, 병입기 누름대·레버, 와인 보관대 병, 효모 배양통 거품, 와인잔 와인, 맥주잔 술·거품, 와인 냉각통 얼음·병, 포도 바구니 포도 더미 모델도 굽게 한다. */
    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(MillstoneRenderer.UPPER_MODEL);
        event.register(FoodPressRenderer.SCREW_MODEL);
        event.register(DeepFryerRenderer.OIL_MODEL);
        event.register(DeepFryerRenderer.BASKET_MODEL);
        event.register(FermentationVatRenderer.LIQUID_MODEL);
        event.register(BottlingStationRenderer.PLUNGER_MODEL);
        event.register(BottlingStationRenderer.LEVER_MODEL);
        event.register(WineRackRenderer.BOTTLE_MODEL);
        event.register(WineGlassRenderer.WINE_MODEL);
        event.register(BeerMugRenderer.DRINK_MODEL);
        event.register(BeerMugRenderer.FOAM_MODEL);
        WineRackRenderer.VARIETY_BOTTLE_MODELS.forEach(event::register);
        event.register(WineCoolerRenderer.ICE_MODEL);
        event.register(WineCoolerRenderer.BOTTLE_MODEL);
        WineCoolerRenderer.VARIETY_BOTTLE_MODELS.forEach(event::register);
        event.register(GrapeBasketRenderer.GRAPES_MODEL);
        SaplingPotRenderer.TRUNKS.forEach(wood -> event.register(SaplingPotRenderer.trunkModel(wood)));
        event.register(YeastCultivatorRenderer.CULTURE_MODEL);
        event.register(ButterChurnRenderer.DASHER_MODEL);
        event.register(PastaMakerRenderer.CRANK_MODEL);
        event.register(MortarRenderer.PESTLE_MODEL);
    }

    /**
     * 열매 잎: 바닥 잎(tintindex 0)만 바닐라 참나무 잎처럼 바이옴 잎 색을 입히고, 꽃과 열매(색 없음)는 그대로 둔다.
     */
    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex != 0) {
                return -1;
            }
            return level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos)
                    : FoliageColor.getDefaultColor();
        }, ModBlocks.APPLE_LEAVES.get(), ModBlocks.ORANGE_LEAVES.get(), ModBlocks.OLIVE_LEAVES.get(),
                ModBlocks.LEMON_LEAVES.get(), ModBlocks.PEACH_LEAVES.get(), ModBlocks.PEAR_LEAVES.get(),
                ModBlocks.LIME_LEAVES.get(), ModBlocks.PLUM_LEAVES.get(), ModBlocks.PERSIMMON_LEAVES.get(), ModBlocks.POMEGRANATE_LEAVES.get(),
                ModBlocks.MANGO_LEAVES.get(), ModBlocks.ALMOND_LEAVES.get(), ModBlocks.WALNUT_LEAVES.get(), ModBlocks.CHESTNUT_LEAVES.get(),
                ModBlocks.BANANA_LEAVES.get(), ModBlocks.COCONUT_LEAVES.get(), ModBlocks.GREEN_PLUM_LEAVES.get());
        // 관개 수로의 물은 바이옴 물 색.
        event.register((state, level, pos, tintIndex) -> level != null && pos != null ? BiomeColors.getAverageWaterColor(level, pos) : 0x3F76E4,
                ModBlocks.IRRIGATION_CHANNEL.get());
        // 체리 열매 잎은 바닐라 벚나무 잎처럼 분홍 그대로 (색 처리기를 달지 않는다).
    }

    /** 손에 든 열매 잎은 기본 잎 색. 아이템 색은 알파까지 있어야 한다. */
    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(FoliageColor.getDefaultColor()) : -1,
                ModItems.APPLE_LEAVES.get(), ModItems.ORANGE_LEAVES.get(), ModItems.OLIVE_LEAVES.get(),
                ModItems.LEMON_LEAVES.get(), ModItems.PEACH_LEAVES.get(), ModItems.PEAR_LEAVES.get(),
                ModItems.LIME_LEAVES.get(), ModItems.PLUM_LEAVES.get(), ModItems.PERSIMMON_LEAVES.get(), ModItems.POMEGRANATE_LEAVES.get(),
                ModItems.MANGO_LEAVES.get(), ModItems.ALMOND_LEAVES.get(), ModItems.WALNUT_LEAVES.get(), ModItems.CHESTNUT_LEAVES.get(),
                ModItems.BANANA_LEAVES.get(), ModItems.COCONUT_LEAVES.get(), ModItems.GREEN_PLUM_LEAVES.get());
        // 포도 음료: 내용물(layer1)에 품종 색.
        event.register((stack, tintIndex) -> tintIndex == 1
                        ? FastColor.ARGB32.opaque(((GrapeDrinkItem) stack.getItem()).color(stack)) : -1,
                ModItems.GRAPE_JUICE.get(), ModItems.YOUNG_WINE.get(), ModItems.AGED_WINE.get(),
                ModItems.BOTTLED_WINE.get(), ModItems.GLASS_OF_WINE.get());
        // 포도 삽목: 이름표(layer1)에 품종 색.
        event.register((stack, tintIndex) -> tintIndex == 1 ? FastColor.ARGB32.opaque(GrapeCuttingItem.tagColor(stack)) : -1,
                ModItems.GRAPE_CUTTING.get());
    }
}
