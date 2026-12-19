package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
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
import net.minecraft.world.level.block.StemBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 키위, 죽순, 해바라기씨, 머스크멜론: 심고 거두기, 야생 작물 바이옴. 바나나와 코코넛까지 여섯 가지로 만드는 음식. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TropicalAndMelonGameTests {
    private TropicalAndMelonGameTests() {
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

    /** 죽순과 해바라기씨는 거둔 것을 그대로, 키위는 씨앗을 심는다. 키위는 홉처럼 두 칸으로 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void newCropsGrowAndDrop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Object[] set : new Object[][] {{ModItems.BAMBOO_SHOOT.get(), ModBlocks.BAMBOO_SHOOT_CROP.get()}, {ModItems.SUNFLOWER_SEEDS.get(), ModBlocks.SUNFLOWER_SEEDS_CROP.get()}}) {
            CropBlock crop = (CropBlock) set[1];
            helper.assertTrue(Block.byItem((Item) set[0]) == crop, "심는 작물: " + set[0]);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), level, helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is((Item) set[0])), "수확: " + set[0]);
        }
        TallCropBlock kiwi = ModBlocks.KIWI_CROP.get();
        helper.assertTrue(Block.byItem(ModItems.KIWI_SEEDS.get()) == kiwi, "키위 씨앗");
        helper.setBlock(pos, kiwi);
        for (int i = 0; i < TallCropBlock.MAX_AGE; i++) {
            kiwi.performBonemeal(level, level.random, helper.absolutePos(pos), helper.getBlockState(pos));
        }
        helper.assertBlockPresent(kiwi, pos.above());
        level.destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(ModItems.KIWI.get(), pos, 3.0);
        crafts(helper, ModItems.KIWI_SEEDS.get(), 2, 0, ModItems.KIWI.get());
        helper.succeed();
    }

    /** 머스크멜론 줄기는 경작지에서 다 자라면 옆 흙에 열매를 맺고 열매 쪽으로 붙는다. 열매를 깨면 조각이 3~9개 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void muskmelonStemBearsFruit(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(2, 2, 2);
        for (BlockPos soil : BlockPos.betweenClosed(1, 1, 1, 3, 1, 3)) {
            helper.setBlock(soil, Blocks.DIRT);
        }
        helper.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7));
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.setBlock(pos.above(2), Blocks.GLOWSTONE);
        helper.assertTrue(Block.byItem(ModItems.MUSKMELON_SEEDS.get()) == ModBlocks.MUSKMELON_STEM.get(), "머스크멜론 씨앗");
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.MUSKMELON_STEM.get().defaultBlockState().setValue(StemBlock.AGE, StemBlock.MAX_AGE));
        helper.runAfterDelay(5, () -> {
            for (int i = 0; i < 2000 && level.getBlockState(abs).is(ModBlocks.MUSKMELON_STEM.get()); i++) {
                level.getBlockState(abs).randomTick(level, abs, level.random);
            }
            helper.assertBlockPresent(ModBlocks.ATTACHED_MUSKMELON_STEM.get(), pos);
            BlockPos fruit = pos.relative(helper.getBlockState(pos).getValue(net.minecraft.world.level.block.AttachedStemBlock.FACING));
            helper.assertBlockPresent(ModBlocks.MUSKMELON.get(), fruit);
            int slices = Block.getDrops(helper.getBlockState(fruit), level, helper.absolutePos(fruit), null).stream()
                    .filter(s -> s.is(ModItems.MUSKMELON_SLICE.get())).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(slices >= 3 && slices <= 9, "조각 3~9: " + slices);
            helper.setBlock(fruit, Blocks.AIR);
            helper.assertBlockPresent(ModBlocks.MUSKMELON_STEM.get(), pos);
            helper.succeed();
        });
    }

    /** 키위는 벚나무 숲, 죽순은 대나무 정글, 해바라기씨는 평원, 머스크멜론은 사바나에 나고 사막에는 하나도 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildCropsHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        java.util.Map.<String, List<ResourceKey<Biome>>>of("kiwi", List.of(Biomes.CHERRY_GROVE, Biomes.WINDSWEPT_FOREST), "bamboo_shoot", List.of(Biomes.BAMBOO_JUNGLE),
                "sunflower_seeds", List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS), "muskmelon", List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU)).forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        helper.succeed();
    }

    /** 코코넛, 키위, 머스크멜론, 해바라기씨는 압착기에서 음료와 기름이 되고, 해바라기씨는 볶는다. 해바라기씨유는 튀김기 기름이다. */
    @GameTest(template = "empty_5x4x5")
    public static void pressesAndRoasts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item made : List.<Item>of(ModItems.COCONUT_MILK.get(), ModItems.KIWI_JUICE.get(), ModItems.MUSKMELON_JUICE.get(), ModItems.SUNFLOWER_OIL.get())) {
            var id = FarmersElation.id("pressing/" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(made).getPath());
            is(helper, level.getRecipeManager().byKey(id).orElseThrow().value().getResultItem(level.registryAccess()), made, 1);
        }
        helper.assertTrue(new ItemStack(ModItems.SUNFLOWER_OIL.get()).is(DeepFryerBlockEntity.COOKING_OILS), "튀김 기름");
        for (RecipeType<? extends Recipe<SingleRecipeInput>> type : List.<RecipeType<? extends Recipe<SingleRecipeInput>>>of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            is(helper, process(level, type, new ItemStack(ModItems.SUNFLOWER_SEEDS.get())), ModItems.ROASTED_SUNFLOWER_SEEDS.get(), 1);
        }
        helper.succeed();
    }

    /** 바나나 빵과 멜론빵은 빚어 화덕에 굽고, 바나나 우유는 양동이 하나로 세 병을 담는다. 머스크멜론 조각은 씨앗이나 열매로 되돌린다. */
    @GameTest(template = "empty_5x4x5")
    public static void bananaAndMelonBakes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item banana = ModItems.BANANA.get();
        Item slice = ModItems.MUSKMELON_SLICE.get();
        Item flour = ModItems.WHEAT_FLOUR.get();
        crafts(helper, ModItems.BANANA_MILK.get(), 3, 0, banana, banana, Items.MILK_BUCKET, Items.SUGAR, Items.GLASS_BOTTLE, Items.GLASS_BOTTLE, Items.GLASS_BOTTLE);
        crafts(helper, ModItems.RAW_BANANA_BREAD.get(), 2, 0, banana, banana, flour, flour, ModItems.BUTTER.get(), Items.EGG, Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_BANANA_BREAD.get())), ModItems.BANANA_BREAD.get(), 1);
        crafts(helper, ModItems.RAW_MELON_BREAD.get(), 2, 0, slice, slice, flour, flour, ModItems.BUTTER.get(), Items.EGG, Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_MELON_BREAD.get())), ModItems.MELON_BREAD.get(), 1);
        crafts(helper, ModItems.MUSKMELON_SEEDS.get(), 1, 0, slice);
        crafts(helper, ModItems.MUSKMELON.get(), 1, 0, slice, slice, slice, slice, slice, slice, slice, slice, slice);
        helper.succeed();
    }

    /** 그린 커리와 죽순밥은 냄비에 짓고 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void greenCurryAndBambooShootRice(GameTestHelper helper) {
        cooks(helper, ModItems.GREEN_CURRY.get(), 1, Items.CHICKEN, ModItems.COCONUT_MILK.get(), ModItems.BASIL.get(), ModItems.CHILI_PEPPER.get(), ModItems.GARLIC.get());
        cooks(helper, ModItems.BAMBOO_SHOOT_RICE.get(), 1, vectorwing.farmersdelight.common.registry.ModItems.RICE.get(), ModItems.BAMBOO_SHOOT.get(), ModItems.SOY_SAUCE.get(), ModItems.GREEN_ONION.get());
        for (Item dish : List.of(ModItems.GREEN_CURRY.get(), ModItems.BAMBOO_SHOOT_RICE.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }
}
