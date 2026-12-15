package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.YeastCultivatorBlock;
import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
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

/**
 * 효모 배양통 아가리 안 거품을 그린다. 단지와 뚜껑은 블록 상태 모델이 그린다.
 * 거품 모델은 윗면이 y11이고, 씨 효모만 있으면 y10.25, 가득 부풀면 y11.5까지 오르내린다.
 */
public class YeastCultivatorRenderer implements BlockEntityRenderer<YeastCultivatorBlockEntity> {
    public static final ModelResourceLocation CULTURE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/yeast_cultivator_culture"));
    private static final float MODEL_TOP = 11.0F;
    private static final float LOW = 10.25F;
    private static final float HIGH = 11.5F;

    private final BlockRenderDispatcher blockRenderer;

    public YeastCultivatorRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(YeastCultivatorBlockEntity cultivator, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!cultivator.isSeeded() || cultivator.getLevel() == null) {
            return;
        }
        BlockState state = cultivator.getBlockState();
        float facing = state.hasProperty(YeastCultivatorBlock.FACING)
                ? state.getValue(YeastCultivatorBlock.FACING).toYRot() + 180.0F : 0.0F;
        float top = LOW + (HIGH - LOW) * cultivator.getFoam();
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(CULTURE_MODEL);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, (top - MODEL_TOP) / 16.0F, -0.5F);
        blockRenderer.getModelRenderer().tesselateBlock(cultivator.getLevel(), model, state, cultivator.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.solid()), false, RandomSource.create(),
                state.getSeed(cultivator.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();
    }
}
