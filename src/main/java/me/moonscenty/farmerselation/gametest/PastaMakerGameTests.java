package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.block.entity.PastaMakerBlockEntity;
import me.moonscenty.farmerselation.recipe.PastaMakingRecipe;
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
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 제면기: 반죽을 넣고 손잡이를 8번 돌리면 넓은 칼날은 FD 생파스타, 가는 칼날은 생면이 둘 나온다. 면 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PastaMakerGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final Item DOUGH = vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get();

    private PastaMakerGameTests() {
    }

    /** 넓은 칼날: 반죽 둘을 넣고 8번 돌리면 반죽 하나가 생파스타 둘이 된다. 빈손으로 면을 먼저 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void wideCutterMakesPasta(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PASTA_MAKER.get());
        PastaMakerBlockEntity maker = (PastaMakerBlockEntity) helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DOUGH, 2));
        helper.useBlock(POS, player);
        helper.assertTrue(maker.getInput().getCount() == 2 && player.getMainHandItem().isEmpty(), "반죽 둘을 넣는다");
        helper.assertTrue(maker.getRequiredCranks() == PastaMakingRecipe.DEFAULT_CRANKS, "8번 돌린다");
        for (int i = 0; i < PastaMakingRecipe.DEFAULT_CRANKS - 1; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(maker.getOutput().isEmpty() && maker.getCranks() == 7, "아직 돌리는 중");
        helper.useBlock(POS, player);
        helper.assertTrue(maker.getOutput().is(vectorwing.farmersdelight.common.registry.ModItems.RAW_PASTA.get())
                && maker.getOutput().getCount() == 2, "생파스타 둘: " + maker.getOutput());
        helper.assertTrue(maker.getInput().getCount() == 1, "반죽 하나가 남는다");
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().is(vectorwing.farmersdelight.common.registry.ModItems.RAW_PASTA.get()),
                "빈손 우클릭은 면부터 꺼낸다");
        helper.succeed();
    }

    /** 웅크리고 빈손 우클릭으로 가는 칼날로 바꾸면 돌리던 횟수가 처음으로 돌아가고, 생면이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void thinCutterMakesNoodles(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PASTA_MAKER.get());
        PastaMakerBlockEntity maker = (PastaMakerBlockEntity) helper.getBlockEntity(POS);
        maker.insert(new ItemStack(DOUGH));
        maker.crank();
        maker.crank();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertBlockProperty(POS, PastaMakerBlock.CUTTER, PastaMakerBlock.Cutter.THIN);
        helper.assertTrue(maker.getCranks() == 0, "칼날을 바꾸면 처음부터");
        for (int i = 0; i < PastaMakingRecipe.DEFAULT_CRANKS; i++) {
            helper.assertTrue(maker.crank(), "돌린다");
        }
        helper.assertTrue(maker.getOutput().is(ModItems.RAW_NOODLES.get()) && maker.getOutput().getCount() == 2,
                "생면 둘: " + maker.getOutput());
        helper.assertFalse(maker.crank(), "반죽이 없으면 돌지 않는다");
        helper.assertFalse(maker.isDough(new ItemStack(Items.BREAD)), "빵은 넣지 않는다");
        helper.succeed();
    }

    /** 생면이 쌓인 채 넓은 칼날로 바꾸면 다른 면이라 돌지 않는다. 호퍼로 반죽을 넣고 아래로 면을 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void worksWithHoppers(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PASTA_MAKER.get().defaultBlockState()
                .setValue(PastaMakerBlock.CUTTER, PastaMakerBlock.Cutter.THIN));
        PastaMakerBlockEntity maker = (PastaMakerBlockEntity) helper.getBlockEntity(POS);
        IItemHandler top = maker.automation(Direction.UP);
        IItemHandler bottom = maker.automation(Direction.DOWN);
        helper.assertTrue(top.insertItem(PastaMakerBlockEntity.INPUT, new ItemStack(Items.BREAD), false).getCount() == 1,
                "빵은 받지 않는다");
        helper.assertTrue(top.insertItem(PastaMakerBlockEntity.INPUT, new ItemStack(DOUGH, 20), false).getCount() == 4,
                "반죽은 16개까지");
        helper.assertTrue(bottom.extractItem(PastaMakerBlockEntity.INPUT, 1, false).isEmpty(), "아래로 반죽은 빠지지 않는다");
        for (int i = 0; i < PastaMakingRecipe.DEFAULT_CRANKS; i++) {
            maker.crank();
        }
        helper.setBlock(POS, helper.getBlockState(POS).setValue(PastaMakerBlock.CUTTER, PastaMakerBlock.Cutter.WIDE));
        helper.assertFalse(maker.crank(), "생면이 받이에 있으면 생파스타를 뽑지 않는다");
        ItemStack noodles = bottom.extractItem(PastaMakerBlockEntity.OUTPUT, 64, false);
        helper.assertTrue(noodles.is(ModItems.RAW_NOODLES.get()) && noodles.getCount() == 2, "아래로 생면: " + noodles);
        helper.assertTrue(maker.crank(), "받이가 비면 다시 돈다");
        helper.succeed();
    }

    /** 칼국수·비빔국수·크림 파스타는 FD 조리 냄비 레시피가 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void noodleDishes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (var pair : java.util.List.of(java.util.List.of("kalguksu", ModItems.KALGUKSU.get()),
                java.util.List.of("bibim_guksu", ModItems.BIBIM_GUKSU.get()),
                java.util.List.of("cream_pasta", ModItems.CREAM_PASTA.get()))) {
            var recipe = level.getRecipeManager().byKey(FarmersElation.id("cooking/" + pair.get(0))).orElseThrow();
            helper.assertTrue(recipe.value().getResultItem(level.registryAccess()).is((Item) pair.get(1)), pair.get(0) + "");
        }
        helper.succeed();
    }
}
