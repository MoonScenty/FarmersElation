package me.moonscenty.farmerselation.registry;

import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.KneadingBoardBlock;
import me.moonscenty.farmerselation.block.FoodPressBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.block.MillstoneBlock;
import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.block.SteamerBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.world.ModTreeFeatures;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.block.WildCropBlock;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FarmersElation.MOD_ID);

    // 오버월드 작물. 블록 아이템은 없고, 씨앗 아이템으로 심는다.
    // ModItems와 서로 참조하므로 씨앗은 람다로 늦게 읽는다 (클래스 초기화 순서 문제 방지).
    public static final DeferredBlock<FourStageCropBlock> GARLIC_CROP = crop("garlic_crop", () -> ModItems.GARLIC_CLOVE.get());
    public static final DeferredBlock<FourStageCropBlock> CHILI_PEPPER_CROP = crop("chili_pepper_crop", () -> ModItems.CHILI_PEPPER_SEEDS.get());
    public static final DeferredBlock<TallCropBlock> CORN_CROP = BLOCKS.register("corn_crop",
            () -> new TallCropBlock(() -> ModItems.CORN_KERNELS.get(), Block.Properties.ofFullCopy(Blocks.WHEAT)));
    public static final DeferredBlock<FourStageCropBlock> BARLEY_CROP = crop("barley_crop", () -> ModItems.BARLEY_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> SOYBEAN_CROP = crop("soybean_crop", () -> ModItems.SOYBEAN.get());
    public static final DeferredBlock<FourStageCropBlock> STRAWBERRY_CROP = crop("strawberry_crop", () -> ModItems.STRAWBERRY_SEEDS.get());

    // 야생 작물. Farmer's Delight의 야생 작물과 같은 블록 클래스를 쓴다.
    // 효과는 수상한 스튜에 넣었을 때 붙는 효과다.
    public static final DeferredBlock<WildCropBlock> WILD_GARLIC = wildCrop("wild_garlic", MobEffects.REGENERATION, 8);
    public static final DeferredBlock<WildCropBlock> WILD_CHILI_PEPPER = wildCrop("wild_chili_pepper", MobEffects.FIRE_RESISTANCE, 4);
    public static final DeferredBlock<WildCropBlock> WILD_CORN = wildCrop("wild_corn", MobEffects.SATURATION, 1);
    public static final DeferredBlock<WildCropBlock> WILD_BARLEY = wildCrop("wild_barley", MobEffects.JUMP, 6);
    public static final DeferredBlock<WildCropBlock> WILD_SOYBEAN = wildCrop("wild_soybean", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_STRAWBERRY = wildCrop("wild_strawberry", MobEffects.MOVEMENT_SPEED, 6);

    // 과일나무: 바닐라 나무 원목·잎 사이에 열매 잎이 섞여 자란다. 묘목은 열매 잎에서 떨어진다.
    public static final DeferredBlock<FruitLeavesBlock> APPLE_LEAVES = fruitLeaves("apple_leaves");
    public static final DeferredBlock<SaplingBlock> APPLE_SAPLING = sapling("apple_sapling", ModTreeFeatures.APPLE);
    public static final DeferredBlock<FruitLeavesBlock> ORANGE_LEAVES = fruitLeaves("orange_leaves");
    public static final DeferredBlock<SaplingBlock> ORANGE_SAPLING = sapling("orange_sapling", ModTreeFeatures.ORANGE);
    // 올리브나무는 아카시아 원목·잎 사이에 열매 잎이 섞인다.
    public static final DeferredBlock<FruitLeavesBlock> OLIVE_LEAVES = fruitLeaves("olive_leaves");
    public static final DeferredBlock<SaplingBlock> OLIVE_SAPLING = sapling("olive_sapling", ModTreeFeatures.OLIVE);

    // 조리 도구
    public static final DeferredBlock<MillstoneBlock> MILLSTONE = BLOCKS.register("millstone",
            () -> new MillstoneBlock(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<BakingOvenBlock> BAKING_OVEN = BLOCKS.register("baking_oven",
            () -> new BakingOvenBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(BakingOvenBlock.LIT) ? BakingOvenBlock.LIT_LIGHT : 0)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<SteamerBlock> STEAMER = BLOCKS.register("steamer",
            () -> new SteamerBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.BAMBOO_WOOD)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<MortarBlock> MORTAR = BLOCKS.register("mortar",
            () -> new MortarBlock(Block.Properties.of()
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FoodPressBlock> FOOD_PRESS = BLOCKS.register("food_press",
            () -> new FoodPressBlock(Block.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    /** 무쇠 솥. FD 냄비처럼 쇠 소리가 나고 곡괭이로 캔다. */
    public static final DeferredBlock<DeepFryerBlock> DEEP_FRYER = BLOCKS.register("deep_fryer",
            () -> new DeepFryerBlock(Block.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.LANTERN)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<KneadingBoardBlock> KNEADING_BOARD = BLOCKS.register("kneading_board",
            () -> new KneadingBoardBlock(Block.Properties.of()
                    .mapColor(MapColor.SAND)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)));
    /** 포도 지지대: 울타리처럼 가볍고 금방 부서지는 나무 기둥. */
    public static final DeferredBlock<GrapeTrellisBlock> GRAPE_TRELLIS = BLOCKS.register("grape_trellis",
            () -> new GrapeTrellisBlock(Block.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()));

    private ModBlocks() {
    }

    private static DeferredBlock<FourStageCropBlock> crop(String name, Supplier<? extends ItemLike> seed) {
        return BLOCKS.register(name, () -> new FourStageCropBlock(seed, Block.Properties.ofFullCopy(Blocks.WHEAT)));
    }

    private static DeferredBlock<WildCropBlock> wildCrop(String name, Holder<MobEffect> stewEffect, int stewSeconds) {
        return BLOCKS.register(name,
                () -> new WildCropBlock(stewEffect, stewSeconds, Block.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    }

    private static DeferredBlock<FruitLeavesBlock> fruitLeaves(String name) {
        return BLOCKS.register(name, () -> new FruitLeavesBlock(Block.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    }

    private static DeferredBlock<SaplingBlock> sapling(String name, TreeGrower grower) {
        return BLOCKS.register(name, () -> new SaplingBlock(grower, Block.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
