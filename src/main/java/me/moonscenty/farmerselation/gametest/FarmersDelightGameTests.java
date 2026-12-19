package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import vectorwing.farmersdelight.common.item.DrinkableItem;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

/** FD 연동: 야생 작물과 멜론의 도마 손질, FD 음식 분류 태그. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FarmersDelightGameTests {
    private FarmersDelightGameTests() {
    }

    private static List<Item> modItems() {
        return ModItems.ITEMS.getEntries().stream().<Item>map(e -> e.get()).toList();
    }

    /** FD 쇠칼로 썰어 나온 것. 레시피가 없으면 빈 목록. */
    private static List<ItemStack> cut(GameTestHelper helper, Item item) {
        ItemStack knife = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", "iron_knife")));
        return helper.getLevel().getRecipeManager()
                .getRecipeFor(ModRecipeTypes.CUTTING.get(), new CuttingBoardRecipeInput(new ItemStack(item), knife), helper.getLevel())
                .map(r -> r.value().rollResults(helper.getLevel().random, 0, new RecipeWrapper(new ItemStackHandler(1)))).orElse(List.of());
    }

    /** 모드의 야생 작물과 포도 덤불은 모두 도마에서 썰려, 심을 것(또는 포도)과 염료가 늘 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyWildCropIsCutOnBoard(GameTestHelper helper) {
        List<Item> wilds = modItems().stream().filter(i -> new ItemStack(i).is(ModTags.Items.WILD_CROPS)).toList();
        helper.assertTrue(wilds.size() == 97, "야생 작물 97가지: " + wilds.size());
        for (Item wild : wilds) {
            List<ItemStack> results = cut(helper, wild);
            helper.assertTrue(results.stream().anyMatch(s -> s.getItem() instanceof DyeItem), wild + " 염료: " + results);
            helper.assertTrue(results.stream().anyMatch(s -> !(s.getItem() instanceof DyeItem)), wild + " 심을 것: " + results);
        }
        Map<Item, Item> samples = Map.of(
                ModItems.WILD_GARLIC.get(), ModItems.GARLIC_CLOVE.get(),
                ModItems.WILD_FLAME_PEPPER.get(), ModItems.FLAME_PEPPER_SEEDS.get(),
                ModItems.WILD_VOID_POTATO.get(), ModItems.VOID_POTATO.get(),
                ModItems.RED_GRAPE_BUSH.get(), ModItems.RED_GRAPE.get());
        samples.forEach((wild, seed) -> helper.assertTrue(cut(helper, wild).stream().anyMatch(s -> s.is(seed)), wild + " -> " + seed));
        helper.succeed();
    }

    /** 용암멜론과 별빛멜론, 머스크멜론은 바닐라 수박처럼 조각 아홉으로 썰린다. */
    @GameTest(template = "empty_5x4x5")
    public static void dimensionMelonsAreCutIntoNineSlices(GameTestHelper helper) {
        Map.of(ModItems.LAVA_MELON.get(), ModItems.LAVA_MELON_SLICE.get(),
                ModItems.STARLIGHT_MELON.get(), ModItems.STARLIGHT_MELON_SLICE.get(),
                ModItems.MUSKMELON.get(), ModItems.MUSKMELON_SLICE.get()).forEach((melon, slice) -> {
            List<ItemStack> results = cut(helper, melon);
            helper.assertTrue(results.size() == 1 && results.get(0).is(slice) && results.get(0).getCount() == 9, melon + ": " + results);
        });
        helper.succeed();
    }

    /** 그릇 요리는 모두 식사나 단것에, 마실 것은 모두 음료에 든다. 새 요리를 넣고 태그를 빠뜨리면 여기서 걸린다. */
    @GameTest(template = "empty_5x4x5")
    public static void dishesHaveFarmersDelightFoodTags(GameTestHelper helper) {
        for (Item item : modItems()) {
            ItemStack stack = new ItemStack(item);
            if (item instanceof DrinkableItem) {
                helper.assertTrue(stack.is(ModTags.Items.DRINKS), "음료 태그가 없다: " + item);
            } else if (item instanceof ConsumableItem && stack.getCraftingRemainingItem().is(Items.BOWL)) {
                helper.assertTrue(stack.is(ModTags.Items.MEALS) ^ stack.is(ModTags.Items.SWEETS), "식사와 단것 중 하나여야 한다: " + item);
            }
        }
        helper.assertTrue(new ItemStack(ModItems.CHEESE_PIZZA_SLICE.get()).is(ModTags.Items.SNACKS), "피자 조각은 간식");
        for (BlockItem pie : List.of(ModItems.CHERRY_PIE.get(), ModItems.SOUL_BERRY_PIE.get(), ModItems.CRIMSON_APPLE_PIE.get(),
                ModItems.STARLIGHT_BERRY_PIE.get())) {
            helper.assertTrue(new ItemStack(pie).is(ModTags.Items.PIES) && pie.getBlock().defaultBlockState().is(ModTags.Blocks.PIES), "파이: " + pie);
        }
        for (BlockItem feast : List.of(ModItems.WINE_BRAISED_BEEF_BLOCK.get(), ModItems.CHEESE_PLATTER_BLOCK.get(),
                ModItems.SEAFOOD_PLATTER_BLOCK.get(), ModItems.ROAST_PIG_BLOCK.get())) {
            helper.assertTrue(new ItemStack(feast).is(ModTags.Items.FEASTS) && feast.getBlock().defaultBlockState().is(ModTags.Blocks.FEASTS),
                    "연회 요리: " + feast);
        }
        helper.succeed();
    }
}
