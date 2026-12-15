package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeTrellisBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GrapeTrellisGameTests {
    private GrapeTrellisGameTests() {
    }

    /**
     * 플레이어가 놓듯이 (x, 1, z)에 지지대를 놓는다: 놓을 때 이웃을 보고 가로대를 정한다.
     * 빈 칸을 겨누면 그 칸을 바꿔 놓는다 (공기는 대체 가능한 블록).
     */
    private static void placeTrellis(GameTestHelper helper, Player player, int x, int z) {
        BlockPos target = helper.absolutePos(new BlockPos(x, 1, z));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GRAPE_TRELLIS.get()));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false);
        ModItems.GRAPE_TRELLIS.get().place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND,
                player.getItemInHand(InteractionHand.MAIN_HAND), hit));
    }

    private static void assertSides(GameTestHelper helper, int x, int z, boolean n, boolean e, boolean s, boolean w) {
        BlockState state = helper.getBlockState(new BlockPos(x, 1, z));
        helper.assertTrue(state.is(ModBlocks.GRAPE_TRELLIS.get()), "지지대가 있어야 한다: " + state);
        helper.assertTrue(state.getValue(GrapeTrellisBlock.NORTH) == n && state.getValue(GrapeTrellisBlock.EAST) == e
                        && state.getValue(GrapeTrellisBlock.SOUTH) == s && state.getValue(GrapeTrellisBlock.WEST) == w,
                "(" + x + ", " + z + ") 가로대 방향이 북" + n + " 동" + e + " 남" + s + " 서" + w + " 여야 한다: " + state);
    }

    /** 한 줄로 놓으면 서로 이어지고, 가운데를 부수면 양쪽 가로대가 거둬진다. */
    @GameTest(template = "empty_5x4x5")
    public static void trellisesConnectInARow(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        placeTrellis(helper, player, 2, 1);
        assertSides(helper, 2, 1, false, false, false, false);
        placeTrellis(helper, player, 2, 2);
        placeTrellis(helper, player, 2, 3);
        assertSides(helper, 2, 1, false, false, true, false);
        assertSides(helper, 2, 2, true, false, true, false);
        assertSides(helper, 2, 3, true, false, false, false);
        placeTrellis(helper, player, 3, 2);
        assertSides(helper, 2, 2, true, true, true, false);
        assertSides(helper, 3, 2, false, false, false, true);

        helper.destroyBlock(new BlockPos(2, 1, 2));
        assertSides(helper, 2, 1, false, false, false, false);
        assertSides(helper, 2, 3, false, false, false, false);
        assertSides(helper, 3, 2, false, false, false, false);
        helper.succeed();
    }

    /** 울타리나 돌 블록 옆에서는 가로대를 내지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void trellisConnectsOnlyToTrellis(GameTestHelper helper) {
        helper.setBlock(new BlockPos(2, 1, 1), Blocks.OAK_FENCE);
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.STONE);
        placeTrellis(helper, helper.makeMockPlayer(GameType.SURVIVAL), 2, 2);
        assertSides(helper, 2, 2, false, false, false, false);
        helper.succeed();
    }

    /** 막대기 셋 + 실 둘 -> 지지대 4개. */
    @GameTest(template = "empty_5x4x5")
    public static void trellisIsCraftable(GameTestHelper helper) {
        ItemStack s = new ItemStack(Items.STICK);
        ItemStack t = new ItemStack(Items.STRING);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(
                ItemStack.EMPTY, s, ItemStack.EMPTY,
                t, s.copy(), t.copy(),
                ItemStack.EMPTY, s.copy(), ItemStack.EMPTY));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.GRAPE_TRELLIS.get()) && result.getCount() == 4,
                "지지대 4개가 나와야 한다: " + result);
        helper.succeed();
    }
}
