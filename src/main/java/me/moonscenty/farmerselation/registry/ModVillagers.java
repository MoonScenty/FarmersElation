package me.moonscenty.farmerselation.registry;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 주민 직업 (설계 문서 12.7, 12.8). 와인 양조사는 숙성통 여섯 종(참나무, 자작나무, 짙은 참나무, 진홍, 뒤틀린, 수정)을,
 * 요리사는 화덕을 일터로 쓴다. 일터 태그(minecraft:acquirable_job_site)에 들어 있어야 무직 주민이 일터를 찾아가 직업을 얻는다.
 */
public final class ModVillagers {
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, FarmersElation.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, FarmersElation.MOD_ID);

    /** 와인 양조사 일터: 숙성통 여섯 종의 모든 상태. 일터 하나에 주민 하나, 바닐라 일터와 같다. */
    public static final DeferredHolder<PoiType, PoiType> VINTNER_POI = POI_TYPES.register("vintner",
            () -> new PoiType(agingBarrelStates(), 1, 1));

    /** 와인 양조사. 일할 때 통 여는 소리를 낸다. */
    public static final DeferredHolder<VillagerProfession, VillagerProfession> VINTNER = PROFESSIONS.register("vintner",
            () -> new VillagerProfession("vintner", poi -> poi.is(VINTNER_POI.getKey()), poi -> poi.is(VINTNER_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.BARREL_OPEN));

    /** 요리사 일터: 화덕의 모든 상태 (불 켜짐·꺼짐, 네 방향). */
    public static final DeferredHolder<PoiType, PoiType> CHEF_POI = POI_TYPES.register("chef",
            () -> new PoiType(Set.copyOf(ModBlocks.BAKING_OVEN.get().getStateDefinition().getPossibleStates()), 1, 1));

    /** 요리사. 일할 때 훈연기처럼 지글거리는 소리를 낸다. */
    public static final DeferredHolder<VillagerProfession, VillagerProfession> CHEF = PROFESSIONS.register("chef",
            () -> new VillagerProfession("chef", poi -> poi.is(CHEF_POI.getKey()), poi -> poi.is(CHEF_POI.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_BUTCHER));

    /** 허수아비 자리 (아랫칸). 일터가 아니라 둘레의 밭을 지킬 때 찾는 데만 쓴다 ({@link me.moonscenty.farmerselation.block.ScarecrowBlock}). */
    public static final DeferredHolder<PoiType, PoiType> SCARECROW_POI = POI_TYPES.register("scarecrow",
            () -> new PoiType(ModBlocks.SCARECROW.get().getStateDefinition().getPossibleStates().stream()
                    .filter(state -> state.getValue(me.moonscenty.farmerselation.block.ScarecrowBlock.HALF)
                            == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                    .collect(Collectors.toUnmodifiableSet()), 0, 1));

    private ModVillagers() {
    }

    private static Set<BlockState> agingBarrelStates() {
        return Stream.<Block>of(ModBlocks.OAK_AGING_BARREL.get(), ModBlocks.BIRCH_AGING_BARREL.get(), ModBlocks.DARK_OAK_AGING_BARREL.get(),
                        ModBlocks.CRIMSON_AGING_BARREL.get(), ModBlocks.WARPED_AGING_BARREL.get(), ModBlocks.CRYSTAL_AGING_BARREL.get())
                .flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
                .collect(Collectors.toUnmodifiableSet());
    }

    public static void register(IEventBus bus) {
        POI_TYPES.register(bus);
        PROFESSIONS.register(bus);
    }
}
