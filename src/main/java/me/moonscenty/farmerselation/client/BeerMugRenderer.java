package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;

/** 맥주잔 안의 술을 그린다. 잔은 블록 상태 모델이 그린다. 술 모델에 발효통과 같은 술 색을 입히고, 맥주는 거품을 얹는다. */
public class BeerMugRenderer implements BlockEntityRenderer<BeerMugBlockEntity> {
    public static final ModelResourceLocation DRINK_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/beer_mug_drink"));
    public static final ModelResourceLocation FOAM_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/beer_mug_foam"));
    private static final int FOAM_COLOR = 0xFFF4DC;

    private final BlockRenderDispatcher blockRenderer;

    public BeerMugRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(BeerMugBlockEntity mug, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack drink = mug.getDrink();
        if (drink.isEmpty()) {
            return;
        }
        renderTinted(mug, DRINK_MODEL, FermentationVatBlockEntity.colorOf(drink), RenderType.translucent(),
                poseStack, bufferSource, packedLight, packedOverlay);
        if (drink.is(BeerMugBlockEntity.FOAMY_DRINKS)) {
            renderTinted(mug, FOAM_MODEL, FOAM_COLOR, RenderType.solid(), poseStack, bufferSource, packedLight, packedOverlay);
        }
    }

    private void renderTinted(BeerMugBlockEntity mug, ModelResourceLocation model, int color, RenderType type,
                              PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        blockRenderer.getModelRenderer().renderModel(poseStack.last(), bufferSource.getBuffer(type), mug.getBlockState(),
                Minecraft.getInstance().getModelManager().getModel(model),
                FastColor.ARGB32.red(color) / 255.0F, FastColor.ARGB32.green(color) / 255.0F,
                FastColor.ARGB32.blue(color) / 255.0F, packedLight, packedOverlay, ModelData.EMPTY, type);
    }
}
