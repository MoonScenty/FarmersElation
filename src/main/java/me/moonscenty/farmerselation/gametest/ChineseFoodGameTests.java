package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 중국 요리: 두부, 마파두부, 탕수육, 마라탕. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ChineseFoodGameTests {
    private ChineseFoodGameTests() {
    }

    private static ItemStack cook(ServerLevel level, Item... ingredients) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < ingredients.length; i++) {
            pot.setStackInSlot(i, new ItemStack(ingredients[i]));
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void assertStack(GameTestHelper helper, ItemStack stack, Item item, int count) {
        helper.assertTrue(stack.is(item) && stack.getCount() == count, item + " " + count + "개여야 한다: " + stack);
    }

    /** 콩 셋과 물 양동이로 두부 둘, 두부로 마파두부와 마라탕, 돈카츠로 탕수육을 만든다. 그릇이 남고 효과가 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void chinesePotDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item soybean = ModItems.SOYBEAN.get(), tofu = ModItems.TOFU.get(), chili = ModItems.CHILI_POWDER.get();
        assertStack(helper, cook(level, soybean, soybean, soybean, Items.WATER_BUCKET), tofu, 2);
        helper.assertTrue(cook(level, soybean, soybean, soybean).isEmpty(), "물이 없으면 두부가 안 된다");
        assertStack(helper, cook(level, tofu, tofu, Items.PORKCHOP, chili, ModItems.GREEN_ONION.get(), ModItems.GARLIC.get()),
                ModItems.MAPO_TOFU.get(), 1);
        assertStack(helper, cook(level, ModItems.TONKATSU.get(), Items.SUGAR, ModItems.SOY_SAUCE.get(), Items.CARROT, ModItems.CUCUMBER.get()),
                ModItems.SWEET_AND_SOUR_PORK.get(), 1);
        assertStack(helper, cook(level, ModItems.RAW_NOODLES.get(), tofu, chili, ModItems.NAPA_CABBAGE.get(), Items.BROWN_MUSHROOM, Items.BEEF),
                ModItems.MALATANG.get(), 1);
        Item rice = vectorwing.farmersdelight.common.registry.ModItems.RICE.get(), onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        assertStack(helper, cook(level, rice, Items.EGG, Items.PORKCHOP, ModItems.GREEN_ONION.get(), ModItems.SOY_SAUCE.get()),
                ModItems.YANGZHOU_FRIED_RICE.get(), 1);
        assertStack(helper, cook(level, rice, Items.EGG, Items.CARROT, onion), vectorwing.farmersdelight.common.registry.ModItems.FRIED_RICE.get(), 1);
        assertStack(helper, cook(level, ModItems.RAW_NOODLES.get(), ModItems.DOENJANG.get(), Items.SUGAR, Items.PORKCHOP, onion, ModItems.CUCUMBER.get()),
                ModItems.JAJANGMYEON.get(), 1);
        for (Item bowl : List.of(ModItems.MAPO_TOFU.get(), ModItems.SWEET_AND_SOUR_PORK.get(), ModItems.MALATANG.get(),
                ModItems.YANGZHOU_FRIED_RICE.get(), ModItems.JAJANGMYEON.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
            var effect = bowl == ModItems.MALATANG.get() ? ModEffects.COMFORT : ModEffects.NOURISHMENT;
            helper.assertTrue(new ItemStack(bowl).get(DataComponents.FOOD).effects().stream().anyMatch(e -> e.effect().is(effect)), "효과: " + bowl);
        }
        helper.succeed();
    }
}
