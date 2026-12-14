package me.moonscenty.farmerselation.client;

import me.moonscenty.farmerselation.FarmersElation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** 클라이언트 전용 진입점. 전용 서버에서는 로드되지 않는다. */
@Mod(value = FarmersElation.MOD_ID, dist = Dist.CLIENT)
public final class FarmersElationClient {
    public FarmersElationClient(ModContainer container) {
        // 모드 목록 > Farmer's Elation > 설정 버튼으로 여는 설정 화면
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
