package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.advancement.WineGradePredicate;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 발전과제·조건에 쓰는 아이템 조건 종류. */
public final class ModItemSubPredicates {
    public static final DeferredRegister<ItemSubPredicate.Type<?>> ITEM_SUB_PREDICATES =
            DeferredRegister.create(Registries.ITEM_SUB_PREDICATE_TYPE, FarmersElation.MOD_ID);

    /** 숙성일이 어느 등급 이상인 와인. */
    public static final DeferredHolder<ItemSubPredicate.Type<?>, ItemSubPredicate.Type<WineGradePredicate>> WINE_GRADE =
            ITEM_SUB_PREDICATES.register("wine_grade", () -> new ItemSubPredicate.Type<>(WineGradePredicate.CODEC));

    private ModItemSubPredicates() {
    }

    public static void register(IEventBus bus) {
        ITEM_SUB_PREDICATES.register(bus);
    }
}
