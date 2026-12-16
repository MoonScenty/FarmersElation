package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VolcanicSoilGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);

    private VolcanicSoilGameTests() {
    }

    private static Player hoePlayer(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        return player;
    }

    private static BlockState soil(int heat) {
        return ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, heat);
    }

    /** 무작위 틱 한 번. */
    private static void randomTick(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.getBlockState(helper.absolutePos(SOIL)).randomTick(level, helper.absolutePos(SOIL), level.random);
    }

    /** 괭이로 현무암을 누르면 화산 토양(식은 상태)이 되고 괭이가 1 닳는다. 눕힌 현무암도 갈린다. */
    @GameTest(template = "empty_5x4x5")
    public static void hoeTillsBasaltIntoVolcanicSoil(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.BASALT);
        Player player = hoePlayer(helper);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.VOLCANIC_SOIL.get(), SOIL);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, 0);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "괭이가 1 닳는다");

        helper.setBlock(SOIL, Blocks.BASALT.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,
                Direction.Axis.X));
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.VOLCANIC_SOIL.get(), SOIL);
        helper.succeed();
    }

    /** 바닐라 흙 갈기처럼: 위가 막혔거나 아랫면을 누르면 갈리지 않는다. 현무암이 아닌 돌도 안 갈린다. */
    @GameTest(template = "empty_5x4x5")
    public static void hoeNeedsOpenBasaltTop(GameTestHelper helper) {
        Player player = hoePlayer(helper);
        helper.setBlock(SOIL, Blocks.BASALT);
        helper.setBlock(SOIL.above(), Blocks.STONE);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(Blocks.BASALT, SOIL);

        helper.setBlock(SOIL.above(), Blocks.AIR);
        BlockPos abs = helper.absolutePos(SOIL);
        helper.useBlock(SOIL, player, new BlockHitResult(Vec3.atCenterOf(abs), Direction.DOWN, abs, true));
        helper.assertBlockPresent(Blocks.BASALT, SOIL);

        helper.setBlock(SOIL, Blocks.BLACKSTONE);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(Blocks.BLACKSTONE, SOIL);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 0, "갈지 못하면 괭이가 닳지 않는다");
        helper.succeed();
    }

    /** 가로 4칸 안의 용암이 땅을 다 달군다 (HEAT 7). 다 달궈진 땅은 마그마 블록처럼 빛 3을 낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void lavaHeatsVolcanicSoil(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(SOIL.east(2), Blocks.LAVA);
        randomTick(helper);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT);
        helper.assertTrue(helper.getBlockState(SOIL).getLightEmission() == VolcanicSoilBlock.HEATED_LIGHT,
                "다 달궈진 땅은 빛 3");
        helper.assertTrue(soil(6).getLightEmission() == 0, "덜 달궈진 땅은 빛이 없다");
        helper.assertTrue(VolcanicSoilBlock.isNearHeat(helper.getLevel(), helper.absolutePos(SOIL)), "용암 근처");
        helper.succeed();
    }

    /** 마그마 블록(열원 태그)도 땅을 달군다. 바로 아래의 열원은 범위 밖이다 (경작지가 물을 찾는 범위와 같다). */
    @GameTest(template = "empty_5x4x5")
    public static void magmaHeatsVolcanicSoil(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(SOIL.below(), Blocks.MAGMA_BLOCK);
        helper.assertFalse(VolcanicSoilBlock.isNearHeat(helper.getLevel(), helper.absolutePos(SOIL)), "아래 마그마는 범위 밖");

        helper.setBlock(SOIL.west(2), Blocks.MAGMA_BLOCK);
        randomTick(helper);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT);
        helper.succeed();
    }

    /** 열원이 없으면 무작위 틱마다 1씩 식고, 다 식으면 현무암으로 돌아간다. 위에 작물이 있으면 버틴다. */
    @GameTest(template = "empty_5x4x5")
    public static void volcanicSoilCoolsBackToBasalt(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(2));
        randomTick(helper);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, 1);
        randomTick(helper);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, 0);

        // 경작지를 지켜 주는 작물(maintains_farmland)이 위에 있으면 식어도 남는다.
        helper.getLevel().setBlock(helper.absolutePos(SOIL.above()), Blocks.WHEAT.defaultBlockState(), Block.UPDATE_CLIENTS);
        randomTick(helper);
        helper.assertBlockPresent(ModBlocks.VOLCANIC_SOIL.get(), SOIL);

        helper.getLevel().setBlock(helper.absolutePos(SOIL.above()), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        randomTick(helper);
        helper.assertBlockPresent(Blocks.BASALT, SOIL);
        helper.succeed();
    }

    /** 높은 데서 떨어져 밟으면 경작지처럼 현무암으로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void tramplingTurnsVolcanicSoilToBasalt(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
        BlockPos abs = helper.absolutePos(SOIL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState state = helper.getBlockState(SOIL);
        state.getBlock().fallOn(helper.getLevel(), state, abs, player, 10.0F);
        helper.assertBlockPresent(Blocks.BASALT, SOIL);
        helper.succeed();
    }

    /** 밟힘 설정(volcanicSoilTrampling)을 끄면 밟아도 그대로 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void tramplingCanBeTurnedOff(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
        BlockPos abs = helper.absolutePos(SOIL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState state = helper.getBlockState(SOIL);
        boolean before = CommonConfig.VOLCANIC_SOIL_TRAMPLING.get();
        CommonConfig.VOLCANIC_SOIL_TRAMPLING.set(false);
        try {
            state.getBlock().fallOn(helper.getLevel(), state, abs, player, 10.0F);
            helper.assertBlockPresent(ModBlocks.VOLCANIC_SOIL.get(), SOIL);
            helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT);
        } finally {
            CommonConfig.VOLCANIC_SOIL_TRAMPLING.set(before);
        }
        helper.succeed();
    }

    /** 위에 단단한 블록을 놓으면 현무암으로 돌아간다. 처음부터 위가 막힌 곳에 놓아도 현무암이다. */
    @GameTest(template = "empty_5x4x5")
    public static void solidBlockAboveTurnsVolcanicSoilToBasalt(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(SOIL.above(), Blocks.STONE);
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.BASALT, SOIL));
    }

    /** 경작지가 아니라서 바닐라 작물은 심을 수 없다. 부수면 현무암이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void volcanicSoilIsNotVanillaFarmland(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(VolcanicSoilBlock.MAX_HEAT));
        BlockPos above = helper.absolutePos(SOIL.above());
        helper.assertFalse(Blocks.WHEAT.defaultBlockState().canSurvive(helper.getLevel(), above), "밀은 못 심는다");
        helper.assertFalse(Blocks.POTATOES.defaultBlockState().canSurvive(helper.getLevel(), above), "감자도 못 심는다");

        List<ItemStack> drops = Block.getDrops(helper.getBlockState(SOIL), helper.getLevel(), helper.absolutePos(SOIL), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.BASALT) && drops.get(0).getCount() == 1,
                "현무암 하나가 나온다: " + drops);
        helper.succeed();
    }
}
