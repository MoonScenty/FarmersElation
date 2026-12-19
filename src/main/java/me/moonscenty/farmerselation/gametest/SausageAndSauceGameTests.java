package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 소시지, 케첩, 마요네즈와 그것을 쓰는 요리 여섯. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SausageAndSauceGameTests {
    private SausageAndSauceGameTests() {
    }

    private static Item fd(String name) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", name));
    }

    private static CraftingInput grid(Item... items) {
        return CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
    }

    private static ItemStack craft(ServerLevel level, Item... items) {
        CraftingInput grid = grid(items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack cook(ServerLevel level, Item... items) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < items.length; i++) {
            pot.setStackInSlot(i, new ItemStack(items[i]));
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void assertStack(GameTestHelper helper, ItemStack stack, Item item, int count) {
        helper.assertTrue(stack.is(item) && stack.getCount() == count, item + " " + count + "개여야 한다: " + stack);
    }

    /** 케첩은 냄비에서, 마요네즈는 제작대에서. 두 소스와 식용유는 쓰고 나면 빈 병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void saucesComeInBottles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        assertStack(helper, cook(level, fd("tomato"), fd("tomato"), Items.SUGAR), ModItems.KETCHUP.get(), 1);
        assertStack(helper, cook(level, fd("tomato"), fd("tomato")), fd("tomato_sauce"), 1);
        for (Item oil : List.of(ModItems.OLIVE_OIL.get(), ModItems.NETHER_COOKING_OIL.get())) {
            CraftingInput mix = grid(oil, Items.EGG, ModItems.LEMON.get(), Items.GLASS_BOTTLE);
            assertStack(helper, craft(level, oil, Items.EGG, ModItems.LEMON.get(), Items.GLASS_BOTTLE), ModItems.MAYONNAISE.get(), 1);
            helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, mix, level).stream()
                    .anyMatch(s -> s.is(Items.GLASS_BOTTLE)), "식용유 병이 남는다");
        }
        for (Item sauce : List.of(ModItems.KETCHUP.get(), ModItems.MAYONNAISE.get())) {
            helper.assertTrue(new ItemStack(sauce).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "소스 병이 남는다: " + sauce);
        }
        helper.succeed();
    }

    /** 돼지고기, 다진 소고기, 마늘로 생소시지 둘. 화로, 훈연기, 모닥불, 석쇠에서 구워진다. */
    @GameTest(template = "empty_5x4x5")
    public static void sausagesAreMadeAndCooked(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        assertStack(helper, craft(level, Items.PORKCHOP, fd("minced_beef"), ModItems.GARLIC.get()), ModItems.RAW_SAUSAGE.get(), 2);
        SingleRecipeInput raw = new SingleRecipeInput(new ItemStack(ModItems.RAW_SAUSAGE.get()));
        List<RecipeType<? extends Recipe<SingleRecipeInput>>> heats =
                List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING, ModRecipes.GRILLING.get());
        for (RecipeType<? extends Recipe<SingleRecipeInput>> heat : heats) {
            assertStack(helper, grill(level, heat, raw), ModItems.SAUSAGE.get(), 1);
        }
        helper.succeed();
    }

    private static <T extends Recipe<SingleRecipeInput>> ItemStack grill(ServerLevel level, RecipeType<T> type, SingleRecipeInput raw) {
        return level.getRecipeManager().getRecipeFor(type, raw, level).map(r -> r.value().assemble(raw, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 핫도그 둘, 튀김옷 입힌 소시지, 감자 샐러드는 제작대에서. 콘도그를 먹으면 막대기가 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sausageSnacksAreCrafted(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item sausage = ModItems.SAUSAGE.get();
        assertStack(helper, craft(level, Items.BREAD, Items.BREAD, sausage, sausage, ModItems.KETCHUP.get()), ModItems.HOT_DOG.get(), 2);
        assertStack(helper, craft(level, sausage, ModItems.WHEAT_FLOUR.get(), Items.STICK), ModItems.BATTERED_SAUSAGE.get(), 1);
        assertStack(helper, craft(level, Items.BAKED_POTATO, Items.BAKED_POTATO, Items.CARROT, ModItems.CUCUMBER.get(),
                ModItems.MAYONNAISE.get(), Items.BOWL), ModItems.POTATO_SALAD.get(), 1);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack left = new ItemStack(ModItems.CORN_DOG.get()).finishUsingItem(level, player);
        helper.assertTrue(left.is(Items.STICK) || player.getInventory().contains(new ItemStack(Items.STICK)), "막대기가 남는다: " + left);
        helper.succeed();
    }

    /** 오므라이스, 치킨마요 덮밥, 부대찌개는 요리 냄비에서. 소시지를 빼면 부대찌개가 아니다. */
    @GameTest(template = "empty_5x4x5")
    public static void sauceDishesCook(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        assertStack(helper, cook(level, fd("rice"), Items.EGG, Items.EGG, fd("onion"), ModItems.KETCHUP.get()), ModItems.OMURICE.get(), 1);
        assertStack(helper, cook(level, fd("rice"), ModItems.FRIED_CHICKEN.get(), Items.EGG, ModItems.SOY_SAUCE.get(), ModItems.MAYONNAISE.get()),
                ModItems.CHICKEN_MAYO_RICE.get(), 1);
        Item sausage = ModItems.SAUSAGE.get(), kimchi = ModItems.KIMCHI.get(), noodles = ModItems.RAW_NOODLES.get(), tofu = ModItems.TOFU.get();
        assertStack(helper, cook(level, sausage, sausage, kimchi, noodles, tofu, ModItems.GREEN_ONION.get()), ModItems.BUDAE_JJIGAE.get(), 1);
        helper.assertFalse(cook(level, kimchi, noodles, tofu, ModItems.GREEN_ONION.get()).is(ModItems.BUDAE_JJIGAE.get()), "소시지가 있어야 한다");
        for (Item bowl : List.of(ModItems.OMURICE.get(), ModItems.CHICKEN_MAYO_RICE.get(), ModItems.BUDAE_JJIGAE.get(), ModItems.POTATO_SALAD.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        helper.succeed();
    }
}
