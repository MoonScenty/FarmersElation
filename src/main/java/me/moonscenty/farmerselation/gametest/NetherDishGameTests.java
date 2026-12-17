package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 남은 네더 요리 (설계 문서 6.5): 화염고추 튀김, 진홍사과 파이, 진홍빛·영혼 와인의 품종 효과. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherDishGameTests {
    private NetherDishGameTests() {
    }

    private static void assertRecipe(GameTestHelper helper, String id, Item result) {
        var holder = helper.getLevel().getRecipeManager().byKey(FarmersElation.id(id));
        helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
        ItemStack out = holder.get().value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(out.is(result), id + " 결과: " + out);
    }

    private static Player eat(GameTestHelper helper, ItemStack food) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        food.finishUsingItem(helper.getLevel(), player);
        return player;
    }

    /** 화염고추 + 재밀가루 -> 튀김옷 입힌 화염고추, 튀김솥에서 화염고추 튀김. 먹으면 신속 1분. */
    @GameTest(template = "empty_5x4x5")
    public static void flamePepperFrittersGiveSpeed(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = CraftingInput.of(2, 1, List.of(new ItemStack(ModItems.FLAME_PEPPER.get()), new ItemStack(ModItems.ASH_FLOUR.get())));
        ItemStack battered = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(battered.is(ModItems.BATTERED_FLAME_PEPPER.get()), "튀김옷 입힌 화염고추: " + battered);
        assertRecipe(helper, "frying/flame_pepper_fritters", ModItems.FLAME_PEPPER_FRITTERS.get());
        Player player = eat(helper, new ItemStack(ModItems.FLAME_PEPPER_FRITTERS.get()));
        var speed = player.getEffect(MobEffects.MOVEMENT_SPEED);
        helper.assertTrue(speed != null && speed.getDuration() == ModItems.DIMENSION_MEAL_EFFECT_TICKS, "신속 1분: " + speed);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 8, "배부름 6: " + player.getFoodData().getFoodLevel());
        helper.succeed();
    }

    /** 진홍사과 파이: 체리 파이 틀로 굽고, 칼로 넷, 조각 넷으로 다시 한 판. 조각은 영양 공급 30초. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonApplePie(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack wheat = new ItemStack(Items.WHEAT);
        ItemStack apple = new ItemStack(ModItems.CRIMSON_APPLE.get());
        ItemStack sugar = new ItemStack(Items.SUGAR);
        ItemStack crust = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get());
        CraftingInput grid = CraftingInput.of(3, 3, List.of(wheat, wheat, wheat, apple, apple, apple, sugar, crust, sugar));
        ItemStack pie = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(pie.is(ModItems.CRIMSON_APPLE_PIE.get()), "진홍사과 파이: " + pie);
        assertRecipe(helper, "cutting/crimson_apple_pie", ModItems.CRIMSON_APPLE_PIE_SLICE.get());
        assertRecipe(helper, "crimson_apple_pie_from_slices", ModItems.CRIMSON_APPLE_PIE.get());
        Player player = eat(helper, new ItemStack(ModItems.CRIMSON_APPLE_PIE_SLICE.get()));
        var nourished = player.getEffect(vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT);
        helper.assertTrue(nourished != null && nourished.getDuration() == 600, "영양 공급 30초: " + nourished);
        helper.succeed();
    }

    /** 진홍포도 와인은 화염 저항, 영혼포도 와인은 야간 투시를 잔마다 1분 더 준다. 다른 품종은 안 준다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherWinesGiveVarietyEffects(GameTestHelper helper) {
        Player crimson = eat(helper, GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.CRIMSON_GRAPE.get()));
        var fire = crimson.getEffect(MobEffects.FIRE_RESISTANCE);
        helper.assertTrue(fire != null && fire.getDuration() == 1200, "진홍빛 와인은 화염 저항 1분: " + fire);
        Player soul = eat(helper, GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.SOUL_GRAPE.get()));
        var night = soul.getEffect(MobEffects.NIGHT_VISION);
        helper.assertTrue(night != null && night.getDuration() == 1200, "영혼 와인은 야간 투시 1분: " + night);
        Player red = eat(helper, GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.RED_GRAPE.get()));
        helper.assertTrue(red.getEffect(MobEffects.FIRE_RESISTANCE) == null && red.getEffect(MobEffects.NIGHT_VISION) == null,
                "적포도 와인은 품종 효과가 없다");
        // 병입 와인은 두 잔 분량이라 두 배.
        ItemStack bottled = GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), ModItems.SOUL_GRAPE.get());
        Player twice = eat(helper, bottled);
        helper.assertTrue(twice.getEffect(MobEffects.NIGHT_VISION).getDuration() == 2400, "병입 영혼 와인은 2분");
        helper.assertTrue(ModDataComponents.GRAPE.get() != null, "품종 기록");
        helper.succeed();
    }
}
