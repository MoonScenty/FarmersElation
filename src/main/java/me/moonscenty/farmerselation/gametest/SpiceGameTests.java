package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.KneadingBoardBlockEntity;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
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

/** 향신료(후추, 겨자, 바질, 민트, 고수): 심고 거두기, 야생 작물 바이옴, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SpiceGameTests {
    private SpiceGameTests() {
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

    /** 통후추, 겨자씨, 민트는 거둔 것을 심고, 바질과 고수는 씨앗을 심는다. 다 자란 것을 부수면 수확물이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void spiceCropsGrowAndDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.PEPPERCORN.get(), ModBlocks.PEPPERCORN_CROP.get(), ModItems.PEPPERCORN.get()},
                {ModItems.MUSTARD_SEED.get(), ModBlocks.MUSTARD_SEED_CROP.get(), ModItems.MUSTARD_SEED.get()},
                {ModItems.BASIL_SEEDS.get(), ModBlocks.BASIL_CROP.get(), ModItems.BASIL.get()},
                {ModItems.MINT.get(), ModBlocks.MINT_CROP.get(), ModItems.MINT.get()},
                {ModItems.CILANTRO_SEEDS.get(), ModBlocks.CILANTRO_CROP.get(), ModItems.CILANTRO.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[2])), "수확: " + set[2]);
        }
        crafts(helper, ModItems.BASIL_SEEDS.get(), 2, 0, ModItems.BASIL.get());
        crafts(helper, ModItems.CILANTRO_SEEDS.get(), 2, 0, ModItems.CILANTRO.get());
        helper.succeed();
    }

    /** 야생 향신료는 저마다 정해진 바이옴에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildSpicesHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var places = java.util.Map.<String, List<ResourceKey<Biome>>>of(
                "peppercorn", List.of(Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE), "mustard_seed", List.of(Biomes.MEADOW, Biomes.SUNFLOWER_PLAINS),
                "basil", List.of(Biomes.FLOWER_FOREST, Biomes.CHERRY_GROVE), "mint", List.of(Biomes.RIVER),
                "cilantro", List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP));
        places.forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 절구의 후춧가루, 맷돌의 쌀가루, 섞어 만드는 카레 가루와 병에 담는 머스터드, 바질 페스토. */
    @GameTest(template = "empty_5x4x5")
    public static void spicesAreProcessed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        is(helper, process(level, ModRecipes.GRINDING.get(), new ItemStack(ModItems.PEPPERCORN.get())), ModItems.BLACK_PEPPER.get(), 2);
        is(helper, process(level, ModRecipes.MILLING.get(), new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.RICE.get(), 2)),
                ModItems.RICE_FLOUR.get(), 2);
        crafts(helper, ModItems.CURRY_POWDER.get(), 2, 0, ModItems.BLACK_PEPPER.get(), ModItems.CHILI_POWDER.get(), ModItems.GINGER.get(), ModItems.MUSTARD_SEED.get());
        crafts(helper, ModItems.MUSTARD.get(), 1, 0, ModItems.MUSTARD_SEED.get(), ModItems.MUSTARD_SEED.get(), ModItems.MUSTARD_SEED.get(),
                ModItems.LEMON.get(), Items.GLASS_BOTTLE);
        crafts(helper, ModItems.PESTO.get(), 1, 1, ModItems.BASIL.get(), ModItems.BASIL.get(), ModItems.BASIL.get(), ModItems.OLIVE_OIL.get(),
                ModItems.GARLIC.get(), ModItems.CHEESE_SLICE.get(), Items.GLASS_BOTTLE);
        helper.succeed();
    }

    /** 쌀가루 둘과 물 양동이를 반죽대에서 반죽하면 쌀국수 면 두 개가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void kneadingBoardMakesRiceNoodles(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.KNEADING_BOARD.get());
        KneadingBoardBlockEntity board = helper.getBlockEntity(pos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (ItemStack stack : List.of(new ItemStack(ModItems.RICE_FLOUR.get(), 2), new ItemStack(Items.WATER_BUCKET), ItemStack.EMPTY)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            if (!stack.isEmpty()) {
                helper.useBlock(pos, player);
            }
        }
        for (int i = 0; i < KneadingRecipe.DEFAULT_KNEADS; i++) {
            helper.useBlock(pos, player);
        }
        is(helper, board.getOutput(), ModItems.RICE_NOODLES.get(), 2);
        helper.succeed();
    }

    /** 냄비 요리 다섯과 민트차. 그릇 요리는 그릇이, 민트차는 병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void spiceDishesCook(GameTestHelper helper) {
        Item rice = vectorwing.farmersdelight.common.registry.ModItems.RICE.get();
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        cooks(helper, ModItems.CURRY_RICE.get(), 1, rice, Items.BEEF, Items.POTATO, Items.CARROT, onion, ModItems.CURRY_POWDER.get());
        cooks(helper, ModItems.KATSU_CURRY.get(), 1, rice, ModItems.TONKATSU.get(), Items.POTATO, onion, ModItems.CURRY_POWDER.get());
        cooks(helper, ModItems.CARBONARA.get(), 1, ModItems.RAW_NOODLES.get(), vectorwing.farmersdelight.common.registry.ModItems.BACON.get(),
                Items.EGG, ModItems.CHEESE_SLICE.get(), ModItems.BLACK_PEPPER.get());
        cooks(helper, ModItems.PESTO_PASTA.get(), 1, ModItems.RAW_NOODLES.get(), ModItems.PESTO.get(), ModItems.CHEESE_SLICE.get());
        cooks(helper, ModItems.PHO.get(), 1, ModItems.RICE_NOODLES.get(), Items.BEEF, ModItems.CILANTRO.get(), onion, ModItems.BLACK_PEPPER.get());
        cooks(helper, ModItems.MINT_TEA.get(), 1, ModItems.MINT.get(), ModItems.MINT.get());
        for (Item dish : List.of(ModItems.CURRY_RICE.get(), ModItems.KATSU_CURRY.get(), ModItems.CARBONARA.get(), ModItems.PESTO_PASTA.get(), ModItems.PHO.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.assertTrue(new ItemStack(ModItems.MINT_TEA.get()).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "민트차 빈 병");
        helper.succeed();
    }

    /** 조합대에서 차리는 것: 허니 머스터드 치킨은 두 병, 반미는 한 병을 돌려주고, 날 피자에 바질을 얹고, 민트를 얼린다. */
    @GameTest(template = "empty_5x4x5")
    public static void spiceDishesCraft(GameTestHelper helper) {
        crafts(helper, ModItems.HONEY_MUSTARD_CHICKEN.get(), 2, 2, ModItems.FRIED_CHICKEN.get(), ModItems.FRIED_CHICKEN.get(),
                ModItems.MUSTARD.get(), Items.HONEY_BOTTLE);
        crafts(helper, ModItems.BANH_MI.get(), 2, 1, ModItems.BAGUETTE.get(), Items.COOKED_PORKCHOP, ModItems.CILANTRO.get(),
                ModItems.CUCUMBER.get(), ModItems.MAYONNAISE.get());
        crafts(helper, ModItems.RAW_MARGHERITA_PIZZA.get(), 1, 0, ModItems.RAW_CHEESE_PIZZA.get(), ModItems.MOZZARELLA.get(), ModItems.BASIL.get(), ModItems.BASIL.get());
        crafts(helper, ModItems.MINT_CHOCOLATE_ICE_CREAM.get(), 1, 0, ModItems.WHIPPED_CREAM.get(), ModItems.CHOCOLATE.get(), ModItems.MINT.get(),
                Items.ICE, Items.BOWL);
        helper.succeed();
    }
}
