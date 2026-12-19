package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.RotisserieBlock;
import me.moonscenty.farmerselation.block.entity.RotisserieBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 회전식 구이대 꼬챙이에 꽂힌 고기를 그린다. 굽는 동안 꼬챙이(모델 x축)를 축으로 돈다.
 * 납작한 아이템 그림이 옆에서 사라지지 않게 두 장을 직각으로 겹친다. 기둥과 꼬챙이는 블록 상태 모델이 그린다.
 */
public class RotisserieRenderer implements BlockEntityRenderer<RotisserieBlockEntity> {
    /** 칸별 x (북쪽 기준 픽셀). */
    private static final float[] SPOTS = {4.75F, 11.25F};
    /** 꼬챙이 높이 (픽셀). */
    private static final float SPIT = 8.0F;
    /** 아이템 크기 (픽셀): 칸 사이(6.5픽셀)를 거의 채운다. */
    private static final float SIZE = 6.5F;
    /** 한 바퀴 도는 틱 수 (6초). */
    private static final int TURN = 120;

    private final ItemRenderer itemRenderer;

    public RotisserieRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(RotisserieBlockEntity rotisserie, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (rotisserie.getLevel() == null) {
            return;
        }
        float facing = rotisserie.getBlockState().getValue(RotisserieBlock.FACING).toYRot() + 180.0F;
        float angle = rotisserie.isRoasting(rotisserie.getLevel(), rotisserie.getBlockPos())
                ? (rotisserie.getLevel().getGameTime() % TURN + partialTick) * 360.0F / TURN : 0.0F;
        int seed = (int) rotisserie.getBlockPos().asLong();
        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (화덕 렌더러와 같다).
        poseStack.translate(0.5F, SPIT / 16.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.mulPose(Axis.XP.rotationDegrees(angle));
        for (int slot = 0; slot < RotisserieBlockEntity.SLOTS; slot++) {
            ItemStack stack = rotisserie.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack shown = stack.copyWithCount(1); // 여러 개짜리 결과도 하나로 그린다
            for (int side = 0; side < 2; side++) {
                poseStack.pushPose();
                poseStack.translate(SPOTS[slot] / 16.0F - 0.5F, 0.0F, 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(side * 90.0F));
                ItemSize.scaleTo(SIZE, shown, itemRenderer, poseStack);
                itemRenderer.renderStatic(shown, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                        bufferSource, rotisserie.getLevel(), seed + slot);
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }
}
