package me.moonscenty.farmerselation.gametest;

import java.util.Arrays;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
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
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 마늘 버터 스테이크와 밀크셰이크. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SteakAndShakeGameTests {
    private SteakAndShakeGameTests() {
    }

    private static CraftingInput grid(Item... items) {
        return CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
    }

    private static ItemStack craft(ServerLevel level, CraftingInput grid) {
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static boolean gives(Item food, Holder<MobEffect> effect) {
        return new ItemStack(food).get(DataComponents.FOOD).effects().stream().anyMatch(e -> e.effect().is(effect));
    }

    /** 소고기에 마늘과 버터를 바르고 석쇠에 구우면 마늘 버터 스테이크. 바닐라 스테이크보다 든든하다. */
    @GameTest(template = "empty_5x4x5")
    public static void garlicButterSteakGrills(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack raw = craft(level, grid(Items.BEEF, ModItems.GARLIC.get(), ModItems.BUTTER.get()));
        helper.assertTrue(raw.is(ModItems.SEASONED_STEAK.get()), "양념 소고기: " + raw);
        SingleRecipeInput input = new SingleRecipeInput(raw);
        ItemStack steak = level.getRecipeManager().getRecipeFor(ModRecipes.GRILLING.get(), input, level).orElseThrow()
                .value().assemble(input, level.registryAccess());
        helper.assertTrue(steak.is(ModItems.GARLIC_BUTTER_STEAK.get()), "스테이크: " + steak);
        helper.assertTrue(steak.get(DataComponents.FOOD).nutrition() > new ItemStack(Items.COOKED_BEEF).get(DataComponents.FOOD).nutrition()
                && gives(steak.getItem(), ModEffects.NOURISHMENT), "더 든든하고 영양 공급");
        helper.succeed();
    }

    /** 딸기나 코코아에 우유, 설탕, 눈덩이, 빈 병 셋 → 밀크셰이크 셋. 양동이가 남고, 마시면 병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void milkshakesFillThreeBottles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item[] pair : new Item[][] {{ModItems.STRAWBERRY.get(), ModItems.STRAWBERRY_MILKSHAKE.get()}, {Items.COCOA_BEANS, ModItems.CHOCOLATE_MILKSHAKE.get()}}) {
            CraftingInput grid = grid(pair[0], pair[0], Items.MILK_BUCKET, Items.SUGAR, Items.SNOWBALL, Items.GLASS_BOTTLE, Items.GLASS_BOTTLE, Items.GLASS_BOTTLE);
            ItemStack shake = craft(level, grid);
            helper.assertTrue(shake.is(pair[1]) && shake.getCount() == 3, Arrays.toString(pair) + ": " + shake);
            helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, grid, level).stream()
                    .anyMatch(s -> s.is(Items.BUCKET)), "양동이가 남는다");
            helper.assertTrue(shake.getCraftingRemainingItem().is(Items.GLASS_BOTTLE) && shake.get(DataComponents.FOOD).canAlwaysEat(), "병이 남고 배불러도 마신다");
        }
        helper.assertTrue(gives(ModItems.STRAWBERRY_MILKSHAKE.get(), MobEffects.REGENERATION)
                && gives(ModItems.CHOCOLATE_MILKSHAKE.get(), MobEffects.MOVEMENT_SPEED), "효과");
        helper.succeed();
    }
}
