package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import me.moonscenty.farmerselation.recipe.DryingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DryingRackGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private DryingRackGameTests() {
    }

    /** 건조대 틀 윗면은 10.5px이다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingRackIsTenAndHalfPixelsTall(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DRYING_RACK.get());
        double top = helper.getBlockState(POS)
                .getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty()).max(Direction.Axis.Y);
        helper.assertTrue(Math.abs(top - 10.5 / 16.0) < 1e-6, "건조대 높이는 10.5px이어야 한다: " + top * 16);
        helper.succeed();
    }

    /**
     * 포도를 든 채 우클릭하면 한 알씩 올라가고, 반나절이 지나면 그 자리에서 건포도가 된다.
     * 빈손 우클릭으로 건포도를 꺼낸다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void driesGrapesIntoRaisins(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DRYING_RACK.get());
        DryingRackBlockEntity rack = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RED_GRAPE.get(), 3));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "한 번에 한 알씩 올라가야 한다");
        helper.assertTrue(rack.getItem(0).is(ModItems.RED_GRAPE.get()) && rack.getItem(1).is(ModItems.RED_GRAPE.get()),
                "두 칸에 포도가 있어야 한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.assertTrue(rack.getItem(0).is(ModItems.RED_GRAPE.get()), "빈손으로는 덜 마른 포도를 꺼내지 않는다");

        dry(helper, rack, DryingRecipe.DEFAULT_PROCESSING_TIME - 1);
        helper.assertTrue(rack.getItem(0).is(ModItems.RED_GRAPE.get()), "반나절이 되기 전에는 포도 그대로다");
        dry(helper, rack, 1);
        helper.assertTrue(rack.getItem(0).is(ModItems.RAISINS.get()) && rack.getItem(1).is(ModItems.RAISINS.get()),
                "반나절이 지나면 건포도가 된다");

        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.RAISINS.get()) == 1, "빈손으로 건포도를 하나 꺼낸다");
        helper.assertTrue(rack.getItem(0).isEmpty() && rack.getItem(1).is(ModItems.RAISINS.get()),
                "하나만 꺼내야 한다");
        helper.succeed();
    }

    /** 네 칸이 다 차면 더 올라가지 않는다. 웅크리고 빈손 우클릭하면 덜 마른 재료를 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingRackHoldsFourAndSneakTakesRaw(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DRYING_RACK.get());
        DryingRackBlockEntity rack = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BEEF, 6));
        for (int i = 0; i < 6; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "네 덩이만 올라가야 한다");
        helper.assertFalse(rack.hasEmptySlot(), "네 칸이 다 차야 한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(Items.BEEF) == 1, "웅크리면 날고기를 하나 꺼낸다");
        helper.assertTrue(rack.getItem(3).isEmpty(), "뒤 칸부터 꺼낸다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        player.setShiftKeyDown(false);
        helper.useBlock(POS, player);
        helper.assertTrue(rack.getItem(3).isEmpty(), "말릴 수 없는 것은 올라가지 않는다");
        helper.succeed();
    }

    /**
     * 하늘이 트인 곳에 비가 오면 진행도를 그대로 두고 멈추고, 지붕을 씌우면 비가 와도 마른다.
     * 테스트 구역은 방벽(barrier) 천장으로 덮여 있어 지붕 아래로 여겨지므로, 이 칸 위 천장만 잠시 걷어 낸다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void dryingRackStopsInRain(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DRYING_RACK.get());
        DryingRackBlockEntity rack = helper.getBlockEntity(POS);
        rack.place(new ItemStack(Items.KELP));
        dry(helper, rack, 10);
        ServerLevel level = helper.getLevel();
        BlockPos ceiling = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, helper.absolutePos(POS)).below();
        BlockState ceilingState = level.getBlockState(ceiling);
        float rain = level.getRainLevel(1.0F);
        try {
            if (ceilingState.is(Blocks.BARRIER)) {
                level.setBlock(ceiling, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            level.setRainLevel(1.0F);
            helper.assertFalse(rack.canDry(), "비를 맞으면 마르지 않아야 한다");
            dry(helper, rack, 10);
            helper.assertTrue(rack.getProgress(0) == 10, "비 오는 동안 진행도가 그대로여야 한다: " + rack.getProgress(0));

            helper.setBlock(POS.above(2), Blocks.OAK_PLANKS);
            helper.assertTrue(rack.canDry(), "지붕 아래에서는 비가 와도 마른다");
            dry(helper, rack, 10);
            helper.assertTrue(rack.getProgress(0) == 20, "지붕 아래에서는 진행도가 올라야 한다: " + rack.getProgress(0));
        } finally {
            level.setRainLevel(rain);
            if (ceilingState.is(Blocks.BARRIER)) {
                level.setBlock(ceiling, ceilingState, Block.UPDATE_CLIENTS);
            }
        }
        helper.succeed();
    }

    /** 실 셋, 막대 다섯으로 건조대 하나를 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingRackIsCraftable(GameTestHelper helper) {
        ItemStack s = new ItemStack(Items.STRING);
        ItemStack t = new ItemStack(Items.STICK);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(s, s, s, t, t, t, t, ItemStack.EMPTY, t));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.DRYING_RACK.get()) && result.getCount() == 1,
                "건조대 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    /** 포도 열두 품종은 모두 건포도, 소·돼지·양·토끼 날고기는 육포, 다시마는 말린 다시마가 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingRecipesCoverGrapesAndMeat(GameTestHelper helper) {
        ModBlocks.GRAPE_VINES.forEach(vine -> assertDries(helper, vine.get().getGrape().asItem(), ModItems.RAISINS.get()));
        for (Item meat : List.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.RABBIT)) {
            assertDries(helper, meat, ModItems.JERKY.get());
        }
        assertDries(helper, Items.KELP, Items.DRIED_KELP);
        helper.assertTrue(ModItems.RAISINS.get().getDefaultInstance().has(DataComponents.FOOD), "건포도는 음식이다");
        helper.assertTrue(ModItems.JERKY.get().getDefaultInstance().has(DataComponents.FOOD), "육포는 음식이다");
        helper.succeed();
    }

    private static void assertDries(GameTestHelper helper, Item input, Item expected) {
        SingleRecipeInput recipeInput = new SingleRecipeInput(new ItemStack(input));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(ModRecipes.DRYING.get(), recipeInput, helper.getLevel())
                .map(recipe -> recipe.value().assemble(recipeInput, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(expected), input + " 을 말리면 " + expected + " 이어야 한다: " + result);
    }

    /** 건조대 틱을 n번 바로 돌린다 (반나절을 기다리지 않으려고). */
    private static void dry(GameTestHelper helper, DryingRackBlockEntity rack, int ticks) {
        BlockPos pos = helper.absolutePos(POS);
        for (int i = 0; i < ticks; i++) {
            DryingRackBlockEntity.serverTick(helper.getLevel(), pos, rack.getBlockState(), rack);
        }
    }
}
