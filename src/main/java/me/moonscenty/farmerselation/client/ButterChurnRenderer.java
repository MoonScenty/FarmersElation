package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** 버터 제조기 교반봉: 저을 때마다 {@link #STROKE}픽셀 내려갔다 올라온다. */
public class ButterChurnRenderer implements BlockEntityRenderer<ButterChurnBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. */
    public static final ModelResourceLocation DASHER_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/butter_churn_dasher"));
    private static final float STROKE = 3.0F;

    private final BlockRenderDispatcher blockRenderer;

    public ButterChurnRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(ButterChurnBlockEntity churn, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (churn.getLevel() == null) {
            return;
        }
        BlockState state = churn.getBlockState();
        BakedModel dasher = Minecraft.getInstance().getModelManager().getModel(DASHER_MODEL);
        poseStack.pushPose();
        poseStack.translate(0.0F, -churn.getPlunge(partialTick) * STROKE / 16.0F, 0.0F);
        blockRenderer.getModelRenderer().tesselateBlock(churn.getLevel(), dasher, state, churn.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.solid()), false, RandomSource.create(),
                state.getSeed(churn.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();
    }
}
