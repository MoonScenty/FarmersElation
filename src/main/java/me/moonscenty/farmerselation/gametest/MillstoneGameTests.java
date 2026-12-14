package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.MillstoneBlock;
import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MillstoneGameTests {
    private static final String EMPTY = "empty_5x4x5";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private MillstoneGameTests() {
    }

    /**
     * 히트박스가 모델과 같이 돈다. 모델은 앞(주둥이)이 북쪽일 때 어처구니가 동쪽이므로,
     * 앞을 동쪽으로 돌리면 어처구니는 남쪽 가장자리(z 14~16)에 붙고 높이 15까지 올라온다.
     */
    @GameTest(template = EMPTY)
    public static void shapeRotatesWithFacing(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MILLSTONE.get().defaultBlockState().setValue(MillstoneBlock.FACING, Direction.EAST));
        var state = helper.getBlockState(POS);
        var handle = state.getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty())
                .toAabbs().stream()
                .filter(box -> box.maxY > 10 / 16.0)
                .findFirst()
                .orElse(null);
        helper.assertTrue(handle != null, "어처구니 히트박스가 없다");
        AABB expected = new AABB(7 / 16.0, 7 / 16.0, 14 / 16.0, 9 / 16.0, 15 / 16.0, 1.0);
        helper.assertTrue(handle != null && handle.minX <= expected.minX && handle.maxX >= expected.maxX
                        && handle.maxZ == 1.0 && handle.minZ <= expected.minZ && handle.maxY == expected.maxY,
                "동쪽을 보는 맷돌의 어처구니가 남쪽에 있어야 한다: " + handle);
        helper.succeed();
    }

    /**
     * 플레이어가 하는 그대로: 밀 5개를 들고 우클릭해 넣고, 빈손 우클릭을 계속한다.
     * 밀 4개가 밀가루 4개가 되고 1개는 남는다(레시피가 2개씩). 더 갈 수 없으면 우클릭이 가루를 꺼내 준다.
     */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void playerMillsWheatIntoFlour(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MILLSTONE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT, 5));

        helper.useBlock(POS, player);
        MillstoneBlockEntity millstone = helper.getBlockEntity(POS);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "든 밀을 모두 넣어야 한다");
        helper.assertTrue(millstone.getInput().is(Items.WHEAT) && millstone.getInput().getCount() == 5,
                "맷돌에 밀 5개가 들어 있어야 한다: " + millstone.getInput());

        helper.onEachTick(() -> helper.useBlock(POS, player));
        helper.succeedWhen(() -> {
            helper.assertTrue(player.getInventory().countItem(ModItems.WHEAT_FLOUR.get()) == 4,
                    "밀가루 4개를 받아야 한다: " + player.getInventory().countItem(ModItems.WHEAT_FLOUR.get()));
            helper.assertTrue(millstone.getInput().getCount() == 1, "2개가 안 되는 밀 1개는 남아야 한다");
            helper.assertTrue(millstone.getOutput().isEmpty(), "출력 칸은 비어야 한다");
        });
    }

    /** 출력 칸이 가득 차면 재료를 쓰지 않고 기다리고, 비우면 이어서 간다. 결과가 사라지지 않는다. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void waitsWhileOutputIsFull(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MILLSTONE.get());
        MillstoneBlockEntity millstone = helper.getBlockEntity(POS);
        millstone.insert(new ItemStack(Items.WHEAT, 2));
        millstone.setOutput(new ItemStack(ModItems.WHEAT_FLOUR.get(), 63));

        helper.assertFalse(millstone.crank(), "출력 칸에 자리가 없으면 돌아가지 않아야 한다");
        // onEachTick을 runAfterDelay 안에서 걸면 게임 테스트의 예약 맵이 순회 중에 바뀌어 콜백이 두 번 돌 수 있다.
        // 그래서 순서는 시퀀스로 잇는다.
        helper.startSequence()
                .thenExecuteAfter(120, () -> {
                    helper.assertTrue(millstone.getInput().getCount() == 2, "기다리는 동안 밀을 쓰면 안 된다");
                    helper.assertTrue(millstone.getOutput().getCount() == 63,
                            "출력이 그대로여야 한다: " + millstone.getOutput());
                    millstone.takeOutput();
                })
                .thenWaitUntil(() -> {
                    millstone.crank(); // 출력 칸을 비웠으니 다시 돌아간다
                    helper.assertTrue(millstone.getInput().isEmpty(), "밀을 다 써야 한다");
                    helper.assertTrue(millstone.getOutput().is(ModItems.WHEAT_FLOUR.get())
                            && millstone.getOutput().getCount() == 2, "밀가루 2개가 나와야 한다: " + millstone.getOutput());
                })
                .thenSucceed();
    }

    /** 진행률은 지금 레시피의 처리 시간 기준이다. 한 번 돌린 뒤 10틱이면 100틱 중 10% 남짓. Jade 정보 창이 이 값을 쓴다. */
    @GameTest(template = EMPTY)
    public static void progressRatioFollowsProcessingTime(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MILLSTONE.get());
        MillstoneBlockEntity millstone = helper.getBlockEntity(POS);
        helper.assertTrue(millstone.getProgressRatio() == 0.0F, "빈 맷돌의 진행률은 0이어야 한다");
        millstone.insert(new ItemStack(Items.WHEAT, 2));
        helper.assertTrue(millstone.crank(), "밀 2개면 돌아가야 한다");
        helper.runAfterDelay(10, () -> {
            float ratio = millstone.getProgressRatio();
            helper.assertTrue(ratio >= 0.05F && ratio <= 0.15F, "10틱 뒤 진행률이 10% 근처여야 한다: " + ratio);
            helper.succeed();
        });
    }

    /** 작업대에 막대기 1개 + 돌 반 블록 6개를 놓으면 맷돌 1개가 나온다. */
    @GameTest(template = EMPTY)
    public static void millstoneIsCraftable(GameTestHelper helper) {
        ItemStack stick = new ItemStack(Items.STICK);
        ItemStack slab = new ItemStack(Items.STONE_SLAB);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(
                ItemStack.EMPTY, stick, ItemStack.EMPTY,
                slab, slab, slab,
                slab, slab, slab));
        var level = helper.getLevel();
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
        helper.assertTrue(recipe.isPresent(), "맷돌 제작법이 있어야 한다");
        ItemStack result = recipe.get().value().assemble(grid, level.registryAccess());
        helper.assertTrue(result.is(ModItems.MILLSTONE.get()) && result.getCount() == 1,
                "맷돌 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    /** 부수면 넣어 둔 곡물과 가루가 떨어진다. */
    @GameTest(template = EMPTY)
    public static void breakingDropsContents(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MILLSTONE.get());
        MillstoneBlockEntity millstone = helper.getBlockEntity(POS);
        millstone.insert(new ItemStack(Items.WHEAT, 3));
        millstone.setOutput(new ItemStack(ModItems.WHEAT_FLOUR.get(), 2));

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(Items.WHEAT, POS, 2.0, 3);
        helper.assertItemEntityCountIs(ModItems.WHEAT_FLOUR.get(), POS, 2.0, 2);
        helper.succeed();
    }
}
