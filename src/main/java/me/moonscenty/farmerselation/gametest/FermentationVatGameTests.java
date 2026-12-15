package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FermentationVatBlock;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FermentationVatGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private FermentationVatGameTests() {
    }

    private static ItemStack juice(Item grape, int count) {
        return GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), grape).copyWithCount(count);
    }

    /** 발효를 기다리지 않도록 진행도를 끝 직전으로 옮긴다 (저장값을 고쳐 다시 읽는다). */
    private static void nearlyDone(GameTestHelper helper, FermentationVatBlockEntity vat) {
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag = vat.saveWithoutMetadata(registries);
        tag.putInt("progress", FermentingRecipe.DEFAULT_PROCESSING_TIME - 5);
        vat.loadWithComponents(tag, registries);
    }

    /** 적포도 주스 두 병과 효모 하나를 넣으면 미숙성 레드 와인 두 병이 되고, 빈 병으로 떠낸다. 품종이 이어진다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void juiceAndYeastFermentIntoYoungWine(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, juice(ModItems.RED_GRAPE.get(), 2));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(vat.getLiquid().getCount() == 2, "주스 두 병이 들어가야 한다: " + vat.getLiquid());
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 2, "빈 병 둘을 돌려받아야 한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.YEAST.get(), 3));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(vat.getStarter().is(ModItems.YEAST.get()), "효모가 들어가야 한다");
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "효모는 한 통에 하나만 들어간다");

        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    helper.assertBlockProperty(POS, FermentationVatBlock.FERMENTING, true);
                    helper.assertTrue(vat.getProgress() > 0, "발효가 진행돼야 한다");
                    nearlyDone(helper, vat);
                })
                .thenWaitUntil(() -> helper.assertTrue(vat.getLiquid().is(ModItems.YOUNG_WINE.get()), "와인이 돼야 한다"))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(vat.getLiquid().getCount() == 2, "병 수만큼 와인이 돼야 한다");
                    helper.assertTrue(vat.getLiquid().get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(),
                            "품종이 이어져야 한다");
                    helper.assertTrue(vat.getStarter().isEmpty(), "효모를 써야 한다");
                    helper.assertBlockProperty(POS, FermentationVatBlock.FERMENTING, false);
                    helper.assertTrue(vat.getResultPreview().isEmpty(), "와인은 더 발효하지 않는다");

                    player.getInventory().clearContent();
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
                    helper.useBlock(POS, player);
                    ItemStack wine = player.getMainHandItem();
                    helper.assertTrue(wine.is(ModItems.YOUNG_WINE.get())
                            && wine.get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(), "빈 병으로 떠내야 한다: " + wine);
                    helper.assertTrue(wine.getHoverName().getString().equals(
                                    net.minecraft.network.chat.Component.translatable(ModItems.YOUNG_WINE.get()
                                            .varietyDescriptionId(ModItems.RED_GRAPE.get())).getString()),
                            "품종 이름이어야 한다");
                    helper.assertTrue(vat.getLiquid().getCount() == 1, "한 병만 떠내야 한다");
                })
                .thenSucceed();
    }

    /** 효모가 없으면 발효하지 않고, 효모가 필요하다고 알린다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void needsYeastToFerment(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        vat.pour(juice(ModItems.WHITE_GRAPE.get(), 1));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(vat.getProgress() == 0, "효모 없이 발효하면 안 된다");
            helper.assertTrue(vat.isMissingStarter(), "효모가 필요하다고 알려야 한다");
            helper.assertBlockProperty(POS, FermentationVatBlock.FERMENTING, false);
            helper.assertTrue(vat.getResultPreview().is(ModItems.YOUNG_WINE.get()), "다 되면 와인이 나온다고 보여야 한다");
            helper.succeed();
        });
    }

    /** 같은 품종끼리만 4병까지 붓는다. 다른 품종, 넘치는 병, 발효할 수 없는 음료는 손에 그대로 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void onlySameLiquidUpToFourBottles(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ORANGE_JUICE.get()));
        helper.useBlock(POS, player);
        helper.assertTrue(vat.getLiquid().isEmpty() && player.getMainHandItem().is(ModItems.ORANGE_JUICE.get()),
                "오렌지 주스는 발효하지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, juice(ModItems.RED_GRAPE.get(), 6));
        for (int i = 0; i < 6; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(vat.getLiquid().getCount() == FermentationVatBlockEntity.MAX_BOTTLES, "4병까지 찬다");
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "넘치는 두 병은 남는다");

        ItemStack white = juice(ModItems.WHITE_GRAPE.get(), 1);
        helper.assertTrue(!vat.canPour(white), "다른 품종은 섞이지 않는다");
        vat.takeBottle();
        helper.assertTrue(!vat.canPour(white), "한 병을 떠내도 다른 품종은 섞이지 않는다");
        helper.assertTrue(vat.canPour(juice(ModItems.RED_GRAPE.get(), 1)), "같은 품종은 더 부을 수 있다");
        helper.succeed();
    }

    /** 부수면 쓰지 않은 효모는 떨어지고 통도 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsYeast(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        vat.addStarter(new ItemStack(ModItems.YEAST.get()));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityPresent(ModItems.YEAST.get(), POS, 2.0);
        helper.assertItemEntityPresent(ModItems.FERMENTATION_VAT.get(), POS, 2.0);
        helper.succeed();
    }

    /** 발효통: 판자 ㄷ자에 철 주괴 둘. 효모: 갈색 버섯 + 설탕 + 밀 -> 효모 2개. */
    @GameTest(template = "empty_5x4x5")
    public static void vatAndYeastRecipes(GameTestHelper helper) {
        ItemStack plank = new ItemStack(Items.OAK_PLANKS);
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        CraftingInput vatGrid = CraftingInput.of(3, 3, List.of(
                plank, ItemStack.EMPTY, plank,
                iron, ItemStack.EMPTY, iron,
                plank, plank, plank));
        ItemStack vat = craft(helper, vatGrid);
        helper.assertTrue(vat.is(ModItems.FERMENTATION_VAT.get()), "발효통이 나와야 한다: " + vat);

        CraftingInput yeastGrid = CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.WHEAT), new ItemStack(Items.BROWN_MUSHROOM), new ItemStack(Items.SUGAR)));
        ItemStack yeast = craft(helper, yeastGrid);
        helper.assertTrue(yeast.is(ModItems.YEAST.get()) && yeast.getCount() == 2, "효모 2개가 나와야 한다: " + yeast);
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, CraftingInput grid) {
        return helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
    }
}
