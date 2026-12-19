package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.farmerselation.block.AgingRackBlock;
import me.moonscenty.farmerselation.block.entity.AgingRackBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * 숙성 선반 네 칸(아래 왼쪽·오른쪽, 위 왼쪽·오른쪽)에 올린 것을 그린다.
 * 치즈 덩이처럼 놓을 수 있는 블록은 블록 모델을 작게 줄여 선반에 앉히고, 다른 아이템은 앞을 보게 세워 그린다.
 */
public class AgingRackRenderer implements BlockEntityRenderer<AgingRackBlockEntity> {
    /** 칸별 {x, 선반 윗면 y} (북쪽 기준 픽셀). 깊이는 선반 가운데(z 7.5). */
    private static final float[][] SPOTS = {
            {4.6F, 1.0F}, {11.4F, 1.0F}, {4.6F, 8.5F}, {11.4F, 8.5F},
    };
    private static final float DEPTH = 7.5F;
    /** 블록 모델은 16픽셀 크기라 0.55배(치즈 덩이 지름 6.6픽셀)로 줄인다. */
    private static final float BLOCK_SCALE = 0.55F;
    /** 세워 그리는 아이템 크기 (픽셀): 선반 윗면에 닿고 칸(너비 6.8, 높이 7)에 들게 한다. */
    private static final float ITEM_SIZE = 6.0F;

    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public AgingRackRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(AgingRackBlockEntity rack, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        if (rack.getLevel() == null) {
            return;
        }
        BlockState state = rack.getBlockState();
        float facing = state.hasProperty(AgingRackBlock.FACING)
                ? state.getValue(AgingRackBlock.FACING).toYRot() + 180.0F : 0.0F;
        int seed = (int) rack.getBlockPos().asLong();
        poseStack.pushPose();
        // 블록 상태의 y 회전은 위에서 볼 때 시계 방향이라 -Y축 회전과 같다 (화덕 렌더러와 같다).
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        for (int slot = 0; slot < AgingRackBlockEntity.SLOTS; slot++) {
            ItemStack stack = rack.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float[] spot = SPOTS[slot];
            poseStack.pushPose();
            if (stack.getItem() instanceof BlockItem blockItem) {
                poseStack.translate((spot[0] - 8.0F * BLOCK_SCALE) / 16.0F, spot[1] / 16.0F,
                        (DEPTH - 8.0F * BLOCK_SCALE) / 16.0F);
                poseStack.scale(BLOCK_SCALE, BLOCK_SCALE, BLOCK_SCALE);
                blockRenderer.renderSingleBlock(blockItem.getBlock().defaultBlockState(), poseStack, bufferSource,
                        packedLight, packedOverlay, ModelData.EMPTY, null);
            } else {
                poseStack.translate(spot[0] / 16.0F, (spot[1] + ITEM_SIZE / 2.0F) / 16.0F, DEPTH / 16.0F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F)); // 앞(북쪽)에서 앞면이 보이게
                ItemSize.scaleTo(ITEM_SIZE, stack, itemRenderer, poseStack);
                itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack,
                        bufferSource, rack.getLevel(), seed + slot);
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
