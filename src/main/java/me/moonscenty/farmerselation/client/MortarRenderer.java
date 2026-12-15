package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 절구 그릇 바닥에 재료와 다 빻은 것을 눕혀 그린다. 자리는 북쪽 기준 픽셀 좌표로,
 * 공이 머리(그릇 서쪽 가운데)를 피해 동쪽 빈 곳에 앞뒤로 둔다. 블록 방향대로 같이 돈다.
 */
public class MortarRenderer implements BlockEntityRenderer<MortarBlockEntity> {
    /** 그릇 바닥 높이(픽셀). */
    private static final float FLOOR = 2.0F;
    /** {x, z, 돌림 각도}. */
    private static final float[] INPUT_SPOT = {9.8F, 6.5F, 25.0F};
    private static final float[] OUTPUT_SPOT = {9.8F, 9.5F, -20.0F};
    /** FIXED로 그린 아이템은 8픽셀 크기다. 2.6픽셀로 줄여 그릇 안에 들어가게 한다. */
    private static final float SCALE = 0.33F;

    private final ItemRenderer itemRenderer;

    public MortarRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(MortarBlockEntity mortar, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (mortar.getLevel() == null) {
            return;
        }
        BlockState state = mortar.getBlockState();
        float facing = state.hasProperty(MortarBlock.FACING)
                ? state.getValue(MortarBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) mortar.getBlockPos().asLong();

        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (맷돌 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        draw(mortar.getInput(), INPUT_SPOT, poseStack, bufferSource, packedLight, packedOverlay, seed);
        draw(mortar.getOutput(), OUTPUT_SPOT, poseStack, bufferSource, packedLight, packedOverlay, seed + 1);
        poseStack.popPose();
    }

    private void draw(ItemStack stack, float[] spot, PoseStack poseStack, MultiBufferSource bufferSource,
                      int light, int overlay, int seed) {
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(spot[0] / 16.0F, (FLOOR + 0.3F) / 16.0F, spot[1] / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(spot[2]));
        poseStack.scale(SCALE, SCALE, SCALE);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, bufferSource, null, seed);
        poseStack.popPose();
    }
}
