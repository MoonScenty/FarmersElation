package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FertilizerSpreaderBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.block.entity.FertilizerSpreaderBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 비료 살포기: 둘레 작물에 맞는 비료만 뿌리고, 레드스톤으로 멈추며, 우클릭·호퍼로 채운다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FertilizerSpreaderGameTests {
    private static final BlockPos SPREADER = new BlockPos(0, 2, 0);
    private static final BlockPos WHEAT = new BlockPos(2, 2, 2);

    private FertilizerSpreaderGameTests() {
    }

    private static FertilizerSpreaderBlockEntity spreader(GameTestHelper helper, BlockPos pos, ItemStack fertilizer) {
        helper.setBlock(pos, ModBlocks.FERTILIZER_SPREADER.get());
        FertilizerSpreaderBlockEntity spreader = (FertilizerSpreaderBlockEntity) helper.getBlockEntity(pos);
        if (!fertilizer.isEmpty()) {
            spreader.insert(fertilizer);
        }
        return spreader;
    }

    private static void wheat(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos.below(), Blocks.FARMLAND);
        helper.setBlock(pos, Blocks.WHEAT);
    }

    private static int wheatAge(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(CropBlock.AGE);
    }

    /** 뼛가루를 넣으면 2초마다 둘레의 밀에 하나씩 뿌려 키운다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void spreaderBonemealsNearbyCrops(GameTestHelper helper) {
        wheat(helper, WHEAT);
        FertilizerSpreaderBlockEntity spreader = spreader(helper, SPREADER, new ItemStack(Items.BONE_MEAL, 5));
        helper.succeedWhen(() -> {
            helper.assertTrue(wheatAge(helper, WHEAT) > 0, "밀이 자랐다");
            helper.assertTrue(spreader.getContents().getCount() < 5, "뼛가루를 썼다");
        });
    }

    /** 마그마 비료는 네더 작물(온실 유리 밑 화염고추)만 키우고 밀에는 뿌리지 않는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void spreaderUsesDimensionFertilizerOnlyOnItsCrops(GameTestHelper helper) {
        BlockPos soil = new BlockPos(2, 1, 2);
        helper.setBlock(soil, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(soil.above(), ModBlocks.FLAME_PEPPER_CROP.get());
        helper.setBlock(soil.above(2), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        BlockPos wheat = new BlockPos(0, 2, 4);
        wheat(helper, wheat);
        spreader(helper, new BlockPos(4, 2, 0), new ItemStack(ModItems.MAGMA_FERTILIZER.get(), 5));
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getBlockState(soil.above()).getValue(FourStageCropBlock.AGE) > 0, "화염고추가 자랐다");
            helper.assertTrue(wheatAge(helper, wheat) == 0, "밀에는 뿌리지 않는다");
        });
    }

    /** 레드스톤 신호를 받으면 뿌리지 않는다. 다 자란 작물이나 맞는 작물이 없으면 비료를 쓰지 않는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void spreaderStopsWhenPoweredOrNothingToGrow(GameTestHelper helper) {
        wheat(helper, WHEAT);
        FertilizerSpreaderBlockEntity powered = spreader(helper, SPREADER, new ItemStack(Items.BONE_MEAL, 5));
        helper.setBlock(SPREADER.above(), Blocks.REDSTONE_BLOCK);
        BlockPos idlePos = new BlockPos(4, 2, 4);
        FertilizerSpreaderBlockEntity idle = spreader(helper, idlePos, new ItemStack(ModItems.VOID_FERTILIZER.get(), 5));
        helper.startSequence()
                .thenExecuteAfter(100, () -> {
                    helper.assertTrue(wheatAge(helper, WHEAT) == 0 && powered.getContents().getCount() == 5, "신호를 받으면 멈춘다");
                    helper.assertTrue(idle.getContents().getCount() == 5, "들을 작물이 없으면 쓰지 않는다");
                })
                .thenSucceed();
    }

    /** 우클릭으로 넣고 빈손으로 꺼낸다. 한 가지 비료만 64개까지, 통 모습은 양에 따라 3단계. 부수면 든 비료가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void spreaderFillsByHandAndDropsContents(GameTestHelper helper) {
        FertilizerSpreaderBlockEntity spreader = spreader(helper, SPREADER, ItemStack.EMPTY);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 30));
        helper.useBlock(SPREADER, player);
        helper.assertTrue(spreader.getContents().getCount() == 30 && player.getMainHandItem().isEmpty(), "서른 개를 넣었다");
        helper.assertBlockProperty(SPREADER, FertilizerSpreaderBlock.FILL, FertilizerSpreaderBlock.Fill.BONE_MEAL);
        helper.assertBlockProperty(SPREADER, FertilizerSpreaderBlock.LEVEL, 2);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MAGMA_FERTILIZER.get(), 4));
        helper.useBlock(SPREADER, player);
        helper.assertTrue(spreader.getContents().is(Items.BONE_MEAL) && player.getMainHandItem().getCount() == 4,
                "다른 비료는 섞지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        helper.useBlock(SPREADER, player);
        helper.assertTrue(spreader.getContents().getCount() == 30, "다른 물건을 들고 누르면 꺼내지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BONE_MEAL, 64));
        helper.useBlock(SPREADER, player);
        helper.assertTrue(spreader.getContents().getCount() == 64 && player.getMainHandItem().getCount() == 30, "64개까지");
        helper.assertBlockProperty(SPREADER, FertilizerSpreaderBlock.LEVEL, 3);

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(SPREADER, player);
        helper.assertTrue(spreader.getContents().isEmpty(), "빈손으로 모두 꺼냈다");
        helper.assertBlockProperty(SPREADER, FertilizerSpreaderBlock.FILL, FertilizerSpreaderBlock.Fill.NONE);

        spreader.insert(new ItemStack(ModItems.VOID_FERTILIZER.get(), 10));
        helper.destroyBlock(SPREADER);
        helper.assertTrue(helper.getEntities(EntityType.ITEM, SPREADER, 2.0).stream()
                .anyMatch(e -> e.getItem().is(ModItems.VOID_FERTILIZER.get()) && e.getItem().getCount() == 10), "든 비료가 나온다");
        helper.succeed();
    }

    /** 위의 호퍼가 비료를 채운다. 아래에서는 넣지도 꺼내지도 못한다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void hopperFillsSpreader(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        FertilizerSpreaderBlockEntity spreader = spreader(helper, pos, ItemStack.EMPTY);
        helper.setBlock(pos.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        ((HopperBlockEntity) helper.getBlockEntity(pos.above())).setItem(0, new ItemStack(Items.BONE_MEAL, 4));
        var below = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.DOWN);
        helper.assertTrue(below != null && below.insertItem(0, new ItemStack(Items.BONE_MEAL), true).getCount() == 1,
                "아래로는 넣지 못한다");
        helper.succeedWhen(() -> {
            helper.assertTrue(spreader.getContents().getCount() == 4, "호퍼가 네 개를 채웠다: " + spreader.getContents());
            helper.assertTrue(below.extractItem(0, 1, true).isEmpty(), "꺼내지 못한다");
        });
    }
}
