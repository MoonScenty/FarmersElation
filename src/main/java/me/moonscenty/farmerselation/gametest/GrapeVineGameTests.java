package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GrapeVineGameTests {
    private static final BlockPos ROOT = new BlockPos(2, 2, 2);

    private GrapeVineGameTests() {
    }

    /** (x, y, z)에 지지대를 놓고 이웃과 가로대를 맞춘다. */
    private static void trellis(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, ModBlocks.GRAPE_TRELLIS.get());
        refresh(helper, pos);
    }

    private static void refresh(GameTestHelper helper, BlockPos pos) {
        BlockPos abs = helper.absolutePos(pos);
        ServerLevel level = helper.getLevel();
        level.setBlock(abs, Block.updateFromNeighbourShapes(level.getBlockState(abs), level, abs), Block.UPDATE_ALL);
    }

    private static Player holding(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player;
    }

    /** 흙 위 지지대에 포도를 심으면 그 품종 덩굴 새순이 되고 포도 하나를 쓴다. 돌 위에서는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void grapesPlantOnTrellisOverSoil(GameTestHelper helper) {
        helper.setBlock(ROOT.below(), Blocks.DIRT);
        trellis(helper, ROOT);
        helper.setBlock(ROOT.east().below(), Blocks.STONE);
        trellis(helper, ROOT.east());

        Player player = holding(helper, new ItemStack(ModItems.WHITE_GRAPE.get(), 3));
        helper.useBlock(ROOT, player);
        helper.useBlock(ROOT.east(), player);

        BlockState planted = helper.getBlockState(ROOT);
        helper.assertTrue(planted.is(ModBlocks.WHITE_GRAPE_VINE.get()), "흙 위 지지대는 청포도 덩굴이 돼야 한다: " + planted);
        helper.assertTrue(planted.getValue(GrapeVineBlock.AGE) == 0 && planted.getValue(GrapeVineBlock.DISTANCE) == 0,
                "새로 심은 덩굴은 새순 뿌리다: " + planted);
        helper.assertTrue(planted.getValue(GrapeTrellisBlock.EAST), "심어도 가로대 방향은 그대로다");
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), ROOT.east());
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "포도 하나만 써야 한다: " + player.getMainHandItem());
        helper.succeed();
    }

    /** 뼛가루로 3단계까지 자라고, 익은 덩굴을 우클릭하면 포도 2~3개가 떨어지고 2단계로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void matureVineIsHarvestedAndRegrows(GameTestHelper helper) {
        helper.setBlock(ROOT.below(), Blocks.FARMLAND);
        helper.setBlock(ROOT, ModBlocks.RED_GRAPE_VINE.get());
        Player player = holding(helper, new ItemStack(Items.BONE_MEAL, 8));
        for (int i = 0; i < 3; i++) {
            helper.useBlock(ROOT, player);
        }
        helper.assertTrue(helper.getBlockState(ROOT).getValue(GrapeVineBlock.AGE) == GrapeVineBlock.MAX_AGE,
                "뼛가루 세 번이면 익어야 한다: " + helper.getBlockState(ROOT));

        helper.useBlock(ROOT, holding(helper, ItemStack.EMPTY));
        helper.assertTrue(helper.getBlockState(ROOT).getValue(GrapeVineBlock.AGE) == GrapeVineBlock.SPREAD_AGE,
                "따고 나면 2단계로 돌아간다: " + helper.getBlockState(ROOT));
        List<ItemEntity> drops = helper.getEntities(EntityType.ITEM, ROOT, 2.0);
        int grapes = drops.stream().filter(e -> e.getItem().is(ModItems.RED_GRAPE.get()))
                .mapToInt(e -> e.getItem().getCount()).sum();
        helper.assertTrue(grapes >= 2 && grapes <= 3, "적포도 2~3개가 떨어져야 한다: " + grapes);
        helper.succeed();
    }

    /** 2단계 이상 덩굴은 이어진 빈 지지대로 뻗고, 뻗은 덩굴은 뿌리에서 한 칸 멀다. */
    @GameTest(template = "empty_5x4x5")
    public static void vineSpreadsAlongTrellis(GameTestHelper helper) {
        helper.setBlock(ROOT.below(), Blocks.DIRT);
        trellis(helper, ROOT);
        trellis(helper, ROOT.north());
        refresh(helper, ROOT);
        BlockState root = ModBlocks.BLACK_GRAPE_VINE.get()
                .fromTrellis(helper.getBlockState(ROOT), 0).setValue(GrapeVineBlock.AGE, 2);
        helper.setBlock(ROOT, root);

        GrapeVineBlock vine = ModBlocks.BLACK_GRAPE_VINE.get();
        helper.assertTrue(vine.spread(root, helper.getLevel(), helper.absolutePos(ROOT), helper.getLevel().random),
                "이어진 빈 지지대가 있으면 뻗어야 한다");
        BlockState grown = helper.getBlockState(ROOT.north());
        helper.assertTrue(grown.is(vine) && grown.getValue(GrapeVineBlock.DISTANCE) == 1
                        && grown.getValue(GrapeVineBlock.AGE) == 0 && grown.getValue(GrapeTrellisBlock.SOUTH),
                "북쪽 지지대에 거리 1 새순이 나야 한다: " + grown);
        helper.assertFalse(vine.spread(root, helper.getLevel(), helper.absolutePos(ROOT), helper.getLevel().random),
                "더 뻗을 빈 지지대가 없으면 그만이다");
        helper.succeed();
    }

    /** 뿌리에서 MAX_DISTANCE만큼 떨어진 덩굴은 더 뻗지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void vineLengthIsLimited(GameTestHelper helper) {
        trellis(helper, ROOT);
        trellis(helper, ROOT.north());
        refresh(helper, ROOT);
        GrapeVineBlock vine = ModBlocks.WILD_GRAPE_VINE.get();
        BlockState last = vine.fromTrellis(helper.getBlockState(ROOT), GrapeVineBlock.MAX_DISTANCE)
                .setValue(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE);
        helper.setBlock(ROOT, last);
        helper.assertFalse(vine.spread(last, helper.getLevel(), helper.absolutePos(ROOT), helper.getLevel().random),
                "덩굴 끝은 뻗지 않는다");
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), ROOT.north());
        helper.succeed();
    }

    /** 익은 덩굴을 부수면 지지대와 포도 1개, 덜 익었으면 지지대만. */
    @GameTest(template = "empty_5x4x5")
    public static void brokenVineGivesTrellisBack(GameTestHelper helper) {
        GrapeVineBlock vine = ModBlocks.GOLDEN_GRAPE_VINE.get();
        BlockPos abs = helper.absolutePos(ROOT);
        List<ItemStack> ripe = Block.getDrops(vine.defaultBlockState().setValue(GrapeVineBlock.AGE, 3),
                helper.getLevel(), abs, null);
        List<ItemStack> young = Block.getDrops(vine.defaultBlockState(), helper.getLevel(), abs, null);
        helper.assertTrue(ripe.size() == 2 && ripe.stream().anyMatch(s -> s.is(ModItems.GRAPE_TRELLIS.get()))
                        && ripe.stream().anyMatch(s -> s.is(ModItems.GOLDEN_GRAPE.get())),
                "익은 덩굴은 지지대와 황금포도: " + ripe);
        helper.assertTrue(young.size() == 1 && young.get(0).is(ModItems.GRAPE_TRELLIS.get()),
                "새순은 지지대만: " + young);
        helper.succeed();
    }

    /** 야생 덤불은 가위 없이 캐면 그 품종 포도, 가위로 캐면 덤불 그대로. */
    @GameTest(template = "empty_5x4x5")
    public static void grapeBushDropsItsGrape(GameTestHelper helper) {
        BlockState bush = ModBlocks.FROST_GRAPE_BUSH.get().defaultBlockState();
        BlockPos abs = helper.absolutePos(ROOT);
        List<ItemStack> hand = Block.getDrops(bush, helper.getLevel(), abs, null, null, ItemStack.EMPTY);
        List<ItemStack> shears = Block.getDrops(bush, helper.getLevel(), abs, null, null, new ItemStack(Items.SHEARS));
        helper.assertTrue(!hand.isEmpty() && hand.stream().allMatch(s -> s.is(ModItems.FROST_GRAPE.get())),
                "손으로 캐면 서리포도: " + hand);
        helper.assertTrue(shears.size() == 1 && shears.get(0).is(ModItems.FROST_GRAPE_BUSH.get()),
                "가위로 캐면 덤불 그대로: " + shears);
        helper.succeed();
    }
}
