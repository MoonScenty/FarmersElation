package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.ServingPlateBlock;
import me.moonscenty.farmerselation.block.entity.ServingPlateBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 서빙 접시 위에 음식을 눕혀 개수만큼 쌓아 그린다. 그림의 아래쪽이 접시를 놓은 사람을 향한다. */
public class ServingPlateRenderer implements BlockEntityRenderer<ServingPlateBlockEntity> {
    /** 접시 바닥 윗면 높이 (픽셀). */
    private static final float PLATE_TOP = 1.0F;
    /** 음식 크기 (픽셀): 접시(12픽셀) 안에 든다. */
    private static final float SIZE = 9.6F;
    /** 평면 아이템은 그림 한 픽셀만큼 두껍다. */
    private static final float THICKNESS = SIZE / 16.0F;
    /** 쌓인 순서마다 {x, z 어긋남(픽셀), 돌림 각도}. */
    private static final float[][] LAYERS = {{0, 0, 0}, {0.6F, -0.4F, 24}, {-0.5F, 0.5F, -18}, {0.3F, 0.6F, 47}};

    private final ItemRenderer itemRenderer;

    public ServingPlateRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ServingPlateBlockEntity plate, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack food = plate.getFood();
        if (plate.getLevel() == null || food.isEmpty()) {
            return;
        }
        float facing = plate.getBlockState().getValue(ServingPlateBlock.FACING).toYRot() + 180.0F;
        int seed = (int) plate.getBlockPos().asLong();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        for (int i = 0; i < Math.min(food.getCount(), LAYERS.length); i++) {
            float[] layer = LAYERS[i];
            poseStack.pushPose();
            poseStack.translate(layer[0] / 16.0F, (PLATE_TOP + (i + 0.5F) * THICKNESS + 0.02F) / 16.0F, layer[1] / 16.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(layer[2]));
            ItemSize.scaleTo(SIZE, food, itemRenderer, poseStack);
            itemRenderer.renderStatic(food, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, plate.getLevel(), seed);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
