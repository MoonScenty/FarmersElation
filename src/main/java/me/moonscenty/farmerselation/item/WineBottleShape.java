package me.moonscenty.farmerselation.item;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 병입 와인의 품종별 병 모양. 품종마다 병 그림(item/bottled_wine_&lt;품종&gt;)이 따로 있고,
 * 아이템 모델은 아이템 속성 {@link #PROPERTY} 값으로 품종 모델을 고른다 (모델 overrides).
 * 품종이 없는 병은 기본 그림(초록 병 + 품종 색 상표)을 쓴다.
 */
public final class WineBottleShape {
    /** 품종 번호 속성. 품종 없음은 0, i번째 품종은 {@link #threshold}(i). */
    public static final ResourceLocation PROPERTY = ResourceLocation.fromNamespaceAndPath(FarmersElation.MOD_ID, "variety");

    private WineBottleShape() {
    }

    /** 병 모양이 있는 품종, 번호 순서. 드래곤 와인은 품종 자리에 드래곤베리가 든다. */
    public static List<DeferredItem<? extends Item>> grapes() {
        return List.<DeferredItem<? extends Item>>of(ModItems.RED_GRAPE, ModItems.WHITE_GRAPE, ModItems.BLACK_GRAPE, ModItems.PINK_GRAPE,
                ModItems.MUSCAT_GRAPE, ModItems.GOLDEN_GRAPE, ModItems.FROST_GRAPE, ModItems.WILD_GRAPE,
                ModItems.CRIMSON_GRAPE, ModItems.SOUL_GRAPE, ModItems.VOID_GRAPE, ModItems.STARLIGHT_GRAPE,
                ModItems.DRAGON_BERRY);
    }

    /** i번째 품종의 속성 값. 속성 값은 0~1로 잘리므로 1/16 간격 (2진수로 딱 떨어져 비교가 어긋나지 않는다). */
    public static float threshold(int index) {
        return (index + 1) / 16F;
    }

    /** 이 병의 품종 번호 ({@link #grapes()} 순서). 품종이 없거나 모양이 없는 품종이면 -1. */
    public static int index(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        if (grape != null) {
            List<DeferredItem<? extends Item>> grapes = grapes();
            for (int i = 0; i < grapes.size(); i++) {
                if (grapes.get(i).get() == grape) {
                    return i;
                }
            }
        }
        return -1;
    }

    /** 이 병의 속성 값. 품종이 없거나 모양이 없는 품종이면 0. */
    public static float value(ItemStack stack) {
        int index = index(stack);
        return index < 0 ? 0F : threshold(index);
    }

    /** 품종 이름: 포도 이름에서 _grape를 뗀 것 (예: red, 드래곤 와인은 dragon_berry). 레지스트리 전에도 쓸 수 있게 id에서 뗀다. */
    public static List<String> grapeNames() {
        return grapes().stream().map(grape -> grape.getId().getPath().replace("_grape", "")).toList();
    }

    /** 품종 모델·텍스처 이름: bottled_wine_&lt;품종 이름&gt; (예: bottled_wine_red). */
    public static String modelName(Item grape) {
        return "bottled_wine_" + BuiltInRegistries.ITEM.getKey(grape).getPath().replace("_grape", "");
    }
}
