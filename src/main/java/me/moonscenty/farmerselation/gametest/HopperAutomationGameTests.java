package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.DryingRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.FoodPressBlockEntity;
import me.moonscenty.farmerselation.block.entity.MillstoneBlockEntity;
import me.moonscenty.farmerselation.block.entity.SteamerBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 호퍼 자동화 (설계 문서 T-15): 위·옆은 재료 넣기, 아래는 다 된 결과물 꺼내기.
 * 재료는 아래로 빠지지 않고, 맞지 않는 아이템은 들어가지 않고, 아이템이 늘거나 사라지지 않는다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HopperAutomationGameTests {
    private HopperAutomationGameTests() {
    }

    private static IItemHandler handler(GameTestHelper helper, BlockPos relative, Direction side) {
        IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(relative), side);
        helper.assertTrue(handler != null, "호퍼가 닿는다: " + relative + " " + side);
        return handler;
    }

    private static ItemStack insert(IItemHandler handler, ItemStack stack) {
        for (int slot = 0; slot < handler.getSlots() && !stack.isEmpty(); slot++) {
            stack = handler.insertItem(slot, stack, false);
        }
        return stack;
    }

    private static ItemStack extractAny(IItemHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack taken = handler.extractItem(slot, 64, false);
            if (!taken.isEmpty()) {
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void hopper(GameTestHelper helper, BlockPos pos, Direction facing, ItemStack... contents) {
        helper.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
        HopperBlockEntity hopper = (HopperBlockEntity) helper.getBlockEntity(pos);
        for (int i = 0; i < contents.length; i++) {
            hopper.setItem(i, contents[i]);
        }
    }

    private static int count(Container container, Item item) {
        int total = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).is(item)) {
                total += container.getItem(i).getCount();
            }
        }
        return total;
    }

    /** 맷돌: 위·옆으로는 갈 재료만 들어가고, 아래로는 넣지 못한다. 재료는 어느 면으로도 빠지지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void millstoneSideRules(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.MILLSTONE.get());
        MillstoneBlockEntity millstone = (MillstoneBlockEntity) helper.getBlockEntity(pos);

        helper.assertTrue(insert(handler(helper, pos, Direction.UP), new ItemStack(Items.DIRT, 4)).getCount() == 4,
                "갈 재료가 아니면 안 들어간다");
        helper.assertTrue(insert(handler(helper, pos, Direction.DOWN), new ItemStack(Items.WHEAT, 4)).getCount() == 4,
                "아래로는 넣지 못한다");
        helper.assertTrue(insert(handler(helper, pos, Direction.UP), new ItemStack(Items.WHEAT, 4)).isEmpty(), "위로 넣는다");
        helper.assertTrue(insert(handler(helper, pos, Direction.NORTH), new ItemStack(Items.WHEAT, 2)).isEmpty(), "옆으로 넣는다");
        helper.assertTrue(millstone.getInput().getCount() == 6, "밀 여섯: " + millstone.getInput());

        for (Direction side : Direction.values()) {
            helper.assertTrue(extractAny(handler(helper, pos, side)).isEmpty(), "재료는 빠지지 않는다: " + side);
        }
        helper.succeed();
    }

    /** 찜기: 위 호퍼가 감자를 넣고, 열을 전하는 아래 호퍼(모닥불 위)가 다 찐 감자를 상자로 옮긴다. 감자 넷이 찐 감자 넷이 된다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 1200)
    public static void steamerRunsBetweenHoppers(GameTestHelper helper) {
        BlockPos heat = new BlockPos(2, 0, 2);
        BlockPos below = heat.above();
        BlockPos steamerPos = below.above();
        BlockPos chestPos = below.east();
        helper.setBlock(heat, Blocks.CAMPFIRE);
        helper.setBlock(chestPos, Blocks.CHEST);
        hopper(helper, below, Direction.EAST);
        helper.setBlock(steamerPos, ModBlocks.STEAMER.get());
        SteamerBlockEntity steamer = (SteamerBlockEntity) helper.getBlockEntity(steamerPos);
        steamer.addWater(SteamerBlockEntity.MAX_WATER);
        hopper(helper, steamerPos.above(), Direction.DOWN, new ItemStack(Items.POTATO, 4));

        Container chest = (Container) helper.getBlockEntity(chestPos);
        helper.succeedWhen(() -> {
            helper.assertTrue(count(chest, Items.BAKED_POTATO) == 4, "찐 감자 넷: " + count(chest, Items.BAKED_POTATO));
            helper.assertTrue(steamer.getInput().isEmpty() && steamer.getOutput().isEmpty(), "찜기가 비었다");
            helper.assertTrue(count(chest, Items.POTATO) == 0, "날감자는 아래로 빠지지 않았다");
        });
    }

    /** 화덕: 위로 반죽, 옆으로 석탄, 아래로 빵. 반죽이 아닌 것은 굽는 칸에 들어가지 않는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 800)
    public static void bakingOvenRunsBetweenHoppers(GameTestHelper helper) {
        BlockPos oven = new BlockPos(2, 2, 2);
        BlockPos chestPos = new BlockPos(3, 1, 2);
        helper.setBlock(oven, ModBlocks.BAKING_OVEN.get());
        helper.setBlock(chestPos, Blocks.CHEST);
        hopper(helper, oven.below(), Direction.EAST);
        hopper(helper, oven.above(), Direction.DOWN, new ItemStack(Items.DIRT),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), 2));
        hopper(helper, oven.west(), Direction.EAST, new ItemStack(Items.COAL));

        Container chest = (Container) helper.getBlockEntity(chestPos);
        Container top = (Container) helper.getBlockEntity(oven.above());
        helper.succeedWhen(() -> {
            helper.assertTrue(count(chest, Items.BREAD) == 2, "빵 둘: " + count(chest, Items.BREAD));
            helper.assertTrue(count(top, Items.DIRT) == 1, "흙은 위 호퍼에 그대로 남는다");
        });
    }

    /** 압착기: 위로 사과, 옆으로 빈 병이 들어간다. 빈 병도 재료도 아래로 빠지지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void foodPressTakesIngredientsAndBottles(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.FOOD_PRESS.get());
        FoodPressBlockEntity press = (FoodPressBlockEntity) helper.getBlockEntity(pos);
        helper.assertTrue(insert(handler(helper, pos, Direction.UP), new ItemStack(Items.APPLE, 2)).isEmpty(), "사과가 들어간다");
        helper.assertTrue(insert(handler(helper, pos, Direction.EAST), new ItemStack(Items.GLASS_BOTTLE, 3)).isEmpty(), "병이 들어간다");
        helper.assertTrue(press.getInput().getCount() == 2 && press.getContainer().getCount() == 3, "사과 둘, 병 셋");
        helper.assertTrue(extractAny(handler(helper, pos, Direction.DOWN)).isEmpty(), "짠 것이 없으면 아무것도 안 빠진다");
        helper.succeed();
    }

    /** 건조대: 말릴 것만 빈 칸에 하나씩 올라가고, 아래로는 다 마른 것만 빠진다. */
    @GameTest(template = "empty_5x4x5")
    public static void dryingRackGivesOnlyDriedItems(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.DRYING_RACK.get());
        DryingRackBlockEntity rack = (DryingRackBlockEntity) helper.getBlockEntity(pos);
        IItemHandler top = handler(helper, pos, Direction.UP);
        helper.assertTrue(insert(top, new ItemStack(Items.DIRT)).getCount() == 1, "말릴 것이 아니면 안 올라간다");
        helper.assertTrue(insert(top, new ItemStack(Items.KELP, 6)).getCount() == 2, "네 칸에 하나씩, 둘은 남는다");
        IItemHandler bottom = handler(helper, pos, Direction.DOWN);
        helper.assertTrue(extractAny(bottom).isEmpty(), "덜 마른 것은 빠지지 않는다");

        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(pos);
        for (int i = 0; i < 2000; i++) {
            DryingRackBlockEntity.serverTick(level, abs, level.getBlockState(abs), rack);
        }
        int dried = 0;
        for (ItemStack taken = extractAny(bottom); !taken.isEmpty(); taken = extractAny(bottom)) {
            helper.assertTrue(taken.is(Items.DRIED_KELP), "마른 미역만: " + taken);
            dried += taken.getCount();
        }
        helper.assertTrue(dried == 4, "마른 미역 넷: " + dried);
        helper.succeed();
    }
}
