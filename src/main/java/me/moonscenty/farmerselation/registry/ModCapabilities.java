package me.moonscenty.farmerselation.registry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

/** 장비를 호퍼·파이프와 잇는다 (설계 문서 T-15). 위·옆은 넣기, 아래는 결과물 꺼내기. */
public final class ModCapabilities {
    private ModCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        var item = Capabilities.ItemHandler.BLOCK;
        event.registerBlockEntity(item, ModBlockEntities.MILLSTONE.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.MORTAR.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.STEAMER.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.DEEP_FRYER.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.FOOD_PRESS.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.KNEADING_BOARD.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.DRYING_RACK.get(), (be, side) -> be.automation(side));
        // 양조: 발효통은 병 수를 맞춰 붓고 따르고, 숙성통은 붓기만 한다 (언제 떠낼지는 사람이 정한다).
        event.registerBlockEntity(item, ModBlockEntities.FERMENTATION_VAT.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.AGING_BARREL.get(), (be, side) -> be.automation(side));
        // 화덕은 바닐라 화로 칸 규칙(위: 굽는 칸, 옆: 아궁이, 아래: 결과·빈 양동이)을 파이프에도 그대로 보인다.
        event.registerBlockEntity(item, ModBlockEntities.BAKING_OVEN.get(),
                (be, side) -> side == null ? new InvWrapper(be) : new SidedInvWrapper(be, side));
    }
}
