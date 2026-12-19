package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.ProduceBasketBlock;
import me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 농산물 바구니에 담긴 것을 칸마다 하나씩 3×3으로 비스듬히 눕혀 그린다. 많이 담길수록 높이 쌓인다. 바구니는 블록 상태 모델이 그린다. */
public class ProduceBasketRenderer implements BlockEntityRenderer<ProduceBasketBlockEntity> {
    private static final int COLUMNS = 3;
    /** 칸 사이 간격 (픽셀): 바구니 안쪽 12×10. */
    private static final float STEP_X = 3.7F;
    private static final float STEP_Z = 3.0F;
    /** 바닥 높이와 찬 칸 하나마다 올라가는 높이 (픽셀). */
    private static final float BOTTOM = 2.0F;
    private static final float RISE = 0.5F;
    /** 아이템 크기 (픽셀). */
    private static final float SIZE = 5.2F;

    private final ItemRenderer itemRenderer;

    public ProduceBasketRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ProduceBasketBlockEntity basket, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (basket.getLevel() == null) {
            return;
        }
        int filled = 0;
        for (int slot = 0; slot < ProduceBasketBlockEntity.SLOTS; slot++) {
            filled += basket.getItem(slot).isEmpty() ? 0 : 1;
        }
        if (filled == 0) {
            return;
        }
        float facing = basket.getBlockState().getValue(ProduceBasketBlock.FACING).toYRot() + 180.0F;
        int seed = (int) basket.getBlockPos().asLong();
        poseStack.pushPose();
        poseStack.translate(0.5F, (BOTTOM + RISE * filled) / 16.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        for (int slot = 0; slot < ProduceBasketBlockEntity.SLOTS; slot++) {
            ItemStack stack = basket.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            poseStack.pushPose();
            // 이웃끼리 겹치는 면이 깜박이지 않게 높이를 조금씩 달리한다.
            poseStack.translate((slot % COLUMNS - 1) * STEP_X / 16.0F, slot * 5 % 9 * 0.12F / 16.0F, (slot / COLUMNS - 1) * STEP_Z / 16.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(slot * 67.0F % 90.0F - 45.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(65.0F));
            ItemSize.scaleTo(SIZE, stack, itemRenderer, poseStack);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, basket.getLevel(), seed + slot);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
