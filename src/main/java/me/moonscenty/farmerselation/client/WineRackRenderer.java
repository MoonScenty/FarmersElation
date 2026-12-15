package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.WineRackBlock;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 와인 보관대 칸마다 꽂힌 병을 그린다. 선반은 블록 상태 모델이 그린다.
 * 병 모델은 가운데 칸(모델 x8, 칸 바닥 y6) 자리에 있어 칸 간격(5픽셀)만큼 옮겨 그리고, 상표(tintindex 0)에 품종 색을 입힌다.
 */
public class WineRackRenderer implements BlockEntityRenderer<WineRackBlockEntity> {
    public static final ModelResourceLocation BOTTLE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/wine_rack_bottle"));
    private static final float CELL = 5.0F / 16.0F;

    private final BlockRenderDispatcher blockRenderer;

    public WineRackRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(WineRackBlockEntity rack, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = rack.getBlockState();
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(BOTTLE_MODEL);
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (병입기 렌더러와 같다).
        float facing = state.hasProperty(WineRackBlock.FACING)
                ? state.getValue(WineRackBlock.FACING).toYRot() + 180.0F : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        for (int slot = 0; slot < WineRackBlockEntity.SLOTS; slot++) {
            ItemStack bottle = rack.getBottle(slot);
            if (bottle.isEmpty()) {
                continue;
            }
            int color = bottle.getItem() instanceof GrapeDrinkItem drink ? drink.color(bottle) : -1;
            int column = slot % WineRackBlockEntity.SIZE;
            int row = slot / WineRackBlockEntity.SIZE;
            poseStack.pushPose();
            poseStack.translate((column - 1) * CELL, (row - 1) * CELL, 0.0F);
            blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                    bufferSource.getBuffer(RenderType.cutout()), state, model,
                    FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F,
                    FastColor.ARGB32.blue(color) / 255.0F, packedLight, packedOverlay, ModelData.EMPTY,
                    RenderType.cutout());
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
