package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.CinnamonLogBlock;
import me.moonscenty.farmerselation.block.VanillaVineBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 계피나무 껍질 벗기기와 바닐라 덩굴 심기·자라기·따기, 그 둘로 만드는 음식. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CinnamonAndVanillaGameTests {
    private CinnamonAndVanillaGameTests() {
    }

    private static <T extends Recipe<SingleRecipeInput>> ItemStack process(ServerLevel level, RecipeType<T> type, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.getRecipeManager().getRecipeFor(type, input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void is(GameTestHelper helper, ItemStack made, Item result, int count) {
        helper.assertTrue(made.is(result) && made.getCount() == count, result + " " + count + "개여야 한다: " + made);
    }

    private static void cooks(GameTestHelper helper, Item result, int count, Item... items) {
        ServerLevel level = helper.getLevel();
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < items.length; i++) {
            pot.setStackInSlot(i, new ItemStack(items[i]));
        }
        is(helper, level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY), result, count);
    }

    private static CraftingInput grid(Item... items) {
        return CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
    }

    private static void crafts(GameTestHelper helper, Item result, int count, int bottles, Item... items) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = grid(items);
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value();
        is(helper, recipe.assemble(grid, level.registryAccess()), result, count);
        helper.assertTrue(recipe.getRemainingItems(grid).stream().filter(s -> s.is(Items.GLASS_BOTTLE)).count() == bottles, "남는 병 " + bottles + ": " + result);
    }

    private static final BlockPos POS = new BlockPos(2, 2, 2);

    /** 그 자리 둘레에 떨어진 아이템 수. 센 것은 치운다. */
    private static int takeDrops(GameTestHelper helper, Item item) {
        int count = 0;
        for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2.0))) {
            if (drop.getItem().is(item)) {
                count += drop.getItem().getCount();
                drop.discard();
            }
        }
        return count;
    }

    private static void use(GameTestHelper helper, Player player, ItemStack held, BlockPos pos, Direction face) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        BlockPos abs = helper.absolutePos(pos);
        helper.useBlock(pos, player, new BlockHitResult(Vec3.atCenterOf(abs).relative(face, 0.5), face, abs, false));
    }

    /** 도끼로 껍질을 벗기면 축을 그대로 둔 채 계피가 1~2개 나온다. 벗긴 원목은 다시 벗겨도 나오지 않고, 맨손으로는 안 벗겨진다. */
    @GameTest(template = "empty_5x4x5")
    public static void axeStripsCinnamonFromLog(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        boolean[] seen = new boolean[CinnamonLogBlock.MAX_BARK + 1];
        for (int i = 0; i < 40; i++) {
            helper.setBlock(POS, ModBlocks.CINNAMON_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
            use(helper, player, new ItemStack(Items.IRON_AXE), POS, Direction.UP);
            helper.assertBlockPresent(ModBlocks.STRIPPED_CINNAMON_LOG.get(), POS);
            helper.assertBlockProperty(POS, RotatedPillarBlock.AXIS, Direction.Axis.X);
            int bark = takeDrops(helper, ModItems.CINNAMON.get());
            helper.assertTrue(bark >= CinnamonLogBlock.MIN_BARK && bark <= CinnamonLogBlock.MAX_BARK, "계피 1~2: " + bark);
            seen[bark] = true;
        }
        helper.assertTrue(seen[1] && seen[2], "한 개도 두 개도 나온다");
        use(helper, player, new ItemStack(Items.IRON_AXE), POS, Direction.UP);
        helper.assertTrue(takeDrops(helper, ModItems.CINNAMON.get()) == 0, "벗긴 원목에서는 안 나온다");
        helper.setBlock(POS, ModBlocks.CINNAMON_LOG.get());
        use(helper, player, ItemStack.EMPTY, POS, Direction.UP);
        helper.assertBlockPresent(ModBlocks.CINNAMON_LOG.get(), POS);
        helper.assertTrue(takeDrops(helper, ModItems.CINNAMON.get()) == 0, "맨손으로는 안 나온다");
        helper.succeed();
    }

    /** 계피나무 원목은 벗긴 것까지 정글나무 판자 넷이 되고 땔감이다. 도마에서 도끼로 벗기면 벗긴 원목과 계피 둘이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void cinnamonLogsMakePlanksAndCut(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Item log : List.<Item>of(ModItems.CINNAMON_LOG.get(), ModItems.STRIPPED_CINNAMON_LOG.get())) {
            crafts(helper, Items.JUNGLE_PLANKS, 4, 0, log);
            helper.assertTrue(new ItemStack(log).is(ItemTags.LOGS) && new ItemStack(log).is(ItemTags.LOGS_THAT_BURN), "타는 원목: " + log);
            helper.assertTrue(new ItemStack(log).getBurnTime(RecipeType.SMELTING) > 0, "땔감: " + log);
        }
        List<ItemStack> cut = level.getRecipeManager().getRecipeFor(ModRecipeTypes.CUTTING.get(),
                        new CuttingBoardRecipeInput(new ItemStack(ModItems.CINNAMON_LOG.get()), new ItemStack(Items.IRON_AXE)), level)
                .map(r -> r.value().rollResults(level.random, 0, new RecipeWrapper(new ItemStackHandler(1)))).orElse(List.of());
        helper.assertTrue(cut.size() == 2 && cut.get(0).is(ModItems.STRIPPED_CINNAMON_LOG.get()) && cut.get(1).is(ModItems.CINNAMON.get())
                && cut.get(1).getCount() == 2, "도마: " + cut);
        helper.succeed();
    }

    /** 꼬투리는 원목 옆면에만 붙고 나무는 가리지 않는다. 원목이 사라지면 덩굴도 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void vanillaClimbsAnyLog(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos log = POS.relative(Direction.SOUTH);
        for (Block trunk : List.<Block>of(Blocks.JUNGLE_LOG, Blocks.OAK_LOG, ModBlocks.CINNAMON_LOG.get())) {
            helper.setBlock(POS, Blocks.AIR);
            helper.setBlock(log, trunk);
            use(helper, player, new ItemStack(ModItems.VANILLA_POD.get()), log, Direction.NORTH);
            helper.assertBlockPresent(ModBlocks.VANILLA_VINE.get(), POS);
            helper.assertBlockProperty(POS, VanillaVineBlock.FACING, Direction.SOUTH);
            helper.assertBlockProperty(POS, VanillaVineBlock.AGE, 0);
        }
        helper.setBlock(log, Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.setBlock(log, Blocks.STONE);
        use(helper, player, new ItemStack(ModItems.VANILLA_POD.get()), log, Direction.NORTH);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.setBlock(log, Blocks.JUNGLE_LOG);
        use(helper, player, new ItemStack(ModItems.VANILLA_POD.get()), log, Direction.UP);
        helper.assertBlockPresent(Blocks.AIR, log.above());
        helper.succeed();
    }

    /** 덩굴은 저절로도 뼛가루로도 자라고, 다 자라면 우클릭으로 꼬투리를 2~3개 따며 덩굴은 1단계로 남는다. 덜 자라면 따지 못한다. */
    @GameTest(template = "empty_5x4x5")
    public static void vanillaGrowsAndIsPicked(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos abs = helper.absolutePos(POS);
        VanillaVineBlock vine = ModBlocks.VANILLA_VINE.get();
        helper.setBlock(POS.relative(Direction.SOUTH), Blocks.JUNGLE_LOG);
        helper.setBlock(POS, vine.defaultBlockState().setValue(VanillaVineBlock.FACING, Direction.SOUTH));
        for (int i = 0; i < 500 && level.getBlockState(abs).getValue(VanillaVineBlock.AGE) < VanillaVineBlock.MAX_AGE; i++) {
            level.getBlockState(abs).randomTick(level, abs, level.random);
        }
        helper.assertBlockProperty(POS, VanillaVineBlock.AGE, VanillaVineBlock.MAX_AGE);
        helper.assertFalse(vine.isValidBonemealTarget(level, abs, level.getBlockState(abs)), "다 자라면 뼛가루가 안 듣는다");
        use(helper, player, ItemStack.EMPTY, POS, Direction.NORTH);
        int pods = takeDrops(helper, ModItems.VANILLA_POD.get());
        helper.assertTrue(pods >= VanillaVineBlock.MIN_PICK && pods <= VanillaVineBlock.MAX_PICK, "꼬투리 2~3: " + pods);
        helper.assertBlockProperty(POS, VanillaVineBlock.AGE, VanillaVineBlock.PICKED_AGE);
        use(helper, player, ItemStack.EMPTY, POS, Direction.NORTH);
        helper.assertTrue(takeDrops(helper, ModItems.VANILLA_POD.get()) == 0, "덜 자란 덩굴은 못 딴다");
        use(helper, player, new ItemStack(Items.BONE_MEAL), POS, Direction.NORTH);
        helper.assertBlockProperty(POS, VanillaVineBlock.AGE, VanillaVineBlock.PICKED_AGE + 1);
        for (int age = 0; age <= VanillaVineBlock.MAX_AGE; age++) {
            int drops = Block.getDrops(vine.defaultBlockState().setValue(VanillaVineBlock.AGE, age), level, abs, null).stream()
                    .filter(s -> s.is(ModItems.VANILLA_POD.get())).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(drops == (age == VanillaVineBlock.MAX_AGE ? 2 : 1), "부수면 " + age + "단계: " + drops);
        }
        helper.succeed();
    }

    /** 야생 덩굴 기능은 옆에 원목이 있을 때만, 그 원목 쪽으로 붙은 1~3단계 덩굴을 놓는다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildVanillaNeedsTrunk(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ConfiguredFeature<?, ?> wild = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(FarmersElation.id("wild_vanilla_vine"));
        BlockPos abs = helper.absolutePos(POS);
        for (int i = 0; i < 50; i++) {
            wild.place(level, level.getChunkSource().getGenerator(), level.random, abs);
        }
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.setBlock(POS.relative(Direction.EAST), Blocks.JUNGLE_LOG);
        boolean placed = false;
        for (int i = 0; i < 200 && !placed; i++) {
            placed = wild.place(level, level.getChunkSource().getGenerator(), level.random, abs);
        }
        BlockState vine = helper.getBlockState(POS);
        helper.assertTrue(vine.is(ModBlocks.VANILLA_VINE.get()) && vine.getValue(VanillaVineBlock.FACING) == Direction.EAST
                && vine.getValue(VanillaVineBlock.AGE) >= 1, "야생 덩굴: " + vine);
        helper.succeed();
    }

    /** 꼬투리는 건조대에서 바닐라 빈이 되고, 바닐라 빈으로 아이스크림과 밀크셰이크를 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void vanillaDriesAndSweetens(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item bean = ModItems.VANILLA_BEAN.get();
        is(helper, process(level, ModRecipes.DRYING.get(), new ItemStack(ModItems.VANILLA_POD.get())), bean, 1);
        crafts(helper, ModItems.VANILLA_ICE_CREAM.get(), 1, 0, ModItems.WHIPPED_CREAM.get(), bean, Items.ICE, Items.BOWL);
        crafts(helper, ModItems.VANILLA_MILKSHAKE.get(), 3, 0, bean, Items.MILK_BUCKET, Items.SUGAR, Items.SNOWBALL, Items.GLASS_BOTTLE, Items.GLASS_BOTTLE, Items.GLASS_BOTTLE);
        helper.assertTrue(new ItemStack(ModItems.VANILLA_ICE_CREAM.get()).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다");
        helper.succeed();
    }

    /** 시나몬 롤은 화덕에, 호떡과 프렌치 토스트는 불에 굽고, 수정과는 냄비에 달여 병에 담는다. */
    @GameTest(template = "empty_5x4x5")
    public static void cinnamonFoods(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item cinnamon = ModItems.CINNAMON.get();
        Item dough = vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get();
        crafts(helper, ModItems.RAW_CINNAMON_ROLL.get(), 2, 0, cinnamon, dough, ModItems.BUTTER.get(), Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_CINNAMON_ROLL.get())), ModItems.CINNAMON_ROLL.get(), 1);
        crafts(helper, ModItems.RAW_HOTTEOK.get(), 2, 0, cinnamon, dough, ModItems.WALNUT.get(), Items.SUGAR);
        crafts(helper, ModItems.EGG_DIPPED_BREAD.get(), 2, 1, Items.BREAD, Items.BREAD, Items.EGG, vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), cinnamon);
        for (RecipeType<? extends Recipe<SingleRecipeInput>> type : List.<RecipeType<? extends Recipe<SingleRecipeInput>>>of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            is(helper, process(level, type, new ItemStack(ModItems.RAW_HOTTEOK.get())), ModItems.HOTTEOK.get(), 1);
            is(helper, process(level, type, new ItemStack(ModItems.EGG_DIPPED_BREAD.get())), ModItems.FRENCH_TOAST.get(), 1);
        }
        cooks(helper, ModItems.SUJEONGGWA.get(), 1, cinnamon, ModItems.GINGER.get(), ModItems.DRIED_PERSIMMON.get(), Items.SUGAR);
        ItemStack tea = new ItemStack(ModItems.SUJEONGGWA.get());
        helper.assertTrue(tea.getCraftingRemainingItem().is(Items.GLASS_BOTTLE) && tea.has(DataComponents.FOOD), "빈 병이 남는다");
        helper.succeed();
    }
}
