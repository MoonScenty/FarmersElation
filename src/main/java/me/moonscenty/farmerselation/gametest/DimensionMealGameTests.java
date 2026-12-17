package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;

/** 차원 특산 요리: FD 조리 냄비로 끓여 그릇에 담고, 먹으면 그 차원에서 쓸 효과 1분과 빈 그릇이 남는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DimensionMealGameTests {
    private static final BlockPos HEAT = new BlockPos(2, 1, 2);
    private static final BlockPos POT = HEAT.above();

    private DimensionMealGameTests() {
    }

    /** 마그마 블록 위 조리 냄비에 재료를 한 칸에 하나씩 넣으면 끓어서 요리가 되고, 그릇에 담겨 나온다. */
    private static void cooks(GameTestHelper helper, Item meal, ItemStack... ingredients) {
        helper.setBlock(HEAT, Blocks.MAGMA_BLOCK);
        helper.setBlock(POT, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get());
        CookingPotBlockEntity pot = (CookingPotBlockEntity) helper.getBlockEntity(POT);
        ItemStackHandler inventory = pot.getInventory();
        for (int i = 0; i < ingredients.length; i++) {
            inventory.setStackInSlot(i, ingredients[i]);
        }
        inventory.setStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL));
        helper.succeedWhen(() -> {
            ItemStack out = inventory.getStackInSlot(CookingPotBlockEntity.OUTPUT_SLOT);
            helper.assertTrue(out.is(meal), "그릇에 담긴 요리: " + out);
            helper.assertTrue(inventory.getStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT).isEmpty(), "넣어 둔 그릇에 담았다");
        });
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void flamePepperStewCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.FLAME_PEPPER_STEW.get(), new ItemStack(ModItems.FLAME_PEPPER.get()), new ItemStack(ModItems.FLAME_PEPPER.get()),
                new ItemStack(Items.BAKED_POTATO), new ItemStack(Items.CRIMSON_FUNGUS));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void voidPotatoSoupCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.VOID_POTATO_SOUP.get(), new ItemStack(ModItems.VOID_POTATO.get()), new ItemStack(ModItems.VOID_POTATO.get()),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get()),
                new ItemStack(Items.POPPED_CHORUS_FRUIT));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void magmaTomatoPastaCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.MAGMA_TOMATO_PASTA.get(), new ItemStack(ModItems.RAW_NOODLES.get()),
                new ItemStack(ModItems.MAGMA_TOMATO.get()), new ItemStack(ModItems.MAGMA_TOMATO.get()),
                new ItemStack(ModItems.GARLIC.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void infernalSpicyStewCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.INFERNAL_SPICY_STEW.get(), new ItemStack(ModItems.FLAME_PEPPER.get()),
                new ItemStack(ModItems.MAGMA_TOMATO.get()), new ItemStack(ModItems.ASH_POTATO.get()),
                new ItemStack(ModItems.GOLDEN_ROOT.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void blueFlamePepperNoodlesCookInPot(GameTestHelper helper) {
        cooks(helper, ModItems.BLUE_FLAME_PEPPER_NOODLES.get(), new ItemStack(ModItems.RAW_NOODLES.get()),
                new ItemStack(ModItems.BLUE_FLAME_PEPPER.get()), new ItemStack(ModItems.WARPED_CABBAGE.get()),
                new ItemStack(ModItems.BLOOD_ONION.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void soulMushroomStewCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.SOUL_MUSHROOM_STEW.get(), new ItemStack(ModItems.GHOST_MUSHROOM.get()),
                new ItemStack(ModItems.GHOST_MUSHROOM.get()), new ItemStack(ModItems.SOUL_CARROT.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void infernalPumpkinSoupCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.INFERNAL_PUMPKIN_SOUP.get(), new ItemStack(ModItems.INFERNAL_PUMPKIN_SLICE.get()),
                new ItemStack(ModItems.INFERNAL_PUMPKIN_SLICE.get()), new ItemStack(ModItems.ASH_POTATO.get()),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get()));
    }

    private static void eats(GameTestHelper helper, Item meal, Holder<MobEffect> effect) {
        eats(helper, meal, effect, ModItems.DIMENSION_MEAL_EFFECT_TICKS);
    }

    private static void eats(GameTestHelper helper, Item meal, Holder<MobEffect> effect, int ticks) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        ItemStack left = new ItemStack(meal).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(left.is(Items.BOWL), "빈 그릇이 남는다: " + left);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 14, "배부름 12: " + player.getFoodData().getFoodLevel());
        var instance = player.getEffect(effect);
        helper.assertTrue(instance != null && instance.getDuration() == ticks, "효과 시간 " + ticks + ": " + instance);
        helper.assertTrue(new ItemStack(meal).getMaxStackSize() == 16, "FD 그릇 요리처럼 16개씩 쌓인다");
        helper.assertTrue(new ItemStack(meal).is(Tags.Items.FOODS_SOUP), "수프 태그");
    }

    /** 화염고추 스튜·마그마 토마토 파스타는 화염 저항 1분, 지옥의 매운 스튜는 3분, 공허감자 수프는 느린 낙하 1분, 청염고추 볶음면은 신속 1분, 영혼버섯 스튜는 야간 투시 1분, 지옥호박 수프는 FD 편안함 3분. */
    @GameTest(template = "empty_5x4x5")
    public static void dimensionMealsGiveEffectAndBowl(GameTestHelper helper) {
        eats(helper, ModItems.FLAME_PEPPER_STEW.get(), MobEffects.FIRE_RESISTANCE);
        eats(helper, ModItems.VOID_POTATO_SOUP.get(), MobEffects.SLOW_FALLING);
        eats(helper, ModItems.MAGMA_TOMATO_PASTA.get(), MobEffects.FIRE_RESISTANCE);
        eats(helper, ModItems.BLUE_FLAME_PEPPER_NOODLES.get(), MobEffects.MOVEMENT_SPEED);
        eats(helper, ModItems.SOUL_MUSHROOM_STEW.get(), MobEffects.NIGHT_VISION);
        eats(helper, ModItems.INFERNAL_PUMPKIN_SOUP.get(), vectorwing.farmersdelight.common.registry.ModEffects.COMFORT,
                vectorwing.farmersdelight.common.FoodValues.MEDIUM_DURATION);
        eats(helper, ModItems.INFERNAL_SPICY_STEW.get(), MobEffects.FIRE_RESISTANCE, ModItems.DIMENSION_MEAL_EFFECT_TICKS * 3);
        helper.succeed();
    }
}
