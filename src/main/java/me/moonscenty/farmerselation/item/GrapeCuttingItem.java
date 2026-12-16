package me.moonscenty.farmerselation.item;

import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * 포도 삽목 (설계 문서 5.2: 포도 종자 또는 삽목을 심는다). 포도 수확 가위로 익은 덩굴을 거둘 때 가끔 나오는 꺾꽂이 가지.
 * 품종은 {@link ModDataComponents#GRAPE}로 갖고, 이름("적포도 삽목")과 이름표 색(layer1, 품종 포도 주스 색)이 품종을 따른다.
 * 지지대에 심으면 포도알로 심을 때보다 한 단계 자란 덩굴(기둥을 덮은 AGE 1)로 시작한다
 * ({@link me.moonscenty.farmerselation.block.GrapeTrellisBlock}).
 */
public class GrapeCuttingItem extends Item {
    public GrapeCuttingItem(Properties properties) {
        super(properties);
    }

    /** 이 품종의 삽목 하나. */
    public static ItemStack of(ItemLike grape) {
        ItemStack stack = new ItemStack(ModItems.GRAPE_CUTTING.get());
        stack.set(ModDataComponents.GRAPE.get(), grape.asItem());
        return stack;
    }

    /** 품종별 이름 번역 키: item.farmerselation.grape_cutting.&lt;포도 이름&gt;. */
    public String varietyDescriptionId(Item grape) {
        return getDescriptionId() + "." + BuiltInRegistries.ITEM.getKey(grape).getPath();
    }

    @Override
    public Component getName(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        return grape == null ? super.getName(stack) : Component.translatable(varietyDescriptionId(grape));
    }

    /** 이름표 색 (RGB): 품종 포도 주스 색(껍질 가운데 톤). */
    public static int tagColor(ItemStack stack) {
        Item grape = stack.get(ModDataComponents.GRAPE.get());
        GrapeDrinkItem juice = ModItems.GRAPE_JUICE.get();
        return grape == null ? juice.color(ItemStack.EMPTY) : juice.color(GrapeDrinkItem.of(juice, grape));
    }
}
