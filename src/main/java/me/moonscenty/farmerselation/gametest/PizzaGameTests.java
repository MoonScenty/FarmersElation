package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.block.PieBlock;

/** 피자: 반죽대에서 날 치즈 피자, 조합대에서 토핑, 화덕에서 굽기, 칼로 자르기. 치즈 요리 레시피. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PizzaGameTests {
    private static final BlockPos SUPPORT = new BlockPos(2, 1, 2);
    private static final BlockPos POS = SUPPORT.above();

    private PizzaGameTests() {
    }

    /** 반죽대에 밀가루 반죽·토마토 소스·치즈 조각 둘을 올려 반죽하면 날 치즈 피자가 나오고 그릇이 돌아온다. */
    @GameTest(template = "empty_5x4x5")
    public static void kneadingBoardMakesRawCheesePizza(GameTestHelper helper) {
        helper.setBlock(SUPPORT, Blocks.STONE);
        helper.setBlock(POS, ModBlocks.KNEADING_BOARD.get());
        KneadingBoardBlockEntity board = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (ItemStack stack : List.of(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get()),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.TOMATO_SAUCE.get()),
                new ItemStack(ModItems.CHEESE_SLICE.get(), 2))) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            helper.useBlock(POS, player);
        }
        helper.assertTrue(board.getRequiredKneads() == KneadingRecipe.DEFAULT_KNEADS, "맞는 레시피: " + board.getRequiredKneads());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (int i = 0; i < KneadingRecipe.DEFAULT_KNEADS; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(board.getOutput().is(ModItems.RAW_CHEESE_PIZZA.get()), "날 치즈 피자: " + board.getOutput());
        helper.assertTrue(player.getInventory().countItem(Items.BOWL) == 1, "토마토 소스 그릇을 돌려받는다");
        helper.succeed();
    }

    /** 날 치즈 피자에 버섯 둘 또는 훈제 고기를 얹고, 세 날 피자 모두 화덕에서 구운 피자가 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void toppingsAndBaking(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack raw = new ItemStack(ModItems.RAW_CHEESE_PIZZA.get());
        helper.assertTrue(craft(level, raw, new ItemStack(Items.BROWN_MUSHROOM), new ItemStack(Items.RED_MUSHROOM))
                .is(ModItems.RAW_MUSHROOM_PIZZA.get()), "버섯 피자");
        helper.assertTrue(craft(level, raw, new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get()))
                .is(ModItems.RAW_SMOKED_MEAT_PIZZA.get()), "훈제 햄으로 훈제 고기 피자");
        helper.assertTrue(craft(level, raw, new ItemStack(ModItems.SMOKED_CHICKEN.get()))
                .is(ModItems.RAW_SMOKED_MEAT_PIZZA.get()), "훈제 닭으로 훈제 고기 피자");
        for (List<Item> pair : List.of(List.of(ModItems.RAW_CHEESE_PIZZA.get(), ModItems.CHEESE_PIZZA.get()),
                List.of(ModItems.RAW_MUSHROOM_PIZZA.get(), ModItems.MUSHROOM_PIZZA.get()),
                List.of(ModItems.RAW_MARGHERITA_PIZZA.get(), ModItems.MARGHERITA_PIZZA.get()),
                List.of(ModItems.RAW_HAWAIIAN_PIZZA.get(), ModItems.HAWAIIAN_PIZZA.get()),
                List.of(ModItems.RAW_SMOKED_MEAT_PIZZA.get(), ModItems.SMOKED_MEAT_PIZZA.get()))) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(pair.get(0)));
            ItemStack baked = level.getRecipeManager().getRecipeFor(ModRecipes.BAKING.get(), input, level).orElseThrow()
                    .value().assemble(input, level.registryAccess());
            helper.assertTrue(baked.is(pair.get(1)), pair.get(0) + " -> " + baked);
        }
        helper.succeed();
    }

    /** 피자 한 판을 칼로 네 번 자르면 조각 넷이 나오고 없어진다. 한 번 자르고 부수면 남은 세 조각이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void pizzaSlicesWithKnife(GameTestHelper helper) {
        for (List<Object> pizza : List.<List<Object>>of(List.of(ModBlocks.CHEESE_PIZZA.get(), ModItems.CHEESE_PIZZA_SLICE.get()),
                List.of(ModBlocks.MUSHROOM_PIZZA.get(), ModItems.MUSHROOM_PIZZA_SLICE.get()),
                List.of(ModBlocks.MARGHERITA_PIZZA.get(), ModItems.MARGHERITA_PIZZA_SLICE.get()),
                List.of(ModBlocks.HAWAIIAN_PIZZA.get(), ModItems.HAWAIIAN_PIZZA_SLICE.get()),
                List.of(ModBlocks.SMOKED_MEAT_PIZZA.get(), ModItems.SMOKED_MEAT_PIZZA_SLICE.get()))) {
            Block block = (Block) pizza.get(0);
            Item slice = (Item) pizza.get(1);
            helper.setBlock(SUPPORT, Blocks.STONE);
            helper.setBlock(POS, block);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND,
                    new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.FLINT_KNIFE.get()));
            for (int i = 0; i < 4; i++) {
                helper.useBlock(POS, player);
            }
            helper.assertBlockNotPresent(block, POS);
            int got = player.getInventory().countItem(slice) + count(helper, slice);
            helper.assertTrue(got == 4, block + " 조각 넷: " + got);
            clearDrops(helper);

            helper.setBlock(POS, block.defaultBlockState().setValue(PieBlock.BITES, 1));
            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
            helper.assertTrue(count(helper, slice) == 3, block + " 남은 세 조각: " + count(helper, slice));
            clearDrops(helper);
            helper.setBlock(POS, block);
            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
            helper.assertTrue(count(helper, block.asItem()) == 1, block + " 자르지 않았으면 한 판 그대로");
            clearDrops(helper);
        }
        helper.succeed();
    }

    /** 버터 감자구이·치즈 떡볶이는 조합대, 치즈 오믈렛은 FD 조리 냄비 레시피가 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void cheeseDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(craft(level, new ItemStack(Items.BAKED_POTATO), new ItemStack(ModItems.BUTTER.get()),
                new ItemStack(ModItems.GREEN_ONION.get())).is(ModItems.BUTTER_POTATO.get()), "버터 감자구이");
        helper.assertTrue(craft(level, new ItemStack(ModItems.TTEOKBOKKI.get()), new ItemStack(ModItems.CHEESE_SLICE.get()))
                .is(ModItems.CHEESE_TTEOKBOKKI.get()), "치즈 떡볶이");
        var omelette = level.getRecipeManager().byKey(FarmersElation.id("cooking/cheese_omelette")).orElseThrow();
        helper.assertTrue(omelette.value().getResultItem(level.registryAccess()).is(ModItems.CHEESE_OMELETTE.get()),
                "치즈 오믈렛");
        helper.succeed();
    }

    private static ItemStack craft(ServerLevel level, ItemStack... stacks) {
        CraftingInput grid = CraftingInput.of(stacks.length, 1, List.of(stacks));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static int count(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3)).stream()
                .filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static void clearDrops(GameTestHelper helper) {
        helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3))
                .forEach(ItemEntity::discard);
    }
}
