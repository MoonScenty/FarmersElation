package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FoodPressBlock;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 압착기의 나사와 손잡이를 돌린 만큼 돌려 그리고, 주둥이 앞 쟁반에 용기(다 짰으면 결과)를 세워 그린다.
 * 모델과 자리는 북쪽 기준이라, 블록 상태 모델과 같게 FACING만큼 먼저 돌린다.
 */
public class FoodPressRenderer implements BlockEntityRenderer<FoodPressBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. */
    public static final ModelResourceLocation SCREW_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/food_press_screw"));

    /** 병을 세우는 자리 (북쪽 기준 픽셀): 주둥이 바로 뒤, 쟁반 위. */
    private static final float BOTTLE_X = 8.0F;
    private static final float BOTTLE_Z = 2.0F;
    private static final float TRAY_TOP = 2.0F;
    /** FIXED로 그린 아이템은 16픽셀 크기다. 5.6픽셀로 줄인다. */
    private static final float BOTTLE_SCALE = 0.35F;

    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public FoodPressRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(FoodPressBlockEntity press, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (press.getLevel() == null) {
            return;
        }
        BlockState state = press.getBlockState();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (맷돌 렌더러와 같다).
        float facing = state.hasProperty(FoodPressBlock.FACING)
                ? state.getValue(FoodPressBlock.FACING).toYRot() + 180.0F : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        drawScrew(press, state, partialTick, poseStack, bufferSource, packedOverlay);

        ItemStack bottle = press.getOutput().isEmpty() ? press.getContainer() : press.getOutput();
        if (!bottle.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(BOTTLE_X / 16.0F, (TRAY_TOP + 8.0F * BOTTLE_SCALE) / 16.0F, BOTTLE_Z / 16.0F);
            poseStack.scale(BOTTLE_SCALE, BOTTLE_SCALE, BOTTLE_SCALE);
            itemRenderer.renderStatic(bottle, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, press.getLevel(), (int) press.getBlockPos().asLong());
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    /** 나사는 블록 가운데 세로축으로, 위에서 볼 때 시계 방향(조이는 방향)으로 돈다. */
    private void drawScrew(FoodPressBlockEntity press, BlockState state, float partialTick, PoseStack poseStack,
                           MultiBufferSource bufferSource, int packedOverlay) {
        BakedModel screw = Minecraft.getInstance().getModelManager().getModel(SCREW_MODEL);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-press.getHandleAngle(partialTick)));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        // 월드 블록과 같은 음영·주변광 차폐로 그린다 (맷돌 윗돌과 같은 방식).
        blockRenderer.getModelRenderer().tesselateBlock(press.getLevel(), screw, state, press.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.solid()), false, RandomSource.create(),
                state.getSeed(press.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();
    }
}
