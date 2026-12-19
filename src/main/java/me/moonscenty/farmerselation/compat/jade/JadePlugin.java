package me.moonscenty.farmerselation.compat.jade;

import java.util.List;

import me.moonscenty.farmerselation.block.DimensionStemBlock;
import me.moonscenty.farmerselation.block.EndFruitLeavesBlock;
import me.moonscenty.farmerselation.block.EndSaplingBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.block.SaplingPotBlock;
import me.moonscenty.farmerselation.block.SoilBoundCropBlock;
import me.moonscenty.farmerselation.block.SoilBoundTallCropBlock;
import me.moonscenty.farmerselation.compat.info.MachineInfos;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.view.HideThingsExtensionProvider;

/**
 * Jade 연동. Jade가 @WailaPlugin을 찾아 불러 주므로, Jade가 없으면 이 패키지의 클래스는 아예 로드되지 않는다.
 * 장비를 더할 때는 {@link MachineInfos}에만 적으면 된다.
 */
@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        for (MachineInfos.Entry machine : MachineInfos.ALL) {
            Class<?> target = machine.entityClass() == null ? machine.blockClass() : machine.entityClass();
            registration.registerBlockDataProvider(new MachineProvider(machine), target);
            // Jade가 호퍼 연결 칸을 보고 그리는 내용물은 끈다. 같은 것이 두 번 보인다.
            registration.registerItemStorage(HideThingsExtensionProvider.instance(), target);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (MachineInfos.Entry machine : MachineInfos.ALL) {
            registration.registerBlockComponent(new MachineProvider(machine), machine.blockClass());
        }
        registration.registerBlockComponent(SaplingPotProvider.INSTANCE, SaplingPotBlock.class);
        // 차원 작물(땅 작물·2칸 작물·줄기·포도·엔드 묘목·엔드 열매 잎)의 성장 조건.
        for (Class<? extends Block> crop : List.of(SoilBoundCropBlock.class, SoilBoundTallCropBlock.class,
                DimensionStemBlock.class, GrapeVineBlock.class, EndSaplingBlock.class, EndFruitLeavesBlock.class)) {
            registration.registerBlockComponent(CropGrowthProvider.INSTANCE, crop);
        }
    }
}
