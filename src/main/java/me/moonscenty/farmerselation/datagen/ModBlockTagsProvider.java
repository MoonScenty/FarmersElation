package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FlamePepperCropBlock;
import me.moonscenty.farmerselation.block.NetherWildSoils;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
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

        // 과일나무: 열매 잎은 잎(괭이로 빨리 캐고, 나무가 자랄 때 덮어쓴다), 묘목은 묘목.
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            tag(BlockTags.LEAVES).add(tree.leaves().get());
            tag(BlockTags.MINEABLE_WITH_HOE).add(tree.leaves().get());
            tag(BlockTags.SAPLINGS).add(tree.sapling().get());
        }

        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.FERMENTATION_JAR.get(), ModBlocks.PASTA_MAKER.get(), ModBlocks.GRILL.get(), ModBlocks.MILLSTONE.get(), ModBlocks.BAKING_OVEN.get(),
                ModBlocks.MORTAR.get(), ModBlocks.DEEP_FRYER.get(), ModBlocks.YEAST_CULTIVATOR.get(),
                ModBlocks.WINE_COOLER.get(), ModBlocks.VOLCANIC_SOIL.get(), ModBlocks.LAVA_IRRIGATION_CHANNEL.get(),
                ModBlocks.END_SOIL.get(), ModBlocks.END_ENERGY_CRYSTAL.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.KNEADING_BOARD.get(), ModBlocks.STEAMER.get(),
                ModBlocks.DRYING_RACK.get(),
                ModBlocks.FOOD_PRESS.get(), ModBlocks.GRAPE_TRELLIS.get(), ModBlocks.FERMENTATION_VAT.get(),
                ModBlocks.OAK_AGING_BARREL.get(), ModBlocks.BIRCH_AGING_BARREL.get(),
                ModBlocks.DARK_OAK_AGING_BARREL.get(), ModBlocks.CRIMSON_AGING_BARREL.get(),
                ModBlocks.WARPED_AGING_BARREL.get(),                 ModBlocks.BOTTLING_STATION.get(),
                ModBlocks.WINE_RACK.get(), ModBlocks.GRAPE_BASKET.get());
        for (var vine : ModBlocks.GRAPE_VINES) {
            tag(BlockTags.MINEABLE_WITH_AXE).add(vine.get());
        }
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get(), ModBlocks.FERTILIZER_SPREADER.get(),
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
        tag(EndSoilBlock.ENERGY_SOURCES).add(Blocks.END_ROD, ModBlocks.END_ENERGY_CRYSTAL.get());
        // 온실 유리: 그 차원 작물이 다른 차원에서도 자라게 하는 유리. 바닐라 유리처럼 물이 스며들지 않는다.
        tag(Greenhouse.Climate.NETHER.glass()).add(ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        tag(Greenhouse.Climate.END.glass()).add(ModBlocks.END_GREENHOUSE_GLASS.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.NETHER_GREENHOUSE_GLASS.get(), ModBlocks.END_GREENHOUSE_GLASS.get());
        // 화산 토양을 경작지처럼 쓰는 네더 작물, 야생 화염고추가 나는 네더 황무지 땅.
        for (CropSet set : CropSet.NETHER) {
            tag(VolcanicSoilBlock.CROPS).add(set.crop().get());
        }
        tag(FlamePepperCropBlock.WILD_SOIL).add(Blocks.NETHERRACK);
        // 현무암 삼각주 바닥: 현무암과 흑암 (야생 마그마 토마토·잿빛 감자).
        tag(NetherWildSoils.BASALT_DELTAS).add(Blocks.BASALT, Blocks.BLACKSTONE);
        for (CropSet set : CropSet.END) {
            tag(EndSoilBlock.CROPS).add(set.crop().get());
        }
    }
}
