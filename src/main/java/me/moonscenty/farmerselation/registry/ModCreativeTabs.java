package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.GrapeCuttingItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FarmersElation.MOD_ID);

    /** 모드에 등록된 모든 아이템을 등록 순서대로 보여주는 기본 탭. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + FarmersElation.MOD_ID))
                    .icon(() -> ModItems.GARLIC.get().getDefaultInstance())
                    .displayItems((parameters, output) -> ModItems.ITEMS.getEntries().forEach(item -> {
                        // 포도 음료는 품종마다 한 병씩 (품종 없는 것은 넣지 않는다). 숙성 와인은 일반 등급으로.
                        if (item.get() instanceof GrapeDrinkItem) {
                            ModBlocks.GRAPE_VINES.forEach(vine -> {
                                ItemStack drink = GrapeDrinkItem.of(item.get(), vine.get().getGrape());
                                if (item.get() instanceof AgedWineItem) {  // 숙성·병입 와인
                                    drink.set(ModDataComponents.WINE_AGE.get(), WineGrade.COMMON.ticks());
                                }
                                output.accept(drink);
                            });
                        } else if (item.get() instanceof GrapeCuttingItem) {
                            // 삽목도 품종마다 하나씩.
                            ModBlocks.GRAPE_VINES.forEach(vine -> output.accept(GrapeCuttingItem.of(vine.get().getGrape())));
                        } else {
                            output.accept(item.get());
                        }
                    }))
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
