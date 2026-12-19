package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.block.ScarecrowBlock;
import me.moonscenty.farmerselation.block.SprinklerBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.BottlingStationBlock;
import me.moonscenty.farmerselation.block.GrapeBasketBlock;
import me.moonscenty.farmerselation.block.WineCoolerBlock;
import me.moonscenty.farmerselation.block.WineGlassBlock;
import me.moonscenty.farmerselation.block.WineRackBlock;
import me.moonscenty.farmerselation.block.YeastCultivatorBlock;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.block.FlamePepperCropBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.EndEnergyCrystalBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.EnderHiveBlock;
import me.moonscenty.farmerselation.block.GalaxyCakeBlock;
import me.moonscenty.farmerselation.block.StrippableLogBlock;
import me.moonscenty.farmerselation.block.EndSaplingBlock;
import me.moonscenty.farmerselation.block.EndFruitLeavesBlock;
import me.moonscenty.farmerselation.block.CrystalLotusRootCropBlock;
import me.moonscenty.farmerselation.block.GravityPumpkinBlock;
import me.moonscenty.farmerselation.block.TilledSoilBlock;
import me.moonscenty.farmerselation.block.RichEndSoilBlock;
import me.moonscenty.farmerselation.block.EndFarmlandBlock;
import me.moonscenty.farmerselation.block.ChorusCompostBlock;
import me.moonscenty.farmerselation.block.Greenhouse;
import me.moonscenty.farmerselation.block.IrrigationChannelBlock;
import me.moonscenty.farmerselation.block.KneadingBoardBlock;
import me.moonscenty.farmerselation.block.SoilBoundCropBlock;
import me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock;
import me.moonscenty.farmerselation.block.FoodPressBlock;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.block.FermentationVatBlock;
import me.moonscenty.farmerselation.block.FermentationJarBlock;
import me.moonscenty.farmerselation.block.GrillBlock;
import me.moonscenty.farmerselation.block.RotisserieBlock;
import me.moonscenty.farmerselation.block.SeasoningShelfBlock;
import me.moonscenty.farmerselation.block.SmokehouseBlock;
import me.moonscenty.farmerselation.block.AgedCheeseWheelBlock;
import me.moonscenty.farmerselation.block.PizzaBlock;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.block.PreservingJarBlock;
import me.moonscenty.farmerselation.block.AgingRackBlock;
import me.moonscenty.farmerselation.block.ButterChurnBlock;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.CheeseWheelBlock;
import me.moonscenty.farmerselation.block.FertilizerSpreaderBlock;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.DimensionWildCropBlock;
import me.moonscenty.farmerselation.block.CompostBinBlock;
import me.moonscenty.farmerselation.block.CranberryCropBlock;
import me.moonscenty.farmerselation.block.LotusRootCropBlock;
import me.moonscenty.farmerselation.block.CinnamonLogBlock;
import me.moonscenty.farmerselation.block.PalmSaplingBlock;
import me.moonscenty.farmerselation.block.VanillaVineBlock;
import me.moonscenty.farmerselation.block.SandCropBlock;
import me.moonscenty.farmerselation.block.WildLotusRootBlock;
import me.moonscenty.farmerselation.block.NetherWildSoils;
import me.moonscenty.farmerselation.block.NyliumFarmlandBlock;
import me.moonscenty.farmerselation.block.RichSoulSoilBlock;
import me.moonscenty.farmerselation.block.DimensionAttachedStemBlock;
import me.moonscenty.farmerselation.block.DimensionStemBlock;
import me.moonscenty.farmerselation.block.SoilBoundTallCropBlock;
import me.moonscenty.farmerselation.block.RichVolcanicSoilBlock;
import me.moonscenty.farmerselation.block.AshCompostBlock;
import me.moonscenty.farmerselation.block.MillstoneBlock;
import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.block.AgingBarrelBlock;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.block.SteamerBlock;
import me.moonscenty.farmerselation.block.DryingRackBlock;
import me.moonscenty.farmerselation.block.HangingProduceBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.world.ModTreeFeatures;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ItemLike;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.PieBlock;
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
    // 김치 재료. 생강은 대두처럼 덩이를 그대로 심는다.
    public static final DeferredBlock<FourStageCropBlock> NAPA_CABBAGE_CROP = crop("napa_cabbage_crop", () -> ModItems.NAPA_CABBAGE_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> RADISH_CROP = crop("radish_crop", () -> ModItems.RADISH_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> GREEN_ONION_CROP = crop("green_onion_crop", () -> ModItems.GREEN_ONION_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> GINGER_CROP = crop("ginger_crop", () -> ModItems.GINGER.get());
    public static final DeferredBlock<FourStageCropBlock> CUCUMBER_CROP = crop("cucumber_crop", () -> ModItems.CUCUMBER_SEEDS.get());
    // 차와 커피. 커피는 생두를 그대로 심는다.
    public static final DeferredBlock<FourStageCropBlock> TEA_CROP = crop("tea_crop", () -> ModItems.TEA_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> COFFEE_CROP = crop("coffee_crop", () -> ModItems.GREEN_COFFEE_BEANS.get());
    // 고구마, 땅콩, 참깨, 블루베리는 거둔 것을 그대로 심고, 가지는 씨앗을 심는다.
    public static final DeferredBlock<FourStageCropBlock> SWEET_POTATO_CROP = crop("sweet_potato_crop", () -> ModItems.SWEET_POTATO.get());
    public static final DeferredBlock<FourStageCropBlock> EGGPLANT_CROP = crop("eggplant_crop", () -> ModItems.EGGPLANT_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> PEANUT_CROP = crop("peanut_crop", () -> ModItems.PEANUT.get());
    public static final DeferredBlock<FourStageCropBlock> SESAME_CROP = crop("sesame_crop", () -> ModItems.SESAME.get());
    public static final DeferredBlock<FourStageCropBlock> BLUEBERRY_CROP = crop("blueberry_crop", () -> ModItems.BLUEBERRY.get());
    // 향신료: 통후추, 겨자씨, 민트는 거둔 것을 그대로 심고, 바질과 고수는 씨앗을 심는다.
    public static final DeferredBlock<FourStageCropBlock> PEPPERCORN_CROP = crop("peppercorn_crop", () -> ModItems.PEPPERCORN.get());
    public static final DeferredBlock<FourStageCropBlock> MUSTARD_SEED_CROP = crop("mustard_seed_crop", () -> ModItems.MUSTARD_SEED.get());
    public static final DeferredBlock<FourStageCropBlock> BASIL_CROP = crop("basil_crop", () -> ModItems.BASIL_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> MINT_CROP = crop("mint_crop", () -> ModItems.MINT.get());
    public static final DeferredBlock<FourStageCropBlock> CILANTRO_CROP = crop("cilantro_crop", () -> ModItems.CILANTRO_SEEDS.get());
    // 채소와 콩: 팥과 완두콩은 거둔 것을 그대로 심고, 시금치와 애호박은 씨앗을 심는다.
    public static final DeferredBlock<FourStageCropBlock> SPINACH_CROP = crop("spinach_crop", () -> ModItems.SPINACH_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> ZUCCHINI_CROP = crop("zucchini_crop", () -> ModItems.ZUCCHINI_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> RED_BEAN_CROP = crop("red_bean_crop", () -> ModItems.RED_BEAN.get());
    public static final DeferredBlock<FourStageCropBlock> PEAS_CROP = crop("peas_crop", () -> ModItems.PEAS.get());
    // 귀리, 파인애플, 라즈베리는 거둔 것을 그대로 심고, 상추, 파프리카, 브로콜리는 씨앗을 심는다.
    public static final DeferredBlock<FourStageCropBlock> LETTUCE_CROP = crop("lettuce_crop", () -> ModItems.LETTUCE_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> BELL_PEPPER_CROP = crop("bell_pepper_crop", () -> ModItems.BELL_PEPPER_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> BROCCOLI_CROP = crop("broccoli_crop", () -> ModItems.BROCCOLI_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> OATS_CROP = crop("oats_crop", () -> ModItems.OATS.get());
    public static final DeferredBlock<FourStageCropBlock> PINEAPPLE_CROP = crop("pineapple_crop", () -> ModItems.PINEAPPLE.get());
    public static final DeferredBlock<FourStageCropBlock> RASPBERRY_CROP = crop("raspberry_crop", () -> ModItems.RASPBERRY.get());
    // 호밀과 블랙베리는 거둔 것을 그대로 심고, 순무, 콜리플라워, 아스파라거스, 셀러리는 씨앗을 심는다.
    public static final DeferredBlock<FourStageCropBlock> TURNIP_CROP = crop("turnip_crop", () -> ModItems.TURNIP_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> CAULIFLOWER_CROP = crop("cauliflower_crop", () -> ModItems.CAULIFLOWER_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> ASPARAGUS_CROP = crop("asparagus_crop", () -> ModItems.ASPARAGUS_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> CELERY_CROP = crop("celery_crop", () -> ModItems.CELERY_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> RYE_CROP = crop("rye_crop", () -> ModItems.RYE.get());
    public static final DeferredBlock<FourStageCropBlock> BLACKBERRY_CROP = crop("blackberry_crop", () -> ModItems.BLACKBERRY.get());
    // 로즈마리와 라벤더는 거둔 가지를 그대로 꽂고, 타임, 파슬리, 오레가노는 씨앗을, 사프란은 알뿌리를 심는다.
    public static final DeferredBlock<FourStageCropBlock> ROSEMARY_CROP = crop("rosemary_crop", () -> ModItems.ROSEMARY.get());
    public static final DeferredBlock<FourStageCropBlock> THYME_CROP = crop("thyme_crop", () -> ModItems.THYME_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> PARSLEY_CROP = crop("parsley_crop", () -> ModItems.PARSLEY_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> OREGANO_CROP = crop("oregano_crop", () -> ModItems.OREGANO_SEEDS.get());
    public static final DeferredBlock<FourStageCropBlock> SAFFRON_CROP = crop("saffron_crop", () -> ModItems.SAFFRON_BULB.get());
    public static final DeferredBlock<FourStageCropBlock> LAVENDER_CROP = crop("lavender_crop", () -> ModItems.LAVENDER.get());
    // 키위는 홉처럼 장대를 타고 두 칸으로 자란다. 죽순과 해바라기씨는 거둔 것을 그대로 심는다.
    public static final DeferredBlock<TallCropBlock> KIWI_CROP = BLOCKS.register("kiwi_crop",
            () -> new TallCropBlock(() -> ModItems.KIWI_SEEDS.get(), Block.Properties.ofFullCopy(Blocks.WHEAT)));
    public static final DeferredBlock<FourStageCropBlock> BAMBOO_SHOOT_CROP = crop("bamboo_shoot_crop", () -> ModItems.BAMBOO_SHOOT.get());
    public static final DeferredBlock<FourStageCropBlock> SUNFLOWER_SEEDS_CROP = crop("sunflower_seeds_crop", () -> ModItems.SUNFLOWER_SEEDS.get());
    /** 머스크멜론: 바닐라 수박처럼 경작지의 줄기가 다 자라면 옆에 열매를 맺는다. 깨면 조각이 나온다. */
    public static final DeferredBlock<Block> MUSKMELON = BLOCKS.register("muskmelon",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.MELON).mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final DeferredBlock<StemBlock> MUSKMELON_STEM = BLOCKS.register("muskmelon_stem",
            () -> new StemBlock(blockKey("muskmelon"), blockKey("attached_muskmelon_stem"), itemKey("muskmelon_seeds"),
                    Block.Properties.ofFullCopy(Blocks.MELON_STEM)));
    public static final DeferredBlock<AttachedStemBlock> ATTACHED_MUSKMELON_STEM = BLOCKS.register("attached_muskmelon_stem",
            () -> new AttachedStemBlock(blockKey("muskmelon_stem"), blockKey("muskmelon"), itemKey("muskmelon_seeds"),
                    Block.Properties.ofFullCopy(Blocks.ATTACHED_MELON_STEM)));
    // 물가 작물: 연근은 한 칸 깊이의 물속, 크랜베리는 진흙이나 물이 닿은 흙에 심는다.
    public static final DeferredBlock<LotusRootCropBlock> LOTUS_ROOT_CROP = BLOCKS.register("lotus_root_crop",
            () -> new LotusRootCropBlock(() -> ModItems.LOTUS_ROOT.get(), Block.Properties.ofFullCopy(Blocks.WHEAT).sound(SoundType.WET_GRASS)));
    public static final DeferredBlock<CranberryCropBlock> CRANBERRY_CROP = BLOCKS.register("cranberry_crop",
            () -> new CranberryCropBlock(() -> ModItems.CRANBERRY.get(), Block.Properties.ofFullCopy(Blocks.WHEAT).sound(SoundType.SWEET_BERRY_BUSH)));
    /** 홉: 장대를 타고 오르는 덩굴이라 옥수수처럼 2칸으로 자란다. 맥주 재료. */
    public static final DeferredBlock<TallCropBlock> HOPS_CROP = BLOCKS.register("hops_crop",
            () -> new TallCropBlock(() -> ModItems.HOP_SEEDS.get(), Block.Properties.ofFullCopy(Blocks.WHEAT)));

    // 야생 작물. Farmer's Delight의 야생 작물과 같은 블록 클래스를 쓴다.
    // 효과는 수상한 스튜에 넣었을 때 붙는 효과다.
    public static final DeferredBlock<WildCropBlock> WILD_GARLIC = wildCrop("wild_garlic", MobEffects.REGENERATION, 8);
    public static final DeferredBlock<WildCropBlock> WILD_CHILI_PEPPER = wildCrop("wild_chili_pepper", MobEffects.FIRE_RESISTANCE, 4);
    public static final DeferredBlock<WildCropBlock> WILD_CORN = wildCrop("wild_corn", MobEffects.SATURATION, 1);
    public static final DeferredBlock<WildCropBlock> WILD_BARLEY = wildCrop("wild_barley", MobEffects.JUMP, 6);
    public static final DeferredBlock<WildCropBlock> WILD_SOYBEAN = wildCrop("wild_soybean", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_STRAWBERRY = wildCrop("wild_strawberry", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_NAPA_CABBAGE = wildCrop("wild_napa_cabbage", MobEffects.NIGHT_VISION, 5);
    public static final DeferredBlock<WildCropBlock> WILD_RADISH = wildCrop("wild_radish", MobEffects.DIG_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_GREEN_ONION = wildCrop("wild_green_onion", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> WILD_GINGER = wildCrop("wild_ginger", MobEffects.FIRE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_CUCUMBER = wildCrop("wild_cucumber", MobEffects.WATER_BREATHING, 6);
    public static final DeferredBlock<WildCropBlock> WILD_HOPS = wildCrop("wild_hops", MobEffects.DAMAGE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_TEA = wildCrop("wild_tea", MobEffects.NIGHT_VISION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_COFFEE = wildCrop("wild_coffee", MobEffects.DIG_SPEED, 8);
    public static final DeferredBlock<WildCropBlock> WILD_SWEET_POTATO = wildCrop("wild_sweet_potato", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_EGGPLANT = wildCrop("wild_eggplant", MobEffects.NIGHT_VISION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_PEANUT = wildCrop("wild_peanut", MobEffects.DIG_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_SESAME = wildCrop("wild_sesame", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_BLUEBERRY = wildCrop("wild_blueberry", MobEffects.REGENERATION, 5);
    public static final DeferredBlock<WildCropBlock> WILD_PEPPERCORN = wildCrop("wild_peppercorn", MobEffects.DAMAGE_BOOST, 5);
    public static final DeferredBlock<WildCropBlock> WILD_MUSTARD_SEED = wildCrop("wild_mustard_seed", MobEffects.FIRE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_BASIL = wildCrop("wild_basil", MobEffects.REGENERATION, 5);
    public static final DeferredBlock<WildCropBlock> WILD_MINT = wildCrop("wild_mint", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_CILANTRO = wildCrop("wild_cilantro", MobEffects.NIGHT_VISION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_SPINACH = wildCrop("wild_spinach", MobEffects.DAMAGE_BOOST, 5);
    public static final DeferredBlock<WildCropBlock> WILD_ZUCCHINI = wildCrop("wild_zucchini", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_RED_BEAN = wildCrop("wild_red_bean", MobEffects.FIRE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_PEAS = wildCrop("wild_peas", MobEffects.JUMP, 6);
    public static final DeferredBlock<WildCropBlock> WILD_LETTUCE = wildCrop("wild_lettuce", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_BELL_PEPPER = wildCrop("wild_bell_pepper", MobEffects.FIRE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_BROCCOLI = wildCrop("wild_broccoli", MobEffects.DAMAGE_BOOST, 5);
    public static final DeferredBlock<WildCropBlock> WILD_OATS = wildCrop("wild_oats", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_PINEAPPLE = wildCrop("wild_pineapple", MobEffects.DIG_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_RASPBERRY = wildCrop("wild_raspberry", MobEffects.REGENERATION, 5);
    public static final DeferredBlock<WildCropBlock> WILD_TURNIP = wildCrop("wild_turnip", MobEffects.DAMAGE_RESISTANCE, 5);
    public static final DeferredBlock<WildCropBlock> WILD_CAULIFLOWER = wildCrop("wild_cauliflower", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_ASPARAGUS = wildCrop("wild_asparagus", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_CELERY = wildCrop("wild_celery", MobEffects.WATER_BREATHING, 6);
    public static final DeferredBlock<WildCropBlock> WILD_RYE = wildCrop("wild_rye", MobEffects.DIG_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_BLACKBERRY = wildCrop("wild_blackberry", MobEffects.NIGHT_VISION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_ROSEMARY = wildCrop("wild_rosemary", MobEffects.DAMAGE_BOOST, 5);
    public static final DeferredBlock<WildCropBlock> WILD_THYME = wildCrop("wild_thyme", MobEffects.DAMAGE_RESISTANCE, 5);
    public static final DeferredBlock<WildCropBlock> WILD_PARSLEY = wildCrop("wild_parsley", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_OREGANO = wildCrop("wild_oregano", MobEffects.FIRE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_SAFFRON = wildCrop("wild_saffron", MobEffects.DIG_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_LAVENDER = wildCrop("wild_lavender", MobEffects.REGENERATION, 5);
    public static final DeferredBlock<WildCropBlock> WILD_LOTUS_ROOT = BLOCKS.register("wild_lotus_root",
            () -> new WildLotusRootBlock(MobEffects.WATER_BREATHING, 8, Block.Properties.ofFullCopy(Blocks.TALL_GRASS).sound(SoundType.WET_GRASS)));
    public static final DeferredBlock<WildCropBlock> WILD_CRANBERRY = wildCrop("wild_cranberry", MobEffects.HEALTH_BOOST, 8);
    public static final DeferredBlock<WildCropBlock> WILD_KIWI = wildCrop("wild_kiwi", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_BAMBOO_SHOOT = wildCrop("wild_bamboo_shoot", MobEffects.JUMP, 6);
    public static final DeferredBlock<WildCropBlock> WILD_SUNFLOWER_SEEDS = wildCrop("wild_sunflower_seeds", MobEffects.GLOWING, 8);

    // 사막 작물 (설계 문서 4.3): 모래에 바로 심고 물 없이 자란다. 야생 작물은 사막(알로에는 악지도)의 모래 위에 난다.
    public static final DeferredBlock<SandCropBlock> DATE_CROP = sandCrop("date_crop", () -> ModItems.DATE_PIT.get());
    public static final DeferredBlock<SandCropBlock> DRAGON_FRUIT_CROP = sandCrop("dragon_fruit_crop", () -> ModItems.DRAGON_FRUIT_SEEDS.get());
    public static final DeferredBlock<SandCropBlock> FIG_CROP = sandCrop("fig_crop", () -> ModItems.FIG_SEEDS.get());
    public static final DeferredBlock<SandCropBlock> ALOE_CROP = sandCrop("aloe_crop", () -> ModItems.ALOE.get());
    public static final DeferredBlock<WildCropBlock> WILD_DATE = sandWildCrop("wild_date", MobEffects.SATURATION, 1);
    public static final DeferredBlock<WildCropBlock> WILD_DRAGON_FRUIT = sandWildCrop("wild_dragon_fruit", MobEffects.MOVEMENT_SPEED, 6);
    public static final DeferredBlock<WildCropBlock> WILD_FIG = sandWildCrop("wild_fig", MobEffects.REGENERATION, 5);
    public static final DeferredBlock<WildCropBlock> WILD_ALOE = sandWildCrop("wild_aloe", MobEffects.FIRE_RESISTANCE, 6);

    // 과일나무: 바닐라 나무 원목·잎 사이에 열매 잎이 섞여 자란다. 묘목은 열매 잎에서 떨어진다.
    public static final DeferredBlock<FruitLeavesBlock> APPLE_LEAVES = fruitLeaves("apple_leaves");
    public static final DeferredBlock<SaplingBlock> APPLE_SAPLING = sapling("apple_sapling", ModTreeFeatures.APPLE);
    public static final DeferredBlock<FruitLeavesBlock> ORANGE_LEAVES = fruitLeaves("orange_leaves");
    public static final DeferredBlock<SaplingBlock> ORANGE_SAPLING = sapling("orange_sapling", ModTreeFeatures.ORANGE);
    // 올리브나무는 아카시아 원목·잎 사이에 열매 잎이 섞인다.
    public static final DeferredBlock<FruitLeavesBlock> OLIVE_LEAVES = fruitLeaves("olive_leaves");
    public static final DeferredBlock<SaplingBlock> OLIVE_SAPLING = sapling("olive_sapling", ModTreeFeatures.OLIVE);
    // 레몬·복숭아·배나무는 참나무 원목·잎 사이에 열매 잎이 섞인다.
    public static final DeferredBlock<FruitLeavesBlock> LEMON_LEAVES = fruitLeaves("lemon_leaves");
    public static final DeferredBlock<SaplingBlock> LEMON_SAPLING = sapling("lemon_sapling", ModTreeFeatures.LEMON);
    public static final DeferredBlock<FruitLeavesBlock> PEACH_LEAVES = fruitLeaves("peach_leaves");
    public static final DeferredBlock<SaplingBlock> PEACH_SAPLING = sapling("peach_sapling", ModTreeFeatures.PEACH);
    public static final DeferredBlock<FruitLeavesBlock> PEAR_LEAVES = fruitLeaves("pear_leaves");
    public static final DeferredBlock<SaplingBlock> PEAR_SAPLING = sapling("pear_sapling", ModTreeFeatures.PEAR);
    // 라임, 자두, 감, 석류나무도 참나무 원목·잎 사이에 열매 잎이 섞인다.
    public static final DeferredBlock<FruitLeavesBlock> LIME_LEAVES = fruitLeaves("lime_leaves");
    public static final DeferredBlock<SaplingBlock> LIME_SAPLING = sapling("lime_sapling", ModTreeFeatures.LIME);
    public static final DeferredBlock<FruitLeavesBlock> PLUM_LEAVES = fruitLeaves("plum_leaves");
    public static final DeferredBlock<SaplingBlock> PLUM_SAPLING = sapling("plum_sapling", ModTreeFeatures.PLUM);
    public static final DeferredBlock<FruitLeavesBlock> PERSIMMON_LEAVES = fruitLeaves("persimmon_leaves");
    public static final DeferredBlock<SaplingBlock> PERSIMMON_SAPLING = sapling("persimmon_sapling", ModTreeFeatures.PERSIMMON);
    public static final DeferredBlock<FruitLeavesBlock> POMEGRANATE_LEAVES = fruitLeaves("pomegranate_leaves");
    public static final DeferredBlock<SaplingBlock> POMEGRANATE_SAPLING = sapling("pomegranate_sapling", ModTreeFeatures.POMEGRANATE);
    // 망고나무와 견과류 나무(아몬드, 호두, 밤)도 같다.
    public static final DeferredBlock<FruitLeavesBlock> MANGO_LEAVES = fruitLeaves("mango_leaves");
    public static final DeferredBlock<SaplingBlock> MANGO_SAPLING = sapling("mango_sapling", ModTreeFeatures.MANGO);
    public static final DeferredBlock<FruitLeavesBlock> ALMOND_LEAVES = fruitLeaves("almond_leaves");
    public static final DeferredBlock<SaplingBlock> ALMOND_SAPLING = sapling("almond_sapling", ModTreeFeatures.ALMOND);
    public static final DeferredBlock<FruitLeavesBlock> WALNUT_LEAVES = fruitLeaves("walnut_leaves");
    public static final DeferredBlock<SaplingBlock> WALNUT_SAPLING = sapling("walnut_sapling", ModTreeFeatures.WALNUT);
    public static final DeferredBlock<FruitLeavesBlock> CHESTNUT_LEAVES = fruitLeaves("chestnut_leaves");
    public static final DeferredBlock<SaplingBlock> CHESTNUT_SAPLING = sapling("chestnut_sapling", ModTreeFeatures.CHESTNUT);
    // 열대 나무: 바나나는 정글, 코코넛은 해변의 모래에도 선다.
    public static final DeferredBlock<FruitLeavesBlock> BANANA_LEAVES = fruitLeaves("banana_leaves");
    public static final DeferredBlock<SaplingBlock> BANANA_SAPLING = sapling("banana_sapling", ModTreeFeatures.BANANA);
    public static final DeferredBlock<FruitLeavesBlock> COCONUT_LEAVES = fruitLeaves("coconut_leaves");
    public static final DeferredBlock<SaplingBlock> COCONUT_SAPLING = BLOCKS.register("coconut_sapling",
            () -> new PalmSaplingBlock(ModTreeFeatures.COCONUT, Block.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    // 매실나무: 참나무 원목·잎 사이에 열매 잎이 섞인다.
    public static final DeferredBlock<FruitLeavesBlock> GREEN_PLUM_LEAVES = fruitLeaves("green_plum_leaves");
    public static final DeferredBlock<SaplingBlock> GREEN_PLUM_SAPLING = sapling("green_plum_sapling", ModTreeFeatures.GREEN_PLUM);
    /** 계피나무: 열매가 없고, 원목 껍질을 도끼로 벗기면 계피가 나온다. 판자 세트는 없고 정글나무 판자로 켠다. */
    public static final DeferredBlock<RotatedPillarBlock> CINNAMON_LOG = BLOCKS.register("cinnamon_log",
            () -> new CinnamonLogBlock(Block.Properties.ofFullCopy(Blocks.JUNGLE_LOG), () -> ModBlocks.STRIPPED_CINNAMON_LOG.get()));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CINNAMON_LOG = BLOCKS.register("stripped_cinnamon_log",
            () -> new RotatedPillarBlock(Block.Properties.ofFullCopy(Blocks.STRIPPED_JUNGLE_LOG)));
    public static final DeferredBlock<LeavesBlock> CINNAMON_LEAVES = BLOCKS.register("cinnamon_leaves",
            () -> new LeavesBlock(Block.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES)));
    public static final DeferredBlock<SaplingBlock> CINNAMON_SAPLING = sapling("cinnamon_sapling", ModTreeFeatures.CINNAMON);
    /** 바닐라 덩굴: 원목 옆면을 타고 자란다. */
    public static final DeferredBlock<VanillaVineBlock> VANILLA_VINE = BLOCKS.register("vanilla_vine",
            () -> new VanillaVineBlock(Block.Properties.ofFullCopy(Blocks.COCOA).sound(SoundType.VINE).noCollission()));
    // 체리나무는 바닐라 벚나무 원목·분홍 잎 사이에 열매 잎이 섞인다. 소리·지도 색도 벚나무를 따른다.
    public static final DeferredBlock<FruitLeavesBlock> CHERRY_LEAVES = BLOCKS.register("cherry_leaves",
            () -> new FruitLeavesBlock(Block.Properties.ofFullCopy(Blocks.CHERRY_LEAVES), true));
    public static final DeferredBlock<SaplingBlock> CHERRY_SAPLING = BLOCKS.register("cherry_sapling",
            () -> new SaplingBlock(ModTreeFeatures.CHERRY, Block.Properties.ofFullCopy(Blocks.CHERRY_SAPLING)));
    /**
     * 엔드 과일나무 (설계 문서 7.3·8.1 "수정형 나무"): 공허사과나무·별빛사과나무. 줄기와 바탕 잎은 둘이 같은 수정나무 원목·잎이다.
     * 수정나무는 불에 타지 않는다. 별빛사과 열매 잎은 익으면 빛난다 (밝기 6).
     */
    public static final DeferredBlock<RotatedPillarBlock> CRYSTAL_LOG = BLOCKS.register("crystal_log",
            () -> new StrippableLogBlock(Block.Properties.ofFullCopy(Blocks.CRIMSON_STEM).mapColor(MapColor.COLOR_PURPLE),
                    () -> ModBlocks.STRIPPED_CRYSTAL_LOG.get()));
    /**
     * 수정나무 목재 세트: 진홍빛 나무처럼 불에 타지 않고, 소리·문 여닫기도 진홍빛 나무와 같다 (BlockSetType·WoodType CRIMSON).
     * 원목·목재는 도끼로 껍질을 벗긴다. 표지판·매다는 표지판은 수정나무 무늬(WoodType farmerselation:crystal)로 그린다.
     */
    public static final DeferredBlock<RotatedPillarBlock> CRYSTAL_WOOD = BLOCKS.register("crystal_wood",
            () -> new StrippableLogBlock(Block.Properties.ofFullCopy(Blocks.CRIMSON_HYPHAE).mapColor(MapColor.COLOR_PURPLE),
                    () -> ModBlocks.STRIPPED_CRYSTAL_WOOD.get()));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CRYSTAL_LOG = BLOCKS.register("stripped_crystal_log",
            () -> new RotatedPillarBlock(Block.Properties.ofFullCopy(Blocks.STRIPPED_CRIMSON_STEM).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CRYSTAL_WOOD = BLOCKS.register("stripped_crystal_wood",
            () -> new RotatedPillarBlock(Block.Properties.ofFullCopy(Blocks.STRIPPED_CRIMSON_HYPHAE).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<Block> CRYSTAL_PLANKS = BLOCKS.register("crystal_planks",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.CRIMSON_PLANKS).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<StairBlock> CRYSTAL_STAIRS = BLOCKS.register("crystal_stairs",
            () -> new StairBlock(CRYSTAL_PLANKS.get().defaultBlockState(), Block.Properties.ofFullCopy(Blocks.CRIMSON_STAIRS).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<SlabBlock> CRYSTAL_SLAB = BLOCKS.register("crystal_slab",
            () -> new SlabBlock(Block.Properties.ofFullCopy(Blocks.CRIMSON_SLAB).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<FenceBlock> CRYSTAL_FENCE = BLOCKS.register("crystal_fence",
            () -> new FenceBlock(Block.Properties.ofFullCopy(Blocks.CRIMSON_FENCE).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<FenceGateBlock> CRYSTAL_FENCE_GATE = BLOCKS.register("crystal_fence_gate",
            () -> new FenceGateBlock(WoodType.CRIMSON, Block.Properties.ofFullCopy(Blocks.CRIMSON_FENCE_GATE).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<DoorBlock> CRYSTAL_DOOR = BLOCKS.register("crystal_door",
            () -> new DoorBlock(BlockSetType.CRIMSON, Block.Properties.ofFullCopy(Blocks.CRIMSON_DOOR).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<TrapDoorBlock> CRYSTAL_TRAPDOOR = BLOCKS.register("crystal_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.CRIMSON, Block.Properties.ofFullCopy(Blocks.CRIMSON_TRAPDOOR).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<PressurePlateBlock> CRYSTAL_PRESSURE_PLATE = BLOCKS.register("crystal_pressure_plate",
            () -> new PressurePlateBlock(BlockSetType.CRIMSON, Block.Properties.ofFullCopy(Blocks.CRIMSON_PRESSURE_PLATE).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<ButtonBlock> CRYSTAL_BUTTON = BLOCKS.register("crystal_button",
            () -> new ButtonBlock(BlockSetType.CRIMSON, 30, Block.Properties.ofFullCopy(Blocks.CRIMSON_BUTTON)));
    /** 수정나무 표지판 무늬: 소리와 여닫기는 진홍빛 나무와 같고, 그림은 textures/entity/signs/crystal 이다. */
    public static final WoodType CRYSTAL_WOOD_TYPE = WoodType.register(new WoodType(FarmersElation.MOD_ID + ":crystal", BlockSetType.CRIMSON,
            SoundType.NETHER_WOOD, SoundType.NETHER_WOOD_HANGING_SIGN,
            net.minecraft.sounds.SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE, net.minecraft.sounds.SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN));
    public static final DeferredBlock<net.minecraft.world.level.block.StandingSignBlock> CRYSTAL_SIGN = BLOCKS.register("crystal_sign",
            () -> new net.minecraft.world.level.block.StandingSignBlock(CRYSTAL_WOOD_TYPE,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_SIGN).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<net.minecraft.world.level.block.WallSignBlock> CRYSTAL_WALL_SIGN = BLOCKS.register("crystal_wall_sign",
            () -> new net.minecraft.world.level.block.WallSignBlock(CRYSTAL_WOOD_TYPE,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_WALL_SIGN).mapColor(MapColor.COLOR_MAGENTA).dropsLike(CRYSTAL_SIGN.get())));
    public static final DeferredBlock<net.minecraft.world.level.block.CeilingHangingSignBlock> CRYSTAL_HANGING_SIGN = BLOCKS.register("crystal_hanging_sign",
            () -> new net.minecraft.world.level.block.CeilingHangingSignBlock(CRYSTAL_WOOD_TYPE,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_HANGING_SIGN).mapColor(MapColor.COLOR_MAGENTA)));
    public static final DeferredBlock<net.minecraft.world.level.block.WallHangingSignBlock> CRYSTAL_WALL_HANGING_SIGN = BLOCKS.register("crystal_wall_hanging_sign",
            () -> new net.minecraft.world.level.block.WallHangingSignBlock(CRYSTAL_WOOD_TYPE,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_WALL_HANGING_SIGN).mapColor(MapColor.COLOR_MAGENTA).dropsLike(CRYSTAL_HANGING_SIGN.get())));
    public static final DeferredBlock<LeavesBlock> CRYSTAL_LEAVES = BLOCKS.register("crystal_leaves",
            () -> new LeavesBlock(Block.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<FruitLeavesBlock> VOID_APPLE_LEAVES = BLOCKS.register("void_apple_leaves",
            () -> new EndFruitLeavesBlock(Block.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<SaplingBlock> VOID_APPLE_SAPLING = BLOCKS.register("void_apple_sapling",
            () -> new EndSaplingBlock(ModTreeFeatures.VOID_APPLE, Block.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<FruitLeavesBlock> STARLIGHT_APPLE_LEAVES = BLOCKS.register("starlight_apple_leaves",
            () -> new EndFruitLeavesBlock(Block.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .lightLevel(state -> state.getValue(FruitLeavesBlock.AGE) == FruitLeavesBlock.MAX_AGE ? 6 : 0)));
    public static final DeferredBlock<SaplingBlock> STARLIGHT_APPLE_SAPLING = BLOCKS.register("starlight_apple_sapling",
            () -> new EndSaplingBlock(ModTreeFeatures.STARLIGHT_APPLE,
                    Block.Properties.ofFullCopy(Blocks.OAK_SAPLING).mapColor(MapColor.COLOR_LIGHT_BLUE)));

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
    public static final DeferredBlock<DryingRackBlock> DRYING_RACK = BLOCKS.register("drying_rack",
            () -> new DryingRackBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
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
    /** 발효통: 쇠테 두른 나무 통. 통나무 통처럼 도끼로 캔다. */
    public static final DeferredBlock<FermentationVatBlock> FERMENTATION_VAT = BLOCKS.register("fermentation_vat",
            () -> new FermentationVatBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));
    /** 오크 숙성통: 받침대에 눕힌 쇠테 오크 통. 도끼로 캔다. */
    public static final DeferredBlock<AgingBarrelBlock> OAK_AGING_BARREL = agingBarrel("oak_aging_barrel",
            BarrelWood.OAK, MapColor.WOOD);
    /** 자작나무 숙성통: 가벼운 풍미, 1.5배 빨리 익는다. 도끼로 캔다. */
    public static final DeferredBlock<AgingBarrelBlock> BIRCH_AGING_BARREL = agingBarrel("birch_aging_barrel",
            BarrelWood.BIRCH, MapColor.SAND);
    /** 짙은 참나무 숙성통: 진한 풍미, 0.75배로 느리게 익는다. 도끼로 캔다. */
    public static final DeferredBlock<AgingBarrelBlock> DARK_OAK_AGING_BARREL = agingBarrel("dark_oak_aging_barrel",
            BarrelWood.DARK_OAK, MapColor.COLOR_BROWN);
    /** 진홍빛 숙성통: 네더 특산 와인. 네더에서 2배로 익는다. 네더 나무라 타지 않는다. 도끼로 캔다. */
    public static final DeferredBlock<AgingBarrelBlock> CRIMSON_AGING_BARREL = agingBarrel("crimson_aging_barrel",
            BarrelWood.CRIMSON, MapColor.CRIMSON_STEM, SoundType.NETHER_WOOD);
    /** 뒤틀린 숙성통: 특수 숙성. 엔드에서 2배로 익는다. 네더 나무라 타지 않는다. 도끼로 캔다. */
    public static final DeferredBlock<AgingBarrelBlock> WARPED_AGING_BARREL = agingBarrel("warped_aging_barrel",
            BarrelWood.WARPED, MapColor.WARPED_STEM, SoundType.NETHER_WOOD);
    /** 수정나무 숙성통: 엔드 특산 와인. 평소 1.25배, 엔드에서 2.5배로 익는다. 수정나무라 타지 않는다. 도끼로 캔다. */
    public static final DeferredBlock<AgingBarrelBlock> CRYSTAL_AGING_BARREL = agingBarrel("crystal_aging_barrel",
            BarrelWood.CRYSTAL, MapColor.COLOR_MAGENTA, SoundType.NETHER_WOOD);
    /** 병입기: 나무 받침판 위 레버식 코르크 압입기. 도끼로 캔다. */
    public static final DeferredBlock<BottlingStationBlock> BOTTLING_STATION = BLOCKS.register("bottling_station",
            () -> new BottlingStationBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));
    /** 효모 배양통: 유약 바른 옹기 단지. 곡괭이로 캔다. */
    public static final DeferredBlock<YeastCultivatorBlock> YEAST_CULTIVATOR = BLOCKS.register("yeast_cultivator",
            () -> new YeastCultivatorBlock(Block.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(1.25F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()));
    /** 와인잔: 굽 달린 유리잔. 맨손으로 바로 깨지지 않고 담긴 그대로 떨어진다. */
    public static final DeferredBlock<WineGlassBlock> WINE_GLASS = BLOCKS.register("wine_glass",
            () -> new WineGlassBlock(Block.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(0.3F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    /** 맥주잔: 손잡이 달린 유리잔. 술을 따라 술판이나 탁자에 놓는다. */
    public static final DeferredBlock<me.moonscenty.farmerselation.block.BeerMugBlock> BEER_MUG = BLOCKS.register("beer_mug",
            () -> new me.moonscenty.farmerselation.block.BeerMugBlock(Block.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(0.3F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    /** 포도 바구니: 버들가지 수확 바구니. 담긴 포도째 들고 다닌다. 도끼로 캔다. */
    public static final DeferredBlock<GrapeBasketBlock> GRAPE_BASKET = BLOCKS.register("grape_basket",
            () -> new GrapeBasketBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(0.8F)
                    .sound(SoundType.SCAFFOLDING)
                    .ignitedByLava()
                    .noOcclusion()));
    /** 농산물 바구니: 손잡이 바구니. 수확물 아홉 묶음을 담긴 채로 들고 다닌다. 도끼로 캔다. */
    public static final DeferredBlock<me.moonscenty.farmerselation.block.ProduceBasketBlock> PRODUCE_BASKET = BLOCKS.register("produce_basket",
            () -> new me.moonscenty.farmerselation.block.ProduceBasketBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(0.8F)
                    .sound(SoundType.SCAFFOLDING)
                    .ignitedByLava()
                    .noOcclusion()));
    /** 와인 냉각통: 은빛 얼음 양동이. 곡괭이로 캔다. */
    public static final DeferredBlock<WineCoolerBlock> WINE_COOLER = BLOCKS.register("wine_cooler",
            () -> new WineCoolerBlock(Block.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** 와인 보관대: 3x3 칸 오크 선반. 도끼로 캔다. */
    public static final DeferredBlock<WineRackBlock> WINE_RACK = BLOCKS.register("wine_rack",
            () -> new WineRackBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()));
    /** 서빙 접시: 음식 한 가지를 네 개까지 차려 놓고 그 자리에서 먹는다 ({@link me.moonscenty.farmerselation.block.ServingPlateBlock}). */
    public static final DeferredBlock<me.moonscenty.farmerselation.block.ServingPlateBlock> SERVING_PLATE = BLOCKS.register("serving_plate",
            () -> new me.moonscenty.farmerselation.block.ServingPlateBlock(Block.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(0.3F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()));
    /** 조미료 선반: 벽에 붙이는 얇은 두 줄 선반. 여섯 칸에 조미료를 한 묶음씩 둔다 ({@link SeasoningShelfBlock}). */
    public static final DeferredBlock<SeasoningShelfBlock> SEASONING_SHELF = BLOCKS.register("seasoning_shelf",
            () -> new SeasoningShelfBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()));
    public static final DeferredBlock<GrapeTrellisBlock> GRAPE_TRELLIS = BLOCKS.register("grape_trellis",
            () -> new GrapeTrellisBlock(Block.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()));

    /** 철제 지지대: 포도 지지대와 이어지고, 타지 않으며 포도가 위로 길이 제한 없이 오른다 ({@link GrapeVineBlock#IRON}). */
    public static final DeferredBlock<GrapeTrellisBlock> IRON_TRELLIS = BLOCKS.register("iron_trellis",
            () -> new GrapeTrellisBlock(Block.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.5F, GrapeVineBlock.IRON_EXPLOSION_RESISTANCE)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** 야생 포도 덤불: 품종마다 하나. FD 야생 작물처럼 가위로 캐면 덤불 그대로, 아니면 그 품종 포도가 떨어진다. */
    public static final DeferredBlock<WildCropBlock> RED_GRAPE_BUSH = wildCrop("red_grape_bush", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> WHITE_GRAPE_BUSH = wildCrop("white_grape_bush", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> BLACK_GRAPE_BUSH = wildCrop("black_grape_bush", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> PINK_GRAPE_BUSH = wildCrop("pink_grape_bush", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> MUSCAT_GRAPE_BUSH = wildCrop("muscat_grape_bush", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> GOLDEN_GRAPE_BUSH = wildCrop("golden_grape_bush", MobEffects.ABSORPTION, 8);
    public static final DeferredBlock<WildCropBlock> FROST_GRAPE_BUSH = wildCrop("frost_grape_bush", MobEffects.REGENERATION, 4);
    public static final DeferredBlock<WildCropBlock> WILD_GRAPE_BUSH = wildCrop("wild_grape_bush", MobEffects.REGENERATION, 4);
    /** 진홍포도 덤불: 진홍빛 숲의 나일리움 위에 난다 (설계 문서 5.1). 수상한 스튜는 화염 저항. */
    public static final DeferredBlock<WildCropBlock> CRIMSON_GRAPE_BUSH = BLOCKS.register("crimson_grape_bush",
            () -> new DimensionWildCropBlock(BlockTags.NYLIUM, MobEffects.FIRE_RESISTANCE, 4,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS)));
    /** 영혼포도 덤불: 영혼 모래 골짜기의 영혼 모래·흙 위에 난다 (설계 문서 5.1). 수상한 스튜는 투명화. */
    public static final DeferredBlock<WildCropBlock> SOUL_GRAPE_BUSH = BLOCKS.register("soul_grape_bush",
            () -> new DimensionWildCropBlock(BlockTags.SOUL_FIRE_BASE_BLOCKS, MobEffects.INVISIBILITY, 4,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS)));
    /** 공허포도 덤불: 엔드 바깥 섬의 엔드 돌 위에 난다 (설계 문서 5.1). 수상한 스튜는 느린 낙하. */
    public static final DeferredBlock<WildCropBlock> VOID_GRAPE_BUSH = BLOCKS.register("void_grape_bush",
            () -> new DimensionWildCropBlock(GrapeVineBlock.END_SOIL, MobEffects.SLOW_FALLING, 4,
                    Block.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.SAND)));
    /** 별빛포도 덤불: 엔드 고지의 엔드 돌 위에 난다 (설계 문서 5.1). 수상한 스튜는 야간 투시. */
    public static final DeferredBlock<WildCropBlock> STARLIGHT_GRAPE_BUSH = BLOCKS.register("starlight_grape_bush",
            () -> new DimensionWildCropBlock(GrapeVineBlock.END_SOIL, MobEffects.NIGHT_VISION, 4,
                    Block.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_BLUE)));

    /** 포도 덩굴: 품종마다 하나. 지지대에 포도를 심으면 생긴다 (아이템 없음). */
    public static final List<DeferredBlock<GrapeVineBlock>> GRAPE_VINES = new ArrayList<>();
    public static final DeferredBlock<GrapeVineBlock> RED_GRAPE_VINE = grapeVine("red_grape_vine", () -> ModItems.RED_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> WHITE_GRAPE_VINE = grapeVine("white_grape_vine", () -> ModItems.WHITE_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> BLACK_GRAPE_VINE = grapeVine("black_grape_vine", () -> ModItems.BLACK_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> PINK_GRAPE_VINE = grapeVine("pink_grape_vine", () -> ModItems.PINK_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> MUSCAT_GRAPE_VINE = grapeVine("muscat_grape_vine", () -> ModItems.MUSCAT_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> GOLDEN_GRAPE_VINE = grapeVine("golden_grape_vine", () -> ModItems.GOLDEN_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> FROST_GRAPE_VINE = grapeVine("frost_grape_vine", () -> ModItems.FROST_GRAPE.get());
    public static final DeferredBlock<GrapeVineBlock> WILD_GRAPE_VINE = grapeVine("wild_grape_vine", () -> ModItems.WILD_GRAPE.get());
    /** 차원 품종(네더·엔드): 자기 땅 위 지지대에 심고 어두워도 자란다. 진홍빛 자루처럼 불에 타지 않는다. */
    public static final DeferredBlock<GrapeVineBlock> CRIMSON_GRAPE_VINE = dimensionGrapeVine("crimson_grape_vine",
            () -> ModItems.CRIMSON_GRAPE.get(), BlockTags.NYLIUM, MapColor.CRIMSON_NYLIUM);
    public static final DeferredBlock<GrapeVineBlock> SOUL_GRAPE_VINE = dimensionGrapeVine("soul_grape_vine",
            () -> ModItems.SOUL_GRAPE.get(), BlockTags.SOUL_FIRE_BASE_BLOCKS, MapColor.COLOR_CYAN);
    public static final DeferredBlock<GrapeVineBlock> VOID_GRAPE_VINE = dimensionGrapeVine("void_grape_vine",
            () -> ModItems.VOID_GRAPE.get(), GrapeVineBlock.END_SOIL, MapColor.COLOR_PURPLE);
    public static final DeferredBlock<GrapeVineBlock> STARLIGHT_GRAPE_VINE = dimensionGrapeVine("starlight_grape_vine",
            () -> ModItems.STARLIGHT_GRAPE.get(), GrapeVineBlock.END_SOIL, MapColor.COLOR_BLUE);

    /** 화산 토양: 현무암을 괭이로 간 네더 경작지. 현무암처럼 곡괭이로 캐고, 부수면 현무암이 나온다. */
    public static final DeferredBlock<VolcanicSoilBlock> VOLCANIC_SOIL = BLOCKS.register("volcanic_soil",
            () -> new VolcanicSoilBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(1.25F, 4.2F)
                    .sound(SoundType.BASALT)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)
                    .lightLevel(state -> VolcanicSoilBlock.isHeated(state) ? VolcanicSoilBlock.HEATED_LIGHT : 0)));
    /** 비옥한 현무암: 현무암 위에서 재 퇴비가 다 삭은 것. 괭이로 갈면 비옥한 화산 토양이 된다. */
    public static final DeferredBlock<Block> RICH_BASALT = BLOCKS.register("rich_basalt",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.BASALT).mapColor(MapColor.TERRACOTTA_BLACK)));
    /** 비옥한 화산 토양: 비옥한 현무암을 괭이로 간 화산 토양. 위의 네더 작물이 1.5배 빨리 자란다. */
    public static final DeferredBlock<RichVolcanicSoilBlock> RICH_VOLCANIC_SOIL = BLOCKS.register("rich_volcanic_soil",
            () -> new RichVolcanicSoilBlock(Block.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BLACK)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(1.25F, 4.2F)
                    .sound(SoundType.BASALT)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)
                    .lightLevel(state -> VolcanicSoilBlock.isHeated(state) ? VolcanicSoilBlock.HEATED_LIGHT : 0)));
    /** 진홍빛·뒤틀린 경작지: 나일리움을 괭이로 간 네더 숲 경작지. 나일리움처럼 곡괭이로 캐고, 부수면 네더랙이 나온다. */
    public static final DeferredBlock<NyliumFarmlandBlock> CRIMSON_FARMLAND = BLOCKS.register("crimson_farmland",
            () -> new NyliumFarmlandBlock.Crimson(Block.Properties.ofFullCopy(Blocks.CRIMSON_NYLIUM)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)));
    public static final DeferredBlock<NyliumFarmlandBlock> WARPED_FARMLAND = BLOCKS.register("warped_farmland",
            () -> new NyliumFarmlandBlock.Warped(Block.Properties.ofFullCopy(Blocks.WARPED_NYLIUM)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)));
    /** 비옥한 영혼 흙: 영혼 흙 위에서 재 퇴비가 다 삭은 것. 영혼 계열 작물을 그대로 심는다. 영혼 흙처럼 삽으로 캔다. */
    public static final DeferredBlock<RichSoulSoilBlock> RICH_SOUL_SOIL = BLOCKS.register("rich_soul_soil",
            () -> new RichSoulSoilBlock(Block.Properties.ofFullCopy(Blocks.SOUL_SOIL).randomTicks()));
    /** 재 퇴비: 놓아 두면 삭아서 아래 땅에 맞는 비옥한 땅이 된다 ({@link AshCompostBlock}). */
    public static final DeferredBlock<AshCompostBlock> ASH_COMPOST = BLOCKS.register("ash_compost",
            () -> new AshCompostBlock(Block.Properties.ofFullCopy(Blocks.SOUL_SOIL)
                    .mapColor(MapColor.COLOR_GRAY)
                    .randomTicks()));
    /** 엔드 토양: 엔드 돌을 괭이로 간 엔드 경작지. 엔드 돌처럼 곡괭이로 캐고, 부수면 엔드 돌이 나온다. */
    public static final DeferredBlock<EndSoilBlock> END_SOIL = BLOCKS.register("end_soil",
            () -> new EndSoilBlock(Block.Properties.ofFullCopy(Blocks.END_STONE)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)
                    .lightLevel(state -> EndSoilBlock.isEnergized(state) ? EndSoilBlock.ENERGIZED_LIGHT : 0)));
    /** 비옥한 엔드 돌: 엔드 돌 위에서 코러스 퇴비가 다 삭은 것. 괭이로 갈면 비옥한 엔드 토양이 된다. */
    public static final DeferredBlock<Block> RICH_END_STONE = BLOCKS.register("rich_end_stone",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.END_STONE).mapColor(MapColor.TERRACOTTA_PURPLE)));
    /** 비옥한 엔드 토양: 비옥한 엔드 돌을 괭이로 간 엔드 토양. 위의 엔드 작물이 1.5배 빨리 자란다. */
    public static final DeferredBlock<RichEndSoilBlock> RICH_END_SOIL = BLOCKS.register("rich_end_soil",
            () -> new RichEndSoilBlock(Block.Properties.ofFullCopy(Blocks.END_STONE)
                    .mapColor(MapColor.TERRACOTTA_PURPLE)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)
                    .lightLevel(state -> EndSoilBlock.isEnergized(state) ? EndSoilBlock.ENERGIZED_LIGHT : 0)));
    /** 공허 경작지: 엔드 토양을 엔더 진주로 누른 땅. 흑요석 곁에서 공허 기운이 찬다. 부수면 엔드 돌. */
    public static final DeferredBlock<EndFarmlandBlock> VOID_FARMLAND = BLOCKS.register("void_farmland",
            () -> new EndFarmlandBlock.Void(Block.Properties.ofFullCopy(Blocks.END_STONE)
                    .mapColor(MapColor.COLOR_BLACK)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)));
    /** 별빛 경작지: 엔드 토양을 발광석 가루로 누른 땅. 별빛 등불 곁에서 별빛이 차고, 가득 차면 희미하게 빛난다. 부수면 엔드 돌. */
    public static final DeferredBlock<EndFarmlandBlock> STARLIGHT_FARMLAND = BLOCKS.register("starlight_farmland",
            () -> new EndFarmlandBlock.Starlight(Block.Properties.ofFullCopy(Blocks.END_STONE)
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .randomTicks()
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)
                    .lightLevel(state -> state.getValue(EndFarmlandBlock.Starlight.STARLIGHT) == TilledSoilBlock.MAX_CHARGE
                            ? EndSoilBlock.ENERGIZED_LIGHT : 0)));
    /** 코러스 퇴비: 놓아 두면 삭아서, 엔드 돌 위면 비옥한 엔드 돌이 된다 ({@link ChorusCompostBlock}). */
    public static final DeferredBlock<ChorusCompostBlock> CHORUS_COMPOST = BLOCKS.register("chorus_compost",
            () -> new ChorusCompostBlock(Block.Properties.ofFullCopy(Blocks.SOUL_SOIL)
                    .mapColor(MapColor.COLOR_PURPLE)
                    .randomTicks()));
    /** 엔더 벌통: 엔드에만 놓고, 5분마다 별빛 꿀 한 병 분량이 찬다 ({@link EnderHiveBlock}). 수정나무 원목으로 짠다. */
    public static final DeferredBlock<EnderHiveBlock> ENDER_HIVE = BLOCKS.register("ender_hive",
            () -> new EnderHiveBlock(Block.Properties.ofFullCopy(Blocks.BEEHIVE).mapColor(MapColor.COLOR_PURPLE)));
    /** 별빛 등불: 바닐라 등불 모양. 엔드 토양에 에너지를, 별빛 경작지에 별빛을 준다. */
    public static final DeferredBlock<LanternBlock> STARLIGHT_LANTERN = BLOCKS.register("starlight_lantern",
            () -> new LanternBlock(Block.Properties.ofFullCopy(Blocks.LANTERN).mapColor(MapColor.COLOR_LIGHT_BLUE)));
    /** 엔드 에너지 결정: 코러스 열매로 충전해 주변 엔드 토양에 에너지를 준다. 엔드 돌 벽돌 받침에 수정 소리. */
    public static final DeferredBlock<EndEnergyCrystalBlock> END_ENERGY_CRYSTAL = BLOCKS.register("end_energy_crystal",
            () -> new EndEnergyCrystalBlock(Block.Properties.ofFullCopy(Blocks.END_STONE_BRICKS)
                    .mapColor(MapColor.COLOR_PURPLE)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .lightLevel(state -> EndEnergyCrystalBlock.isCharged(state) ? EndEnergyCrystalBlock.CHARGED_LIGHT : 0)));
    /** 용암 관개로: 용암을 담아 두고 열만 주변 화산 토양에 전한다. 윤나는 흑암 벽돌로 만든다. */
    public static final DeferredBlock<LavaIrrigationChannelBlock> LAVA_IRRIGATION_CHANNEL = BLOCKS.register(
            "lava_irrigation_channel",
            () -> new LavaIrrigationChannelBlock(Block.Properties.ofFullCopy(Blocks.POLISHED_BLACKSTONE_BRICKS)
                    .lightLevel(state -> LavaIrrigationChannelBlock.isFilled(state) ? LavaIrrigationChannelBlock.FILLED_LIGHT : 0)));
    /** 화염고추 작물: 달궈진 화산 토양에서만 자라는 네더 작물. 씨앗으로 심는다 (블록 아이템 없음). */
    public static final DeferredBlock<FlamePepperCropBlock> FLAME_PEPPER_CROP = BLOCKS.register("flame_pepper_crop",
            () -> new FlamePepperCropBlock(() -> ModItems.FLAME_PEPPER_SEEDS.get(),
                    Block.Properties.ofFullCopy(Blocks.WHEAT).mapColor(MapColor.NETHER)));
    /** 야생 화염고추: 네더 황무지의 네더랙 위에 난다 (설계 문서 6.3). 수상한 스튜는 화염 저항. */
    public static final DeferredBlock<WildCropBlock> WILD_FLAME_PEPPER = BLOCKS.register("wild_flame_pepper",
            () -> new DimensionWildCropBlock(FlamePepperCropBlock.WILD_SOIL, MobEffects.FIRE_RESISTANCE, 8,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_ORANGE)));
    /**
     * 화산 토양 작물 2차 묶음 (설계 문서 6.3): 화염고추처럼 달궈진 화산 토양에서만 자란다. 규칙은 {@link SoilBoundCropBlock}.
     * 마그마 토마토·재밀은 씨앗으로, 잿빛 감자·황금뿌리는 수확물을 그대로 심는다.
     */
    public static final DeferredBlock<SoilBoundCropBlock> MAGMA_TOMATO_CROP = volcanicCrop("magma_tomato_crop",
            () -> ModItems.MAGMA_TOMATO_SEEDS.get(), Blocks.WHEAT);
    public static final DeferredBlock<SoilBoundCropBlock> ASH_POTATO_CROP = volcanicCrop("ash_potato_crop",
            () -> ModItems.ASH_POTATO.get(), Blocks.POTATOES);
    public static final DeferredBlock<SoilBoundCropBlock> ASH_WHEAT_CROP = volcanicCrop("ash_wheat_crop",
            () -> ModItems.ASH_WHEAT_SEEDS.get(), Blocks.WHEAT);
    public static final DeferredBlock<SoilBoundCropBlock> GOLDEN_ROOT_CROP = volcanicCrop("golden_root_crop",
            () -> ModItems.GOLDEN_ROOT.get(), Blocks.CARROTS);
    /**
     * 화산 토양 작물 3차 묶음 (설계 문서 6.3). 불꽃옥수수는 옥수수처럼 2칸으로 자란다 ({@link SoilBoundTallCropBlock}).
     * 지옥대추는 열매 덤불, 잿빛 버섯은 버섯 군락이고, 둘 다 수확물을 그대로 심는다.
     */
    public static final DeferredBlock<SoilBoundTallCropBlock> BLAZE_CORN_CROP = BLOCKS.register("blaze_corn_crop",
            () -> new SoilBoundTallCropBlock(() -> ModItems.BLAZE_CORN_KERNELS.get(), VolcanicSoilBlock.SOILS,
                    Greenhouse.Climate.NETHER, Block.Properties.ofFullCopy(Blocks.WHEAT).mapColor(MapColor.NETHER)));
    public static final DeferredBlock<SoilBoundCropBlock> INFERNAL_DATE_CROP = BLOCKS.register("infernal_date_crop",
            () -> new SoilBoundCropBlock(() -> ModItems.INFERNAL_DATE.get(), VolcanicSoilBlock.SOILS, Greenhouse.Climate.NETHER,
                    Block.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).mapColor(MapColor.NETHER).noCollission()));
    public static final DeferredBlock<SoilBoundCropBlock> ASH_MUSHROOM_CROP = volcanicCrop("ash_mushroom_crop",
            () -> ModItems.ASH_MUSHROOM.get(), Blocks.CARROTS);
    /**
     * 네더 대형 작물 (설계 문서 6.3): 바닐라 호박·수박처럼 줄기가 다 자라면 옆에 열매 블록을 맺는다 ({@link DimensionStemBlock}).
     * 지옥호박은 칼로 썰어 조각, 용암멜론은 깨면 조각이 나온다. 용암멜론은 은은하게 빛난다.
     */
    public static final DeferredBlock<Block> INFERNAL_PUMPKIN = BLOCKS.register("infernal_pumpkin",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.PUMPKIN).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<Block> LAVA_MELON = BLOCKS.register("lava_melon",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.MELON).mapColor(MapColor.COLOR_ORANGE).lightLevel(state -> 6)));
    public static final DeferredBlock<DimensionStemBlock> INFERNAL_PUMPKIN_STEM = BLOCKS.register("infernal_pumpkin_stem",
            () -> new DimensionStemBlock(blockKey("infernal_pumpkin"), blockKey("attached_infernal_pumpkin_stem"),
                    itemKey("infernal_pumpkin_seeds"), VolcanicSoilBlock.SOILS, Greenhouse.Climate.NETHER,
                    Block.Properties.ofFullCopy(Blocks.PUMPKIN_STEM).mapColor(MapColor.NETHER)));
    public static final DeferredBlock<DimensionAttachedStemBlock> ATTACHED_INFERNAL_PUMPKIN_STEM = BLOCKS.register(
            "attached_infernal_pumpkin_stem",
            () -> new DimensionAttachedStemBlock(blockKey("infernal_pumpkin_stem"), blockKey("infernal_pumpkin"),
                    itemKey("infernal_pumpkin_seeds"), VolcanicSoilBlock.SOILS,
                    Block.Properties.ofFullCopy(Blocks.ATTACHED_PUMPKIN_STEM).mapColor(MapColor.NETHER)));
    public static final DeferredBlock<DimensionStemBlock> LAVA_MELON_STEM = BLOCKS.register("lava_melon_stem",
            () -> new DimensionStemBlock(blockKey("lava_melon"), blockKey("attached_lava_melon_stem"),
                    itemKey("lava_melon_seeds"), VolcanicSoilBlock.SOILS, Greenhouse.Climate.NETHER,
                    Block.Properties.ofFullCopy(Blocks.MELON_STEM).mapColor(MapColor.NETHER)));
    public static final DeferredBlock<DimensionAttachedStemBlock> ATTACHED_LAVA_MELON_STEM = BLOCKS.register(
            "attached_lava_melon_stem",
            () -> new DimensionAttachedStemBlock(blockKey("lava_melon_stem"), blockKey("lava_melon"),
                    itemKey("lava_melon_seeds"), VolcanicSoilBlock.SOILS,
                    Block.Properties.ofFullCopy(Blocks.ATTACHED_MELON_STEM).mapColor(MapColor.NETHER)));
    /** 야생 불꽃옥수수·지옥대추: 네더 황무지, 야생 잿빛 버섯: 현무암 삼각주. 수상한 스튜는 화염 저항·재생·실명. */
    public static final DeferredBlock<WildCropBlock> WILD_BLAZE_CORN = BLOCKS.register("wild_blaze_corn",
            () -> new DimensionWildCropBlock(NetherWildSoils.WASTES, MobEffects.FIRE_RESISTANCE, 6,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_YELLOW)));
    public static final DeferredBlock<WildCropBlock> WILD_INFERNAL_DATE = BLOCKS.register("wild_infernal_date",
            () -> new DimensionWildCropBlock(NetherWildSoils.WASTES, MobEffects.REGENERATION, 5,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_BROWN)));
    public static final DeferredBlock<WildCropBlock> WILD_ASH_MUSHROOM = BLOCKS.register("wild_ash_mushroom",
            () -> new DimensionWildCropBlock(NetherWildSoils.BASALT_DELTAS, MobEffects.BLINDNESS, 6,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_GRAY)));
    /**
     * 네더 숲 작물 (설계 문서 6.3): 진홍빛·뒤틀린 경작지에서 포자가 남았을 때만 자란다. 규칙은 {@link SoilBoundCropBlock}.
     * 핏빛 양파는 수확물을 그대로 심고, 나머지는 씨앗으로 심는다. 진홍사과는 열매 맺는 덤불이다.
     */
    public static final DeferredBlock<SoilBoundCropBlock> CRIMSON_APPLE_CROP = netherForestCrop("crimson_apple_crop",
            () -> ModItems.CRIMSON_APPLE_SEEDS.get(), NyliumFarmlandBlock.Crimson.SOILS, Blocks.SWEET_BERRY_BUSH);
    public static final DeferredBlock<SoilBoundCropBlock> BLOOD_ONION_CROP = netherForestCrop("blood_onion_crop",
            () -> ModItems.BLOOD_ONION.get(), NyliumFarmlandBlock.Crimson.SOILS, Blocks.CARROTS);
    public static final DeferredBlock<SoilBoundCropBlock> WARPED_CUCUMBER_CROP = netherForestCrop("warped_cucumber_crop",
            () -> ModItems.WARPED_CUCUMBER_SEEDS.get(), NyliumFarmlandBlock.Warped.SOILS, Blocks.WHEAT);
    public static final DeferredBlock<SoilBoundCropBlock> WARPED_CABBAGE_CROP = netherForestCrop("warped_cabbage_crop",
            () -> ModItems.WARPED_CABBAGE_SEEDS.get(), NyliumFarmlandBlock.Warped.SOILS, Blocks.WHEAT);
    public static final DeferredBlock<SoilBoundCropBlock> BLUE_FLAME_PEPPER_CROP = netherForestCrop("blue_flame_pepper_crop",
            () -> ModItems.BLUE_FLAME_PEPPER_SEEDS.get(), NyliumFarmlandBlock.Warped.SOILS, Blocks.WHEAT);
    /** 영혼 작물: 비옥한 영혼 흙에 심는다. 영혼베리와 유령버섯은 자랄수록 희미하게 빛난다 (다 자라면 7, 5). */
    public static final DeferredBlock<SoilBoundCropBlock> SOUL_CARROT_CROP = soulCrop("soul_carrot_crop",
            () -> ModItems.SOUL_CARROT.get(), Blocks.CARROTS, 0);
    public static final DeferredBlock<SoilBoundCropBlock> SOUL_BERRY_CROP = soulCrop("soul_berry_crop",
            () -> ModItems.SOUL_BERRY.get(), Blocks.SWEET_BERRY_BUSH, 7);
    public static final DeferredBlock<SoilBoundCropBlock> GHOST_MUSHROOM_CROP = soulCrop("ghost_mushroom_crop",
            () -> ModItems.GHOST_MUSHROOM.get(), Blocks.CARROTS, 5);
    /** 야생 영혼 작물: 영혼 모래 골짜기의 영혼 모래·영혼 흙 위. 수상한 스튜는 야간 투시·발광·투명. */
    public static final DeferredBlock<WildCropBlock> WILD_SOUL_CARROT = BLOCKS.register("wild_soul_carrot",
            () -> new DimensionWildCropBlock(NetherWildSoils.SOUL_SAND_VALLEY, MobEffects.NIGHT_VISION, 8,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.COLOR_BROWN)));
    public static final DeferredBlock<WildCropBlock> WILD_SOUL_BERRY = BLOCKS.register("wild_soul_berry",
            () -> new DimensionWildCropBlock(NetherWildSoils.SOUL_SAND_VALLEY, MobEffects.GLOWING, 8,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.COLOR_CYAN).lightLevel(state -> 5)));
    public static final DeferredBlock<WildCropBlock> WILD_GHOST_MUSHROOM = BLOCKS.register("wild_ghost_mushroom",
            () -> new DimensionWildCropBlock(NetherWildSoils.SOUL_SAND_VALLEY, MobEffects.INVISIBILITY, 6,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.COLOR_LIGHT_BLUE).lightLevel(state -> 4)));
    /** 야생 진홍사과·핏빛 양파: 진홍빛 숲의 나일리움 위. 수상한 스튜는 재생·힘. */
    public static final DeferredBlock<WildCropBlock> WILD_CRIMSON_APPLE = BLOCKS.register("wild_crimson_apple",
            () -> new DimensionWildCropBlock(NetherWildSoils.CRIMSON_FOREST, MobEffects.REGENERATION, 6,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.CRIMSON_NYLIUM)));
    public static final DeferredBlock<WildCropBlock> WILD_BLOOD_ONION = BLOCKS.register("wild_blood_onion",
            () -> new DimensionWildCropBlock(NetherWildSoils.CRIMSON_FOREST, MobEffects.DAMAGE_BOOST, 6,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.CRIMSON_NYLIUM)));
    /** 야생 뒤틀린 오이·양배추·청염고추: 뒤틀린 숲의 나일리움 위. 수상한 스튜는 수중 호흡·저항·신속. */
    public static final DeferredBlock<WildCropBlock> WILD_WARPED_CUCUMBER = BLOCKS.register("wild_warped_cucumber",
            () -> new DimensionWildCropBlock(NetherWildSoils.WARPED_FOREST, MobEffects.WATER_BREATHING, 6,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.WARPED_NYLIUM)));
    public static final DeferredBlock<WildCropBlock> WILD_WARPED_CABBAGE = BLOCKS.register("wild_warped_cabbage",
            () -> new DimensionWildCropBlock(NetherWildSoils.WARPED_FOREST, MobEffects.DAMAGE_RESISTANCE, 6,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.WARPED_NYLIUM)));
    public static final DeferredBlock<WildCropBlock> WILD_BLUE_FLAME_PEPPER = BLOCKS.register("wild_blue_flame_pepper",
            () -> new DimensionWildCropBlock(NetherWildSoils.WARPED_FOREST, MobEffects.MOVEMENT_SPEED, 8,
                    Block.Properties.ofFullCopy(Blocks.WARPED_ROOTS).mapColor(MapColor.COLOR_LIGHT_BLUE)));
    /** 야생 마그마 토마토·잿빛 감자: 현무암 삼각주의 현무암·흑암 위. 수상한 스튜는 화염 저항·저항. */
    public static final DeferredBlock<WildCropBlock> WILD_MAGMA_TOMATO = BLOCKS.register("wild_magma_tomato",
            () -> new DimensionWildCropBlock(NetherWildSoils.BASALT_DELTAS, MobEffects.FIRE_RESISTANCE, 6,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_RED)));
    public static final DeferredBlock<WildCropBlock> WILD_ASH_POTATO = BLOCKS.register("wild_ash_potato",
            () -> new DimensionWildCropBlock(NetherWildSoils.BASALT_DELTAS, MobEffects.DAMAGE_RESISTANCE, 6,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_GRAY)));
    /** 야생 재밀·황금뿌리: 네더 황무지의 네더랙 위. 수상한 스튜는 포화·재생. */
    public static final DeferredBlock<WildCropBlock> WILD_ASH_WHEAT = BLOCKS.register("wild_ash_wheat",
            () -> new DimensionWildCropBlock(NetherWildSoils.WASTES, MobEffects.SATURATION, 7,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<WildCropBlock> WILD_GOLDEN_ROOT = BLOCKS.register("wild_golden_root",
            () -> new DimensionWildCropBlock(NetherWildSoils.WASTES, MobEffects.REGENERATION, 8,
                    Block.Properties.ofFullCopy(Blocks.CRIMSON_ROOTS).mapColor(MapColor.GOLD)));

    /** 네더 온실 유리: 네더 밖에서도 아래(16칸 안)의 네더 작물이 자라게 한다 ({@link Greenhouse}). 부숴도 그대로 나온다. */
    public static final DeferredBlock<TransparentBlock> NETHER_GREENHOUSE_GLASS = BLOCKS.register("nether_greenhouse_glass",
            () -> new TransparentBlock(Block.Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_ORANGE)));
    /** 엔드 온실 유리: 엔드 밖에서도 아래(16칸 안)의 엔드 작물이 자라게 한다. 부숴도 그대로 나온다. */
    public static final DeferredBlock<TransparentBlock> END_GREENHOUSE_GLASS = BLOCKS.register("end_greenhouse_glass",
            () -> new TransparentBlock(Block.Properties.ofFullCopy(Blocks.GLASS).mapColor(MapColor.COLOR_PURPLE)));
    /** 공허감자 작물: 에너지가 남은 엔드 토양에서만 자라는 엔드 작물. 감자처럼 공허감자를 그대로 심는다. */
    public static final DeferredBlock<SoilBoundCropBlock> VOID_POTATO_CROP = BLOCKS.register("void_potato_crop",
            () -> new SoilBoundCropBlock(() -> ModItems.VOID_POTATO.get(), EndSoilBlock.SOILS, Greenhouse.Climate.END,
                    Block.Properties.ofFullCopy(Blocks.POTATOES).mapColor(MapColor.COLOR_PURPLE)));
    /**
     * 엔드 작물 1차 묶음 (설계 문서 7.3): 공허감자처럼 에너지가 남은 엔드 토양에서만 자란다. 규칙은 {@link SoilBoundCropBlock}.
     * 코러스 토마토·별빛밀·엔더고추는 씨앗으로, 달빛당근·공허쌀은 수확물을 그대로 심는다. 달빛당근·별빛밀은 자랄수록 밝아진다.
     */
    public static final DeferredBlock<SoilBoundCropBlock> CHORUS_TOMATO_CROP = endCrop("chorus_tomato_crop",
            () -> ModItems.CHORUS_TOMATO_SEEDS.get(), Blocks.WHEAT, 0);
    public static final DeferredBlock<SoilBoundCropBlock> MOONLIGHT_CARROT_CROP = endCrop("moonlight_carrot_crop",
            () -> ModItems.MOONLIGHT_CARROT.get(), Blocks.CARROTS, 5);
    public static final DeferredBlock<SoilBoundCropBlock> STARLIGHT_WHEAT_CROP = endCrop("starlight_wheat_crop",
            () -> ModItems.STARLIGHT_WHEAT_SEEDS.get(), Blocks.WHEAT, 6);
    public static final DeferredBlock<SoilBoundCropBlock> VOID_RICE_CROP = endCrop("void_rice_crop",
            () -> ModItems.VOID_RICE.get(), Blocks.WHEAT, 0);
    public static final DeferredBlock<SoilBoundCropBlock> ENDER_PEPPER_CROP = endCrop("ender_pepper_crop",
            () -> ModItems.ENDER_PEPPER_SEEDS.get(), Blocks.WHEAT, 0);
    /**
     * 야생 엔드 작물 1차 묶음: 공허감자처럼 엔드 바깥 섬의 엔드 돌 위에 난다.
     * 수상한 스튜는 코러스 토마토 점프 강화, 달빛당근 야간 투시, 별빛밀 포화, 공허쌀 저항, 엔더고추 성급함.
     */
    public static final DeferredBlock<WildCropBlock> WILD_CHORUS_TOMATO = endWildCrop("wild_chorus_tomato", MobEffects.JUMP, 6);
    public static final DeferredBlock<WildCropBlock> WILD_MOONLIGHT_CARROT = endWildCrop("wild_moonlight_carrot", MobEffects.NIGHT_VISION, 8);
    public static final DeferredBlock<WildCropBlock> WILD_STARLIGHT_WHEAT = endWildCrop("wild_starlight_wheat", MobEffects.SATURATION, 7);
    public static final DeferredBlock<WildCropBlock> WILD_VOID_RICE = endWildCrop("wild_void_rice", MobEffects.DAMAGE_RESISTANCE, 6);
    public static final DeferredBlock<WildCropBlock> WILD_ENDER_PEPPER = endWildCrop("wild_ender_pepper", MobEffects.DIG_SPEED, 8);
    /**
     * 엔드 작물 2차 묶음 (설계 문서 7.3): 같은 엔드 토양 규칙. 별빛딸기만 씨앗으로 심고, 나머지는 수확물을 그대로 심는다.
     * 달빛베리 덤불(밝기 7), 별빛딸기(5), 은하버섯(6), 별꽃허브(4)는 자랄수록 밝아진다.
     */
    public static final DeferredBlock<SoilBoundCropBlock> MOONLIGHT_BERRY_CROP = endCrop("moonlight_berry_crop",
            () -> ModItems.MOONLIGHT_BERRY.get(), Blocks.SWEET_BERRY_BUSH, 7);
    public static final DeferredBlock<SoilBoundCropBlock> VOID_BERRY_CROP = endCrop("void_berry_crop",
            () -> ModItems.VOID_BERRY.get(), Blocks.SWEET_BERRY_BUSH, 0);
    public static final DeferredBlock<SoilBoundCropBlock> STARLIGHT_STRAWBERRY_CROP = endCrop("starlight_strawberry_crop",
            () -> ModItems.STARLIGHT_STRAWBERRY_SEEDS.get(), Blocks.WHEAT, 5);
    public static final DeferredBlock<SoilBoundCropBlock> VOID_MUSHROOM_CROP = endCrop("void_mushroom_crop",
            () -> ModItems.VOID_MUSHROOM.get(), Blocks.CARROTS, 0);
    public static final DeferredBlock<SoilBoundCropBlock> GALAXY_MUSHROOM_CROP = endCrop("galaxy_mushroom_crop",
            () -> ModItems.GALAXY_MUSHROOM.get(), Blocks.CARROTS, 6);
    public static final DeferredBlock<SoilBoundCropBlock> STARFLOWER_HERB_CROP = endCrop("starflower_herb_crop",
            () -> ModItems.STARFLOWER_HERB.get(), Blocks.CARROTS, 4);
    /** 야생 엔드 작물 2차 묶음. 수상한 스튜는 달빛베리 재생, 공허베리 느린 낙하, 별빛딸기 흡수, 공허버섯 투명, 은하버섯 공중 부양, 별꽃허브 행운. */
    public static final DeferredBlock<WildCropBlock> WILD_MOONLIGHT_BERRY = endWildCrop("wild_moonlight_berry", MobEffects.REGENERATION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_VOID_BERRY = endWildCrop("wild_void_berry", MobEffects.SLOW_FALLING, 6);
    public static final DeferredBlock<WildCropBlock> WILD_STARLIGHT_STRAWBERRY = endWildCrop("wild_starlight_strawberry", MobEffects.ABSORPTION, 6);
    public static final DeferredBlock<WildCropBlock> WILD_VOID_MUSHROOM = endWildCrop("wild_void_mushroom", MobEffects.INVISIBILITY, 8);
    public static final DeferredBlock<WildCropBlock> WILD_GALAXY_MUSHROOM = endWildCrop("wild_galaxy_mushroom", MobEffects.LEVITATION, 4);
    public static final DeferredBlock<WildCropBlock> WILD_STARFLOWER_HERB = endWildCrop("wild_starflower_herb", MobEffects.LUCK, 8);
    /**
     * 엔드 작물 3차 묶음 (설계 문서 7.3): 공허·별빛 경작지 작물. 규칙은 엔드 토양 작물과 같되 땅이 다르다.
     * 공허 경작지: 중력호박(줄기, 열매는 모래처럼 떨어진다), 드래곤베리(덤불, 밝기 3).
     * 별빛 경작지: 별빛멜론(줄기, 열매가 빛난다), 수정연근(근처에 충전된 엔드 에너지 결정이 있어야 자란다, 밝기 5).
     */
    public static final DeferredBlock<GravityPumpkinBlock> GRAVITY_PUMPKIN = BLOCKS.register("gravity_pumpkin",
            () -> new GravityPumpkinBlock(Block.Properties.ofFullCopy(Blocks.PUMPKIN).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<Block> STARLIGHT_MELON = BLOCKS.register("starlight_melon",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.MELON).mapColor(MapColor.COLOR_LIGHT_BLUE).lightLevel(state -> 6)));
    public static final DeferredBlock<DimensionStemBlock> GRAVITY_PUMPKIN_STEM = BLOCKS.register("gravity_pumpkin_stem",
            () -> new DimensionStemBlock(blockKey("gravity_pumpkin"), blockKey("attached_gravity_pumpkin_stem"),
                    itemKey("gravity_pumpkin_seeds"), EndFarmlandBlock.Void.SOILS, Greenhouse.Climate.END,
                    Block.Properties.ofFullCopy(Blocks.PUMPKIN_STEM).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<DimensionAttachedStemBlock> ATTACHED_GRAVITY_PUMPKIN_STEM = BLOCKS.register(
            "attached_gravity_pumpkin_stem",
            () -> new DimensionAttachedStemBlock(blockKey("gravity_pumpkin_stem"), blockKey("gravity_pumpkin"),
                    itemKey("gravity_pumpkin_seeds"), EndFarmlandBlock.Void.SOILS,
                    Block.Properties.ofFullCopy(Blocks.ATTACHED_PUMPKIN_STEM).mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<DimensionStemBlock> STARLIGHT_MELON_STEM = BLOCKS.register("starlight_melon_stem",
            () -> new DimensionStemBlock(blockKey("starlight_melon"), blockKey("attached_starlight_melon_stem"),
                    itemKey("starlight_melon_seeds"), EndFarmlandBlock.Starlight.SOILS, Greenhouse.Climate.END,
                    Block.Properties.ofFullCopy(Blocks.MELON_STEM).mapColor(MapColor.COLOR_LIGHT_BLUE)));
    public static final DeferredBlock<DimensionAttachedStemBlock> ATTACHED_STARLIGHT_MELON_STEM = BLOCKS.register(
            "attached_starlight_melon_stem",
            () -> new DimensionAttachedStemBlock(blockKey("starlight_melon_stem"), blockKey("starlight_melon"),
                    itemKey("starlight_melon_seeds"), EndFarmlandBlock.Starlight.SOILS,
                    Block.Properties.ofFullCopy(Blocks.ATTACHED_MELON_STEM).mapColor(MapColor.COLOR_LIGHT_BLUE)));
    public static final DeferredBlock<SoilBoundCropBlock> CRYSTAL_LOTUS_ROOT_CROP = BLOCKS.register("crystal_lotus_root_crop",
            () -> new CrystalLotusRootCropBlock(() -> ModItems.CRYSTAL_LOTUS_ROOT.get(), EndFarmlandBlock.Starlight.SOILS,
                    endCropProperties(Blocks.CARROTS, 5)));
    public static final DeferredBlock<SoilBoundCropBlock> DRAGON_BERRY_CROP = BLOCKS.register("dragon_berry_crop",
            () -> new SoilBoundCropBlock(() -> ModItems.DRAGON_BERRY.get(), EndFarmlandBlock.Void.SOILS, Greenhouse.Climate.END,
                    endCropProperties(Blocks.SWEET_BERRY_BUSH, 3)));
    /** 야생 수정연근·드래곤베리. 수상한 스튜는 저항·체력 증진. 드래곤베리는 아주 드물다. */
    public static final DeferredBlock<WildCropBlock> WILD_CRYSTAL_LOTUS_ROOT = endWildCrop("wild_crystal_lotus_root", MobEffects.DAMAGE_RESISTANCE, 7);
    public static final DeferredBlock<WildCropBlock> WILD_DRAGON_BERRY = endWildCrop("wild_dragon_berry", MobEffects.HEALTH_BOOST, 8);
    /** 야생 공허감자: 엔드 바깥 섬(고지·중부)의 엔드 돌 위에 난다 (설계 문서 7.3). 수상한 스튜는 느린 낙하. */
    public static final DeferredBlock<WildCropBlock> WILD_VOID_POTATO = BLOCKS.register("wild_void_potato",
            () -> new DimensionWildCropBlock(GrapeVineBlock.END_SOIL, MobEffects.SLOW_FALLING, 6,
                    Block.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_PURPLE)));

    /**
     * 농산물 상자: 농산물 아홉 개를 담는 저장 블록 (설계 문서 9장). FD 상자와 같은 나무 상자이고 같은 제작 방식이다
     * (농산물 아홉 개로 짜고, 다시 아홉 개로 푼다). 도끼로 빨리 부순다.
     */
    public static final DeferredBlock<Block> GARLIC_CRATE = crate("garlic_crate");
    public static final DeferredBlock<Block> CHILI_PEPPER_CRATE = crate("chili_pepper_crate");
    public static final DeferredBlock<Block> CORN_CRATE = crate("corn_crate");
    public static final DeferredBlock<Block> STRAWBERRY_CRATE = crate("strawberry_crate");
    public static final DeferredBlock<Block> ORANGE_CRATE = crate("orange_crate");
    public static final DeferredBlock<Block> OLIVE_CRATE = crate("olive_crate");
    public static final DeferredBlock<Block> FLAME_PEPPER_CRATE = crate("flame_pepper_crate");
    public static final DeferredBlock<Block> VOID_POTATO_CRATE = crate("void_potato_crate");
    public static final DeferredBlock<Block> LEMON_CRATE = crate("lemon_crate");
    public static final DeferredBlock<Block> PEACH_CRATE = crate("peach_crate");
    public static final DeferredBlock<Block> PEAR_CRATE = crate("pear_crate");
    public static final DeferredBlock<Block> CHERRY_CRATE = crate("cherry_crate");
    public static final DeferredBlock<Block> LIME_CRATE = crate("lime_crate");
    public static final DeferredBlock<Block> PLUM_CRATE = crate("plum_crate");
    public static final DeferredBlock<Block> PERSIMMON_CRATE = crate("persimmon_crate");
    public static final DeferredBlock<Block> POMEGRANATE_CRATE = crate("pomegranate_crate");
    public static final DeferredBlock<Block> MANGO_CRATE = crate("mango_crate");
    public static final DeferredBlock<Block> ALMOND_CRATE = crate("almond_crate");
    public static final DeferredBlock<Block> WALNUT_CRATE = crate("walnut_crate");
    public static final DeferredBlock<Block> CHESTNUT_CRATE = crate("chestnut_crate");
    public static final DeferredBlock<Block> BANANA_CRATE = crate("banana_crate");
    public static final DeferredBlock<Block> COCONUT_CRATE = crate("coconut_crate");
    public static final DeferredBlock<Block> GREEN_PLUM_CRATE = crate("green_plum_crate");
    public static final DeferredBlock<Block> CINNAMON_CRATE = crate("cinnamon_crate");
    public static final DeferredBlock<Block> VANILLA_BEAN_CRATE = crate("vanilla_bean_crate");
    public static final DeferredBlock<Block> KIWI_CRATE = crate("kiwi_crate");
    public static final DeferredBlock<Block> BAMBOO_SHOOT_CRATE = crate("bamboo_shoot_crate");
    public static final DeferredBlock<Block> SUNFLOWER_SEEDS_BAG = BLOCKS.register("sunflower_seeds_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> NAPA_CABBAGE_CRATE = crate("napa_cabbage_crate");
    public static final DeferredBlock<Block> RADISH_CRATE = crate("radish_crate");
    public static final DeferredBlock<Block> GREEN_ONION_CRATE = crate("green_onion_crate");
    public static final DeferredBlock<Block> GINGER_CRATE = crate("ginger_crate");
    public static final DeferredBlock<Block> CUCUMBER_CRATE = crate("cucumber_crate");
    public static final DeferredBlock<Block> HOPS_CRATE = crate("hops_crate");
    public static final DeferredBlock<Block> TEA_LEAVES_CRATE = crate("tea_leaves_crate");
    public static final DeferredBlock<Block> COFFEE_CHERRIES_CRATE = crate("coffee_cherries_crate");
    public static final DeferredBlock<Block> SWEET_POTATO_CRATE = crate("sweet_potato_crate");
    public static final DeferredBlock<Block> EGGPLANT_CRATE = crate("eggplant_crate");
    public static final DeferredBlock<Block> PEANUT_CRATE = crate("peanut_crate");
    public static final DeferredBlock<Block> BLUEBERRY_CRATE = crate("blueberry_crate");
    public static final DeferredBlock<Block> BASIL_CRATE = crate("basil_crate");
    public static final DeferredBlock<Block> MINT_CRATE = crate("mint_crate");
    public static final DeferredBlock<Block> CILANTRO_CRATE = crate("cilantro_crate");
    public static final DeferredBlock<Block> SPINACH_CRATE = crate("spinach_crate");
    public static final DeferredBlock<Block> ZUCCHINI_CRATE = crate("zucchini_crate");
    public static final DeferredBlock<Block> PEAS_CRATE = crate("peas_crate");
    public static final DeferredBlock<Block> LETTUCE_CRATE = crate("lettuce_crate");
    public static final DeferredBlock<Block> BELL_PEPPER_CRATE = crate("bell_pepper_crate");
    public static final DeferredBlock<Block> BROCCOLI_CRATE = crate("broccoli_crate");
    public static final DeferredBlock<Block> PINEAPPLE_CRATE = crate("pineapple_crate");
    public static final DeferredBlock<Block> RASPBERRY_CRATE = crate("raspberry_crate");
    public static final DeferredBlock<Block> TURNIP_CRATE = crate("turnip_crate");
    public static final DeferredBlock<Block> CAULIFLOWER_CRATE = crate("cauliflower_crate");
    public static final DeferredBlock<Block> ASPARAGUS_CRATE = crate("asparagus_crate");
    public static final DeferredBlock<Block> CELERY_CRATE = crate("celery_crate");
    public static final DeferredBlock<Block> BLACKBERRY_CRATE = crate("blackberry_crate");
    public static final DeferredBlock<Block> ROSEMARY_CRATE = crate("rosemary_crate");
    public static final DeferredBlock<Block> THYME_CRATE = crate("thyme_crate");
    public static final DeferredBlock<Block> PARSLEY_CRATE = crate("parsley_crate");
    public static final DeferredBlock<Block> OREGANO_CRATE = crate("oregano_crate");
    public static final DeferredBlock<Block> SAFFRON_CRATE = crate("saffron_crate");
    public static final DeferredBlock<Block> LAVENDER_CRATE = crate("lavender_crate");
    public static final DeferredBlock<Block> LOTUS_ROOT_CRATE = crate("lotus_root_crate");
    public static final DeferredBlock<Block> CRANBERRY_CRATE = crate("cranberry_crate");
    /** 호밀 자루와 귀리 자루: 보리 자루와 같다. */
    public static final DeferredBlock<Block> RYE_BAG = BLOCKS.register("rye_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> OATS_BAG = BLOCKS.register("oats_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    /** 팥, 통후추, 겨자씨 자루: 보리 자루와 같다. */
    public static final DeferredBlock<Block> RED_BEAN_BAG = BLOCKS.register("red_bean_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> PEPPERCORN_BAG = BLOCKS.register("peppercorn_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> MUSTARD_SEED_BAG = BLOCKS.register("mustard_seed_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    /** 참깨 자루: 보리 자루와 같다. */
    public static final DeferredBlock<Block> SESAME_BAG = BLOCKS.register("sesame_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.SAND)));
    public static final DeferredBlock<Block> DATE_CRATE = crate("date_crate");
    public static final DeferredBlock<Block> DRAGON_FRUIT_CRATE = crate("dragon_fruit_crate");
    public static final DeferredBlock<Block> FIG_CRATE = crate("fig_crate");
    public static final DeferredBlock<Block> ALOE_CRATE = crate("aloe_crate");
    // 사막 작물 장식 (설계 문서 4.1): 천장에 매다는 대추야자 송이·말린 무화과 줄, 화분에 심은 알로에.
    public static final DeferredBlock<HangingProduceBlock> DATE_BUNCH = BLOCKS.register("date_bunch",
            () -> new HangingProduceBlock(Block.box(3, 1, 3, 13, 16, 13), false, hangingProduce(MapColor.COLOR_BROWN)));
    public static final DeferredBlock<HangingProduceBlock> DRIED_FIG_STRING = BLOCKS.register("dried_fig_string",
            () -> new HangingProduceBlock(Block.box(5, 0, 5, 11, 16, 11), true, hangingProduce(MapColor.COLOR_PURPLE)));
    // 오버월드 작물 장식 (설계 문서 4.1): 마늘 타래와 고추 줄은 이어 달고, 옥수수 다발과 말린 홉 다발은 하나씩 매단다.
    public static final DeferredBlock<HangingProduceBlock> GARLIC_BRAID = BLOCKS.register("garlic_braid",
            () -> new HangingProduceBlock(Block.box(3, 0, 3, 13, 16, 13), true, hangingProduce(MapColor.QUARTZ)));
    public static final DeferredBlock<HangingProduceBlock> CHILI_PEPPER_STRING = BLOCKS.register("chili_pepper_string",
            () -> new HangingProduceBlock(Block.box(3, 0, 3, 13, 16, 13), true, hangingProduce(MapColor.COLOR_RED)));
    public static final DeferredBlock<HangingProduceBlock> CORN_BUNCH = BLOCKS.register("corn_bunch",
            () -> new HangingProduceBlock(Block.box(3, 1, 3, 13, 16, 13), false, hangingProduce(MapColor.COLOR_YELLOW)));
    public static final DeferredBlock<HangingProduceBlock> DRIED_HOPS_BUNCH = BLOCKS.register("dried_hops_bunch",
            () -> new HangingProduceBlock(Block.box(3, 1, 3, 13, 16, 13), false, hangingProduce(MapColor.COLOR_LIGHT_GREEN)));
    // 네더·엔드 작물 장식 (설계 문서 6.3, 7.3): 줄 넷은 이어 달고, 밀 다발 둘은 하나씩 매단다.
    public static final DeferredBlock<HangingProduceBlock> FLAME_PEPPER_STRING = BLOCKS.register("flame_pepper_string",
            () -> new HangingProduceBlock(Block.box(3, 0, 3, 13, 16, 13), true, hangingProduce(MapColor.COLOR_ORANGE)));
    public static final DeferredBlock<HangingProduceBlock> BLUE_FLAME_PEPPER_STRING = BLOCKS.register("blue_flame_pepper_string",
            () -> new HangingProduceBlock(Block.box(3, 0, 3, 13, 16, 13), true, hangingProduce(MapColor.COLOR_LIGHT_BLUE)));
    public static final DeferredBlock<HangingProduceBlock> ASH_WHEAT_BUNCH = BLOCKS.register("ash_wheat_bunch",
            () -> new HangingProduceBlock(Block.box(3, 1, 3, 13, 16, 13), false, hangingProduce(MapColor.COLOR_LIGHT_GRAY)));
    public static final DeferredBlock<HangingProduceBlock> ENDER_PEPPER_STRING = BLOCKS.register("ender_pepper_string",
            () -> new HangingProduceBlock(Block.box(3, 0, 3, 13, 16, 13), true, hangingProduce(MapColor.COLOR_CYAN)));
    public static final DeferredBlock<HangingProduceBlock> GALAXY_MUSHROOM_STRING = BLOCKS.register("galaxy_mushroom_string",
            () -> new HangingProduceBlock(Block.box(3, 0, 3, 13, 16, 13), true, hangingProduce(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<HangingProduceBlock> STARLIGHT_WHEAT_BUNCH = BLOCKS.register("starlight_wheat_bunch",
            () -> new HangingProduceBlock(Block.box(3, 1, 3, 13, 16, 13), false, hangingProduce(MapColor.QUARTZ)));
    public static final DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock> POTTED_ALOE = BLOCKS.register("potted_aloe",
            () -> new net.minecraft.world.level.block.FlowerPotBlock(() -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT,
                    ALOE_CROP, Block.Properties.ofFullCopy(Blocks.POTTED_CACTUS)));
    /** 바닐라 화분에 꽂은 이 모드의 묘목 (묘목 → 화분). 꾸미기용이라 자라지 않는다. */
    public static final java.util.Map<DeferredBlock<SaplingBlock>, DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock>> POTTED_SAPLINGS = pottedSaplings(java.util.List.of(
            APPLE_SAPLING, ORANGE_SAPLING, OLIVE_SAPLING, LEMON_SAPLING, PEACH_SAPLING, PEAR_SAPLING,
            LIME_SAPLING, PLUM_SAPLING, PERSIMMON_SAPLING, POMEGRANATE_SAPLING, MANGO_SAPLING, ALMOND_SAPLING,
            WALNUT_SAPLING, CHESTNUT_SAPLING, BANANA_SAPLING, COCONUT_SAPLING, GREEN_PLUM_SAPLING, CHERRY_SAPLING,
            CINNAMON_SAPLING, VOID_APPLE_SAPLING, STARLIGHT_APPLE_SAPLING));
    /** 대형 화분: 어디에나 놓는, 흙이 되지 않는 경작지 ({@link me.moonscenty.farmerselation.block.LargePotBlock}). */
    public static final DeferredBlock<me.moonscenty.farmerselation.block.LargePotBlock> LARGE_POT = BLOCKS.register("large_pot",
            () -> new me.moonscenty.farmerselation.block.LargePotBlock(Block.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(1.25F)
                    .sound(SoundType.DECORATED_POT)
                    .randomTicks()
                    .noOcclusion()));
    /** 묘목 화분: 과일나무 묘목이 작은 나무로 자라 열매를 거듭 맺는 화분 ({@link me.moonscenty.farmerselation.block.SaplingPotBlock}). */
    public static final DeferredBlock<me.moonscenty.farmerselation.block.SaplingPotBlock> SAPLING_POT = BLOCKS.register("sapling_pot",
            () -> new me.moonscenty.farmerselation.block.SaplingPotBlock(Block.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(1.0F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()));
    public static final DeferredBlock<Block> MAGMA_TOMATO_CRATE = crate("magma_tomato_crate");
    public static final DeferredBlock<Block> ASH_POTATO_CRATE = crate("ash_potato_crate");
    public static final DeferredBlock<Block> GOLDEN_ROOT_CRATE = crate("golden_root_crate");
    public static final DeferredBlock<Block> CRIMSON_APPLE_CRATE = crate("crimson_apple_crate");
    public static final DeferredBlock<Block> BLOOD_ONION_CRATE = crate("blood_onion_crate");
    public static final DeferredBlock<Block> WARPED_CUCUMBER_CRATE = crate("warped_cucumber_crate");
    public static final DeferredBlock<Block> WARPED_CABBAGE_CRATE = crate("warped_cabbage_crate");
    public static final DeferredBlock<Block> BLUE_FLAME_PEPPER_CRATE = crate("blue_flame_pepper_crate");
    public static final DeferredBlock<Block> SOUL_CARROT_CRATE = crate("soul_carrot_crate");
    public static final DeferredBlock<Block> BLAZE_CORN_CRATE = crate("blaze_corn_crate");
    public static final DeferredBlock<Block> INFERNAL_DATE_CRATE = crate("infernal_date_crate");
    public static final DeferredBlock<Block> SOUL_BERRY_CRATE = crate("soul_berry_crate");
    public static final DeferredBlock<Block> CHORUS_TOMATO_CRATE = crate("chorus_tomato_crate");
    public static final DeferredBlock<Block> MOONLIGHT_CARROT_CRATE = crate("moonlight_carrot_crate");
    public static final DeferredBlock<Block> ENDER_PEPPER_CRATE = crate("ender_pepper_crate");
    public static final DeferredBlock<Block> MOONLIGHT_BERRY_CRATE = crate("moonlight_berry_crate");
    public static final DeferredBlock<Block> VOID_BERRY_CRATE = crate("void_berry_crate");
    public static final DeferredBlock<Block> STARLIGHT_STRAWBERRY_CRATE = crate("starlight_strawberry_crate");
    public static final DeferredBlock<Block> CRYSTAL_LOTUS_ROOT_CRATE = crate("crystal_lotus_root_crate");
    public static final DeferredBlock<Block> DRAGON_BERRY_CRATE = crate("dragon_berry_crate");
    /** 공허쌀 자루: 공허쌀 아홉 개를 담는 곡물 자루 (보리 자루와 같다). */
    public static final DeferredBlock<Block> VOID_RICE_BAG = BLOCKS.register("void_rice_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.COLOR_PURPLE)));
    /** 보리 자루: 보리 아홉 개를 담는 곡물 자루. FD 쌀 자루처럼 양털 자루다. */
    public static final DeferredBlock<Block> BARLEY_BAG = BLOCKS.register("barley_bag",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(MapColor.COLOR_BROWN)));

    /**
     * 포도주 소고기찜 (연회 음식, 설계 문서 11.3): 나무 냄비에 담긴 4인분. FD 연회 블록이라 그릇을 들고 우클릭하면
     * 1인분씩 떠 가고, 남은 인분은 블록 상태(servings)에 남는다. 다 먹은 빈 냄비를 우클릭하면 치워지며 그릇이 나온다.
     */
    /** 체리 파이: FD 파이처럼 땅에 놓고 네 번 떠먹거나 칼로 한 조각씩 자른다. 부수면 아무것도 남지 않는다. */
    public static final DeferredBlock<PieBlock> CHERRY_PIE = BLOCKS.register("cherry_pie",
            () -> new PieBlock(Block.Properties.ofFullCopy(Blocks.CAKE), ModItems.CHERRY_PIE_SLICE));
    public static final DeferredBlock<PieBlock> CRIMSON_APPLE_PIE = BLOCKS.register("crimson_apple_pie",
            () -> new PieBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.CRIMSON_HYPHAE), ModItems.CRIMSON_APPLE_PIE_SLICE));
    public static final DeferredBlock<PieBlock> SOUL_BERRY_PIE = BLOCKS.register("soul_berry_pie",
            () -> new PieBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.COLOR_CYAN), ModItems.SOUL_BERRY_PIE_SLICE));
    public static final DeferredBlock<PieBlock> STARLIGHT_BERRY_PIE = BLOCKS.register("starlight_berry_pie",
            () -> new PieBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.COLOR_LIGHT_BLUE), ModItems.STARLIGHT_BERRY_PIE_SLICE));
    public static final DeferredBlock<GalaxyCakeBlock> GALAXY_CAKE = BLOCKS.register("galaxy_cake",
            () -> new GalaxyCakeBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.COLOR_PURPLE), ModItems.GALAXY_CAKE_SLICE));
    public static final DeferredBlock<FeastBlock> WINE_BRAISED_BEEF_BLOCK = BLOCKS.register("wine_braised_beef_block",
            () -> new FeastBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(0.8F).sound(SoundType.WOOD),
                    () -> ModItems.WINE_BRAISED_BEEF.get(), true));
    /** 치즈 플래터: 나무 판에 숙성 치즈, 포도, 빵, 훈제 소고기. 빈손으로 한 몫씩 집어 가고(4인분), 다 먹으면 판만 남는다. */
    public static final DeferredBlock<FeastBlock> CHEESE_PLATTER_BLOCK = BLOCKS.register("cheese_platter_block",
            () -> new FeastBlock(Block.Properties.of().mapColor(MapColor.WOOD).strength(0.8F).sound(SoundType.WOOD),
                    () -> ModItems.CHEESE_PLATTER.get(), true));
    /** 해산물 모둠: 흰 접시에 대구, 연어, 말린 다시마, 레몬. 그릇으로 한 그릇씩 떠 가고(4인분), 다 먹으면 생선뼈가 남는다. */
    public static final DeferredBlock<FeastBlock> SEAFOOD_PLATTER_BLOCK = BLOCKS.register("seafood_platter_block",
            () -> new FeastBlock(Block.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.8F).sound(SoundType.STONE),
                    () -> ModItems.SEAFOOD_PLATTER.get(), true));
    /** 통돼지구이: 가문비 쟁반에 사과를 문 통돼지. 그릇으로 한 접시씩 떠 가고(4인분), 다 먹으면 뼈가 남는다. */
    public static final DeferredBlock<FeastBlock> ROAST_PIG_BLOCK = BLOCKS.register("roast_pig_block",
            () -> new FeastBlock(Block.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.8F).sound(SoundType.WOOD),
                    () -> ModItems.ROAST_PIG.get(), true));

    /** 비료 살포기: 통에 든 비료를 둘레 작물에 2초마다 하나씩 뿌린다 ({@link FertilizerSpreaderBlock}). */
    public static final DeferredBlock<FertilizerSpreaderBlock> FERTILIZER_SPREADER = BLOCKS.register("fertilizer_spreader",
            () -> new FertilizerSpreaderBlock(Block.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    /** 관개 수로: 물을 끌어다 둘레 밭을 적신다 ({@link IrrigationChannelBlock}). 벽돌로 만든다. */
    public static final DeferredBlock<IrrigationChannelBlock> IRRIGATION_CHANNEL = BLOCKS.register("irrigation_channel",
            () -> new IrrigationChannelBlock(Block.Properties.ofFullCopy(Blocks.BRICKS)));

    /** 퇴비 상자: 남는 작물을 모아 유기 퇴비로 삭힌다 ({@link CompostBinBlock}). */
    public static final DeferredBlock<CompostBinBlock> COMPOST_BIN = BLOCKS.register("compost_bin",
            () -> new CompostBinBlock(Block.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.5F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));

    /** 스프링클러: 물을 한 번 채우면 둘레 13×13의 경작지를 적신다 ({@link SprinklerBlock}). 밭 위에 놓아도 경작지가 흙이 되지 않는다. */
    public static final DeferredBlock<SprinklerBlock> SPRINKLER = BLOCKS.register("sprinkler",
            () -> new SprinklerBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(2.0F)
                    .sound(SoundType.COPPER)
                    .forceSolidOff()
                    .noOcclusion()));
    /** 허수아비: 둘레 17×17의 밭이 밟히지 않게 하고 토끼와 여우를 쫓는다 ({@link ScarecrowBlock}). */
    public static final DeferredBlock<ScarecrowBlock> SCARECROW = BLOCKS.register("scarecrow",
            () -> new ScarecrowBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.GRASS)
                    .forceSolidOff()
                    .noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    /** 발효 항아리 (옹기): 버무린 배추·무를 넣고 뚜껑을 덮어 김치·깍두기로 익힌다 ({@link FermentationJarBlock}). */
    public static final DeferredBlock<FermentationJarBlock> FERMENTATION_JAR = BLOCKS.register("fermentation_jar",
            () -> new FermentationJarBlock(Block.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(1.25F, 4.2F)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()));

    /** 석쇠: 숯불 화로 위 쇠그물에서 직화로 굽는다 ({@link GrillBlock}). 불이 붙으면 모닥불만큼 밝다. */
    public static final DeferredBlock<GrillBlock> GRILL = BLOCKS.register("grill",
            () -> new GrillBlock(Block.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F)
                    .sound(SoundType.LANTERN)
                    .lightLevel(state -> state.getValue(GrillBlock.LIT) ? 13 : 0)
                    .noOcclusion()));

    /** 훈연실: 불 붙은 모닥불 위에 놓고 안에 매단 고기·생선을 훈연한다 ({@link SmokehouseBlock}). */
    public static final DeferredBlock<SmokehouseBlock> SMOKEHOUSE = BLOCKS.register("smokehouse",
            () -> new SmokehouseBlock(Block.Properties.of()
                    .mapColor(MapColor.PODZOL)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));

    /** 회전식 구이대: 열원 위에서 꼬챙이에 꽂은 고기를 돌려 굽는다 ({@link RotisserieBlock}). */
    public static final DeferredBlock<RotisserieBlock> ROTISSERIE = BLOCKS.register("rotisserie",
            () -> new RotisserieBlock(Block.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F)
                    .sound(SoundType.LANTERN)
                    .forceSolidOff()
                    .noOcclusion()));

    // 유제품 (설계 문서 3장): 버터 제조기, 치즈 제조대, 숙성 선반과 치즈 덩이.
    /** 버터 제조기: 우유를 붓고 빈손으로 저어 버터를 만든다 ({@link ButterChurnBlock}). */
    public static final DeferredBlock<ButterChurnBlock> BUTTER_CHURN = BLOCKS.register("butter_churn",
            () -> new ButterChurnBlock(Block.Properties.of()
                    .mapColor(MapColor.SAND)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));
    /** 치즈 제조대: 우유에 레몬즙을 넣어 엉기게 한다 ({@link CheeseStationBlock}). */
    public static final DeferredBlock<CheeseStationBlock> CHEESE_STATION = BLOCKS.register("cheese_station",
            () -> new CheeseStationBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));
    /** 숙성 선반: 생치즈 덩이를 올려 숙성 치즈 덩이로 익힌다 ({@link AgingRackBlock}). */
    public static final DeferredBlock<AgingRackBlock> AGING_RACK = BLOCKS.register("aging_rack",
            () -> new AgingRackBlock(Block.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
                    .noOcclusion()));
    public static final DeferredBlock<CheeseWheelBlock> FRESH_CHEESE_WHEEL = BLOCKS.register("fresh_cheese_wheel",
            () -> new CheeseWheelBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.SNOW)));
    public static final DeferredBlock<AgedCheeseWheelBlock> AGED_CHEESE_WHEEL = BLOCKS.register("aged_cheese_wheel",
            () -> new AgedCheeseWheelBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.GOLD),
                    ModItems.CHEESE_SLICE));
    /** 제면기: 반죽을 손잡이로 돌려 면을 뽑는다 ({@link PastaMakerBlock}). */
    public static final DeferredBlock<PastaMakerBlock> PASTA_MAKER = BLOCKS.register("pasta_maker",
            () -> new PastaMakerBlock(Block.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));
    /** 보존용 항아리: 과일과 설탕을 넣어 잼을 담그는 유리 저장병 ({@link PreservingJarBlock}). */
    public static final DeferredBlock<PreservingJarBlock> PRESERVING_JAR = BLOCKS.register("preserving_jar",
            () -> new PreservingJarBlock(Block.Properties.of()
                    .mapColor(MapColor.NONE)
                    .instrument(NoteBlockInstrument.HAT)
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()));
    // 피자: 화덕에 구운 한 판을 땅에 놓고 칼로 잘라 먹는다.
    public static final DeferredBlock<PizzaBlock> CHEESE_PIZZA = BLOCKS.register("cheese_pizza",
            () -> new PizzaBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.TERRACOTTA_ORANGE),
                    ModItems.CHEESE_PIZZA_SLICE));
    public static final DeferredBlock<PizzaBlock> MUSHROOM_PIZZA = BLOCKS.register("mushroom_pizza",
            () -> new PizzaBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.TERRACOTTA_ORANGE),
                    ModItems.MUSHROOM_PIZZA_SLICE));
    public static final DeferredBlock<PizzaBlock> SMOKED_MEAT_PIZZA = BLOCKS.register("smoked_meat_pizza",
            () -> new PizzaBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.TERRACOTTA_ORANGE),
                    ModItems.SMOKED_MEAT_PIZZA_SLICE));
    public static final DeferredBlock<PizzaBlock> MARGHERITA_PIZZA = BLOCKS.register("margherita_pizza",
            () -> new PizzaBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.TERRACOTTA_ORANGE),
                    ModItems.MARGHERITA_PIZZA_SLICE));
    public static final DeferredBlock<PizzaBlock> HAWAIIAN_PIZZA = BLOCKS.register("hawaiian_pizza",
            () -> new PizzaBlock(Block.Properties.ofFullCopy(Blocks.CAKE).mapColor(MapColor.TERRACOTTA_ORANGE),
                    ModItems.HAWAIIAN_PIZZA_SLICE));

    /** 화산 토양 작물: 화염고추와 같은 규칙 ({@link SoilBoundCropBlock}). 모양·소리는 바탕 바닐라 작물을 따른다. */
    private static net.minecraft.resources.ResourceKey<Block> blockKey(String name) {
        return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, FarmersElation.id(name));
    }

    private static net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item> itemKey(String name) {
        return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, FarmersElation.id(name));
    }

    private static DeferredBlock<SoilBoundCropBlock> volcanicCrop(String name, Supplier<? extends ItemLike> seed, Block base) {
        return BLOCKS.register(name, () -> new SoilBoundCropBlock(seed, VolcanicSoilBlock.SOILS, Greenhouse.Climate.NETHER,
                Block.Properties.ofFullCopy(base).mapColor(MapColor.NETHER)));
    }

    /** 네더 숲 작물: 진홍빛·뒤틀린 경작지에 심는다 ({@link SoilBoundCropBlock}). */
    /** 영혼 작물: 비옥한 영혼 흙에 심는 네더 작물. 다 자랐을 때 밝기 light까지 단계마다 밝아진다. */
    private static DeferredBlock<SoilBoundCropBlock> soulCrop(String name, Supplier<? extends ItemLike> seed, Block base, int light) {
        return BLOCKS.register(name, () -> new SoilBoundCropBlock(seed, RichSoulSoilBlock.SOILS, Greenhouse.Climate.NETHER,
                Block.Properties.ofFullCopy(base).mapColor(MapColor.COLOR_CYAN).noCollission()
                        .lightLevel(state -> state.getValue(FourStageCropBlock.AGE) * light / FourStageCropBlock.MAX_AGE)));
    }

    private static DeferredBlock<SoilBoundCropBlock> netherForestCrop(String name, Supplier<? extends ItemLike> seed,
                                                                      TagKey<Block> soils, Block base) {
        return BLOCKS.register(name, () -> new SoilBoundCropBlock(seed, soils, Greenhouse.Climate.NETHER,
                Block.Properties.ofFullCopy(base).mapColor(MapColor.NETHER).noCollission()));
    }

    /** 엔드 작물: 에너지가 남은 엔드 토양에 심는다. 다 자랐을 때 밝기 light까지 단계마다 밝아진다. */
    private static DeferredBlock<SoilBoundCropBlock> endCrop(String name, Supplier<? extends ItemLike> seed, Block base, int light) {
        return BLOCKS.register(name, () -> new SoilBoundCropBlock(seed, EndSoilBlock.SOILS, Greenhouse.Climate.END,
                endCropProperties(base, light)));
    }

    private static Block.Properties endCropProperties(Block base, int light) {
        return Block.Properties.ofFullCopy(base).mapColor(MapColor.COLOR_PURPLE).noCollission()
                .lightLevel(state -> state.getValue(FourStageCropBlock.AGE) * light / FourStageCropBlock.MAX_AGE);
    }

    /** 야생 엔드 작물: 엔드 돌 위에 선다. */
    private static DeferredBlock<WildCropBlock> endWildCrop(String name, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                                            int seconds) {
        return BLOCKS.register(name, () -> new DimensionWildCropBlock(GrapeVineBlock.END_SOIL, effect, seconds,
                Block.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_PURPLE)));
    }

    private static Block.Properties hangingProduce(MapColor color) {
        return Block.Properties.of().mapColor(color).noCollission().instabreak().sound(SoundType.HANGING_ROOTS).noOcclusion()
                .pushReaction(PushReaction.DESTROY);
    }

    private static DeferredBlock<Block> crate(String name) {
        return BLOCKS.register(name, () -> new Block(Block.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)));
    }

    private static DeferredBlock<AgingBarrelBlock> agingBarrel(String name, BarrelWood wood, MapColor color) {
        return agingBarrel(name, wood, color, SoundType.WOOD);
    }

    private static DeferredBlock<AgingBarrelBlock> agingBarrel(String name, BarrelWood wood, MapColor color,
                                                               SoundType sound) {
        return BLOCKS.register(name, () -> new AgingBarrelBlock(wood, Block.Properties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.5F)
                .sound(sound)
                .noOcclusion()));
    }

    private ModBlocks() {
    }

    private static DeferredBlock<FourStageCropBlock> crop(String name, Supplier<? extends ItemLike> seed) {
        return BLOCKS.register(name, () -> new FourStageCropBlock(seed, Block.Properties.ofFullCopy(Blocks.WHEAT)));
    }

    private static DeferredBlock<SandCropBlock> sandCrop(String name, Supplier<? extends ItemLike> seed) {
        return BLOCKS.register(name, () -> new SandCropBlock(seed, Block.Properties.ofFullCopy(Blocks.WHEAT)));
    }

    /** 사막 야생 작물: 흙 대신 모래(붉은 모래 포함) 위에 선다. */
    private static DeferredBlock<WildCropBlock> sandWildCrop(String name, Holder<MobEffect> stewEffect, int stewSeconds) {
        return BLOCKS.register(name, () -> new DimensionWildCropBlock(BlockTags.SAND, stewEffect, stewSeconds,
                Block.Properties.ofFullCopy(Blocks.TALL_GRASS).mapColor(MapColor.SAND)));
    }

    private static DeferredBlock<WildCropBlock> wildCrop(String name, Holder<MobEffect> stewEffect, int stewSeconds) {
        return BLOCKS.register(name,
                () -> new WildCropBlock(stewEffect, stewSeconds, Block.Properties.ofFullCopy(Blocks.TALL_GRASS)));
    }

    private static DeferredBlock<GrapeVineBlock> dimensionGrapeVine(String name, Supplier<? extends ItemLike> grape,
                                                                 TagKey<Block> soil, MapColor color) {
        DeferredBlock<GrapeVineBlock> vine = BLOCKS.register(name, () -> new GrapeVineBlock(grape, soil,
                Block.Properties.ofFullCopy(GRAPE_TRELLIS.get()).randomTicks().mapColor(color)));
        GRAPE_VINES.add(vine);
        return vine;
    }

    private static DeferredBlock<GrapeVineBlock> grapeVine(String name, Supplier<? extends ItemLike> grape) {
        DeferredBlock<GrapeVineBlock> vine = BLOCKS.register(name, () -> new GrapeVineBlock(grape,
                Block.Properties.ofFullCopy(GRAPE_TRELLIS.get()).randomTicks().mapColor(MapColor.PLANT)));
        GRAPE_VINES.add(vine);
        return vine;
    }

    private static DeferredBlock<FruitLeavesBlock> fruitLeaves(String name) {
        return BLOCKS.register(name, () -> new FruitLeavesBlock(Block.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    }

    private static DeferredBlock<SaplingBlock> sapling(String name, TreeGrower grower) {
        return BLOCKS.register(name, () -> new SaplingBlock(grower, Block.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    }

    private static java.util.Map<DeferredBlock<SaplingBlock>, DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock>> pottedSaplings(java.util.List<DeferredBlock<SaplingBlock>> saplings) {
        var potted = new java.util.LinkedHashMap<DeferredBlock<SaplingBlock>, DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock>>();
        for (DeferredBlock<SaplingBlock> sapling : saplings) {
            potted.put(sapling, BLOCKS.register("potted_" + sapling.getId().getPath(),
                    () -> new net.minecraft.world.level.block.FlowerPotBlock(() -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT, sapling,
                            Block.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING))));
        }
        return java.util.Collections.unmodifiableMap(potted);
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
