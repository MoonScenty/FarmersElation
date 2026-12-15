package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.contents.TranslatableContents;
import me.moonscenty.farmerselation.registry.ModRecipes;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.recipe.PressingInput;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.block.FoodPressBlock;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoodPressGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private FoodPressGameTests() {
    }

    /** 주둥이는 놓은 방향(앞쪽)에 있고, 기둥은 그 좌우에 있다. 높이는 한 칸이다. */
    @GameTest(template = "empty_5x4x5")
    public static void spoutFacesFront(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get().defaultBlockState().setValue(FoodPressBlock.FACING, Direction.NORTH));
        VoxelShape north = shape(helper);
        helper.assertTrue(north.max(Direction.Axis.Y) == 1.0, "한 칸 높이여야 한다");
        helper.assertTrue(contains(north, 8, 1, 0.5) && !contains(north, 8, 1, 15.5), "북쪽: 주둥이는 북쪽");
        helper.assertTrue(contains(north, 2, 8, 8) && contains(north, 14, 8, 8), "북쪽: 기둥은 동서");

        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get().defaultBlockState().setValue(FoodPressBlock.FACING, Direction.EAST));
        VoxelShape east = shape(helper);
        helper.assertTrue(contains(east, 15.5, 1, 8) && !contains(east, 0.5, 1, 8), "동쪽: 주둥이는 동쪽");
        helper.assertTrue(contains(east, 8, 8, 2) && contains(east, 8, 8, 14), "동쪽: 기둥은 남북");
        helper.succeed();
    }

    /**
     * 오렌지 2개를 통에 넣고 유리병을 주둥이 앞에 놓은 뒤 빈손으로 4번 돌리면 오렌지 주스 1병.
     * 다 짜면 빈손 우클릭으로 꺼낸다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void playerPressesOrangeJuice(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ORANGE.get(), 2));
        helper.useBlock(POS, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
        helper.useBlock(POS, player);
        helper.assertTrue(press.getInput().getCount() == 2 && press.getContainer().getCount() == 2,
                "오렌지 2개는 통에, 병 2개는 주둥이 앞에 들어가야 한다");
        helper.assertTrue(press.getRequiredTurns() == 4, "4번 돌려야 한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (int i = 0; i < 3; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(press.getProgress() == 3 && press.getOutput().isEmpty(), "3번으로는 아직이다");
        helper.useBlock(POS, player);
        helper.assertTrue(press.getOutput().is(ModItems.ORANGE_JUICE.get()) && press.getOutput().getCount() == 1,
                "4번째에 오렌지 주스 1병이 나와야 한다");
        helper.assertTrue(press.getInput().isEmpty() && press.getContainer().getCount() == 1,
                "오렌지 2개와 병 1개를 써야 한다");

        helper.useBlock(POS, player); // 짤 것이 없으니 꺼낸다
        helper.assertTrue(player.getInventory().countItem(ModItems.ORANGE_JUICE.get()) == 1, "빈손으로 꺼내야 한다");
        helper.succeed();
    }

    /** 올리브 4개와 유리병 하나로 올리브유 1병 (설계 문서 3.4). 올리브 3개로는 돌지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void pressesOliveOil(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(POS);
        press.insertIngredient(new ItemStack(ModItems.OLIVE.get(), 3));
        press.insertContainer(new ItemStack(Items.GLASS_BOTTLE));
        helper.assertFalse(press.turn(), "올리브 3개로는 돌지 않아야 한다");

        press.insertIngredient(new ItemStack(ModItems.OLIVE.get()));
        for (int i = 0; i < 4; i++) {
            press.turn();
        }
        helper.assertTrue(press.getOutput().is(ModItems.OLIVE_OIL.get()) && press.getInput().isEmpty()
                && press.getContainer().isEmpty(), "올리브유 1병이 나오고 올리브 4개와 병을 써야 한다");
        helper.succeed();
    }

    /** 병이 없으면 손잡이가 돌지 않는다. 과일이 아닌 것은 들어가지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void needsBottleToPress(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
        helper.useBlock(POS, player);
        helper.assertTrue(press.getInput().isEmpty() && press.getContainer().isEmpty(), "흙은 안 들어가야 한다");

        press.insertIngredient(new ItemStack(Items.APPLE, 2));
        helper.assertFalse(press.turn(), "병 없이는 돌지 않아야 한다");
        helper.assertTrue(press.getProgress() == 0, "진행도는 그대로");

        press.insertContainer(new ItemStack(Items.GLASS_BOTTLE));
        helper.assertTrue(press.turn(), "병을 놓으면 돌아야 한다");
        helper.succeed();
    }

    /** Jade 경고: 짤 만큼 재료가 있는데 병만 없을 때만 "병이 필요해요". 재료가 모자라면 아니다. */
    @GameTest(template = "empty_5x4x5")
    public static void reportsMissingBottle(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(POS);
        helper.assertFalse(press.isMissingContainer(), "빈 압착기는 경고가 없다");

        press.insertIngredient(new ItemStack(Items.APPLE));
        helper.assertFalse(press.isMissingContainer(), "사과 1개는 모자라서 병 경고가 아니다");
        press.insertIngredient(new ItemStack(Items.APPLE));
        helper.assertTrue(press.isMissingContainer(), "사과 2개에 병이 없으면 경고");

        press.insertContainer(new ItemStack(Items.GLASS_BOTTLE));
        helper.assertFalse(press.isMissingContainer(), "병을 놓으면 경고가 없어진다");
        helper.succeed();
    }

    /** 웅크리고 빈손 우클릭하면 용기, 그다음 재료 순으로 돌려받고, 재료를 빼면 진행도가 처음으로. */
    @GameTest(template = "empty_5x4x5")
    public static void sneakTakesContentsBack(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(POS);
        press.insertIngredient(new ItemStack(Items.APPLE, 2));
        press.insertContainer(new ItemStack(Items.GLASS_BOTTLE));
        press.turn();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);

        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 1 && press.getInput().getCount() == 2,
                "먼저 병을 돌려받는다");
        player.getInventory().clearContent(); // 돌려받은 병이 손에 들리면 다음 우클릭에 도로 들어간다
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(Items.APPLE) == 2 && press.getProgress() == 0,
                "그다음 사과를 돌려받고 진행도는 0");
        helper.succeed();
    }

    /** 막대 2, 철 주괴 1, 판자 2, 나무통 1, 나무 반 블록 3으로 압착기 하나. 나무 종류는 섞어도 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void foodPressIsCraftable(GameTestHelper helper) {
        ItemStack stick = new ItemStack(Items.STICK);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(
                stick, new ItemStack(Items.IRON_INGOT), stick,
                new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.BARREL), new ItemStack(Items.SPRUCE_PLANKS),
                new ItemStack(Items.BIRCH_SLAB), new ItemStack(Items.OAK_SLAB), new ItemStack(Items.CHERRY_SLAB)));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.FOOD_PRESS.get()) && result.getCount() == 1,
                "압착기 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    /** 부수면 통과 주둥이 앞의 것도 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsContents(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(POS);
        press.insertIngredient(new ItemStack(ModItems.ORANGE.get(), 3));
        press.insertContainer(new ItemStack(Items.GLASS_BOTTLE, 2));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.ORANGE.get(), POS, 2.0, 3);
        helper.assertItemEntityCountIs(Items.GLASS_BOTTLE, POS, 2.0, 2);
        helper.assertItemEntityCountIs(ModItems.FOOD_PRESS.get(), POS, 2.0, 1);
        helper.succeed();
    }

    /** 주스를 마시면 배고픔이 차고 빈 병이 남는다. 배가 불러도 마실 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void drinkingJuiceLeavesBottle(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(10);
        ItemStack juice = new ItemStack(ModItems.APPLE_JUICE.get());
        helper.assertTrue(juice.getFoodProperties(player).canAlwaysEat(), "배가 불러도 마실 수 있어야 한다");
        player.setItemInHand(InteractionHand.MAIN_HAND, juice);
        ItemStack left = juice.finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 16, "배고픔 6칸이 차야 한다: " + player.getFoodData().getFoodLevel());
        helper.assertTrue(left.is(Items.GLASS_BOTTLE), "빈 병이 남아야 한다: " + left);
        helper.succeed();
    }

    private static VoxelShape shape(GameTestHelper helper) {
        return helper.getBlockState(POS).getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty());
    }

    private static boolean contains(VoxelShape shape, double x, double y, double z) {
        Vec3 point = new Vec3(x / 16, y / 16, z / 16);
        return shape.toAabbs().stream().anyMatch(box -> box.contains(point));
    }

    /** 포도 2개 + 빈 병을 짜면 그 품종이 담긴 포도 주스. 하나로는 안 짜진다. 이름과 색도 품종을 따른다. */
    @GameTest(template = "empty_5x4x5")
    public static void grapesPressIntoVarietyJuice(GameTestHelper helper) {
        for (var vine : ModBlocks.GRAPE_VINES) {
            Item grape = vine.get().getGrape().asItem();
            PressingInput input = new PressingInput(new ItemStack(grape, 2), new ItemStack(Items.GLASS_BOTTLE));
            ItemStack juice = helper.getLevel().getRecipeManager()
                    .getRecipeFor(ModRecipes.PRESSING.get(), input, helper.getLevel())
                    .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(juice.is(ModItems.GRAPE_JUICE.get()) && juice.get(ModDataComponents.GRAPE.get()) == grape,
                    grape + " 2개를 짜면 그 품종 포도 주스여야 한다: " + juice + " " + juice.getComponents());
            helper.assertTrue(juice.getHoverName().getContents() instanceof TranslatableContents name
                            && name.getKey().equals("item.farmerselation.grape_juice." + vine.getId().getPath().replace("_vine", "")),
                    "품종 이름이 붙어야 한다: " + juice.getHoverName());
            helper.assertTrue(helper.getLevel().getRecipeManager().getRecipeFor(ModRecipes.PRESSING.get(),
                            new PressingInput(new ItemStack(grape, 1), new ItemStack(Items.GLASS_BOTTLE)),
                            helper.getLevel()).isEmpty(), grape + " 하나로는 짜지 않는다");
        }
        helper.assertTrue(GrapeDrinkItem.colorOf(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.RED_GRAPE.get()))
                        .intValue() != GrapeDrinkItem.colorOf(
                        GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.WHITE_GRAPE.get())).intValue(),
                "품종마다 과즙 색이 다르다");
        helper.succeed();
    }
}
