package me.moonscenty.farmerselation.compat.jade;

import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.BottlingStationBlock;
import me.moonscenty.farmerselation.block.GrapeBasketBlock;
import me.moonscenty.farmerselation.block.WineCoolerBlock;
import me.moonscenty.farmerselation.block.WineGlassBlock;
import me.moonscenty.farmerselation.block.WineRackBlock;
import me.moonscenty.farmerselation.block.YeastCultivatorBlock;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.block.FermentationVatBlock;
import me.moonscenty.farmerselation.block.FoodPressBlock;
import me.moonscenty.farmerselation.block.KneadingBoardBlock;
import me.moonscenty.farmerselation.block.MillstoneBlock;
import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.block.AgingBarrelBlock;
import me.moonscenty.farmerselation.block.SteamerBlock;
import me.moonscenty.farmerselation.block.DryingRackBlock;
import me.moonscenty.farmerselation.block.FermentationJarBlock;
import me.moonscenty.farmerselation.block.GrillBlock;
import me.moonscenty.farmerselation.block.RotisserieBlock;
import me.moonscenty.farmerselation.block.SmokehouseBlock;
import me.moonscenty.farmerselation.block.AgingRackBlock;
import me.moonscenty.farmerselation.block.PreservingJarBlock;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.block.ButterChurnBlock;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.block.entity.SteamerBlockEntity;
import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
import me.moonscenty.farmerselation.block.entity.RotisserieBlockEntity;
import me.moonscenty.farmerselation.block.entity.SmokehouseBlockEntity;
import me.moonscenty.farmerselation.block.entity.AgingRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.PreservingJarBlockEntity;
import me.moonscenty.farmerselation.block.entity.PastaMakerBlockEntity;
import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import java.util.List;

import me.moonscenty.farmerselation.block.DimensionStemBlock;
import me.moonscenty.farmerselation.block.EndFruitLeavesBlock;
import me.moonscenty.farmerselation.block.EndSaplingBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.SoilBoundCropBlock;
import me.moonscenty.farmerselation.block.SoilBoundTallCropBlock;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade 연동. Jade가 @WailaPlugin을 찾아 불러 주므로, Jade가 없으면 이 패키지의 클래스는 아예 로드되지 않는다.
 */
@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MillstoneProvider.INSTANCE, MillstoneBlockEntity.class);
        registration.registerBlockDataProvider(KneadingBoardProvider.INSTANCE, KneadingBoardBlockEntity.class);
        registration.registerBlockDataProvider(BakingOvenProvider.INSTANCE, BakingOvenBlockEntity.class);
        registration.registerBlockDataProvider(SteamerProvider.INSTANCE, SteamerBlockEntity.class);
        registration.registerBlockDataProvider(DryingRackProvider.INSTANCE, DryingRackBlockEntity.class);
        registration.registerBlockDataProvider(FermentationJarProvider.INSTANCE, FermentationJarBlockEntity.class);
        registration.registerBlockDataProvider(GrillProvider.INSTANCE, GrillBlockEntity.class);
        registration.registerBlockDataProvider(SmokehouseProvider.INSTANCE, SmokehouseBlockEntity.class);
        registration.registerBlockDataProvider(RotisserieProvider.INSTANCE, RotisserieBlockEntity.class);
        registration.registerBlockDataProvider(ButterChurnProvider.INSTANCE, ButterChurnBlockEntity.class);
        registration.registerBlockDataProvider(CheeseStationProvider.INSTANCE, CheeseStationBlockEntity.class);
        registration.registerBlockDataProvider(AgingRackProvider.INSTANCE, AgingRackBlockEntity.class);
        registration.registerBlockDataProvider(PreservingJarProvider.INSTANCE, PreservingJarBlockEntity.class);
        registration.registerBlockDataProvider(PastaMakerProvider.INSTANCE, PastaMakerBlockEntity.class);
        registration.registerBlockDataProvider(MortarProvider.INSTANCE, MortarBlockEntity.class);
        registration.registerBlockDataProvider(FoodPressProvider.INSTANCE, FoodPressBlockEntity.class);
        registration.registerBlockDataProvider(DeepFryerProvider.INSTANCE, DeepFryerBlockEntity.class);
        registration.registerBlockDataProvider(FermentationVatProvider.INSTANCE, FermentationVatBlockEntity.class);
        registration.registerBlockDataProvider(AgingBarrelProvider.INSTANCE, AgingBarrelBlockEntity.class);
        registration.registerBlockDataProvider(BottlingStationProvider.INSTANCE, BottlingStationBlockEntity.class);
        registration.registerBlockDataProvider(WineRackProvider.INSTANCE, WineRackBlockEntity.class);
        registration.registerBlockDataProvider(WineGlassProvider.INSTANCE, WineGlassBlockEntity.class);
        registration.registerBlockDataProvider(BeerMugProvider.INSTANCE, me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity.class);
        registration.registerBlockDataProvider(WineCoolerProvider.INSTANCE, WineCoolerBlockEntity.class);
        registration.registerBlockDataProvider(GrapeBasketProvider.INSTANCE, GrapeBasketBlockEntity.class);
        registration.registerBlockDataProvider(YeastCultivatorProvider.INSTANCE, YeastCultivatorBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MillstoneProvider.INSTANCE, MillstoneBlock.class);
        registration.registerBlockComponent(KneadingBoardProvider.INSTANCE, KneadingBoardBlock.class);
        registration.registerBlockComponent(BakingOvenProvider.INSTANCE, BakingOvenBlock.class);
        registration.registerBlockComponent(SteamerProvider.INSTANCE, SteamerBlock.class);
        registration.registerBlockComponent(DryingRackProvider.INSTANCE, DryingRackBlock.class);
        registration.registerBlockComponent(FermentationJarProvider.INSTANCE, FermentationJarBlock.class);
        registration.registerBlockComponent(GrillProvider.INSTANCE, GrillBlock.class);
        registration.registerBlockComponent(SmokehouseProvider.INSTANCE, SmokehouseBlock.class);
        registration.registerBlockComponent(RotisserieProvider.INSTANCE, RotisserieBlock.class);
        registration.registerBlockComponent(ButterChurnProvider.INSTANCE, ButterChurnBlock.class);
        registration.registerBlockComponent(CheeseStationProvider.INSTANCE, CheeseStationBlock.class);
        registration.registerBlockComponent(AgingRackProvider.INSTANCE, AgingRackBlock.class);
        registration.registerBlockComponent(PreservingJarProvider.INSTANCE, PreservingJarBlock.class);
        registration.registerBlockComponent(PastaMakerProvider.INSTANCE, PastaMakerBlock.class);
        registration.registerBlockComponent(MortarProvider.INSTANCE, MortarBlock.class);
        registration.registerBlockComponent(FoodPressProvider.INSTANCE, FoodPressBlock.class);
        registration.registerBlockComponent(DeepFryerProvider.INSTANCE, DeepFryerBlock.class);
        registration.registerBlockComponent(FermentationVatProvider.INSTANCE, FermentationVatBlock.class);
        registration.registerBlockComponent(AgingBarrelProvider.INSTANCE, AgingBarrelBlock.class);
        registration.registerBlockComponent(BottlingStationProvider.INSTANCE, BottlingStationBlock.class);
        registration.registerBlockComponent(WineRackProvider.INSTANCE, WineRackBlock.class);
        registration.registerBlockComponent(WineGlassProvider.INSTANCE, WineGlassBlock.class);
        registration.registerBlockComponent(BeerMugProvider.INSTANCE, me.moonscenty.farmerselation.block.BeerMugBlock.class);
        registration.registerBlockComponent(WineCoolerProvider.INSTANCE, WineCoolerBlock.class);
        registration.registerBlockComponent(GrapeBasketProvider.INSTANCE, GrapeBasketBlock.class);
        registration.registerBlockComponent(SaplingPotProvider.INSTANCE, me.moonscenty.farmerselation.block.SaplingPotBlock.class);
        registration.registerBlockComponent(YeastCultivatorProvider.INSTANCE, YeastCultivatorBlock.class);
        // 차원 작물(땅 작물·2칸 작물·줄기·포도·엔드 묘목·엔드 열매 잎)의 성장 조건.
        for (Class<? extends Block> crop : List.of(SoilBoundCropBlock.class, SoilBoundTallCropBlock.class,
                DimensionStemBlock.class, GrapeVineBlock.class, EndSaplingBlock.class, EndFruitLeavesBlock.class)) {
            registration.registerBlockComponent(CropGrowthProvider.INSTANCE, crop);
        }
    }
}
