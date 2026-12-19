package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.SeasoningShelfBlock;
import me.moonscenty.farmerselation.block.entity.SeasoningShelfBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** 조미료 선반 칸마다 조미료 하나를 앞을 보게 세워 그린다. 선반은 블록 상태 모델이 그린다. */
public class SeasoningShelfRenderer implements BlockEntityRenderer<SeasoningShelfBlockEntity> {
    /** 줄마다 널 윗면 높이 (픽셀). */
    private static final float[] BOARDS = {1.0F, 8.5F};
    /** 아이템이 서는 깊이 (픽셀, 턱과 뒤판 사이). */
    private static final float DEPTH = 13.0F;
    /** 아이템 크기 (픽셀): 칸 너비(4.7픽셀)에 맞춘다. */
    private static final float SIZE = 4.7F;

    private final ItemRenderer itemRenderer;

    public SeasoningShelfRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SeasoningShelfBlockEntity shelf, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (shelf.getLevel() == null) {
            return;
        }
        // 와인 보관대 렌더러와 같은 방향 잡기: 북쪽이 앞인 모델을 FACING으로 돌린다.
        float facing = shelf.getBlockState().getValue(SeasoningShelfBlock.FACING).toYRot() + 180.0F;
        int seed = (int) shelf.getBlockPos().asLong();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        for (int slot = 0; slot < SeasoningShelfBlockEntity.SLOTS; slot++) {
            ItemStack stack = shelf.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float x = 1.0F + 14.0F * (slot % SeasoningShelfBlockEntity.COLUMNS + 0.5F) / SeasoningShelfBlockEntity.COLUMNS;
            float y = BOARDS[slot / SeasoningShelfBlockEntity.COLUMNS] + SIZE / 2.0F;
            poseStack.pushPose();
            poseStack.translate(x / 16.0F, y / 16.0F, DEPTH / 16.0F);
            ItemSize.scaleTo(SIZE, stack, itemRenderer, poseStack);
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                    bufferSource, shelf.getLevel(), seed + slot);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
