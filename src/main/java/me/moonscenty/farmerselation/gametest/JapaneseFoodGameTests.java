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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 일본 요리: 주먹밥, 우동, 라멘, 돈카츠, 가츠동, 덴푸라. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JapaneseFoodGameTests {
    private JapaneseFoodGameTests() {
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

    /** 제작대에서 주먹밥(쌀밥 그릇은 남는다)과 튀김옷 입힌 재료를 만든다. 베이컨으로는 돈카츠를 만들지 못한다. */
    @GameTest(template = "empty_5x4x5")
    public static void japaneseCrafting(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack flour = new ItemStack(ModItems.WHEAT_FLOUR.get());
        CraftingInput onigiri = row(fd("cooked_rice"), new ItemStack(Items.COOKED_SALMON), new ItemStack(Items.DRIED_KELP));
        assertStack(helper, craft(level, onigiri), ModItems.ONIGIRI.get(), 2);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, onigiri, level).stream()
                .anyMatch(s -> s.is(Items.BOWL)), "쌀밥 그릇이 남는다");
        assertStack(helper, craft(level, row(new ItemStack(Items.PORKCHOP), flour.copy())), ModItems.BATTERED_PORK.get(), 1);
        helper.assertTrue(craft(level, row(fd("bacon"), flour.copy())).isEmpty(), "베이컨에는 튀김옷을 입히지 않는다");
        assertStack(helper, craft(level, row(new ItemStack(Items.COD), new ItemStack(Items.CARROT), flour.copy())),
                ModItems.BATTERED_TEMPURA.get(), 2);
        helper.succeed();
    }

    /** 냄비에서 우동, 라멘, 가츠동을 끓인다. 간장과 대파가 없으면 그대로 FD 국수다. 그릇이 남고 효과가 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void japanesePotDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack noodles = new ItemStack(ModItems.RAW_NOODLES.get()), udon = new ItemStack(ModItems.UDON_NOODLES.get()), ramen = new ItemStack(ModItems.RAMEN_NOODLES.get()), soy = new ItemStack(ModItems.SOY_SAUCE.get());
        ItemStack onion = new ItemStack(ModItems.GREEN_ONION.get()), egg = new ItemStack(Items.EGG);
        ItemStack kelp = new ItemStack(Items.DRIED_KELP), pork = new ItemStack(Items.PORKCHOP);
        assertStack(helper, cook(level, udon.copy(), soy.copy(), kelp.copy(), onion.copy()), ModItems.UDON.get(), 1);
        assertStack(helper, cook(level, ramen.copy(), pork.copy(), egg.copy(), soy.copy(), onion.copy()), ModItems.RAMEN.get(), 1);
        assertStack(helper, cook(level, fd("rice"), new ItemStack(ModItems.TONKATSU.get()), egg.copy(), fd("onion"), soy.copy()),
                ModItems.KATSUDON.get(), 1);
        assertStack(helper, cook(level, fd("rice"), new ItemStack(Items.CHICKEN), egg.copy(), fd("onion"), soy.copy()), ModItems.OYAKODON.get(), 1);
        assertStack(helper, cook(level, noodles.copy(), soy.copy(), kelp.copy(), new ItemStack(ModItems.RADISH.get())), ModItems.SOBA.get(), 1);
        assertStack(helper, cook(level, noodles.copy(), egg.copy(), kelp.copy(), pork.copy()), fd("noodle_soup").getItem(), 1);

        for (Item bowl : List.of(ModItems.UDON.get(), ModItems.RAMEN.get(), ModItems.KATSUDON.get(), ModItems.OYAKODON.get(), ModItems.SOBA.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        helper.assertTrue(food(ModItems.UDON.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)), "우동은 편안함");
        helper.assertTrue(food(ModItems.RAMEN.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)), "라멘은 편안함");
        helper.assertTrue(food(ModItems.KATSUDON.get()).effects().stream().anyMatch(e -> e.effect().is(ModEffects.NOURISHMENT)),
                "가츠동은 영양 공급");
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

    /** 튀김솥에서 튀김옷 입힌 돼지고기는 돈카츠가 된다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void friesTonkatsu(GameTestHelper helper) {
        fries(helper, ModItems.BATTERED_PORK.get(), ModItems.TONKATSU.get());
    }

    /** 튀김솥에서 튀김옷 입힌 생선과 채소는 덴푸라가 된다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void friesTempura(GameTestHelper helper) {
        fries(helper, ModItems.BATTERED_TEMPURA.get(), ModItems.TEMPURA.get());
    }

    private static FoodProperties food(Item item) {
        return new ItemStack(item).get(DataComponents.FOOD);
    }
}
