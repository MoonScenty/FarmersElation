package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 건조대 그물 위 2x2 칸에 재료를 하나씩 눕혀 그린다 (북서, 북동, 남서, 남동 순).
 * 칸마다 조금씩 다른 각도로 돌려 손으로 펼쳐 놓은 듯 보이게 한다.
 */
public class DryingRackRenderer implements BlockEntityRenderer<DryingRackBlockEntity> {
    /** 그물 윗면 높이(픽셀). 아이템은 그 위에 살짝 띄운다. */
    private static final float MESH_TOP = 9.75F;
    /** 칸별 {x, z, 돌림 각도} (픽셀). */
    private static final float[][] SPOTS = {
            {5.25F, 5.25F, 15.0F},
            {10.75F, 5.25F, -20.0F},
            {5.25F, 10.75F, -10.0F},
            {10.75F, 10.75F, 25.0F},
    };
    /** FIXED로 그린 아이템은 8픽셀 크기다. 칸 하나(5.5픽셀)에 맞춰 5.2픽셀로 줄인다. */
    private static final float SCALE = 0.65F;

    private final ItemRenderer itemRenderer;

    public DryingRackRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(DryingRackBlockEntity rack, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (rack.getLevel() == null) {
            return;
        }
        int seed = (int) rack.getBlockPos().asLong();
        for (int slot = 0; slot < DryingRackBlockEntity.SLOTS; slot++) {
            ItemStack stack = rack.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float[] spot = SPOTS[slot];
            poseStack.pushPose();
            poseStack.translate(spot[0] / 16.0F, (MESH_TOP + 0.3F) / 16.0F, spot[1] / 16.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(spot[2]));
            poseStack.scale(SCALE, SCALE, SCALE);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, rack.getLevel(), seed + slot);
            poseStack.popPose();
        }
    }
}
