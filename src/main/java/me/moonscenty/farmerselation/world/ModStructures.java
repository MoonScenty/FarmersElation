package me.moonscenty.farmerselation.world;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

/**
 * 구조물 (설계 문서 12.2). 구조물·배치·조각 풀은 datagen이 데이터팩 레지스트리로 만들고(ModWorldgenProvider),
 * 블록 배치 틀(structure/vineyard/*.nbt)은 손으로 쓴 스크립트로 만든다.
 */
public final class ModStructures {
    /** 포도 농장: 평원·사바나·초원의 작은 포도밭. 지지대 줄에 포도 덩굴, 포도 바구니, 삽목·와인 상자. */
    public static final ResourceKey<Structure> VINEYARD = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("vineyard"));
    public static final ResourceKey<StructureSet> VINEYARD_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("vineyard"));
    public static final ResourceKey<StructureTemplatePool> VINEYARD_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("vineyard/start"));
    /** 포도 농장 블록 배치 틀. */
    public static final ResourceLocation VINEYARD_TEMPLATE = FarmersElation.id("vineyard/vineyard");
    /** 포도 농장이 나는 바이옴. */
    public static final TagKey<Biome> HAS_VINEYARD = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/vineyard"));
    /** 포도 농장 상자 루트 테이블. */
    public static final ResourceLocation VINEYARD_CHEST = FarmersElation.id("chests/vineyard");

    /** 과수원: 평원·초원의 울타리 친 과수원. 사과·배·복숭아·오렌지·레몬·체리나무, 가운데 과일 상자 더미와 상자. */
    public static final ResourceKey<Structure> ORCHARD = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("orchard"));
    public static final ResourceKey<StructureSet> ORCHARD_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("orchard"));
    public static final ResourceKey<StructureTemplatePool> ORCHARD_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("orchard/start"));
    public static final ResourceLocation ORCHARD_TEMPLATE = FarmersElation.id("orchard/orchard");
    public static final TagKey<Biome> HAS_ORCHARD = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/orchard"));
    public static final ResourceLocation ORCHARD_CHEST = FarmersElation.id("chests/orchard");

    /** 풍차 방앗간: 평원·사바나의 풍차 탑(맷돌), 물길을 낀 밀·보리 밭, 건초와 보리 자루 더미, 곡물 상자. */
    public static final ResourceKey<Structure> WINDMILL = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("windmill"));
    public static final ResourceKey<StructureSet> WINDMILL_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("windmill"));
    public static final ResourceKey<StructureTemplatePool> WINDMILL_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("windmill/start"));
    public static final ResourceLocation WINDMILL_TEMPLATE = FarmersElation.id("windmill/windmill");
    public static final TagKey<Biome> HAS_WINDMILL = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/windmill"));
    public static final ResourceLocation WINDMILL_CHEST = FarmersElation.id("chests/windmill");

    /** 제과점: 평원·초원·눈 덮인 평원의 시골 빵집. 화덕, 반죽대, 파이와 케이크가 놓인 진열대, 밀가루 통, 상자, 뒤뜰 밀 밭. */
    public static final ResourceKey<Structure> BAKERY = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("bakery"));
    public static final ResourceKey<StructureSet> BAKERY_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("bakery"));
    public static final ResourceKey<StructureTemplatePool> BAKERY_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("bakery/start"));
    public static final ResourceLocation BAKERY_TEMPLATE = FarmersElation.id("bakery/bakery");
    public static final TagKey<Biome> HAS_BAKERY = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/bakery"));
    public static final ResourceLocation BAKERY_CHEST = FarmersElation.id("chests/bakery");

    /** 선술집: 평원·사바나·눈 덮인 평원의 길가 술집. 화덕과 요리 냄비, 술이 담긴 발효통 셋, 술판과 손님 탁자, 술과 안주 상자. */
    public static final ResourceKey<Structure> TAVERN = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("tavern"));
    public static final ResourceKey<StructureSet> TAVERN_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("tavern"));
    public static final ResourceKey<StructureTemplatePool> TAVERN_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("tavern/start"));
    public static final ResourceLocation TAVERN_TEMPLATE = FarmersElation.id("tavern/tavern");
    public static final TagKey<Biome> HAS_TAVERN = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/tavern"));
    public static final ResourceLocation TAVERN_CHEST = FarmersElation.id("chests/tavern");

    /** 와인 양조장: 평원·사바나의 작은 나무 양조장. 압착기, 발효통, 숙성통, 병입기, 병입 와인이 꽂힌 와인 진열대, 와인 상자. */
    public static final ResourceKey<Structure> WINERY = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("winery"));
    public static final ResourceKey<StructureSet> WINERY_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("winery"));
    public static final ResourceKey<StructureTemplatePool> WINERY_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("winery/start"));
    public static final ResourceLocation WINERY_TEMPLATE = FarmersElation.id("winery/winery");
    public static final TagKey<Biome> HAS_WINERY = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/winery"));
    public static final ResourceLocation WINERY_CHEST = FarmersElation.id("chests/winery");

    /** 버려진 네더 농장: 네더 황무지·현무암 삼각주 동굴 바닥의 무너진 화산 토양 밭. 용암 관개로, 네더 작물, 종자 상자. */
    public static final ResourceKey<Structure> ABANDONED_NETHER_FARM =
            ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("abandoned_nether_farm"));
    public static final ResourceKey<StructureSet> ABANDONED_NETHER_FARM_SET =
            ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("abandoned_nether_farm"));
    public static final ResourceKey<StructureTemplatePool> ABANDONED_NETHER_FARM_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("abandoned_nether_farm/start"));
    public static final ResourceLocation ABANDONED_NETHER_FARM_TEMPLATE = FarmersElation.id("abandoned_nether_farm/abandoned_nether_farm");
    public static final TagKey<Biome> HAS_ABANDONED_NETHER_FARM =
            TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/abandoned_nether_farm"));
    public static final ResourceLocation ABANDONED_NETHER_FARM_CHEST = FarmersElation.id("chests/abandoned_nether_farm");

    /** 고대 온실: 엔드 바깥 섬의 엔드 온실 유리 건물. 엔드 토양 밭, 충전이 조금 남은 엔드 에너지 결정, 엔드 작물, 희귀 엔드 종자 상자. */
    public static final ResourceKey<Structure> ANCIENT_GREENHOUSE =
            ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("ancient_greenhouse"));
    public static final ResourceKey<StructureSet> ANCIENT_GREENHOUSE_SET =
            ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("ancient_greenhouse"));
    public static final ResourceKey<StructureTemplatePool> ANCIENT_GREENHOUSE_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("ancient_greenhouse/start"));
    public static final ResourceLocation ANCIENT_GREENHOUSE_TEMPLATE = FarmersElation.id("ancient_greenhouse/ancient_greenhouse");
    public static final TagKey<Biome> HAS_ANCIENT_GREENHOUSE =
            TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/ancient_greenhouse"));
    public static final ResourceLocation ANCIENT_GREENHOUSE_CHEST = FarmersElation.id("chests/ancient_greenhouse");

    /** 영혼 양조장: 영혼 모래 골짜기의 뒤틀린 나무 양조장. 영혼포도 덩굴 마당, 영혼 모닥불 옆 비옥한 영혼 흙 밭, 영혼 와인. */
    public static final ResourceKey<Structure> SOUL_BREWERY = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("soul_brewery"));
    public static final ResourceKey<StructureSet> SOUL_BREWERY_SET =
            ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("soul_brewery"));
    public static final ResourceKey<StructureTemplatePool> SOUL_BREWERY_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("soul_brewery/start"));
    public static final ResourceLocation SOUL_BREWERY_TEMPLATE = FarmersElation.id("soul_brewery/soul_brewery");
    public static final TagKey<Biome> HAS_SOUL_BREWERY = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/soul_brewery"));
    public static final ResourceLocation SOUL_BREWERY_CHEST = FarmersElation.id("chests/soul_brewery");

    /** 오아시스 농장: 사막의 작은 연못(야자수 둘)을 둘러싼 모래 밭. 사막 작물 넷, 줄무늬 그늘막 아래 건조대와 상자, 농산물 상자 더미. */
    public static final ResourceKey<Structure> OASIS_FARM = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("oasis_farm"));
    public static final ResourceKey<StructureSet> OASIS_FARM_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("oasis_farm"));
    public static final ResourceKey<StructureTemplatePool> OASIS_FARM_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("oasis_farm/start"));
    public static final ResourceLocation OASIS_FARM_TEMPLATE = FarmersElation.id("oasis_farm/oasis_farm");
    public static final TagKey<Biome> HAS_OASIS_FARM = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/oasis_farm"));
    public static final ResourceLocation OASIS_FARM_CHEST = FarmersElation.id("chests/oasis_farm");

    /** 사암 건조장: 사암 담장 안뜰에 건조대 두 줄(대추야자·무화과), 줄무늬 그늘막 창고(통, 농산물 상자, 압착기, 보존 항아리). */
    public static final ResourceKey<Structure> DRYING_YARD = ResourceKey.create(Registries.STRUCTURE, FarmersElation.id("drying_yard"));
    public static final ResourceKey<StructureSet> DRYING_YARD_SET = ResourceKey.create(Registries.STRUCTURE_SET, FarmersElation.id("drying_yard"));
    public static final ResourceKey<StructureTemplatePool> DRYING_YARD_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, FarmersElation.id("drying_yard/start"));
    public static final ResourceLocation DRYING_YARD_TEMPLATE = FarmersElation.id("drying_yard/drying_yard");
    public static final TagKey<Biome> HAS_DRYING_YARD = TagKey.create(Registries.BIOME, FarmersElation.id("has_structure/drying_yard"));
    public static final ResourceLocation DRYING_YARD_CHEST = FarmersElation.id("chests/drying_yard");

    private ModStructures() {
    }
}
