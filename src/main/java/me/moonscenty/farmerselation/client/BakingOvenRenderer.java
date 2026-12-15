package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 화덕 굽는 칸 바닥에 굽는 재료와 다 구운 것을 눕혀 그린다. 아치 입구로 들여다보인다.
 * 굽는 칸은 북쪽 기준 x5~11, 바닥 y5, 깊이 z1~6이다. 둘 다 있으면 왼쪽에 재료, 오른쪽에 결과.
 */
public class BakingOvenRenderer implements BlockEntityRenderer<BakingOvenBlockEntity> {
    private static final float FLOOR = 5.0F;
    private static final float DEPTH = 3.6F;
    /** FIXED 아이템은 8픽셀 크기다. 0.38배 = 약 3픽셀. */
    private static final float SCALE = 0.38F;

    private final ItemRenderer itemRenderer;

    public BakingOvenRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(BakingOvenBlockEntity oven, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (oven.getLevel() == null) {
            return;
        }
        ItemStack input = oven.getItem(BakingOvenBlockEntity.INPUT);
        ItemStack result = oven.getItem(BakingOvenBlockEntity.RESULT);
        if (input.isEmpty() && result.isEmpty()) {
            return;
        }
        BlockState state = oven.getBlockState();
        float facing = state.hasProperty(BakingOvenBlock.FACING)
                ? state.getValue(BakingOvenBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) oven.getBlockPos().asLong();

        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (맷돌·반죽대 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        boolean both = !input.isEmpty() && !result.isEmpty();
        if (!input.isEmpty()) {
            drawFlat(input, both ? 6.7F : 8.0F, 15.0F, poseStack, bufferSource, packedLight, packedOverlay, seed);
        }
        if (!result.isEmpty()) {
            drawFlat(result, both ? 9.3F : 8.0F, -20.0F, poseStack, bufferSource, packedLight, packedOverlay, seed + 1);
        }
        poseStack.popPose();
    }

    private void drawFlat(ItemStack stack, float x, float angle, PoseStack poseStack, MultiBufferSource bufferSource,
                          int light, int overlay, int seed) {
        poseStack.pushPose();
        poseStack.translate(x / 16.0F, (FLOOR + 0.3F) / 16.0F, DEPTH / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        poseStack.scale(SCALE, SCALE, SCALE);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, bufferSource, null, seed);
        poseStack.popPose();
    }
}
