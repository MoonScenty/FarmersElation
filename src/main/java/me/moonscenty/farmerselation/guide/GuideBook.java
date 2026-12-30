package me.moonscenty.farmerselation.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.DimensionFertilizable;
import me.moonscenty.farmerselation.block.Greenhouse;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;

/**
 * 요리책에 실리는 모든 항목. 작물·나무·포도는 수확물과 씨앗, 야생 작물, 상자처럼 거기서 나온 것을 한 항목으로 묶는다.
 * 어디에도 넣지 않은 아이템은 음식이면 요리나 음료, 아니면 재료로 들어가므로 빠지는 것이 없다.
 */
public final class GuideBook {
    /** 이름으로 묶는 것. 먼저 맞는 것이 이긴다. */
    private static final Map<String, Pattern> GROUPS = new LinkedHashMap<>();

    static {
        group("crystal_wood", "(stripped_)?crystal_(log|wood|planks|slab|stairs|fence|fence_gate|door|trapdoor|button"
                + "|pressure_plate|sign|hanging_sign|boat|chest_boat|leaves)");
        group("aging_barrels", "\\w+_aging_barrel");
        group("sickles", "\\w+_sickle");
        group("trellises", "(grape|iron)_trellis");
        group("irrigation_channels", "(lava_)?irrigation_channel");
    }

    /** 수확물에 딸린 것: 이 꼬리를 떼면 수확물이나 요리의 이름이 된다. */
    private static final List<String> SUFFIXES = List.of("_sapling", "_leaves", "_log", "_crate", "_bag", "_bunch", "_seeds",
            "_slice", "_string", "_braid", "_block");

    /** 씨앗이 심기는 블록의 이름과 수확물의 이름이 다른 것. */
    private static final Map<String, String> ALIASES = Map.of("vanilla_vine", "vanilla_bean", "tea", "tea_leaves",
            "coffee", "coffee_cherries");

    /** 갈래마다 맨 앞에 싣는 것과 그 순서. 이름에서 갈래를 알 수 없는 것도 여기서 정한다. 묶음은 묶음의 이름으로 적는다. */
    private static final Map<GuideCategory, String> ORDER = Map.of(
            GuideCategory.GRAPES, """
                    grape_cutting trellises pruning_shears grape_basket grape_juice young_wine aging_barrels
                    aged_wine bottling_station empty_wine_bottle cork bottled_wine wine_cooler wine_rack wine_glass
                    glass_of_wine""",
            GuideCategory.NETHER, """
                    volcanic_soil rich_volcanic_soil crimson_farmland warped_farmland rich_soul_soil ash_compost
                    rich_basalt magma_fertilizer soul_fertilizer nether_greenhouse_glass""",
            GuideCategory.END, """
                    end_soil rich_end_soil void_farmland starlight_farmland chorus_compost void_fertilizer
                    starlight_fertilizer rich_end_stone end_energy_crystal starlight_lantern ender_hive end_greenhouse_glass
                    crystal_wood""",
            GuideCategory.STATIONS, """
                    millstone kneading_board baking_oven steamer mortar food_press grill deep_fryer drying_rack
                    smokehouse rotisserie pasta_maker fermentation_jar preserving_jar aging_rack butter_churn
                    cheese_station yeast_cultivator fermentation_vat compost_bin""",
            GuideCategory.TOOLS, """
                    cookbook sickles fruit_picker seed_pouch fertilizer_pouch fertilizer_spreader sprinkler
                    irrigation_channels scarecrow large_pot sapling_pot produce_basket seasoning_shelf serving_plate
                    beer_mug""");

    private static List<GuideEntry> entries;
    private static Map<Item, GuideEntry> byItem;

    private GuideBook() {
    }

    private static void group(String id, String pattern) {
        GROUPS.put(id, Pattern.compile(pattern));
    }

    /** 이 모드의 아이템. 이름공간을 붙이면 다른 모드나 바닐라의 것도 찾는다. */
    static Item item(String id) {
        ResourceLocation name = id.contains(":") ? ResourceLocation.parse(id) : FarmersElation.id(id);
        return BuiltInRegistries.ITEM.getOptional(name)
                .orElseThrow(() -> new IllegalStateException("No such item: " + id));
    }

    public static List<GuideEntry> getEntries() {
        if (entries == null)
            build();
        return entries;
    }

    public static List<GuideEntry> getEntries(GuideCategory category) {
        return getEntries().stream().filter(entry -> entry.category() == category).toList();
    }

    /** 이 아이템이 실린 항목. 이 모드의 것이 아니면 null */
    public static GuideEntry find(Item item) {
        getEntries();
        return byItem.get(item);
    }

    /** 아이템의 설명. 아이템마다 쓴 것이 묶음에 쓴 것보다 먼저다. 없으면 null */
    public static Component getDescription(Item item) {
        GuideEntry entry = find(item);
        if (entry == null)
            return null;
        for (String id : List.of(BuiltInRegistries.ITEM.getKey(item).getPath(), entry.id(), getKind(entry))) {
            String key = FarmersElation.MOD_ID + ".guide.item." + id;
            if (Language.getInstance().has(key))
                return Component.translatable(key);
        }
        return null;
    }

    /** 놓고 먹는 음식처럼 다루는 법이 같은 것끼리 나누어 쓰는 설명의 이름. */
    private static String getKind(GuideEntry entry) {
        for (Item item : entry.items())
            if (item instanceof BlockItem block) {
                if (block.getBlock() instanceof vectorwing.farmersdelight.common.block.FeastBlock)
                    return "feast";
                if (block.getBlock() instanceof vectorwing.farmersdelight.common.block.PieBlock)
                    return "sliced";
            }
        return "";
    }

    /** 나무 묶음의 열매. 사과나무처럼 열매가 바닐라 것이면 그것을 쓴다. */
    public static Item getFruit(GuideEntry entry) {
        return BuiltInRegistries.ITEM.getOptional(FarmersElation.id(entry.id()))
                .or(() -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(entry.id())))
                .orElse(entry.getIcon());
    }

    private record Anchor(GuideCategory category, boolean tree) {
    }

    private static void build() {
        List<GuideEntry> built = new ArrayList<>();
        chapter(built, "about", "cookbook", 3);
        chapter(built, "farming", "garlic_clove", 4);
        chapter(built, "trees", "orange_sapling", 3);
        chapter(built, "cooking", "baking_oven", 3);
        chapter(built, "wine", "red_grape", 4);
        chapter(built, "dimensions", "nether_greenhouse_glass", 4);
        chapter(built, "exploring", "minecraft:filled_map", 3);

        Map<String, Anchor> anchors = findAnchors();
        Map<String, List<Item>> groups = new LinkedHashMap<>();
        for (var holder : ModItems.ITEMS.getEntries())
            groups.computeIfAbsent(getGroup(holder.getId().getPath(), holder.get(), anchors),
                    key -> new ArrayList<>()).add(holder.get());

        Map<String, GuideCategory> listed = new HashMap<>();
        for (GuideCategory category : GuideCategory.values())
            if (ORDER.containsKey(category))
                for (String id : ORDER.get(category).split("\\s+")) {
                    if (!groups.containsKey(id))
                        throw new IllegalStateException("Nothing to describe: " + id);
                    listed.put(id, category);
                }
        List<GuideEntry> found = new ArrayList<>();
        groups.forEach((id, items) -> {
            Anchor anchor = anchors.get(id);
            GuideCategory category = listed.containsKey(id) ? listed.get(id)
                    : anchor != null ? anchor.category() : classify(items);
            found.add(new GuideEntry(id, category, 0, putFirst(id, items), anchor != null && anchor.tree()));
        });
        for (GuideCategory category : GuideCategory.values()) {
            if (ORDER.containsKey(category))
                for (String id : ORDER.get(category).split("\\s+"))
                    found.stream().filter(entry -> entry.id().equals(id)).forEach(built::add);
            found.stream().filter(entry -> entry.category() == category && listed.get(entry.id()) != category)
                    .forEach(built::add);
        }

        Map<Item, GuideEntry> index = new HashMap<>();
        for (GuideEntry entry : built)
            if (!entry.isChapter())
                entry.items().forEach(item -> index.put(item, entry));
        byItem = Map.copyOf(index);
        entries = List.copyOf(built);
    }

    /** 작물·나무·포도의 이름과 그 갈래. 씨앗이 심기는 블록과 묘목, 포도 덩굴에서 찾는다. */
    private static Map<String, Anchor> findAnchors() {
        Map<String, Anchor> anchors = new LinkedHashMap<>();
        ModBlocks.GRAPE_VINES.forEach(vine -> anchors.put(
                BuiltInRegistries.ITEM.getKey(vine.get().getGrape().asItem()).getPath(),
                new Anchor(GuideCategory.GRAPES, false)));
        for (var holder : ModItems.ITEMS.getEntries()) {
            String id = holder.getId().getPath();
            Item item = holder.get();
            if (id.endsWith("_sapling") && item instanceof BlockItem sapling)
                anchors.putIfAbsent(id.substring(0, id.length() - "_sapling".length()),
                        new Anchor(getHome(sapling.getBlock(), GuideCategory.TREES), true));
            String crop = getCrop(item);
            if (crop != null)
                anchors.putIfAbsent(crop, new Anchor(getHome(((BlockItem) item).getBlock(), GuideCategory.CROPS), false));
        }
        return anchors;
    }

    /** 씨앗이 심기는 작물의 이름. 씨앗이 아니면 null */
    private static String getCrop(Item item) {
        if (!(item instanceof ItemNameBlockItem seed))
            return null;
        String block = BuiltInRegistries.BLOCK.getKey(seed.getBlock()).getPath();
        for (String suffix : List.of("_crop", "_stem"))
            if (block.endsWith(suffix))
                block = block.substring(0, block.length() - suffix.length());
        return ALIASES.getOrDefault(block, block);
    }

    /** 네더나 엔드에서만 자라는 것은 그 차원의 갈래로 보낸다. */
    private static GuideCategory getHome(Block block, GuideCategory overworld) {
        if (block instanceof DimensionFertilizable crop && crop.climate() != null)
            return crop.climate() == Greenhouse.Climate.NETHER ? GuideCategory.NETHER : GuideCategory.END;
        return overworld;
    }

    private static String getGroup(String id, Item item, Map<String, Anchor> anchors) {
        for (var group : GROUPS.entrySet())
            if (group.getValue().matcher(id).matches())
                return group.getKey();
        if (anchors.containsKey(id))
            return id;
        if (id.startsWith("wild_")) {
            String wild = id.substring("wild_".length());
            wild = ALIASES.getOrDefault(wild, wild);
            if (anchors.containsKey(wild))
                return wild;
        }
        String crop = getCrop(item);
        if (crop != null && anchors.containsKey(crop))
            return crop;
        // 벗긴 원목은 그 나무로.
        if (id.startsWith("stripped_"))
            id = id.substring("stripped_".length());
        for (String suffix : SUFFIXES)
            if (id.endsWith(suffix)) {
                String base = id.substring(0, id.length() - suffix.length());
                if (anchors.containsKey(base) || BuiltInRegistries.ITEM.containsKey(FarmersElation.id(base)))
                    return base;
            }
        if (id.endsWith("_bush") && anchors.containsKey(id.substring(0, id.length() - "_bush".length())))
            return id.substring(0, id.length() - "_bush".length());
        return id;
    }

    /** 이름이 같은 것을 대표로 앞에 둔다. */
    private static List<Item> putFirst(String id, List<Item> items) {
        List<Item> sorted = new ArrayList<>(items);
        sorted.stream().filter(item -> BuiltInRegistries.ITEM.getKey(item).getPath().equals(id)).findFirst()
                .ifPresent(first -> {
                    sorted.remove(first);
                    sorted.addFirst(first);
                });
        return List.copyOf(sorted);
    }

    /** 이름으로 갈래를 정하지 않은 것: 마시는 것은 음료, 먹는 것은 요리, 놓는 장비는 조리 도구, 나머지는 재료. */
    private static GuideCategory classify(List<Item> items) {
        if (items.stream().anyMatch(item -> item.getDefaultInstance().getUseAnimation() == UseAnim.DRINK))
            return GuideCategory.DRINKS;
        if (items.stream().anyMatch(item -> item.components().has(DataComponents.FOOD)))
            return GuideCategory.DISHES;
        if (items.stream().anyMatch(item -> item instanceof BlockItem block && block.getBlock() instanceof EntityBlock))
            return GuideCategory.STATIONS;
        return GuideCategory.INGREDIENTS;
    }

    private static void chapter(List<GuideEntry> built, String id, String icon, int paragraphs) {
        built.add(new GuideEntry(id, GuideCategory.BASICS, paragraphs, List.of(item(icon)), false));
    }
}
