package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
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
import net.minecraft.tags.ItemTags;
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

/** 고구마, 가지, 땅콩, 참깨, 블루베리: 심고 거두기, 야생 작물 바이옴, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NewCropFoodGameTests {
    private NewCropFoodGameTests() {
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

    /** 심는 것은 저마다 제 작물이 되고, 다 자란 것을 부수면 수확물이 나온다. 가지만 씨앗이 따로 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void fiveCropsGrowAndDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.SWEET_POTATO.get(), ModBlocks.SWEET_POTATO_CROP.get(), ModItems.SWEET_POTATO.get()},
                {ModItems.EGGPLANT_SEEDS.get(), ModBlocks.EGGPLANT_CROP.get(), ModItems.EGGPLANT.get()},
                {ModItems.PEANUT.get(), ModBlocks.PEANUT_CROP.get(), ModItems.PEANUT.get()},
                {ModItems.SESAME.get(), ModBlocks.SESAME_CROP.get(), ModItems.SESAME.get()},
                {ModItems.BLUEBERRY.get(), ModBlocks.BLUEBERRY_CROP.get(), ModItems.BLUEBERRY.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[2])), "수확: " + set[2]);
        }
        is(helper, helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid(ModItems.EGGPLANT.get()), helper.getLevel())
                .map(r -> r.value().getResultItem(helper.getLevel().registryAccess())).orElse(ItemStack.EMPTY), ModItems.EGGPLANT_SEEDS.get(), 2);
        helper.succeed();
    }

    /** 야생 작물은 저마다 정해진 바이옴에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildCropsHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var places = java.util.Map.<String, List<ResourceKey<Biome>>>of(
                "sweet_potato", List.of(Biomes.PLAINS, Biomes.WINDSWEPT_HILLS), "eggplant", List.of(Biomes.RIVER, Biomes.MEADOW),
                "peanut", List.of(Biomes.SAVANNA), "sesame", List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS),
                "blueberry", List.of(Biomes.TAIGA, Biomes.BIRCH_FOREST));
        places.forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 굽기 셋과 그릴, 맷돌 전분, 압착기의 참기름과 땅콩버터. 참기름은 튀김솥에 붓지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void cropsAreProcessed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item[] roast : new Item[][] {{ModItems.SWEET_POTATO.get(), ModItems.BAKED_SWEET_POTATO.get()},
                {ModItems.EGGPLANT.get(), ModItems.GRILLED_EGGPLANT.get()}, {ModItems.PEANUT.get(), ModItems.ROASTED_PEANUTS.get()}}) {
            for (RecipeType<? extends Recipe<SingleRecipeInput>> type : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
                is(helper, process(level, type, new ItemStack(roast[0])), roast[1], 1);
            }
        }
        is(helper, process(level, ModRecipes.GRILLING.get(), new ItemStack(ModItems.EGGPLANT.get())), ModItems.GRILLED_EGGPLANT.get(), 1);
        is(helper, process(level, ModRecipes.GRILLING.get(), new ItemStack(ModItems.SWEET_POTATO.get())), ModItems.BAKED_SWEET_POTATO.get(), 1);
        is(helper, process(level, ModRecipes.MILLING.get(), new ItemStack(ModItems.SWEET_POTATO.get(), 2)), ModItems.SWEET_POTATO_STARCH.get(), 2);
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Item[] pressed : new Item[][] {{ModItems.SESAME.get(), ModItems.SESAME_OIL.get()}, {ModItems.ROASTED_PEANUTS.get(), ModItems.PEANUT_BUTTER.get()}}) {
            helper.setBlock(pos, Blocks.AIR);
            helper.setBlock(pos, ModBlocks.FOOD_PRESS.get());
            FoodPressBlockEntity press = helper.getBlockEntity(pos);
            press.insertIngredient(new ItemStack(pressed[0], 4));
            press.insertContainer(new ItemStack(Items.GLASS_BOTTLE));
            for (int i = 0; i < 4; i++) {
                press.turn();
            }
            is(helper, press.getOutput(), pressed[1], 1);
        }
        helper.assertFalse(new ItemStack(ModItems.SESAME_OIL.get()).is(DeepFryerBlockEntity.COOKING_OILS), "참기름은 식용유가 아니다");
        helper.assertTrue(new ItemStack(ModItems.BLUEBERRY.get()).is(ItemTags.create(FarmersElation.id("juice_berries"))), "블루베리로 베리 주스를 짠다");
        helper.succeed();
    }

    /** 냄비 요리 넷. 그릇 요리는 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void potDishesCook(GameTestHelper helper) {
        cooks(helper, ModItems.CANDIED_SWEET_POTATO.get(), 2, ModItems.SWEET_POTATO.get(), ModItems.SWEET_POTATO.get(),
                ModItems.OLIVE_OIL.get(), Items.SUGAR, ModItems.SESAME.get());
        cooks(helper, ModItems.JAPCHAE.get(), 1, ModItems.GLASS_NOODLES.get(), Items.BEEF, Items.CARROT, Items.BROWN_MUSHROOM,
                ModItems.SOY_SAUCE.get(), ModItems.SESAME_OIL.get());
        cooks(helper, ModItems.YUXIANG_EGGPLANT.get(), 1, ModItems.EGGPLANT.get(), ModItems.EGGPLANT.get(), Items.PORKCHOP,
                ModItems.GOCHUJANG.get(), ModItems.GARLIC.get(), ModItems.GREEN_ONION.get());
        cooks(helper, ModItems.DANDAN_NOODLES.get(), 1, ModItems.RAW_NOODLES.get(), Items.PORKCHOP, ModItems.CHILI_POWDER.get(),
                ModItems.SESAME.get(), ModItems.ROASTED_PEANUTS.get(), ModItems.GREEN_ONION.get());
        for (Item dish : List.of(ModItems.JAPCHAE.get(), ModItems.YUXIANG_EGGPLANT.get(), ModItems.DANDAN_NOODLES.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }

    /** 땅콩버터 샌드위치는 아무 잼이나 받고 두 병을 돌려준다. 블루베리 머핀은 반죽을 화덕에 굽는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sandwichAndMuffin(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item jam : List.of(ModItems.BLUEBERRY_JAM.get(), ModItems.STRAWBERRY_JAM.get())) {
            CraftingInput grid = grid(Items.BREAD, Items.BREAD, ModItems.PEANUT_BUTTER.get(), jam);
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value();
            is(helper, recipe.assemble(grid, level.registryAccess()), ModItems.PEANUT_BUTTER_SANDWICH.get(), 2);
            helper.assertTrue(recipe.getRemainingItems(grid).stream().filter(s -> s.is(Items.GLASS_BOTTLE)).count() == 2, "병 둘: " + jam);
        }
        CraftingInput batter = grid(ModItems.WHEAT_FLOUR.get(), Items.EGG, Items.SUGAR, ModItems.BLUEBERRY.get(), ModItems.BLUEBERRY.get());
        is(helper, level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, batter, level)
                .map(r -> r.value().assemble(batter, level.registryAccess())).orElse(ItemStack.EMPTY), ModItems.RAW_BLUEBERRY_MUFFIN.get(), 2);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_BLUEBERRY_MUFFIN.get())), ModItems.BLUEBERRY_MUFFIN.get(), 1);
        helper.succeed();
    }
}
