package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.SmokehouseBlock;
import me.moonscenty.farmerselation.block.entity.SmokehouseBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 훈연실 갈고리 넷(앞 막대 왼쪽·오른쪽, 뒤 막대 왼쪽·오른쪽)에 매단 것을 세워 그린다.
 * 앞(트인 쪽)에서 보이게 돌리고, 칸마다 살짝 기울여 걸어 둔 듯 보이게 한다.
 */
public class SmokehouseRenderer implements BlockEntityRenderer<SmokehouseBlockEntity> {
    /** 갈고리 끝 높이(픽셀). 아이템은 이 아래로 매달린다. */
    private static final float HOOK_BOTTOM = 9.5F;
    /** 칸별 {x, z, 기울기 각도} (북쪽 기준 픽셀). */
    private static final float[][] HOOKS = {
            {5.0F, 5.5F, 6.0F},
            {11.0F, 5.5F, -5.0F},
            {5.0F, 10.5F, -4.0F},
            {11.0F, 10.5F, 7.0F},
    };
    /** 아이템 크기 (픽셀). */
    private static final float SIZE = 5.6F;

    private final ItemRenderer itemRenderer;

    public SmokehouseRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SmokehouseBlockEntity smokehouse, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (smokehouse.getLevel() == null) {
            return;
        }
        BlockState state = smokehouse.getBlockState();
        float facing = state.hasProperty(SmokehouseBlock.FACING)
                ? state.getValue(SmokehouseBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) smokehouse.getBlockPos().asLong();
        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (화덕 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        for (int slot = 0; slot < SmokehouseBlockEntity.SLOTS; slot++) {
            ItemStack stack = smokehouse.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float[] hook = HOOKS[slot];
            poseStack.pushPose();
            // 갈고리 끝을 축으로 기울인 뒤, 아이템 가운데가 갈고리 아래 반 크기만큼 내려오게 둔다.
            poseStack.translate(hook[0] / 16.0F, HOOK_BOTTOM / 16.0F, hook[1] / 16.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(hook[2]));
            poseStack.translate(0.0F, -SIZE / 2.0F / 16.0F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F)); // 앞(북쪽)에서 앞면이 보이게
            ItemSize.scaleTo(SIZE, stack, itemRenderer, poseStack);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, smokehouse.getLevel(), seed + slot);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
