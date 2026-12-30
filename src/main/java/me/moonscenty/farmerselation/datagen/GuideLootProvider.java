package me.moonscenty.farmerselation.datagen;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 요리책이 "구조물 상자"와 "몹"으로 적는 목록. 전리품 표는 서버에만 있어 클라이언트의 책이 읽지 못하므로,
 * 이 모드가 만드는 상자·몹 전리품 표에서 이 모드 아이템의 이름만 뽑아 assets/farmerselation/guide/loot.json에 둔다.
 * 포도 삽목처럼 품종을 단 것은 그 포도로도 센다.
 */
record GuideLootProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) implements DataProvider {
    /** 이 모드의 몹 전리품 표가 더해지는 몹. */
    private static final Map<String, EntityType<?>> MOBS = Map.of(
            ModMobDropLootProvider.STRIDER.location().getPath(), EntityType.STRIDER,
            ModMobDropLootProvider.HOGLIN.location().getPath(), EntityType.HOGLIN);

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return lookup.thenCompose(registries -> {
            JsonObject chests = new JsonObject();
            new ModChestLootProvider(registries).generate((key, builder) -> chests.add(
                    key.location().getPath().substring("chests/".length()), names(registries, builder.build())));
            JsonObject mobs = new JsonObject();
            new ModMobDropLootProvider(registries).generate((key, builder) -> mobs.add(
                    EntityType.getKey(MOBS.get(key.location().getPath())).toString(), names(registries, builder.build())));
            JsonObject json = new JsonObject();
            json.add("chests", chests);
            json.add("mobs", mobs);
            return DataProvider.saveStable(cache, json, output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                    .resolve(FarmersElation.MOD_ID).resolve("guide").resolve("loot.json"));
        });
    }

    private static JsonArray names(HolderLookup.Provider registries, LootTable table) {
        Set<String> found = new LinkedHashSet<>();
        collect(LootTable.DIRECT_CODEC.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), table)
                .getOrThrow(), found);
        JsonArray names = new JsonArray();
        found.forEach(names::add);
        return names;
    }

    /** 전리품 항목의 아이템 이름과, 거기 단 포도 품종. */
    private static void collect(JsonElement element, Set<String> found) {
        if (element.isJsonArray())
            element.getAsJsonArray().forEach(each -> collect(each, found));
        if (!element.isJsonObject())
            return;
        JsonObject object = element.getAsJsonObject();
        if (object.has("type") && object.get("type").getAsString().equals("minecraft:item"))
            mine(object.get("name").getAsString(), found);
        if (object.has(FarmersElation.MOD_ID + ":grape") && object.get(FarmersElation.MOD_ID + ":grape").isJsonPrimitive())
            mine(object.get(FarmersElation.MOD_ID + ":grape").getAsString(), found);
        object.entrySet().forEach(entry -> collect(entry.getValue(), found));
    }

    private static void mine(String name, Set<String> found) {
        if (name.startsWith(FarmersElation.MOD_ID + ":"))
            found.add(name);
    }

    @Override
    public String getName() {
        return "Cookbook loot list";
    }
}
