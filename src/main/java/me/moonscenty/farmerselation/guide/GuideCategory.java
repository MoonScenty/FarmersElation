package me.moonscenty.farmerselation.guide;

import java.util.Locale;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/** 요리책의 차례에 나오는 갈래. */
public enum GuideCategory {
    BASICS("cookbook"),
    CROPS("garlic"),
    TREES("orange_sapling"),
    GRAPES("red_grape"),
    NETHER("flame_pepper"),
    END("chorus_tomato"),
    STATIONS("baking_oven"),
    INGREDIENTS("butter"),
    DISHES("bibimbap"),
    DRINKS("green_tea"),
    TOOLS("iron_sickle");

    private final String icon;

    GuideCategory(String icon) {
        this.icon = icon;
    }

    public Item getIcon() {
        return GuideBook.item(icon);
    }

    public String getKey() {
        return FarmersElation.MOD_ID + ".guide.category." + name().toLowerCase(Locale.ROOT);
    }

    public Component getName() {
        return Component.translatable(getKey());
    }
}
