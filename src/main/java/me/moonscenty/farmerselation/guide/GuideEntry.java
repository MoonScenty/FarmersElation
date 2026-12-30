package me.moonscenty.farmerselation.guide;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

/**
 * 책의 한 항목. 글로 된 장이거나, 아이템 하나 또는 한 작물·나무에서 나온 아이템의 묶음이다.
 *
 * @param paragraphs 글의 문단 수. 아이템 항목은 0이다.
 * @param items      장이면 아이콘으로 쓸 하나. 묶음이면 첫째가 대표다.
 * @param tree       나무 묶음이면 열매 이름에 "나무"를 붙여 부른다.
 */
public record GuideEntry(String id, GuideCategory category, int paragraphs, List<Item> items, boolean tree) {
    public boolean isChapter() {
        return paragraphs > 0;
    }

    public Item getIcon() {
        return items.getFirst();
    }

    public Component getName() {
        if (isChapter())
            return Component.translatable(key("chapter"));
        if (tree)
            return Component.translatable(FarmersElation.MOD_ID + ".guide.tree", GuideBook.getFruit(this).getDescription());
        // 낫이나 숙성통처럼 이름으로 묶은 것은 묶음의 이름으로 부른다.
        if (items.size() > 1 && items.stream().noneMatch(item -> BuiltInRegistries.ITEM.getKey(item).getPath().equals(id)))
            return Component.translatable(key("group"));
        return getIcon().getDescription();
    }

    public Component getParagraph(int index, Object... values) {
        return Component.translatable(key("chapter") + "." + (index + 1), values);
    }

    private String key(String kind) {
        return FarmersElation.MOD_ID + ".guide." + kind + "." + id;
    }
}
