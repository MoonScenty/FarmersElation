package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 상추, 파프리카, 브로콜리, 귀리, 파인애플, 라즈베리: 심고 거두기, 야생 작물 바이옴, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SaladAndFruitCropGameTests {
    private SaladAndFruitCropGameTests() {
    }

    private static <T extends Recipe<SingleRecipeInput>> ItemStack process(ServerLevel level, RecipeType<T> type, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.getRecipeManager().getRecipeFor(type, input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void is(GameTestHelper helper, ItemStack made, Item result, int count) {
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개여야 한다: " + made);
    }

    private static void cooks(GameTestHelper helper, Item result, int count, Item... items) {
        ServerLevel level = helper.getLevel();
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < items.length; i++) {
            pot.setStackInSlot(i, new ItemStack(items[i]));
        }
        is(helper, level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY), result, count);
    }

    private static CraftingInput grid(Item... items) {
        return CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
    }

    private static void crafts(GameTestHelper helper, Item result, int count, int bottles, Item... items) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = grid(items);
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value();
        is(helper, recipe.assemble(grid, level.registryAccess()), result, count);
        helper.assertTrue(recipe.getRemainingItems(grid).stream().filter(s -> s.is(Items.GLASS_BOTTLE)).count() == bottles, "남는 병 " + bottles + ": " + result);
    }

    /** 귀리, 파인애플, 라즈베리는 거둔 것을 심고, 상추, 파프리카, 브로콜리는 씨앗을 심는다. 다 자란 것을 부수면 수확물이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void sixCropsGrowAndDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.LETTUCE_SEEDS.get(), ModBlocks.LETTUCE_CROP.get(), ModItems.LETTUCE.get()},
                {ModItems.BELL_PEPPER_SEEDS.get(), ModBlocks.BELL_PEPPER_CROP.get(), ModItems.BELL_PEPPER.get()},
                {ModItems.BROCCOLI_SEEDS.get(), ModBlocks.BROCCOLI_CROP.get(), ModItems.BROCCOLI.get()},
                {ModItems.OATS.get(), ModBlocks.OATS_CROP.get(), ModItems.OATS.get()},
                {ModItems.PINEAPPLE.get(), ModBlocks.PINEAPPLE_CROP.get(), ModItems.PINEAPPLE.get()},
                {ModItems.RASPBERRY.get(), ModBlocks.RASPBERRY_CROP.get(), ModItems.RASPBERRY.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[2])), "수확: " + set[2]);
        }
        crafts(helper, ModItems.LETTUCE_SEEDS.get(), 2, 0, ModItems.LETTUCE.get());
        crafts(helper, ModItems.BELL_PEPPER_SEEDS.get(), 2, 0, ModItems.BELL_PEPPER.get());
        crafts(helper, ModItems.BROCCOLI_SEEDS.get(), 2, 0, ModItems.BROCCOLI.get());
        helper.assertTrue(new ItemStack(ModItems.PINEAPPLE.get()).has(DataComponents.FOOD) && new ItemStack(ModItems.RASPBERRY.get()).has(DataComponents.FOOD), "날로 먹는 과일");
        helper.succeed();
    }

    /** 야생 작물은 저마다 정해진 바이옴에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildCropsHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var places = java.util.Map.<String, List<ResourceKey<Biome>>>of(
                "lettuce", List.of(Biomes.RIVER, Biomes.FLOWER_FOREST), "bell_pepper", List.of(Biomes.SAVANNA, Biomes.SUNFLOWER_PLAINS),
                "broccoli", List.of(Biomes.WINDSWEPT_HILLS, Biomes.CHERRY_GROVE), "oats", List.of(Biomes.PLAINS),
                "pineapple", List.of(Biomes.JUNGLE), "raspberry", List.of(Biomes.FOREST, Biomes.TAIGA));
        places.forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 제작대 요리: 마요네즈가 든 것은 빈 병이 남고, 타르트와 쿠키 반죽, 날 하와이안 피자를 빚는다. */
    @GameTest(template = "empty_5x4x5")
    public static void tableDishesCraft(GameTestHelper helper) {
        Item ham = vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get();
        crafts(helper, ModItems.CAESAR_SALAD.get(), 1, 1, ModItems.LETTUCE.get(), ModItems.LETTUCE.get(), ModItems.CHEESE_SLICE.get(), Items.BREAD, ModItems.MAYONNAISE.get(), Items.BOWL);
        crafts(helper, ModItems.BLT_SANDWICH.get(), 2, 1, Items.BREAD, Items.BREAD, ModItems.LETTUCE.get(), vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get(),
                vectorwing.farmersdelight.common.registry.ModItems.COOKED_BACON.get(), ModItems.MAYONNAISE.get());
        crafts(helper, ModItems.PORK_SSAM.get(), 2, 0, ModItems.LETTUCE.get(), ModItems.LETTUCE.get(), Items.COOKED_PORKCHOP, ModItems.GARLIC.get(), ModItems.GOCHUJANG.get());
        crafts(helper, ModItems.RAW_STUFFED_BELL_PEPPER.get(), 2, 0, ModItems.BELL_PEPPER.get(), ModItems.BELL_PEPPER.get(), Items.BEEF,
                vectorwing.farmersdelight.common.registry.ModItems.ONION.get(), ModItems.CHEESE_SLICE.get());
        crafts(helper, ModItems.RAW_OATMEAL_COOKIE.get(), 4, 0, ModItems.OATS.get(), ModItems.OATS.get(), ModItems.BUTTER.get(), Items.EGG, Items.SUGAR);
        crafts(helper, ModItems.RAW_HAWAIIAN_PIZZA.get(), 1, 0, ModItems.RAW_CHEESE_PIZZA.get(), ModItems.PINEAPPLE.get(), ham);
        crafts(helper, ModItems.RASPBERRY_TART.get(), 2, 0, vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get(), ModItems.WHIPPED_CREAM.get(),
                ModItems.RASPBERRY.get(), ModItems.RASPBERRY.get(), ModItems.RASPBERRY.get());
        helper.succeed();
    }

    /** 속 채운 파프리카와 귀리 쿠키는 화덕에 굽고, 파인애플은 압착기로 짜며, 라즈베리로도 베리 주스를 짠다. */
    @GameTest(template = "empty_5x4x5")
    public static void ovenAndPress(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_STUFFED_BELL_PEPPER.get())), ModItems.STUFFED_BELL_PEPPER.get(), 1);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_OATMEAL_COOKIE.get())), ModItems.OATMEAL_COOKIE.get(), 1);
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = helper.getBlockEntity(pos);
        press.insertIngredient(new ItemStack(ModItems.PINEAPPLE.get(), 2));
        press.insertContainer(new ItemStack(Items.GLASS_BOTTLE));
        for (int i = 0; i < 4; i++) {
            press.turn();
        }
        is(helper, press.getOutput(), ModItems.PINEAPPLE_JUICE.get(), 1);
        helper.assertTrue(new ItemStack(ModItems.RASPBERRY.get()).is(net.minecraft.tags.ItemTags.create(FarmersElation.id("juice_berries"))), "라즈베리로 베리 주스를 짠다");
        helper.succeed();
    }

    /** 냄비 요리 셋과 시저 샐러드는 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void potDishesCook(GameTestHelper helper) {
        Item rice = vectorwing.farmersdelight.common.registry.ModItems.RICE.get();
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        cooks(helper, ModItems.BROCCOLI_CHEESE_SOUP.get(), 1, ModItems.BROCCOLI.get(), ModItems.BROCCOLI.get(), ModItems.CHEESE_SLICE.get(), ModItems.BUTTER.get(), onion);
        cooks(helper, ModItems.OATMEAL.get(), 1, ModItems.OATS.get(), ModItems.OATS.get(), vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), Items.HONEY_BOTTLE);
        cooks(helper, ModItems.PINEAPPLE_FRIED_RICE.get(), 1, rice, ModItems.PINEAPPLE.get(), vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get(), Items.EGG, Items.CARROT, onion);
        for (Item dish : List.of(ModItems.CAESAR_SALAD.get(), ModItems.BROCCOLI_CHEESE_SOUP.get(), ModItems.OATMEAL.get(), ModItems.PINEAPPLE_FRIED_RICE.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }
}
