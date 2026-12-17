package me.moonscenty.farmerselation.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.WineRackBlock;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineBottleShape;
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
 * 병 모델은 가운데 칸(모델 x8, 칸 바닥 y6) 자리에 있어 칸 간격(5픽셀)만큼 옮겨 그린다.
 * 품종 병은 그 품종의 병 모델(block/wine_rack_bottle_&lt;품종&gt;, 병입 와인 아이템 그림을 입힘)을 그대로 그리고,
 * 품종이 없는 병만 기본 병 모델의 상표(tintindex 0)에 품종 색을 입힌다.
 */
public class WineRackRenderer implements BlockEntityRenderer<WineRackBlockEntity> {
    public static final ModelResourceLocation BOTTLE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/wine_rack_bottle"));
    /** 품종별 누운 병 모델. 순서는 {@link WineBottleShape#grapes()}와 같다. */
    public static final List<ModelResourceLocation> VARIETY_BOTTLE_MODELS = WineBottleShape.grapeNames().stream()
            .map(name -> ModelResourceLocation.standalone(FarmersElation.id("block/wine_rack_bottle_" + name)))
            .toList();
    private static final float CELL = 5.0F / 16.0F;

    private final BlockRenderDispatcher blockRenderer;

    public WineRackRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(WineRackBlockEntity rack, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = rack.getBlockState();
        var models = Minecraft.getInstance().getModelManager();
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
            int variety = WineBottleShape.index(bottle);
            BakedModel model = models.getModel(variety < 0 ? BOTTLE_MODEL : VARIETY_BOTTLE_MODELS.get(variety));
            int color = variety < 0 && bottle.getItem() instanceof GrapeDrinkItem drink ? drink.color(bottle) : -1;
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
