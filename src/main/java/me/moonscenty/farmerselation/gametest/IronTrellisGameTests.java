package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 철제 지지대: 심기와 이어짐, 위로 뻗기, 불·용암, 부순 것, 제작 (설계 문서 5.3). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class IronTrellisGameTests {
    private static final BlockPos ROOT = new BlockPos(2, 1, 2);

    private IronTrellisGameTests() {
    }

    private static void place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block);
        ServerLevel level = helper.getLevel();
        for (BlockPos near : new BlockPos[] {pos, pos.north(), pos.south(), pos.east(), pos.west()}) {
            BlockPos abs = helper.absolutePos(near);
            level.setBlock(abs, Block.updateFromNeighbourShapes(level.getBlockState(abs), level, abs), Block.UPDATE_ALL);
        }
    }

    private static BlockState vine(int age, int distance, boolean iron) {
        return ModBlocks.RED_GRAPE_VINE.get().defaultBlockState().setValue(GrapeVineBlock.AGE, age)
                .setValue(GrapeVineBlock.DISTANCE, distance).setValue(GrapeVineBlock.IRON, iron);
    }

    private static boolean spread(GameTestHelper helper, BlockPos pos) {
        return ModBlocks.RED_GRAPE_VINE.get().spread(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), helper.getLevel().random);
    }

    /** 나무 지지대와 이어지고, 심은 덩굴과 옆으로 뻗은 덩굴은 저마다 자기 지지대를 기억한다. */
    @GameTest(template = "empty_5x4x5")
    public static void vineRemembersItsTrellis(GameTestHelper helper) {
        helper.setBlock(ROOT.below(), Blocks.DIRT);
        place(helper, ROOT, ModBlocks.IRON_TRELLIS.get());
        place(helper, ROOT.east(), ModBlocks.GRAPE_TRELLIS.get());
        helper.assertBlockProperty(ROOT, GrapeTrellisBlock.EAST, true);
        helper.assertBlockProperty(ROOT.east(), GrapeTrellisBlock.WEST, true);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RED_GRAPE.get()));
        helper.useBlock(ROOT, player);
        BlockState planted = helper.getBlockState(ROOT);
        helper.assertTrue(planted.is(ModBlocks.RED_GRAPE_VINE.get()) && planted.getValue(GrapeVineBlock.IRON), "철제 지지대에 심는다: " + planted);
        helper.setBlock(ROOT, planted.setValue(GrapeVineBlock.AGE, GrapeVineBlock.SPREAD_AGE));
        helper.assertTrue(spread(helper, ROOT), "나무 지지대로도 뻗는다");
        BlockState side = helper.getBlockState(ROOT.east());
        helper.assertTrue(!side.getValue(GrapeVineBlock.IRON) && side.getValue(GrapeVineBlock.DISTANCE) == 1, "나무 지지대의 덩굴: " + side);

        // 따고 나서도 철제 그대로.
        helper.setBlock(ROOT, helper.getBlockState(ROOT).setValue(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(ROOT, player);
        helper.assertBlockProperty(ROOT, GrapeVineBlock.AGE, GrapeVineBlock.SPREAD_AGE);
        helper.assertBlockProperty(ROOT, GrapeVineBlock.IRON, true);
        helper.succeed();
    }

    /** 철제에서 철제로 위로 뻗을 때는 길이가 늘지 않아, 길이 끝에서도 올라간다. 옆이나 나무 지지대로는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void climbsIronWithoutUsingLength(GameTestHelper helper) {
        int max = GrapeVineBlock.MAX_DISTANCE;
        place(helper, ROOT.above(), ModBlocks.IRON_TRELLIS.get());
        place(helper, ROOT.east(), ModBlocks.IRON_TRELLIS.get());
        helper.setBlock(ROOT, vine(2, max, true).setValue(GrapeTrellisBlock.EAST, true));
        helper.assertTrue(helper.getBlockState(ROOT).setValue(GrapeVineBlock.AGE, 3).isRandomlyTicking(), "익어도 올라갈 수 있게 틱을 받는다");
        helper.assertTrue(spread(helper, ROOT), "길이 끝에서도 위로 뻗는다");
        BlockState up = helper.getBlockState(ROOT.above());
        helper.assertTrue(up.is(ModBlocks.RED_GRAPE_VINE.get()) && up.getValue(GrapeVineBlock.IRON) && up.getValue(GrapeVineBlock.DISTANCE) == max, "위 덩굴: " + up);
        helper.assertFalse(spread(helper, ROOT), "길이 끝에서 옆으로는 못 뻗는다");
        helper.assertBlockPresent(ModBlocks.IRON_TRELLIS.get(), ROOT.east());

        helper.setBlock(ROOT.above(), ModBlocks.GRAPE_TRELLIS.get());
        helper.assertFalse(spread(helper, ROOT), "나무 지지대로는 길이 끝에서 못 올라간다");
        helper.setBlock(ROOT.east(), Blocks.AIR);
        helper.setBlock(ROOT, vine(2, 1, true));
        helper.assertTrue(spread(helper, ROOT), "길이가 남았으면 나무로도 올라간다");
        helper.assertBlockProperty(ROOT.above(), GrapeVineBlock.DISTANCE, 2);

        helper.setBlock(ROOT.above(), ModBlocks.IRON_TRELLIS.get());
        helper.setBlock(ROOT, vine(2, 1, false));
        helper.assertTrue(spread(helper, ROOT), "나무에서 철제로 올라간다");
        helper.assertBlockProperty(ROOT.above(), GrapeVineBlock.DISTANCE, 2);
        helper.succeed();
    }

    /** 철제 지지대와 그 덩굴은 불과 용암에 타지 않고 폭발을 더 견딘다. 나무 지지대의 덩굴은 그대로 탄다. */
    @GameTest(template = "empty_5x4x5")
    public static void ironDoesNotBurn(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(ROOT);
        ServerLevel level = helper.getLevel();
        BlockState wood = vine(3, 0, false);
        helper.assertTrue(wood.isFlammable(level, at, Direction.UP) && wood.ignitedByLava(level, at, Direction.UP), "나무 지지대의 덩굴은 탄다");
        for (BlockState state : List.of(vine(3, 0, true), ModBlocks.IRON_TRELLIS.get().defaultBlockState())) {
            helper.assertFalse(state.isFlammable(level, at, Direction.UP), "불에 안 탄다: " + state);
            helper.assertFalse(state.ignitedByLava(level, at, Direction.UP), "용암에 안 탄다: " + state);
            helper.assertTrue(state.getFireSpreadSpeed(level, at, Direction.UP) == 0, "불이 옮지 않는다: " + state);
            helper.assertTrue(state.getExplosionResistance(level, at, null) == 6.0F, "폭발 저항: " + state);
        }
        helper.succeed();
    }

    /** 덩굴을 부수면 감겨 있던 철제 지지대가 나오고, 철 주괴 셋과 철창 둘로 여덟 개를 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void ironTrellisDropsAndRecipe(GameTestHelper helper) {
        List<ItemStack> drops = Block.getDrops(vine(3, 0, true), helper.getLevel(), helper.absolutePos(ROOT), null);
        helper.assertTrue(drops.size() == 2 && drops.stream().anyMatch(s -> s.is(ModItems.IRON_TRELLIS.get())) && drops.stream().anyMatch(s -> s.is(ModItems.RED_GRAPE.get())), "덩굴: " + drops);
        drops = Block.getDrops(ModBlocks.IRON_TRELLIS.get().defaultBlockState(), helper.getLevel(), helper.absolutePos(ROOT), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.IRON_TRELLIS.get()), "지지대: " + drops);

        ItemStack e = ItemStack.EMPTY;
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        ItemStack b = new ItemStack(Items.IRON_BARS);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(e, i, e, b, i, b, e, i, e));
        var found = helper.getLevel().getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(found.size() == 1, "제작법 하나: " + found);
        ItemStack made = found.get(0).value().assemble(grid, helper.getLevel().registryAccess());
        helper.assertTrue(made.is(ModItems.IRON_TRELLIS.get()) && made.getCount() == 8, "철제 지지대 8개: " + made);
        helper.succeed();
    }
}
