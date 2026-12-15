package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.KneadingBoardBlock;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 반죽대 판 위에 재료와 결과를 눕혀 그린다. 자리는 북쪽 기준 픽셀 좌표로,
 * 비스듬히 놓인 밀대를 피해 판의 빈 곳에 둔다. 블록 방향대로 같이 돈다.
 */
public class KneadingBoardRenderer implements BlockEntityRenderer<KneadingBoardBlockEntity> {
    /** 판 윗면 높이(픽셀). */
    private static final float BOARD_TOP = 2.0F;
    /** 재료 칸별 {x, z, 돌림 각도}. 밀대 북서쪽 두 곳과 남쪽 한 곳. */
    private static final float[][] INGREDIENT_SPOTS = {
            {4.5F, 5.5F, 20.0F},
            {9.3F, 3.9F, -35.0F},
            {7.5F, 12.4F, 60.0F},
    };
    /** 결과는 밀대 남동쪽에 조금 크게. */
    private static final float[] OUTPUT_SPOT = {11.8F, 11.3F, -15.0F};
    /** FIXED로 그린 아이템은 8픽셀 크기다. 재료 3.2픽셀, 결과 4.4픽셀. */
    private static final float INGREDIENT_SCALE = 0.4F;
    private static final float OUTPUT_SCALE = 0.55F;

    private final ItemRenderer itemRenderer;

    public KneadingBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(KneadingBoardBlockEntity board, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (board.getLevel() == null) {
            return;
        }
        BlockState state = board.getBlockState();
        float facing = state.hasProperty(KneadingBoardBlock.FACING)
                ? state.getValue(KneadingBoardBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) board.getBlockPos().asLong();

        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (맷돌 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        for (int slot = 0; slot < KneadingBoardBlockEntity.SLOTS; slot++) {
            ItemStack stack = board.getIngredient(slot);
            if (!stack.isEmpty()) {
                float[] spot = INGREDIENT_SPOTS[slot];
                int copies = stack.getCount() > 1 ? 2 : 1; // 여러 개면 두 겹으로 쌓아 보인다
                for (int i = 0; i < copies; i++) {
                    drawFlat(stack, spot[0] + i * 0.6F, spot[1] - i * 0.4F, spot[2] + i * 25.0F, i,
                            INGREDIENT_SCALE, poseStack, bufferSource, packedLight, packedOverlay, seed + slot);
                }
            }
        }
        ItemStack output = board.getOutput();
        if (!output.isEmpty()) {
            drawFlat(output, OUTPUT_SPOT[0], OUTPUT_SPOT[1], OUTPUT_SPOT[2], 0,
                    OUTPUT_SCALE, poseStack, bufferSource, packedLight, packedOverlay, seed + 7);
        }
        poseStack.popPose();
    }

    private void drawFlat(ItemStack stack, float x, float z, float angle, int layer, float scale,
                          PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay, int seed) {
        poseStack.pushPose();
        poseStack.translate(x / 16.0F, (BOARD_TOP + 0.3F + layer * 0.35F) / 16.0F, z / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.scale(scale, scale, scale);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, bufferSource,
                null, seed);
        poseStack.popPose();
    }
}
