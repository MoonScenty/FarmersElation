package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeBasketBlock;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 포도 바구니의 포도 더미를 그린다. 바구니는 블록 상태 모델이 그린다.
 * 더미 모델은 가득 찼을 때 모양(면 y7.5)이고, 담긴 비율만큼 아래로 내린다: 비율 0에 가까우면 면이 y{@value #EMPTY_SURFACE}.
 * 포도알(tintindex 0)에는 품종의 포도 주스 색(껍질 가운데 톤)을 입힌다.
 */
public class GrapeBasketRenderer implements BlockEntityRenderer<GrapeBasketBlockEntity> {
    public static final ModelResourceLocation GRAPES_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/grape_basket_grapes"));
    private static final float FULL_SURFACE = 7.5F;
    private static final float EMPTY_SURFACE = 2.0F;

    private final BlockRenderDispatcher blockRenderer;

    public GrapeBasketRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(GrapeBasketBlockEntity basket, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (basket.getCount() <= 0 || basket.getGrape() == null) {
            return;
        }
        BlockState state = basket.getBlockState();
        float facing = state.hasProperty(GrapeBasketBlock.FACING)
                ? state.getValue(GrapeBasketBlock.FACING).toYRot() + 180.0F : 0.0F;
        int color = ModItems.GRAPE_JUICE.get().color(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), basket.getGrape()));
        float drop = (FULL_SURFACE - EMPTY_SURFACE) * (1.0F - basket.getFill());

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, -drop / 16.0F, -0.5F);
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(GRAPES_MODEL);
        blockRenderer.getModelRenderer().renderModel(poseStack.last(), bufferSource.getBuffer(RenderType.cutout()),
                state, model, FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F,
                FastColor.ARGB32.blue(color) / 255.0F, packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutout());
        poseStack.popPose();
    }
}
