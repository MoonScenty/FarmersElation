package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.CompostBinBlock;
import me.moonscenty.farmerselation.block.CompostBinBlock.Contents;
import me.moonscenty.farmerselation.block.entity.CompostBinBlockEntity;
import me.moonscenty.farmerselation.recipe.CompostingRecipe;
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
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 퇴비 상자: 채우기, 삭히기, 꺼내기, 호퍼, 비교기, 제작 (설계 문서 9장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CompostBinGameTests {
    private static final BlockPos BIN = new BlockPos(2, 1, 2);
    /** 작물 하나가 65라 25개면 1600을 넘는다. */
    private static final int CROPS = 25;

    private CompostBinGameTests() {
    }

    private static Item compost() {
        return vectorwing.farmersdelight.common.registry.ModItems.ORGANIC_COMPOST.get();
    }

    private static CompostBinBlockEntity bin(GameTestHelper helper) {
        helper.setBlock(BIN, ModBlocks.COMPOST_BIN.get());
        return helper.getBlockEntity(BIN);
    }

    private static void rot(GameTestHelper helper, CompostBinBlockEntity bin, int ticks) {
        BlockPos pos = helper.absolutePos(BIN);
        for (int i = 0; i < ticks; i++) {
            CompostBinBlockEntity.serverTick(helper.getLevel(), pos, helper.getBlockState(BIN), bin);
        }
    }

    /** 작물 25개를 하나씩 넣으면 가득 차고, 더는 받지 않는다. 5분 삭으면 유기 퇴비 하나를 빈손으로 꺼내고 다시 빈다. */
    @GameTest(template = "empty_5x4x5")
    public static void cropsRotIntoOrganicCompost(GameTestHelper helper) {
        CompostBinBlockEntity bin = bin(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GARLIC.get(), 30));
        helper.useBlock(BIN, player);
        helper.assertBlockProperty(BIN, CompostBinBlock.CONTENTS, Contents.FILL1);
        helper.assertTrue(player.getMainHandItem().getCount() == 29 && bin.getAmount() == 65, "하나씩 들어간다: " + bin.getAmount());
        for (int i = 1; i < CROPS; i++) {
            helper.assertFalse(helper.getBlockState(BIN).getValue(CompostBinBlock.CONTENTS) == Contents.FULL, i + "개로는 아직");
            helper.useBlock(BIN, player);
        }
        helper.assertBlockProperty(BIN, CompostBinBlock.CONTENTS, Contents.FULL);
        helper.useBlock(BIN, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 30 - CROPS, "가득 차면 받지 않는다: " + player.getMainHandItem());

        rot(helper, bin, CompostingRecipe.DEFAULT_PROCESSING_TIME - 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(BIN, player);
        helper.assertTrue(player.getInventory().countItem(compost()) == 0, "덜 삭은 것은 꺼낼 수 없다");
        rot(helper, bin, 1);
        helper.assertBlockProperty(BIN, CompostBinBlock.CONTENTS, Contents.READY);
        helper.useBlock(BIN, player);
        helper.assertTrue(player.getInventory().countItem(compost()) == 1, "유기 퇴비 하나");
        helper.assertBlockProperty(BIN, CompostBinBlock.CONTENTS, Contents.EMPTY);
        helper.assertTrue(bin.getAmount() == 0, "다시 빈다");
        helper.succeed();
    }

    /** 퇴비가 될 수 없는 것은 들어가지 않는다. 씨앗은 작물보다 적게 찬다. */
    @GameTest(template = "empty_5x4x5")
    public static void onlyCompostablesGoIn(GameTestHelper helper) {
        CompostBinBlockEntity bin = bin(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT));
        helper.useBlock(BIN, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 1 && bin.getAmount() == 0, "철은 썩지 않는다");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS));
        helper.useBlock(BIN, player);
        helper.assertTrue(player.getMainHandItem().isEmpty() && bin.getAmount() == 30, "씨앗 하나 30: " + bin.getAmount());
        helper.succeed();
    }

    /** 호퍼: 위에서 필요한 만큼만 받고, 아래로 다 삭은 퇴비만 빠진다. 흉내(simulate)로는 아무것도 바뀌지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void hoppersFillAndEmptyTheBin(GameTestHelper helper) {
        CompostBinBlockEntity bin = bin(helper);
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(BIN);
        IItemHandler top = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        IItemHandler bottom = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN);
        ItemStack crops = new ItemStack(ModItems.GARLIC.get(), 64);
        helper.assertTrue(top.insertItem(CompostBinBlockEntity.INPUT, crops, true).getCount() == 64 - CROPS && bin.getAmount() == 0, "흉내");
        helper.assertTrue(top.insertItem(CompostBinBlockEntity.INPUT, crops, false).getCount() == 64 - CROPS, "25개만 받는다");
        helper.assertBlockProperty(BIN, CompostBinBlock.CONTENTS, Contents.FULL);
        helper.assertTrue(bottom.extractItem(CompostBinBlockEntity.OUTPUT, 1, false).isEmpty(), "덜 삭으면 안 나온다");
        rot(helper, bin, CompostingRecipe.DEFAULT_PROCESSING_TIME);
        helper.assertTrue(bottom.extractItem(CompostBinBlockEntity.OUTPUT, 1, true).is(compost()) && bin.getAmount() > 0, "흉내로는 남는다");
        helper.assertTrue(top.extractItem(CompostBinBlockEntity.OUTPUT, 1, false).isEmpty(), "위로는 안 나온다");
        ItemStack out = bottom.extractItem(CompostBinBlockEntity.OUTPUT, 64, false);
        helper.assertTrue(out.is(compost()) && out.getCount() == 1, "유기 퇴비 하나: " + out);
        helper.assertBlockProperty(BIN, CompostBinBlock.CONTENTS, Contents.EMPTY);
        helper.succeed();
    }

    /** 비교기는 찬 정도를 읽고, 다 삭은 상자를 부수면 퇴비가 나온다. 판자 일곱과 짚으로 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void comparatorDropsAndRecipe(GameTestHelper helper) {
        CompostBinBlockEntity bin = bin(helper);
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(BIN);
        helper.assertTrue(helper.getBlockState(BIN).getAnalogOutputSignal(level, pos) == 0, "빈 상자 0");
        bin.add(new ItemStack(ModItems.GARLIC.get()), CROPS);
        helper.assertTrue(helper.getBlockState(BIN).getAnalogOutputSignal(level, pos) == 12, "가득 12");
        rot(helper, bin, CompostingRecipe.DEFAULT_PROCESSING_TIME);
        helper.assertTrue(helper.getBlockState(BIN).getAnalogOutputSignal(level, pos) == 15, "다 삭으면 15");
        helper.setBlock(BIN, Blocks.AIR);
        helper.assertItemEntityPresent(compost(), BIN, 2.0);

        ItemStack p = new ItemStack(Items.OAK_PLANKS);
        ItemStack straw = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.STRAW.get());
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, ItemStack.EMPTY, p, p, straw, p, p, p, p));
        helper.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value()
                .assemble(grid, level.registryAccess()).is(ModItems.COMPOST_BIN.get()), "퇴비 상자");
        helper.succeed();
    }
}
