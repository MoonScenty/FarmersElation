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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

/** 차와 커피: 작물, 야생 작물 바이옴, 찌고 말리고 볶고 빻는 가공, 다섯 가지 음료. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TeaAndCoffeeGameTests {
    private TeaAndCoffeeGameTests() {
    }

    private static <T extends Recipe<SingleRecipeInput>> ItemStack process(ServerLevel level, RecipeType<T> type, Item item) {
        SingleRecipeInput input = new SingleRecipeInput(new ItemStack(item));
        return level.getRecipeManager().getRecipeFor(type, input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack brew(ServerLevel level, Item... ingredients) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < ingredients.length; i++) {
            pot.setStackInSlot(i, new ItemStack(ingredients[i]));
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 경작지에 씨앗(커피는 생두)을 심고, 다 자란 것을 부수면 찻잎과 커피 열매가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void plantsDropLeavesAndCherries(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        for (Item[] set : new Item[][] {{ModItems.TEA_SEEDS.get(), ModItems.TEA_LEAVES.get()}, {ModItems.GREEN_COFFEE_BEANS.get(), ModItems.COFFEE_CHERRIES.get()}}) {
            CropBlock crop = (CropBlock) Block.byItem(set[0]);
            helper.assertTrue(crop == ModBlocks.TEA_CROP.get() || crop == ModBlocks.COFFEE_CROP.get(), "심는 작물: " + crop);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, crop.getStateForAge(crop.getMaxAge()));
            helper.assertTrue(Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos), null).stream()
                    .anyMatch(s -> s.is(set[1])), "수확: " + set[1]);
        }
        helper.succeed();
    }

    /** 야생 차나무는 정글과 벚나무 숲, 야생 커피나무는 정글과 사바나. 평원에는 둘 다 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildPlantsHaveTheirBiomes(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        TagKey<Biome> tea = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_tea"));
        TagKey<Biome> coffee = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_coffee"));
        for (ResourceKey<Biome> key : List.of(Biomes.JUNGLE, Biomes.CHERRY_GROVE)) {
            helper.assertTrue(biomes.getHolderOrThrow(key).is(tea), "차: " + key.location());
        }
        for (ResourceKey<Biome> key : List.of(Biomes.JUNGLE, Biomes.SAVANNA)) {
            helper.assertTrue(biomes.getHolderOrThrow(key).is(coffee), "커피: " + key.location());
        }
        helper.assertFalse(biomes.getHolderOrThrow(Biomes.PLAINS).is(tea) || biomes.getHolderOrThrow(Biomes.PLAINS).is(coffee), "평원에는 없다");
        helper.succeed();
    }

    /** 찻잎은 찌면 녹차 잎, 말리면 홍차 잎. 생두는 볶고 절구에 빻는다. */
    @GameTest(template = "empty_5x4x5")
    public static void leavesAndBeansAreProcessed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(process(level, ModRecipes.STEAMING.get(), ModItems.TEA_LEAVES.get()).is(ModItems.GREEN_TEA_LEAVES.get()), "녹차 잎");
        helper.assertTrue(process(level, ModRecipes.DRYING.get(), ModItems.TEA_LEAVES.get()).is(ModItems.BLACK_TEA_LEAVES.get()), "홍차 잎");
        for (RecipeType<? extends Recipe<SingleRecipeInput>> roast : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            helper.assertTrue(process(level, roast, ModItems.GREEN_COFFEE_BEANS.get()).is(ModItems.COFFEE_BEANS.get()), "볶기: " + roast);
        }
        helper.assertTrue(process(level, ModRecipes.GRINDING.get(), ModItems.COFFEE_BEANS.get()).is(ModItems.GROUND_COFFEE.get()), "커피 가루");
        helper.succeed();
    }

    /** 냄비에 우린 다섯 가지. 모두 배불러도 마시고 빈 병이 남으며, 커피는 성급함과 신속을 주고 멀미는 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void fiveDrinksBrew(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item green = ModItems.GREEN_TEA_LEAVES.get(), black = ModItems.BLACK_TEA_LEAVES.get(), ground = ModItems.GROUND_COFFEE.get();
        List<ItemStack> made = List.of(brew(level, green, green), brew(level, black, black), brew(level, black, black, Items.MILK_BUCKET, Items.SUGAR),
                brew(level, ground, ground), brew(level, ground, ground, Items.MILK_BUCKET));
        List<Item> expected = List.of(ModItems.GREEN_TEA.get(), ModItems.BLACK_TEA.get(), ModItems.MILK_TEA.get(), ModItems.COFFEE.get(), ModItems.CAFE_LATTE.get());
        for (int i = 0; i < made.size(); i++) {
            ItemStack drink = made.get(i);
            helper.assertTrue(drink.is(expected.get(i)), expected.get(i) + " 이어야 한다: " + drink);
            helper.assertTrue(drink.getCraftingRemainingItem().is(Items.GLASS_BOTTLE) && drink.get(DataComponents.FOOD).canAlwaysEat(), "병과 마시기: " + drink);
        }
        var coffee = made.get(3).get(DataComponents.FOOD).effects();
        helper.assertTrue(coffee.stream().anyMatch(e -> e.effect().is(MobEffects.DIG_SPEED)) && coffee.stream().anyMatch(e -> e.effect().is(MobEffects.MOVEMENT_SPEED))
                && coffee.stream().noneMatch(e -> e.effect().is(MobEffects.CONFUSION)), "커피 효과");
        helper.succeed();
    }
}
