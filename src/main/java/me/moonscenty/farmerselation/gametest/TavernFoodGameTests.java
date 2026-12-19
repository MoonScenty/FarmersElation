package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 안주 요리: 맥주 반죽 생선튀김, 흑맥주 소고기 스튜, 사과주 돼지고기 조림, 배주 닭고기 조림, 복숭아주 연어 조림, 밀맥주 치즈 수프, 청주 대구찜, 파전. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TavernFoodGameTests {
    private TavernFoodGameTests() {
    }

    private static ItemStack fd(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", name)));
    }

    private static ItemStack cook(ServerLevel level, ItemStack... ingredients) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < ingredients.length; i++) {
            pot.setStackInSlot(i, ingredients[i]);
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static CraftingInput row(ItemStack... items) {
        return CraftingInput.of(items.length, 1, List.of(items));
    }

    private static ItemStack craft(ServerLevel level, CraftingInput grid) {
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void assertStack(GameTestHelper helper, ItemStack stack, Item item, int count) {
        helper.assertTrue(stack.is(item) && stack.getCount() == count, item + " " + count + "개여야 한다: " + stack);
    }

    private static ItemStack of(Item item) {
        return new ItemStack(item);
    }

    /** 생선 둘에 밀가루와 맥주로 튀김옷을 입히고 빈 병을 돌려받는다. 흑맥주나 물병으로는 안 되고, 채소를 넣으면 그대로 덴푸라 반죽이다. */
    @GameTest(template = "empty_5x4x5")
    public static void beerBattersFish(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack flour = of(ModItems.WHEAT_FLOUR.get());
        CraftingInput fish = row(of(Items.COD), of(Items.SALMON), flour.copy(), of(ModItems.BEER.get()));
        assertStack(helper, craft(level, fish), ModItems.BATTERED_FISH.get(), 2);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, fish, level).stream()
                .filter(s -> s.is(Items.GLASS_BOTTLE)).count() == 1, "맥주 빈 병이 남는다");
        helper.assertTrue(craft(level, row(of(Items.COD), of(Items.SALMON), flour.copy(), of(ModItems.DARK_BEER.get()))).isEmpty(),
                "흑맥주로는 반죽하지 않는다");
        assertStack(helper, craft(level, row(of(Items.COD), of(Items.CARROT), flour.copy())), ModItems.BATTERED_TEMPURA.get(), 2);
        helper.succeed();
    }

    /** 냄비에서 술을 넣은 요리 여덟을 끓인다. 술이 없으면 안 되고, 그릇이 남으며, 효과는 있지만 어지럽지 않다. */
    @GameTest(template = "empty_5x4x5")
    public static void tavernPotDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack onion = fd("onion");
        assertStack(helper, cook(level, of(Items.BEEF), of(Items.CARROT), of(Items.POTATO), onion.copy(), of(ModItems.DARK_BEER.get())),
                ModItems.DARK_BEER_BEEF_STEW.get(), 1);
        assertStack(helper, cook(level, of(Items.PORKCHOP), of(Items.APPLE), onion.copy(), of(ModItems.APPLE_CIDER.get())),
                ModItems.CIDER_BRAISED_PORK.get(), 1);
        assertStack(helper, cook(level, of(Items.CHICKEN), of(ModItems.PEAR.get()), of(ModItems.GARLIC.get()), of(ModItems.PEAR_WINE.get())),
                ModItems.PEAR_WINE_CHICKEN.get(), 1);
        assertStack(helper, cook(level, of(Items.SALMON), of(ModItems.PEACH.get()), of(ModItems.LEMON.get()), of(ModItems.PEACH_WINE.get())),
                ModItems.PEACH_WINE_SALMON.get(), 1);
        assertStack(helper, cook(level, of(ModItems.CHEESE_SLICE.get()), of(ModItems.BUTTER.get()), onion.copy(), of(ModItems.WHEAT_BEER.get())),
                ModItems.BEER_CHEESE_SOUP.get(), 1);
        assertStack(helper, cook(level, of(Items.COD), of(ModItems.RADISH.get()), of(ModItems.GREEN_ONION.get()), of(ModItems.CHEONGJU.get())),
                ModItems.CHEONGJU_COD.get(), 1);
        assertStack(helper, cook(level, of(Items.RABBIT), of(Items.CARROT), of(ModItems.GINGER.get()), of(ModItems.MEAD.get())),
                ModItems.MEAD_RABBIT.get(), 1);
        for (Item berry : List.of(Items.SWEET_BERRIES, ModItems.MOONLIGHT_BERRY.get())) {
            assertStack(helper, cook(level, of(Items.MUTTON), of(berry), of(ModItems.GARLIC.get()), of(ModItems.BERRY_WINE.get())),
                    ModItems.BERRY_WINE_LAMB.get(), 1);
        }
        helper.assertFalse(cook(level, of(Items.BEEF), of(Items.CARROT), of(Items.POTATO), onion.copy())
                .is(ModItems.DARK_BEER_BEEF_STEW.get()), "흑맥주가 있어야 한다");
        for (Item dish : List.of(ModItems.DARK_BEER_BEEF_STEW.get(), ModItems.CIDER_BRAISED_PORK.get(),
                ModItems.PEAR_WINE_CHICKEN.get(), ModItems.PEACH_WINE_SALMON.get(), ModItems.BEER_CHEESE_SOUP.get(),
                ModItems.CHEONGJU_COD.get(), ModItems.MEAD_RABBIT.get(), ModItems.BERRY_WINE_LAMB.get())) {
            helper.assertTrue(of(dish).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + dish);
            var effects = food(dish).effects();
            helper.assertTrue(effects.stream().anyMatch(e -> e.effect().is(dish == ModItems.BEER_CHEESE_SOUP.get()
                    ? ModEffects.COMFORT : ModEffects.NOURISHMENT)), "효과: " + dish);
            helper.assertFalse(effects.stream().anyMatch(e -> e.effect().is(MobEffects.CONFUSION)), "어지럽지 않다: " + dish);
        }
        helper.succeed();
    }

    /** 밀가루, 달걀, 대파 둘을 막걸리로 개면 파전 반죽 둘과 빈 병이 나오고, 화로·훈연기·모닥불에서 파전이 된다. 청주로는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void makgeolliBatterFriesIntoPajeon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack flour = of(ModItems.WHEAT_FLOUR.get()), egg = of(Items.EGG), onion = of(ModItems.GREEN_ONION.get());
        CraftingInput batter = CraftingInput.of(3, 2, List.of(flour, egg, onion, onion.copy(), of(ModItems.MAKGEOLLI.get()), ItemStack.EMPTY));
        assertStack(helper, craft(level, batter), ModItems.PAJEON_BATTER.get(), 2);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, batter, level).stream()
                .filter(s -> s.is(Items.GLASS_BOTTLE)).count() == 1, "막걸리 빈 병이 남는다");
        helper.assertTrue(craft(level, CraftingInput.of(3, 2, List.of(flour, egg, onion, onion.copy(), of(ModItems.CHEONGJU.get()),
                ItemStack.EMPTY))).isEmpty(), "청주로는 반죽하지 않는다");
        SingleRecipeInput raw = new SingleRecipeInput(of(ModItems.PAJEON_BATTER.get()));
        for (RecipeType<? extends AbstractCookingRecipe> type : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            ItemStack cooked = level.getRecipeManager().getRecipeFor(type, raw, level)
                    .map(r -> r.value().assemble(raw, level.registryAccess())).orElse(ItemStack.EMPTY);
            assertStack(helper, cooked, ModItems.PAJEON.get(), 1);
        }
        helper.succeed();
    }

    private static void fries(GameTestHelper helper, Item battered, Item result) {
        BlockPos heat = new BlockPos(2, 1, 2);
        helper.setBlock(heat, Blocks.CAMPFIRE);
        helper.setBlock(heat.above(), ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(heat.above());
        fryer.insert(new ItemStack(battered));
        fryer.addOil(DeepFryerBlockEntity.BOTTLE_OIL);
        helper.succeedWhen(() -> helper.assertTrue(fryer.getOutput().is(result), "튀김: " + fryer.getOutput()));
    }

    /** 튀김솥에서 맥주 반죽 입힌 생선은 생선튀김이 된다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void friesBeerBatteredFish(GameTestHelper helper) {
        fries(helper, ModItems.BATTERED_FISH.get(), ModItems.FRIED_FISH.get());
    }

    private static FoodProperties food(Item item) {
        return new ItemStack(item).get(DataComponents.FOOD);
    }
}
