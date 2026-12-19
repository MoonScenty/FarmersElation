package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 보리 음식: 볶은 보리(화로·훈연기·모닥불)와 보리차, 보리빵, 보리밥, 소고기 보리 수프. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BarleyFoodGameTests {
    private BarleyFoodGameTests() {
    }

    private static ItemStack fd(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", name)));
    }

    private static ItemStack barley() {
        return new ItemStack(ModItems.BARLEY.get());
    }

    private static <T extends AbstractCookingRecipe> ItemStack heat(ServerLevel level, RecipeType<T> type) {
        return level.getRecipeManager().getRecipeFor(type, new SingleRecipeInput(barley()), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack cook(ServerLevel level, ItemStack... ingredients) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < ingredients.length; i++) {
            pot.setStackInSlot(i, ingredients[i]);
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 보리를 볶고, 빵을 굽고, 냄비에서 차·밥·수프를 만든다. 쌀만 넣으면 그대로 FD 쌀밥이다. */
    @GameTest(template = "empty_5x4x5")
    public static void barleyBecomesFood(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (ItemStack roasted : List.of(heat(level, RecipeType.SMELTING), heat(level, RecipeType.SMOKING),
                heat(level, RecipeType.CAMPFIRE_COOKING))) {
            helper.assertTrue(roasted.is(ModItems.ROASTED_BARLEY.get()), "볶은 보리: " + roasted);
        }
        CraftingInput row = CraftingInput.of(3, 1, List.of(barley(), barley(), barley()));
        ItemStack bread = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, row, level)
                .map(r -> r.value().assemble(row, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(bread.is(ModItems.BARLEY_BREAD.get()) && bread.is(Tags.Items.FOODS_BREAD), "보리빵: " + bread);

        ItemStack roasted = new ItemStack(ModItems.ROASTED_BARLEY.get());
        ItemStack tea = cook(level, roasted.copy(), roasted.copy());
        helper.assertTrue(tea.is(ModItems.BARLEY_TEA.get()), "보리차: " + tea);
        ItemStack rice = cook(level, fd("rice"), barley());
        helper.assertTrue(rice.is(ModItems.BARLEY_RICE.get()), "보리밥: " + rice);
        ItemStack plain = cook(level, fd("rice"));
        helper.assertTrue(plain.is(fd("cooked_rice").getItem()), "쌀밥은 그대로: " + plain);
        ItemStack soup = cook(level, fd("minced_beef"), barley(), new ItemStack(Items.CARROT), fd("onion"));
        helper.assertTrue(soup.is(ModItems.BEEF_BARLEY_SOUP.get()), "소고기 보리 수프: " + soup);
        helper.succeed();
    }

    /** 보리차는 병이, 밥과 수프는 그릇이 남고 셋 다 편안함을 준다. 보리밥은 쌀밥보다 든든하다. */
    @GameTest(template = "empty_5x4x5")
    public static void barleyFoodEffects(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(ModItems.BARLEY_TEA.get()).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "보리차 병이 남는다");
        helper.assertTrue(food(new ItemStack(ModItems.BARLEY_TEA.get())).canAlwaysEat(), "보리차는 배불러도 마신다");
        for (Item bowl : List.of(ModItems.BARLEY_RICE.get(), ModItems.BEEF_BARLEY_SOUP.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        for (Item warm : List.of(ModItems.BARLEY_TEA.get(), ModItems.BARLEY_RICE.get(), ModItems.BEEF_BARLEY_SOUP.get())) {
            helper.assertTrue(food(new ItemStack(warm)).effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)), "편안함: " + warm);
        }
        helper.assertTrue(food(new ItemStack(ModItems.BARLEY_RICE.get())).nutrition() > food(fd("cooked_rice")).nutrition(),
                "보리밥이 쌀밥보다 든든하다");
        helper.succeed();
    }

    private static FoodProperties food(ItemStack stack) {
        return stack.get(DataComponents.FOOD);
    }
}
