package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.ServingPlateBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 서빙 접시: 담기와 집기, 그 자리에서 먹기, 호퍼와 비교기, 받침과 제작 (설계 문서 3.2). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ServingPlateGameTests {
    private static final BlockPos PLATE = new BlockPos(2, 2, 2);

    private ServingPlateGameTests() {
    }

    private static ServingPlateBlockEntity plate(GameTestHelper helper) {
        helper.setBlock(PLATE.below(), Blocks.STONE);
        helper.setBlock(PLATE, ModBlocks.SERVING_PLATE.get());
        return helper.getBlockEntity(PLATE);
    }

    private static void use(GameTestHelper helper, Player player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        helper.useBlock(PLATE, player);
    }

    private static int count(Player player, ItemLike item) {
        return player.getInventory().countItem(item.asItem());
    }

    /** 한 가지 음식을 네 개까지 담는다. 다른 음식, 마실 것, 음식이 아닌 것은 받지 않는다. 웅크리면 하나씩, 비면 접시를 집는다. */
    @GameTest(template = "empty_5x4x5")
    public static void holdsFourOfOneFood(GameTestHelper helper) {
        ServingPlateBlockEntity plate = plate(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item refused : new Item[] {Items.COBBLESTONE, Items.HONEY_BOTTLE, ModItems.BEER_MUG.get()}) {
            helper.assertFalse(plate.canServe(new ItemStack(refused)), "담지 않는다: " + refused);
        }
        ItemStack bread = new ItemStack(Items.BREAD, 6);
        for (int i = 0; i < 4; i++) {
            use(helper, player, bread);
        }
        helper.assertTrue(plate.getFood().is(Items.BREAD) && plate.getFood().getCount() == 4 && bread.getCount() == 2, "빵 넷: " + plate.getFood());
        helper.assertFalse(plate.canServe(bread), "가득 찼다");
        helper.assertTrue(plate.signal() == 15, "가득 찬 접시의 비교기: " + plate.signal());
        player.getInventory().clearContent();
        player.setShiftKeyDown(true);
        use(helper, player, ItemStack.EMPTY);
        helper.assertTrue(count(player, Items.BREAD) == 1 && plate.getFood().getCount() == 3, "웅크리면 하나 집는다");
        helper.assertFalse(plate.canServe(new ItemStack(Items.APPLE)), "다른 음식과 섞지 않는다");
        for (int i = 0; i < 4; i++) {
            player.getInventory().clearContent();
            use(helper, player, ItemStack.EMPTY);
        }
        helper.assertTrue(count(player, ModItems.SERVING_PLATE.get()) == 1, "빈 접시는 접시째 집는다");
        helper.assertBlockPresent(Blocks.AIR, PLATE);
        helper.succeed();
    }

    /** 배고프면 빈손으로 먹고 그릇이 남는다 (바닐라와 FD 그릇 요리). 배부르면 먹지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void eatsFromThePlate(GameTestHelper helper) {
        ServingPlateBlockEntity plate = plate(helper);
        for (ItemLike dish : new ItemLike[] {Items.MUSHROOM_STEW, vectorwing.farmersdelight.common.registry.ModItems.FRIED_RICE.get()}) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            use(helper, player, new ItemStack(dish));
            helper.assertTrue(plate.getFood().is(dish.asItem()) && player.getMainHandItem().isEmpty(), "담는다: " + dish);
            player.getFoodData().setFoodLevel(20);
            use(helper, player, ItemStack.EMPTY);
            helper.assertTrue(plate.getFood().getCount() == 1, "배부르면 먹지 않는다: " + dish);
            player.getFoodData().setFoodLevel(6);
            use(helper, player, ItemStack.EMPTY);
            helper.assertTrue(plate.getFood().isEmpty() && player.getFoodData().getFoodLevel() > 6, "먹는다: " + dish + " " + player.getFoodData().getFoodLevel());
            helper.assertTrue(count(player, Items.BOWL) == 1 && count(player, dish) == 0, "그릇만 남는다: " + dish);
        }
        Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        plate.serve(new ItemStack(Items.BREAD));
        creative.getFoodData().setFoodLevel(6);
        use(helper, creative, ItemStack.EMPTY);
        helper.assertTrue(plate.getFood().isEmpty() && count(creative, Items.BREAD) == 0, "크리에이티브에서 음식이 늘지 않는다");
        helper.succeed();
    }

    /** 호퍼는 위·옆에서 채우고 아래로 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void hopperServesAndClears(GameTestHelper helper) {
        ServingPlateBlockEntity plate = plate(helper);
        BlockPos at = helper.absolutePos(PLATE);
        var top = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, at, Direction.UP);
        var bottom = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, at, Direction.DOWN);
        ItemStack left = top.insertItem(0, new ItemStack(Items.COOKED_BEEF, 10), false);
        helper.assertTrue(left.getCount() == 6 && plate.getFood().getCount() == 4, "넷만 들어간다: " + left);
        helper.assertTrue(top.insertItem(0, new ItemStack(Items.DIRT), true).getCount() == 1, "흙은 안 받는다");
        helper.assertTrue(top.extractItem(0, 1, true).isEmpty() && bottom.extractItem(0, 1, false).is(Items.COOKED_BEEF), "아래로만 꺼낸다");
        helper.assertTrue(plate.getFood().getCount() == 3, "셋 남는다");
        helper.succeed();
    }

    /** 받침이 사라지면 접시와 음식이 떨어진다. 벽돌 셋과 하얀 염료로 두 장을 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void plateFallsWithItsFoodAndRecipe(GameTestHelper helper) {
        ServingPlateBlockEntity plate = plate(helper);
        plate.serve(new ItemStack(Items.BREAD));
        ItemStack e = ItemStack.EMPTY;
        ItemStack b = new ItemStack(Items.BRICK);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(e, new ItemStack(Items.WHITE_DYE), e, b, b, b));
        var found = helper.getLevel().getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(found.size() == 1, "제작법 하나: " + found);
        ItemStack made = found.get(0).value().assemble(grid, helper.getLevel().registryAccess());
        helper.assertTrue(made.is(ModItems.SERVING_PLATE.get()) && made.getCount() == 2, "접시 2장: " + made);

        helper.setBlock(PLATE.below(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, PLATE);
        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(ModItems.SERVING_PLATE.get(), PLATE, 3.0);
            helper.assertItemEntityPresent(Items.BREAD, PLATE, 3.0);
        });
    }
}
