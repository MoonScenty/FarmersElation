package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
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
 * 절구 공이(따로 구운 모델)를 그리고, 빻을 때마다 들었다가 내려찍는다.
 * 그릇 바닥에는 재료와 다 빻은 것을 눕혀 그린다. 자리는 북쪽 기준 픽셀 좌표로,
 * 공이 머리(그릇 서쪽 가운데)를 피해 동쪽 빈 곳에 앞뒤로 둔다. 블록 방향대로 같이 돈다.
 */
public class MortarRenderer implements BlockEntityRenderer<MortarBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. 가만히 있을 때의 기울기가 모델에 들어 있다. */
    public static final ModelResourceLocation PESTLE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/mortar_pestle"));
    /** 공이 끝 (모델의 기울기 중심, 픽셀). */
    private static final float TIP_X = 7.0F;
    private static final float TIP_Y = 2.0F;
    private static final float TIP_Z = 8.0F;
    /** 가장 높이 들었을 때의 높이, 재료 쪽(동쪽)으로 옮겨 가는 거리 (픽셀), 바로 서는 각도. */
    private static final float LIFT = 3.0F;
    private static final float REACH = 1.2F;
    private static final float STRAIGHTEN = 12.0F;
    /** 한 번 빻는 동안 다 들어 올린 때와 바닥에 닿는 때 (0~1). */
    private static final float TOP = 0.4F;
    private static final float HIT = 0.8F;

    /** 그릇 바닥 높이(픽셀). */
    private static final float FLOOR = 2.0F;
    /** {x, z, 돌림 각도}. */
    private static final float[] INPUT_SPOT = {9.8F, 6.5F, 25.0F};
    private static final float[] OUTPUT_SPOT = {9.8F, 9.5F, -20.0F};
    /** 아이템 크기 (픽셀): 그릇 안에 들어가게 한다. */
    private static final float SIZE = 2.6F;

    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public MortarRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(MortarBlockEntity mortar, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (mortar.getLevel() == null) {
            return;
        }
        BlockState state = mortar.getBlockState();
        float facing = state.hasProperty(MortarBlock.FACING)
                ? state.getValue(MortarBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) mortar.getBlockPos().asLong();

        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (맷돌 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        pestle(mortar, state, mortar.getStrike(partialTick), poseStack, bufferSource, packedOverlay);
        draw(mortar.getInput(), INPUT_SPOT, poseStack, bufferSource, packedLight, packedOverlay, seed);
        draw(mortar.getOutput(), OUTPUT_SPOT, poseStack, bufferSource, packedLight, packedOverlay, seed + 1);
        poseStack.popPose();
    }

    private void pestle(MortarBlockEntity mortar, BlockState state, float strike, PoseStack poseStack,
                        MultiBufferSource bufferSource, int overlay) {
        float lift = lift(strike);
        // 옆으로 옮긴 것은 내려찍은 뒤에 천천히 되돌린다.
        float reach = (float) Math.sin(Math.PI * strike);
        poseStack.pushPose();
        poseStack.translate((TIP_X + reach * REACH) / 16.0F, (TIP_Y + lift * LIFT) / 16.0F, TIP_Z / 16.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(reach * STRAIGHTEN));
        poseStack.translate(-TIP_X / 16.0F, -TIP_Y / 16.0F, -TIP_Z / 16.0F);
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(PESTLE_MODEL);
        blockRenderer.getModelRenderer().tesselateBlock(mortar.getLevel(), model, state, mortar.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.solid()), false, RandomSource.create(),
                state.getSeed(mortar.getBlockPos()), overlay, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();
    }

    /** 공이 높이 (0~1): 빠르게 들어 올려 잠깐 늦추고, 점점 빨라지며 내려찍는다. */
    private static float lift(float strike) {
        if (strike <= 0.0F || strike >= HIT) {
            return 0.0F;
        }
        if (strike < TOP) {
            return (float) Math.sin(Math.PI / 2.0 * strike / TOP);
        }
        float fall = (strike - TOP) / (HIT - TOP);
        return 1.0F - fall * fall;
    }

    private void draw(ItemStack stack, float[] spot, PoseStack poseStack, MultiBufferSource bufferSource,
                      int light, int overlay, int seed) {
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(spot[0] / 16.0F, (FLOOR + 0.3F) / 16.0F, spot[1] / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(spot[2]));
        ItemSize.scaleTo(SIZE, stack, itemRenderer, poseStack);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, bufferSource, null, seed);
        poseStack.popPose();
    }
}
