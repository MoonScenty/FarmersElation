package me.moonscenty.farmerselation.datagen;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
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

    @Override
    protected void registerStatesAndModels() {
        for (CropSet set : CropSet.OVERWORLD) {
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

        // 절구: 손으로 만든 모델(공이가 비스듬히 꽂힌 돌 그릇)을 FACING대로 돌린다.
        Block mortar = ModBlocks.MORTAR.get();
        ModelFile mortarModel = models().getExistingFile(modLoc("block/mortar"));
        horizontalBlock(mortar, mortarModel);
        simpleBlockItem(mortar, mortarModel);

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

        grapeTrellis();
    }

    /**
     * 포도 지지대: 울타리처럼 멀티파트. 기둥은 항상, 북쪽 가로대 모델은 이어진 방향마다 돌려서 붙인다.
     * 아이템은 남북으로 가로대가 난 한 칸짜리 모양(grape_trellis_inventory).
     */
    private void grapeTrellis() {
        Block trellis = ModBlocks.GRAPE_TRELLIS.get();
        ModelFile post = models().getExistingFile(modLoc("block/grape_trellis_post"));
        ModelFile side = models().getExistingFile(modLoc("block/grape_trellis_side"));
        MultiPartBlockStateBuilder builder = getMultipartBuilder(trellis);
        builder.part().modelFile(post).addModel().end();
        int rotation = 0;
        for (BooleanProperty direction : new BooleanProperty[] {
                GrapeTrellisBlock.NORTH, GrapeTrellisBlock.EAST, GrapeTrellisBlock.SOUTH, GrapeTrellisBlock.WEST}) {
            builder.part().modelFile(side).rotationY(rotation).addModel().condition(direction, true).end();
            rotation += 90;
        }
        simpleBlockItem(trellis, models().getExistingFile(modLoc("block/grape_trellis_inventory")));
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
        ResourceLocation base = mcLoc("block/" + name(tree.shape().baseLeaves));
        ModelFile[] stages = new ModelFile[FruitLeavesBlock.MAX_AGE + 1];
        stages[0] = models().withExistingParent(name + "_stage0", mcLoc("block/leaves"))
                .texture("all", base);
        for (int age = 1; age <= FruitLeavesBlock.MAX_AGE; age++) {
            stages[age] = models().withExistingParent(name + "_stage" + age, modLoc("block/template_fruit_leaves"))
                    .texture("leaves", base)
                    .texture("fruit", modLoc("block/" + name + "_stage" + age));
        }
        getVariantBuilder(block).forAllStatesExcept(
                state -> ConfiguredModel.builder().modelFile(stages[state.getValue(FruitLeavesBlock.AGE)]).build(),
                FruitLeavesBlock.DISTANCE, FruitLeavesBlock.PERSISTENT, FruitLeavesBlock.WATERLOGGED);
    }

    private void sapling(Block block) {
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
}
