package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.block.DeepFryerRenderHeights;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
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
 * 튀김솥의 기름과 바구니, 바구니 안 음식을 그린다. 솥은 블록 상태 모델이 그린다.
 * <ul>
 *   <li>기름: 기름 양만큼 윗면 높이를 바꿔 반투명으로 그린다. 기름이 없으면 그리지 않는다.</li>
 *   <li>바구니: 재료가 있으면 기름에 잠기고, 비면 {@link DeepFryerBlockEntity#BASKET_LIFT}만큼 들린다.</li>
 *   <li>음식: 튀기는 재료, 없으면 다 튀긴 것을 바구니 바닥에 눕혀 최대 3개 그린다.
 *       잠긴 재료는 반투명 기름 너머로 비친다.</li>
 * </ul>
 */
public class DeepFryerRenderer implements BlockEntityRenderer<DeepFryerBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. */
    public static final ModelResourceLocation OIL_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/deep_fryer_oil"));
    public static final ModelResourceLocation BASKET_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/deep_fryer_basket"));

    /** 바구니 바닥 윗면 (잠겼을 때, 픽셀). */
    private static final float BASKET_FLOOR = 3.0F;
    /** FIXED로 그린 아이템은 16픽셀 크기다. 6픽셀로 줄인다. */
    private static final float FOOD_SCALE = 0.375F;
    /** 바구니 안 음식 자리 (북쪽 기준 픽셀 x, z, 위에서 본 회전). */
    private static final float[][] FOOD_SPOTS = {
            {6.0F, 7.0F, 20.0F},
            {10.0F, 7.5F, -35.0F},
            {8.0F, 9.5F, 80.0F},
    };

    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public DeepFryerRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(DeepFryerBlockEntity fryer, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (fryer.getLevel() == null) {
            return;
        }
        BlockState state = fryer.getBlockState();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (압착기 렌더러와 같다).
        float facing = state.hasProperty(DeepFryerBlock.FACING)
                ? state.getValue(DeepFryerBlock.FACING).toYRot() + 180.0F : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        float lift = fryer.getBasketLift(partialTick);
        poseStack.pushPose();
        poseStack.translate(0.0F, lift / 16.0F, 0.0F);
        drawPart(fryer, state, BASKET_MODEL, RenderType.cutout(), poseStack, bufferSource, packedOverlay);
        drawFood(fryer, lift, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();

        if (fryer.getOil() > 0) {
            float surface = DeepFryerRenderHeights.oilSurface(fryer.getOil());
            poseStack.pushPose();
            poseStack.translate(0.0F, (surface - DeepFryerRenderHeights.FULL) / 16.0F, 0.0F);
            drawPart(fryer, state, OIL_MODEL, RenderType.translucent(), poseStack, bufferSource, packedOverlay);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void drawFood(DeepFryerBlockEntity fryer, float lift, PoseStack poseStack, MultiBufferSource bufferSource,
                          int packedLight, int packedOverlay) {
        ItemStack food = fryer.getInput().isEmpty() ? fryer.getOutput() : fryer.getInput();
        if (food.isEmpty()) {
            return;
        }
        int shown = Math.min(FOOD_SPOTS.length, food.getCount());
        for (int i = 0; i < shown; i++) {
            float[] spot = FOOD_SPOTS[i];
            poseStack.pushPose();
            // 겹친 것이 깜빡이지 않게 조금씩 높인다.
            poseStack.translate(spot[0] / 16.0F, (BASKET_FLOOR + 0.3F + i * 0.2F) / 16.0F, spot[1] / 16.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(spot[2]));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(FOOD_SCALE, FOOD_SCALE, FOOD_SCALE);
            itemRenderer.renderStatic(food, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, fryer.getLevel(), (int) fryer.getBlockPos().asLong() + i);
            poseStack.popPose();
        }
    }

    /** 월드 블록과 같은 음영·주변광 차폐로 그린다 (압착기 나사와 같은 방식). */
    private void drawPart(DeepFryerBlockEntity fryer, BlockState state, ModelResourceLocation location,
                          RenderType renderType, PoseStack poseStack, MultiBufferSource bufferSource,
                          int packedOverlay) {
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(location);
        blockRenderer.getModelRenderer().tesselateBlock(fryer.getLevel(), model, state, fryer.getBlockPos(),
                poseStack, bufferSource.getBuffer(renderType), false, RandomSource.create(),
                state.getSeed(fryer.getBlockPos()), packedOverlay, ModelData.EMPTY, renderType);
    }
}
