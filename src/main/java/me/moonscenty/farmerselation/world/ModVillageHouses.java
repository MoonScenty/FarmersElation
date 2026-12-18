package me.moonscenty.farmerselation.world;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.ProcessorLists;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * 마을 직업 집 (설계 문서 12.9): 바닐라 마을 다섯 종의 집 풀(minecraft:village/&lt;마을&gt;/houses)에 와인 양조사 집과
 * 요리사 집을 끼워 넣는다. 집 틀은 structure/village/&lt;마을&gt;/&lt;직업&gt;_house.nbt이고, 바닐라 집처럼 길과 이어지는
 * 입구 직소와 마을 주민을 부르는 바닥 직소를 가진다. 불려 온 무직 주민이 숙성통이나 화덕을 일터로 잡아 직업을 얻는다.
 * 사막 마을 집 풀에는 사막 작물 밭(structure/village/desert/desert_crop_farm.nbt)도 더한다: 돋운 모래 화단 둘에 사막 작물 넷.
 * 풀은 데이터팩 레지스트리라 서버가 뜰 때마다 레지스트리의 풀 객체에 바로 더한다 (바닐라 풀 파일을 덮어쓰지 않아 다른 모드와 겹치지 않는다).
 */
@EventBusSubscriber(modid = FarmersElation.MOD_ID)
public final class ModVillageHouses {
    /** 바닐라 직업 집(정육점, 갑옷 대장장이 등)과 같은 무게. 평원 마을 집 풀 무게 합은 87. */
    public static final int WEIGHT = 2;
    public static final List<String> VILLAGES = List.of("plains", "desert", "savanna", "snowy", "taiga");
    public static final List<String> PROFESSIONS = List.of("vintner", "chef");
    /** 사막 마을의 사막 작물 밭. 직업 집과 같은 무게로, 바닐라 사막 밭과 함께 나온다. */
    public static final ResourceLocation DESERT_CROP_FARM = FarmersElation.id("village/desert/desert_crop_farm");

    private ModVillageHouses() {
    }

    public static ResourceKey<StructureTemplatePool> housesPool(String village) {
        return ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.withDefaultNamespace("village/" + village + "/houses"));
    }

    public static ResourceLocation template(String village, String profession) {
        return FarmersElation.id("village/" + village + "/" + profession + "_house");
    }

    /** 평원과 타이가 집은 바닐라처럼 돌의 10%가 이끼 낀 돌이 된다. */
    private static ResourceKey<StructureProcessorList> processors(String village) {
        return village.equals("plains") || village.equals("taiga") ? ProcessorLists.MOSSIFY_10_PERCENT : ResourceKey.create(Registries.PROCESSOR_LIST, ResourceLocation.withDefaultNamespace("empty"));
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        addHouses(event.getServer().registryAccess());
    }

    /** 다섯 마을 집 풀에 두 직업 집을 더한다. 이미 들어 있으면 다시 넣지 않는다. */
    public static void addHouses(RegistryAccess access) {
        Registry<StructureTemplatePool> pools = access.registryOrThrow(Registries.TEMPLATE_POOL);
        Registry<StructureProcessorList> processorLists = access.registryOrThrow(Registries.PROCESSOR_LIST);
        for (String village : VILLAGES) {
            StructureTemplatePool pool = pools.get(housesPool(village));
            if (pool == null) {
                FarmersElation.LOGGER.warn("마을 집 풀이 없음: {}", housesPool(village).location());
                continue;
            }
            Holder<StructureProcessorList> processorList = processorLists.getHolderOrThrow(processors(village));
            for (String profession : PROFESSIONS) {
                if (contains(pool, template(village, profession))) {
                    continue;
                }
                StructurePoolElement element = StructurePoolElement.legacy(template(village, profession).toString(), processorList)
                        .apply(StructureTemplatePool.Projection.RIGID);
                add(pool, element, WEIGHT);
            }
            if (village.equals("desert") && !contains(pool, DESERT_CROP_FARM)) {
                add(pool, StructurePoolElement.legacy(DESERT_CROP_FARM.toString(), processorList)
                        .apply(StructureTemplatePool.Projection.RIGID), WEIGHT);
            }
        }
    }

    /** 풀이 이 집 틀을 몇 번 담았는지 (무게만큼 들어간다). */
    public static int count(StructureTemplatePool pool, ResourceLocation template) {
        return (int) templates(pool).stream().filter(e -> e.toString().contains(template.toString())).count();
    }

    private static boolean contains(StructureTemplatePool pool, ResourceLocation template) {
        return count(pool, template) > 0;
    }

    @SuppressWarnings("unchecked")
    private static ObjectArrayList<StructurePoolElement> templates(StructureTemplatePool pool) {
        try {
            return (ObjectArrayList<StructurePoolElement>) field("templates").get(pool);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("마을 집 풀을 읽을 수 없음", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static void add(StructureTemplatePool pool, StructurePoolElement element, int weight) {
        try {
            ObjectArrayList<StructurePoolElement> templates = templates(pool);
            for (int i = 0; i < weight; i++) {
                templates.add(element);
            }
            Field raw = field("rawTemplates");
            List<Pair<StructurePoolElement, Integer>> rawTemplates = new ArrayList<>((List<Pair<StructurePoolElement, Integer>>) raw.get(pool));
            rawTemplates.add(Pair.of(element, weight));
            raw.set(pool, rawTemplates);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("마을 집 풀에 더할 수 없음", e);
        }
    }

    private static Field field(String name) throws NoSuchFieldException {
        Field field = StructureTemplatePool.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
