package me.moonscenty.farmerselation.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.WineCoolerBlock;
import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 와인 냉각통의 얼음과 꽂힌 병을 그린다. 양동이는 블록 상태 모델이 그린다.
 * <ul>
 *   <li>얼음: 얼음이 한 칸이라도 있으면 얼음 모델을 그린다 (반투명).</li>
 *   <li>병: 세운 병 모델을 칸마다 x로 {@link #SLOT_X}픽셀 옮기고, 병 바닥(y3)을 축으로 바깥 입술 쪽으로
 *       {@link #LEAN}도 기울인다. 품종 병은 그 품종의 병 모델(block/wine_cooler_bottle_&lt;품종&gt;, 병입 와인 아이템 그림을 입힘)을,
 *       품종이 없는 병은 기본 병 모델을 그리고 상표(tintindex 0)에 품종 색을 입힌다.</li>
 * </ul>
 */
public class WineCoolerRenderer implements BlockEntityRenderer<WineCoolerBlockEntity> {
    public static final ModelResourceLocation ICE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/wine_cooler_ice"));
    public static final ModelResourceLocation BOTTLE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/wine_cooler_bottle"));
    /** 품종별 세운 병 모델. 순서는 {@link WineBottleShape#grapes()}와 같다. */
    public static final List<ModelResourceLocation> VARIETY_BOTTLE_MODELS = WineBottleShape.grapeNames().stream()
            .map(name -> ModelResourceLocation.standalone(FarmersElation.id("block/wine_cooler_bottle_" + name)))
            .toList();
    private static final float[] SLOT_X = {-1.75F, 1.75F};
    private static final float LEAN = 8.0F;
    private static final float BOTTLE_BASE = 3.0F;

    private final BlockRenderDispatcher blockRenderer;

    public WineCoolerRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(WineCoolerBlockEntity cooler, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (cooler.getLevel() == null) {
            return;
        }
        BlockState state = cooler.getBlockState();
        float facing = state.hasProperty(WineCoolerBlock.FACING)
                ? state.getValue(WineCoolerBlock.FACING).toYRot() + 180.0F : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        var models = Minecraft.getInstance().getModelManager();
        for (int slot = 0; slot < WineCoolerBlockEntity.SLOTS; slot++) {
            ItemStack bottle = cooler.getBottle(slot);
            if (bottle.isEmpty()) {
                continue;
            }
            int variety = WineBottleShape.index(bottle);
            BakedModel bottleModel = models.getModel(variety < 0 ? BOTTLE_MODEL : VARIETY_BOTTLE_MODELS.get(variety));
            int color = variety < 0 && bottle.getItem() instanceof GrapeDrinkItem drink ? drink.color(bottle) : -1;
            float dx = SLOT_X[slot];
            poseStack.pushPose();
            poseStack.translate((8.0F + dx) / 16.0F, BOTTLE_BASE / 16.0F, 0.5F);
            // 왼쪽(x가 작은) 병은 왼쪽으로: z축 양의 회전은 위쪽을 -x로 기울인다.
            poseStack.mulPose(Axis.ZP.rotationDegrees(dx < 0 ? LEAN : -LEAN));
            poseStack.translate(-0.5F, -BOTTLE_BASE / 16.0F, -0.5F);
            blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                    bufferSource.getBuffer(RenderType.cutout()), state, bottleModel,
                    FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F,
                    FastColor.ARGB32.blue(color) / 255.0F, packedLight, packedOverlay, ModelData.EMPTY,
                    RenderType.cutout());
            poseStack.popPose();
        }

        if (cooler.getIce() > 0) {
            BakedModel iceModel = models.getModel(ICE_MODEL);
            blockRenderer.getModelRenderer().tesselateBlock(cooler.getLevel(), iceModel, state, cooler.getBlockPos(),
                    poseStack, bufferSource.getBuffer(RenderType.translucent()), false, RandomSource.create(),
                    state.getSeed(cooler.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.translucent());
        }
        poseStack.popPose();
    }
}
