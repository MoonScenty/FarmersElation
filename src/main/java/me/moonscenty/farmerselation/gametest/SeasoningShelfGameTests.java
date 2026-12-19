package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.SeasoningShelfBlock;
import me.moonscenty.farmerselation.block.entity.SeasoningShelfBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 조미료 선반: 칸 고르기, 넣고 집기, 호퍼와 비교기, 놓기와 제작 (설계 문서 3.2). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SeasoningShelfGameTests {
    private static final BlockPos SHELF = new BlockPos(2, 2, 2);

    private SeasoningShelfGameTests() {
    }

    private static SeasoningShelfBlockEntity shelf(GameTestHelper helper, Direction facing) {
        helper.setBlock(SHELF, ModBlocks.SEASONING_SHELF.get().defaultBlockState().setValue(SeasoningShelfBlock.FACING, facing));
        return helper.getBlockEntity(SHELF);
    }

    /** 북쪽을 보는 선반의 모델 좌표(픽셀) 자리를 누른다. */
    private static void click(GameTestHelper helper, Player player, double x, double y) {
        BlockPos pos = helper.absolutePos(SHELF);
        BlockHitResult hit = new BlockHitResult(new Vec3(pos.getX() + x / 16, pos.getY() + y / 16, pos.getZ() + 10 / 16.0), Direction.NORTH, pos, false);
        BlockState state = helper.getBlockState(SHELF);
        ItemStack held = player.getMainHandItem();
        if (!state.useItemOn(held, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
            state.useWithoutItem(helper.getLevel(), player, hit);
        }
    }

    /** 누른 칸에 든 만큼 두고, 빈손이면 통째로, 웅크리면 하나만 집는다. 조미료가 아니면 받지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void clickedSlotHoldsAStack(GameTestHelper helper) {
        SeasoningShelfBlockEntity shelf = shelf(helper, Direction.NORTH);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLACK_PEPPER.get(), 40));
        click(helper, player, 13, 11);
        helper.assertTrue(player.getMainHandItem().isEmpty() && shelf.getItem(5).getCount() == 40, "오른쪽 위 칸(5)에 40개: " + shelf.getItem(5));
        player.setShiftKeyDown(true);
        click(helper, player, 13, 11);
        helper.assertTrue(player.getInventory().countItem(ModItems.BLACK_PEPPER.get()) == 1 && shelf.getItem(5).getCount() == 39, "웅크리면 하나");
        player.setShiftKeyDown(false);
        player.getInventory().clearContent();
        click(helper, player, 13, 11);
        helper.assertTrue(player.getInventory().countItem(ModItems.BLACK_PEPPER.get()) == 39 && shelf.getItem(5).isEmpty(), "통째로 집는다");
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE));
        click(helper, player, 3, 3);
        helper.assertTrue(player.getMainHandItem().getCount() == 1 && shelf.getItem(0).isEmpty(), "조약돌은 조미료가 아니다");
        helper.succeed();
    }

    /** 다른 조미료가 있는 칸을 누르면 같은 조미료 칸부터 채우고 나머지는 빈 칸에 둔다. 다 차면 손에 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void overflowGoesToMatchingThenEmptySlots(GameTestHelper helper) {
        SeasoningShelfBlockEntity shelf = shelf(helper, Direction.NORTH);
        shelf.insert(new ItemStack(Items.SUGAR, 60), 0);
        shelf.insert(new ItemStack(ModItems.CHILI_POWDER.get(), 64), 1);
        ItemStack left = shelf.insert(new ItemStack(Items.SUGAR, 10), 1);
        helper.assertTrue(left.isEmpty() && shelf.getItem(0).getCount() == 64 && shelf.getItem(2).getCount() == 6, "설탕 64와 6");
        for (int slot = 3; slot < SeasoningShelfBlockEntity.SLOTS; slot++) {
            shelf.insert(new ItemStack(ModItems.CHILI_POWDER.get(), 64), slot);
        }
        left = shelf.insert(new ItemStack(ModItems.BLACK_PEPPER.get(), 5), 0);
        helper.assertTrue(left.getCount() == 5, "자리가 없으면 남는다: " + left);
        helper.assertTrue(helper.getBlockState(SHELF).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(SHELF)) >= 12, "거의 찬 비교기 신호");
        helper.setBlock(SHELF, Blocks.AIR);
        helper.assertItemEntityPresent(Items.SUGAR, SHELF, 2.0);
        helper.succeed();
    }

    /** 어느 쪽을 보든 앞에서 본 왼쪽 아래 칸이 2번이다 (모델 x는 앞에서 볼 때 오른쪽에서 왼쪽으로 는다). */
    @GameTest(template = "empty_5x4x5")
    public static void slotsFollowFacing(GameTestHelper helper) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = ModBlocks.SEASONING_SHELF.get().defaultBlockState().setValue(SeasoningShelfBlock.FACING, facing);
            Direction left = facing.getClockWise();
            Vec3 hit = new Vec3(0.5 + left.getStepX() * 0.4, 0.2, 0.5 + left.getStepZ() * 0.4);
            helper.assertTrue(SeasoningShelfBlock.slotAt(state, BlockPos.ZERO, hit) == 2, facing + ": " + SeasoningShelfBlock.slotAt(state, BlockPos.ZERO, hit));
        }
        helper.succeed();
    }

    /** 벽을 누르면 벽에 등을 대고 붙는다. 호퍼로 위에서 넣고 아래로 꺼내며, 조미료만 받는다. 제작은 나무 반 블록 여섯, 막대기 둘, 유리병. */
    @GameTest(template = "empty_5x4x5")
    public static void wallPlacementHoppersAndRecipe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(SHELF.south(), Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.SEASONING_SHELF.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.placeAt(player, stack, SHELF.south(), Direction.NORTH);
        helper.assertBlockProperty(SHELF, SeasoningShelfBlock.FACING, Direction.NORTH);

        BlockPos pos = helper.absolutePos(SHELF);
        IItemHandler top = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        IItemHandler bottom = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN);
        helper.assertTrue(top.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1, "조약돌은 안 받는다");
        helper.assertTrue(top.insertItem(0, new ItemStack(ModItems.SOY_SAUCE.get()), false).isEmpty(), "간장을 받는다");
        helper.assertTrue(top.extractItem(0, 1, false).isEmpty() && bottom.extractItem(0, 1, false).is(ModItems.SOY_SAUCE.get()), "아래로만 나온다");

        ItemStack h = new ItemStack(Items.OAK_SLAB);
        ItemStack s = new ItemStack(Items.STICK);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(h, h, h, s, new ItemStack(Items.GLASS_BOTTLE), s, h, h, h));
        helper.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value()
                .assemble(grid, level.registryAccess()).is(ModItems.SEASONING_SHELF.get()), "조미료 선반");
        helper.succeed();
    }
}
