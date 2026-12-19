package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 화덕에 굽는 라자냐와 감자 그라탱. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OvenDishGameTests {
    private OvenDishGameTests() {
    }

    private static CraftingInput grid(Item... items) {
        List<ItemStack> slots = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            slots.add(i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY);
        }
        return CraftingInput.of(3, 2, slots);
    }

    private static void crafts(GameTestHelper helper, CraftingInput grid, Item result, int count, Item left) {
        ServerLevel level = helper.getLevel();
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개: " + made);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, grid, level).stream()
                .anyMatch(s -> s.is(left)), "돌아온다: " + left);
    }

    /** 제작대에서 쌓아(소스 그릇과 우유 양동이는 남는다) 화덕에 굽는다. 그라탱만 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void lasagnaAndGratinBake(GameTestHelper helper) {
        Item cheese = ModItems.CHEESE_SLICE.get(), noodles = ModItems.RAW_NOODLES.get(), potato = ModItems.POTATO_SLICES.get();
        crafts(helper, grid(noodles, noodles, vectorwing.farmersdelight.common.registry.ModItems.TOMATO_SAUCE.get(),
                vectorwing.farmersdelight.common.registry.ModItems.MINCED_BEEF.get(), cheese), ModItems.RAW_LASAGNA.get(), 2, Items.BOWL);
        crafts(helper, grid(potato, potato, Items.MILK_BUCKET, ModItems.BUTTER.get(), cheese, Items.BOWL),
                ModItems.RAW_POTATO_GRATIN.get(), 1, Items.BUCKET);
        ServerLevel level = helper.getLevel();
        for (List<Item> pair : List.of(List.of(ModItems.RAW_LASAGNA.get(), ModItems.LASAGNA.get()),
                List.of(ModItems.RAW_POTATO_GRATIN.get(), ModItems.POTATO_GRATIN.get()))) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(pair.get(0)));
            ItemStack baked = level.getRecipeManager().getRecipeFor(ModRecipes.BAKING.get(), input, level).orElseThrow()
                    .value().assemble(input, level.registryAccess());
            helper.assertTrue(baked.is(pair.get(1)), pair.get(0) + " -> " + baked);
        }
        helper.assertTrue(new ItemStack(ModItems.POTATO_GRATIN.get()).getCraftingRemainingItem().is(Items.BOWL), "그라탱 그릇이 남는다");
        helper.assertTrue(new ItemStack(ModItems.LASAGNA.get()).getCraftingRemainingItem().isEmpty(), "라자냐는 남는 것이 없다");
        helper.succeed();
    }
}
