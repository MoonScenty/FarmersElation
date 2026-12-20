package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.WineBottleShape;
import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineGlassBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.recipe.ChillingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WineCoolerGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private WineCoolerGameTests() {
    }

    private static ItemStack bottled(Item grape) {
        ItemStack wine = GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), grape);
        wine.set(ModDataComponents.WINE_AGE.get(), WineGrade.AGED.ticks());
        return wine;
    }

    /** 다 식기 직전까지 칸마다 진행률을 당긴다. */
    private static void almostChilled(GameTestHelper helper, WineCoolerBlockEntity cooler) {
        CompoundTag tag = cooler.saveWithoutMetadata(helper.getLevel().registryAccess());
        tag.putIntArray("progress", new int[] {ChillingRecipe.DEFAULT_PROCESSING_TIME - 2, ChillingRecipe.DEFAULT_PROCESSING_TIME - 2});
        cooler.loadWithComponents(tag, helper.getLevel().registryAccess());
    }

    /** 얼음은 종류마다 칸 수가 다르고 8칸을 넘지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void iceFillsUpToEight(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_COOLER.get());
        WineCoolerBlockEntity cooler = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.ICE, 5));
        for (int i = 0; i < 5; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(cooler.getIce() == WineCoolerBlockEntity.MAX_ICE, "얼음 넷이면 8칸: " + cooler.getIce());
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "넘치는 얼음은 남는다");
        helper.assertTrue(!cooler.canAddIce(new ItemStack(Items.BLUE_ICE)), "가득 차면 더 못 넣는다");
        helper.succeed();
    }

    /** 얼음이 없으면 식지 않는다. 얼음을 채우면 두 병이 함께 식고 병마다 얼음 한 칸을 쓴다. 식은 병을 먼저 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void chillsBottlesWithIce(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_COOLER.get());
        WineCoolerBlockEntity cooler = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, bottled(ModItems.RED_GRAPE.get()).copyWithCount(3));
        for (int i = 0; i < 3; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "두 병까지 꽂는다");
        almostChilled(helper, cooler);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(!AgedWineItem.isChilled(cooler.getBottle(0)), "얼음이 없으면 식지 않는다");
            cooler.addIce(new ItemStack(Items.PACKED_ICE));
            almostChilled(helper, cooler);
            helper.runAfterDelay(5, () -> {
                helper.assertTrue(AgedWineItem.isChilled(cooler.getBottle(0)) && AgedWineItem.isChilled(cooler.getBottle(1)),
                        "두 병이 식는다");
                helper.assertTrue(cooler.getIce() == 2, "병마다 얼음 한 칸: " + cooler.getIce());
                player.getInventory().clearContent();
                helper.useBlock(POS, player);
                ItemStack taken = player.getInventory().getItem(0);
                helper.assertTrue(AgedWineItem.isChilled(taken), "차가운 와인을 꺼낸다: " + taken);
                helper.assertTrue(AgedWineItem.grade(taken) == WineGrade.AGED, "등급은 그대로다");
                helper.succeed();
            });
        });
    }

    /** 차가운 와인을 마시면 화염 저항이 붙고, 잔에 따라도 차가움이 이어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void chilledWineGivesFireResistance(GameTestHelper helper) {
        ItemStack chilled = bottled(ModItems.WHITE_GRAPE.get());
        chilled.set(ModDataComponents.CHILLED.get(), net.minecraft.util.Unit.INSTANCE);

        helper.setBlock(POS, ModBlocks.WINE_GLASS.get());
        WineGlassBlockEntity glass = helper.getBlockEntity(POS);
        glass.pour(chilled);
        helper.assertTrue(AgedWineItem.isChilled(glass.getWine()), "잔에도 차가움이 이어진다");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE), "화염 저항");
        Player other = helper.makeMockPlayer(GameType.SURVIVAL);
        bottled(ModItems.WHITE_GRAPE.get()).finishUsingItem(helper.getLevel(), other);
        helper.assertTrue(!other.hasEffect(MobEffects.FIRE_RESISTANCE), "식히지 않은 와인에는 없다");
        helper.succeed();
    }

    /** 부수면 병은 떨어지고 얼음은 녹아 없어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsBottles(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_COOLER.get());
        WineCoolerBlockEntity cooler = helper.getBlockEntity(POS);
        cooler.addIce(new ItemStack(Items.BLUE_ICE));
        cooler.insert(bottled(ModItems.RED_GRAPE.get()));
        cooler.insert(bottled(ModItems.PINK_GRAPE.get()));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.BOTTLED_WINE.get(), POS, 2.0, 2);
        helper.assertItemEntityCountIs(Items.BLUE_ICE, POS, 2.0, 0);
        helper.assertItemEntityPresent(ModItems.WINE_COOLER.get(), POS, 2.0);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.succeed();
    }

    /** 철 조각 둘 + 철 주괴 다섯 제작법. */
    @GameTest(template = "empty_5x4x5")
    public static void wineCoolerRecipe(GameTestHelper helper) {
        ItemStack n = new ItemStack(Items.IRON_NUGGET);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        ItemStack e = ItemStack.EMPTY;
        CraftingInput grid = CraftingInput.of(3, 3, List.of(n, e, n, i, e, i, i, i, i));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.WINE_COOLER.get()), "와인 냉각통이 나와야 한다: " + result);
        helper.succeed();
    }

    /** 냉각통에 꽂힌 품종 병은 품종마다 병 모델이 있다 (병입 와인 아이템 그림을 입힘). */
    @GameTest(template = "empty_5x4x5")
    public static void eachVarietyHasItsOwnCoolerBottle(GameTestHelper helper) {
        helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/models/block/wine_cooler_bottle_variety.json") != null,
                "품종 병 바탕 모델이 있어야 함");
        for (String name : WineBottleShape.grapeNames()) {
            helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/models/block/wine_cooler_bottle_" + name + ".json") != null,
                    "냉각통 병 모델이 있어야 함: " + name);
        }
        helper.succeed();
    }
}
