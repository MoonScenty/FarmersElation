package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.block.PieBlock;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 새 과일 쓰임새: 압착 주스, 조리 냄비 요리(콤포트·배숙), 놓고 떠먹는 체리 파이. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FruitUsesGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private FruitUsesGameTests() {
    }

    private static void assertRecipe(GameTestHelper helper, String id, Item result) {
        var holder = helper.getLevel().getRecipeManager().byKey(FarmersElation.id(id));
        helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
        ItemStack out = holder.get().value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(out.is(result), id + " 결과: " + out);
    }

    /** 압착기로 레몬즙·복숭아 주스·배 주스, 조리 냄비로 콤포트·배숙. 주스는 마시면 병이, 그릇 요리는 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void fruitDrinksAndBowlsHaveRecipes(GameTestHelper helper) {
        assertRecipe(helper, "pressing/lemon_juice", ModItems.LEMON_JUICE.get());
        assertRecipe(helper, "pressing/peach_juice", ModItems.PEACH_JUICE.get());
        assertRecipe(helper, "pressing/pear_juice", ModItems.PEAR_JUICE.get());
        assertRecipe(helper, "cooking/peach_compote", ModItems.PEACH_COMPOTE.get());
        assertRecipe(helper, "cooking/steamed_pear", ModItems.STEAMED_PEAR.get());
        assertRecipe(helper, "cutting/cherry_pie", ModItems.CHERRY_PIE_SLICE.get());
        for (Item juice : List.of(ModItems.LEMON_JUICE.get(), ModItems.PEACH_JUICE.get(), ModItems.PEAR_JUICE.get())) {
            helper.assertTrue(new ItemStack(juice).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "병이 남는다: " + juice);
            helper.assertTrue(new ItemStack(juice).is(Tags.Items.DRINKS_JUICE), "주스 태그: " + juice);
        }
        for (Item bowl : List.of(ModItems.PEACH_COMPOTE.get(), ModItems.STEAMED_PEAR.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        var food = new ItemStack(ModItems.STEAMED_PEAR.get()).getFoodProperties(null);
        helper.assertTrue(food != null && food.effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)),
                "배숙은 편안함 효과");
        helper.succeed();
    }

    /** 달콤한 베리부터 공허베리까지 어느 베리든 둘이면 베리 주스 한 병이 된다. 드래곤베리는 그대로 드래곤 과즙이고, 하나로는 모자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void anyBerryPressesIntoBerryJuice(GameTestHelper helper) {
        for (Item berry : List.of(Items.SWEET_BERRIES, Items.GLOW_BERRIES, ModItems.STRAWBERRY.get(), ModItems.SOUL_BERRY.get(),
                ModItems.MOONLIGHT_BERRY.get(), ModItems.VOID_BERRY.get(), ModItems.STARLIGHT_STRAWBERRY.get())) {
            helper.assertTrue(press(helper, berry, 2).is(ModItems.BERRY_JUICE.get()), "베리 주스: " + berry);
            helper.assertTrue(press(helper, berry, 1).isEmpty(), "하나로는 모자란다: " + berry);
        }
        helper.assertTrue(press(helper, ModItems.DRAGON_BERRY.get(), 2).is(ModItems.DRAGON_JUICE.get()), "드래곤 과즙은 그대로");
        helper.assertTrue(new ItemStack(ModItems.BERRY_JUICE.get()).is(Tags.Items.DRINKS_JUICE), "주스 태그");
        helper.succeed();
    }

    private static ItemStack press(GameTestHelper helper, Item fruit, int count) {
        var level = helper.getLevel();
        var input = new me.moonscenty.farmerselation.recipe.PressingInput(new ItemStack(fruit, count), new ItemStack(Items.GLASS_BOTTLE));
        return level.getRecipeManager().getRecipeFor(me.moonscenty.farmerselation.registry.ModRecipes.PRESSING.get(), input, level)
                .map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 체리 파이: 밀·체리·설탕·FD 파이 껍질로 굽고, 조각 넷을 모아도 파이. */
    @GameTest(template = "empty_5x4x5")
    public static void cherryPieRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack w = new ItemStack(Items.WHEAT), c = new ItemStack(ModItems.CHERRY.get()), s = new ItemStack(Items.SUGAR);
        ItemStack crust = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get());
        CraftingInput grid = CraftingInput.of(3, 3, List.of(w, w, w, c, c, c, s, crust, s));
        ItemStack pie = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(pie.is(ModItems.CHERRY_PIE.get()), "체리 파이: " + pie);
        ItemStack slice = new ItemStack(ModItems.CHERRY_PIE_SLICE.get());
        CraftingInput slices = CraftingInput.of(2, 2, List.of(slice, slice, slice, slice));
        ItemStack back = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, slices, level)
                .map(r -> r.value().assemble(slices, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(back.is(ModItems.CHERRY_PIE.get()), "조각 넷 → 파이: " + back);
        helper.succeed();
    }

    /** 놓은 체리 파이를 칼로 누르면 한 조각이 나오고, 네 번째 조각에 파이가 사라진다. 부수면 아무것도 안 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void placedCherryPieIsSlicedWithKnife(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, ModBlocks.CHERRY_PIE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.IRON_KNIFE.get()));
        helper.useBlock(POS, player);
        helper.assertBlockProperty(POS, PieBlock.BITES, 1);
        helper.assertItemEntityPresent(ModItems.CHERRY_PIE_SLICE.get(), POS, 2.0);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertBlockNotPresent(ModBlocks.CHERRY_PIE.get(), POS);
        var drops = net.minecraft.world.level.block.Block.getDrops(ModBlocks.CHERRY_PIE.get().defaultBlockState(),
                helper.getLevel(), helper.absolutePos(POS), null);
        helper.assertTrue(drops.isEmpty(), "부수면 남는 것이 없다: " + drops);
        helper.succeed();
    }
}
