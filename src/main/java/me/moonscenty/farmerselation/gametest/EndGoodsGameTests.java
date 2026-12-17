package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.recipe.JarFermentingRecipe;
import me.moonscenty.farmerselation.recipe.PressingRecipe;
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

/**
 * 엔드 가공품 (설계 문서 7.4): 별빛 밀가루, 공허 설탕, 코러스 시럽, 공허 식초, 별빛 식용유, 엔더 향신료, 수정 소금,
 * 공허 효모, 달빛 잼, 드래곤 과즙, 별빛 크림.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndGoodsGameTests {
    private EndGoodsGameTests() {
    }

    private static void assertRecipe(GameTestHelper helper, String id, Item result) {
        var holder = helper.getLevel().getRecipeManager().byKey(FarmersElation.id(id));
        helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
        ItemStack out = holder.get().value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(out.is(result), id + " 결과: " + out);
    }

    private static ItemStack craft(ServerLevel level, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(2, 2, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 맷돌·절구·반죽대·보존용 항아리·발효 항아리·압착기 레시피가 있고, 병·항아리 가공품은 유리병이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void endGoodsRecipes(GameTestHelper helper) {
        for (var entry : Map.of("milling/starlight_flour", ModItems.STARLIGHT_FLOUR.get(),
                "milling/crystal_salt", ModItems.CRYSTAL_SALT.get(),
                "grinding/void_sugar", ModItems.VOID_SUGAR.get(),
                "kneading/starlight_flour_dough", vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(),
                "preserving/chorus_syrup", ModItems.CHORUS_SYRUP.get(),
                "preserving/moonlight_jam", ModItems.MOONLIGHT_JAM.get(),
                "jar_fermenting/void_vinegar", ModItems.VOID_VINEGAR.get(),
                "pressing/starlight_cooking_oil", ModItems.STARLIGHT_COOKING_OIL.get(),
                "pressing/dragon_juice", ModItems.DRAGON_JUICE.get()).entrySet()) {
            assertRecipe(helper, entry.getKey(), entry.getValue());
        }
        for (Item bottled : List.of(ModItems.CHORUS_SYRUP.get(), ModItems.MOONLIGHT_JAM.get(), ModItems.VOID_VINEGAR.get(),
                ModItems.STARLIGHT_COOKING_OIL.get(), ModItems.DRAGON_JUICE.get())) {
            helper.assertTrue(new ItemStack(bottled).getCraftingRemainingItem().is(Items.GLASS_BOTTLE), bottled + "은 유리병이 남는다");
        }
        // 별빛 식용유는 별빛멜론씨와 별빛밀 씨앗 어느 쪽으로도 짠다.
        PressingRecipe oil = (PressingRecipe) helper.getLevel().getRecipeManager()
                .byKey(FarmersElation.id("pressing/starlight_cooking_oil")).orElseThrow().value();
        helper.assertTrue(oil.ingredient().test(new ItemStack(ModItems.STARLIGHT_MELON_SEEDS.get(), 4))
                && oil.ingredient().test(new ItemStack(ModItems.STARLIGHT_WHEAT_SEEDS.get(), 4)), "별빛 씨앗 둘 다");
        helper.succeed();
    }

    /** 공허 식초는 공허포도 주스만 삭힌다. 별빛포도 주스는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void voidVinegarNeedsVoidGrapeJuice(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(FarmersElation.id("jar_fermenting/void_vinegar")).orElseThrow();
        JarFermentingRecipe vinegar = (JarFermentingRecipe) recipe.value();
        helper.assertTrue(vinegar.ingredient().test(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.VOID_GRAPE.get())),
                "공허포도 주스는 식초가 된다");
        helper.assertFalse(vinegar.ingredient().test(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.STARLIGHT_GRAPE.get())),
                "별빛포도 주스는 식초가 안 된다");
        helper.succeed();
    }

    /** 공허 효모는 와인 발효를 시작하고, 별빛 식용유는 튀김 기름, 코러스 시럽·달빛 잼은 잼이다. 제작 레시피 셋. */
    @GameTest(template = "empty_5x4x5")
    public static void endGoodsWorkAndCraft(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(FarmersElation.id("fermenting/young_wine")).orElseThrow();
        helper.assertTrue(((FermentingRecipe) recipe.value()).starter().test(new ItemStack(ModItems.VOID_YEAST.get())), "공허 효모");
        helper.assertTrue(DeepFryerBlockEntity.isCookingOil(new ItemStack(ModItems.STARLIGHT_COOKING_OIL.get())), "별빛 식용유");
        for (Item jam : List.of(ModItems.CHORUS_SYRUP.get(), ModItems.MOONLIGHT_JAM.get())) {
            helper.assertTrue(new ItemStack(jam).is(net.minecraft.tags.ItemTags.create(FarmersElation.id("jams"))), jam + "은 잼 태그");
        }

        ServerLevel level = helper.getLevel();
        ItemStack yeast = craft(level, List.of(new ItemStack(ModItems.VOID_MUSHROOM.get()), new ItemStack(ModItems.VOID_SUGAR.get()),
                new ItemStack(ModItems.STARLIGHT_WHEAT.get()), ItemStack.EMPTY));
        helper.assertTrue(yeast.is(ModItems.VOID_YEAST.get()) && yeast.getCount() == 2, "공허 효모 2: " + yeast);
        ItemStack spice = craft(level, List.of(new ItemStack(ModItems.ENDER_PEPPER.get()), new ItemStack(ModItems.STARFLOWER_HERB.get()),
                ItemStack.EMPTY, ItemStack.EMPTY));
        helper.assertTrue(spice.is(ModItems.ENDER_SPICE.get()) && spice.getCount() == 2, "엔더 향신료 2: " + spice);
        ItemStack cream = craft(level, List.of(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get()),
                new ItemStack(ModItems.STARLIGHT_STRAWBERRY.get()), new ItemStack(ModItems.VOID_SUGAR.get()), ItemStack.EMPTY));
        helper.assertTrue(cream.is(ModItems.STARLIGHT_CREAM.get()), "별빛 크림: " + cream);
        helper.succeed();
    }

    /** 드래곤 과즙은 배불러도 마시고 재생과 흡수가 붙는다. */
    @GameTest(template = "empty_5x4x5")
    public static void dragonJuiceGivesRegenerationAndAbsorption(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(20);
        ItemStack left = new ItemStack(ModItems.DRAGON_JUICE.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION) && player.hasEffect(MobEffects.ABSORPTION), "재생·흡수");
        helper.assertTrue(left.is(Items.GLASS_BOTTLE), "유리병이 남는다: " + left);
        helper.succeed();
    }
}
