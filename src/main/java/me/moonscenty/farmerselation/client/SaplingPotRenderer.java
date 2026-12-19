package me.moonscenty.farmerselation.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndFruitLeavesBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.SaplingPotBlock;
import me.moonscenty.farmerselation.block.entity.SaplingPotBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** 묘목 화분의 나무를 그린다: 묘목이면 묘목 블록을 작게, 나무면 가는 줄기 위에 그 단계의 열매 잎 블록을 작게. 화분은 블록 모델이 그린다. */
public class SaplingPotRenderer implements BlockEntityRenderer<SaplingPotBlockEntity> {
    /** 줄기 모델 이름에 쓰는 나무. */
    public static final List<String> TRUNKS = List.of("oak", "jungle", "acacia", "cherry", "crystal");
    /** 흙 높이, 잎 아랫면 높이 (픽셀). */
    private static final float SOIL = 8.0F;
    private static final float CROWN = 13.0F;
    private static final float SAPLING_SCALE = 0.8F;
    private static final float CROWN_SCALE = 0.7F;

    private final BlockRenderDispatcher blockRenderer;

    public SaplingPotRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    public static ModelResourceLocation trunkModel(String wood) {
        return ModelResourceLocation.standalone(FarmersElation.id("block/sapling_pot_trunk_" + wood));
    }

    private static String trunkOf(FruitLeavesBlock leaves) {
        if (leaves instanceof EndFruitLeavesBlock) {
            return "crystal";
        }
        if (leaves == ModBlocks.CHERRY_LEAVES.get()) {
            return "cherry";
        }
        if (leaves == ModBlocks.OLIVE_LEAVES.get()) {
            return "acacia";
        }
        return leaves == ModBlocks.BANANA_LEAVES.get() || leaves == ModBlocks.COCONUT_LEAVES.get() ? "jungle" : "oak";
    }

    @Override
    public void render(SaplingPotBlockEntity pot, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        int stage = pot.getBlockState().getValue(SaplingPotBlock.STAGE);
        FruitLeavesBlock leaves = pot.getLeaves();
        if (stage == 0 || leaves == null) {
            return;
        }
        if (stage == SaplingPotBlock.SAPLING) {
            block(pot.getSapling().defaultBlockState(), SOIL, SAPLING_SCALE, poseStack, bufferSource, packedLight, packedOverlay);
            return;
        }
        blockRenderer.getModelRenderer().renderModel(poseStack.last(), bufferSource.getBuffer(RenderType.solid()), pot.getBlockState(),
                Minecraft.getInstance().getModelManager().getModel(trunkModel(trunkOf(leaves))), 1.0F, 1.0F, 1.0F,
                packedLight, packedOverlay, ModelData.EMPTY, RenderType.solid());
        block(leaves.defaultBlockState().setValue(FruitLeavesBlock.AGE, stage - SaplingPotBlock.TREE), CROWN, CROWN_SCALE,
                poseStack, bufferSource, packedLight, packedOverlay);
    }

    /** 블록 하나를 화분 가운데, y픽셀 높이에 줄여 그린다. */
    private void block(BlockState state, float y, float scale, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, y / 16.0F, 0.5F);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        blockRenderer.renderSingleBlock(state, poseStack, bufferSource, packedLight, packedOverlay, ModelData.EMPTY, null);
        poseStack.popPose();
    }

    /** 잎이 위 칸까지 올라온다. */
    @Override
    public AABB getRenderBoundingBox(SaplingPotBlockEntity pot) {
        return new AABB(pot.getBlockPos()).expandTowards(0.0, 1.0, 0.0);
    }
}
