package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.MillstoneBlock;
import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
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
 * 맷돌 윗돌(+어처구니)을 블록 가운데 세로축으로 돌려 그린다.
 * 모델은 북쪽 기준이므로, 블록 상태 모델과 같게 FACING만큼 먼저 돌린 뒤 각도만큼 더 돌린다.
 * 위에서 볼 때 시계 반대 방향으로 돈다.
 */
public class MillstoneRenderer implements BlockEntityRenderer<MillstoneBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. */
    public static final ModelResourceLocation UPPER_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/millstone_upper"));

    private final BlockRenderDispatcher blockRenderer;

    public MillstoneRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(MillstoneBlockEntity millstone, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (millstone.getLevel() == null) {
            return;
        }
        BlockState state = millstone.getBlockState();
        BakedModel upper = Minecraft.getInstance().getModelManager().getModel(UPPER_MODEL);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        // 블록 상태의 y 회전(북 0, 동 90, 남 180, 서 270)은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다.
        float facing = state.hasProperty(MillstoneBlock.FACING) ? state.getValue(MillstoneBlock.FACING).toYRot() + 180.0F : 0.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing + millstone.getAngle(partialTick)));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        // 월드 블록과 같은 음영·주변광 차폐로 그린다 (피스톤이 밀어내는 블록과 같은 방식).
        blockRenderer.getModelRenderer().tesselateBlock(millstone.getLevel(), upper, state, millstone.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.solid()), false, RandomSource.create(),
                state.getSeed(millstone.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();
    }
}
