package me.moonscenty.farmerselation.item;

import java.util.Map;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vectorwing.farmersdelight.common.item.DrinkableItem;

/**
 * 포도즙. 압착기로 포도를 짜 유리병에 받는다. 아이템은 하나이고 품종은 {@link ModDataComponents#GRAPE}에 담긴다.
 * <ul>
 *   <li>이름: 품종마다 item.farmerselation.grape_juice.&lt;포도 이름&gt; (예: 적포도 주스). 품종이 없으면 그냥 포도 주스.</li>
 *   <li>그림: 병(layer0)은 그대로, 과즙과 병 옆 송이(layer1)에 품종 색을 입힌다 ({@link #color}).</li>
 * </ul>
 * 다른 주스처럼 배가 불러도 마실 수 있고 마시면 빈 병이 남는다.
 */
public class GrapeJuiceItem extends DrinkableItem {
    /** 품종이 없을 때 과즙 색. */
    public static final int DEFAULT_COLOR = 0x7A3A9E;
    /** 품종별 과즙 색: 포도 껍질 가운데 톤에 맞췄다. */
    private static final Map<Supplier<? extends Item>, Integer> COLORS = Map.of(
            ModItems.RED_GRAPE, 0xC03A44,
            ModItems.WHITE_GRAPE, 0xDFE07A,
            ModItems.BLACK_GRAPE, 0x7A3A9E,
            ModItems.PINK_GRAPE, 0xEC80A8,
            ModItems.MUSCAT_GRAPE, 0xE8E89A,
            ModItems.GOLDEN_GRAPE, 0xF6C53C,
            ModItems.FROST_GRAPE, 0x96B8E8,
            ModItems.WILD_GRAPE, 0x5A4A8C);

    public GrapeJuiceItem(Properties properties) {
        super(properties);
    }

    /** 이 품종의 포도즙 한 병. */
    public static ItemStack of(ItemLike grape) {
        ItemStack stack = new ItemStack(ModItems.GRAPE_JUICE.get());
        stack.set(ModDataComponents.GRAPE.get(), grape.asItem());
        return stack;
    }

    /** 품종별 이름 번역 키: item.farmerselation.grape_juice.&lt;포도 이름&gt;. */
    public String varietyDescriptionId(Item grape) {
        return getDescriptionId() + "." + BuiltInRegistries.ITEM.getKey(grape).getPath();
    }

    @Override
    public Component getName(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        return grape == null ? super.getName(stack) : Component.translatable(varietyDescriptionId(grape));
    }

    /** 과즙 색 (RGB). 품종을 모르면 {@link #DEFAULT_COLOR}. */
    public static int color(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        if (grape != null) {
            for (var entry : COLORS.entrySet()) {
                if (entry.getKey().get() == grape) {
                    return entry.getValue();
                }
            }
        }
        return DEFAULT_COLOR;
    }
}
