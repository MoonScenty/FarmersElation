package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 화덕에 굽는 빵과 디저트: 바게트, 우유 식빵, 프레첼, 베이글, 치즈케이크, 마카롱. 냄비에 굳히는 푸딩. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BreadAndDessertGameTests {
    private static final Item O = Items.AIR;

    private BreadAndDessertGameTests() {
    }

    private static CraftingInput grid(int width, int height, Item... items) {
        return CraftingInput.of(width, height, java.util.Arrays.stream(items).map(i -> i == O ? ItemStack.EMPTY : new ItemStack(i)).toList());
    }

    private static void crafts(GameTestHelper helper, CraftingInput grid, Item result, int count) {
        ServerLevel level = helper.getLevel();
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개: " + made);
    }

    /** 반죽을 빚는 모양대로 날 빵이 나온다. 마카롱은 잼 네 가지 모두로 되고 빈 병이 남는다. 우유 식빵은 반죽대 레시피다. */
    @GameTest(template = "empty_5x4x5")
    public static void shapesDough(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item d = vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), cheese = ModItems.CHEESE_SLICE.get();
        crafts(helper, grid(2, 2, O, d, d, O), ModItems.RAW_BAGUETTE.get(), 1);
        crafts(helper, grid(3, 3, O, d, O, d, O, d, O, d, O), ModItems.RAW_BAGEL.get(), 4);
        crafts(helper, grid(3, 2, d, ModItems.BUTTER.get(), d, O, d, O), ModItems.RAW_PRETZEL.get(), 4);
        crafts(helper, grid(3, 2, vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get(), cheese, cheese, Items.EGG, Items.SUGAR, ModItems.LEMON.get()),
                ModItems.RAW_CHEESECAKE.get(), 2);
        for (Item jam : List.of(ModItems.STRAWBERRY_JAM.get(), ModItems.CHERRY_JAM.get(), ModItems.PEACH_JAM.get(), ModItems.GRAPE_JAM.get(), ModItems.BLUEBERRY_JAM.get(), ModItems.RASPBERRY_JAM.get(), ModItems.BLACKBERRY_JAM.get(), ModItems.PLUM_JAM.get(), ModItems.CRANBERRY_JAM.get())) {
            CraftingInput macaron = grid(2, 2, ModItems.WHEAT_FLOUR.get(), Items.SUGAR, Items.EGG, jam);
            crafts(helper, macaron, ModItems.RAW_MACARON.get(), 4);
            helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, macaron, level).stream()
                    .anyMatch(s -> s.is(Items.GLASS_BOTTLE)), "잼 병이 남는다: " + jam);
        }
        KneadingRecipe bread = (KneadingRecipe) level.getRecipeManager().byKey(FarmersElation.id("kneading/raw_milk_bread")).orElseThrow().value();
        helper.assertTrue(bread.getResultItem(level.registryAccess()).is(ModItems.RAW_MILK_BREAD.get()), "우유 식빵 반죽");
        helper.succeed();
    }

    /** 날것 여섯이 저마다 화덕에서 구워지고 먹을 수 있다. 날것은 먹지 못한다. */
    @GameTest(template = "empty_5x4x5")
    public static void everythingBakes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (List<Item> pair : List.of(List.of(ModItems.RAW_BAGUETTE.get(), ModItems.BAGUETTE.get()), List.of(ModItems.RAW_MILK_BREAD.get(), ModItems.MILK_BREAD.get()),
                List.of(ModItems.RAW_PRETZEL.get(), ModItems.PRETZEL.get()), List.of(ModItems.RAW_BAGEL.get(), ModItems.BAGEL.get()),
                List.of(ModItems.RAW_CHEESECAKE.get(), ModItems.CHEESECAKE.get()), List.of(ModItems.RAW_MACARON.get(), ModItems.MACARON.get()))) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(pair.get(0)));
            ItemStack baked = level.getRecipeManager().getRecipeFor(ModRecipes.BAKING.get(), input, level).orElseThrow()
                    .value().assemble(input, level.registryAccess());
            helper.assertTrue(baked.is(pair.get(1)) && baked.has(DataComponents.FOOD), pair.get(0) + " -> " + baked);
            helper.assertFalse(new ItemStack(pair.get(0)).has(DataComponents.FOOD), "날것은 못 먹는다: " + pair.get(0));
        }
        helper.succeed();
    }

    /** 달걀 둘, 우유, 설탕을 냄비에 굳혀 푸딩. 재생 효과가 있고 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void custardPudding(GameTestHelper helper) {
        ItemStackHandler pot = new ItemStackHandler(6);
        Item[] in = {Items.EGG, Items.EGG, Items.MILK_BUCKET, Items.SUGAR};
        for (int i = 0; i < in.length; i++) {
            pot.setStackInSlot(i, new ItemStack(in[i]));
        }
        ServerLevel level = helper.getLevel();
        ItemStack pudding = level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(pudding.is(ModItems.CUSTARD_PUDDING.get()), "푸딩: " + pudding);
        helper.assertTrue(pudding.getCraftingRemainingItem().is(Items.BOWL)
                && pudding.get(DataComponents.FOOD).effects().stream().anyMatch(e -> e.effect().is(MobEffects.REGENERATION)), "그릇과 재생");
        helper.succeed();
    }
}
