package me.moonscenty.farmerselation.registry;

import me.moonscenty.farmerselation.item.PouchContents;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.item.GrapeBasketContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 아이템 데이터 컴포넌트. */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FarmersElation.MOD_ID);

    /**
     * 포도 품종 (설계 문서 5.4: 과즙은 품종 정보를 갖는다). 값은 그 품종의 포도 아이템이다
     * (예: {@code "farmerselation:grape": "farmerselation:red_grape"}). 포도즙에서 시작해 와인까지 이어 간다.
     */
    public static final Supplier<DataComponentType<Item>> GRAPE = COMPONENTS.registerComponentType("grape",
            builder -> builder.persistent(BuiltInRegistries.ITEM.byNameCodec())
                    .networkSynchronized(ByteBufCodecs.registry(Registries.ITEM)));

    /**
     * 와인의 누적 숙성 틱 (설계 문서 5.5). 숙성통에서 보낸 게임 시간이 쌓이고, 꺼내도 그대로 남아
     * 다시 넣으면 이어서 익는다. 등급은 이 값에서 정해진다 ({@link me.moonscenty.farmerselation.item.WineGrade}).
     */
    public static final Supplier<DataComponentType<Long>> WINE_AGE = COMPONENTS.registerComponentType("wine_age",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /**
     * 병에 남은 잔 수. 병입 와인은 두 잔 분량이고, 와인잔에 한 잔 따르면 1이 된다.
     * 없으면 가득 찬 병이다 ({@link me.moonscenty.farmerselation.item.AgedWineItem#servings(net.minecraft.world.item.ItemStack)}).
     */
    public static final Supplier<DataComponentType<Integer>> SERVINGS = COMPONENTS.registerComponentType("servings",
            builder -> builder.persistent(Codec.intRange(1, 64)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** 와인 냉각통에서 차갑게 식힌 와인 (설계 문서 5.3: 냉각 와인). 잔에 따라도 이어진다. */
    public static final Supplier<DataComponentType<Unit>> CHILLED = COMPONENTS.registerComponentType("chilled",
            builder -> builder.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));

    /**
     * 와인을 마지막으로 익힌 숙성통의 나무 (설계 문서 5.3: 나무마다 다른 풍미). 숙성통에서 떠낼 때 붙고,
     * 병입·잔에 따라도 이어진다. 없으면 오크로 친다 ({@link me.moonscenty.farmerselation.item.BarrelWood}).
     */
    public static final Supplier<DataComponentType<BarrelWood>> BARREL_WOOD = COMPONENTS.registerComponentType("barrel_wood",
            builder -> builder.persistent(BarrelWood.CODEC).networkSynchronized(BarrelWood.STREAM_CODEC));

    /** 포도 바구니에 담긴 포도 (품종과 개수). 바구니 아이템에 붙어 담긴 채로 옮긴다. */
    public static final Supplier<DataComponentType<GrapeBasketContents>> GRAPE_BASKET_CONTENTS =
            COMPONENTS.registerComponentType("grape_basket_contents",
                    builder -> builder.persistent(GrapeBasketContents.CODEC).networkSynchronized(GrapeBasketContents.STREAM_CODEC));

    /** 종자 주머니에 든 씨앗 (종류와 개수). */
    public static final Supplier<DataComponentType<PouchContents>> SEED_POUCH_CONTENTS =
            COMPONENTS.registerComponentType("seed_pouch_contents",
                    builder -> builder.persistent(PouchContents.codec("seed")).networkSynchronized(PouchContents.STREAM_CODEC));
    /** 비료 주머니에 든 비료 (종류와 개수). */
    public static final Supplier<DataComponentType<PouchContents>> FERTILIZER_POUCH_CONTENTS =
            COMPONENTS.registerComponentType("fertilizer_pouch_contents",
                    builder -> builder.persistent(PouchContents.codec("fertilizer")).networkSynchronized(PouchContents.STREAM_CODEC));

    private ModDataComponents() {
    }

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }
}
