package me.moonscenty.farmerselation.compat.info;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

import me.moonscenty.farmerselation.block.*;
import me.moonscenty.farmerselation.block.entity.*;
import me.moonscenty.farmerselation.compat.info.MachineInfo.Builder;
import me.moonscenty.farmerselation.compat.info.MachineInfo.Detail;
import me.moonscenty.farmerselation.compat.info.MachineInfo.Label;
import me.moonscenty.farmerselation.compat.info.MachineInfo.Stopped;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.item.WineGrade;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 장비마다 정보 창에 보일 것. 서버에서 만들어 바라보는 사람에게 보낸다.
 * Jade를 쓰지 않으므로 Jade 없이도 게임 테스트로 확인할 수 있다.
 */
public final class MachineInfos {
    /** 이 목록에 있는 블록은 Jade가 호퍼 연결 칸을 보고 따로 그리는 내용물 표시를 끈다 (같은 것이 두 번 보인다). */
    public static final List<Entry> ALL = new ArrayList<>();

    /**
     * @param id          Jade 설정 항목 이름 (config.jade.plugin_farmerselation.이름)
     * @param entityClass 블록 엔티티. 블록 상태만 쓰는 블록이면 null
     */
    public record Entry(String id, Class<? extends Block> blockClass, @Nullable Class<? extends BlockEntity> entityClass,
                        Describer describer) {
        public MachineInfo describe(Level level, BlockPos pos, BlockState state, @Nullable BlockEntity entity) {
            Builder info = new Builder();
            describer.describe(info, level, pos, state, entity);
            return info.build();
        }
    }

    @FunctionalInterface
    public interface Describer {
        void describe(Builder info, Level level, BlockPos pos, BlockState state, @Nullable BlockEntity entity);
    }

    @FunctionalInterface
    private interface Machine<T extends BlockEntity> {
        void describe(Builder info, T machine, Level level, BlockPos pos);
    }

    private static <T extends BlockEntity> void add(String id, Class<? extends Block> block, Class<T> type, Machine<T> machine) {
        ALL.add(new Entry(id, block, type, (info, level, pos, state, entity) -> {
            if (type.isInstance(entity)) {
                machine.describe(info, type.cast(entity), level, pos);
            }
        }));
    }

    private static List<ItemStack> slots(int count, IntFunction<ItemStack> get) {
        return IntStream.range(0, count).mapToObj(get).toList();
    }

    /** 칸마다 한 줄. 아직 덜 된 칸이 있으면 true. */
    private static boolean cooking(Builder info, int count, IntFunction<ItemStack> get, java.util.function.IntPredicate done,
                                   IntFunction<Float> ratio) {
        boolean cooking = false;
        for (int slot = 0; slot < count; slot++) {
            ItemStack stack = get.apply(slot);
            info.slot(stack, done.test(slot), ratio.apply(slot));
            cooking |= !stack.isEmpty() && !done.test(slot);
        }
        return cooking;
    }

    /** 남은 불 시간. 꺼져 있으면 보이지 않는다. */
    private static void fire(Builder info, int ticks) {
        if (ticks > 0) {
            info.detail(Detail.FIRE, (ticks + 19) / 20);
        }
    }

    static {
        // 재료를 넣으면 결과가 나오는 장비
        add("millstone", MillstoneBlock.class, MillstoneBlockEntity.class, (info, m, level, pos) ->
                info.process(List.of(m.getInput()), m.getOutput(), m.getProgressRatio(), !m.getInput().isEmpty()));
        add("kneading_board", KneadingBoardBlock.class, KneadingBoardBlockEntity.class, (info, m, level, pos) ->
                info.steps(slots(KneadingBoardBlockEntity.SLOTS, m::getIngredient), m.getOutput(), m.getProgress(), m.getRequiredKneads()));
        add("mortar", MortarBlock.class, MortarBlockEntity.class, (info, m, level, pos) ->
                info.steps(List.of(m.getInput()), m.getOutput(), m.getProgress(), m.getRequiredPounds()));
        add("food_press", FoodPressBlock.class, FoodPressBlockEntity.class, (info, m, level, pos) ->
                info.steps(List.of(m.getInput(), m.getContainer()), m.getOutput(), m.getProgress(), m.getRequiredTurns())
                        .stoppedIf(m.isMissingContainer(), Stopped.NO_CONTAINER));
        add("pasta_maker", PastaMakerBlock.class, PastaMakerBlockEntity.class, (info, m, level, pos) ->
                info.steps(List.of(m.getInput()), m.getOutput(), m.getCranks(), m.getRequiredCranks())
                        .detail(Detail.CUTTER, Component.translatable("jei.farmerselation.pasta_making.cutter."
                                + m.getBlockState().getValue(PastaMakerBlock.CUTTER).getSerializedName())));
        add("butter_churn", ButterChurnBlock.class, ButterChurnBlockEntity.class, (info, m, level, pos) ->
                info.steps(m.hasMilk() ? List.of(new ItemStack(Items.MILK_BUCKET)) : List.of(), m.getButter(),
                        m.getChurns(), m.hasMilk() ? ButterChurnBlockEntity.CHURNS : 0)
                        .leftover(m.getBuckets(), ButterChurnBlockEntity.MAX_STACK));
        add("cheese_station", CheeseStationBlock.class, CheeseStationBlockEntity.class, (info, m, level, pos) -> {
            boolean milk = m.contents() == CheeseStationBlock.Contents.MILK;
            info.process(milk ? List.of(new ItemStack(Items.MILK_BUCKET)) : List.of(),
                    m.contents() == CheeseStationBlock.Contents.CURD ? new ItemStack(ModItems.FRESH_CHEESE_WHEEL.get()) : ItemStack.EMPTY,
                    m.getProgressRatio(), milk)
                    .leftover(m.getBuckets(), CheeseStationBlockEntity.MAX_STACK)
                    .leftover(m.getEmptyBottles(), CheeseStationBlockEntity.MAX_STACK)
                    .stoppedIf(milk && !m.isCoagulated(), Stopped.NO_COAGULANT);
        });
        add("baking_oven", BakingOvenBlock.class, BakingOvenBlockEntity.class, (info, m, level, pos) -> {
            ItemStack input = m.getItem(BakingOvenBlockEntity.INPUT);
            ItemStack fuel = m.getItem(BakingOvenBlockEntity.FUEL);
            info.process(List.of(input), m.getItem(BakingOvenBlockEntity.RESULT), m.getCookingRatio(), !input.isEmpty())
                    .gauge(Label.FUEL, fuel.getCount(), fuel.isEmpty() ? 64 : fuel.getMaxStackSize());
            fire(info, m.getRemainingBurnTicks());
            info.stoppedIf(!input.isEmpty() && fuel.isEmpty() && m.getRemainingBurnTicks() <= 0, Stopped.NO_FUEL);
        });
        add("steamer", SteamerBlock.class, SteamerBlockEntity.class, (info, m, level, pos) -> {
            boolean working = !m.getInput().isEmpty();
            info.process(List.of(m.getInput()), m.getOutput(), m.getProgressRatio(), working)
                    .gauge(Label.WATER, m.getWater(), SteamerBlockEntity.MAX_WATER)
                    .stoppedIf(working && !m.isHeated(level, pos), Stopped.NO_HEAT)
                    .stoppedIf(working && m.getWater() <= 0, Stopped.NO_WATER);
        });
        add("deep_fryer", DeepFryerBlock.class, DeepFryerBlockEntity.class, (info, m, level, pos) -> {
            boolean working = !m.getInput().isEmpty();
            info.process(List.of(m.getInput()), m.getOutput(), m.getProgressRatio(), working)
                    .gauge(Label.OIL, m.getOil(), DeepFryerBlockEntity.MAX_OIL)
                    .stoppedIf(working && !m.isHeated(level, pos), Stopped.NO_HEAT)
                    .stoppedIf(m.isMissingOil(), Stopped.NO_OIL);
        });
        add("fermentation_jar", FermentationJarBlock.class, FermentationJarBlockEntity.class, (info, m, level, pos) ->
                info.process(List.of(m.getInput()), m.getOutput(), m.getProgressRatio(), !m.getInput().isEmpty()));
        add("preserving_jar", PreservingJarBlock.class, PreservingJarBlockEntity.class, (info, m, level, pos) -> {
            ItemStack jam = m.getServings() > 0 ? m.getJam().copyWithCount(m.getServings()) : m.getBottledJam();
            boolean filling = !m.isSealed() && m.getServings() == 0 && (m.hasSugar() || !m.getFruit().isEmpty());
            info.process(List.of(m.getFruit(), m.hasSugar() ? new ItemStack(Items.SUGAR) : ItemStack.EMPTY), jam,
                            m.getProgressRatio(), m.isSealed())
                    .leftover(m.getServings() > 0 ? m.getBottledJam() : ItemStack.EMPTY, m.getBottledJam().getMaxStackSize())
                    .leftover(m.getEmptyBottles(), PreservingJarBlockEntity.MAX_BOTTLES)
                    .stoppedIf(filling && m.getFruit().getCount() < PreservingRecipe.FRUITS, Stopped.FEW_FRUITS)
                    .stoppedIf(filling && !m.hasSugar(), Stopped.NO_SUGAR);
        });
        add("fermentation_vat", FermentationVatBlock.class, FermentationVatBlockEntity.class, (info, m, level, pos) -> {
            boolean finished = m.hasFinishedLiquid();
            info.process(finished ? List.of(m.getStarter()) : List.of(m.getLiquid(), m.getStarter()),
                            finished ? m.getLiquid() : ItemStack.EMPTY, m.getProgressRatio(), !finished && !m.getLiquid().isEmpty())
                    .leftover(new ItemStack(Items.GLASS_BOTTLE, m.getEmptyBottles()), FermentationVatBlockEntity.MAX_EMPTY_BOTTLES)
                    .gauge(Label.BOTTLES, m.getLiquid().getCount(), FermentationVatBlockEntity.MAX_BOTTLES)
                    .stoppedIf(m.isMissingStarter(), Stopped.NO_STARTER);
        });
        add("yeast_cultivator", YeastCultivatorBlock.class, YeastCultivatorBlockEntity.class, (info, m, level, pos) -> {
            if (m.isSeeded()) {
                info.process(List.of(new ItemStack(Items.SUGAR, m.getSugar())), new ItemStack(ModItems.YEAST.get(), m.getYeast()),
                                m.getProgress() / (float) YeastCultivatorBlockEntity.TICKS_PER_YEAST, m.getYeast() < YeastCultivatorBlockEntity.MAX)
                        .stoppedIf(m.getSugar() == 0 && m.getYeast() < YeastCultivatorBlockEntity.MAX, Stopped.NO_SUGAR);
            }
            info.gauge(Label.YEAST, m.getYeast(), YeastCultivatorBlockEntity.MAX)
                    .gauge(Label.SUGAR, m.getSugar(), YeastCultivatorBlockEntity.MAX);
        });
        add("compost_bin", CompostBinBlock.class, CompostBinBlockEntity.class, (info, m, level, pos) -> {
            boolean rotting = m.getAmount() > 0 && m.getOutput().isEmpty();
            info.process(List.of(), m.getOutput(), m.getProgressRatio(), rotting)
                    .detail(Detail.COMPOST, m.getAmount() * 100 / CompostBinBlockEntity.CAPACITY);
        });
        ALL.add(new Entry("ender_hive", EnderHiveBlock.class, null, (info, level, pos, state, entity) ->
                info.process(List.of(new ItemStack(Items.GLASS_BOTTLE, state.getValue(EnderHiveBlock.BOTTLES))),
                                new ItemStack(ModItems.STARLIGHT_HONEY_BOTTLE.get(), state.getValue(EnderHiveBlock.FILLED)), 0.0F, false)
                        .notEmptyIf(EnderHiveBlock.stored(state) > 0)
                        .gauge(Label.HONEY, EnderHiveBlock.stored(state), EnderHiveBlock.MAX)
                        .stoppedIf(state.getValue(EnderHiveBlock.HONEY) > 0, Stopped.NO_GLASS_BOTTLE)));

        // 칸마다 따로 익는 장비
        add("drying_rack", DryingRackBlock.class, DryingRackBlockEntity.class, (info, m, level, pos) ->
                info.stoppedIf(cooking(info, DryingRackBlockEntity.SLOTS, m::getItem, m::isDried, m::getProgressRatio) && !m.canDry(),
                        Stopped.RAIN));
        add("aging_rack", AgingRackBlock.class, AgingRackBlockEntity.class, (info, m, level, pos) ->
                cooking(info, AgingRackBlockEntity.SLOTS, m::getItem, m::isDone, m::getProgressRatio));
        add("smokehouse", SmokehouseBlock.class, SmokehouseBlockEntity.class, (info, m, level, pos) ->
                info.stoppedIf(cooking(info, SmokehouseBlockEntity.SLOTS, m::getItem, m::isDone, m::getProgressRatio)
                        && !SmokehouseBlockEntity.isSmoked(level, pos), Stopped.NO_CAMPFIRE));
        add("rotisserie", RotisserieBlock.class, RotisserieBlockEntity.class, (info, m, level, pos) ->
                info.stoppedIf(cooking(info, RotisserieBlockEntity.SLOTS, m::getItem, m::isDone, m::getProgressRatio)
                        && !m.isHeated(level, pos), Stopped.NO_HEAT));
        add("grill", GrillBlock.class, GrillBlockEntity.class, (info, m, level, pos) -> {
            boolean unlit = cooking(info, GrillBlockEntity.SLOTS, m::getItem, m::isDone, m::getProgressRatio)
                    && !m.getBlockState().getValue(GrillBlock.LIT);
            info.gauge(Label.FUEL, m.getFuel().getCount(), GrillBlockEntity.MAX_FUEL);
            fire(info, m.getBurnTime());
            info.stoppedIf(unlit && !m.hasFuel(), Stopped.NO_FUEL).stoppedIf(unlit && m.hasFuel(), Stopped.UNLIT);
        });
        add("wine_cooler", WineCoolerBlock.class, WineCoolerBlockEntity.class, (info, m, level, pos) -> {
            boolean warm = cooking(info, WineCoolerBlockEntity.SLOTS, m::getBottle, slot -> AgedWineItem.isChilled(m.getBottle(slot)),
                    slot -> m.getProgress(slot) / (float) WineCoolerBlockEntity.CHILL_TICKS);
            info.gauge(Label.ICE, m.getIce(), WineCoolerBlockEntity.MAX_ICE).stoppedIf(warm && m.getIce() <= 0, Stopped.NO_ICE);
        });

        // 와인
        add("aging_barrel", AgingBarrelBlock.class, AgingBarrelBlockEntity.class, (info, m, level, pos) -> {
            if (m.getBottles() > 0) {
                WineGrade grade = m.getGrade();
                WineGrade next = grade.next();
                info.held(m.bottleNow(1));
                if (next != null) {
                    float ratio = (m.getAge() - grade.ticks()) / (float) (next.ticks() - grade.ticks());
                    long days = (m.ticksToNextGrade() + WineGrade.TICKS_PER_DAY - 1) / WineGrade.TICKS_PER_DAY;
                    info.progress(Component.translatable(Detail.NEXT_GRADE.key(), Math.clamp((int) (ratio * 100.0F), 0, 100),
                            next.displayName(), days));
                }
                info.detail(Detail.GRADE, grade.displayName());
            }
            info.leftover(new ItemStack(Items.GLASS_BOTTLE, m.getEmptyBottles()), AgingBarrelBlockEntity.MAX_EMPTY_BOTTLES)
                    .gauge(Label.BOTTLES, m.getBottles(), AgingBarrelBlockEntity.MAX_BOTTLES);
        });
        add("bottling_station", BottlingStationBlock.class, BottlingStationBlockEntity.class, (info, m, level, pos) -> {
            boolean finished = m.hasFinishedBottle();
            boolean started = !finished && (m.hasEmptyBottle() || m.getServings() > 0);
            ItemStack wine = m.getServings() > 0 ? new ItemStack(ModItems.AGED_WINE.get(), m.getServings()) : ItemStack.EMPTY;
            if (!wine.isEmpty()) {
                wine.set(ModDataComponents.GRAPE.get(), m.getGrape());
                wine.set(ModDataComponents.WINE_AGE.get(), m.getWineAge());
            }
            info.process(finished ? List.of() : List.of(m.getBottle(), wine), finished ? m.getBottle() : ItemStack.EMPTY, 0.0F, false);
            if (m.getServings() > 0) {
                info.detail(Detail.GRADE, WineGrade.of(m.getWineAge()).displayName());
            }
            info.gauge(Label.WINE, m.getServings(), BottlingStationBlockEntity.SERVINGS)
                    .gauge(Label.CORKS, m.getCorks(), BottlingStationBlockEntity.MAX_CORKS)
                    .stoppedIf(started && !m.hasEmptyBottle(), Stopped.NO_WINE_BOTTLE)
                    .stoppedIf(started && m.getServings() < BottlingStationBlockEntity.SERVINGS, Stopped.NO_AGED_WINE)
                    .stoppedIf(started && m.getCorks() <= 0, Stopped.NO_CORK);
        });
        add("wine_glass", WineGlassBlock.class, WineGlassBlockEntity.class, (info, m, level, pos) -> {
            info.held(m.getWine());
            if (!m.getWine().isEmpty()) {
                info.detail(Detail.GRADE, AgedWineItem.grade(m.getWine()).displayName());
            }
        });
        add("beer_mug", BeerMugBlock.class, BeerMugBlockEntity.class, (info, m, level, pos) -> info.held(m.getDrink()));

        // 담아 두는 블록
        add("wine_rack", WineRackBlock.class, WineRackBlockEntity.class, (info, m, level, pos) ->
                info.shelf(m.getBottles(), WineRackBlockEntity.SLOTS));
        add("seasoning_shelf", SeasoningShelfBlock.class, SeasoningShelfBlockEntity.class, (info, m, level, pos) ->
                info.shelf(slots(SeasoningShelfBlockEntity.SLOTS, m::getItem), SeasoningShelfBlockEntity.SLOTS));
        add("produce_basket", ProduceBasketBlock.class, ProduceBasketBlockEntity.class, (info, m, level, pos) ->
                info.shelf(slots(ProduceBasketBlockEntity.SLOTS, m::getItem), ProduceBasketBlockEntity.SLOTS));
        add("grape_basket", GrapeBasketBlock.class, GrapeBasketBlockEntity.class, (info, m, level, pos) ->
                info.stored(m.getGrape() == null ? ItemStack.EMPTY : new ItemStack(m.getGrape()), m.getCount(), GrapeBasketBlockEntity.CAPACITY));
        add("serving_plate", ServingPlateBlock.class, ServingPlateBlockEntity.class, (info, m, level, pos) ->
                info.stored(m.getFood(), m.getFood().getCount(), ServingPlateBlockEntity.CAPACITY));
        add("fertilizer_spreader", FertilizerSpreaderBlock.class, FertilizerSpreaderBlockEntity.class, (info, m, level, pos) ->
                info.stored(m.getContents(), m.getContents().getCount(), FertilizerSpreaderBlockEntity.CAPACITY)
                        .stoppedIf(!m.getContents().isEmpty() && level.hasNeighborSignal(pos), Stopped.REDSTONE));
    }

    private MachineInfos() {
    }
}
