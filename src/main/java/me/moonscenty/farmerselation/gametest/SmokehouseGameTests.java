package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.SmokehouseBlockEntity;
import me.moonscenty.farmerselation.recipe.SmokehouseRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 훈연실: 바로 아래 모닥불이 타는 동안만 매단 고기·생선을 훈연한다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SmokehouseGameTests {
    private static final BlockPos FIRE = new BlockPos(2, 1, 2);
    private static final BlockPos SMOKEHOUSE = FIRE.above();
    private static final int TIME = SmokehouseRecipe.DEFAULT_PROCESSING_TIME;

    private SmokehouseGameTests() {
    }

    /** 꺼진 모닥불 위에서는 훈연하지 않는다. 불을 붙이면 2분 뒤 연어가 훈제 연어가 되고, 빈손으로 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void smokesOnlyOverLitCampfire(GameTestHelper helper) {
        helper.setBlock(FIRE, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        helper.setBlock(SMOKEHOUSE, ModBlocks.SMOKEHOUSE.get());
        SmokehouseBlockEntity smokehouse = smokehouse(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SALMON, 2));
        helper.useBlock(SMOKEHOUSE, player);
        helper.assertTrue(smokehouse.getItem(0).is(Items.SALMON), "갈고리에 연어가 걸린다");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "하나만 건다");
        tick(helper, smokehouse, TIME);
        helper.assertTrue(smokehouse.getItem(0).is(Items.SALMON), "불이 없으면 훈연하지 않는다");

        helper.setBlock(FIRE, Blocks.CAMPFIRE.defaultBlockState());
        tick(helper, smokehouse, TIME - 1);
        helper.assertTrue(smokehouse.getItem(0).is(Items.SALMON), "아직 훈연 중");
        tick(helper, smokehouse, 1);
        helper.assertTrue(smokehouse.getItem(0).is(ModItems.SMOKED_SALMON.get()), "훈제 연어: " + smokehouse.getItem(0));

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(SMOKEHOUSE, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.SMOKED_SALMON.get()) == 1, "빈손으로 꺼낸다");
        helper.succeed();
    }

    /** 닭고기·소고기·FD 햄도 훈연되고, 영혼 모닥불 위에서도 된다. 훈연할 수 없는 것은 걸리지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void smokesMeatsAndFarmersDelightHam(GameTestHelper helper) {
        helper.setBlock(FIRE, Blocks.SOUL_CAMPFIRE);
        helper.setBlock(SMOKEHOUSE, ModBlocks.SMOKEHOUSE.get());
        SmokehouseBlockEntity smokehouse = smokehouse(helper);
        helper.assertFalse(smokehouse.hang(new ItemStack(Items.BREAD)), "빵은 걸리지 않는다");
        smokehouse.hang(new ItemStack(Items.CHICKEN));
        smokehouse.hang(new ItemStack(Items.BEEF));
        smokehouse.hang(new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.HAM.get()));
        tick(helper, smokehouse, TIME);
        helper.assertTrue(smokehouse.getItem(0).is(ModItems.SMOKED_CHICKEN.get()), "훈제 닭: " + smokehouse.getItem(0));
        helper.assertTrue(smokehouse.getItem(1).is(ModItems.SMOKED_BEEF.get()), "훈제 소고기: " + smokehouse.getItem(1));
        helper.assertTrue(smokehouse.getItem(2).is(vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get()),
                "훈제 햄: " + smokehouse.getItem(2));
        helper.succeed();
    }

    /** 호퍼: 위·옆으로 재료를 걸고, 옆으로는 다 훈연된 것만 빠진다. 아래(모닥불 자리)는 열리지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void smokehouseWorksWithHoppers(GameTestHelper helper) {
        helper.setBlock(FIRE, Blocks.CAMPFIRE);
        helper.setBlock(SMOKEHOUSE, ModBlocks.SMOKEHOUSE.get());
        SmokehouseBlockEntity smokehouse = smokehouse(helper);
        IItemHandler top = smokehouse.automation(Direction.UP);
        IItemHandler side = smokehouse.automation(Direction.EAST);
        helper.assertTrue(smokehouse.automation(Direction.DOWN) == null, "아래는 열리지 않는다");
        helper.assertTrue(top.insertItem(0, new ItemStack(Items.BEEF, 3), false).getCount() == 2, "갈고리마다 하나씩");
        helper.assertTrue(side.insertItem(1, new ItemStack(Items.CHICKEN), false).isEmpty(), "옆에서도 건다");
        helper.assertTrue(top.extractItem(0, 1, false).isEmpty(), "위로는 꺼내지 않는다");
        helper.assertTrue(side.extractItem(0, 1, false).isEmpty(), "덜 된 것은 빠지지 않는다");
        tick(helper, smokehouse, TIME);
        ItemStack out = side.extractItem(0, 1, false);
        helper.assertTrue(out.is(ModItems.SMOKED_BEEF.get()), "훈제 소고기: " + out);
        helper.succeed();
    }

    private static SmokehouseBlockEntity smokehouse(GameTestHelper helper) {
        return (SmokehouseBlockEntity) helper.getBlockEntity(SMOKEHOUSE);
    }

    private static void tick(GameTestHelper helper, SmokehouseBlockEntity smokehouse, int ticks) {
        BlockPos pos = helper.absolutePos(SMOKEHOUSE);
        for (int i = 0; i < ticks; i++) {
            SmokehouseBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), smokehouse);
        }
    }
}
