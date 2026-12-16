package me.moonscenty.farmerselation.gametest;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforgespi.language.IModFileInfo;

/**
 * 리소스 검사: 게임 창을 띄우지 않고, 클라이언트가 불러올 때 경고로 나올 빠진 파일을 잡는다.
 * 이 모드의 블록마다 블록 상태, 아이템마다 아이템 모델, 그 모델이 가리키는 (이 모드의) 부모 모델과 텍스처,
 * 영어·한국어 이름이 다 있는지 본다. 바닐라·다른 모드 리소스는 서버에 없어서 건너뛴다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ResourceGameTests {
    private static final String NS = FarmersElation.MOD_ID;

    private ResourceGameTests() {
    }

    @GameTest(template = "empty_5x4x5")
    public static void everyBlockAndItemHasResources(GameTestHelper helper) {
        Check check = new Check();
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (id.getNamespace().equals(NS)) {
                check.blockstate(id);
            }
        }
        Map<String, String> en = check.lang("en_us");
        Map<String, String> ko = check.lang("ko_kr");
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(NS)) {
                continue;
            }
            check.model(ResourceLocation.fromNamespaceAndPath(NS, "item/" + id.getPath()), "아이템 " + id.getPath());
            String key = item.getDescriptionId();
            if (!en.containsKey(key)) {
                check.problem("영어 이름 없음: " + key);
            }
            if (!ko.containsKey(key)) {
                check.problem("한국어 이름 없음: " + key);
            }
        }
        for (String key : en.keySet()) {
            if (!ko.containsKey(key)) {
                check.problem("영어에만 있는 번역: " + key);
            }
        }
        for (String key : ko.keySet()) {
            if (!en.containsKey(key)) {
                check.problem("한국어에만 있는 번역: " + key);
            }
        }
        // 검사가 아무것도 안 보고 지나가지 않았는지 (파일을 못 찾는 경로 문제 등)
        helper.assertTrue(check.checkedModels.size() > 100 && en.size() > 100, "검사한 모델 " + check.checkedModels.size()
                + "개, 번역 " + en.size() + "개");
        List<String> problems = check.problems;
        helper.assertTrue(problems.isEmpty(), problems.size() + "개 빠짐: "
                + String.join(" / ", problems.subList(0, Math.min(problems.size(), 15))));
        helper.succeed();
    }

    private static final class Check {
        private final IModFileInfo mod = ModList.get().getModFileById(NS);
        private final List<String> problems = new ArrayList<>();
        private final Set<ResourceLocation> checkedModels = new HashSet<>();

        void problem(String text) {
            problems.add(text);
        }

        private Path file(String... path) {
            return mod.getFile().findResource(path);
        }

        private JsonObject read(Path path, String what) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            } catch (IOException | RuntimeException e) {
                problem(what + " 읽기 실패: " + e.getMessage());
                return null;
            }
        }

        Map<String, String> lang(String code) {
            Path path = file("assets", NS, "lang", code + ".json");
            Map<String, String> keys = new java.util.HashMap<>();
            if (!Files.exists(path)) {
                problem("번역 파일 없음: " + code);
                return keys;
            }
            JsonObject json = read(path, code);
            if (json != null) {
                json.entrySet().forEach(e -> keys.put(e.getKey(), e.getValue().getAsString()));
            }
            return keys;
        }

        void blockstate(ResourceLocation block) {
            Path path = file("assets", NS, "blockstates", block.getPath() + ".json");
            if (!Files.exists(path)) {
                problem("블록 상태 없음: " + block.getPath());
                return;
            }
            JsonObject json = read(path, "블록 상태 " + block.getPath());
            if (json == null) {
                return;
            }
            String owner = "블록 " + block.getPath();
            if (json.has("variants")) {
                json.getAsJsonObject("variants").entrySet().forEach(e -> models(e.getValue(), owner));
            }
            if (json.has("multipart")) {
                json.getAsJsonArray("multipart").forEach(part -> models(part.getAsJsonObject().get("apply"), owner));
            }
        }

        /** 블록 상태의 모델 자리: {"model": ...} 하나 또는 그 배열 (무작위 회전 등). */
        private void models(JsonElement element, String owner) {
            if (element.isJsonArray()) {
                element.getAsJsonArray().forEach(e -> models(e, owner));
            } else if (element.isJsonObject() && element.getAsJsonObject().has("model")) {
                model(ResourceLocation.parse(element.getAsJsonObject().get("model").getAsString()), owner);
            }
        }

        void model(ResourceLocation model, String owner) {
            if (!model.getNamespace().equals(NS) || !checkedModels.add(model)) {
                return;
            }
            Path path = file("assets", NS, "models", model.getPath() + ".json");
            if (!Files.exists(path)) {
                problem(owner + "의 모델 없음: " + model);
                return;
            }
            JsonObject json = read(path, "모델 " + model);
            if (json == null) {
                return;
            }
            if (json.has("parent")) {
                model(ResourceLocation.parse(json.get("parent").getAsString()), "모델 " + model.getPath());
            }
            if (json.has("textures")) {
                for (var e : json.getAsJsonObject("textures").entrySet()) {
                    String value = e.getValue().getAsString();
                    if (value.startsWith("#")) {
                        continue;
                    }
                    ResourceLocation texture = ResourceLocation.parse(value);
                    if (texture.getNamespace().equals(NS)
                            && !Files.exists(file("assets", NS, "textures", texture.getPath() + ".png"))) {
                        problem("모델 " + model.getPath() + "의 텍스처 없음: " + texture);
                    }
                }
            }
            if (json.has("overrides")) {
                json.getAsJsonArray("overrides").forEach(o ->
                        model(ResourceLocation.parse(o.getAsJsonObject().get("model").getAsString()), "모델 " + model.getPath()));
            }
        }
    }
}
