package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EnderHiveBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 엔더 벌통 (설계 문서 7.4 별빛 꿀): 엔드에만 놓고, 5분마다 꿀 한 병 분량이 차 네 병 분량까지 담긴다.
 * 선반에 건 유리병에 꿀이 알아서 담기고, 우클릭으로만 걸고 꺼낸다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EnderHiveGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private EnderHiveGameTests() {
    }

    private static BlockState hive(int honey, int bottles, int filled) {
        return ModBlocks.ENDER_HIVE.get().defaultBlockState().setValue(EnderHiveBlock.HONEY, honey)
                .setValue(EnderHiveBlock.BOTTLES, bottles).setValue(EnderHiveBlock.FILLED, filled);
    }

    private static void click(GameTestHelper helper, Player player) {
        BlockPos abs = helper.absolutePos(POS);
        helper.useBlock(POS, player, new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0, -0.5), Direction.NORTH, abs, false));
    }

    private static void assertHive(GameTestHelper helper, int honey, int bottles, int filled) {
        helper.assertBlockProperty(POS, EnderHiveBlock.HONEY, honey);
        helper.assertBlockProperty(POS, EnderHiveBlock.BOTTLES, bottles);
        helper.assertBlockProperty(POS, EnderHiveBlock.FILLED, filled);
    }

    /** 엔드가 아니면 놓이지 않는다 (게임 테스트는 오버월드에서 돈다). 엔드에서는 놓인다. */
    @GameTest(template = "empty_5x4x5")
    public static void enderHiveOnlyPlacesInTheEnd(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertFalse(EnderHiveBlock.canPlaceIn(level), "오버월드에는 놓이면 안 된다");
        ServerLevel end = level.getServer().getLevel(Level.END);
        helper.assertTrue(end == null || EnderHiveBlock.canPlaceIn(end), "엔드에는 놓인다");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ENDER_HIVE.get()));
        BlockPos floor = helper.absolutePos(POS.below());
        helper.setBlock(POS.below(), Blocks.END_STONE);
        helper.useBlock(POS.below(), player, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
        helper.assertBlockNotPresent(ModBlocks.ENDER_HIVE.get(), POS);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "벌통이 쓰이면 안 된다");
        helper.succeed();
    }

    /** 놓으면 5분 뒤 예약 틱이 잡히고, 틱마다 꿀 한 병 분량이 차 네 병 분량에서 멈춘다. 비교기는 담긴 양을 낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void enderHiveFillsEveryFiveMinutesUpToFour(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS, hive(0, 0, 0));
        helper.assertTrue(level.getBlockTicks().hasScheduledTick(abs, ModBlocks.ENDER_HIVE.get()), "생산 틱이 잡혀야 한다");
        helper.assertTrue(EnderHiveBlock.productionTicks(level) == 6000, "5분");
        for (int i = 1; i <= 5; i++) {
            level.getBlockState(abs).tick(level, abs, level.random);
            helper.assertBlockProperty(POS, EnderHiveBlock.HONEY, Math.min(i, EnderHiveBlock.MAX));
        }
        helper.assertTrue(level.getBlockState(abs).getAnalogOutputSignal(level, abs) == 15, "가득 차면 비교기 15");
        helper.succeed();
    }

    /**
     * 유리병을 걸면 꿀이 있는 만큼 바로 담기고, 없으면 꿀이 찰 때 담긴다. 선반은 네 칸이고, 다 차면 병을 들고 눌러도 꺼낸다.
     * 빈손으로 누르면 별빛 꿀을 모두 꺼내고, 그다음엔 빈 병을 돌려받는다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void bottlesFillAndComeOutByHand(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS, hive(2, 0, 0));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 5));
        click(helper, player);
        assertHive(helper, 1, 0, 1);
        click(helper, player);
        assertHive(helper, 0, 0, 2);
        click(helper, player);
        click(helper, player);
        assertHive(helper, 0, 2, 2);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "병 넷이 걸린다");

        // 선반이 다 찼으니 병을 들고 눌러도 별빛 꿀을 꺼낸다.
        click(helper, player);
        assertHive(helper, 0, 2, 0);
        helper.assertTrue(player.getInventory().countItem(ModItems.STARLIGHT_HONEY_BOTTLE.get()) == 2, "별빛 꿀 2병");

        // 꿀이 차면 걸린 빈 병에 알아서 담긴다.
        level.getBlockState(abs).tick(level, abs, level.random);
        assertHive(helper, 0, 1, 1);

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        click(helper, player);
        assertHive(helper, 0, 1, 0);
        helper.assertTrue(player.getInventory().countItem(ModItems.STARLIGHT_HONEY_BOTTLE.get()) == 3, "별빛 꿀 3병");
        int bottlesBefore = player.getInventory().countItem(Items.GLASS_BOTTLE);
        click(helper, player);
        assertHive(helper, 0, 0, 0);
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == bottlesBefore + 1, "빈 병을 돌려받는다");
        helper.succeed();
    }

    /** 다 찬 벌통(병 분량 넷)은 빈 병이 있어도 더 차지 않는다. 부수면 걸린 병은 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void fullHiveStopsAndDropsBottles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        helper.setBlock(POS, hive(2, 1, 2));
        level.getBlockState(abs).tick(level, abs, level.random);
        assertHive(helper, 2, 1, 2);

        level.destroyBlock(abs, true);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(2.0));
        helper.assertTrue(count(drops, ModItems.STARLIGHT_HONEY_BOTTLE.get()) == 2, "별빛 꿀 2병이 떨어진다");
        helper.assertTrue(count(drops, Items.GLASS_BOTTLE) == 1, "빈 병 하나가 떨어진다");
        helper.assertTrue(count(drops, ModItems.ENDER_HIVE.get()) == 1, "벌통도 떨어진다");
        helper.succeed();
    }

    private static int count(java.util.List<ItemEntity> drops, Item item) {
        return drops.stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** 별빛 꿀은 꿀병처럼 독을 풀고 병을 남기며 느린 낙하가 붙는다. 공허 설탕 셋이 되고, 벌통은 수정나무 원목으로 짠다. */
    @GameTest(template = "empty_5x4x5")
    public static void starlightHoneyDrinksAndCrafts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        ItemStack left = new ItemStack(ModItems.STARLIGHT_HONEY_BOTTLE.get()).finishUsingItem(level, player);
        helper.assertTrue(left.is(Items.GLASS_BOTTLE), "병이 남는다: " + left);
        helper.assertFalse(player.hasEffect(MobEffects.POISON), "독이 풀린다");
        helper.assertTrue(player.hasEffect(MobEffects.SLOW_FALLING), "느린 낙하");

        CraftingInput one = CraftingInput.of(1, 1, java.util.List.of(new ItemStack(ModItems.STARLIGHT_HONEY_BOTTLE.get())));
        ItemStack sugar = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, one, level)
                .map(r -> r.value().assemble(one, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(sugar.is(ModItems.VOID_SUGAR.get()) && sugar.getCount() == 3, "공허 설탕 3: " + sugar);

        ItemStack log = new ItemStack(ModItems.CRYSTAL_LOG.get());
        ItemStack chorus = new ItemStack(Items.POPPED_CHORUS_FRUIT);
        CraftingInput grid = CraftingInput.of(3, 3, java.util.List.of(log, log, log, chorus, new ItemStack(Items.ENDER_PEARL), chorus,
                log, log, log));
        ItemStack hive = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(hive.is(ModItems.ENDER_HIVE.get()), "엔더 벌통: " + hive);
        helper.succeed();
    }

    /**
     * 호퍼: 위 호퍼가 유리병을 선반에 걸고(네 칸까지), 꿀이 담긴 병만 아래 호퍼가 꺼낸다.
     * 꿀 두 병 분량에 유리병 여섯 개를 보내면 둘은 별빛 꿀로 담겨 나가고, 비워진 칸에 나머지가 걸려 빈 병 넷이 선반에 남는다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void hoppersHangBottlesAndTakeHoney(GameTestHelper helper) {
        helper.setBlock(POS, hive(2, 0, 0));
        helper.setBlock(POS.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        ((HopperBlockEntity) helper.getBlockEntity(POS.above())).setItem(0, new ItemStack(Items.GLASS_BOTTLE, 6));
        helper.setBlock(POS.below(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.EAST));
        helper.setBlock(POS.below().east(), Blocks.CHEST);
        helper.succeedWhen(() -> {
            assertHive(helper, 0, 4, 0);
            HopperBlockEntity top = (HopperBlockEntity) helper.getBlockEntity(POS.above());
            helper.assertTrue(top.isEmpty(), "유리병이 모두 선반에 걸려야 함");
            net.minecraft.world.Container chest = (net.minecraft.world.Container) helper.getBlockEntity(POS.below().east());
            helper.assertTrue(chest.countItem(ModItems.STARLIGHT_HONEY_BOTTLE.get()) == 2, "별빛 꿀 2병이 나와야 함");
            helper.assertTrue(chest.countItem(Items.GLASS_BOTTLE) == 0, "빈 병은 아래로 빠지지 않아야 함");
        });
    }

    /** 면 규칙: 위·옆은 유리병만 넣고 꺼내지 못한다. 아래는 넣지 못하고 별빛 꿀만 꺼낸다. 선반이 차면 더 안 들어간다. */
    @GameTest(template = "empty_5x4x5")
    public static void hiveHandlerFollowsSides(GameTestHelper helper) {
        helper.setBlock(POS, hive(0, 1, 2));
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        IItemHandler top = level.getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.UP);
        IItemHandler side = level.getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        IItemHandler bottom = level.getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.DOWN);
        helper.assertTrue(top != null && side != null && bottom != null, "엔더 벌통에 호퍼 핸들러가 있어야 함");

        helper.assertTrue(top.insertItem(0, new ItemStack(Items.SUGAR), false).getCount() == 1, "유리병이 아닌 것은 안 들어감");
        helper.assertTrue(bottom.insertItem(0, new ItemStack(Items.GLASS_BOTTLE), false).getCount() == 1, "아래로는 안 들어감");
        helper.assertTrue(top.extractItem(1, 4, false).isEmpty(), "위로는 안 꺼내짐");
        helper.assertTrue(bottom.extractItem(0, 4, false).isEmpty(), "빈 병은 안 꺼내짐");

        helper.assertTrue(side.insertItem(0, new ItemStack(Items.GLASS_BOTTLE, 3), false).getCount() == 2, "선반 한 칸만 남음");
        assertHive(helper, 0, 2, 2);
        ItemStack honey = bottom.extractItem(1, 64, false);
        helper.assertTrue(honey.is(ModItems.STARLIGHT_HONEY_BOTTLE.get()) && honey.getCount() == 2, "별빛 꿀 2병");
        assertHive(helper, 0, 2, 0);
        helper.succeed();
    }
}
