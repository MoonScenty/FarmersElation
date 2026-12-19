package me.moonscenty.farmerselation.gametest;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 농산물 상자·곡물 자루: 아홉 개로 짜고 아홉 개로 풀며, 부수면 그대로 나오고, 공용 저장 블록 태그에 든다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StorageBlockGameTests {
    private StorageBlockGameTests() {
    }

    private static Map<Block, Item> storage() {
        return Map.ofEntries(
                Map.entry(ModBlocks.GARLIC_CRATE.get(), ModItems.GARLIC.get()),
                Map.entry(ModBlocks.CHILI_PEPPER_CRATE.get(), ModItems.CHILI_PEPPER.get()),
                Map.entry(ModBlocks.CORN_CRATE.get(), ModItems.CORN.get()),
                Map.entry(ModBlocks.STRAWBERRY_CRATE.get(), ModItems.STRAWBERRY.get()),
                Map.entry(ModBlocks.ORANGE_CRATE.get(), ModItems.ORANGE.get()),
                Map.entry(ModBlocks.OLIVE_CRATE.get(), ModItems.OLIVE.get()),
                Map.entry(ModBlocks.FLAME_PEPPER_CRATE.get(), ModItems.FLAME_PEPPER.get()),
                Map.entry(ModBlocks.VOID_POTATO_CRATE.get(), ModItems.VOID_POTATO.get()),
                Map.entry(ModBlocks.BARLEY_BAG.get(), ModItems.BARLEY.get()),
                Map.entry(ModBlocks.LEMON_CRATE.get(), ModItems.LEMON.get()),
                Map.entry(ModBlocks.PEACH_CRATE.get(), ModItems.PEACH.get()),
                Map.entry(ModBlocks.PEAR_CRATE.get(), ModItems.PEAR.get()),
                Map.entry(ModBlocks.CHERRY_CRATE.get(), ModItems.CHERRY.get()),
                Map.entry(ModBlocks.LIME_CRATE.get(), ModItems.LIME.get()),
                Map.entry(ModBlocks.PLUM_CRATE.get(), ModItems.PLUM.get()),
                Map.entry(ModBlocks.PERSIMMON_CRATE.get(), ModItems.PERSIMMON.get()),
                Map.entry(ModBlocks.POMEGRANATE_CRATE.get(), ModItems.POMEGRANATE.get()),
                Map.entry(ModBlocks.MANGO_CRATE.get(), ModItems.MANGO.get()),
                Map.entry(ModBlocks.ALMOND_CRATE.get(), ModItems.ALMOND.get()),
                Map.entry(ModBlocks.WALNUT_CRATE.get(), ModItems.WALNUT.get()),
                Map.entry(ModBlocks.CHESTNUT_CRATE.get(), ModItems.CHESTNUT.get()),
                Map.entry(ModBlocks.BANANA_CRATE.get(), ModItems.BANANA.get()),
                Map.entry(ModBlocks.COCONUT_CRATE.get(), ModItems.COCONUT.get()),
                Map.entry(ModBlocks.GREEN_PLUM_CRATE.get(), ModItems.GREEN_PLUM.get()),
                Map.entry(ModBlocks.CINNAMON_CRATE.get(), ModItems.CINNAMON.get()),
                Map.entry(ModBlocks.VANILLA_BEAN_CRATE.get(), ModItems.VANILLA_BEAN.get()),
                Map.entry(ModBlocks.KIWI_CRATE.get(), ModItems.KIWI.get()),
                Map.entry(ModBlocks.BAMBOO_SHOOT_CRATE.get(), ModItems.BAMBOO_SHOOT.get()),
                Map.entry(ModBlocks.SUNFLOWER_SEEDS_BAG.get(), ModItems.SUNFLOWER_SEEDS.get()),
                Map.entry(ModBlocks.NAPA_CABBAGE_CRATE.get(), ModItems.NAPA_CABBAGE.get()),
                Map.entry(ModBlocks.RADISH_CRATE.get(), ModItems.RADISH.get()),
                Map.entry(ModBlocks.GREEN_ONION_CRATE.get(), ModItems.GREEN_ONION.get()),
                Map.entry(ModBlocks.GINGER_CRATE.get(), ModItems.GINGER.get()),
                Map.entry(ModBlocks.CUCUMBER_CRATE.get(), ModItems.CUCUMBER.get()),
                Map.entry(ModBlocks.HOPS_CRATE.get(), ModItems.HOPS.get()),
                Map.entry(ModBlocks.TEA_LEAVES_CRATE.get(), ModItems.TEA_LEAVES.get()),
                Map.entry(ModBlocks.COFFEE_CHERRIES_CRATE.get(), ModItems.COFFEE_CHERRIES.get()),
                Map.entry(ModBlocks.SWEET_POTATO_CRATE.get(), ModItems.SWEET_POTATO.get()),
                Map.entry(ModBlocks.EGGPLANT_CRATE.get(), ModItems.EGGPLANT.get()),
                Map.entry(ModBlocks.PEANUT_CRATE.get(), ModItems.PEANUT.get()),
                Map.entry(ModBlocks.SESAME_BAG.get(), ModItems.SESAME.get()),
                Map.entry(ModBlocks.BLUEBERRY_CRATE.get(), ModItems.BLUEBERRY.get()),
                Map.entry(ModBlocks.PEPPERCORN_BAG.get(), ModItems.PEPPERCORN.get()),
                Map.entry(ModBlocks.MUSTARD_SEED_BAG.get(), ModItems.MUSTARD_SEED.get()),
                Map.entry(ModBlocks.BASIL_CRATE.get(), ModItems.BASIL.get()),
                Map.entry(ModBlocks.MINT_CRATE.get(), ModItems.MINT.get()),
                Map.entry(ModBlocks.CILANTRO_CRATE.get(), ModItems.CILANTRO.get()),
                Map.entry(ModBlocks.SPINACH_CRATE.get(), ModItems.SPINACH.get()),
                Map.entry(ModBlocks.ZUCCHINI_CRATE.get(), ModItems.ZUCCHINI.get()),
                Map.entry(ModBlocks.RED_BEAN_BAG.get(), ModItems.RED_BEAN.get()),
                Map.entry(ModBlocks.PEAS_CRATE.get(), ModItems.PEAS.get()),
                Map.entry(ModBlocks.LETTUCE_CRATE.get(), ModItems.LETTUCE.get()),
                Map.entry(ModBlocks.BELL_PEPPER_CRATE.get(), ModItems.BELL_PEPPER.get()),
                Map.entry(ModBlocks.BROCCOLI_CRATE.get(), ModItems.BROCCOLI.get()),
                Map.entry(ModBlocks.OATS_BAG.get(), ModItems.OATS.get()),
                Map.entry(ModBlocks.PINEAPPLE_CRATE.get(), ModItems.PINEAPPLE.get()),
                Map.entry(ModBlocks.RASPBERRY_CRATE.get(), ModItems.RASPBERRY.get()),
                Map.entry(ModBlocks.TURNIP_CRATE.get(), ModItems.TURNIP.get()),
                Map.entry(ModBlocks.CAULIFLOWER_CRATE.get(), ModItems.CAULIFLOWER.get()),
                Map.entry(ModBlocks.ASPARAGUS_CRATE.get(), ModItems.ASPARAGUS.get()),
                Map.entry(ModBlocks.CELERY_CRATE.get(), ModItems.CELERY.get()),
                Map.entry(ModBlocks.RYE_BAG.get(), ModItems.RYE.get()),
                Map.entry(ModBlocks.BLACKBERRY_CRATE.get(), ModItems.BLACKBERRY.get()),
                Map.entry(ModBlocks.ROSEMARY_CRATE.get(), ModItems.ROSEMARY.get()),
                Map.entry(ModBlocks.THYME_CRATE.get(), ModItems.THYME.get()),
                Map.entry(ModBlocks.PARSLEY_CRATE.get(), ModItems.PARSLEY.get()),
                Map.entry(ModBlocks.OREGANO_CRATE.get(), ModItems.OREGANO.get()),
                Map.entry(ModBlocks.SAFFRON_CRATE.get(), ModItems.SAFFRON.get()),
                Map.entry(ModBlocks.LAVENDER_CRATE.get(), ModItems.LAVENDER.get()),
                Map.entry(ModBlocks.LOTUS_ROOT_CRATE.get(), ModItems.LOTUS_ROOT.get()),
                Map.entry(ModBlocks.CRANBERRY_CRATE.get(), ModItems.CRANBERRY.get()),
                Map.entry(ModBlocks.DATE_CRATE.get(), ModItems.DATE.get()),
                Map.entry(ModBlocks.DRAGON_FRUIT_CRATE.get(), ModItems.DRAGON_FRUIT.get()),
                Map.entry(ModBlocks.FIG_CRATE.get(), ModItems.FIG.get()),
                Map.entry(ModBlocks.ALOE_CRATE.get(), ModItems.ALOE.get()));
    }

    private static ItemStack craft(ServerLevel level, CraftingInput grid) {
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 농산물 아홉 개 → 상자 하나, 상자 하나 → 농산물 아홉 개. */
    @GameTest(template = "empty_5x4x5")
    public static void storageBlocksPackAndUnpackNine(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        storage().forEach((block, produce) -> {
            ItemStack packed = craft(level, CraftingInput.of(3, 3, Collections.nCopies(9, new ItemStack(produce))));
            helper.assertTrue(packed.is(block.asItem()) && packed.getCount() == 1, "아홉 개로 짠다: " + block + " -> " + packed);
            ItemStack unpacked = craft(level, CraftingInput.of(1, 1, List.of(new ItemStack(block))));
            helper.assertTrue(unpacked.is(produce) && unpacked.getCount() == 9, "아홉 개로 푼다: " + block + " -> " + unpacked);
        });
        helper.succeed();
    }

    /** 부수면 그대로 나온다. 상자는 도끼로 빨리 부순다. 공용 저장 블록 태그(c:storage_blocks/&lt;농산물&gt;)에 든다. */
    @GameTest(template = "empty_5x4x5")
    public static void storageBlocksDropSelfAndAreTagged(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(2, 1, 2);
        storage().forEach((block, produce) -> {
            BlockState state = block.defaultBlockState();
            helper.setBlock(pos, state);
            List<ItemStack> drops = Block.getDrops(state, level, helper.absolutePos(pos), null);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(block.asItem()), "그대로 나온다: " + block + " " + drops);
            String name = level.registryAccess().registryOrThrow(Registries.ITEM).getKey(produce).getPath();
            TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + name));
            helper.assertTrue(new ItemStack(block).is(tag) && new ItemStack(block).is(Tags.Items.STORAGE_BLOCKS),
                    "저장 블록 태그: " + block);
            helper.assertTrue(state.is(Tags.Blocks.STORAGE_BLOCKS), "저장 블록 태그(블록): " + block);
        });
        helper.assertTrue(ModBlocks.GARLIC_CRATE.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_AXE), "상자는 도끼로");
        helper.assertTrue(new ItemStack(Items.IRON_AXE).getDestroySpeed(ModBlocks.CORN_CRATE.get().defaultBlockState()) > 1.0F,
                "도끼가 빠르다");
        helper.succeed();
    }
}
