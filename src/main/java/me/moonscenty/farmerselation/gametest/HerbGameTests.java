package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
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

/** 로즈마리, 타임, 파슬리, 오레가노, 사프란, 라벤더: 심고 거두기, 야생 작물 바이옴, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HerbGameTests {
    private HerbGameTests() {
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

    /** 로즈마리와 라벤더는 거둔 가지를, 사프란은 알뿌리를, 나머지 셋은 씨앗을 심는다. 다 자란 것을 부수면 수확물이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void herbsGrowAndDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.ROSEMARY.get(), ModBlocks.ROSEMARY_CROP.get(), ModItems.ROSEMARY.get()},
                {ModItems.THYME_SEEDS.get(), ModBlocks.THYME_CROP.get(), ModItems.THYME.get()},
                {ModItems.PARSLEY_SEEDS.get(), ModBlocks.PARSLEY_CROP.get(), ModItems.PARSLEY.get()},
                {ModItems.OREGANO_SEEDS.get(), ModBlocks.OREGANO_CROP.get(), ModItems.OREGANO.get()},
                {ModItems.SAFFRON_BULB.get(), ModBlocks.SAFFRON_CROP.get(), ModItems.SAFFRON.get()},
                {ModItems.LAVENDER.get(), ModBlocks.LAVENDER_CROP.get(), ModItems.LAVENDER.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[2])), "수확: " + set[2]);
        }
        crafts(helper, ModItems.THYME_SEEDS.get(), 2, 0, ModItems.THYME.get());
        crafts(helper, ModItems.PARSLEY_SEEDS.get(), 2, 0, ModItems.PARSLEY.get());
        crafts(helper, ModItems.OREGANO_SEEDS.get(), 2, 0, ModItems.OREGANO.get());
        crafts(helper, ModItems.SAFFRON_BULB.get(), 1, 0, ModItems.SAFFRON.get());
        helper.succeed();
    }

    /** 야생 허브는 저마다 정해진 바이옴에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildHerbsHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var places = java.util.Map.<String, List<ResourceKey<Biome>>>of(
                "rosemary", List.of(Biomes.SAVANNA, Biomes.WINDSWEPT_HILLS), "thyme", List.of(Biomes.MEADOW, Biomes.WINDSWEPT_HILLS),
                "parsley", List.of(Biomes.PLAINS, Biomes.RIVER), "oregano", List.of(Biomes.FOREST, Biomes.SUNFLOWER_PLAINS),
                "saffron", List.of(Biomes.CHERRY_GROVE, Biomes.MEADOW), "lavender", List.of(Biomes.PLAINS, Biomes.FLOWER_FOREST));
        places.forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 로즈마리 양갈비는 재워서 화로나 석쇠에, 라벤더 쇼트브레드는 빚어서 화덕에 굽는다. */
    @GameTest(template = "empty_5x4x5")
    public static void lambChopsAndShortbreadBake(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        crafts(helper, ModItems.RAW_ROSEMARY_LAMB_CHOPS.get(), 1, 0, Items.MUTTON, ModItems.ROSEMARY.get(), ModItems.GARLIC.get(), ModItems.BLACK_PEPPER.get());
        ItemStack raw = new ItemStack(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get());
        is(helper, process(level, RecipeType.SMELTING, raw), ModItems.ROSEMARY_LAMB_CHOPS.get(), 1);
        is(helper, process(level, ModRecipes.GRILLING.get(), raw), ModItems.ROSEMARY_LAMB_CHOPS.get(), 1);
        crafts(helper, ModItems.RAW_LAVENDER_SHORTBREAD.get(), 4, 0, ModItems.LAVENDER.get(), ModItems.WHEAT_FLOUR.get(), ModItems.WHEAT_FLOUR.get(),
                ModItems.BUTTER.get(), Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_LAVENDER_SHORTBREAD.get())), ModItems.LAVENDER_SHORTBREAD.get(), 1);
        helper.succeed();
    }

    /** 수프, 파스타, 파에야는 냄비에 끓이고 샐러드는 제작대에서 버무린다. 모두 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void herbDishesKeepTheirBowls(GameTestHelper helper) {
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        Item tomato = vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get();
        cooks(helper, ModItems.CREAM_OF_MUSHROOM_SOUP.get(), 1, Items.BROWN_MUSHROOM, Items.BROWN_MUSHROOM, vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(),
                ModItems.BUTTER.get(), onion, ModItems.THYME.get());
        cooks(helper, ModItems.AGLIO_E_OLIO.get(), 1, ModItems.RAW_NOODLES.get(), ModItems.GARLIC.get(), ModItems.GARLIC.get(), ModItems.OLIVE_OIL.get(),
                ModItems.CHILI_POWDER.get(), ModItems.PARSLEY.get());
        cooks(helper, ModItems.PAELLA.get(), 1, vectorwing.farmersdelight.common.registry.ModItems.RICE.get(), ModItems.SAFFRON.get(), Items.COD, ModItems.BELL_PEPPER.get(), onion, tomato);
        crafts(helper, ModItems.GREEK_SALAD.get(), 1, 0, tomato, ModItems.CUCUMBER.get(), ModItems.OLIVE.get(), ModItems.CHEESE_SLICE.get(), ModItems.OREGANO.get(), Items.BOWL);
        for (Item dish : List.of(ModItems.CREAM_OF_MUSHROOM_SOUP.get(), ModItems.AGLIO_E_OLIO.get(), ModItems.PAELLA.get(), ModItems.GREEK_SALAD.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }

    /** 라벤더 둘을 냄비에 우리면 라벤더차가 되고, 편안함을 주며 빈 병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void lavenderTeaComforts(GameTestHelper helper) {
        cooks(helper, ModItems.LAVENDER_TEA.get(), 1, ModItems.LAVENDER.get(), ModItems.LAVENDER.get());
        ItemStack tea = new ItemStack(ModItems.LAVENDER_TEA.get());
        helper.assertTrue(tea.getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "라벤더차 빈 병");
        helper.assertTrue(tea.get(DataComponents.FOOD).effects().stream()
                .anyMatch(e -> e.effect().is(vectorwing.farmersdelight.common.registry.ModEffects.COMFORT)), "라벤더차 편안함");
        helper.succeed();
    }
}
