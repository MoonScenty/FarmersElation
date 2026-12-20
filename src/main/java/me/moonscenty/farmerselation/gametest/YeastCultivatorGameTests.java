package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
import me.moonscenty.farmerselation.recipe.CulturingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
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
public final class YeastCultivatorGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private YeastCultivatorGameTests() {
    }

    /** 다음 효모 직전까지 진행률을 당긴다. */
    private static void almostDone(GameTestHelper helper, YeastCultivatorBlockEntity cultivator) {
        CompoundTag tag = cultivator.saveWithoutMetadata(helper.getLevel().registryAccess());
        tag.putInt("progress", CulturingRecipe.DEFAULT_PROCESSING_TIME - 2);
        cultivator.loadWithComponents(tag, helper.getLevel().registryAccess());
    }

    /** 설탕은 씨 효모가 있어야 들어간다. 갈색 버섯을 넣고 설탕을 먹이면 시간이 지나 효모가 되고, 거둬도 씨 효모는 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void growsYeastFromSugar(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.YEAST_CULTIVATOR.get());
        YeastCultivatorBlockEntity cultivator = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SUGAR, 12));
        helper.useBlock(POS, player);
        helper.assertTrue(cultivator.getSugar() == 0, "씨 효모 없이는 설탕이 안 들어간다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BROWN_MUSHROOM, 2));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(cultivator.isSeeded() && player.getMainHandItem().getCount() == 1, "씨 효모는 한 번만");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SUGAR, 12));
        helper.useBlock(POS, player);
        helper.assertTrue(cultivator.getSugar() == YeastCultivatorBlockEntity.MAX, "설탕은 8개까지");
        helper.assertTrue(player.getMainHandItem().getCount() == 4, "남는 설탕은 손에 남는다");
        player.getInventory().clearContent();

        almostDone(helper, cultivator);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(cultivator.getYeast() == 1 && cultivator.getSugar() == 7, "설탕 하나가 효모 하나가 된다");
            helper.useBlock(POS, player);
            helper.assertTrue(player.getInventory().countItem(ModItems.YEAST.get()) == 1, "빈손으로 거둔다");
            helper.assertTrue(cultivator.getYeast() == 0 && cultivator.isSeeded(), "씨 효모는 남는다");
            helper.succeed();
        });
    }

    /** 효모가 가득 차면 설탕이 남아도 더 자라지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void stopsWhenFull(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.YEAST_CULTIVATOR.get());
        YeastCultivatorBlockEntity cultivator = helper.getBlockEntity(POS);
        cultivator.seed(new ItemStack(ModItems.YEAST.get()));
        cultivator.feed(new ItemStack(Items.SUGAR, 3));
        CompoundTag tag = cultivator.saveWithoutMetadata(helper.getLevel().registryAccess());
        tag.put("product", new ItemStack(ModItems.YEAST.get(), YeastCultivatorBlockEntity.MAX).save(helper.getLevel().registryAccess()));
        tag.putInt("progress", CulturingRecipe.DEFAULT_PROCESSING_TIME - 1);
        cultivator.loadWithComponents(tag, helper.getLevel().registryAccess());
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(!cultivator.isGrowing(), "가득 차면 멈춘다");
            helper.assertTrue(cultivator.getYeast() == YeastCultivatorBlockEntity.MAX && cultivator.getSugar() == 3,
                    "효모·설탕이 그대로다");
            helper.succeed();
        });
    }

    /** 부수면 자란 효모와 씨 효모(효모 하나), 남은 설탕이 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingReturnsContents(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.YEAST_CULTIVATOR.get());
        YeastCultivatorBlockEntity cultivator = helper.getBlockEntity(POS);
        cultivator.seed(new ItemStack(Items.BROWN_MUSHROOM));
        cultivator.feed(new ItemStack(Items.SUGAR, 5));
        CompoundTag tag = cultivator.saveWithoutMetadata(helper.getLevel().registryAccess());
        tag.put("product", new ItemStack(ModItems.YEAST.get(), 2).save(helper.getLevel().registryAccess()));
        cultivator.loadWithComponents(tag, helper.getLevel().registryAccess());

        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.YEAST.get(), POS, 2.0, 3);
        helper.assertItemEntityCountIs(Items.SUGAR, POS, 2.0, 5);
        helper.assertItemEntityPresent(ModItems.YEAST_CULTIVATOR.get(), POS, 2.0);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.succeed();
    }

    /** 나무 반 블록 뚜껑 + 테라코타 다섯 제작법. */
    @GameTest(template = "empty_5x4x5")
    public static void yeastCultivatorRecipe(GameTestHelper helper) {
        ItemStack s = new ItemStack(Items.BIRCH_SLAB);
        ItemStack t = new ItemStack(Items.TERRACOTTA);
        ItemStack e = ItemStack.EMPTY;
        CraftingInput grid = CraftingInput.of(3, 3, List.of(e, s, e, t, e, t, t, t, t));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.YEAST_CULTIVATOR.get()), "효모 배양통이 나와야 한다: " + result);
        helper.succeed();
    }
}
