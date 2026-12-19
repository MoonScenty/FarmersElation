package me.moonscenty.farmerselation.world;

import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * 오버월드 구조물 탐험 지도 (설계 문서 12.5). 지도마다 구조물 태그(farmerselation:on_&lt;이름&gt;_maps) 하나를 가리키고,
 * 지도 이름 번역 키는 filled_map.farmerselation.&lt;이름&gt;. 농부 주민이 팔고, 구조물 상자에는 다음 구조물 지도가 든다.
 * 네더·엔드 구조물은 지도로 찾기 어려워(천장, 공허) 뺀다.
 *
 * @param name      이름 (태그·번역 키)
 * @param structure 지도가 가리키는 구조물
 * @param level     농부 주민의 거래 단계 (3 숙련, 4 전문가, 5 장인)
 * @param emeralds  에메랄드 값 (나침반 하나와 함께 낸다)
 * @param next      이 구조물 상자에 드는 다음 구조물 지도 이름
 */
public record ModStructureMaps(String name, ResourceKey<Structure> structure, int level, int emeralds, String next) {
    public static final List<ModStructureMaps> ALL = List.of(
            new ModStructureMaps("orchard", ModStructures.ORCHARD, 3, 10, "windmill"),
            new ModStructureMaps("windmill", ModStructures.WINDMILL, 3, 10, "bakery"),
            new ModStructureMaps("vineyard", ModStructures.VINEYARD, 4, 12, "winery"),
            new ModStructureMaps("bakery", ModStructures.BAKERY, 4, 12, "tavern"),
            new ModStructureMaps("tavern", ModStructures.TAVERN, 5, 14, "vineyard"),
            new ModStructureMaps("winery", ModStructures.WINERY, 5, 14, "oasis_farm"),
            new ModStructureMaps("oasis_farm", ModStructures.OASIS_FARM, 4, 12, "drying_yard"),
            new ModStructureMaps("drying_yard", ModStructures.DRYING_YARD, 3, 10, "orchard"));

    /** 거래 한 번에 파는 횟수와 주민이 얻는 경험치 (바닐라 지도 제작자의 탐험 지도와 같다). */
    public static final int MAX_USES = 12;
    public static final int VILLAGER_XP = 10;
    /** 구조물 상자에 다음 지도가 들 확률. */
    public static final float CHEST_CHANCE = 0.3F;

    public TagKey<Structure> tag() {
        return TagKey.create(Registries.STRUCTURE, FarmersElation.id("on_" + name + "_maps"));
    }

    public String translationKey() {
        return "filled_map." + FarmersElation.MOD_ID + "." + name;
    }

    /** 지도 위 구조물 표시 (대표 산물 모양). */
    public net.minecraft.core.Holder<net.minecraft.world.level.saveddata.maps.MapDecorationType> decoration() {
        return me.moonscenty.farmerselation.registry.ModMapDecorations.BY_MAP.get(name);
    }

    public static ModStructureMaps byName(String name) {
        return ALL.stream().filter(map -> map.name.equals(name)).findFirst().orElseThrow();
    }
}
