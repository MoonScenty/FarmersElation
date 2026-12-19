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

/** 순무, 콜리플라워, 아스파라거스, 셀러리, 호밀, 블랙베리: 심고 거두기, 야생 작물 바이옴, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RootAndRyeCropGameTests {
    private RootAndRyeCropGameTests() {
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

    /** 호밀과 블랙베리는 거둔 것을 심고, 나머지 넷은 씨앗을 심는다. 다 자란 것을 부수면 수확물이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void sixCropsGrowAndDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.TURNIP_SEEDS.get(), ModBlocks.TURNIP_CROP.get(), ModItems.TURNIP.get()},
                {ModItems.CAULIFLOWER_SEEDS.get(), ModBlocks.CAULIFLOWER_CROP.get(), ModItems.CAULIFLOWER.get()},
                {ModItems.ASPARAGUS_SEEDS.get(), ModBlocks.ASPARAGUS_CROP.get(), ModItems.ASPARAGUS.get()},
                {ModItems.CELERY_SEEDS.get(), ModBlocks.CELERY_CROP.get(), ModItems.CELERY.get()},
                {ModItems.RYE.get(), ModBlocks.RYE_CROP.get(), ModItems.RYE.get()},
                {ModItems.BLACKBERRY.get(), ModBlocks.BLACKBERRY_CROP.get(), ModItems.BLACKBERRY.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[2])), "수확: " + set[2]);
        }
        crafts(helper, ModItems.TURNIP_SEEDS.get(), 2, 0, ModItems.TURNIP.get());
        crafts(helper, ModItems.CAULIFLOWER_SEEDS.get(), 2, 0, ModItems.CAULIFLOWER.get());
        crafts(helper, ModItems.ASPARAGUS_SEEDS.get(), 2, 0, ModItems.ASPARAGUS.get());
        crafts(helper, ModItems.CELERY_SEEDS.get(), 2, 0, ModItems.CELERY.get());
        ItemStack berry = new ItemStack(ModItems.BLACKBERRY.get());
        helper.assertTrue(berry.has(DataComponents.FOOD) && berry.is(net.minecraft.tags.ItemTags.create(FarmersElation.id("juice_berries"))), "블랙베리는 날로 먹고 주스도 짠다");
        helper.succeed();
    }

    /** 야생 작물은 저마다 정해진 바이옴에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildCropsHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var places = java.util.Map.<String, List<ResourceKey<Biome>>>of(
                "turnip", List.of(Biomes.WINDSWEPT_HILLS, Biomes.SNOWY_PLAINS), "cauliflower", List.of(Biomes.MEADOW, Biomes.FLOWER_FOREST),
                "asparagus", List.of(Biomes.RIVER, Biomes.SAVANNA), "celery", List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
                "rye", List.of(Biomes.TAIGA, Biomes.SNOWY_PLAINS), "blackberry", List.of(Biomes.DARK_FOREST, Biomes.BIRCH_FOREST));
        places.forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 호밀은 맷돌에 갈아 반죽하고 화덕에 구워 빵이 된다. 호밀빵은 빵 태그에 들고 파스트라미 샌드위치를 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void ryeBecomesBread(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var manager = level.getRecipeManager();
        is(helper, manager.byKey(FarmersElation.id("milling/rye_flour")).orElseThrow().value().getResultItem(level.registryAccess()), ModItems.RYE_FLOUR.get(), 2);
        is(helper, manager.byKey(FarmersElation.id("kneading/raw_rye_bread")).orElseThrow().value().getResultItem(level.registryAccess()), ModItems.RAW_RYE_BREAD.get(), 2);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_RYE_BREAD.get())), ModItems.RYE_BREAD.get(), 1);
        helper.assertTrue(new ItemStack(ModItems.RYE_BREAD.get()).is(net.neoforged.neoforge.common.Tags.Items.FOODS_BREAD), "호밀빵도 빵이다");
        crafts(helper, ModItems.PASTRAMI_SANDWICH.get(), 2, 1, ModItems.RYE_BREAD.get(), ModItems.RYE_BREAD.get(), ModItems.SMOKED_BEEF.get(), ModItems.CHEESE_SLICE.get(), ModItems.MUSTARD.get());
        helper.succeed();
    }

    /** 그라탱과 코블러는 빚어 화덕에, 아스파라거스 베이컨 말이는 화로와 석쇠에 굽는다. */
    @GameTest(template = "empty_5x4x5")
    public static void ovenAndGrillDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        crafts(helper, ModItems.RAW_CAULIFLOWER_GRATIN.get(), 1, 1, ModItems.CAULIFLOWER.get(), ModItems.CAULIFLOWER.get(), vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(),
                ModItems.BUTTER.get(), ModItems.CHEESE_SLICE.get(), Items.BOWL);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_CAULIFLOWER_GRATIN.get())), ModItems.CAULIFLOWER_GRATIN.get(), 1);
        crafts(helper, ModItems.RAW_BLACKBERRY_COBBLER.get(), 2, 0, ModItems.BLACKBERRY.get(), ModItems.BLACKBERRY.get(), ModItems.BLACKBERRY.get(),
                ModItems.WHEAT_FLOUR.get(), ModItems.BUTTER.get(), Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_BLACKBERRY_COBBLER.get())), ModItems.BLACKBERRY_COBBLER.get(), 1);
        crafts(helper, ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get(), 2, 0, ModItems.ASPARAGUS.get(), ModItems.ASPARAGUS.get(), vectorwing.farmersdelight.common.registry.ModItems.BACON.get());
        ItemStack raw = new ItemStack(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get());
        is(helper, process(level, RecipeType.SMELTING, raw), ModItems.BACON_WRAPPED_ASPARAGUS.get(), 1);
        is(helper, process(level, ModRecipes.GRILLING.get(), raw), ModItems.BACON_WRAPPED_ASPARAGUS.get(), 1);
        helper.succeed();
    }

    /** 포토푀와 미네스트로네는 냄비에 끓이고, 그라탱과 함께 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void potDishesCook(GameTestHelper helper) {
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        cooks(helper, ModItems.POT_AU_FEU.get(), 1, Items.BEEF, ModItems.TURNIP.get(), ModItems.CELERY.get(), Items.CARROT, Items.POTATO, onion);
        cooks(helper, ModItems.MINESTRONE.get(), 1, ModItems.CELERY.get(), vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get(), vectorwing.farmersdelight.common.registry.ModItems.RAW_PASTA.get(), Items.CARROT, onion, ModItems.GARLIC.get());
        for (Item dish : List.of(ModItems.POT_AU_FEU.get(), ModItems.MINESTRONE.get(), ModItems.CAULIFLOWER_GRATIN.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }
}
