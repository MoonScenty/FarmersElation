package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class KimbapGameTests {
    private KimbapGameTests() {
    }

    private static CraftingInput grid(List<ItemStack> items) {
        List<ItemStack> slots = new ArrayList<>(items);
        while (slots.size() < 6) {
            slots.add(ItemStack.EMPTY);
        }
        return CraftingInput.of(3, 2, slots);
    }

    private static ItemStack craft(ServerLevel level, CraftingInput grid) {
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 쌀밥, 말린 다시마, 달걀부침, 당근, 오이로 김밥 둘을 만다. 하나라도 빠지면 안 되고, 쌀밥 그릇이 남으며, 빨리 먹는다. */
    @GameTest(template = "empty_5x4x5")
    public static void kimbapNeedsEveryFilling(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<ItemStack> fillings = List.of(
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get()), new ItemStack(Items.DRIED_KELP),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.FRIED_EGG.get()), new ItemStack(Items.CARROT),
                new ItemStack(ModItems.CUCUMBER.get()));
        ItemStack rolled = craft(level, grid(fillings));
        helper.assertTrue(rolled.is(ModItems.KIMBAP.get()) && rolled.getCount() == 2, "김밥 둘: " + rolled);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, grid(fillings), level).stream()
                .anyMatch(s -> s.is(Items.BOWL)), "쌀밥 그릇이 남는다");
        for (int i = 0; i < fillings.size(); i++) {
            List<ItemStack> missing = new ArrayList<>(fillings);
            ItemStack left = missing.remove(i);
            helper.assertFalse(craft(level, grid(missing)).is(ModItems.KIMBAP.get()), "빠지면 김밥이 아니다: " + left);
        }
        var food = rolled.get(DataComponents.FOOD);
        helper.assertTrue(food != null && food.nutrition() == 8 && food.eatSeconds() < 1.0F, "허기 8, 빨리 먹는다: " + food);
        helper.succeed();
    }
}
