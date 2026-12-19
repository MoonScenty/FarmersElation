package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.CranberryCropBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.WildLotusRootBlock;
import me.moonscenty.farmerselation.item.SeedPouchItem;
import me.moonscenty.farmerselation.item.SickleItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 물가 작물인 연근과 크랜베리: 심는 자리, 따기와 낫, 종자 주머니, 야생 작물, 가공과 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WetlandCropGameTests {
    private static final BlockPos CROP = new BlockPos(2, 2, 2);
    private static final BlockPos SOIL = CROP.below();

    private WetlandCropGameTests() {
    }

    /** 땅 윗면에 우클릭해 심는다. 심겼으면 true. */
    private static boolean plants(GameTestHelper helper, Item seed, Block crop) {
        BlockPos abs = helper.absolutePos(SOIL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(seed, 2));
        helper.useBlock(SOIL, player, new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false));
        return helper.getBlockState(CROP).is(crop);
    }

    private static boolean isWaterSource(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getFluidState().isSourceOfType(Fluids.WATER);
    }

    /** 흙 바닥에 한 칸 깊이로 물을 채운 못 (가운데에서 radius칸까지). */
    private static void pond(GameTestHelper helper, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            helper.setBlock(pos.below(), Blocks.DIRT);
            helper.setBlock(pos, Blocks.WATER);
        }
    }

    private static void ticks(GameTestHelper helper, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(CROP);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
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

    /** 연근은 한 칸 깊이의 물속, 흙이나 진흙 바닥에만 심긴다. 마른 땅, 두 칸 깊이, 모래 바닥에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void lotusRootNeedsShallowWater(GameTestHelper helper) {
        Item seed = ModItems.LOTUS_ROOT.get();
        Block crop = ModBlocks.LOTUS_ROOT_CROP.get();
        for (Block soil : List.of(Blocks.DIRT, Blocks.MUD)) {
            helper.setBlock(SOIL, soil);
            helper.setBlock(CROP, Blocks.AIR);
            helper.assertFalse(plants(helper, seed, crop), "마른 땅: " + soil);
            helper.setBlock(CROP, Blocks.WATER);
            helper.assertTrue(plants(helper, seed, crop) && isWaterSource(helper, CROP), "얕은 물: " + soil);
        }
        helper.setBlock(CROP, Blocks.WATER);
        helper.setBlock(CROP.above(), Blocks.WATER);
        helper.assertFalse(plants(helper, seed, crop), "두 칸 깊이");
        helper.setBlock(CROP.above(), Blocks.AIR);
        helper.setBlock(SOIL, Blocks.SAND);
        helper.setBlock(CROP, Blocks.WATER);
        helper.assertFalse(plants(helper, seed, crop), "모래 바닥");
        helper.succeed();
    }

    /** 연근은 물속에서 다 자라고, 낫으로 거두면 다시 심긴다. 부수거나 물이 깊어져 뽑히면 그 자리에 물이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void lotusRootGrowsAndLeavesWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(CROP);
        FourStageCropBlock crop = ModBlocks.LOTUS_ROOT_CROP.get();
        pond(helper, CROP, 1);
        helper.setBlock(CROP.east(), Blocks.GLOWSTONE);
        helper.setBlock(CROP, crop);
        ticks(helper, 1500);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.assertTrue(Block.getDrops(helper.getBlockState(CROP), level, abs, null).stream().anyMatch(s -> s.is(ModItems.LOTUS_ROOT.get())), "수확: 연근");
        ItemStack sickle = new ItemStack(ModItems.IRON_SICKLE.get());
        helper.assertTrue(SickleItem.harvestArea(level, abs, sickle, null, EquipmentSlot.MAINHAND, level.random) == 1, "낫으로 하나");
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.assertTrue(isWaterSource(helper, CROP), "다시 심은 자리도 물속");
        level.destroyBlock(abs, false);
        helper.assertBlockPresent(Blocks.WATER, CROP);
        helper.setBlock(CROP, crop);
        helper.setBlock(CROP.above(), Blocks.WATER);
        helper.assertBlockPresent(Blocks.WATER, CROP);
        helper.succeed();
    }

    /** 종자 주머니는 얕은 물에 연근을 3×3으로 심는다. */
    @GameTest(template = "empty_5x4x5")
    public static void seedPouchPlantsLotusRootInWater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        pond(helper, CROP, 1);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack pouch = new ItemStack(ModItems.SEED_POUCH.get());
        SeedPouchItem.insert(pouch, new ItemStack(ModItems.LOTUS_ROOT.get(), 9));
        player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
        BlockPos soil = helper.absolutePos(SOIL);
        pouch.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, pouch,
                new BlockHitResult(Vec3.atCenterOf(soil).add(0, 0.5, 0), Direction.UP, soil, false)));
        for (BlockPos pos : BlockPos.betweenClosed(CROP.offset(-1, 0, -1), CROP.offset(1, 0, 1))) {
            helper.assertBlockPresent(ModBlocks.LOTUS_ROOT_CROP.get(), pos);
        }
        helper.assertTrue(SeedPouchItem.contents(pouch) == null, "아홉 개를 다 썼다");
        helper.succeed();
    }

    /** 크랜베리는 진흙에는 그냥, 흙에는 물이 닿아 있을 때만 심긴다. 물이 마르면 자라지 않고, 다시 대면 다 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void cranberryNeedsWetSoil(GameTestHelper helper) {
        Item seed = ModItems.CRANBERRY.get();
        Block crop = ModBlocks.CRANBERRY_CROP.get();
        for (Block soil : List.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.FARMLAND, Blocks.SAND)) {
            helper.setBlock(SOIL, soil);
            helper.setBlock(CROP, Blocks.AIR);
            helper.assertFalse(plants(helper, seed, crop), "마른 땅: " + soil);
        }
        helper.setBlock(SOIL, Blocks.MUD);
        helper.assertTrue(plants(helper, seed, crop), "진흙");
        helper.setBlock(CROP, Blocks.AIR);
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.setBlock(SOIL.west(), Blocks.WATER);
        helper.assertTrue(plants(helper, seed, crop), "물이 닿은 흙");
        helper.setBlock(CROP.east(), Blocks.GLOWSTONE);
        helper.setBlock(SOIL.west(), Blocks.STONE);
        ticks(helper, 300);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.setBlock(SOIL.west(), Blocks.WATER);
        ticks(helper, 1500);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.succeed();
    }

    /** 다 익은 크랜베리를 우클릭하면 열매 1~2개만 따고 덤불은 1단계로 돌아간다. 덜 익은 것은 그대로다. 낫을 들면 낫이 거두고 덤불은 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void cranberryIsPickedByHandAndSickle(GameTestHelper helper) {
        FourStageCropBlock crop = ModBlocks.CRANBERRY_CROP.get();
        helper.setBlock(SOIL, Blocks.MUD);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.setBlock(CROP, crop.getStateForAge(2));
        helper.useBlock(CROP, player);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 2);
        helper.assertItemEntityNotPresent(ModItems.CRANBERRY.get(), CROP, 2.0);
        helper.setBlock(CROP, crop.getStateForAge(FourStageCropBlock.MAX_AGE));
        helper.useBlock(CROP, player);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, CranberryCropBlock.PICKED_AGE);
        int picked = helper.getEntities(EntityType.ITEM, CROP, 2.0).stream().map(ItemEntity::getItem)
                .filter(s -> s.is(ModItems.CRANBERRY.get())).mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(picked >= CranberryCropBlock.MIN_PICK && picked <= CranberryCropBlock.MAX_PICK, "딴 개수: " + picked);
        ItemStack sickle = new ItemStack(ModItems.IRON_SICKLE.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, sickle);
        helper.setBlock(CROP, crop.getStateForAge(FourStageCropBlock.MAX_AGE));
        helper.useBlock(CROP, player);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, CranberryCropBlock.PICKED_AGE);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "낫이 거뒀다");
        helper.succeed();
    }

    private static long count(GameTestHelper helper, BlockPos center, Block block) {
        return BlockPos.betweenClosedStream(center.offset(-3, 0, -3), center.offset(3, 0, 3)).filter(pos -> helper.getBlockState(pos).is(block)).count();
    }

    /** 야생 연근은 늪과 맹그로브 늪, 야생 크랜베리는 늪과 타이가에 난다. 야생 연근은 얕은 물에만 놓이고 뼛가루로 물속에 번진다. */
    @GameTest(template = "empty_13x3x13")
    public static void wildWetlandCropsGrowInTheirPlaces(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        java.util.Map.<String, List<ResourceKey<Biome>>>of("lotus_root", List.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP),
                "cranberry", List.of(Biomes.SWAMP, Biomes.TAIGA)).forEach((name, keys) -> {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + name));
            for (ResourceKey<Biome> key : keys) {
                helper.assertTrue(biomes.getHolderOrThrow(key).is(tag), name + ": " + key.location());
            }
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), "사막에는 없다: " + name);
        });
        BlockPos center = new BlockPos(6, 1, 6);
        pond(helper, center, 3);
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(
                ResourceKey.create(Registries.CONFIGURED_FEATURE, FarmersElation.id("patch_wild_lotus_root")));
        WildLotusRootBlock wild = (WildLotusRootBlock) ModBlocks.WILD_LOTUS_ROOT.get();
        for (int i = 0; i < 10 && count(helper, center, wild) == 0; i++) {
            feature.place(level, level.getChunkSource().getGenerator(), level.random, helper.absolutePos(center));
        }
        helper.assertTrue(count(helper, center, wild) > 0, "얕은 못에 야생 연근이 놓인다");
        pond(helper, center, 3);
        helper.setBlock(center, wild);
        BlockState state = helper.getBlockState(center);
        for (int i = 0; i < 50 && count(helper, center, wild) < 2; i++) {
            wild.performBonemeal(level, level.random, helper.absolutePos(center), state);
        }
        helper.assertTrue(count(helper, center, wild) == 2, "뼛가루로 번진다");
        helper.succeed();
    }

    /** 연근은 튀기거나 졸이고, 크랜베리는 주스와 스콘, 닭고기 요리가 된다. 그릇 요리는 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void wetlandFoodsCook(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var manager = level.getRecipeManager();
        is(helper, manager.byKey(FarmersElation.id("frying/lotus_root_chips")).orElseThrow().value().getResultItem(level.registryAccess()), ModItems.LOTUS_ROOT_CHIPS.get(), 1);
        is(helper, manager.byKey(FarmersElation.id("pressing/cranberry_juice")).orElseThrow().value().getResultItem(level.registryAccess()), ModItems.CRANBERRY_JUICE.get(), 1);
        crafts(helper, ModItems.RAW_CRANBERRY_SCONE.get(), 3, 1, ModItems.CRANBERRY.get(), ModItems.CRANBERRY.get(), ModItems.WHEAT_FLOUR.get(), ModItems.WHEAT_FLOUR.get(),
                ModItems.BUTTER.get(), vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), Items.SUGAR);
        is(helper, process(level, ModRecipes.BAKING.get(), new ItemStack(ModItems.RAW_CRANBERRY_SCONE.get())), ModItems.CRANBERRY_SCONE.get(), 1);
        cooks(helper, ModItems.BRAISED_LOTUS_ROOT.get(), 1, ModItems.LOTUS_ROOT.get(), ModItems.LOTUS_ROOT.get(), ModItems.SOY_SAUCE.get(), Items.SUGAR, ModItems.SESAME.get());
        cooks(helper, ModItems.CRANBERRY_CHICKEN.get(), 1, Items.CHICKEN, ModItems.CRANBERRY.get(), ModItems.CRANBERRY.get(), ModItems.ROSEMARY.get(), ModItems.BUTTER.get());
        for (Item dish : List.of(ModItems.BRAISED_LOTUS_ROOT.get(), ModItems.CRANBERRY_CHICKEN.get())) {
            helper.assertTrue(new ItemStack(dish).getCraftingRemainingItem().is(Items.BOWL) && new ItemStack(dish).has(DataComponents.FOOD), "그릇: " + dish);
        }
        helper.succeed();
    }
}
