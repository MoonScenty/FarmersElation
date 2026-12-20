package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.entity.AgingRackBlockEntity;
import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
import me.moonscenty.farmerselation.recipe.AgingRecipe;
import me.moonscenty.farmerselation.recipe.CheeseMakingRecipe;
import me.moonscenty.farmerselation.recipe.ChurningRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import vectorwing.farmersdelight.common.block.PieBlock;

/** 유제품: 버터 제조기로 버터, 치즈 제조대로 생치즈 덩이, 숙성 선반으로 숙성 치즈 덩이, 칼로 치즈 조각. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DairyGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private DairyGameTests() {
    }

    /** 우유를 부으면 빈 양동이가 돌아오고, 빈손으로 8번 저으면 버터 둘이 생겨 빈손으로 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void butterChurnTurnsMilkIntoButter(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BUTTER_CHURN.get());
        ButterChurnBlockEntity churn = (ButterChurnBlockEntity) helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(Items.MILK_BUCKET));
        helper.assertTrue(churn.hasMilk(), "우유가 찬다");
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "빈 양동이를 돌려받는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        for (int i = 0; i < ChurningRecipe.DEFAULT_CHURNS - 1; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(churn.hasMilk() && churn.getButter().isEmpty(), "아직 젓는 중");
        helper.useBlock(POS, player);
        helper.assertTrue(!churn.hasMilk() && churn.getButter().getCount() == 2, "버터 둘: " + churn.getButter());
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.BUTTER.get()) == 2, "빈손으로 꺼낸다");
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.BUTTER.get()) == 2, "우유가 없으면 젓지 않는다");
        helper.succeed();
    }

    /** 호퍼: 위로 우유 양동이를 부으면 빈 양동이가 아래로 빠지고, 다 저은 버터도 아래로 빠진다. */
    @GameTest(template = "empty_5x4x5")
    public static void butterChurnWorksWithHoppers(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BUTTER_CHURN.get());
        ButterChurnBlockEntity churn = (ButterChurnBlockEntity) helper.getBlockEntity(POS);
        IItemHandler top = churn.automation(Direction.UP);
        IItemHandler bottom = churn.automation(Direction.DOWN);
        helper.assertTrue(top.insertItem(ButterChurnBlockEntity.MILK, new ItemStack(Items.MILK_BUCKET), false).isEmpty(),
                "우유 양동이를 붓는다");
        helper.assertTrue(top.insertItem(ButterChurnBlockEntity.MILK, new ItemStack(Items.MILK_BUCKET), false).getCount() == 1,
                "이미 차 있으면 받지 않는다");
        for (int i = 0; i < ChurningRecipe.DEFAULT_CHURNS; i++) {
            churn.churn();
        }
        helper.assertTrue(bottom.extractItem(ButterChurnBlockEntity.BUTTER, 64, false).getCount() == 2, "버터 둘");
        helper.assertTrue(bottom.extractItem(ButterChurnBlockEntity.BUCKETS, 64, false).is(Items.BUCKET), "빈 양동이");
        helper.succeed();
    }

    /** 우유만으로는 엉기지 않는다. 레몬즙을 넣으면(빈 병이 돌아온다) 2분 뒤 엉기고, 빈손으로 생치즈 덩이를 꺼내면 통이 빈다. */
    @GameTest(template = "empty_5x4x5")
    public static void cheeseStationCurdlesMilkWithLemonJuice(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.CHEESE_STATION.get());
        CheeseStationBlockEntity station = (CheeseStationBlockEntity) helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(Items.MILK_BUCKET));
        helper.assertBlockProperty(POS, CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.MILK);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "빈 양동이를 돌려받는다");
        tick(helper, station, CheeseMakingRecipe.DEFAULT_PROCESSING_TIME);
        helper.assertBlockProperty(POS, CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.MILK);

        use(helper, player, new ItemStack(ModItems.LEMON_JUICE.get()));
        helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "빈 병을 돌려받는다");
        tick(helper, station, CheeseMakingRecipe.DEFAULT_PROCESSING_TIME - 1);
        helper.assertBlockProperty(POS, CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.MILK);
        tick(helper, station, 1);
        helper.assertBlockProperty(POS, CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.CURD);

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.FRESH_CHEESE_WHEEL.get()) == 1, "생치즈 덩이를 꺼낸다");
        helper.assertBlockProperty(POS, CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.EMPTY);
        helper.succeed();
    }

    /** 호퍼: 위로 우유와 레몬즙을 넣으면 빈 양동이·빈 병이 아래로 빠지고, 엉기면 생치즈 덩이도 아래로 빠져 통이 빈다. */
    @GameTest(template = "empty_5x4x5")
    public static void cheeseStationWorksWithHoppers(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.CHEESE_STATION.get());
        CheeseStationBlockEntity station = (CheeseStationBlockEntity) helper.getBlockEntity(POS);
        IItemHandler top = station.automation(Direction.UP);
        IItemHandler bottom = station.automation(Direction.DOWN);
        int in = CheeseStationBlockEntity.INPUT;
        helper.assertTrue(top.insertItem(in, new ItemStack(ModItems.LEMON_JUICE.get()), false).getCount() == 1,
                "우유가 없으면 응고제를 받지 않는다");
        helper.assertTrue(top.insertItem(in, new ItemStack(Items.MILK_BUCKET), false).isEmpty(), "우유");
        helper.assertTrue(top.insertItem(in, new ItemStack(ModItems.LEMON_JUICE.get(), 2), false).getCount() == 1,
                "응고제는 하나만");
        tick(helper, station, CheeseMakingRecipe.DEFAULT_PROCESSING_TIME);
        helper.assertTrue(bottom.extractItem(CheeseStationBlockEntity.CHEESE, 1, false).is(ModItems.FRESH_CHEESE_WHEEL.get()),
                "생치즈 덩이");
        helper.assertBlockProperty(POS, CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.EMPTY);
        helper.assertTrue(bottom.extractItem(CheeseStationBlockEntity.BUCKETS, 16, false).is(Items.BUCKET), "빈 양동이");
        helper.assertTrue(bottom.extractItem(CheeseStationBlockEntity.BOTTLES, 16, false).is(Items.GLASS_BOTTLE), "빈 병");
        helper.succeed();
    }

    /** 숙성 선반: 생치즈 덩이가 하루 뒤 숙성 치즈 덩이가 된다. 아래 호퍼로는 다 된 것만 빠진다. */
    @GameTest(template = "empty_5x4x5")
    public static void agingRackAgesFreshCheese(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.AGING_RACK.get());
        AgingRackBlockEntity rack = (AgingRackBlockEntity) helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(ModItems.FRESH_CHEESE_WHEEL.get(), 2));
        helper.assertTrue(rack.getItem(0).is(ModItems.FRESH_CHEESE_WHEEL.get()) && player.getMainHandItem().getCount() == 1,
                "하나 올린다");
        helper.assertFalse(rack.place(new ItemStack(Items.BREAD)), "빵은 올리지 않는다");
        IItemHandler top = rack.automation(Direction.UP);
        IItemHandler bottom = rack.automation(Direction.DOWN);
        helper.assertTrue(top.insertItem(1, new ItemStack(ModItems.FRESH_CHEESE_WHEEL.get()), false).isEmpty(), "위로 올린다");
        helper.assertTrue(bottom.extractItem(0, 1, false).isEmpty(), "덜 된 것은 빠지지 않는다");
        BlockPos pos = helper.absolutePos(POS);
        for (int i = 0; i < AgingRecipe.DEFAULT_PROCESSING_TIME; i++) {
            AgingRackBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), rack);
        }
        helper.assertTrue(rack.getItem(0).is(ModItems.AGED_CHEESE_WHEEL.get()), "숙성 치즈 덩이: " + rack.getItem(0));
        helper.assertTrue(bottom.extractItem(1, 1, false).is(ModItems.AGED_CHEESE_WHEEL.get()), "아래로 빠진다");
        helper.succeed();
    }

    /** 숙성 치즈 덩이를 칼로 네 번 자르면 치즈 조각 넷이 나오고 덩이가 없어진다. 자르다 부수면 남은 조각이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void agedCheeseWheelSlicesWithKnife(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, ModBlocks.AGED_CHEESE_WHEEL.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.FLINT_KNIFE.get()));
        helper.useBlock(POS, player);
        helper.assertBlockProperty(POS, PieBlock.BITES, 1);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertBlockNotPresent(ModBlocks.AGED_CHEESE_WHEEL.get(), POS);
        helper.assertTrue(slices(helper, player) == 4, "치즈 조각 넷: " + slices(helper, player));

        helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3)).forEach(ItemEntity::discard);
        helper.setBlock(POS, ModBlocks.AGED_CHEESE_WHEEL.get().defaultBlockState().setValue(PieBlock.BITES, 2));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertTrue(count(helper, ModItems.CHEESE_SLICE.get()) == 2, "남은 두 조각: " + count(helper, ModItems.CHEESE_SLICE.get()));
        helper.succeed();
    }

    /** 빵·버터·치즈 조각은 치즈 샌드위치, 석쇠에 구우면 치즈 샌드위치 구이. */
    @GameTest(template = "empty_5x4x5")
    public static void cheeseSandwichGrills(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = CraftingInput.of(3, 1, List.of(new ItemStack(Items.BREAD), new ItemStack(ModItems.BUTTER.get()),
                new ItemStack(ModItems.CHEESE_SLICE.get())));
        ItemStack sandwich = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow()
                .value().assemble(grid, level.registryAccess());
        helper.assertTrue(sandwich.is(ModItems.CHEESE_SANDWICH.get()), "치즈 샌드위치: " + sandwich);
        helper.setBlock(POS, ModBlocks.GRILL.get());
        GrillBlockEntity grill = (GrillBlockEntity) helper.getBlockEntity(POS);
        ItemStack grilled = grill.cookFor(sandwich).orElseThrow().result();
        helper.assertTrue(grilled.is(ModItems.GRILLED_CHEESE_SANDWICH.get()), "치즈 샌드위치 구이: " + grilled);
        helper.succeed();
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(POS, player);
    }

    private static void tick(GameTestHelper helper, CheeseStationBlockEntity station, int ticks) {
        BlockPos pos = helper.absolutePos(POS);
        for (int i = 0; i < ticks; i++) {
            CheeseStationBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), station);
        }
    }

    private static int slices(GameTestHelper helper, Player player) {
        return player.getInventory().countItem(ModItems.CHEESE_SLICE.get()) + count(helper, ModItems.CHEESE_SLICE.get());
    }

    private static int count(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3)).stream()
                .filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }
}
