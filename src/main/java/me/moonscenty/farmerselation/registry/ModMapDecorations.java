package me.moonscenty.farmerselation.registry;

import java.util.Map;
import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 구조물 지도 표시 (설계 문서 12.5): 지도마다 대표 산물 모양 표시(포도, 와인병, 사과, 풍차 날개, 빵, 맥주잔)를 단다.
 * 그림은 textures/map/decorations/&lt;이름&gt;.png (8x8, 바닐라 map_decorations 아틀라스가 모든 이름공간에서 모은다).
 * 바닐라 구조물 표시(저택, 바다 유적)처럼 액자 지도에도 보이고, 지도 아이템 무늬를 제 색으로 물들인다.
 */
public final class ModMapDecorations {
    public static final DeferredRegister<MapDecorationType> TYPES = DeferredRegister.create(Registries.MAP_DECORATION_TYPE, FarmersElation.MOD_ID);

    public static final DeferredHolder<MapDecorationType, MapDecorationType> VINEYARD = register("vineyard", 0x7A348C);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> WINERY = register("winery", 0x96202E);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> ORCHARD = register("orchard", 0x4F8A2F);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> WINDMILL = register("windmill", 0xA07A44);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> BAKERY = register("bakery", 0xD9A23A);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> OASIS_FARM = register("oasis_farm", 0xC2A35A);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> DRYING_YARD = register("drying_yard", 0x9C5A2E);
    public static final DeferredHolder<MapDecorationType, MapDecorationType> TAVERN = register("tavern", 0xE87A1E);

    /** 지도 이름(ModStructureMaps.name)별 표시. */
    public static final Map<String, DeferredHolder<MapDecorationType, MapDecorationType>> BY_MAP = Map.of(
            "vineyard", VINEYARD, "winery", WINERY, "orchard", ORCHARD, "windmill", WINDMILL, "bakery", BAKERY,
            "oasis_farm", OASIS_FARM, "drying_yard", DRYING_YARD, "tavern", TAVERN);

    private ModMapDecorations() {
    }

    private static DeferredHolder<MapDecorationType, MapDecorationType> register(String name, int mapColor) {
        // (그림, 액자 지도에 보임, 지도 아이템 무늬 색, 탐험 지도 표시, 개수 세지 않음): 바닐라 저택 표시와 같은 설정
        return TYPES.register(name, () -> new MapDecorationType(FarmersElation.id(name), true, mapColor, true, false));
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }
}
