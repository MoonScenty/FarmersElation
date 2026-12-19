package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.PreservingJarBlock;
import me.moonscenty.farmerselation.block.entity.PreservingJarBlockEntity;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 보존용 항아리: 과일 4개와 설탕으로 하루 뒤 잼이 되고, 유리병으로 네 번 떠낸다. 잼 토스트와 레몬차. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PreservingJarGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private PreservingJarGameTests() {
    }

    /** 딸기 다섯을 들고 넣으면 넷만 들어간다. 설탕을 넣어야 뚜껑이 덮이고, 하루 뒤 딸기잼을 유리병으로 네 번 떠낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void strawberriesBecomeJam(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PRESERVING_JAR.get());
        PreservingJarBlockEntity jar = (PreservingJarBlockEntity) helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(ModItems.STRAWBERRY.get(), 5));
        helper.assertTrue(jar.getFruit().getCount() == 4 && player.getMainHandItem().getCount() == 1, "딸기는 넷만");
        helper.assertBlockProperty(POS, PreservingJarBlock.CONTENTS, PreservingJarBlock.Contents.EMPTY);
        tick(helper, jar, 100);
        helper.assertTrue(jar.getProgressRatio() == 0.0F, "설탕 없이는 익지 않는다");

        use(helper, player, new ItemStack(Items.SUGAR, 3));
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "설탕은 하나만");
        helper.assertBlockProperty(POS, PreservingJarBlock.CONTENTS, PreservingJarBlock.Contents.STRAWBERRY_JAM_RAW);
        use(helper, player, new ItemStack(Items.GLASS_BOTTLE));
        helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "익기 전에는 뜨지 못한다");

        tick(helper, jar, PreservingRecipe.DEFAULT_PROCESSING_TIME - 1);
        helper.assertBlockProperty(POS, PreservingJarBlock.CONTENTS, PreservingJarBlock.Contents.STRAWBERRY_JAM_RAW);
        tick(helper, jar, 1);
        helper.assertBlockProperty(POS, PreservingJarBlock.CONTENTS, PreservingJarBlock.Contents.STRAWBERRY_JAM);
        helper.assertTrue(jar.getServings() == 4, "네 번 뜬다: " + jar.getServings());
        use(helper, player, new ItemStack(ModItems.CHERRY.get()));
        helper.assertTrue(jar.getFruit().isEmpty(), "잼이 남아 있으면 새 과일을 넣지 못한다");

        use(helper, player, new ItemStack(Items.GLASS_BOTTLE, 5));
        for (int i = 0; i < 3; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(player.getInventory().countItem(ModItems.STRAWBERRY_JAM.get()) == 4, "딸기잼 넷");
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 1, "유리병 넷을 썼다");
        helper.assertBlockProperty(POS, PreservingJarBlock.CONTENTS, PreservingJarBlock.Contents.EMPTY);
        helper.succeed();
    }

    /** 레몬은 레몬청, 포도는 품종에 상관없이 포도잼이 된다. 빈손으로 익기 전 재료를 도로 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void otherFruitsAndTakingBack(GameTestHelper helper) {
        for (List<Item> pair : List.of(List.of(ModItems.LEMON.get(), ModItems.LEMON_CHEONG.get()),
                List.of(ModItems.MUSCAT_GRAPE.get(), ModItems.GRAPE_JAM.get()),
                List.of(ModItems.BLUEBERRY.get(), ModItems.BLUEBERRY_JAM.get()),
                List.of(ModItems.RASPBERRY.get(), ModItems.RASPBERRY_JAM.get()),
                List.of(ModItems.BLACKBERRY.get(), ModItems.BLACKBERRY_JAM.get()),
                List.of(ModItems.CRANBERRY.get(), ModItems.CRANBERRY_JAM.get()),
                List.of(ModItems.PLUM.get(), ModItems.PLUM_JAM.get()),
                List.of(ModItems.ORANGE.get(), ModItems.ORANGE_MARMALADE.get()))) {
            // 같은 블록끼리는 블록 엔티티가 남으므로 비우고 새로 놓는다.
            helper.setBlock(POS, Blocks.AIR);
            helper.setBlock(POS, ModBlocks.PRESERVING_JAR.get());
            PreservingJarBlockEntity jar = (PreservingJarBlockEntity) helper.getBlockEntity(POS);
            jar.insert(new ItemStack(pair.get(0), 4));
            jar.insert(new ItemStack(Items.SUGAR));
            tick(helper, jar, PreservingRecipe.DEFAULT_PROCESSING_TIME);
            helper.assertTrue(jar.scoop().is(pair.get(1)), pair.get(0) + " -> " + pair.get(1));
        }
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS, ModBlocks.PRESERVING_JAR.get());
        helper.assertFalse(((PreservingJarBlockEntity) helper.getBlockEntity(POS)).isPreservable(new ItemStack(Items.APPLE)),
                "사과는 넣지 않는다");
        PreservingJarBlockEntity jar = (PreservingJarBlockEntity) helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(ModItems.PEACH.get(), 2));
        use(helper, player, new ItemStack(Items.SUGAR));
        // 꺼낸 것은 든 손으로 들어오므로, 한 번 꺼낼 때마다 손을 비운다.
        int sugar = 0;
        int peaches = 0;
        for (int i = 0; i < 2; i++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            helper.useBlock(POS, player);
            ItemStack got = player.getMainHandItem();
            sugar += got.is(Items.SUGAR) ? got.getCount() : 0;
            peaches += got.is(ModItems.PEACH.get()) ? got.getCount() : 0;
        }
        helper.assertTrue(sugar == 1 && peaches == 2, "설탕과 복숭아를 도로 꺼낸다: " + sugar + ", " + peaches);
        helper.assertTrue(jar.getFruit().isEmpty() && !jar.hasSugar(), "빈 병");
        helper.succeed();
    }

    /** 호퍼: 위로 과일·설탕을 넣어 익히고, 유리병을 넣으면 떠낸 잼이 아래로 빠진다. 다 떠내면 남은 병은 기다린다. */
    @GameTest(template = "empty_5x4x5")
    public static void worksWithHoppers(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PRESERVING_JAR.get());
        PreservingJarBlockEntity jar = (PreservingJarBlockEntity) helper.getBlockEntity(POS);
        IItemHandler top = jar.automation(Direction.UP);
        IItemHandler bottom = jar.automation(Direction.DOWN);
        helper.assertTrue(insert(top, new ItemStack(ModItems.CHERRY.get(), 6)).getCount() == 2, "체리는 넷만");
        helper.assertTrue(insert(top, new ItemStack(Items.SUGAR, 2)).getCount() == 1, "설탕은 하나만");
        helper.assertTrue(insert(top, new ItemStack(Items.GLASS_BOTTLE, 6)).isEmpty(), "유리병은 미리 넣어 둔다");
        helper.assertTrue(bottom.extractItem(PreservingJarBlockEntity.JAM, 64, false).isEmpty(), "아직 잼이 없다");
        tick(helper, jar, PreservingRecipe.DEFAULT_PROCESSING_TIME);
        ItemStack jam = bottom.extractItem(PreservingJarBlockEntity.JAM, 64, false);
        helper.assertTrue(jam.is(ModItems.CHERRY_JAM.get()) && jam.getCount() == 4, "체리잼 넷: " + jam);
        helper.assertTrue(jar.getServings() == 0, "다 떠냈다");
        helper.assertTrue(bottom.extractItem(PreservingJarBlockEntity.BOTTLES, 64, false).isEmpty(),
                "아래로는 떠낸 잼만 빠진다");
        helper.assertBlockProperty(POS, PreservingJarBlock.CONTENTS, PreservingJarBlock.Contents.EMPTY);
        helper.succeed();
    }

    /** 빵·버터·잼은 버터 잼 토스트 (잼 병은 돌려받는다), 레몬청과 물병은 레몬차. */
    @GameTest(template = "empty_5x4x5")
    public static void toastAndTea(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CraftingInput toast = CraftingInput.of(3, 1, List.of(new ItemStack(Items.BREAD), new ItemStack(ModItems.BUTTER.get()),
                new ItemStack(ModItems.PEACH_JAM.get())));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, toast, level).orElseThrow().value();
        helper.assertTrue(recipe.assemble(toast, level.registryAccess()).is(ModItems.JAM_TOAST.get()), "버터 잼 토스트");
        helper.assertTrue(recipe.getRemainingItems(toast).get(2).is(Items.GLASS_BOTTLE), "잼 병을 돌려받는다");
        CraftingInput lemonCheong = CraftingInput.of(3, 1, List.of(new ItemStack(Items.BREAD), new ItemStack(ModItems.BUTTER.get()),
                new ItemStack(ModItems.LEMON_CHEONG.get())));
        helper.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, lemonCheong, level).isEmpty(),
                "레몬청은 토스트에 바르지 않는다");
        CraftingInput tea = CraftingInput.of(2, 1, List.of(new ItemStack(ModItems.LEMON_CHEONG.get()),
                PotionContents.createItemStack(Items.POTION, Potions.WATER)));
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, tea, level).orElseThrow()
                .value().assemble(tea, level.registryAccess());
        helper.assertTrue(made.is(ModItems.LEMON_TEA.get()), "레몬차: " + made);
        helper.succeed();
    }

    private static ItemStack insert(IItemHandler handler, ItemStack stack) {
        for (int slot = 0; slot < handler.getSlots() && !stack.isEmpty(); slot++) {
            stack = handler.insertItem(slot, stack, false);
        }
        return stack;
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(POS, player);
    }

    private static void tick(GameTestHelper helper, PreservingJarBlockEntity jar, int ticks) {
        BlockPos pos = helper.absolutePos(POS);
        for (int i = 0; i < ticks; i++) {
            PreservingJarBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), jar);
        }
    }
}
