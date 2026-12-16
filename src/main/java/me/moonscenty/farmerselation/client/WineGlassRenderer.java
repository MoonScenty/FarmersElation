package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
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
import net.neoforged.neoforge.client.model.data.ModelData;

/** 와인잔 안 와인을 그린다. 잔은 블록 상태 모델이 그린다. 와인 모델(tintindex 0)에 품종 색을 입힌다. */
public class WineGlassRenderer implements BlockEntityRenderer<WineGlassBlockEntity> {
    public static final ModelResourceLocation WINE_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/wine_glass_wine"));

    private final BlockRenderDispatcher blockRenderer;

    public WineGlassRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(WineGlassBlockEntity glass, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack wine = glass.getWine();
        if (wine.isEmpty()) {
            return;
        }
        int color = wine.getItem() instanceof GrapeDrinkItem drink ? drink.color(wine) : 0x5A1428;
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(WINE_MODEL);
        blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                bufferSource.getBuffer(RenderType.translucent()), glass.getBlockState(), model,
                FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F,
                FastColor.ARGB32.blue(color) / 255.0F, packedLight, packedOverlay, ModelData.EMPTY,
                RenderType.translucent());
    }
}
