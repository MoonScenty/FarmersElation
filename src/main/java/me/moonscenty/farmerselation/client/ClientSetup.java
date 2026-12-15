package me.moonscenty.farmerselation.client;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

/** 클라이언트 전용 등록. 전용 서버에서는 불리지 않는다. */
@EventBusSubscriber(modid = FarmersElation.MOD_ID, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.MILLSTONE.get(), MillstoneRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.KNEADING_BOARD.get(), KneadingBoardRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BAKING_OVEN.get(), BakingOvenRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MORTAR.get(), MortarRenderer::new);
    }

    /** 블록 상태가 쓰지 않는 윗돌 모델도 굽게 한다. */
    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(MillstoneRenderer.UPPER_MODEL);
    }
}
