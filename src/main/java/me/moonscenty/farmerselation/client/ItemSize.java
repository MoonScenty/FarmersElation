package me.moonscenty.farmerselation.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 장비 위에 {@link ItemDisplayContext#FIXED}로 그리는 아이템의 크기 맞추기.
 * FIXED 배율은 모델마다 다르다: 평면 아이템은 1배(16픽셀), 블록 모델 아이템은 보통 0.5배(8픽셀).
 * 그 배율로 나눠 어느 쪽이든 같은 픽셀 크기로 보이게 한다.
 */
final class ItemSize {
    private ItemSize() {
    }

    /** 이어서 FIXED로 그릴 아이템의 한 변이 pixels 픽셀이 되도록 줄인다. */
    static void scaleTo(float pixels, ItemStack stack, ItemRenderer itemRenderer, PoseStack poseStack) {
        float fixed = itemRenderer.getModel(stack, null, null, 0).getTransforms().getTransform(ItemDisplayContext.FIXED).scale.x();
        float scale = pixels / 16.0F / (fixed > 0.0F ? fixed : 1.0F);
        poseStack.scale(scale, scale, scale);
    }
}
