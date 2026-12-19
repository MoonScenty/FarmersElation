package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.ScarecrowBlock;
import me.moonscenty.farmerselation.block.SprinklerBlock;
import me.moonscenty.farmerselation.block.entity.SprinklerBlockEntity;
import me.moonscenty.farmerselation.item.FertilizerPouchItem;
import me.moonscenty.farmerselation.item.PouchContents;
import me.moonscenty.farmerselation.item.SeedPouchItem;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 농사 도구: 스프링클러, 허수아비, 종자 주머니. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FarmToolGameTests {
    private FarmToolGameTests() {
    }

    private static int moisture(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(FarmBlock.MOISTURE);
    }

    /** 물 양동이로 채우면 둘레의 마른 경작지를 적시고, 빈 양동이로 물을 뜨면 멈춘다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void sprinklerWetsFarmland(GameTestHelper helper) {
        BlockPos sprinkler = new BlockPos(2, 2, 2);
        BlockPos soil = new BlockPos(0, 1, 4);
        helper.setBlock(sprinkler, ModBlocks.SPRINKLER.get());
        helper.setBlock(soil, Blocks.FARMLAND);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.startSequence()
                .thenExecuteAfter(SprinklerBlockEntity.INTERVAL + 5, () -> {
                    helper.assertTrue(moisture(helper, soil) == 0, "빈 스프링클러는 적시지 않는다");
                    helper.useBlock(sprinkler, player);
                    helper.assertBlockProperty(sprinkler, SprinklerBlock.FILLED, true);
                    helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "빈 양동이가 남는다");
                })
                .thenExecuteAfter(SprinklerBlockEntity.INTERVAL + 5, () -> {
                    helper.assertTrue(moisture(helper, soil) == FarmBlock.MAX_MOISTURE, "경작지가 젖었다");
                    helper.assertTrue(FarmlandWaterManager.hasBlockWaterTicket(helper.getLevel(), helper.absolutePos(soil)), "물 범위가 걸렸다");
                    helper.useBlock(sprinkler, player);
                    helper.assertBlockProperty(sprinkler, SprinklerBlock.FILLED, false);
                    helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "물을 도로 떴다");
                })
                .thenExecuteAfter(SprinklerBlockEntity.INTERVAL + 5, () -> helper.assertFalse(
                        FarmlandWaterManager.hasBlockWaterTicket(helper.getLevel(), helper.absolutePos(soil)), "물 범위가 풀렸다"))
                .thenSucceed();
    }

    /** 레드스톤 신호를 받으면 멈추고, 부수면 물 범위가 바로 풀린다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void sprinklerStopsWhenPoweredOrBroken(GameTestHelper helper) {
        BlockPos powered = new BlockPos(0, 2, 0);
        BlockPos soil = new BlockPos(2, 1, 2);
        helper.setBlock(soil, Blocks.FARMLAND);
        helper.setBlock(powered.above(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(powered, ModBlocks.SPRINKLER.get().defaultBlockState().setValue(SprinklerBlock.FILLED, true));
        helper.startSequence()
                .thenExecuteAfter(SprinklerBlockEntity.INTERVAL + 5, () -> {
                    helper.assertTrue(moisture(helper, soil) == 0, "신호를 받으면 멈춘다");
                    helper.setBlock(powered.above(), Blocks.AIR);
                })
                .thenExecuteAfter(SprinklerBlockEntity.INTERVAL + 5, () -> {
                    helper.assertTrue(moisture(helper, soil) == FarmBlock.MAX_MOISTURE, "신호가 끊기면 다시 돈다");
                    helper.setBlock(powered, Blocks.AIR);
                    helper.assertFalse(FarmlandWaterManager.hasBlockWaterTicket(helper.getLevel(), helper.absolutePos(soil)), "부수면 물 범위가 풀린다");
                })
                .thenSucceed();
    }

    /** 허수아비는 경작지 위에도 서고, 둘레의 밭은 밟혀도 흙이 되지 않는다. 치우면 원래대로 밟힌다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 100)
    public static void scarecrowStopsTrampling(GameTestHelper helper) {
        BlockPos stand = new BlockPos(0, 2, 0);
        BlockPos soil = new BlockPos(3, 1, 3);
        helper.setBlock(stand.below(), Blocks.FARMLAND);
        helper.setBlock(soil, Blocks.FARMLAND);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(ModItems.SCARECROW.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.placeAt(player, stack, stand.below(), Direction.UP);
        helper.assertBlockProperty(stand, ScarecrowBlock.HALF, DoubleBlockHalf.LOWER);
        helper.assertBlockProperty(stand.above(), ScarecrowBlock.HALF, DoubleBlockHalf.UPPER);
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, soil.above());
        helper.startSequence()
                .thenExecuteAfter(5, () -> {
                    helper.assertBlockPresent(Blocks.FARMLAND, stand.below());
                    trample(helper, soil, cow);
                    helper.assertBlockPresent(Blocks.FARMLAND, soil);
                    helper.getLevel().destroyBlock(helper.absolutePos(stand.above()), true);
                    helper.assertBlockNotPresent(ModBlocks.SCARECROW.get(), stand);
                    helper.assertItemEntityCountIs(ModItems.SCARECROW.get(), stand, 3.0, 1);
                    trample(helper, soil, cow);
                    helper.assertBlockPresent(Blocks.DIRT, soil);
                })
                .thenSucceed();
    }

    /** 아주 높은 데서 떨어진 것처럼 밟는다 (바닐라 확률을 늘 넘는 높이). */
    private static void trample(GameTestHelper helper, BlockPos soil, net.minecraft.world.entity.Entity entity) {
        BlockPos pos = helper.absolutePos(soil);
        var state = helper.getLevel().getBlockState(pos);
        state.getBlock().fallOn(helper.getLevel(), state, pos, entity, 10.0F);
    }

    /** 허수아비 둘레에서는 토끼와 여우가 작물을 먹지 못한다. 다른 몹(주민)은 그대로다. */
    @GameTest(template = "empty_5x4x5")
    public static void scarecrowKeepsRabbitsAndFoxesOff(GameTestHelper helper) {
        BlockPos stand = new BlockPos(0, 2, 0);
        BlockPos spot = new BlockPos(3, 2, 3);
        helper.setBlock(stand, ModBlocks.SCARECROW.get());
        var level = helper.getLevel();
        helper.assertTrue(ScarecrowBlock.guards(level, helper.absolutePos(spot), 0), "허수아비를 찾는다");
        helper.assertFalse(ScarecrowBlock.guards(level, helper.absolutePos(stand.offset(0, ScarecrowBlock.HEIGHT + 1, 0)), 0), "높은 곳은 지키지 않는다");
        helper.assertFalse(EventHooks.canEntityGrief(level, helper.spawnWithNoFreeWill(EntityType.RABBIT, spot)), "토끼");
        helper.assertFalse(EventHooks.canEntityGrief(level, helper.spawnWithNoFreeWill(EntityType.FOX, spot)), "여우");
        helper.assertTrue(EventHooks.canEntityGrief(level, helper.spawnWithNoFreeWill(EntityType.VILLAGER, spot)), "주민");
        helper.succeed();
    }

    /** 종자 주머니는 누른 칸 둘레 3×3의 빈 경작지에 심고, 심은 만큼만 씨앗을 쓴다. */
    @GameTest(template = "empty_5x4x5")
    public static void seedPouchPlantsArea(GameTestHelper helper) {
        BlockPos center = new BlockPos(2, 1, 2);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            helper.setBlock(pos, Blocks.FARMLAND);
        }
        helper.setBlock(center.east(), Blocks.STONE);
        helper.setBlock(center.west().above(), Blocks.CARROTS);
        ItemStack pouch = new ItemStack(ModItems.SEED_POUCH.get());
        // 감자는 먹을 것이기도 하다: 심지 못하는 칸에서 먹기로 넘어가면 안 된다.
        SeedPouchItem.insert(pouch, new ItemStack(Items.POTATO, 20));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
        BlockPos at = helper.absolutePos(center);
        pouch.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        int planted = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 1, -1), center.offset(1, 1, 1))) {
            planted += helper.getBlockState(pos).is(Blocks.POTATOES) ? 1 : 0;
        }
        helper.assertTrue(planted == 7, "돌과 당근 자리를 뺀 일곱 칸: " + planted);
        helper.assertBlockPresent(Blocks.CARROTS, center.west().above());
        helper.assertTrue(new PouchContents(Items.POTATO, 13).equals(SeedPouchItem.contents(pouch)), "일곱 개를 썼다");
        helper.assertFalse(player.isUsingItem(), "먹지 않는다");
        helper.succeed();
    }

    /** 씨앗 한 가지만 256개까지 담고, 웅크리고 쓰면 인벤토리의 같은 씨앗을 쓸어 담는다. 묶음으로 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void seedPouchHoldsOneKind(GameTestHelper helper) {
        for (var seed : new net.minecraft.world.level.ItemLike[] {Items.WHEAT_SEEDS, Items.PUMPKIN_SEEDS, Items.NETHER_WART, Items.TORCHFLOWER_SEEDS,
                ModItems.EGGPLANT_SEEDS.get(), ModItems.CORN_KERNELS.get(), ModItems.PEANUT.get(),
                vectorwing.farmersdelight.common.registry.ModItems.TOMATO_SEEDS.get(), vectorwing.farmersdelight.common.registry.ModItems.ONION.get()}) {
            helper.assertTrue(SeedPouchItem.isSeed(new ItemStack(seed)), "씨앗: " + seed);
        }
        helper.assertFalse(SeedPouchItem.isSeed(new ItemStack(Items.WHEAT)) || SeedPouchItem.isSeed(new ItemStack(Items.OAK_SAPLING)), "씨앗이 아닌 것");
        ItemStack pouch = new ItemStack(ModItems.SEED_POUCH.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
        for (int slot = 10; slot < 15; slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.WHEAT_SEEDS, 64));
        }
        player.getInventory().setItem(20, new ItemStack(Items.BEETROOT_SEEDS, 5));
        pouch.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(SeedPouchItem.contents(pouch) == null, "웅크리지 않으면 담지 않는다");
        player.setShiftKeyDown(true);
        pouch.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(new PouchContents(Items.WHEAT_SEEDS, SeedPouchItem.CAPACITY).equals(SeedPouchItem.contents(pouch)), "256개까지");
        helper.assertTrue(player.getInventory().countItem(Items.WHEAT_SEEDS) == 64, "넘친 한 묶음은 남는다");
        helper.assertTrue(player.getInventory().countItem(Items.BEETROOT_SEEDS) == 5, "다른 씨앗은 그대로");
        ItemStack out = SeedPouchItem.takeStack(pouch);
        helper.assertTrue(out.is(Items.WHEAT_SEEDS) && out.getCount() == 64, "한 묶음 꺼내기");
        helper.assertTrue(SeedPouchItem.contents(pouch).count() == 192, "남은 개수");
        helper.succeed();
    }

    /** 비료 한 가지만 담는다. 밭을 누르면 3×3의 덜 자란 작물마다 하나씩 뿌리고, 다 자란 작물과 풀에는 쓰지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void fertilizerPouchSpreadsOverCrops(GameTestHelper helper) {
        BlockPos center = new BlockPos(2, 1, 2);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
            helper.setBlock(pos, Blocks.FARMLAND);
            helper.setBlock(pos.above(), Blocks.WHEAT);
        }
        helper.setBlock(center.west().above(), ((net.minecraft.world.level.block.CropBlock) Blocks.WHEAT).getStateForAge(7));
        helper.setBlock(center.east(), Blocks.GRASS_BLOCK);
        helper.setBlock(center.east().above(), Blocks.SHORT_GRASS);
        ItemStack pouch = new ItemStack(ModItems.FERTILIZER_POUCH.get());
        helper.assertTrue(FertilizerPouchItem.insert(pouch, new ItemStack(Items.WHEAT_SEEDS)) == 0, "씨앗은 담지 않는다");
        helper.assertTrue(FertilizerPouchItem.insert(pouch, new ItemStack(Items.BONE_MEAL, 20)) == 20, "뼛가루 스무 개");
        helper.assertTrue(FertilizerPouchItem.insert(pouch, new ItemStack(ModItems.MAGMA_FERTILIZER.get())) == 0, "다른 비료는 섞지 않는다");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
        BlockPos at = helper.absolutePos(center);
        pouch.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        int grown = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 1, -2), center.offset(2, 1, 2))) {
            var state = helper.getBlockState(pos);
            boolean near = Math.abs(pos.getX() - 2) <= 1 && Math.abs(pos.getZ() - 2) <= 1;
            if (state.is(Blocks.WHEAT) && state.getValue(net.minecraft.world.level.block.CropBlock.AGE) > 0 && !pos.equals(center.west().above())) {
                helper.assertTrue(near, "둘레 밖은 자라지 않는다: " + pos);
                grown++;
            }
        }
        helper.assertTrue(grown == 7, "다 자란 밀과 풀을 뺀 일곱 칸: " + grown);
        helper.assertTrue(new PouchContents(Items.BONE_MEAL, 13).equals(FertilizerPouchItem.contents(pouch)), "일곱 개를 썼다: " + FertilizerPouchItem.contents(pouch));
        helper.succeed();
    }

    /** 웅크리고 쓰면 비료를 쓸어 담고, 살포기를 누르면 64개까지 채운다. 다른 비료가 든 살포기에는 넣지 않는다. 차원 비료는 그 차원 작물에만 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void fertilizerPouchFillsSpreaderAndFeedsDimensionCrops(GameTestHelper helper) {
        BlockPos spreaderPos = new BlockPos(0, 1, 0);
        helper.setBlock(spreaderPos, ModBlocks.FERTILIZER_SPREADER.get());
        me.moonscenty.farmerselation.block.entity.FertilizerSpreaderBlockEntity spreader = helper.getBlockEntity(spreaderPos);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack pouch = new ItemStack(ModItems.FERTILIZER_POUCH.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
        player.getInventory().setItem(10, new ItemStack(ModItems.MAGMA_FERTILIZER.get(), 64));
        player.getInventory().setItem(11, new ItemStack(ModItems.MAGMA_FERTILIZER.get(), 30));
        player.getInventory().setItem(12, new ItemStack(Items.BONE_MEAL, 5));
        player.setShiftKeyDown(true);
        pouch.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        helper.assertTrue(new PouchContents(ModItems.MAGMA_FERTILIZER.get(), 94).equals(FertilizerPouchItem.contents(pouch)), "마그마 비료만 쓸어 담는다");
        helper.useBlock(spreaderPos, player);
        helper.assertTrue(spreader.getContents().getCount() == 64 && FertilizerPouchItem.contents(pouch).count() == 30, "살포기를 채운다");
        helper.useBlock(spreaderPos, player);
        helper.assertTrue(FertilizerPouchItem.contents(pouch).count() == 30 && spreader.getContents().getCount() == 64, "가득 차면 그대로");
        spreader.takeAll();
        spreader.insert(new ItemStack(Items.BONE_MEAL, 3));
        helper.useBlock(spreaderPos, player);
        helper.assertTrue(spreader.getContents().is(Items.BONE_MEAL) && spreader.getContents().getCount() == 3, "다른 비료와 섞지 않는다");

        BlockPos soil = new BlockPos(3, 1, 3);
        helper.setBlock(soil, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(me.moonscenty.farmerselation.block.VolcanicSoilBlock.HEAT,
                me.moonscenty.farmerselation.block.VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(soil.above(), ModBlocks.FLAME_PEPPER_CROP.get());
        helper.setBlock(soil.above(2), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(soil.west(), Blocks.FARMLAND);
        helper.setBlock(soil.west().above(), Blocks.WHEAT);
        helper.useBlock(soil.above(), player);
        helper.assertTrue(helper.getBlockState(soil.above()).getValue(me.moonscenty.farmerselation.block.FourStageCropBlock.AGE) > 0, "화염고추가 자란다");
        helper.assertTrue(helper.getBlockState(soil.west().above()).getValue(net.minecraft.world.level.block.CropBlock.AGE) == 0, "밀에는 듣지 않는다");
        helper.assertTrue(FertilizerPouchItem.contents(pouch).count() == 29, "하나만 썼다: " + FertilizerPouchItem.contents(pouch));

        ItemStack canvas = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.CANVAS.get());
        ItemStack none = ItemStack.EMPTY;
        var grid = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(none, new ItemStack(Items.STRING), none,
                canvas, new ItemStack(Items.BONE), canvas, none, canvas, none));
        helper.assertTrue(helper.getLevel().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, helper.getLevel())
                .orElseThrow().value().assemble(grid, helper.getLevel().registryAccess()).is(ModItems.FERTILIZER_POUCH.get()), "제작");
        helper.succeed();
    }
}
