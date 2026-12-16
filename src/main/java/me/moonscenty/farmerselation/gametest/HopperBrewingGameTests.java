package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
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
 * 양조 장비 호퍼 자동화: 발효통은 부은 병의 빈 병을 모아 두었다가 발효가 끝난 와인을 그 병에 따라 낸다.
 * 숙성통은 와인을 붓기만 하고 빈 병만 내준다. 병 수는 늘지도 줄지도 않는다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HopperBrewingGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final BlockPos BELOW = POS.below();
    private static final BlockPos CHEST = BELOW.east();

    private HopperBrewingGameTests() {
    }

    private static ItemStack juice(int count) {
        return GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.RED_GRAPE.get()).copyWithCount(count);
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

    private static IItemHandler handler(GameTestHelper helper, Direction side) {
        return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(POS), side);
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

    /** 발효를 기다리지 않도록 진행도를 끝 직전으로 옮긴다. */
    private static void nearlyDone(GameTestHelper helper, FermentationVatBlockEntity vat) {
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag = vat.saveWithoutMetadata(registries);
        tag.putInt("progress", FermentingRecipe.DEFAULT_PROCESSING_TIME - 5);
        vat.loadWithComponents(tag, registries);
    }

    /** 위 호퍼가 주스 두 병과 효모를 넣고, 발효가 끝나면 아래 호퍼가 와인 두 병을 상자로 옮긴다. 빈 병은 남지도 모자라지도 않는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void vatFermentsBetweenHoppers(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        helper.setBlock(CHEST, Blocks.CHEST);
        hopper(helper, BELOW, Direction.EAST);
        hopper(helper, POS.above(), Direction.DOWN, juice(2), new ItemStack(ModItems.YEAST.get()));
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        Container chest = (Container) helper.getBlockEntity(CHEST);

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(vat.getLiquid().getCount() == 2 && !vat.getStarter().isEmpty(),
                        "주스 둘과 효모가 들어간다"))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(vat.getLiquid().is(ModItems.GRAPE_JUICE.get()) && vat.getLiquid().getCount() == 2,
                            "발효 중인 주스는 아래로 빠지지 않는다");
                    helper.assertTrue(vat.getEmptyBottles() == 2, "부은 병의 빈 병 둘이 모였다");
                    nearlyDone(helper, vat);
                })
                .thenWaitUntil(() -> helper.assertTrue(count(chest, ModItems.YOUNG_WINE.get()) == 2,
                        "와인 둘: " + count(chest, ModItems.YOUNG_WINE.get())))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(vat.getLiquid().isEmpty() && vat.getEmptyBottles() == 0, "통이 비었다");
                    helper.assertTrue(count(chest, Items.GLASS_BOTTLE) == 0, "빈 병은 와인에 다 쓰였다");
                })
                .thenSucceed();
    }

    /** 발효통의 면 규칙: 아무거나 안 들어가고, 효모를 기다리는 주스도 빠지지 않는다. 다 된 와인도 빈 병이 있어야 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void vatSideRules(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        IItemHandler top = handler(helper, Direction.UP);
        IItemHandler bottom = handler(helper, Direction.DOWN);

        helper.assertTrue(insert(top, new ItemStack(Items.DIRT)).getCount() == 1, "흙은 안 들어간다");
        helper.assertTrue(insert(bottom, juice(1)).getCount() == 1, "아래로는 넣지 못한다");
        helper.assertTrue(insert(top, juice(1)).isEmpty(), "주스를 붓는다");
        helper.assertTrue(extractAny(bottom).isEmpty(), "효모를 기다리는 주스는 빠지지 않는다");
        helper.assertTrue(vat.getEmptyBottles() == 1 && vat.getLiquid().getCount() == 1, "주스 하나, 빈 병 하나");
        helper.assertTrue(extractAny(top).isEmpty(), "위로는 꺼내지 못한다");

        // 다 된 와인을 손으로 부어 둔 통: 빈 병이 없으면 못 나오고, 옆으로 빈 병을 넣으면 나온다.
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity fresh = helper.getBlockEntity(POS);
        fresh.pour(GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), ModItems.RED_GRAPE.get()));
        IItemHandler down = handler(helper, Direction.DOWN);
        helper.assertTrue(extractAny(down).isEmpty(), "빈 병이 없으면 따르지 못한다");
        helper.assertTrue(insert(handler(helper, Direction.NORTH), new ItemStack(Items.GLASS_BOTTLE)).isEmpty(), "옆으로 빈 병");
        ItemStack wine = extractAny(down);
        helper.assertTrue(wine.is(ModItems.YOUNG_WINE.get()) && wine.getCount() == 1, "와인 한 병: " + wine);
        helper.assertTrue(fresh.getLiquid().isEmpty() && fresh.getEmptyBottles() == 0, "통도 빈 병 칸도 비었다");
        helper.succeed();
    }

    /** 숙성통: 위 호퍼가 와인을 붓고 빈 병은 아래 상자로 나온다. 와인은 호퍼로 빠지지 않고 통에서 익는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void agingBarrelOnlyTakesWine(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        helper.setBlock(CHEST, Blocks.CHEST);
        hopper(helper, BELOW, Direction.EAST);
        hopper(helper, POS.above(), Direction.DOWN, new ItemStack(Items.DIRT),
                GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), ModItems.RED_GRAPE.get()).copyWithCount(2));
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        Container chest = (Container) helper.getBlockEntity(CHEST);
        Container top = (Container) helper.getBlockEntity(POS.above());

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(count(chest, Items.GLASS_BOTTLE) == 2,
                        "빈 병 둘이 나온다: " + count(chest, Items.GLASS_BOTTLE)))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(barrel.getBottles() == 2, "와인 둘은 통에 남는다: " + barrel.getBottles());
                    helper.assertTrue(count(chest, ModItems.YOUNG_WINE.get()) == 0, "와인은 빠지지 않는다");
                    helper.assertTrue(count(top, Items.DIRT) == 1, "흙은 들어가지 않는다");
                    helper.assertTrue(barrel.getEmptyBottles() == 0, "빈 병 칸이 비었다");
                })
                .thenSucceed();
    }
}
