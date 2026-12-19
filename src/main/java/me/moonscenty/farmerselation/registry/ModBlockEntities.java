package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.block.entity.SprinklerBlockEntity;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
import me.moonscenty.farmerselation.block.entity.RotisserieBlockEntity;
import me.moonscenty.farmerselation.block.entity.SeasoningShelfBlockEntity;
import me.moonscenty.farmerselation.block.entity.SmokehouseBlockEntity;
import me.moonscenty.farmerselation.block.entity.AgingRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.PreservingJarBlockEntity;
import me.moonscenty.farmerselation.block.entity.PastaMakerBlockEntity;
import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.FertilizerSpreaderBlockEntity;
import me.moonscenty.farmerselation.block.entity.CompostBinBlockEntity;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.block.entity.SteamerBlockEntity;
import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FarmersElation.MOD_ID);

    @SuppressWarnings("DataFlowIssue") // 데이터 픽서 타입은 쓰지 않는다 (null)
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MillstoneBlockEntity>> MILLSTONE =
            BLOCK_ENTITY_TYPES.register("millstone",
                    () -> BlockEntityType.Builder.of(MillstoneBlockEntity::new, ModBlocks.MILLSTONE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KneadingBoardBlockEntity>> KNEADING_BOARD =
            BLOCK_ENTITY_TYPES.register("kneading_board",
                    () -> BlockEntityType.Builder.of(KneadingBoardBlockEntity::new, ModBlocks.KNEADING_BOARD.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BakingOvenBlockEntity>> BAKING_OVEN =
            BLOCK_ENTITY_TYPES.register("baking_oven",
                    () -> BlockEntityType.Builder.of(BakingOvenBlockEntity::new, ModBlocks.BAKING_OVEN.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamerBlockEntity>> STEAMER =
            BLOCK_ENTITY_TYPES.register("steamer",
                    () -> BlockEntityType.Builder.of(SteamerBlockEntity::new, ModBlocks.STEAMER.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DryingRackBlockEntity>> DRYING_RACK =
            BLOCK_ENTITY_TYPES.register("drying_rack",
                    () -> BlockEntityType.Builder.of(DryingRackBlockEntity::new, ModBlocks.DRYING_RACK.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MortarBlockEntity>> MORTAR =
            BLOCK_ENTITY_TYPES.register("mortar",
                    () -> BlockEntityType.Builder.of(MortarBlockEntity::new, ModBlocks.MORTAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoodPressBlockEntity>> FOOD_PRESS =
            BLOCK_ENTITY_TYPES.register("food_press",
                    () -> BlockEntityType.Builder.of(FoodPressBlockEntity::new, ModBlocks.FOOD_PRESS.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeepFryerBlockEntity>> DEEP_FRYER =
            BLOCK_ENTITY_TYPES.register("deep_fryer",
                    () -> BlockEntityType.Builder.of(DeepFryerBlockEntity::new, ModBlocks.DEEP_FRYER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FermentationVatBlockEntity>> FERMENTATION_VAT =
            BLOCK_ENTITY_TYPES.register("fermentation_vat",
                    () -> BlockEntityType.Builder.of(FermentationVatBlockEntity::new, ModBlocks.FERMENTATION_VAT.get()).build(null));
    /** 숙성통: 나무마다 블록은 따로지만 블록 엔티티는 하나다. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AgingBarrelBlockEntity>> AGING_BARREL =
            BLOCK_ENTITY_TYPES.register("aging_barrel",
                    () -> BlockEntityType.Builder.of(AgingBarrelBlockEntity::new, ModBlocks.OAK_AGING_BARREL.get(),
                            ModBlocks.BIRCH_AGING_BARREL.get(), ModBlocks.DARK_OAK_AGING_BARREL.get(),
                            ModBlocks.CRIMSON_AGING_BARREL.get(), ModBlocks.WARPED_AGING_BARREL.get(),
                            ModBlocks.CRYSTAL_AGING_BARREL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BottlingStationBlockEntity>> BOTTLING_STATION =
            BLOCK_ENTITY_TYPES.register("bottling_station",
                    () -> BlockEntityType.Builder.of(BottlingStationBlockEntity::new, ModBlocks.BOTTLING_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<YeastCultivatorBlockEntity>> YEAST_CULTIVATOR =
            BLOCK_ENTITY_TYPES.register("yeast_cultivator",
                    () -> BlockEntityType.Builder.of(YeastCultivatorBlockEntity::new, ModBlocks.YEAST_CULTIVATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FertilizerSpreaderBlockEntity>> FERTILIZER_SPREADER =
            BLOCK_ENTITY_TYPES.register("fertilizer_spreader",
                    () -> BlockEntityType.Builder.of(FertilizerSpreaderBlockEntity::new, ModBlocks.FERTILIZER_SPREADER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompostBinBlockEntity>> COMPOST_BIN =
            BLOCK_ENTITY_TYPES.register("compost_bin",
                    () -> BlockEntityType.Builder.of(CompostBinBlockEntity::new, ModBlocks.COMPOST_BIN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER =
            BLOCK_ENTITY_TYPES.register("sprinkler",
                    () -> BlockEntityType.Builder.of(SprinklerBlockEntity::new, ModBlocks.SPRINKLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FermentationJarBlockEntity>> FERMENTATION_JAR =
            BLOCK_ENTITY_TYPES.register("fermentation_jar",
                    () -> BlockEntityType.Builder.of(FermentationJarBlockEntity::new, ModBlocks.FERMENTATION_JAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrillBlockEntity>> GRILL =
            BLOCK_ENTITY_TYPES.register("grill",
                    () -> BlockEntityType.Builder.of(GrillBlockEntity::new, ModBlocks.GRILL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RotisserieBlockEntity>> ROTISSERIE =
            BLOCK_ENTITY_TYPES.register("rotisserie",
                    () -> BlockEntityType.Builder.of(RotisserieBlockEntity::new, ModBlocks.ROTISSERIE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmokehouseBlockEntity>> SMOKEHOUSE =
            BLOCK_ENTITY_TYPES.register("smokehouse",
                    () -> BlockEntityType.Builder.of(SmokehouseBlockEntity::new, ModBlocks.SMOKEHOUSE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ButterChurnBlockEntity>> BUTTER_CHURN =
            BLOCK_ENTITY_TYPES.register("butter_churn",
                    () -> BlockEntityType.Builder.of(ButterChurnBlockEntity::new, ModBlocks.BUTTER_CHURN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CheeseStationBlockEntity>> CHEESE_STATION =
            BLOCK_ENTITY_TYPES.register("cheese_station",
                    () -> BlockEntityType.Builder.of(CheeseStationBlockEntity::new, ModBlocks.CHEESE_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AgingRackBlockEntity>> AGING_RACK =
            BLOCK_ENTITY_TYPES.register("aging_rack",
                    () -> BlockEntityType.Builder.of(AgingRackBlockEntity::new, ModBlocks.AGING_RACK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PastaMakerBlockEntity>> PASTA_MAKER =
            BLOCK_ENTITY_TYPES.register("pasta_maker",
                    () -> BlockEntityType.Builder.of(PastaMakerBlockEntity::new, ModBlocks.PASTA_MAKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PreservingJarBlockEntity>> PRESERVING_JAR =
            BLOCK_ENTITY_TYPES.register("preserving_jar",
                    () -> BlockEntityType.Builder.of(PreservingJarBlockEntity::new, ModBlocks.PRESERVING_JAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WineGlassBlockEntity>> WINE_GLASS =
            BLOCK_ENTITY_TYPES.register("wine_glass",
                    () -> BlockEntityType.Builder.of(WineGlassBlockEntity::new, ModBlocks.WINE_GLASS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity>> BEER_MUG =
            BLOCK_ENTITY_TYPES.register("beer_mug",
                    () -> BlockEntityType.Builder.of(me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity::new, ModBlocks.BEER_MUG.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrapeBasketBlockEntity>> GRAPE_BASKET =
            BLOCK_ENTITY_TYPES.register("grape_basket",
                    () -> BlockEntityType.Builder.of(GrapeBasketBlockEntity::new, ModBlocks.GRAPE_BASKET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity>> PRODUCE_BASKET =
            BLOCK_ENTITY_TYPES.register("produce_basket",
                    () -> BlockEntityType.Builder.of(me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity::new, ModBlocks.PRODUCE_BASKET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.farmerselation.block.entity.SaplingPotBlockEntity>> SAPLING_POT =
            BLOCK_ENTITY_TYPES.register("sapling_pot",
                    () -> BlockEntityType.Builder.of(me.moonscenty.farmerselation.block.entity.SaplingPotBlockEntity::new, ModBlocks.SAPLING_POT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WineCoolerBlockEntity>> WINE_COOLER =
            BLOCK_ENTITY_TYPES.register("wine_cooler",
                    () -> BlockEntityType.Builder.of(WineCoolerBlockEntity::new, ModBlocks.WINE_COOLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.farmerselation.block.entity.ServingPlateBlockEntity>> SERVING_PLATE =
            BLOCK_ENTITY_TYPES.register("serving_plate",
                    () -> BlockEntityType.Builder.of(me.moonscenty.farmerselation.block.entity.ServingPlateBlockEntity::new, ModBlocks.SERVING_PLATE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SeasoningShelfBlockEntity>> SEASONING_SHELF =
            BLOCK_ENTITY_TYPES.register("seasoning_shelf",
                    () -> BlockEntityType.Builder.of(SeasoningShelfBlockEntity::new, ModBlocks.SEASONING_SHELF.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WineRackBlockEntity>> WINE_RACK =
            BLOCK_ENTITY_TYPES.register("wine_rack",
                    () -> BlockEntityType.Builder.of(WineRackBlockEntity::new, ModBlocks.WINE_RACK.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
