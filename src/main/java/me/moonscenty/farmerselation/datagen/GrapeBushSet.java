package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * 데이터 생성용 야생 포도 덤불 묶음: 덤불 블록, 떨어지는 포도, 덤불 사이에 섞여 나는 바닐라 식물, 희귀도.
 * 바이옴은 {@link ModBiomeTagsProvider}에서 품종마다 정한다 (farmerselation:spawns_wild_&lt;name&gt;).
 *
 * @param name   품종 이름 (red_grape → patch_wild_red_grape)
 * @param rarity 청크당 1/rarity 확률. 황금포도는 설계 문서 5.1의 "희귀"라 다른 품종의 네 배로 드물다.
 * @param dimensionSoil 차원(네더·엔드) 품종의 땅 (오버월드 품종은 null, 흙 위)
 * @param layered       천장이 있는 네더: 하늘 높이 대신 층층이 바닥마다 놓는다. 엔드는 천장이 없어 오버월드처럼 표면에.
 */
record GrapeBushSet(String name, Supplier<? extends Block> bush, Supplier<? extends Item> grape, Block companion,
                    int rarity, @Nullable TagKey<Block> dimensionSoil, boolean layered) {
    GrapeBushSet(String name, Supplier<? extends Block> bush, Supplier<? extends Item> grape, Block companion, int rarity) {
        this(name, bush, grape, companion, rarity, null, false);
    }

    static final List<GrapeBushSet> ALL = List.of(
            new GrapeBushSet("red_grape", ModBlocks.RED_GRAPE_BUSH, ModItems.RED_GRAPE, Blocks.SHORT_GRASS, ModWorldgenProvider.RARITY),
            new GrapeBushSet("white_grape", ModBlocks.WHITE_GRAPE_BUSH, ModItems.WHITE_GRAPE, Blocks.FERN, ModWorldgenProvider.RARITY),
            new GrapeBushSet("black_grape", ModBlocks.BLACK_GRAPE_BUSH, ModItems.BLACK_GRAPE, Blocks.FERN, ModWorldgenProvider.RARITY),
            new GrapeBushSet("pink_grape", ModBlocks.PINK_GRAPE_BUSH, ModItems.PINK_GRAPE, Blocks.SHORT_GRASS, ModWorldgenProvider.RARITY),
            new GrapeBushSet("muscat_grape", ModBlocks.MUSCAT_GRAPE_BUSH, ModItems.MUSCAT_GRAPE, Blocks.OXEYE_DAISY, ModWorldgenProvider.RARITY),
            new GrapeBushSet("golden_grape", ModBlocks.GOLDEN_GRAPE_BUSH, ModItems.GOLDEN_GRAPE, Blocks.FERN, ModWorldgenProvider.RARITY * 4),
            new GrapeBushSet("frost_grape", ModBlocks.FROST_GRAPE_BUSH, ModItems.FROST_GRAPE, Blocks.FERN, ModWorldgenProvider.RARITY),
            new GrapeBushSet("wild_grape", ModBlocks.WILD_GRAPE_BUSH, ModItems.WILD_GRAPE, Blocks.SWEET_BERRY_BUSH, ModWorldgenProvider.RARITY),
            // 네더: 진홍빛 숲 한 곳뿐이라 네 배로 자주 난다. 진홍빛 뿌리와 섞여 나일리움 위에.
            new GrapeBushSet("crimson_grape", ModBlocks.CRIMSON_GRAPE_BUSH, ModItems.CRIMSON_GRAPE, Blocks.CRIMSON_ROOTS,
                    ModWorldgenProvider.RARITY / 4, BlockTags.NYLIUM, true),
            // 영혼 모래 골짜기도 한 곳뿐. 영혼 모래·흙 위에 네더 사마귀와 섞여 (사마귀는 영혼 모래 위에만 산다).
            new GrapeBushSet("soul_grape", ModBlocks.SOUL_GRAPE_BUSH, ModItems.SOUL_GRAPE, Blocks.NETHER_WART,
                    ModWorldgenProvider.RARITY / 4, BlockTags.SOUL_FIRE_BASE_BLOCKS, true),
            // 엔드: 바깥 섬(중부·불모지)의 엔드 돌 위에 후렴 꽃과 섞여. 섬이 넓어 오버월드 품종과 같은 빈도.
            new GrapeBushSet("void_grape", ModBlocks.VOID_GRAPE_BUSH, ModItems.VOID_GRAPE, Blocks.CHORUS_FLOWER,
                    ModWorldgenProvider.RARITY, GrapeVineBlock.END_SOIL, false),
            // 엔드 고지: 엔드 돌 위에 후렴 꽃과 섞여.
            new GrapeBushSet("starlight_grape", ModBlocks.STARLIGHT_GRAPE_BUSH, ModItems.STARLIGHT_GRAPE, Blocks.CHORUS_FLOWER,
                    ModWorldgenProvider.RARITY, GrapeVineBlock.END_SOIL, false)
    );
}
