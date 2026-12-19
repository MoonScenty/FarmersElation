package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 석쇠 그물 위 2x2 칸에 굽는 것을 하나씩 눕혀 그린다 (건조대와 같은 방식, 그물 높이만 다르다). */
public class GrillRenderer implements BlockEntityRenderer<GrillBlockEntity> {
    /** 그물 윗면 높이(픽셀). */
    private static final float GRATE_TOP = 9.5F;
    /** 칸별 {x, z, 돌림 각도} (픽셀). */
    private static final float[][] SPOTS = {
            {5.0F, 5.0F, 10.0F},
            {11.0F, 5.0F, -15.0F},
            {5.0F, 11.0F, -5.0F},
            {11.0F, 11.0F, 20.0F},
    };
    /** 아이템 크기 (픽셀): 칸 하나(6픽셀)에 맞춘다. */
    private static final float SIZE = 5.6F;

    private final ItemRenderer itemRenderer;

    public GrillRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(GrillBlockEntity grill, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        if (grill.getLevel() == null) {
            return;
        }
        int seed = (int) grill.getBlockPos().asLong();
        for (int slot = 0; slot < GrillBlockEntity.SLOTS; slot++) {
            ItemStack stack = grill.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float[] spot = SPOTS[slot];
            poseStack.pushPose();
            poseStack.translate(spot[0] / 16.0F, (GRATE_TOP + 0.3F) / 16.0F, spot[1] / 16.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(spot[2]));
            ItemSize.scaleTo(SIZE, stack, itemRenderer, poseStack);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, grill.getLevel(), seed + slot);
            poseStack.popPose();
        }
    }
}
