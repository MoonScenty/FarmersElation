package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.guide.GuideBook;
import me.moonscenty.farmerselation.guide.GuideCategory;
import me.moonscenty.farmerselation.guide.GuideEntry;
import me.moonscenty.farmerselation.guide.GuideRecipe;
import me.moonscenty.farmerselation.guide.GuideSources;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 요리책의 항목과 글, 얻는 곳, 제작법. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GuideGameTests {
    private GuideGameTests() {
    }

    /** 이 모드의 아이템은 모두 한 항목에 실리고, 작물·나무·포도는 수확물과 씨앗, 야생 작물, 상자가 한 항목이다. */
    @GameTest(template = "empty_5x4x5")
    public static void coversEveryItem(GameTestHelper helper) {
        for (var holder : ModItems.ITEMS.getEntries()) {
            GuideEntry entry = GuideBook.find(holder.get());
            helper.assertTrue(entry != null && entry.items().contains(holder.get()), holder.getId() + " 빠짐");
        }
        for (GuideCategory category : GuideCategory.values())
            helper.assertFalse(GuideBook.getEntries(category).isEmpty(), category + " 비었음");
        helper.assertTrue(GuideBook.find(Items.STONE) == null, "바닐라 아이템이 실림");
        assertEntry(helper, ModItems.GARLIC_CLOVE.get(), "garlic", GuideCategory.CROPS, ModItems.GARLIC.get(),
                ModItems.WILD_GARLIC.get(), ModItems.GARLIC_CRATE.get());
        assertEntry(helper, ModItems.ORANGE_SAPLING.get(), "orange", GuideCategory.TREES, ModItems.ORANGE.get(),
                ModItems.ORANGE_LEAVES.get());
        assertEntry(helper, ModItems.RED_GRAPE_BUSH.get(), "red_grape", GuideCategory.GRAPES, ModItems.RED_GRAPE.get());
        assertEntry(helper, ModItems.FLAME_PEPPER_SEEDS.get(), "flame_pepper", GuideCategory.NETHER, ModItems.FLAME_PEPPER.get());
        assertEntry(helper, ModItems.VOID_APPLE_SAPLING.get(), "void_apple", GuideCategory.END, ModItems.VOID_APPLE.get());
        assertEntry(helper, ModItems.TEA_SEEDS.get(), "tea_leaves", GuideCategory.CROPS, ModItems.TEA_LEAVES.get());
        assertEntry(helper, ModItems.STRIPPED_CINNAMON_LOG.get(), "cinnamon", GuideCategory.TREES, ModItems.CINNAMON.get());
        assertEntry(helper, ModItems.NETHERITE_SICKLE.get(), "sickles", GuideCategory.TOOLS, ModItems.IRON_SICKLE.get());
        helper.assertTrue(GuideBook.find(ModItems.BAKING_OVEN.get()).category() == GuideCategory.STATIONS, "화덕은 조리 장비");
        helper.assertTrue(GuideBook.find(ModItems.KIMCHI.get()).category() == GuideCategory.DISHES, "김치는 요리");
        helper.assertTrue(GuideBook.find(ModItems.GREEN_TEA.get()).category() == GuideCategory.DRINKS, "녹차는 음료");
        helper.assertTrue(GuideBook.find(ModItems.BUTTER.get()).category() == GuideCategory.INGREDIENTS, "버터는 재료");
        helper.succeed();
    }

    private static void assertEntry(GameTestHelper helper, Item item, String id, GuideCategory category, Item... with) {
        GuideEntry entry = GuideBook.find(item);
        helper.assertTrue(entry != null && entry.id().equals(id) && entry.category() == category,
                BuiltInRegistries.ITEM.getKey(item) + " 항목: " + (entry == null ? null : entry.id() + " " + entry.category()));
        for (Item each : with)
            helper.assertTrue(entry.items().contains(each), id + "에 " + BuiltInRegistries.ITEM.getKey(each) + " 없음");
    }

    @GameTest(template = "empty_5x4x5")
    public static void namesAreTranslated(GameTestHelper helper) {
        for (GuideCategory category : GuideCategory.values())
            assertTranslated(helper, category.getName());
        for (GuideEntry entry : GuideBook.getEntries()) {
            assertTranslated(helper, entry.getName());
            for (int i = 0; i < entry.paragraphs(); i++)
                assertTranslated(helper, entry.getParagraph(i, "B"));
            if (!entry.isChapter())
                for (Item item : entry.items())
                    GuideSources.find(entry, item, helper.getLevel().registryAccess())
                            .forEach(line -> assertTranslated(helper, line));
        }
        helper.succeed();
    }

    /** 글 속의 번역 키까지 모두 있는지. */
    private static void assertTranslated(GameTestHelper helper, Component text) {
        if (text.getContents() instanceof TranslatableContents translatable) {
            helper.assertTrue(Language.getInstance().has(translatable.getKey()), "번역 없음: " + translatable.getKey());
            for (Object arg : translatable.getArgs())
                if (arg instanceof Component inner)
                    assertTranslated(helper, inner);
        }
        text.getSiblings().forEach(part -> assertTranslated(helper, part));
    }

    /** 아이템마다 얻는 길이 하나는 적힌다: 만드는 법, 야생·거래·상자·몹, 아니면 설명. 쓰지 않는 설명은 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyItemHasASource(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        Set<String> used = new HashSet<>();
        for (var holder : ModItems.ITEMS.getEntries()) {
            Item item = holder.get();
            GuideEntry entry = GuideBook.find(item);
            Component description = GuideBook.getDescription(item);
            if (description != null)
                used.add(((TranslatableContents) description.getContents()).getKey());
            if (description == null && GuideSources.find(entry, item, helper.getLevel().registryAccess()).isEmpty()
                    && GuideRecipe.find(helper.getLevel().getRecipeManager(), helper.getLevel().registryAccess(), item).isEmpty())
                missing.add(holder.getId().getPath());
        }
        helper.assertTrue(missing.isEmpty(), "얻는 곳 없음: " + missing);
        for (GuideEntry entry : GuideBook.getEntries())
            if (entry.category() == GuideCategory.STATIONS || entry.category() == GuideCategory.TOOLS)
                helper.assertTrue(GuideBook.getDescription(entry.getIcon()) != null, entry.id() + " 설명 없음");
        for (String key : Language.getInstance().getLanguageData().keySet())
            helper.assertTrue(!key.startsWith(FarmersElation.MOD_ID + ".guide.item.") || used.contains(key), key + " 안 씀");
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void findsWhereThingsComeFrom(GameTestHelper helper) {
        assertSource(helper, ModItems.GARLIC.get(), "biome.minecraft.forest");
        assertSource(helper, ModItems.TEA_LEAVES.get(), "biome.minecraft.jungle");
        assertSource(helper, ModItems.VANILLA_BEAN.get(), "biome.minecraft.jungle");
        assertSource(helper, ModItems.ORANGE.get(), "biome.minecraft.savanna");
        assertSource(helper, ModItems.FLAME_PEPPER.get(), "biome.minecraft.nether_wastes");
        assertSource(helper, ModItems.NAPA_CABBAGE_SEEDS.get(), "entity.minecraft.villager.farmer");
        assertSource(helper, ModItems.DATE_PIT.get(), FarmersElation.MOD_ID + ".guide.source.trade.desert");
        assertSource(helper, ModItems.APPLE_SAPLING.get(), "entity.minecraft.wandering_trader");
        assertSource(helper, ModItems.RED_GRAPE.get(), FarmersElation.MOD_ID + ".guide.source.structure.vineyard");
        assertSource(helper, ModItems.RED_GRAPE.get(), FarmersElation.MOD_ID + ".guide.source.trade.cutting");
        assertSource(helper, ModItems.RAW_STRIDER.get(), "entity.minecraft.strider");
        assertSource(helper, ModItems.HOGLIN_RIBS.get(), "entity.minecraft.hoglin");
        // 데이터 생성이 만든 상자 목록이 실제 전리품 표와 같은 구조물을 가리킨다.
        helper.assertTrue(GuideSources.getChests().size() == 11, "구조물 상자 " + GuideSources.getChests().size());
        GuideSources.getChests().forEach((structure, loot) -> {
            LootTable table = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(
                    Registries.LOOT_TABLE, FarmersElation.id("chests/" + structure)));
            helper.assertTrue(table != LootTable.EMPTY && !loot.isEmpty(), structure + " 상자 없음");
        });
        helper.assertTrue(GuideSources.getMobs().containsKey(EntityType.STRIDER), "스트라이더 없음");
        helper.succeed();
    }

    private static void assertSource(GameTestHelper helper, Item item, String key) {
        List<Component> lines = GuideSources.find(GuideBook.find(item), item, helper.getLevel().registryAccess());
        helper.assertTrue(lines.stream().anyMatch(line -> contains(line, key)),
                BuiltInRegistries.ITEM.getKey(item) + "에 " + key + " 없음: " + lines.stream().map(Component::getString).toList());
    }

    private static boolean contains(Component text, String key) {
        if (text.getContents() instanceof TranslatableContents translatable) {
            if (translatable.getKey().equals(key))
                return true;
            for (Object arg : translatable.getArgs())
                if (arg instanceof Component inner && contains(inner, key))
                    return true;
        }
        return text.getSiblings().stream().anyMatch(part -> contains(part, key));
    }

    @GameTest(template = "empty_5x4x5")
    public static void findsRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        for (var holder : ModItems.ITEMS.getEntries()) {
            GuideRecipe.find(level.getRecipeManager(), level.registryAccess(), holder.get());
            GuideRecipe.findUses(level.getRecipeManager(), level.registryAccess(), holder.get());
        }
        List<GuideRecipe> kimchi = GuideRecipe.find(level.getRecipeManager(), level.registryAccess(), ModItems.KIMCHI.get());
        helper.assertTrue(kimchi.stream().anyMatch(recipe -> recipe.station().is(ModItems.FERMENTATION_JAR.get())), "김치는 발효 항아리");
        List<GuideRecipe> book = GuideRecipe.find(level.getRecipeManager(), level.registryAccess(), ModItems.COOKBOOK.get());
        helper.assertTrue(book.size() == 1 && book.getFirst().station().is(Items.CRAFTING_TABLE)
                && book.getFirst().inputs().size() == 2, "요리책은 책과 씨앗");
        List<GuideRecipe> flour = GuideRecipe.find(level.getRecipeManager(), level.registryAccess(), ModItems.WHEAT_FLOUR.get());
        helper.assertTrue(flour.stream().anyMatch(recipe -> recipe.station().is(ModItems.MILLSTONE.get())), "밀가루는 맷돌");
        // 크기가 있는 재료는 그 수만큼 쌓아 그린다.
        helper.assertTrue(GuideRecipe.find(level.getRecipeManager(), level.registryAccess(), ModItems.GRAPE_JUICE.get()).stream()
                .anyMatch(recipe -> recipe.inputs().getFirst().stream().anyMatch(stack -> stack.getCount() == 2)), "포도 주스는 포도 둘");
        List<Item> garlic = GuideRecipe.findUses(level.getRecipeManager(), level.registryAccess(), ModItems.GARLIC.get());
        helper.assertTrue(garlic.size() > 3 && !garlic.contains(ModItems.GARLIC_CLOVE.get()), "마늘의 쓰임: " + garlic);
        helper.succeed();
    }

    /** 책을 대고 쓰면 장비는 그 장비, 심은 작물은 그 씨앗의 쪽을 편다. */
    @GameTest(template = "empty_5x4x5")
    public static void opensPagesOfPlacedBlocks(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos.below(), Blocks.FARMLAND);
        helper.setBlock(pos, ModBlocks.GARLIC_CROP.get());
        var state = helper.getBlockState(pos);
        Item clicked = state.getBlock().getCloneItemStack(helper.getLevel(), helper.absolutePos(pos), state).getItem();
        helper.assertTrue(GuideBook.find(clicked) == GuideBook.find(ModItems.GARLIC.get()), "마늘 작물: " + clicked);
        helper.setBlock(pos.above(), ModBlocks.BAKING_OVEN.get());
        var oven = helper.getBlockState(pos.above());
        helper.assertTrue(GuideBook.find(oven.getBlock().getCloneItemStack(helper.getLevel(), helper.absolutePos(pos.above()), oven)
                .getItem()) == GuideBook.find(ModItems.BAKING_OVEN.get()), "화덕");
        helper.succeed();
    }
}
