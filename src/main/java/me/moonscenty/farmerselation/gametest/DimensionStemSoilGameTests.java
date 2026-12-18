package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndFarmlandBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 차원 줄기 작물(지옥호박·용암멜론·중력호박·별빛멜론)은 바닐라 호박·수박 줄기처럼 땅을 붙잡는다.
 * 땅의 기운이 다 빠져도 줄기가 서 있으면 땅이 돌로 돌아가지 않아 줄기가 부서지지 않는다. 빈 땅은 그대로 돌로 돌아간다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DimensionStemSoilGameTests {
    private DimensionStemSoilGameTests() {
    }

    private record Case(BlockState emptySoil, Block untilled, Block stem, Block attached, Block fruit) {
    }

    private static List<Case> cases() {
        BlockState volcanic = ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, 0);
        BlockState voidSoil = ModBlocks.VOID_FARMLAND.get().defaultBlockState().setValue(EndFarmlandBlock.Void.VOID, 0);
        BlockState starlight = ModBlocks.STARLIGHT_FARMLAND.get().defaultBlockState().setValue(EndFarmlandBlock.Starlight.STARLIGHT, 0);
        return List.of(
                new Case(volcanic, Blocks.BASALT, ModBlocks.INFERNAL_PUMPKIN_STEM.get(), ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get(), ModBlocks.INFERNAL_PUMPKIN.get()),
                new Case(volcanic, Blocks.BASALT, ModBlocks.LAVA_MELON_STEM.get(), ModBlocks.ATTACHED_LAVA_MELON_STEM.get(), ModBlocks.LAVA_MELON.get()),
                new Case(voidSoil, Blocks.END_STONE, ModBlocks.GRAVITY_PUMPKIN_STEM.get(), ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(), ModBlocks.GRAVITY_PUMPKIN.get()),
                new Case(starlight, Blocks.END_STONE, ModBlocks.STARLIGHT_MELON_STEM.get(), ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get(), ModBlocks.STARLIGHT_MELON.get()));
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 기운이 0인 땅에 무작위 틱을 여러 번 줘도 줄기(자라는 줄기, 열매 달린 줄기)가 있으면 땅과 줄기가 그대로 남는다. */
    @GameTest(template = "empty_13x3x13")
    public static void stemsKeepUnchargedSoil(GameTestHelper helper) {
        List<Case> cases = cases();
        for (int i = 0; i < cases.size(); i++) {
            Case c = cases.get(i);
            BlockPos growing = new BlockPos(1 + i * 3, 0, 1);
            helper.setBlock(growing, c.emptySoil());
            helper.setBlock(growing.above(), c.stem());

            BlockPos attached = new BlockPos(1 + i * 3, 0, 5);
            helper.setBlock(attached, c.emptySoil());
            helper.setBlock(attached.above().east(), c.fruit());
            helper.setBlock(attached.above(), c.attached().defaultBlockState().setValue(AttachedStemBlock.FACING, Direction.EAST));

            BlockPos empty = new BlockPos(1 + i * 3, 0, 9);
            helper.setBlock(empty, c.emptySoil());

            randomTicks(helper, growing, 20);
            randomTicks(helper, attached, 20);
            randomTicks(helper, empty, 20);

            helper.assertBlockPresent(c.emptySoil().getBlock(), growing);
            helper.assertBlockPresent(c.stem(), growing.above());
            helper.assertBlockPresent(c.emptySoil().getBlock(), attached);
            helper.assertBlockPresent(c.attached(), attached.above());
            helper.assertBlockPresent(c.untilled(), empty);
        }
        helper.succeed();
    }
}
