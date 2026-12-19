package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FlamePepperCropBlock;
import me.moonscenty.farmerselation.block.NetherWildSoils;
import me.moonscenty.farmerselation.block.NyliumFarmlandBlock;
import me.moonscenty.farmerselation.block.RichSoulSoilBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.EndFarmlandBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.Greenhouse;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import vectorwing.farmersdelight.common.tag.ModTags;

final class ModBlockTagsProvider extends BlockTagsProvider {
    /** 계피나무 원목 (껍질 벗긴 것 포함). 정글나무 판자로 켠다. */
    static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> CINNAMON_LOGS = BlockTags.create(me.moonscenty.farmerselation.FarmersElation.id("cinnamon_logs"));
    /** 수정나무 원목·목재 (껍질 벗긴 것 포함). 판자 레시피가 받는다. */
    static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> CRYSTAL_LOGS = BlockTags.create(me.moonscenty.farmerselation.FarmersElation.id("crystal_logs"));
    ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper fileHelper) {
        super(output, lookup, FarmersElation.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (CropSet set : CropSet.ALL) {
            // crops: 벌이 키워 주고, 주민·여우 등 바닐라 AI가 작물로 인식한다.
            tag(BlockTags.CROPS).add(set.crop().get());
            // 위에 작물이 있으면 경작지가 마르지 않는다.
            tag(BlockTags.MAINTAINS_FARMLAND).add(set.crop().get());

            // FD와 같이: 야생 작물 태그(비옥한 흙이 키우지 않음) + 작은 꽃(벌, 수상한 스튜).
            tag(ModTags.Blocks.WILD_CROPS).add(set.wild().get());
            tag(BlockTags.SMALL_FLOWERS).add(set.wild().get());
        }

        // 야생 포도 덤불도 야생 작물과 같다.
        for (GrapeBushSet set : GrapeBushSet.ALL) {
            tag(ModTags.Blocks.WILD_CROPS).add(set.bush().get());
            tag(BlockTags.SMALL_FLOWERS).add(set.bush().get());
        }

        // 통파이와 연회 요리: FD 파이·연회 블록 태그 (아이템 태그와 같다).
        tag(ModTags.Blocks.PIES).add(ModBlocks.CHERRY_PIE.get(), ModBlocks.SOUL_BERRY_PIE.get(), ModBlocks.CRIMSON_APPLE_PIE.get(),
                ModBlocks.STARLIGHT_BERRY_PIE.get());
        tag(ModTags.Blocks.FEASTS).add(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get(), ModBlocks.CHEESE_PLATTER_BLOCK.get(),
                ModBlocks.SEAFOOD_PLATTER_BLOCK.get(), ModBlocks.ROAST_PIG_BLOCK.get());

        // 과일나무: 열매 잎은 잎(괭이로 빨리 캐고, 나무가 자랄 때 덮어쓴다), 묘목은 묘목.
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            tag(BlockTags.LEAVES).add(tree.leaves().get());
            tag(BlockTags.MINEABLE_WITH_HOE).add(tree.leaves().get());
            tag(BlockTags.SAPLINGS).add(tree.sapling().get());
        }
        // 계피나무: 바닐라 나무처럼 타는 원목.
        tag(CINNAMON_LOGS).add(ModBlocks.CINNAMON_LOG.get(), ModBlocks.STRIPPED_CINNAMON_LOG.get());
        tag(BlockTags.LOGS_THAT_BURN).addTag(CINNAMON_LOGS);
        tag(BlockTags.OVERWORLD_NATURAL_LOGS).add(ModBlocks.CINNAMON_LOG.get());
        tag(Tags.Blocks.STRIPPED_LOGS).add(ModBlocks.STRIPPED_CINNAMON_LOG.get());
        tag(BlockTags.LEAVES).add(ModBlocks.CINNAMON_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.CINNAMON_LEAVES.get());
        tag(BlockTags.SAPLINGS).add(ModBlocks.CINNAMON_SAPLING.get());
        // 바닐라 덩굴은 코코아와 같다.
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.VANILLA_VINE.get());
        tag(BlockTags.SWORD_EFFICIENT).add(ModBlocks.VANILLA_VINE.get());
        // 수정나무 원목: 잎이 이것을 원목으로 알아 썩지 않는다. 불에 안 타는 나무라 logs_that_burn에는 없다.
        tag(BlockTags.LOGS).add(ModBlocks.CRYSTAL_LOG.get());
        // 수정나무 목재 세트: 진홍빛 나무처럼 타지 않는 원목 (logs_that_burn에는 넣지 않는다).
        tag(CRYSTAL_LOGS).add(ModBlocks.CRYSTAL_LOG.get(), ModBlocks.CRYSTAL_WOOD.get(), ModBlocks.STRIPPED_CRYSTAL_LOG.get(),
                ModBlocks.STRIPPED_CRYSTAL_WOOD.get());
        tag(BlockTags.LOGS).addTag(CRYSTAL_LOGS);
        tag(Tags.Blocks.STRIPPED_LOGS).add(ModBlocks.STRIPPED_CRYSTAL_LOG.get());
        tag(Tags.Blocks.STRIPPED_WOODS).add(ModBlocks.STRIPPED_CRYSTAL_WOOD.get());
        tag(BlockTags.PLANKS).add(ModBlocks.CRYSTAL_PLANKS.get());
        tag(BlockTags.WOODEN_STAIRS).add(ModBlocks.CRYSTAL_STAIRS.get());
        tag(BlockTags.WOODEN_SLABS).add(ModBlocks.CRYSTAL_SLAB.get());
        tag(BlockTags.WOODEN_FENCES).add(ModBlocks.CRYSTAL_FENCE.get());
        tag(Tags.Blocks.FENCES_WOODEN).add(ModBlocks.CRYSTAL_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(ModBlocks.CRYSTAL_FENCE_GATE.get());
        tag(Tags.Blocks.FENCE_GATES_WOODEN).add(ModBlocks.CRYSTAL_FENCE_GATE.get());
        tag(BlockTags.WOODEN_DOORS).add(ModBlocks.CRYSTAL_DOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(ModBlocks.CRYSTAL_TRAPDOOR.get());
        tag(BlockTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.CRYSTAL_PRESSURE_PLATE.get());
        tag(BlockTags.WOODEN_BUTTONS).add(ModBlocks.CRYSTAL_BUTTON.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.CRYSTAL_WOOD.get(), ModBlocks.STRIPPED_CRYSTAL_LOG.get(),
                ModBlocks.STRIPPED_CRYSTAL_WOOD.get(), ModBlocks.CRYSTAL_PLANKS.get(), ModBlocks.CRYSTAL_STAIRS.get(),
                ModBlocks.CRYSTAL_SLAB.get(), ModBlocks.CRYSTAL_FENCE.get(), ModBlocks.CRYSTAL_FENCE_GATE.get(),
                ModBlocks.CRYSTAL_DOOR.get(), ModBlocks.CRYSTAL_TRAPDOOR.get(), ModBlocks.CRYSTAL_PRESSURE_PLATE.get(),
                ModBlocks.CRYSTAL_BUTTON.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.CRYSTAL_LOG.get(), ModBlocks.ENDER_HIVE.get());
        // 수정나무 표지판 (벽 표지판은 표지판과 같은 전리품을 쓴다).
        tag(BlockTags.STANDING_SIGNS).add(ModBlocks.CRYSTAL_SIGN.get());
        tag(BlockTags.WALL_SIGNS).add(ModBlocks.CRYSTAL_WALL_SIGN.get());
        tag(BlockTags.CEILING_HANGING_SIGNS).add(ModBlocks.CRYSTAL_HANGING_SIGN.get());
        tag(BlockTags.WALL_HANGING_SIGNS).add(ModBlocks.CRYSTAL_WALL_HANGING_SIGN.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.CRYSTAL_SIGN.get(), ModBlocks.CRYSTAL_WALL_SIGN.get(),
                ModBlocks.CRYSTAL_HANGING_SIGN.get(), ModBlocks.CRYSTAL_WALL_HANGING_SIGN.get());
        tag(BlockTags.LEAVES).add(ModBlocks.CRYSTAL_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.CRYSTAL_LEAVES.get());

        // 스프링클러와 허수아비는 밭 위에 선다: 마른 경작지도 흙으로 돌아가지 않는다.
        tag(BlockTags.MAINTAINS_FARMLAND).add(ModBlocks.SPRINKLER.get(), ModBlocks.SCARECROW.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.SCARECROW.get(), ModBlocks.COMPOST_BIN.get());
        tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_ALOE.get());
        ModBlocks.POTTED_SAPLINGS.values().forEach(potted -> tag(BlockTags.FLOWER_POTS).add(potted.get()));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.SERVING_PLATE.get(), ModBlocks.IRON_TRELLIS.get(), ModBlocks.SAPLING_POT.get(), ModBlocks.LARGE_POT.get(), ModBlocks.SPRINKLER.get(), ModBlocks.ROTISSERIE.get(), ModBlocks.IRRIGATION_CHANNEL.get(), ModBlocks.FERMENTATION_JAR.get(), ModBlocks.PASTA_MAKER.get(), ModBlocks.GRILL.get(), ModBlocks.MILLSTONE.get(), ModBlocks.BAKING_OVEN.get(),
                ModBlocks.MORTAR.get(), ModBlocks.DEEP_FRYER.get(), ModBlocks.YEAST_CULTIVATOR.get(),
                ModBlocks.WINE_COOLER.get(), ModBlocks.VOLCANIC_SOIL.get(), ModBlocks.LAVA_IRRIGATION_CHANNEL.get(),
                ModBlocks.END_SOIL.get(), ModBlocks.END_ENERGY_CRYSTAL.get(),
                ModBlocks.RICH_BASALT.get(), ModBlocks.RICH_VOLCANIC_SOIL.get(),
                ModBlocks.CRIMSON_FARMLAND.get(), ModBlocks.WARPED_FARMLAND.get(),
                ModBlocks.RICH_END_STONE.get(), ModBlocks.RICH_END_SOIL.get(), ModBlocks.VOID_FARMLAND.get(),
                ModBlocks.STARLIGHT_FARMLAND.get(), ModBlocks.STARLIGHT_LANTERN.get());
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModBlocks.RICH_SOUL_SOIL.get(), ModBlocks.ASH_COMPOST.get(),
                ModBlocks.CHORUS_COMPOST.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.KNEADING_BOARD.get(), ModBlocks.STEAMER.get(),
                ModBlocks.DRYING_RACK.get(),
                ModBlocks.FOOD_PRESS.get(), ModBlocks.GRAPE_TRELLIS.get(), ModBlocks.FERMENTATION_VAT.get(),
                ModBlocks.OAK_AGING_BARREL.get(), ModBlocks.BIRCH_AGING_BARREL.get(),
                ModBlocks.DARK_OAK_AGING_BARREL.get(), ModBlocks.CRIMSON_AGING_BARREL.get(),
                ModBlocks.WARPED_AGING_BARREL.get(), ModBlocks.CRYSTAL_AGING_BARREL.get(),                 ModBlocks.BOTTLING_STATION.get(),
                ModBlocks.WINE_RACK.get(), ModBlocks.SEASONING_SHELF.get(), ModBlocks.GRAPE_BASKET.get(), ModBlocks.PRODUCE_BASKET.get());
        for (var vine : ModBlocks.GRAPE_VINES) {
            tag(BlockTags.MINEABLE_WITH_AXE).add(vine.get());
        }
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get(), ModBlocks.CHEESE_PLATTER_BLOCK.get(), ModBlocks.SEAFOOD_PLATTER_BLOCK.get(), ModBlocks.ROAST_PIG_BLOCK.get(), ModBlocks.FERTILIZER_SPREADER.get(),
                ModBlocks.SMOKEHOUSE.get(), ModBlocks.BUTTER_CHURN.get(), ModBlocks.CHEESE_STATION.get(),
                ModBlocks.AGING_RACK.get());
        // 농산물 상자는 나무 상자라 도끼로 (자루는 양털처럼 아무 도구로나). 공용 저장 블록 태그.
        for (StorageBlockSet set : StorageBlockSet.ALL) {
            if (set.crate()) {
                tag(BlockTags.MINEABLE_WITH_AXE).add(set.block().get());
            }
            tag(set.blockTag()).add(set.block().get());
            tag(Tags.Blocks.STORAGE_BLOCKS).addTag(set.blockTag());
        }
        // 공허포도가 뿌리내리는 엔드 땅.
        tag(GrapeVineBlock.END_SOIL).add(Blocks.END_STONE);
        // 용암 말고도 화산 토양을 달구는 블록. 용암 관개로가 생기면 여기에 더한다.
        tag(VolcanicSoilBlock.HEAT_SOURCES).add(Blocks.MAGMA_BLOCK, ModBlocks.LAVA_IRRIGATION_CHANNEL.get());
        tag(EndSoilBlock.ENERGY_SOURCES).add(Blocks.END_ROD, ModBlocks.END_ENERGY_CRYSTAL.get(), ModBlocks.STARLIGHT_LANTERN.get());
        // 공허 경작지에 공허 기운을 주는 흑요석 (엔드 기둥), 별빛 경작지에 별빛을 주는 별빛 등불.
        tag(EndFarmlandBlock.Void.SOURCES).add(Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);
        tag(EndFarmlandBlock.Starlight.SOURCES).add(ModBlocks.STARLIGHT_LANTERN.get());
        tag(EndFarmlandBlock.Void.SOILS).add(ModBlocks.VOID_FARMLAND.get());
        tag(EndFarmlandBlock.Starlight.SOILS).add(ModBlocks.STARLIGHT_FARMLAND.get());
        // 공허 경작지 작물: 중력호박 줄기·드래곤베리, 별빛 경작지 작물: 별빛멜론 줄기·수정연근.
        tag(EndFarmlandBlock.Void.CROPS).add(ModBlocks.GRAVITY_PUMPKIN_STEM.get(), ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(),
                ModBlocks.DRAGON_BERRY_CROP.get());
        tag(EndFarmlandBlock.Starlight.CROPS).add(ModBlocks.STARLIGHT_MELON_STEM.get(), ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get(),
                ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get());
        tag(BlockTags.CROPS).add(ModBlocks.GRAVITY_PUMPKIN_STEM.get(), ModBlocks.STARLIGHT_MELON_STEM.get());
        // 엔드 줄기 작물 열매는 엔드 돌과 엔드 땅 위에 맺힌다.
        tag(me.moonscenty.farmerselation.block.DimensionStemBlock.END_FRUIT_GROUND).add(Blocks.END_STONE, ModBlocks.RICH_END_STONE.get())
                .addTag(EndSoilBlock.SOILS).addTag(EndFarmlandBlock.Void.SOILS).addTag(EndFarmlandBlock.Starlight.SOILS);
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.GRAVITY_PUMPKIN.get(), ModBlocks.STARLIGHT_MELON.get());
        // 차원 작물을 심는 땅 (비옥한 땅 포함).
        tag(VolcanicSoilBlock.SOILS).add(ModBlocks.VOLCANIC_SOIL.get(), ModBlocks.RICH_VOLCANIC_SOIL.get());
        tag(EndSoilBlock.SOILS).add(ModBlocks.END_SOIL.get(), ModBlocks.RICH_END_SOIL.get());
        // 네더 숲 경작지에 포자를 주는 균류, 비옥한 영혼 흙에 영혼 기운을 주는 영혼 불.
        tag(NyliumFarmlandBlock.Crimson.SPORE_SOURCES).add(Blocks.CRIMSON_FUNGUS, Blocks.CRIMSON_ROOTS,
                Blocks.WEEPING_VINES, Blocks.WEEPING_VINES_PLANT, Blocks.NETHER_WART_BLOCK, Blocks.SHROOMLIGHT);
        tag(NyliumFarmlandBlock.Warped.SPORE_SOURCES).add(Blocks.WARPED_FUNGUS, Blocks.WARPED_ROOTS, Blocks.NETHER_SPROUTS,
                Blocks.TWISTING_VINES, Blocks.TWISTING_VINES_PLANT, Blocks.WARPED_WART_BLOCK, Blocks.SHROOMLIGHT);
        tag(RichSoulSoilBlock.SOUL_SOURCES).add(Blocks.SOUL_FIRE, Blocks.SOUL_CAMPFIRE, Blocks.SOUL_TORCH,
                Blocks.SOUL_WALL_TORCH, Blocks.SOUL_LANTERN);
        for (CropSet set : CropSet.SOUL) {
            tag(RichSoulSoilBlock.CROPS).add(set.crop().get());
        }
        tag(RichSoulSoilBlock.SOILS).add(ModBlocks.RICH_SOUL_SOIL.get());
        // 바닐라 영혼 흙처럼 영혼 가속·영혼 불 받침.
        tag(BlockTags.SOUL_SPEED_BLOCKS).add(ModBlocks.RICH_SOUL_SOIL.get());
        tag(BlockTags.SOUL_FIRE_BASE_BLOCKS).add(ModBlocks.RICH_SOUL_SOIL.get());
        // 온실 유리: 그 차원 작물이 다른 차원에서도 자라게 하는 유리. 바닐라 유리처럼 물이 스며들지 않는다.
        tag(Greenhouse.Climate.NETHER.glass()).add(ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        tag(Greenhouse.Climate.END.glass()).add(ModBlocks.END_GREENHOUSE_GLASS.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.NETHER_GREENHOUSE_GLASS.get(), ModBlocks.END_GREENHOUSE_GLASS.get());
        // 화산 토양을 경작지처럼 쓰는 네더 작물, 야생 화염고추가 나는 네더 황무지 땅.
        // 줄기 작물(지옥호박·용암멜론)도 화산 토양 작물. 열매는 화산 토양과 네더 바닥 돌(네더랙·현무암·흑암) 위에 맺힌다.
        tag(VolcanicSoilBlock.CROPS).add(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get(),
                ModBlocks.LAVA_MELON_STEM.get(), ModBlocks.ATTACHED_LAVA_MELON_STEM.get());
        tag(BlockTags.CROPS).add(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), ModBlocks.LAVA_MELON_STEM.get());
        // 차원 줄기 작물도 바닐라 호박·수박 줄기처럼 땅을 붙잡는다: 땅의 기운이 다 빠져도 줄기가 있으면 돌로 돌아가지 않는다.
        tag(BlockTags.MAINTAINS_FARMLAND).add(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get(),
                ModBlocks.LAVA_MELON_STEM.get(), ModBlocks.ATTACHED_LAVA_MELON_STEM.get(),
                ModBlocks.GRAVITY_PUMPKIN_STEM.get(), ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(),
                ModBlocks.STARLIGHT_MELON_STEM.get(), ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get());
        tag(me.moonscenty.farmerselation.block.DimensionStemBlock.NETHER_FRUIT_GROUND).addTag(VolcanicSoilBlock.SOILS)
                .addTag(BlockTags.BASE_STONE_NETHER);
        // 머스크멜론 줄기는 바닐라 수박 줄기와 같다.
        tag(BlockTags.CROPS).add(ModBlocks.MUSKMELON_STEM.get());
        tag(BlockTags.MAINTAINS_FARMLAND).add(ModBlocks.MUSKMELON_STEM.get(), ModBlocks.ATTACHED_MUSKMELON_STEM.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.MUSKMELON.get());
        // 바닐라 호박·수박처럼 도끼로 캔다.
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.INFERNAL_PUMPKIN.get(), ModBlocks.LAVA_MELON.get());
        for (CropSet set : CropSet.NETHER_LATE) {
            tag(VolcanicSoilBlock.CROPS).add(set.crop().get());
        }
        for (CropSet set : CropSet.NETHER) {
            tag(VolcanicSoilBlock.CROPS).add(set.crop().get());
        }
        tag(FlamePepperCropBlock.WILD_SOIL).add(Blocks.NETHERRACK);
        // 현무암 삼각주 바닥: 현무암과 흑암 (야생 마그마 토마토·잿빛 감자).
        tag(NetherWildSoils.BASALT_DELTAS).add(Blocks.BASALT, Blocks.BLACKSTONE);
        // 네더 숲 작물: 진홍빛·뒤틀린 경작지를 경작지처럼 쓰고, 야생 작물은 그 숲의 나일리움 위에.
        for (CropSet set : CropSet.CRIMSON_FOREST) {
            tag(NyliumFarmlandBlock.Crimson.CROPS).add(set.crop().get());
        }
        for (CropSet set : CropSet.WARPED_FOREST) {
            tag(NyliumFarmlandBlock.Warped.CROPS).add(set.crop().get());
        }
        tag(NyliumFarmlandBlock.Crimson.SOILS).add(ModBlocks.CRIMSON_FARMLAND.get());
        tag(NyliumFarmlandBlock.Warped.SOILS).add(ModBlocks.WARPED_FARMLAND.get());
        tag(NetherWildSoils.CRIMSON_FOREST).add(Blocks.CRIMSON_NYLIUM);
        tag(NetherWildSoils.WARPED_FOREST).add(Blocks.WARPED_NYLIUM);
        for (CropSet set : CropSet.END) {
            tag(EndSoilBlock.CROPS).add(set.crop().get());
        }
    }
}
