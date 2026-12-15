package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FermentationVatBlock;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 발효통 안의 액체를 그린다. 통은 블록 상태 모델이 그린다.
 * 액체 윗면 모델(tintindex 0)을 병 수만큼 높이에 두고, 발효 진행에 따라 바뀌는 액체 색을 입힌다.
 */
public class FermentationVatRenderer implements BlockEntityRenderer<FermentationVatBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. 윗면이 4병 높이(y11)에 있다. */
    public static final ModelResourceLocation LIQUID_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/fermentation_vat_liquid"));
    private static final float MODEL_SURFACE = FermentationVatBlock.surface(FermentationVatBlockEntity.MAX_BOTTLES);

    private final BlockRenderDispatcher blockRenderer;

    public FermentationVatRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(FermentationVatBlockEntity vat, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        int bottles = vat.getLiquid().getCount();
        if (bottles <= 0) {
            return;
        }
        int color = vat.getLiquidColor();
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(LIQUID_MODEL);
        poseStack.pushPose();
        poseStack.translate(0.0F, (FermentationVatBlock.surface(bottles) - MODEL_SURFACE) / 16.0F, 0.0F);
        blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                bufferSource.getBuffer(RenderType.translucent()), vat.getBlockState(), model,
                FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F,
                FastColor.ARGB32.blue(color) / 255.0F, packedLight, packedOverlay, ModelData.EMPTY,
                RenderType.translucent());
        poseStack.popPose();
    }
}
