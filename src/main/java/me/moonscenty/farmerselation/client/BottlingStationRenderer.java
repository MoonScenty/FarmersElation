package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BottlingStationBlock;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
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
 * 병입기의 움직이는 부품과 고리 안 병을 그린다. 받침판·기둥·고리·코르크 상자는 블록 상태 모델이 그린다.
 * <ul>
 *   <li>누름대: 레버를 누르면 {@link #PLUNGER_DROP}픽셀 내려가 병목을 막고 다시 올라온다.</li>
 *   <li>레버: 그동안 축(x9.5, y14, z12)을 중심으로 앞쪽이 {@link #LEVER_SWING}도 눌린다.</li>
 *   <li>병: 고리 안(가운데, 받침판 위)에 아이템 그림을 세워 그린다. 빈 와인병이거나 다 막은 병입 와인이다.</li>
 * </ul>
 */
public class BottlingStationRenderer implements BlockEntityRenderer<BottlingStationBlockEntity> {
    public static final ModelResourceLocation PLUNGER_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/bottling_station_plunger"));
    public static final ModelResourceLocation LEVER_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/bottling_station_lever"));

    private static final float PLUNGER_DROP = 1.5F;
    private static final float LEVER_SWING = 12.0F;
    /** 레버 축 (픽셀). */
    private static final float PIVOT_Y = 14.0F;
    private static final float PIVOT_Z = 12.0F;
    /** 병 그림 크기: 16픽셀 그림을 약 9.6픽셀로. 받침판 윗면(y2)에 세운다. */
    private static final float BOTTLE_SCALE = 0.6F;
    private static final float BASE_TOP = 2.0F;

    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public BottlingStationRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(BottlingStationBlockEntity station, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (station.getLevel() == null) {
            return;
        }
        BlockState state = station.getBlockState();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (압착기·튀김솥 렌더러와 같다).
        float facing = state.hasProperty(BottlingStationBlock.FACING)
                ? state.getValue(BottlingStationBlock.FACING).toYRot() + 180.0F : 0.0F;
        float press = station.getPress(partialTick);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        poseStack.pushPose();
        poseStack.translate(0.0F, -press * PLUNGER_DROP / 16.0F, 0.0F);
        drawPart(station, state, PLUNGER_MODEL, poseStack, bufferSource, packedOverlay);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0.0F, PIVOT_Y / 16.0F, PIVOT_Z / 16.0F);
        // X축 양의 회전은 앞쪽(z가 작은 쪽)을 들어 올리므로, 누를 때는 음의 각도.
        poseStack.mulPose(Axis.XP.rotationDegrees(-press * LEVER_SWING));
        poseStack.translate(0.0F, -PIVOT_Y / 16.0F, -PIVOT_Z / 16.0F);
        drawPart(station, state, LEVER_MODEL, poseStack, bufferSource, packedOverlay);
        poseStack.popPose();

        ItemStack bottle = station.getBottle();
        if (!bottle.isEmpty()) {
            poseStack.pushPose();
            // 그림 맨 아래 한 줄은 비어 있어 그만큼 내려 병 바닥을 받침판에 붙인다.
            poseStack.translate(0.5F, BASE_TOP / 16.0F + BOTTLE_SCALE * (0.5F - 1.0F / 16.0F), 0.5F);
            poseStack.scale(BOTTLE_SCALE, BOTTLE_SCALE, BOTTLE_SCALE);
            itemRenderer.renderStatic(bottle, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, station.getLevel(), (int) station.getBlockPos().asLong());
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    /** 월드 블록과 같은 음영·주변광 차폐로 그린다 (튀김솥 렌더러와 같은 방식). */
    private void drawPart(BottlingStationBlockEntity station, BlockState state, ModelResourceLocation location,
                          PoseStack poseStack, MultiBufferSource bufferSource, int packedOverlay) {
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(location);
        blockRenderer.getModelRenderer().tesselateBlock(station.getLevel(), model, state, station.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.cutout()), false, RandomSource.create(),
                state.getSeed(station.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.cutout());
    }
}
