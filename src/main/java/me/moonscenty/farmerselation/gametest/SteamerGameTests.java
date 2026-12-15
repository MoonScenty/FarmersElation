package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.SteamerBlock;
import me.moonscenty.farmerselation.block.entity.SteamerBlockEntity;
import me.moonscenty.farmerselation.recipe.SteamingRecipe;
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
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SteamerGameTests {
    private static final BlockPos HEAT = new BlockPos(2, 1, 2);
    private static final BlockPos POS = HEAT.above();

    private SteamerGameTests() {
    }

    /** 모닥불 위에 놓여 있고, 높이는 손잡이까지 11px이다. */
    @GameTest(template = "empty_5x4x5")
    public static void sitsOnCampfire(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.CAMPFIRE);
        helper.setBlock(POS, ModBlocks.STEAMER.get());
        helper.assertBlockPresent(ModBlocks.STEAMER.get(), POS);
        double top = helper.getBlockState(POS)
                .getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty()).max(Direction.Axis.Y);
        helper.assertTrue(Math.abs(top - 11 / 16.0) < 1e-6, "찜기 높이는 11px이어야 한다: " + top * 16);
        helper.succeed();
    }

    /**
     * 켜진 모닥불 위에서 감자 4개와 물 양동이를 넣으면, 2개씩 두 번 쪄져 구운 감자 4개가 된다.
     * 물 양동이는 빈 양동이로 돌아오고, 두 번 찌면 물이 2 줄어든다. 찌는 동안 STEAMING이 켜진다.
     */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void steamsPotatoesOverCampfire(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.CAMPFIRE);
        helper.setBlock(POS, ModBlocks.STEAMER.get());
        SteamerBlockEntity steamer = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POTATO, 4));
        helper.useBlock(POS, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "빈 양동이를 돌려받아야 한다");
        helper.assertTrue(steamer.getWater() == SteamerBlockEntity.MAX_WATER, "물이 가득 차야 한다");

        helper.startSequence()
                .thenExecuteAfter(2, () -> helper.assertBlockProperty(POS, SteamerBlock.STEAMING, true))
                .thenWaitUntil(() -> helper.assertTrue(steamer.getOutput().getCount() == 4, "구운 감자 4개가 나와야 한다"))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(steamer.getInput().isEmpty(), "감자를 다 써야 한다");
                    helper.assertTrue(steamer.getWater() == SteamerBlockEntity.MAX_WATER - 2, "물을 2 써야 한다");
                    helper.assertBlockProperty(POS, SteamerBlock.STEAMING, false);
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    helper.useBlock(POS, player);
                    helper.assertTrue(player.getInventory().countItem(Items.BAKED_POTATO) == 4, "빈손으로 꺼내야 한다");
                })
                .thenSucceed();
    }

    /** 열원이 없거나 물이 없으면 찌지 않는다. 쪄지던 중 열원이 꺼지면 진행도를 그대로 두고 멈춘다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 300)
    public static void needsHeatAndWater(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.STONE);
        helper.setBlock(POS, ModBlocks.STEAMER.get());
        SteamerBlockEntity steamer = helper.getBlockEntity(POS);
        steamer.insert(new ItemStack(Items.POTATO, 2));
        steamer.addWater(SteamerBlockEntity.MAX_WATER);

        helper.startSequence()
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(steamer.getProgress() == 0, "돌 위에서는 찌지 않아야 한다");
                    helper.setBlock(HEAT, Blocks.CAMPFIRE);
                })
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(steamer.getProgress() > 30, "모닥불 위에서는 쪄져야 한다: " + steamer.getProgress());
                    helper.setBlock(HEAT, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
                })
                .thenExecuteAfter(2, () -> helper.assertBlockProperty(POS, SteamerBlock.STEAMING, false))
                .thenExecuteAfter(20, () -> {
                    int paused = steamer.getProgress();
                    helper.assertTrue(paused > 30 && paused < SteamingRecipe.DEFAULT_PROCESSING_TIME,
                            "꺼진 모닥불 위에서는 진행도를 둔 채 멈춰야 한다: " + paused);
                })
                .thenSucceed();
    }

    /** 대나무 6개와 대나무 반 블록 하나로 찜기 하나를 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void steamerIsCraftable(GameTestHelper helper) {
        ItemStack b = new ItemStack(Items.BAMBOO);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(
                ItemStack.EMPTY, new ItemStack(Items.BAMBOO_SLAB), ItemStack.EMPTY,
                b, ItemStack.EMPTY, b,
                b, b, b));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.STEAMER.get()) && result.getCount() == 1,
                "찜기 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    /** 물이 없으면 열원 위여도 찌지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void needsWater(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.CAMPFIRE);
        helper.setBlock(POS, ModBlocks.STEAMER.get());
        SteamerBlockEntity steamer = helper.getBlockEntity(POS);
        steamer.insert(new ItemStack(Items.POTATO, 2));
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(steamer.getProgress() == 0, "물 없이는 찌지 않아야 한다");
            helper.assertBlockProperty(POS, SteamerBlock.STEAMING, false);
            helper.succeed();
        });
    }
}
