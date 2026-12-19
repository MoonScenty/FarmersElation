package me.moonscenty.farmerselation.datagen;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.AshCompostBlock;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.block.EndEnergyCrystalBlock;
import me.moonscenty.farmerselation.block.ChorusCompostBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.EnderHiveBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.IrrigationChannelBlock;
import me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.PieBlock;
import me.moonscenty.farmerselation.block.CompostBinBlock;
import me.moonscenty.farmerselation.block.FermentationJarBlock;
import me.moonscenty.farmerselation.block.GrillBlock;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.PreservingJarBlock;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.block.FertilizerSpreaderBlock;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.CompositeModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 작물: age마다 {블록이름}_stage{age} 텍스처를 쓰는 crop(# 모양) 모델.
 * 옥수수: 아랫칸 corn_crop_lower_stage{age}, 윗칸 corn_crop_upper_stage{age}.
 * 야생 작물: 텍스처 하나를 쓰는 cross(X 모양) 모델.
 * 맷돌: 손으로 만든 아랫돌 모델을 방향(FACING)대로 돌려 쓴다. 윗돌은 렌더러 몫.
 */
final class ModBlockStateProvider extends BlockStateProvider {
    ModBlockStateProvider(PackOutput output, ExistingFileHelper fileHelper) {
        super(output, FarmersElation.MOD_ID, fileHelper);
    }

    /** FD 파이처럼 잘라 먹는 블록: 자른 만큼(BITES) 모델 name, name_1~3을 FACING대로 돌린다. */
    private void slicedFood(Block block, String name) {
        ModelFile[] models = new ModelFile[4];
        for (int bites = 0; bites < 4; bites++) {
            models[bites] = models().getExistingFile(modLoc("block/" + name + (bites == 0 ? "" : "_" + bites)));
        }
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models[state.getValue(PieBlock.BITES)])
                .rotationY(((int) state.getValue(PieBlock.FACING).toYRot() + 180) % 360)
                .build());
    }

    /**
     * 네더 흙 (설계 문서 6.2). 비옥한 화산 토양은 화산 토양과 같은 손 모델 두 개(비옥한 현무암 옆면).
     * 진홍빛·뒤틀린 경작지는 경작지 모양 손 모델, 포자가 가득 차면(SPORES 7) 젖은 경작지처럼 고랑이 짙은 모델.
     * 비옥한 현무암은 현무암처럼 위·옆이 다른 블록, 비옥한 영혼 흙은 영혼이 가득 차면 푸른 불티가 보이는 모델.
     * 재 퇴비는 FD 유기 퇴비처럼 삭은 정도에 따라 네 모습.
     */
    private void netherSoils() {
        ModelFile richSoil = models().getExistingFile(modLoc("block/rich_volcanic_soil"));
        ModelFile richSoilHeated = models().getExistingFile(modLoc("block/rich_volcanic_soil_heated"));
        getVariantBuilder(ModBlocks.RICH_VOLCANIC_SOIL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(VolcanicSoilBlock.isHeated(state) ? richSoilHeated : richSoil).build());
        simpleBlockItem(ModBlocks.RICH_VOLCANIC_SOIL.get(), richSoil);

        for (var farmland : List.of(ModBlocks.CRIMSON_FARMLAND, ModBlocks.WARPED_FARMLAND)) {
            String name = farmland.getId().getPath();
            ModelFile dry = models().getExistingFile(modLoc("block/" + name));
            ModelFile moist = models().getExistingFile(modLoc("block/" + name + "_moist"));
            getVariantBuilder(farmland.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(farmland.get().isFull(state) ? moist : dry).build());
            simpleBlockItem(farmland.get(), dry);
        }

        ModelFile richBasalt = models().cubeColumn("rich_basalt", modLoc("block/rich_basalt_side"), modLoc("block/rich_basalt_top"));
        simpleBlock(ModBlocks.RICH_BASALT.get(), richBasalt);
        simpleBlockItem(ModBlocks.RICH_BASALT.get(), richBasalt);

        ModelFile soulSoil = models().cubeAll("rich_soul_soil", modLoc("block/rich_soul_soil"));
        ModelFile soulSoilCharged = models().cubeAll("rich_soul_soil_charged", modLoc("block/rich_soul_soil_charged"));
        getVariantBuilder(ModBlocks.RICH_SOUL_SOIL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(ModBlocks.RICH_SOUL_SOIL.get().isFull(state) ? soulSoilCharged : soulSoil).build());
        simpleBlockItem(ModBlocks.RICH_SOUL_SOIL.get(), soulSoil);

        ModelFile[] compost = new ModelFile[4];
        for (int i = 0; i < compost.length; i++) {
            compost[i] = models().cubeAll("ash_compost_stage" + i, modLoc("block/ash_compost_stage" + i));
        }
        getVariantBuilder(ModBlocks.ASH_COMPOST.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(compost[AshCompostBlock.stage(state)]).build());
        simpleBlockItem(ModBlocks.ASH_COMPOST.get(), compost[0]);
    }

    /**
     * 엔드 흙 (설계 문서 7.2). 비옥한 엔드 토양은 엔드 토양과 같은 손 모델 두 개(비옥한 엔드 돌 옆면).
     * 공허·별빛 경작지는 경작지 모양 손 모델, 기운이 가득 차면 고랑이 짙은 모델. 코러스 퇴비는 삭은 정도에 따라 네 모습.
     * 별빛 등불은 바닐라 등불 틀(서 있는 것, 매달린 것)에 별빛 등불 그림.
     */
    private void endSoils() {
        ModelFile richSoil = models().getExistingFile(modLoc("block/rich_end_soil"));
        ModelFile richSoilEnergized = models().getExistingFile(modLoc("block/rich_end_soil_energized"));
        getVariantBuilder(ModBlocks.RICH_END_SOIL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(EndSoilBlock.isEnergized(state) ? richSoilEnergized : richSoil).build());
        simpleBlockItem(ModBlocks.RICH_END_SOIL.get(), richSoil);

        for (var farmland : List.of(ModBlocks.VOID_FARMLAND, ModBlocks.STARLIGHT_FARMLAND)) {
            String name = farmland.getId().getPath();
            ModelFile dry = models().getExistingFile(modLoc("block/" + name));
            ModelFile moist = models().getExistingFile(modLoc("block/" + name + "_moist"));
            getVariantBuilder(farmland.get()).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(farmland.get().isFull(state) ? moist : dry).build());
            simpleBlockItem(farmland.get(), dry);
        }

        ModelFile richStone = models().cubeAll("rich_end_stone", modLoc("block/rich_end_stone"));
        simpleBlock(ModBlocks.RICH_END_STONE.get(), richStone);
        simpleBlockItem(ModBlocks.RICH_END_STONE.get(), richStone);

        ModelFile[] compost = new ModelFile[4];
        for (int i = 0; i < compost.length; i++) {
            compost[i] = models().cubeAll("chorus_compost_stage" + i, modLoc("block/chorus_compost_stage" + i));
        }
        getVariantBuilder(ModBlocks.CHORUS_COMPOST.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(compost[ChorusCompostBlock.stage(state)]).build());
        simpleBlockItem(ModBlocks.CHORUS_COMPOST.get(), compost[0]);

        ModelFile lantern = models().withExistingParent("starlight_lantern", mcLoc("block/template_lantern"))
                .texture("lantern", modLoc("block/starlight_lantern")).renderType("cutout");
        ModelFile hanging = models().withExistingParent("starlight_lantern_hanging", mcLoc("block/template_hanging_lantern"))
                .texture("lantern", modLoc("block/starlight_lantern")).renderType("cutout");
        getVariantBuilder(ModBlocks.STARLIGHT_LANTERN.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.minecraft.world.level.block.LanternBlock.HANGING) ? hanging : lantern).build());
    }

    @Override
    protected void registerStatesAndModels() {
        for (CropSet set : CropSet.ALL) {
            Block crop = set.crop().get();
            if (crop instanceof TallCropBlock) {
                tallCrop(crop);
            } else {
                fourStageCrop(crop);
            }
            wildCrop(set.wild().get());
        }
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            fruitLeaves(tree);
            sapling(tree.sapling().get());
        }
        // 계피나무. 잎은 붉은 새잎이 섞인 그림이라 바이옴 색을 입히지 않는다.
        for (var log : java.util.List.of(ModBlocks.CINNAMON_LOG, ModBlocks.STRIPPED_CINNAMON_LOG)) {
            logBlock(log.get());
            simpleBlockItem(log.get(), models().getExistingFile(modLoc("block/" + name(log.get()))));
        }
        simpleBlockWithItem(ModBlocks.CINNAMON_LEAVES.get(), models().withExistingParent("cinnamon_leaves", mcLoc("block/leaves"))
                .texture("all", modLoc("block/cinnamon_leaves")).renderType("cutout_mipped"));
        sapling(ModBlocks.CINNAMON_SAPLING.get());
        // 바닐라 덩굴: 사다리처럼 원목에 납작하게 붙는다. 사다리 모델은 남쪽 면에 붙어 있다.
        getVariantBuilder(ModBlocks.VANILLA_VINE.get()).forAllStates(state -> {
            String stage = "vanilla_vine_stage" + state.getValue(me.moonscenty.farmerselation.block.VanillaVineBlock.AGE);
            return ConfiguredModel.builder()
                    .modelFile(models().withExistingParent(stage, mcLoc("block/ladder")).texture("texture", modLoc("block/" + stage))
                            .texture("particle", modLoc("block/" + stage)).renderType("cutout"))
                    .rotationY((int) state.getValue(me.moonscenty.farmerselation.block.VanillaVineBlock.FACING).toYRot())
                    .build();
        });
        // 엔드 수정나무 원목·잎 (엔드 과일나무 두 종이 같이 쓴다).
        logBlock(ModBlocks.CRYSTAL_LOG.get());
        simpleBlockItem(ModBlocks.CRYSTAL_LOG.get(), models().getExistingFile(modLoc("block/crystal_log")));
        crystalWoodSet();
        ModelFile crystalLeaves = models().withExistingParent("crystal_leaves", mcLoc("block/leaves"))
                .texture("all", modLoc("block/crystal_leaves")).renderType("cutout_mipped");
        simpleBlockWithItem(ModBlocks.CRYSTAL_LEAVES.get(), crystalLeaves);
        enderHive();

        millstone();

        // 화덕: 손으로 만든 모델 두 개(꺼짐, 켜짐)를 LIT에 따라 고르고 FACING대로 돌린다.
        Block oven = ModBlocks.BAKING_OVEN.get();
        ModelFile ovenModel = models().getExistingFile(modLoc("block/baking_oven"));
        ModelFile ovenLitModel = models().getExistingFile(modLoc("block/baking_oven_lit"));
        horizontalBlock(oven, state -> state.getValue(BakingOvenBlock.LIT) ? ovenLitModel : ovenModel);
        simpleBlockItem(oven, ovenModel);

        // 찜기: 손으로 만든 모델 하나. 대칭이라 돌리지 않는다.
        Block steamer = ModBlocks.STEAMER.get();
        ModelFile steamerModel = models().getExistingFile(modLoc("block/steamer"));
        simpleBlock(steamer, steamerModel);
        simpleBlockItem(steamer, steamerModel);

        // 건조대: 손으로 만든 모델 하나. 대칭이라 돌리지 않는다. 그물 위 재료는 렌더러가 그린다.
        Block dryingRack = ModBlocks.DRYING_RACK.get();
        ModelFile dryingRackModel = models().getExistingFile(modLoc("block/drying_rack"));
        simpleBlock(dryingRack, dryingRackModel);
        simpleBlockItem(dryingRack, dryingRackModel);

        // 절구: 손으로 만든 돌 그릇을 FACING대로 돌린다. 공이는 블록 엔티티 렌더러가 움직이며 그린다. 아이템은 공이가 꽂힌 전체 모델.
        Block mortar = ModBlocks.MORTAR.get();
        horizontalBlock(mortar, models().getExistingFile(modLoc("block/mortar_bowl")));
        simpleBlockItem(mortar, models().getExistingFile(modLoc("block/mortar")));

        // 압착기: 손으로 만든 모델(주둥이가 앞쪽)을 FACING대로 돌린다. 블록은 틀만 그리고
        // 나사·손잡이는 블록 엔티티 렌더러가 돌리며 그린다. 아이템은 전체 모델.
        Block foodPress = ModBlocks.FOOD_PRESS.get();
        horizontalBlock(foodPress, models().getExistingFile(modLoc("block/food_press_frame")));
        simpleBlockItem(foodPress, models().getExistingFile(modLoc("block/food_press")));

        // 튀김솥: 블록 상태는 솥만 쓰고 기름·바구니는 렌더러가 그린다. 아이템은 셋을 composite으로 묶는다
        // (그리는 방식이 서로 달라 한 모델로는 기름이 비치거나 철망 구멍이 뚫리지 않는다).
        deepFryer();

        // 반죽대: 손으로 만든 모델(밀대가 비스듬히 놓인 낮은 판)을 FACING대로 돌린다.
        Block kneadingBoard = ModBlocks.KNEADING_BOARD.get();
        ModelFile kneadingModel = models().getExistingFile(modLoc("block/kneading_board"));
        horizontalBlock(kneadingBoard, kneadingModel);
        simpleBlockItem(kneadingBoard, kneadingModel);

        for (GrapeBushSet set : GrapeBushSet.ALL) {
            wildCrop(set.bush().get());
        }
        grapeTrellis();

        // 발효통: 손으로 만든 통 모델 하나 (방향 없음). 안의 액체는 렌더러가 그린다.
        ModelFile vatModel = models().getExistingFile(modLoc("block/fermentation_vat"));
        simpleBlock(ModBlocks.FERMENTATION_VAT.get(), vatModel);
        simpleBlockItem(ModBlocks.FERMENTATION_VAT.get(), vatModel);

        // 숙성통: 나무마다 손으로 만든 모델(꼭지가 북쪽)을 FACING대로 돌린다.
        for (var barrel : List.of(ModBlocks.OAK_AGING_BARREL, ModBlocks.BIRCH_AGING_BARREL,
                ModBlocks.DARK_OAK_AGING_BARREL, ModBlocks.CRIMSON_AGING_BARREL, ModBlocks.WARPED_AGING_BARREL,
                ModBlocks.CRYSTAL_AGING_BARREL)) {
            ModelFile barrelModel = models().getExistingFile(modLoc("block/" + barrel.getId().getPath()));
            horizontalBlock(barrel.get(), barrelModel);
            simpleBlockItem(barrel.get(), barrelModel);
        }

        bottlingStation();

        // 효모 배양통: 단지와 뚜껑만 돌린다 (거품은 렌더러가 그린다).
        ModelFile yeastModel = models().getExistingFile(modLoc("block/yeast_cultivator"));
        horizontalBlock(ModBlocks.YEAST_CULTIVATOR.get(), yeastModel);
        simpleBlockItem(ModBlocks.YEAST_CULTIVATOR.get(), yeastModel);

        // 포도 바구니: 바구니만 돌린다 (포도 더미는 렌더러가 그린다).
        ModelFile basketModel = models().getExistingFile(modLoc("block/grape_basket"));
        horizontalBlock(ModBlocks.GRAPE_BASKET.get(), basketModel);
        simpleBlockItem(ModBlocks.GRAPE_BASKET.get(), basketModel);

        // 와인 냉각통: 양동이만 돌린다 (얼음과 병은 렌더러가 그린다).
        ModelFile coolerModel = models().getExistingFile(modLoc("block/wine_cooler"));
        horizontalBlock(ModBlocks.WINE_COOLER.get(), coolerModel);
        simpleBlockItem(ModBlocks.WINE_COOLER.get(), coolerModel);

        // 와인잔: 방향 없음. 아이템은 손에 든 잔 그림(item/wine_glass)이다.
        simpleBlock(ModBlocks.WINE_GLASS.get(), models().getExistingFile(modLoc("block/wine_glass")));

        // 맥주잔: 손잡이가 돌아간다. 술과 거품은 렌더러가 그린다. 아이템은 손에 든 잔 그림(item/beer_mug)이다.
        horizontalBlock(ModBlocks.BEER_MUG.get(), models().getExistingFile(modLoc("block/beer_mug")));

        // 와인 보관대: 선반만 돌린다 (병은 렌더러가 그린다).
        ModelFile rackModel = models().getExistingFile(modLoc("block/wine_rack"));
        horizontalBlock(ModBlocks.WINE_RACK.get(), rackModel);
        simpleBlockItem(ModBlocks.WINE_RACK.get(), rackModel);

        // 조미료 선반: 선반만 돌린다 (조미료는 렌더러가 그린다).
        ModelFile shelfModel = models().getExistingFile(modLoc("block/seasoning_shelf"));
        horizontalBlock(ModBlocks.SEASONING_SHELF.get(), shelfModel);
        simpleBlockItem(ModBlocks.SEASONING_SHELF.get(), shelfModel);

        // 서빙 접시: 접시만 돌린다 (음식은 렌더러가 그린다).
        ModelFile plateModel = models().getExistingFile(modLoc("block/serving_plate"));
        horizontalBlock(ModBlocks.SERVING_PLATE.get(), plateModel);
        simpleBlockItem(ModBlocks.SERVING_PLATE.get(), plateModel);

        // 농산물 바구니: 바구니만 돌린다 (담긴 것은 렌더러가 그린다).
        ModelFile produceBasketModel = models().getExistingFile(modLoc("block/produce_basket"));
        horizontalBlock(ModBlocks.PRODUCE_BASKET.get(), produceBasketModel);
        simpleBlockItem(ModBlocks.PRODUCE_BASKET.get(), produceBasketModel);

        // 화산 토양: 손으로 만든 모델 두 개. 다 달궈지면(HEAT 7) 고랑이 빛나는 모델, 아니면 식은 모델.
        // 바닐라 경작지가 MOISTURE 7에서만 젖은 모습인 것과 같다.
        ModelFile soilModel = models().getExistingFile(modLoc("block/volcanic_soil"));
        ModelFile heatedSoilModel = models().getExistingFile(modLoc("block/volcanic_soil_heated"));
        getVariantBuilder(ModBlocks.VOLCANIC_SOIL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(VolcanicSoilBlock.isHeated(state) ? heatedSoilModel : soilModel).build());
        simpleBlockItem(ModBlocks.VOLCANIC_SOIL.get(), soilModel);

        // 엔드 토양: 같은 틀. 에너지를 가득 받으면(ENERGY 7) 고랑이 보랏빛으로 빛나는 모델.
        ModelFile endSoilModel = models().getExistingFile(modLoc("block/end_soil"));
        ModelFile energizedEndSoilModel = models().getExistingFile(modLoc("block/end_soil_energized"));
        getVariantBuilder(ModBlocks.END_SOIL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(EndSoilBlock.isEnergized(state) ? energizedEndSoilModel : endSoilModel).build());
        simpleBlockItem(ModBlocks.END_SOIL.get(), endSoilModel);

        netherSoils();
        endSoils();

        // 엔드 에너지 결정: 충전이 남았으면 빛나는 수정, 다 닳았으면 빈 수정. 아이템은 충전된 모습 (빛나는 쪽이 알아보기 쉽다).
        ModelFile crystalModel = models().getExistingFile(modLoc("block/end_energy_crystal"));
        ModelFile emptyCrystalModel = models().getExistingFile(modLoc("block/end_energy_crystal_empty"));
        getVariantBuilder(ModBlocks.END_ENERGY_CRYSTAL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(EndEnergyCrystalBlock.isCharged(state) ? crystalModel : emptyCrystalModel).build());
        simpleBlockItem(ModBlocks.END_ENERGY_CRYSTAL.get(), crystalModel);

        channel(ModBlocks.LAVA_IRRIGATION_CHANNEL.get(), "block/lava_irrigation_channel", "_lava", LavaIrrigationChannelBlock.FILLED,
                new Boolean[] {true});
        channel(ModBlocks.IRRIGATION_CHANNEL.get(), "block/irrigation_channel", "_water", IrrigationChannelBlock.FLOW,
                java.util.stream.IntStream.rangeClosed(1, IrrigationChannelBlock.MAX_FLOW).boxed().toArray(Integer[]::new));

        // 비료 살포기: 통에 든 비료 종류와 양(3단계)마다 모델. 아이템은 빈 통.
        ModelFile emptySpreader = models().getExistingFile(modLoc("block/fertilizer_spreader"));
        getVariantBuilder(ModBlocks.FERTILIZER_SPREADER.get()).forAllStates(state -> {
            FertilizerSpreaderBlock.Fill fill = state.getValue(FertilizerSpreaderBlock.FILL);
            int level = state.getValue(FertilizerSpreaderBlock.LEVEL);
            ModelFile model = fill == FertilizerSpreaderBlock.Fill.NONE || level == 0 ? emptySpreader
                    : models().getExistingFile(modLoc("block/fertilizer_spreader_" + fill.getSerializedName() + "_" + level));
            return ConfiguredModel.builder().modelFile(model).build();
        });
        simpleBlockItem(ModBlocks.FERTILIZER_SPREADER.get(), emptySpreader);
        simpleBlockWithItem(ModBlocks.SPRINKLER.get(), models().getExistingFile(modLoc("block/sprinkler")));
        // 허수아비: 위아래 칸 모델은 북쪽을 본다. 아이템은 둘을 이은 모델.
        ModelFile scarecrowLower = models().getExistingFile(modLoc("block/scarecrow_lower"));
        ModelFile scarecrowUpper = models().getExistingFile(modLoc("block/scarecrow_upper"));
        getVariantBuilder(ModBlocks.SCARECROW.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.farmerselation.block.ScarecrowBlock.HALF)
                        == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? scarecrowLower : scarecrowUpper)
                .rotationY(((int) state.getValue(me.moonscenty.farmerselation.block.ScarecrowBlock.FACING).toYRot() + 180) % 360).build());
        simpleBlockItem(ModBlocks.SCARECROW.get(), models().getExistingFile(modLoc("block/scarecrow_inventory")));

        // 연회 음식: 남은 인분(4 → 단계 0, 1 → 단계 3, 0 → 빈 냄비·빈 판)과 놓은 방향.
        feast(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get(), "wine_braised_beef_block");
        feast(ModBlocks.CHEESE_PLATTER_BLOCK.get(), "cheese_platter_block");
        feast(ModBlocks.SEAFOOD_PLATTER_BLOCK.get(), "seafood_platter_block");
        feast(ModBlocks.ROAST_PIG_BLOCK.get(), "roast_pig_block");

        // 파이(체리, 영혼베리): FD 파이 틀(통 파이, 한 조각·두 조각·세 조각 먹은 모양)에 그 파이 윗면·단면. 바닥·옆은 FD 파이 그대로.
        ResourceLocation pieBottom = ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/pie_bottom");
        ResourceLocation pieSide = ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/pie_side");
        pie("cherry_pie", ModBlocks.CHERRY_PIE.get(), pieBottom, pieSide);
        pie("soul_berry_pie", ModBlocks.SOUL_BERRY_PIE.get(), pieBottom, pieSide);
        pie("crimson_apple_pie", ModBlocks.CRIMSON_APPLE_PIE.get(), pieBottom, pieSide);
        pie("starlight_berry_pie", ModBlocks.STARLIGHT_BERRY_PIE.get(), pieBottom, pieSide);
        galaxyCake();

        // 퇴비 상자: 찬 만큼 더미가 올라오고, 다 삭으면 유기 퇴비 색. 아이템은 빈 상자.
        getVariantBuilder(ModBlocks.COMPOST_BIN.get()).forAllStates(state -> {
            CompostBinBlock.Contents contents = state.getValue(CompostBinBlock.CONTENTS);
            String suffix = contents == CompostBinBlock.Contents.EMPTY ? "" : "_" + contents.getSerializedName();
            return ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc("block/compost_bin" + suffix))).build();
        });
        simpleBlockItem(ModBlocks.COMPOST_BIN.get(), models().getExistingFile(modLoc("block/compost_bin")));

        // 발효 항아리: 비었으면 열린 입, 익는 중에는 뚜껑, 다 익으면 열린 입에 김치·깍두기. 아이템은 빈 항아리.
        ModelFile emptyJar = models().getExistingFile(modLoc("block/fermentation_jar"));
        getVariantBuilder(ModBlocks.FERMENTATION_JAR.get()).forAllStates(state -> {
            FermentationJarBlock.Contents contents = state.getValue(FermentationJarBlock.CONTENTS);
            String suffix = switch (contents) {
                case EMPTY -> "";
                case FERMENTING -> "_closed";
                case KIMCHI -> "_kimchi";
                case KKAKDUGI -> "_kkakdugi";
                case PICKLE -> "_pickle";
                case DOENJANG -> "_doenjang";
                case GOCHUJANG -> "_gochujang";
                case GREEN_PLUM_SYRUP -> "_green_plum_syrup";
            };
            return ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc("block/fermentation_jar" + suffix))).build();
        });
        simpleBlockItem(ModBlocks.FERMENTATION_JAR.get(), emptyJar);

        // 석쇠: 숯이 꺼졌을 때와 불이 붙었을 때. 아이템은 꺼진 석쇠.
        ModelFile grill = models().getExistingFile(modLoc("block/grill"));
        ModelFile grillLit = models().getExistingFile(modLoc("block/grill_lit"));
        getVariantBuilder(ModBlocks.GRILL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(GrillBlock.LIT) ? grillLit : grill).build());
        simpleBlockItem(ModBlocks.GRILL.get(), grill);

        // 훈연실: 손으로 만든 모델(앞이 트인 쪽이 북쪽)을 FACING대로 돌린다.
        ModelFile smokehouse = models().getExistingFile(modLoc("block/smokehouse"));
        horizontalBlock(ModBlocks.SMOKEHOUSE.get(), smokehouse);
        simpleBlockItem(ModBlocks.SMOKEHOUSE.get(), smokehouse);
        // 회전식 구이대: 놓은 모델은 기둥이 아래 칸까지 내려오고, 아이템은 짧은 기둥 모델이다.
        horizontalBlock(ModBlocks.ROTISSERIE.get(), models().getExistingFile(modLoc("block/rotisserie")));
        simpleBlockItem(ModBlocks.ROTISSERIE.get(), models().getExistingFile(modLoc("block/rotisserie_inventory")));

        // 유제품: 버터 제조기(돌지 않는 둥근 통, 교반봉은 렌더러), 치즈 제조대(FACING, 통에 든 것), 숙성 선반(FACING).
        ModelFile churn = models().getExistingFile(modLoc("block/butter_churn"));
        simpleBlock(ModBlocks.BUTTER_CHURN.get(), churn);
        simpleBlockItem(ModBlocks.BUTTER_CHURN.get(), churn);
        ModelFile stationEmpty = models().getExistingFile(modLoc("block/cheese_station"));
        ModelFile stationMilk = models().getExistingFile(modLoc("block/cheese_station_milk"));
        ModelFile stationCurd = models().getExistingFile(modLoc("block/cheese_station_curd"));
        horizontalBlock(ModBlocks.CHEESE_STATION.get(), state -> switch (state.getValue(CheeseStationBlock.CONTENTS)) {
            case EMPTY -> stationEmpty;
            case MILK -> stationMilk;
            case CURD -> stationCurd;
        });
        simpleBlockItem(ModBlocks.CHEESE_STATION.get(), stationEmpty);
        ModelFile agingRack = models().getExistingFile(modLoc("block/aging_rack"));
        horizontalBlock(ModBlocks.AGING_RACK.get(), agingRack);
        simpleBlockItem(ModBlocks.AGING_RACK.get(), agingRack);
        // 치즈 덩이: 생치즈는 한 모양, 숙성 치즈는 자른 만큼(BITES) 4분의 1씩 빠진 모양을 FD 파이처럼 FACING대로 돌린다.
        simpleBlock(ModBlocks.FRESH_CHEESE_WHEEL.get(), models().getExistingFile(modLoc("block/fresh_cheese_wheel")));
        slicedFood(ModBlocks.AGED_CHEESE_WHEEL.get(), "aged_cheese_wheel");
        // 제면기: 앞(FACING)으로 면이 나오고, 칼날(CUTTER)에 따라 앞면이 다르다. 손잡이는 렌더러가 따로 그린다.
        ModelFile pastaWide = models().getExistingFile(modLoc("block/pasta_maker"));
        ModelFile pastaThin = models().getExistingFile(modLoc("block/pasta_maker_thin"));
        horizontalBlock(ModBlocks.PASTA_MAKER.get(),
                state -> state.getValue(PastaMakerBlock.CUTTER) == PastaMakerBlock.Cutter.THIN ? pastaThin : pastaWide);
        simpleBlockItem(ModBlocks.PASTA_MAKER.get(), pastaWide);
        // 보존용 항아리: 빈 병, 잼마다 익는 중(_raw)과 다 된 모습.
        getVariantBuilder(ModBlocks.PRESERVING_JAR.get()).forAllStates(state -> {
            PreservingJarBlock.Contents contents = state.getValue(PreservingJarBlock.CONTENTS);
            String name = contents == PreservingJarBlock.Contents.EMPTY ? "preserving_jar"
                    : "preserving_jar_" + contents.getSerializedName();
            return ConfiguredModel.builder().modelFile(models().getExistingFile(modLoc("block/" + name))).build();
        });
        simpleBlockItem(ModBlocks.PRESERVING_JAR.get(), models().getExistingFile(modLoc("block/preserving_jar")));
        // 피자 한 판도 같은 방식이다.
        slicedFood(ModBlocks.CHEESE_PIZZA.get(), "cheese_pizza");
        slicedFood(ModBlocks.MUSHROOM_PIZZA.get(), "mushroom_pizza");
        slicedFood(ModBlocks.MARGHERITA_PIZZA.get(), "margherita_pizza");
        slicedFood(ModBlocks.HAWAIIAN_PIZZA.get(), "hawaiian_pizza");
        slicedFood(ModBlocks.SMOKED_MEAT_PIZZA.get(), "smoked_meat_pizza");

        // 농산물 상자는 FD 상자처럼 윗면·옆면에 농산물, 밑면은 FD 상자 밑판. 보리 자루는 FD 쌀 자루의 옆·밑·매듭에 보리 윗면.
        ResourceLocation crateBottom = ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/crate_bottom");
        for (StorageBlockSet set : StorageBlockSet.ALL) {
            Block block = set.block().get();
            String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
            ModelFile model;
            if (set.crate()) {
                model = models().cubeBottomTop(name, modLoc("block/" + name + "_side"), crateBottom, modLoc("block/" + name + "_top"));
            } else {
                ResourceLocation side = ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/rice_bag_side");
                ResourceLocation tied = ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/rice_bag_side_tied");
                model = models().cube(name, ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/rice_bag_bottom"),
                        modLoc("block/" + name + "_top"), tied, tied, side, side).texture("particle", modLoc("block/" + name + "_top"));
            }
            simpleBlock(block, model);
            simpleBlockItem(block, model);
        }

        // 작물 장식: 매다는 송이·줄·타래는 cross 모델, 알로에 화분은 바닐라 화분 틀에 다 자란 알로에.
        hangingProduce(ModBlocks.DATE_BUNCH.get());
        hangingProduce(ModBlocks.DRIED_FIG_STRING.get());
        hangingProduce(ModBlocks.GARLIC_BRAID.get());
        hangingProduce(ModBlocks.CHILI_PEPPER_STRING.get());
        hangingProduce(ModBlocks.CORN_BUNCH.get());
        hangingProduce(ModBlocks.DRIED_HOPS_BUNCH.get());
        hangingProduce(ModBlocks.FLAME_PEPPER_STRING.get());
        hangingProduce(ModBlocks.BLUE_FLAME_PEPPER_STRING.get());
        hangingProduce(ModBlocks.ASH_WHEAT_BUNCH.get());
        hangingProduce(ModBlocks.ENDER_PEPPER_STRING.get());
        hangingProduce(ModBlocks.GALAXY_MUSHROOM_STRING.get());
        hangingProduce(ModBlocks.STARLIGHT_WHEAT_BUNCH.get());
        simpleBlock(ModBlocks.POTTED_ALOE.get(), models().withExistingParent("potted_aloe", mcLoc("block/flower_pot_cross"))
                .texture("plant", modLoc("block/aloe_crop_stage3")).renderType("cutout"));
        ModBlocks.POTTED_SAPLINGS.forEach((sapling, potted) -> simpleBlock(potted.get(),
                models().withExistingParent(name(potted.get()), mcLoc("block/flower_pot_cross"))
                        .texture("plant", modLoc("block/" + sapling.getId().getPath())).renderType("cutout")));
        // 묘목 화분: 화분만 (나무는 렌더러가 그린다).
        simpleBlockWithItem(ModBlocks.SAPLING_POT.get(), models().getExistingFile(modLoc("block/sapling_pot")));
        // 대형 화분: 물기가 있으면 흙이 젖은 모습.
        ModelFile dryPot = models().getExistingFile(modLoc("block/large_pot"));
        ModelFile moistPot = models().withExistingParent("large_pot_moist", modLoc("block/large_pot")).texture("soil", mcLoc("block/farmland_moist"));
        getVariantBuilder(ModBlocks.LARGE_POT.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(net.minecraft.world.level.block.FarmBlock.MOISTURE) > 0 ? moistPot : dryPot).build());
        simpleBlockItem(ModBlocks.LARGE_POT.get(), dryPot);

        // 줄기 작물(네더·엔드, 머스크멜론): 열매는 바닐라 호박·수박처럼 옆·위 텍스처 기둥. 줄기는 바닐라 줄기 틀에 미리 색을 입힌 텍스처
        // (바닐라 줄기는 블록 색 처리로 물들지만, 우리 줄기는 색 처리 없이 그림 색 그대로 보인다).
        for (String name : List.of("infernal_pumpkin", "lava_melon", "gravity_pumpkin", "starlight_melon", "muskmelon")) {
            Block fruit = BuiltInRegistries.BLOCK.get(modLoc(name));
            ModelFile fruitModel = models().cubeColumn(name, modLoc("block/" + name + "_side"), modLoc("block/" + name + "_top"));
            simpleBlock(fruit, fruitModel);
            simpleBlockItem(fruit, fruitModel);
            Block stem = BuiltInRegistries.BLOCK.get(modLoc(name + "_stem"));
            getVariantBuilder(stem).forAllStates(state -> {
                int age = state.getValue(net.minecraft.world.level.block.StemBlock.AGE);
                return ConfiguredModel.builder().modelFile(models().withExistingParent(name + "_stem_stage" + age,
                        mcLoc("block/stem_growth" + age)).texture("stem", modLoc("block/" + name + "_stem")).renderType("cutout")).build();
            });
            Block attached = BuiltInRegistries.BLOCK.get(modLoc("attached_" + name + "_stem"));
            ModelFile attachedModel = models().withExistingParent("attached_" + name + "_stem", mcLoc("block/stem_fruit"))
                    .texture("stem", modLoc("block/" + name + "_stem")).texture("upperstem", modLoc("block/attached_" + name + "_stem"))
                    .renderType("cutout");
            // 바닐라 붙은 줄기 상태 파일과 같은 회전 (서쪽이 기본).
            getVariantBuilder(attached).forAllStates(state -> ConfiguredModel.builder().modelFile(attachedModel)
                    .rotationY(switch (state.getValue(net.minecraft.world.level.block.AttachedStemBlock.FACING)) {
                        case EAST -> 180;
                        case NORTH -> 90;
                        case SOUTH -> 270;
                        default -> 0;
                    }).build());
        }

        // 온실 유리: 반투명 큐브 (물든 판이 겹쳐 보이도록 translucent).
        for (Block glass : new Block[] {ModBlocks.NETHER_GREENHOUSE_GLASS.get(), ModBlocks.END_GREENHOUSE_GLASS.get()}) {
            String name = BuiltInRegistries.BLOCK.getKey(glass).getPath();
            ModelFile model = models().cubeAll(name, modLoc("block/" + name)).renderType("translucent");
            simpleBlock(glass, model);
            simpleBlockItem(glass, model);
        }
    }

    /**
     * 용암 관개로와 관개 수로: 손으로 만든 부품을 멀티파트로 쌓는다. 몸통은 늘, 방향마다 막혔으면 테두리·이어졌으면 열린 바닥,
     * 찼으면 가운데 용암(물)과 이어진 쪽 용암(물). 아이템은 손에 들 때 그대로 놓이는 빈 수로 한 칸.
     */
    private <T extends Comparable<T>> void channel(Block channel, String base, String liquid,
                                                   net.minecraft.world.level.block.state.properties.Property<T> property, T[] filled) {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(channel);
        builder.part().modelFile(models().getExistingFile(modLoc(base + "_base"))).addModel().end();
        builder.part().modelFile(models().getExistingFile(modLoc(base + liquid))).addModel()
                .condition(property, filled).end();
        LavaIrrigationChannelBlock.CONNECTIONS.forEach((direction, side) -> {
            String name = direction.getSerializedName();
            builder.part().modelFile(models().getExistingFile(modLoc(base + "_rim_" + name))).addModel()
                    .condition(side, false).end();
            builder.part().modelFile(models().getExistingFile(modLoc(base + "_open_" + name))).addModel()
                    .condition(side, true).end();
            builder.part().modelFile(models().getExistingFile(modLoc(base + liquid + "_" + name))).addModel()
                    .condition(side, true).condition(property, filled).end();
        });
        simpleBlockItem(channel, models().getExistingFile(modLoc(base + "_empty")));
    }

    /**
     * 포도 지지대: 울타리처럼 멀티파트. 기둥은 항상, 북쪽 가로대 모델은 이어진 방향마다 돌려서 붙인다.
     * 아이템은 남북으로 가로대가 난 한 칸짜리 모양(grape_trellis_inventory).
     */
    private void grapeTrellis() {
        ModelFile post = models().getExistingFile(modLoc("block/grape_trellis_post"));
        ModelFile side = models().getExistingFile(modLoc("block/grape_trellis_side"));
        ModelFile ironPost = ironTrellisPart("post");
        ModelFile ironSide = ironTrellisPart("side");
        trellis(ModBlocks.GRAPE_TRELLIS.get(), post, side, models().getExistingFile(modLoc("block/grape_trellis_inventory")));
        trellis(ModBlocks.IRON_TRELLIS.get(), ironPost, ironSide, ironTrellisPart("inventory"));
        for (var vine : ModBlocks.GRAPE_VINES) {
            grapeVine(vine.get(), post, side, ironPost, ironSide);
        }
    }

    /** 철제 지지대 조각: 나무 지지대 모델에 쇠 텍스처를 입힌다. */
    private ModelFile ironTrellisPart(String part) {
        return models().withExistingParent("iron_trellis_" + part, modLoc("block/grape_trellis_" + part))
                .texture("particle", modLoc("block/iron_trellis_post")).texture("post", modLoc("block/iron_trellis_post"))
                .texture("post_top", modLoc("block/iron_trellis_post_top")).texture("rail", modLoc("block/iron_trellis_rail"))
                .texture("twine", modLoc("block/iron_trellis_collar"));
    }

    private void trellis(Block trellis, ModelFile post, ModelFile side, ModelFile inventory) {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(trellis);
        builder.part().modelFile(post).addModel().end();
        int rotation = 0;
        for (BooleanProperty direction : new BooleanProperty[] {
                GrapeTrellisBlock.NORTH, GrapeTrellisBlock.EAST, GrapeTrellisBlock.SOUTH, GrapeTrellisBlock.WEST}) {
            builder.part().modelFile(side).rotationY(rotation).addModel().condition(direction, true).end();
            rotation += 90;
        }
        simpleBlockItem(trellis, inventory);
    }

    private static final BooleanProperty[] SIDES = {
            GrapeTrellisBlock.NORTH, GrapeTrellisBlock.EAST, GrapeTrellisBlock.SOUTH, GrapeTrellisBlock.WEST};

    /**
     * 포도 덩굴: 지지대 멀티파트(기둥 + 이어진 방향 가로대) 위에 단계별 덩굴 조각을 덧붙인다.
     * 0단계 새순(아래 절반), 1단계부터 기둥 전체, 2단계부터 이어진 가로대마다 잎, 3단계에 품종 송이
     * (기둥 옆과 이어진 가로대 아래).
     */
    private void grapeVine(GrapeVineBlock vine, ModelFile post, ModelFile side, ModelFile ironPost, ModelFile ironSide) {
        String variety = name(vine).replace("_vine", "");
        ModelFile sprout = models().getExistingFile(modLoc("block/grape_vine_stem_sprout"));
        ModelFile stem = models().getExistingFile(modLoc("block/grape_vine_stem"));
        ModelFile canopy = models().getExistingFile(modLoc("block/grape_vine_canopy"));
        if (vine.isDimensional()) {
            // 차원(네더·엔드) 품종은 차원 색 잎·덩굴 그림(<품종>_vine_leaves, <품종>_vine_canopy)을 입힌다.
            ResourceLocation leaves = modLoc("block/" + variety + "_vine_leaves");
            ResourceLocation canopyTexture = modLoc("block/" + variety + "_vine_canopy");
            sprout = models().withExistingParent(variety + "_vine_stem_sprout", modLoc("block/grape_vine_stem_sprout"))
                    .texture("leaves", leaves).texture("particle", leaves).renderType("cutout");
            stem = models().withExistingParent(variety + "_vine_stem", modLoc("block/grape_vine_stem"))
                    .texture("leaves", leaves).texture("particle", leaves).renderType("cutout");
            canopy = models().withExistingParent(variety + "_vine_canopy", modLoc("block/grape_vine_canopy"))
                    .texture("canopy", canopyTexture).texture("particle", canopyTexture).renderType("cutout");
        }
        ResourceLocation cluster = modLoc("block/" + variety + "_vine_cluster");
        ModelFile clusterPost = models().withExistingParent(variety + "_vine_cluster_post",
                modLoc("block/template_grape_vine_cluster_post")).texture("cluster", cluster).renderType("cutout");
        ModelFile clusterSide = models().withExistingParent(variety + "_vine_cluster_side",
                modLoc("block/template_grape_vine_cluster_side")).texture("cluster", cluster).renderType("cutout");

        MultiPartBlockStateBuilder builder = getMultipartBuilder(vine);
        builder.part().modelFile(post).addModel().condition(GrapeVineBlock.IRON, false).end();
        builder.part().modelFile(ironPost).addModel().condition(GrapeVineBlock.IRON, true).end();
        builder.part().modelFile(sprout).addModel().condition(GrapeVineBlock.AGE, 0).end();
        builder.part().modelFile(stem).addModel().condition(GrapeVineBlock.AGE, 1, 2, 3).end();
        builder.part().modelFile(clusterPost).addModel().condition(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE).end();
        for (int i = 0; i < SIDES.length; i++) {
            int rotation = i * 90;
            builder.part().modelFile(side).rotationY(rotation).addModel()
                    .condition(SIDES[i], true).condition(GrapeVineBlock.IRON, false).end();
            builder.part().modelFile(ironSide).rotationY(rotation).addModel()
                    .condition(SIDES[i], true).condition(GrapeVineBlock.IRON, true).end();
            builder.part().modelFile(canopy).rotationY(rotation).addModel()
                    .condition(SIDES[i], true).condition(GrapeVineBlock.AGE, 2, 3).end();
            builder.part().modelFile(clusterSide).rotationY(rotation).addModel()
                    .condition(SIDES[i], true).condition(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE).end();
        }
    }

    /**
     * 모델은 src/main/resources의 손으로 만든 두 파일(Blockbench로 열 수 있다). 기준 방향은 북쪽.
     * 블록 상태는 아랫돌만 그리고, 윗돌(+어처구니)은 블록 엔티티 렌더러가 돌리며 그린다.
     * 아이템은 둘을 합친 composite 모델이다.
     */
    private void millstone() {
        Block millstone = ModBlocks.MILLSTONE.get();
        ModelFile base = models().getExistingFile(modLoc("block/millstone_base"));
        ModelFile upper = models().getExistingFile(modLoc("block/millstone_upper"));
        horizontalBlock(millstone, base);
        itemModels().getBuilder(name(millstone))
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/millstone_side"))
                .customLoader(CompositeModelBuilder::begin)
                .child("base", itemModels().nested().parent(base))
                .child("upper", itemModels().nested().parent(upper))
                .end();
    }

    /** 병입기: 블록 상태는 몸통만 돌리고(누름대·레버는 렌더러가 움직인다), 아이템은 셋을 묶는다. */
    private void bottlingStation() {
        Block station = ModBlocks.BOTTLING_STATION.get();
        ModelFile body = models().getExistingFile(modLoc("block/bottling_station_body"));
        ModelFile item = models().getBuilder(name(station))
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/bottling_station_base_side"))
                .customLoader(CompositeModelBuilder::begin)
                .child("body", models().nested().parent(body).renderType("cutout"))
                .child("plunger", models().nested().parent(models().getExistingFile(modLoc("block/bottling_station_plunger")))
                        .renderType("cutout"))
                .child("lever", models().nested().parent(models().getExistingFile(modLoc("block/bottling_station_lever")))
                        .renderType("cutout"))
                .end();
        horizontalBlock(station, body);
        simpleBlockItem(station, item);
    }

    private void deepFryer() {
        Block fryer = ModBlocks.DEEP_FRYER.get();
        ModelFile model = models().getBuilder(name(fryer))
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/deep_fryer_side"))
                .customLoader(CompositeModelBuilder::begin)
                .child("pot", models().nested().parent(models().getExistingFile(modLoc("block/deep_fryer_pot")))
                        .renderType("solid"))
                .child("oil", models().nested().parent(models().getExistingFile(modLoc("block/deep_fryer_oil")))
                        .renderType("translucent"))
                .child("basket", models().nested().parent(models().getExistingFile(modLoc("block/deep_fryer_basket")))
                        .renderType("cutout"))
                .end();
        horizontalBlock(fryer, models().getExistingFile(modLoc("block/deep_fryer_pot")));
        simpleBlockItem(fryer, model);
    }

    private void fourStageCrop(Block block) {
        String name = name(block);
        getVariantBuilder(block).forAllStates(state ->
                ConfiguredModel.builder()
                        .modelFile(cropModel(name + "_stage" + state.getValue(FourStageCropBlock.AGE)))
                        .build());
    }

    private void tallCrop(Block block) {
        String name = name(block);
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(TallCropBlock.AGE);
            String model = state.getValue(TallCropBlock.HALF) == DoubleBlockHalf.LOWER
                    ? name + "_lower_stage" + age
                    // 윗칸은 age 1부터만 생긴다. age 0 윗칸은 실제로 놓이지 않지만 상태가 있으니 1단계 모델로 채운다.
                    : name + "_upper_stage" + Math.max(age, TallCropBlock.DOUBLE_FROM_AGE);
            return ConfiguredModel.builder().modelFile(cropModel(model)).build();
        });
    }

    /**
     * 열매 잎: 0단계는 바탕 나무 잎(참나무·아카시아) 모양 그대로, 1~3단계는 그 위에
     * 꽃·덜 익은 열매·익은 열매를 겹친 모델.
     */
    private void fruitLeaves(FruitTreeSet tree) {
        FruitLeavesBlock block = tree.leaves().get();
        String name = name(block);
        ResourceLocation base = BuiltInRegistries.BLOCK.getKey(tree.shape().baseLeaves()).withPrefix("block/");
        ModelFile[] stages = new ModelFile[FruitLeavesBlock.MAX_AGE + 1];
        // 모드 블록은 바닐라 잎처럼 렌더 타입이 정해져 있지 않아 모델에 적는다 (안 적으면 비친 칸이 검게 칠해진다).
        stages[0] = models().withExistingParent(name + "_stage0", mcLoc("block/leaves"))
                .texture("all", base).renderType("cutout_mipped");
        for (int age = 1; age <= FruitLeavesBlock.MAX_AGE; age++) {
            stages[age] = models().withExistingParent(name + "_stage" + age, modLoc(tree.shape().tinted()
                            ? "block/template_fruit_leaves" : "block/template_fruit_leaves_untinted"))
                    .texture("leaves", base)
                    .texture("fruit", modLoc("block/" + name + "_stage" + age));
        }
        getVariantBuilder(block).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(stages[state.getValue(FruitLeavesBlock.AGE)]).build(),
                FruitLeavesBlock.DISTANCE, FruitLeavesBlock.PERSISTENT, FruitLeavesBlock.WATERLOGGED);
    }

    /** 엔더 벌통 앞 선반 네 칸의 왼쪽 x (모델 좌표, 앞면은 북쪽). */
    private static final float[] HIVE_SLOTS = {12.0F, 8.5F, 5.0F, 1.5F};

    /**
     * 엔더 벌통: 바닐라 벌통처럼 앞면 하나에 위아래 마구리. 앞 선반에 걸린 병(별빛 꿀 병, 빈 병)을 앞면 아래쪽에 작게 그린다.
     * 별빛 꿀 병이 걸려 있거나 꿀이 다 차면 앞면이 꿀 찬 그림으로 바뀐다. 병 조합마다 모델 하나, 방향은 돌려서 쓴다.
     */
    private void enderHive() {
        EnderHiveBlock block = ModBlocks.ENDER_HIVE.get();
        int max = EnderHiveBlock.MAX;
        ModelFile[][][] models = new ModelFile[max + 1][max + 1][2];
        for (int filled = 0; filled <= max; filled++) {
            for (int bottles = 0; filled + bottles <= max; bottles++) {
                for (int honey = 0; honey < 2; honey++) {
                    String name = "ender_hive" + (honey == 1 ? "_honey" : "") + (filled + bottles == 0 ? "" : "_f" + filled + "_b" + bottles);
                    var model = models().getBuilder(name).parent(models().getExistingFile(mcLoc("block/block")))
                            .texture("particle", modLoc("block/ender_hive_side"))
                            .texture("front", modLoc(honey == 1 ? "block/ender_hive_front_honey" : "block/ender_hive_front"))
                            .texture("side", modLoc("block/ender_hive_side"))
                            .texture("end", modLoc("block/ender_hive_end"))
                            .texture("empty", mcLoc("item/glass_bottle"))
                            .texture("filled", modLoc("item/starlight_honey_bottle"))
                            .renderType("cutout");
                    model.element().from(0, 0, 0).to(16, 16, 16)
                            .allFaces((dir, face) -> face.texture(switch (dir) {
                                case NORTH -> "#front";
                                case UP, DOWN -> "#end";
                                default -> "#side";
                            }).cullface(dir))
                            .end();
                    for (int slot = 0; slot < max; slot++) {
                        String texture = slot < filled ? "#filled" : slot < filled + bottles ? "#empty" : null;
                        if (texture != null) {
                            float x = HIVE_SLOTS[slot];
                            model.element().from(x, 1, -0.05F).to(x + 3, 5, -0.05F)
                                    .face(net.minecraft.core.Direction.NORTH).uvs(2, 0, 14, 16).texture(texture).end()
                                    .end();
                        }
                    }
                    models[filled][bottles][honey] = model;
                }
            }
        }
        getVariantBuilder(block).forAllStates(state -> {
            int filled = state.getValue(EnderHiveBlock.FILLED);
            int bottles = Math.min(state.getValue(EnderHiveBlock.BOTTLES), max - filled);
            int honey = filled > 0 || EnderHiveBlock.stored(state) >= max ? 1 : 0;
            int y = ((int) state.getValue(EnderHiveBlock.FACING).toYRot() + 180) % 360;
            return ConfiguredModel.builder().modelFile(models[filled][bottles][honey]).rotationY(y).build();
        });
        simpleBlockItem(block, models[0][0][0]);
    }

    private void sapling(Block block) {
        String name = name(block);
        simpleBlock(block, models().cross(name, modLoc("block/" + name)).renderType("cutout"));
    }

    private void hangingProduce(Block block) {
        String name = name(block);
        simpleBlock(block, models().cross(name, modLoc("block/" + name)).renderType("cutout"));
    }

    private void wildCrop(Block block) {
        String name = name(block);
        simpleBlock(block, models().cross(name, modLoc("block/" + name)).renderType("cutout"));
    }

    private ModelFile cropModel(String name) {
        return models().crop(name, modLoc("block/" + name)).renderType("cutout");
    }

    private static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    /**
     * 은하 케이크: 바닐라 케이크 모델(통 케이크, 조각 먹은 모양)에 은하 케이크 면. 파이처럼 네 조각이라 바닐라 일곱 조각 중
     * 0, 2, 4, 6조각 먹은 모양을 쓴다. 방향은 파이와 같다.
     */
    private void galaxyCake() {
        String[] parents = {"block/cake", "block/cake_slice2", "block/cake_slice4", "block/cake_slice6"};
        ModelFile[] models = new ModelFile[4];
        for (int bites = 0; bites < 4; bites++) {
            models[bites] = models().withExistingParent(bites == 0 ? "galaxy_cake" : "galaxy_cake_slice" + bites, mcLoc(parents[bites]))
                    .texture("particle", modLoc("block/galaxy_cake_side"))
                    .texture("bottom", modLoc("block/galaxy_cake_bottom"))
                    .texture("top", modLoc("block/galaxy_cake_top"))
                    .texture("side", modLoc("block/galaxy_cake_side"))
                    .texture("inside", modLoc("block/galaxy_cake_inner"));
        }
        getVariantBuilder(ModBlocks.GALAXY_CAKE.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models[state.getValue(PieBlock.BITES)])
                .rotationY(((int) state.getValue(PieBlock.FACING).toYRot() + 180) % 360)
                .build());
    }

    /** 수정나무 목재 세트: 바닐라 목재 블록과 같은 모델 틀에 수정나무 면. 문·다락문은 바닐라처럼 cutout. */
    private void crystalWoodSet() {
        ResourceLocation log = modLoc("block/crystal_log");
        ResourceLocation stripped = modLoc("block/stripped_crystal_log");
        ResourceLocation planks = modLoc("block/crystal_planks");
        axisBlock(ModBlocks.CRYSTAL_WOOD.get(), log, log);
        logBlock(ModBlocks.STRIPPED_CRYSTAL_LOG.get());
        axisBlock(ModBlocks.STRIPPED_CRYSTAL_WOOD.get(), stripped, stripped);
        simpleBlock(ModBlocks.CRYSTAL_PLANKS.get());
        stairsBlock(ModBlocks.CRYSTAL_STAIRS.get(), planks);
        slabBlock(ModBlocks.CRYSTAL_SLAB.get(), planks, planks);
        fenceBlock(ModBlocks.CRYSTAL_FENCE.get(), planks);
        fenceGateBlock(ModBlocks.CRYSTAL_FENCE_GATE.get(), planks);
        doorBlockWithRenderType(ModBlocks.CRYSTAL_DOOR.get(), modLoc("block/crystal_door_bottom"), modLoc("block/crystal_door_top"), "cutout");
        trapdoorBlockWithRenderType(ModBlocks.CRYSTAL_TRAPDOOR.get(), modLoc("block/crystal_trapdoor"), true, "cutout");
        pressurePlateBlock(ModBlocks.CRYSTAL_PRESSURE_PLATE.get(), planks);
        buttonBlock(ModBlocks.CRYSTAL_BUTTON.get(), planks);
        for (String name : new String[]{"crystal_wood", "stripped_crystal_log", "stripped_crystal_wood", "crystal_planks",
                "crystal_stairs", "crystal_slab", "crystal_pressure_plate"}) {
            itemModels().withExistingParent(name, modLoc("block/" + name));
        }
        itemModels().withExistingParent("crystal_fence_gate", modLoc("block/crystal_fence_gate"));
        itemModels().withExistingParent("crystal_trapdoor", modLoc("block/crystal_trapdoor_bottom"));
        itemModels().fenceInventory("crystal_fence", planks);
        itemModels().buttonInventory("crystal_button", planks);
        itemModels().basicItem(me.moonscenty.farmerselation.registry.ModItems.CRYSTAL_DOOR.get());
        // 표지판: 블록 모델은 부서질 때 조각(particle)만 쓰고, 그림은 표지판 렌더러가 그린다.
        signBlock(ModBlocks.CRYSTAL_SIGN.get(), ModBlocks.CRYSTAL_WALL_SIGN.get(), planks);
        hangingSignBlock(ModBlocks.CRYSTAL_HANGING_SIGN.get(), ModBlocks.CRYSTAL_WALL_HANGING_SIGN.get(), stripped);
        itemModels().basicItem(me.moonscenty.farmerselation.registry.ModItems.CRYSTAL_SIGN.get());
        itemModels().basicItem(me.moonscenty.farmerselation.registry.ModItems.CRYSTAL_HANGING_SIGN.get());
        itemModels().basicItem(me.moonscenty.farmerselation.registry.ModItems.CRYSTAL_BOAT.get());
        itemModels().basicItem(me.moonscenty.farmerselation.registry.ModItems.CRYSTAL_CHEST_BOAT.get());
    }

    /** FD 파이 틀 모델 넷(통 파이, 먹은 조각 1~3)과 방향 상태. 윗면은 block/&lt;name&gt;_top, 단면은 block/&lt;name&gt;_inner. */
    private void pie(String name, Block block, ResourceLocation bottom, ResourceLocation side) {
        ModelFile[] models = new ModelFile[4];
        models[0] = models().withExistingParent(name, ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/template_pie"))
                .texture("bottom", bottom).texture("side", side).texture("top", modLoc("block/" + name + "_top"));
        for (int bites = 1; bites < 4; bites++) {
            models[bites] = models().withExistingParent(name + "_slice" + bites,
                            ResourceLocation.fromNamespaceAndPath("farmersdelight", "block/template_pie_slice" + bites))
                    .texture("bottom", bottom).texture("side", side).texture("top", modLoc("block/" + name + "_top"))
                    .texture("inner", modLoc("block/" + name + "_inner"));
        }
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models[state.getValue(PieBlock.BITES)])
                .rotationY(((int) state.getValue(PieBlock.FACING).toYRot() + 180) % 360)
                .build());
    }

    /** 연회 블록: 손으로 쓴 단계 모델(name_stage0~3, name_leftovers)을 남은 인분과 방향에 맞춘다. */
    private void feast(Block block, String name) {
        getVariantBuilder(block).forAllStates(state -> {
            int servings = state.getValue(FeastBlock.SERVINGS);
            String suffix = servings == 0 ? "leftovers" : "stage" + (4 - servings);
            return ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(modLoc("block/" + name + "_" + suffix)))
                    .rotationY(((int) state.getValue(FeastBlock.FACING).toYRot() + 180) % 360)
                    .build();
        });
    }
}
