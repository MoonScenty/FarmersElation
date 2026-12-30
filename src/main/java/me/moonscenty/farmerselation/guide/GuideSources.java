package me.moonscenty.farmerselation.guide;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.world.ModVillagerTrades;
import me.moonscenty.farmerselation.world.ModVillagerTrades.Sell;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;

/**
 * 아이템을 얻는 곳: 야생 작물·나무가 나는 바이옴, 파는 주민, 구조물 상자, 떨어뜨리는 몹.
 * 바이옴은 서버가 보낸 바이옴 태그에서 읽으므로 데이터팩으로 바꾼 것도 그대로 보인다.
 * 상자와 몹의 전리품은 클라이언트가 받지 못하므로 데이터 생성이 만든 목록(assets/farmerselation/guide/loot.json)을 읽는다.
 */
public final class GuideSources {
    private static final String KEY = FarmersElation.MOD_ID + ".guide.source.";
    private static final String LOOT = "/assets/" + FarmersElation.MOD_ID + "/guide/loot.json";

    /** 누가 파는가: 직업 이름 키와, 그 거래 목록이 어느 마을에서만 나오는지. */
    private record Seller(Supplier<Component> name, List<Sell> sells, boolean desert) {
    }

    private static List<Seller> sellers;
    /** 구조물 이름 → 상자에서 나오는 것. */
    private static Map<String, List<Item>> chests;
    /** 몹 → 떨어뜨리는 것. */
    private static Map<EntityType<?>, List<Item>> mobs;

    private GuideSources() {
    }

    /** 이 항목에서 지금 보는 아이템을 얻는 곳. 한 줄에 한 가지씩. */
    public static List<Component> find(GuideEntry entry, Item item, HolderLookup.Provider registries) {
        List<Component> lines = new ArrayList<>();
        List<Component> biomes = new ArrayList<>();
        // 야생 작물·덤불·묘목의 이름에서 그것이 나는 바이옴 태그를 찾는다 (wild_tea → spawns_wild_tea, red_grape_bush →
        // spawns_wild_red_grape, apple_sapling → spawns_apple_tree).
        List<String> tags = new ArrayList<>(List.of("spawns_wild_" + entry.id(), "spawns_" + entry.id() + "_tree"));
        for (Item each : entry.items()) {
            String id = BuiltInRegistries.ITEM.getKey(each).getPath();
            if (id.startsWith("wild_"))
                tags.add("spawns_" + id);
            if (id.endsWith("_bush"))
                tags.add("spawns_wild_" + id.substring(0, id.length() - "_bush".length()));
            if (each instanceof net.minecraft.world.item.ItemNameBlockItem seed)
                tags.add("spawns_wild_" + BuiltInRegistries.BLOCK.getKey(seed.getBlock()).getPath().replaceAll("_(crop|stem)$", ""));
            if (id.endsWith("_sapling"))
                tags.add("spawns_" + id.substring(0, id.length() - "_sapling".length()) + "_tree");
        }
        for (String tag : tags)
            registries.lookup(Registries.BIOME).flatMap(biome -> biome.get(TagKey.create(Registries.BIOME,
                    FarmersElation.id(tag)))).ifPresent(set -> set.forEach(holder -> holder.unwrapKey()
                            .map(key -> Component.translatable(Util.makeDescriptionId("biome", key.location())))
                            .filter(name -> !biomes.contains(name)).ifPresent(biomes::add)));
        add(lines, "wild", biomes);

        List<Component> traders = new ArrayList<>();
        for (Seller seller : getSellers())
            for (Sell sell : seller.sells)
                if (sell.item().get() == item || sell.grape() != null && sell.grape().get() == item) {
                    Component name = seller.desert ? text("trade.desert", seller.name.get()) : seller.name.get();
                    Component level = sell.level() == 0 && seller.sells == ModVillagerTrades.WANDERER_SELLS
                            ? null : seller.sells == ModVillagerTrades.WANDERER_SELLS ? text("trade.rare")
                                    : Component.translatable("merchant.level." + sell.level());
                    Component trade = level == null ? name : text("trade.level", name, level);
                    if (sell.item().get() != item)
                        trade = text("trade.cutting", trade, sell.item().get().getDescription());
                    if (!traders.contains(trade))
                        traders.add(trade);
                }
        add(lines, "trade", traders);

        List<Component> structures = new ArrayList<>();
        getChests().forEach((structure, loot) -> {
            if (loot.contains(item))
                structures.add(text("structure." + structure));
        });
        add(lines, "chest", structures);

        List<Component> killed = new ArrayList<>();
        getMobs().forEach((mob, loot) -> {
            if (loot.contains(item))
                killed.add(mob.getDescription());
        });
        add(lines, "mob", killed);
        return lines;
    }

    private static void add(List<Component> lines, String kind, List<Component> names) {
        if (names.isEmpty())
            return;
        MutableComponent joined = Component.empty();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0)
                joined.append(", ");
            joined.append(names.get(i));
        }
        lines.add(text(kind, joined));
    }

    private static Component text(String key, Object... values) {
        return Component.translatable(KEY + key, values);
    }

    private static List<Seller> getSellers() {
        if (sellers == null) {
            Supplier<Component> farmer = () -> profession(VillagerProfession.FARMER);
            Supplier<Component> vintner = () -> profession(me.moonscenty.farmerselation.registry.ModVillagers.VINTNER.get());
            Supplier<Component> chef = () -> profession(me.moonscenty.farmerselation.registry.ModVillagers.CHEF.get());
            sellers = List.of(new Seller(farmer, ModVillagerTrades.FARMER_SELLS, false),
                    new Seller(farmer, ModVillagerTrades.DESERT_FARMER_SELLS, true),
                    new Seller(vintner, ModVillagerTrades.VINTNER_SELLS, false),
                    new Seller(chef, ModVillagerTrades.CHEF_SELLS, false),
                    new Seller(chef, ModVillagerTrades.DESERT_CHEF_SELLS, true),
                    new Seller(EntityType.WANDERING_TRADER::getDescription, ModVillagerTrades.WANDERER_SELLS, false));
        }
        return sellers;
    }

    /** 바닐라가 주민 머리 위에 띄우는 직업 이름과 같은 키. */
    private static Component profession(VillagerProfession profession) {
        ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        return Component.translatable(EntityType.VILLAGER.getDescriptionId() + "."
                + (id.getNamespace().equals("minecraft") ? "" : id.getNamespace() + ".") + id.getPath());
    }

    public static Map<String, List<Item>> getChests() {
        if (chests == null)
            load();
        return chests;
    }

    public static Map<EntityType<?>, List<Item>> getMobs() {
        if (mobs == null)
            load();
        return mobs;
    }

    private static void load() {
        Map<String, List<Item>> chestLoot = new LinkedHashMap<>();
        Map<EntityType<?>, List<Item>> mobLoot = new LinkedHashMap<>();
        try (InputStream in = GuideSources.class.getResourceAsStream(LOOT)) {
            if (in != null) {
                JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                json.getAsJsonObject("chests").entrySet().forEach(each -> chestLoot.put(each.getKey(), items(each.getValue())));
                json.getAsJsonObject("mobs").entrySet().forEach(each -> BuiltInRegistries.ENTITY_TYPE
                        .getOptional(ResourceLocation.parse(each.getKey()))
                        .ifPresent(mob -> mobLoot.put(mob, items(each.getValue()))));
            }
        } catch (IOException | RuntimeException exception) {
            FarmersElation.LOGGER.warn("Could not read the cookbook loot list", exception);
        }
        chests = Collections.unmodifiableMap(chestLoot);
        mobs = Collections.unmodifiableMap(mobLoot);
    }

    private static List<Item> items(JsonElement names) {
        List<Item> items = new ArrayList<>();
        names.getAsJsonArray().forEach(name -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(name.getAsString()))
                .ifPresent(items::add));
        return List.copyOf(items);
    }
}
