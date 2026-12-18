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

    private ModStructures() {
    }
}
