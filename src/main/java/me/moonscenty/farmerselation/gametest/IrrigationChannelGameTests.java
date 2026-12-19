package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.IrrigationChannelBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 관개 수로: 붓고 떠내기, 물 흐름, 밭 적시기, 물에 대기 (설계 문서 9장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class IrrigationChannelGameTests {
    private static final BlockPos START = new BlockPos(0, 2, 0);

    private IrrigationChannelGameTests() {
    }

    private static Player holding(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player;
    }

    private static int flow(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(IrrigationChannelBlock.FLOW);
    }

    private static int moisture(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(FarmBlock.MOISTURE);
    }

    /** 뱀처럼 이어진 17칸의 자리 (5×5 바닥을 한 줄 걸러 오간다). */
    private static List<BlockPos> snake() {
        List<BlockPos> path = new java.util.ArrayList<>();
        for (int z = 0; z < 5; z += 2) {
            for (int i = 0; i < 5; i++) {
                path.add(START.offset(z % 4 == 0 ? i : 4 - i, 0, z));
            }
            if (z < 4) {
                path.add(START.offset(z % 4 == 0 ? 4 : 0, 0, z + 1));
            }
        }
        return path;
    }

    /** 양동이로 부으면 한 칸에 하나씩 줄며 15칸까지 흐르고, 가운데를 끊으면 그 너머가, 물을 뜨면 모두 마른다. 물은 넘치지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void waterRunsAlongConnectedChannels(GameTestHelper helper) {
        List<BlockPos> path = snake();
        helper.assertTrue(path.size() == 17, "17칸: " + path.size());
        path.forEach(pos -> helper.setBlock(pos, ModBlocks.IRRIGATION_CHANNEL.get()));
        path.forEach(pos -> helper.assertTrue(flow(helper, pos) == 0, "처음에는 말랐다: " + pos));
        Player player = holding(helper, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(START, player);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "빈 양동이가 남는다: " + player.getMainHandItem());
        for (int i = 0; i < path.size(); i++) {
            int expected = Math.max(0, IrrigationChannelBlock.MAX_FLOW - i);
            helper.assertTrue(flow(helper, path.get(i)) == expected, i + "째 칸 물은 " + expected + ": " + flow(helper, path.get(i)));
        }
        helper.assertBlockPresent(Blocks.AIR, START.above());

        helper.setBlock(path.get(5), Blocks.AIR);
        helper.assertTrue(flow(helper, path.get(4)) == 11 && flow(helper, path.get(6)) == 0 && flow(helper, path.get(12)) == 0, "끊긴 너머는 마른다");
        helper.setBlock(path.get(5), ModBlocks.IRRIGATION_CHANNEL.get());
        helper.assertTrue(flow(helper, path.get(6)) == 9, "이으면 다시 흐른다");

        // 흘러온 물은 뜰 수 없고, 물목에서만 뜬다.
        helper.useBlock(path.get(3), player);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "흘러온 물은 못 뜬다");
        helper.useBlock(START, player);
        helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "물목에서 떠낸다: " + player.getMainHandItem());
        path.forEach(pos -> helper.assertTrue(flow(helper, pos) == 0, "모두 마른다: " + pos));
        helper.succeed();
    }

    /** 물이 찬 수로만 가로 4칸 안, 같은 높이와 한 칸 아래의 경작지를 적신다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void wetChannelsMoistenFarmland(GameTestHelper helper) {
        BlockPos level = START.east(4);
        BlockPos below = START.offset(2, -1, 2);
        helper.setBlock(START, ModBlocks.IRRIGATION_CHANNEL.get());
        helper.setBlock(level.below(), Blocks.STONE);
        helper.setBlock(level, Blocks.FARMLAND);
        helper.setBlock(below, Blocks.FARMLAND);
        helper.startSequence()
                .thenExecuteAfter(IrrigationChannelBlock.INTERVAL + 5, () -> {
                    helper.assertTrue(moisture(helper, level) == 0 && moisture(helper, below) == 0, "마른 수로는 적시지 않는다");
                    helper.useBlock(START, holding(helper, new ItemStack(Items.WATER_BUCKET)));
                })
                .thenExecuteAfter(IrrigationChannelBlock.INTERVAL + 5, () -> {
                    helper.assertTrue(moisture(helper, level) == FarmBlock.MAX_MOISTURE, "같은 높이 4칸 옆이 젖는다");
                    helper.assertTrue(moisture(helper, below) == FarmBlock.MAX_MOISTURE, "한 칸 아래가 젖는다");
                    helper.setBlock(level, Blocks.FARMLAND);
                })
                .thenExecuteAfter(IrrigationChannelBlock.INTERVAL + 5,
                        () -> helper.assertTrue(moisture(helper, level) == FarmBlock.MAX_MOISTURE, "계속 적신다"))
                .thenSucceed();
    }

    /** 물에 닿은 칸은 양동이 없이 물을 받고 그쪽 테두리가 열린다. 물을 치우면 마른다. 용암 관개로와는 이어지지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void channelsDrawFromWaterNextToThem(GameTestHelper helper) {
        BlockPos water = new BlockPos(0, 2, 2);
        for (BlockPos side : List.of(water.west(), water.north(), water.south())) {
            helper.setBlock(side, Blocks.STONE);
        }
        helper.setBlock(water.east(), ModBlocks.IRRIGATION_CHANNEL.get());
        helper.setBlock(water.east(2), ModBlocks.IRRIGATION_CHANNEL.get());
        helper.setBlock(water.east(3), ModBlocks.LAVA_IRRIGATION_CHANNEL.get());
        helper.setBlock(water, Blocks.WATER);
        helper.assertTrue(flow(helper, water.east()) == 15 && flow(helper, water.east(2)) == 14, "물에서 끌어온다");
        helper.assertBlockProperty(water.east(), me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock.WEST, true);
        helper.assertBlockProperty(water.east(2), me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock.EAST, false);
        helper.setBlock(water, Blocks.AIR);
        helper.assertTrue(flow(helper, water.east()) == 0 && flow(helper, water.east(2)) == 0, "물이 없어지면 마른다");
        helper.assertBlockProperty(water.east(), me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock.WEST, false);
        helper.succeed();
    }

    /** 벽돌 다섯으로 수로 넷. 부수면 수로 하나가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void irrigationChannelIsCraftableAndDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack b = new ItemStack(Items.BRICK);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(b, ItemStack.EMPTY, b, b, b, b));
        ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.IRRIGATION_CHANNEL.get()) && result.getCount() == 4, "수로 넷: " + result);
        List<ItemStack> drops = Block.getDrops(ModBlocks.IRRIGATION_CHANNEL.get().defaultBlockState(), level, helper.absolutePos(START), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.IRRIGATION_CHANNEL.get()), "수로 하나: " + drops);
        helper.succeed();
    }
}
