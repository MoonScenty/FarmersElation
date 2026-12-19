package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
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
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 생크림, 초콜릿, 캐러멜과 그것을 쓰는 디저트, 카페모카. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CreamAndChocolateGameTests {
    private static final Item MILK = vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get();

    private CreamAndChocolateGameTests() {
    }

    private static CraftingInput grid(Item... items) {
        return CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
    }

    private static void crafts(GameTestHelper helper, Item result, int count, Item... items) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = grid(items);
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개여야 한다: " + made);
    }

    private static void cooks(GameTestHelper helper, Item result, int count, Item... items) {
        ServerLevel level = helper.getLevel();
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < items.length; i++) {
            pot.setStackInSlot(i, new ItemStack(items[i]));
        }
        ItemStack made = level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개여야 한다: " + made);
    }

    private static boolean gives(Item food, Holder<MobEffect> effect) {
        return new ItemStack(food).get(DataComponents.FOOD).effects().stream().anyMatch(e -> e.effect().is(effect));
    }

    /** 생크림은 우유병이나 양동이와 설탕, 초콜릿과 캐러멜은 냄비에서 둘씩. FD 핫초코는 그대로 끓는다. */
    @GameTest(template = "empty_5x4x5")
    public static void creamChocolateAndCaramelAreMade(GameTestHelper helper) {
        crafts(helper, ModItems.WHIPPED_CREAM.get(), 1, MILK, Items.SUGAR);
        crafts(helper, ModItems.WHIPPED_CREAM.get(), 1, Items.MILK_BUCKET, Items.SUGAR);
        Item butter = ModItems.BUTTER.get();
        cooks(helper, ModItems.CHOCOLATE.get(), 2, Items.COCOA_BEANS, Items.COCOA_BEANS, butter, Items.SUGAR, MILK);
        cooks(helper, ModItems.CARAMEL.get(), 2, Items.SUGAR, Items.SUGAR, butter, MILK);
        cooks(helper, vectorwing.farmersdelight.common.registry.ModItems.HOT_COCOA.get(), 1, Items.COCOA_BEANS, Items.COCOA_BEANS, Items.SUGAR, MILK);
        helper.succeed();
    }

    /** 슈는 화덕에 구워 생크림을 채우고, 티라미수는 커피 병을 남기며 신속을 준다. 캐러멜 팝콘은 둘씩. */
    @GameTest(template = "empty_5x4x5")
    public static void dessertsUseCream(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item cream = ModItems.WHIPPED_CREAM.get(), choux = ModItems.CHOUX.get();
        crafts(helper, ModItems.RAW_CHOUX.get(), 4, ModItems.WHEAT_FLOUR.get(), ModItems.BUTTER.get(), Items.EGG);
        SingleRecipeInput raw = new SingleRecipeInput(new ItemStack(ModItems.RAW_CHOUX.get()));
        ItemStack baked = level.getRecipeManager().getRecipeFor(ModRecipes.BAKING.get(), raw, level)
                .map(r -> r.value().assemble(raw, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(baked.is(choux), "슈: " + baked);
        crafts(helper, ModItems.CREAM_PUFF.get(), 2, choux, choux, cream);
        Item[] tiramisu = {ModItems.MILK_BREAD.get(), ModItems.COFFEE.get(), cream, ModItems.CHEESE_SLICE.get(), Items.COCOA_BEANS};
        crafts(helper, ModItems.TIRAMISU.get(), 2, tiramisu);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, grid(tiramisu), level).stream()
                .anyMatch(s -> s.is(Items.GLASS_BOTTLE)), "커피 병이 남는다");
        helper.assertTrue(gives(ModItems.TIRAMISU.get(), MobEffects.MOVEMENT_SPEED), "티라미수는 신속");
        Item slice = vectorwing.farmersdelight.common.registry.ModItems.CAKE_SLICE.get(), berry = ModItems.STRAWBERRY.get();
        crafts(helper, ModItems.STRAWBERRY_SHORTCAKE.get(), 2, slice, slice, cream, berry, berry);
        crafts(helper, ModItems.CARAMEL_POPCORN.get(), 2, ModItems.POPCORN.get(), ModItems.POPCORN.get(), ModItems.CARAMEL.get());
        helper.succeed();
    }

    /** 아이스크림 셋은 생크림, 맛, 얼음, 그릇. 배불러도 먹고 그릇이 남는다. 카페모카는 카페라떼와 헷갈리지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void iceCreamsAndMocha(GameTestHelper helper) {
        Item cream = ModItems.WHIPPED_CREAM.get();
        crafts(helper, ModItems.MILK_ICE_CREAM.get(), 1, cream, Items.SUGAR, Items.ICE, Items.BOWL);
        crafts(helper, ModItems.STRAWBERRY_ICE_CREAM.get(), 1, cream, ModItems.STRAWBERRY.get(), Items.ICE, Items.BOWL);
        crafts(helper, ModItems.CHOCOLATE_ICE_CREAM.get(), 1, cream, ModItems.CHOCOLATE.get(), Items.ICE, Items.BOWL);
        for (Item ice : List.of(ModItems.MILK_ICE_CREAM.get(), ModItems.STRAWBERRY_ICE_CREAM.get(), ModItems.CHOCOLATE_ICE_CREAM.get())) {
            ItemStack stack = new ItemStack(ice);
            helper.assertTrue(stack.getCraftingRemainingItem().is(Items.BOWL) && stack.get(DataComponents.FOOD).canAlwaysEat(), "그릇과 먹기: " + ice);
        }
        helper.assertTrue(gives(ModItems.MILK_ICE_CREAM.get(), ModEffects.COMFORT) && gives(ModItems.STRAWBERRY_ICE_CREAM.get(), MobEffects.REGENERATION)
                && gives(ModItems.CHOCOLATE_ICE_CREAM.get(), MobEffects.MOVEMENT_SPEED), "아이스크림 효과");
        Item ground = ModItems.GROUND_COFFEE.get();
        cooks(helper, ModItems.CAFE_MOCHA.get(), 1, ground, ground, MILK, ModItems.CHOCOLATE.get());
        cooks(helper, ModItems.CAFE_LATTE.get(), 1, ground, ground, MILK);
        helper.succeed();
    }
}
