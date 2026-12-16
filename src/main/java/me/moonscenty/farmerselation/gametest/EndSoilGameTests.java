package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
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
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 엔드 토양: 화산 토양과 같은 틀(TilledSoilBlock)에 엔드 돌과 에너지를 끼운 것. 다른 점과 연결만 확인한다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndSoilGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);

    private EndSoilGameTests() {
    }

    private static BlockState soil(int energy) {
        return ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, energy);
    }

    private static void randomTick(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        level.getBlockState(helper.absolutePos(SOIL)).randomTick(level, helper.absolutePos(SOIL), level.random);
    }

    /** 괭이로 엔드 돌을 누르면 엔드 토양(에너지 없음)이 된다. 위가 막혔으면 갈리지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void hoeTillsEndStoneIntoEndSoil(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.setBlock(SOIL.above(), Blocks.STONE);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(Blocks.END_STONE, SOIL);

        helper.setBlock(SOIL.above(), Blocks.AIR);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.END_SOIL.get(), SOIL);
        helper.assertBlockProperty(SOIL, EndSoilBlock.ENERGY, 0);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "괭이가 1 닳는다");

        // 엔드 돌 벽돌은 갈리지 않는다.
        helper.setBlock(SOIL, Blocks.END_STONE_BRICKS);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(Blocks.END_STONE_BRICKS, SOIL);
        helper.succeed();
    }

    /** 가로 4칸 안의 엔드 막대가 에너지를 가득 준다 (빛 3). 열원(용암, 마그마)은 엔드 토양에 소용없다. */
    @GameTest(template = "empty_5x4x5")
    public static void endRodEnergizesEndSoil(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(SOIL.west(2), Blocks.MAGMA_BLOCK);
        helper.setBlock(SOIL.north(2), Blocks.LAVA);
        helper.assertFalse(EndSoilBlock.isNearEnergy(helper.getLevel(), helper.absolutePos(SOIL)), "열은 에너지가 아니다");

        helper.setBlock(SOIL.east(2), Blocks.END_ROD);
        randomTick(helper);
        helper.assertBlockProperty(SOIL, EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY);
        helper.assertTrue(helper.getBlockState(SOIL).getLightEmission() == EndSoilBlock.ENERGIZED_LIGHT, "가득 받은 땅은 빛 3");
        helper.assertTrue(soil(6).getLightEmission() == 0, "덜 받은 땅은 빛이 없다");
        helper.succeed();
    }

    /** 에너지원이 없으면 하나씩 빠지고, 다 빠지면 엔드 돌로 돌아간다. 위에 작물이 있으면 버틴다. */
    @GameTest(template = "empty_5x4x5")
    public static void endSoilFadesBackToEndStone(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(1));
        randomTick(helper);
        helper.assertBlockProperty(SOIL, EndSoilBlock.ENERGY, 0);

        helper.getLevel().setBlock(helper.absolutePos(SOIL.above()), Blocks.WHEAT.defaultBlockState(), Block.UPDATE_CLIENTS);
        randomTick(helper);
        helper.assertBlockPresent(ModBlocks.END_SOIL.get(), SOIL);

        helper.getLevel().setBlock(helper.absolutePos(SOIL.above()), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        randomTick(helper);
        helper.assertBlockPresent(Blocks.END_STONE, SOIL);
        helper.succeed();
    }

    /** 밟으면 엔드 돌로 돌아간다. 설정(endSoilTrampling)을 끄면 그대로 남는다. 화산 토양 설정과는 따로다. */
    @GameTest(template = "empty_5x4x5")
    public static void tramplingEndSoilFollowsItsOwnConfig(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        boolean before = CommonConfig.END_SOIL_TRAMPLING.get();
        boolean volcanicBefore = CommonConfig.VOLCANIC_SOIL_TRAMPLING.get();
        try {
            CommonConfig.END_SOIL_TRAMPLING.set(false);
            CommonConfig.VOLCANIC_SOIL_TRAMPLING.set(true);
            helper.setBlock(SOIL, soil(EndSoilBlock.MAX_ENERGY));
            BlockState state = helper.getBlockState(SOIL);
            state.getBlock().fallOn(helper.getLevel(), state, abs, player, 10.0F);
            helper.assertBlockPresent(ModBlocks.END_SOIL.get(), SOIL);

            CommonConfig.END_SOIL_TRAMPLING.set(true);
            state.getBlock().fallOn(helper.getLevel(), state, abs, player, 10.0F);
            helper.assertBlockPresent(Blocks.END_STONE, SOIL);
        } finally {
            CommonConfig.END_SOIL_TRAMPLING.set(before);
            CommonConfig.VOLCANIC_SOIL_TRAMPLING.set(volcanicBefore);
        }
        helper.succeed();
    }

    /** 경작지가 아니라서 바닐라 작물은 못 심는다. 부수면 엔드 돌이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void endSoilIsNotVanillaFarmland(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(EndSoilBlock.MAX_ENERGY));
        BlockPos above = helper.absolutePos(SOIL.above());
        helper.assertFalse(Blocks.WHEAT.defaultBlockState().canSurvive(helper.getLevel(), above), "밀은 못 심는다");
        helper.assertFalse(ModBlocks.FLAME_PEPPER_CROP.get().defaultBlockState().canSurvive(helper.getLevel(), above),
                "화염고추(네더 작물)도 못 심는다");

        List<ItemStack> drops = Block.getDrops(helper.getBlockState(SOIL), helper.getLevel(), helper.absolutePos(SOIL), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.END_STONE) && drops.get(0).getCount() == 1,
                "엔드 돌 하나가 나온다: " + drops);
        helper.succeed();
    }
}
