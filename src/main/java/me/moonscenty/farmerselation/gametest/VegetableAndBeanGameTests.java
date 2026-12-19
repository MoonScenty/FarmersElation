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

/** 채소와 콩(시금치, 애호박, 팥, 완두콩): 심고 거두기, 야생 작물 바이옴, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VegetableAndBeanGameTests {
    private VegetableAndBeanGameTests() {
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

    /** 팥과 완두콩은 거둔 것을 심고, 시금치와 애호박은 씨앗을 심는다. 다 자란 것을 부수면 수확물이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void vegetablesAndBeansGrowAndDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.SPINACH_SEEDS.get(), ModBlocks.SPINACH_CROP.get(), ModItems.SPINACH.get()},
                {ModItems.ZUCCHINI_SEEDS.get(), ModBlocks.ZUCCHINI_CROP.get(), ModItems.ZUCCHINI.get()},
                {ModItems.RED_BEAN.get(), ModBlocks.RED_BEAN_CROP.get(), ModItems.RED_BEAN.get()},
                {ModItems.PEAS.get(), ModBlocks.PEAS_CROP.get(), ModItems.PEAS.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[2])), "수확: " + set[2]);
        }
        crafts(helper, ModItems.SPINACH_SEEDS.get(), 2, 0, ModItems.SPINACH.get());
        crafts(helper, ModItems.ZUCCHINI_SEEDS.get(), 2, 0, ModItems.ZUCCHINI.get());
        helper.succeed();
    }

    /** 야생 채소와 콩은 저마다 정해진 바이옴에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildVegetablesHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var places = java.util.Map.<String, List<ResourceKey<Biome>>>of(
                "spinach", List.of(Biomes.TAIGA, Biomes.SNOWY_PLAINS), "zucchini", List.of(Biomes.BIRCH_FOREST),
                "red_bean", List.of(Biomes.SAVANNA), "peas", List.of(Biomes.FOREST, Biomes.MEADOW));
        places.forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 애호박은 화로, 훈연기, 모닥불, 석쇠에 굽고, 달걀옷을 입힌 것은 화로, 훈연기, 모닥불에 부친다. */
    @GameTest(template = "empty_5x4x5")
    public static void zucchiniIsGrilledAndPanFried(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        crafts(helper, ModItems.RAW_ZUCCHINI_JEON.get(), 3, 0, ModItems.ZUCCHINI.get(), ModItems.WHEAT_FLOUR.get(), Items.EGG);
        for (Item[] pair : new Item[][] {{ModItems.ZUCCHINI.get(), ModItems.GRILLED_ZUCCHINI.get()}, {ModItems.RAW_ZUCCHINI_JEON.get(), ModItems.ZUCCHINI_JEON.get()}}) {
            for (RecipeType<? extends Recipe<SingleRecipeInput>> type : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
                is(helper, process(level, type, new ItemStack(pair[0])), pair[1], 1);
            }
        }
        is(helper, process(level, ModRecipes.GRILLING.get(), new ItemStack(ModItems.ZUCCHINI.get())), ModItems.GRILLED_ZUCCHINI.get(), 1);
        helper.succeed();
    }

    /** 냄비 요리 넷은 그릇이 남고, 단팥은 그릇 없이 두 개가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void potDishesCook(GameTestHelper helper) {
        Item rice = vectorwing.farmersdelight.common.registry.ModItems.RICE.get();
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        cooks(helper, ModItems.SPINACH_SOUP.get(), 1, ModItems.SPINACH.get(), ModItems.SPINACH.get(), ModItems.DOENJANG.get(), ModItems.TOFU.get(), ModItems.GREEN_ONION.get());
        cooks(helper, ModItems.SPINACH_CURRY.get(), 1, rice, ModItems.SPINACH.get(), ModItems.SPINACH.get(), onion, ModItems.CHEESE_SLICE.get(), ModItems.CURRY_POWDER.get());
        cooks(helper, ModItems.RED_BEAN_PASTE.get(), 2, ModItems.RED_BEAN.get(), ModItems.RED_BEAN.get(), ModItems.RED_BEAN.get(), Items.SUGAR);
        cooks(helper, ModItems.RED_BEAN_PORRIDGE.get(), 1, ModItems.RED_BEAN.get(), ModItems.RED_BEAN.get(), rice, ModItems.RICE_CAKE.get(), Items.SUGAR);
        cooks(helper, ModItems.PEA_SOUP.get(), 1, ModItems.PEAS.get(), ModItems.PEAS.get(), Items.POTATO, onion, ModItems.BUTTER.get());
        for (Item dish : List.of(ModItems.SPINACH_SOUP.get(), ModItems.SPINACH_CURRY.get(), ModItems.RED_BEAN_PORRIDGE.get(), ModItems.PEA_SOUP.get(), ModItems.PATBINGSU.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }

    /** 단팥으로 빚은 단팥빵과 붕어빵은 화덕에 굽고, 팥빙수는 우유병이 빈 병으로 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void redBeanSweets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        crafts(helper, ModItems.RAW_RED_BEAN_BUN.get(), 2, 0, vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), ModItems.RED_BEAN_PASTE.get(), ModItems.BUTTER.get());
        crafts(helper, ModItems.RAW_BUNGEOPPANG.get(), 2, 0, ModItems.WHEAT_FLOUR.get(), Items.EGG, ModItems.RED_BEAN_PASTE.get());
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_RED_BEAN_BUN.get())), ModItems.RED_BEAN_BUN.get(), 1);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_BUNGEOPPANG.get())), ModItems.BUNGEOPPANG.get(), 1);
        crafts(helper, ModItems.PATBINGSU.get(), 1, 1, Items.ICE, ModItems.RED_BEAN_PASTE.get(), ModItems.RICE_CAKE.get(),
                vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), Items.BOWL);
        helper.succeed();
    }
}
