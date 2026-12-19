package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.block.entity.PastaMakerBlockEntity;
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
 * 제면기: 손잡이(따로 구운 모델)를 돌린 만큼 축 둘레로 돌리고, 롤러 위에 넣은 반죽을, 앞 받이에 나온 면을 눕혀 그린다.
 */
public class PastaMakerRenderer implements BlockEntityRenderer<PastaMakerBlockEntity> {
    /** ModelEvent.RegisterAdditional에서 따로 굽게 등록하는 모델. */
    public static final ModelResourceLocation CRANK_MODEL =
            ModelResourceLocation.standalone(FarmersElation.id("block/pasta_maker_crank"));
    /** 손잡이 축 중심 (모델 좌표, 동쪽 판 가운데 축 구멍). */
    private static final float PIVOT_Y = 7.5F / 16.0F;
    private static final float PIVOT_Z = 8.0F / 16.0F;
    /** 아이템 크기 (픽셀): 반죽은 몸통 윗면(깊이 6)에, 면은 앞 받이(깊이 3)에 맞춘다. */
    private static final float DOUGH_SIZE = 5.0F;
    private static final float NOODLE_SIZE = 3.2F;

    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public PastaMakerRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(PastaMakerBlockEntity maker, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (maker.getLevel() == null) {
            return;
        }
        BlockState state = maker.getBlockState();
        float facing = state.hasProperty(PastaMakerBlock.FACING)
                ? state.getValue(PastaMakerBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) maker.getBlockPos().asLong();
        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (화덕 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        // 손잡이: 돌린 직후 한 바퀴 (앞으로 감아 넘기는 쪽).
        poseStack.pushPose();
        poseStack.translate(0.0F, PIVOT_Y, PIVOT_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(-360.0F * maker.getTurn(partialTick)));
        poseStack.translate(0.0F, -PIVOT_Y, -PIVOT_Z);
        BakedModel crank = Minecraft.getInstance().getModelManager().getModel(CRANK_MODEL);
        blockRenderer.getModelRenderer().tesselateBlock(maker.getLevel(), crank, state, maker.getBlockPos(),
                poseStack, bufferSource.getBuffer(RenderType.solid()), false, RandomSource.create(),
                state.getSeed(maker.getBlockPos()), packedOverlay, ModelData.EMPTY, RenderType.solid());
        poseStack.popPose();

        // 롤러 위에 넣은 반죽, 앞 받이에 나온 면 (둘 다 눕힌다).
        flat(maker.getInput(), 8.0F, 11.2F, 8.0F, DOUGH_SIZE, poseStack, bufferSource, packedLight, packedOverlay, maker, seed);
        flat(maker.getOutput(), 8.0F, 2.65F, 2.5F, NOODLE_SIZE, poseStack, bufferSource, packedLight, packedOverlay, maker, seed + 1);
        poseStack.popPose();
    }

    private void flat(ItemStack stack, float x, float y, float z, float size, PoseStack poseStack,
                      MultiBufferSource bufferSource, int packedLight, int packedOverlay, PastaMakerBlockEntity maker,
                      int seed) {
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        ItemSize.scaleTo(size, stack, itemRenderer, poseStack);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                bufferSource, maker.getLevel(), seed);
        poseStack.popPose();
    }
}
