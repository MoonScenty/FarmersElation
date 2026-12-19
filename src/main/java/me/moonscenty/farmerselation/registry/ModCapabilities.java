package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.block.EnderHiveBlock;
import me.moonscenty.farmerselation.block.entity.AutomationItemHandler;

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
        // 비료 살포기: 위·옆에서 비료를 채운다. 꺼내지는 않는다 (뿌려서 쓴다).
        event.registerBlockEntity(item, ModBlockEntities.FERTILIZER_SPREADER.get(),
                (be, side) -> AutomationItemHandler.of(be.getInventory(), side, slot -> true, slot -> false));
        // 퇴비 상자: 위·옆에서 퇴비거리를 넣고, 아래로 다 삭은 유기 퇴비를 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.COMPOST_BIN.get(), (be, side) -> be.automation(side));
        // 조미료 선반: 위·옆에서 채우고 아래로 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.SEASONING_SHELF.get(), (be, side) -> be.automation(side));
        // 서빙 접시: 위·옆에서 차리고 아래로 치운다.
        event.registerBlockEntity(item, ModBlockEntities.SERVING_PLATE.get(), (be, side) -> be.automation(side));
        // 농산물 바구니: 위·옆에서 채우고 아래로 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.PRODUCE_BASKET.get(), (be, side) -> be.automation(side));
        // 발효 항아리: 위·옆에서 버무린 재료를 넣고, 아래로 다 익은 김치·깍두기를 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.FERMENTATION_JAR.get(), (be, side) -> be.automation(side));
        // 석쇠: 위·옆에서 구울 재료와 숯을 넣고, 아래로 다 구운 것만 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.GRILL.get(), (be, side) -> be.automation(side));
        // 훈연실: 위·옆에서 재료를 걸고, 옆으로 다 훈연된 것만 꺼낸다 (아래는 모닥불 자리).
        event.registerBlockEntity(item, ModBlockEntities.SMOKEHOUSE.get(), (be, side) -> be.automation(side));
        // 회전식 구이대: 위·옆에서 재료를 꽂고, 옆으로 다 구워진 것만 꺼낸다 (아래는 열원 자리).
        event.registerBlockEntity(item, ModBlockEntities.ROTISSERIE.get(), (be, side) -> be.automation(side));
        // 버터 제조기·치즈 제조대: 위·옆으로 우유 양동이(치즈 제조대는 응고제도)를 붓고, 아래로 결과와 빈 그릇을 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.BUTTER_CHURN.get(), (be, side) -> be.automation(side));
        event.registerBlockEntity(item, ModBlockEntities.CHEESE_STATION.get(), (be, side) -> be.automation(side));
        // 숙성 선반: 위·옆으로 숙성할 것을 올리고, 아래로 다 숙성된 것만 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.AGING_RACK.get(), (be, side) -> be.automation(side));
        // 제면기: 위·옆으로 반죽을 넣고, 아래로 나온 면을 꺼낸다 (손잡이는 손으로 돌린다).
        event.registerBlockEntity(item, ModBlockEntities.PASTA_MAKER.get(), (be, side) -> be.automation(side));
        // 보존용 항아리: 위·옆으로 과일·설탕·유리병을 넣고, 아래로 떠낸 잼을 꺼낸다.
        event.registerBlockEntity(item, ModBlockEntities.PRESERVING_JAR.get(), (be, side) -> be.automation(side));
        // 엔더 벌통: 블록 엔티티 없이 블록 상태로. 위·옆으로 유리병을 걸고, 아래로 다 담긴 별빛 꿀만 꺼낸다.
        event.registerBlock(item, (level, pos, state, be, side) -> EnderHiveBlock.automation(level, pos, side),
                ModBlocks.ENDER_HIVE.get());
        // 화덕은 바닐라 화로 칸 규칙(위: 굽는 칸, 옆: 아궁이, 아래: 결과·빈 양동이)을 파이프에도 그대로 보인다.
        event.registerBlockEntity(item, ModBlockEntities.BAKING_OVEN.get(),
                (be, side) -> side == null ? new InvWrapper(be) : new SidedInvWrapper(be, side));
    }
}
