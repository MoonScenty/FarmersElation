package me.moonscenty.farmerselation.item;

import java.util.Map;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vectorwing.farmersdelight.common.item.DrinkableItem;

/**
 * 품종을 갖는 포도 음료 (포도 주스, 미숙성 와인). 아이템은 하나이고 품종은 {@link ModDataComponents#GRAPE}에 담긴다.
 * <ul>
 *   <li>이름: 품종마다 &lt;아이템 번역 키&gt;.&lt;포도 이름&gt; (예: 적포도 주스, 미숙성 레드 와인). 품종이 없으면 아이템 이름 그대로.</li>
 *   <li>그림: 병(layer0)은 그대로, 내용물(layer1)에 품종 색을 입힌다 ({@link #color}).</li>
 * </ul>
 * 다른 주스처럼 배가 불러도 마실 수 있고 마시면 빈 병이 남는다.
 */
public class GrapeDrinkItem extends DrinkableItem {
    private final Map<Supplier<? extends Item>, Integer> colors;
    private final int defaultColor;

    /**
     * @param colors       품종(포도 아이템)별 내용물 색 (RGB)
     * @param defaultColor 품종이 없거나 색을 모르는 품종일 때 색
     */
    public GrapeDrinkItem(Properties properties, Map<Supplier<? extends Item>, Integer> colors, int defaultColor) {
        super(properties);
        this.colors = colors;
        this.defaultColor = defaultColor;
    }

    /** 이 품종의 음료 한 병. */
    public static ItemStack of(ItemLike drink, ItemLike grape) {
        ItemStack stack = new ItemStack(drink);
        stack.set(ModDataComponents.GRAPE.get(), grape.asItem());
        return stack;
    }

    /** 품종별 이름 번역 키: &lt;아이템 번역 키&gt;.&lt;포도 이름&gt;. */
    public String varietyDescriptionId(Item grape) {
        return getDescriptionId() + "." + BuiltInRegistries.ITEM.getKey(grape).getPath();
    }

    @Override
    public Component getName(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        return grape == null ? super.getName(stack) : Component.translatable(varietyDescriptionId(grape));
    }

    /** 내용물 색 (RGB). 품종을 모르면 기본색. */
    public int color(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        if (grape != null) {
            for (var entry : colors.entrySet()) {
                if (entry.getKey().get() == grape) {
                    return entry.getValue();
                }
            }
        }
        return defaultColor;
    }

    /** 품종 음료면 그 색, 아니면 null. */
    public static Integer colorOf(ItemStack stack) {
        return stack.getItem() instanceof GrapeDrinkItem drink ? drink.color(stack) : null;
    }
}
