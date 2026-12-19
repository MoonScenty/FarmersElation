package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.RichSoulSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 큰 농장 부하 (설계 문서 T-21): 작물 1,024개와 장비 256개의 틱에 걸린 시간을 재서 로그에 "[부하]"로 남긴다.
 * 컴퓨터마다 빠르기가 다르므로 합격선은 넉넉하다. 실수로 아주 느려진 것만 잡고, 자세한 값은 바닐라(밀, 화로)와 견준다.
 * 다른 테스트에 빛이 닿지 않게 테스트 자리 위 높은 곳에 층층이 쌓고, 끝나면 치운다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LoadGameTests {
    private static final int CROPS = 1024;
    private static final int MACHINES = 256;
    private static final int HEIGHT = 40;
    private static final int WARM_UP = 100;
    private static final int ROUNDS = 200;
    /** 한 틱(50ms)의 5분의 1. 장비 한 종류 256개가 이보다 오래 걸리면 무언가 잘못됐다. */
    private static final double LIMIT_MS = 10.0;

    private LoadGameTests() {
    }

    /** i번째 자리 (층마다 24개, 가운데는 비운다). 층 사이는 세 칸. */
    private static BlockPos spot(GameTestHelper helper, int i) {
        int cell = i % 24;
        cell = cell >= 12 ? cell + 1 : cell;
        return helper.absolutePos(new BlockPos(cell % 5, HEIGHT + i / 24 * 3, cell / 5));
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
    }

    private static void clear(GameTestHelper helper, int count) {
        for (int i = 0; i < count; i++) {
            BlockPos pos = spot(helper, i);
            helper.getLevel().removeBlockEntity(pos);
            for (int y = 2; y >= 0; y--) {
                set(helper.getLevel(), pos.above(y - 1), Blocks.AIR.defaultBlockState());
            }
            if (i % 24 == 0) {
                set(helper.getLevel(), pos.offset(2, 0, 2), Blocks.AIR.defaultBlockState());
            }
        }
    }

    /** 잰 시간을 로그에 남기고 평균을 돌려준다 (ms). */
    private static double report(String name, int count, long[] nanos) {
        Arrays.sort(nanos);
        double mean = Arrays.stream(nanos).average().orElse(0) / 1e6;
        FarmersElation.LOGGER.info(String.format(Locale.ROOT, "[부하] %s %d개: 평균 %.3fms, 중앙값 %.3fms, 상위 5%% %.3fms",
                name, count, mean, nanos[nanos.length / 2] / 1e6, nanos[nanos.length * 95 / 100] / 1e6));
        return mean;
    }

    private record Crop(String name, Block block, BlockState soil, Block roof) {
    }

    /** 작물 1,024개에 무작위 틱을 한 번씩 준다. 보통 게임에서는 같은 일이 1분 남짓에 걸쳐 나뉘어 일어난다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 1200)
    public static void thousandCrops(GameTestHelper helper) {
        BlockState farmland = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE);
        List<Crop> crops = List.of(
                new Crop("밀(바닐라)", Blocks.WHEAT, farmland, Blocks.AIR),
                new Crop("가지", ModBlocks.EGGPLANT_CROP.get(), farmland, Blocks.AIR),
                new Crop("영혼 당근, 온실 유리 없음", ModBlocks.SOUL_CARROT_CROP.get(), soulSoil(), Blocks.AIR),
                new Crop("영혼 당근, 온실 유리 있음", ModBlocks.SOUL_CARROT_CROP.get(), soulSoil(),
                        ModBlocks.NETHER_GREENHOUSE_GLASS.get()));
        ServerLevel level = helper.getLevel();
        List<String> problems = new ArrayList<>();
        GameTestSequence sequence = helper.startSequence();
        for (Crop crop : crops) {
            sequence.thenExecute(() -> {
                for (int i = 0; i < CROPS; i++) {
                    BlockPos pos = spot(helper, i);
                    set(level, pos.below(), crop.soil());
                    set(level, pos, crop.block().defaultBlockState());
                    set(level, pos.above(), crop.roof().defaultBlockState());
                    if (i % 24 == 0) {
                        set(level, pos.offset(2, 0, 2), Blocks.GLOWSTONE.defaultBlockState());
                    }
                }
            }).thenExecuteAfter(40, () -> { // 빛이 퍼지기를 기다린다
                long[] nanos = new long[ROUNDS];
                int grown = 0;
                for (int round = -WARM_UP; round < ROUNDS; round++) {
                    long start = System.nanoTime();
                    for (int i = 0; i < CROPS; i++) {
                        BlockPos pos = spot(helper, i);
                        level.getBlockState(pos).randomTick(level, pos, level.random);
                    }
                    long time = System.nanoTime() - start;
                    if (round >= 0) {
                        nanos[round] = time;
                    }
                    for (int i = 0; i < CROPS; i++) {
                        BlockPos pos = spot(helper, i);
                        if (level.getBlockState(pos) != crop.block().defaultBlockState()) {
                            grown++;
                            set(level, pos, crop.block().defaultBlockState());
                        }
                    }
                }
                double mean = report("작물 " + crop.name(), CROPS, nanos);
                boolean grows = !crop.name().endsWith("없음");
                if (grows != grown > 0) {
                    problems.add(crop.name() + " 자란 횟수 " + grown);
                }
                if (mean > LIMIT_MS) {
                    problems.add(crop.name() + " " + mean + "ms");
                }
                clear(helper, CROPS);
            });
        }
        sequence.thenExecute(() -> helper.assertTrue(problems.isEmpty(), String.join(" / ", problems))).thenSucceed();
    }

    private static BlockState soulSoil() {
        return ModBlocks.RICH_SOUL_SOIL.get().defaultBlockState()
                .setValue(RichSoulSoilBlock.SOUL, RichSoulSoilBlock.MAX_SOUL);
    }

    /** 틱이 도는 장비를 종류마다 256개씩, 재료를 채우고 아래에 모닥불을 피워 잰다. 바닐라 화로와 견준다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 1200)
    public static void hundredsOfMachines(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<Block> machines = new ArrayList<>(List.of(Blocks.FURNACE));
        machines.addAll(Equipment.blocks());
        List<String> problems = new ArrayList<>();
        GameTestSequence sequence = helper.startSequence();
        for (Block block : machines) {
            sequence.thenExecuteAfter(1, () -> {
                double mean = measure(helper, level, block);
                if (mean > LIMIT_MS) {
                    problems.add(Equipment.name(block) + " " + mean + "ms");
                }
                clear(helper, MACHINES);
            });
        }
        sequence.thenExecute(() -> helper.assertTrue(problems.isEmpty(), String.join(" / ", problems))).thenSucceed();
    }

    @SuppressWarnings("unchecked")
    private static double measure(GameTestHelper helper, ServerLevel level, Block block) {
        CompoundTag full = null;
        BlockEntity[] entities = new BlockEntity[MACHINES];
        for (int i = 0; i < MACHINES; i++) {
            BlockPos pos = spot(helper, i);
            set(level, pos.below(), Blocks.CAMPFIRE.defaultBlockState());
            set(level, pos, block.defaultBlockState());
            BlockEntity entity = level.getBlockEntity(pos);
            if (full == null) {
                if (block.defaultBlockState().getTicker(level, entity.getType()) == null) {
                    return 0;
                }
                if (entity instanceof FurnaceBlockEntity furnace) {
                    furnace.setItem(0, new ItemStack(Items.RAW_IRON, 64));
                    furnace.setItem(1, new ItemStack(Items.COAL, 64));
                } else {
                    IItemHandler handler = Equipment.top(level, pos);
                    if (handler != null) {
                        Equipment.fill(handler);
                    }
                }
                full = entity.saveWithoutMetadata(level.registryAccess());
            } else {
                entity.loadWithComponents(full, level.registryAccess());
            }
            entities[i] = entity;
        }
        long[] nanos = new long[ROUNDS];
        for (int round = -WARM_UP; round < ROUNDS; round++) {
            long start = System.nanoTime();
            for (BlockEntity entity : entities) {
                BlockState state = entity.getBlockState();
                var ticker = (BlockEntityTicker<BlockEntity>) state.getTicker(level, entity.getType());
                ticker.tick(level, entity.getBlockPos(), state, entity);
            }
            if (round >= 0) {
                nanos[round] = System.nanoTime() - start;
            }
        }
        return report("장비 " + Equipment.name(block), MACHINES, nanos);
    }
}
