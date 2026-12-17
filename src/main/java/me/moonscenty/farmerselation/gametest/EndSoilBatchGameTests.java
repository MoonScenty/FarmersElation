package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.ChorusCompostBlock;
import me.moonscenty.farmerselation.block.EndFarmlandBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.TilledSoilBlock;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 엔드 흙 (설계 문서 7.2): 코러스 퇴비, 비옥한 엔드 돌·토양, 공허·별빛 경작지, 별빛 등불, 별빛 비료. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndSoilBatchGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos ABOVE = SOIL.above();
    /** 기운의 원천을 두는 칸: 가로 4칸 안. */
    private static final BlockPos SOURCE = new BlockPos(0, 1, 0);

    private EndSoilBatchGameTests() {
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 코러스 퇴비는 엔드 돌 위에서 다 삭으면 비옥한 엔드 돌이 된다. 다른 땅 위에서는 다 삭은 채로 기다린다. */
    @GameTest(template = "empty_5x4x5")
    public static void chorusCompostMaturesOnEndStone(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.setBlock(ABOVE, ModBlocks.CHORUS_COMPOST.get());
        randomTicks(helper, ABOVE, 400);
        helper.assertBlockPresent(ModBlocks.RICH_END_STONE.get(), ABOVE);

        helper.setBlock(SOIL, Blocks.BASALT);
        helper.setBlock(ABOVE, ModBlocks.CHORUS_COMPOST.get().defaultBlockState()
                .setValue(ChorusCompostBlock.COMPOSTING, ChorusCompostBlock.MAX_COMPOSTING));
        randomTicks(helper, ABOVE, 20);
        helper.assertBlockPresent(ModBlocks.CHORUS_COMPOST.get(), ABOVE);
        helper.succeed();
    }

    /** 괭이로 비옥한 엔드 돌을 갈면 비옥한 엔드 토양. 엔드 막대로 에너지가 차고, 다 빠지면 비옥한 엔드 돌로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void richEndSoilTillsAndFades(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        helper.setBlock(SOIL, ModBlocks.RICH_END_STONE.get());
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.RICH_END_SOIL.get(), SOIL);
        helper.assertTrue(ModBlocks.RICH_END_SOIL.get().isRich(), "비옥한 땅");
        helper.assertTrue(helper.getBlockState(SOIL).is(EndSoilBlock.SOILS), "엔드 작물을 심는 땅");

        helper.setBlock(SOURCE, Blocks.END_ROD);
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY);
        helper.setBlock(SOURCE, Blocks.AIR);
        randomTicks(helper, SOIL, EndSoilBlock.MAX_ENERGY + 1);
        helper.assertBlockPresent(ModBlocks.RICH_END_STONE.get(), SOIL);
        helper.succeed();
    }

    /** 엔드 토양을 엔더 진주로 누르면 공허 경작지, 발광석 가루로 누르면 별빛 경작지 (기운 가득, 재료 하나 씀). 비옥한 엔드 토양은 안 바뀐다. */
    @GameTest(template = "empty_5x4x5")
    public static void endSoilInfusesIntoFarmlands(GameTestHelper helper) {
        record Case(Item item, Block farmland) {
        }
        for (Case c : List.of(new Case(Items.ENDER_PEARL, ModBlocks.VOID_FARMLAND.get()),
                new Case(Items.GLOWSTONE_DUST, ModBlocks.STARLIGHT_FARMLAND.get()))) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(c.item(), 2));
            helper.setBlock(SOIL, ModBlocks.END_SOIL.get());
            helper.useBlock(SOIL, player);
            helper.assertBlockPresent(c.farmland(), SOIL);
            helper.assertTrue(((TilledSoilBlock) c.farmland()).isFull(helper.getBlockState(SOIL)), c.farmland() + " 기운 가득");
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "재료 하나를 쓴다");

            helper.setBlock(SOIL, ModBlocks.RICH_END_SOIL.get());
            helper.useBlock(SOIL, player);
            helper.assertBlockPresent(ModBlocks.RICH_END_SOIL.get(), SOIL);
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "비옥한 엔드 토양에는 안 쓴다");
        }
        helper.succeed();
    }

    /** 공허 경작지는 흑요석 곁에서, 별빛 경작지는 별빛 등불 곁에서 기운이 찬다. 원천이 없으면 빠지고, 다 빠지면 엔드 돌로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void endFarmlandsChargeFromTheirSources(GameTestHelper helper) {
        record Case(Block farmland, Block source, Block wrong) {
        }
        for (Case c : List.of(new Case(ModBlocks.VOID_FARMLAND.get(), Blocks.OBSIDIAN, ModBlocks.STARLIGHT_LANTERN.get()),
                new Case(ModBlocks.STARLIGHT_FARMLAND.get(), ModBlocks.STARLIGHT_LANTERN.get(), Blocks.OBSIDIAN))) {
            TilledSoilBlock farmland = (TilledSoilBlock) c.farmland();
            helper.setBlock(SOIL, c.farmland());
            helper.setBlock(SOURCE, c.wrong());
            randomTicks(helper, SOIL, 1);
            // 기운 없이 시작했으니, 엉뚱한 원천 곁에서는 바로 엔드 돌로 돌아간다.
            helper.assertBlockPresent(Blocks.END_STONE, SOIL);
            helper.setBlock(SOIL, c.farmland());
            helper.setBlock(SOURCE, c.source());
            randomTicks(helper, SOIL, 1);
            helper.assertTrue(farmland.isFull(helper.getBlockState(SOIL)), c.farmland() + "은 " + c.source() + "로 찬다");
            helper.setBlock(SOURCE, Blocks.AIR);
            randomTicks(helper, SOIL, TilledSoilBlock.MAX_CHARGE + 1);
            helper.assertBlockPresent(Blocks.END_STONE, SOIL);
        }
        // 별빛 등불은 엔드 토양에도 에너지를 준다.
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get());
        helper.setBlock(SOURCE, ModBlocks.STARLIGHT_LANTERN.get());
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY);
        helper.succeed();
    }

    /** 별빛 비료는 공허감자를 공허 비료 두 번만큼 키운다. 네더 작물에는 안 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void starlightFertilizerGrowsTwice(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(ABOVE);
        helper.setBlock(ABOVE.above(), ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY));
        helper.setBlock(ABOVE, ModBlocks.VOID_POTATO_CROP.get());
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, crop), "공허 비료");
        helper.assertBlockProperty(ABOVE, FourStageCropBlock.AGE, 1);
        helper.setBlock(ABOVE, ModBlocks.VOID_POTATO_CROP.get());
        ItemStack starlight = new ItemStack(ModItems.STARLIGHT_FERTILIZER.get(), 2);
        helper.assertTrue(DimensionFertilizerItem.fertilize(starlight, level, crop), "별빛 비료");
        helper.assertBlockProperty(ABOVE, FourStageCropBlock.AGE, 2);
        helper.assertTrue(starlight.getCount() == 1, "하나만 쓴다");

        helper.setBlock(ABOVE.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState()
                .setValue(me.moonscenty.farmerselation.block.VolcanicSoilBlock.HEAT, 7));
        helper.setBlock(ABOVE, ModBlocks.FLAME_PEPPER_CROP.get());
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.STARLIGHT_FERTILIZER.get()), level, crop),
                "네더 작물에는 안 듣는다");
        helper.succeed();
    }

    private static ItemStack craft(ServerLevel level, int size, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(size, size, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 코러스 퇴비, 별빛 비료(2), 별빛 등불 제작. 비옥한 엔드 토양은 비옥한 엔드 돌, 경작지는 엔드 돌을 떨어뜨린다. */
    @GameTest(template = "empty_5x4x5")
    public static void endSoilRecipesAndDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack bone = new ItemStack(Items.BONE_MEAL);
        ItemStack compost = craft(level, 3, List.of(new ItemStack(Items.END_STONE), new ItemStack(Items.POPPED_CHORUS_FRUIT),
                new ItemStack(Items.POPPED_CHORUS_FRUIT), new ItemStack(Items.CHORUS_FRUIT), new ItemStack(Items.CHORUS_FRUIT),
                bone, bone, bone, bone));
        helper.assertTrue(compost.is(ModItems.CHORUS_COMPOST.get()), "코러스 퇴비: " + compost);
        ItemStack fertilizer = craft(level, 2, List.of(new ItemStack(ModItems.VOID_FERTILIZER.get()),
                new ItemStack(ModItems.VOID_FERTILIZER.get()), new ItemStack(Items.GLOWSTONE_DUST), ItemStack.EMPTY));
        helper.assertTrue(fertilizer.is(ModItems.STARLIGHT_FERTILIZER.get()) && fertilizer.getCount() == 2, "별빛 비료 2: " + fertilizer);
        ItemStack n = new ItemStack(Items.IRON_NUGGET);
        ItemStack lantern = craft(level, 3, List.of(n, n, n, n, new ItemStack(Items.END_ROD), n, n, n, n));
        helper.assertTrue(lantern.is(ModItems.STARLIGHT_LANTERN.get()), "별빛 등불: " + lantern);

        BlockPos abs = helper.absolutePos(SOIL);
        record Drop(Block block, Item item) {
        }
        for (Drop d : List.of(new Drop(ModBlocks.RICH_END_SOIL.get(), ModItems.RICH_END_STONE.get()),
                new Drop(ModBlocks.VOID_FARMLAND.get(), Items.END_STONE),
                new Drop(ModBlocks.STARLIGHT_FARMLAND.get(), Items.END_STONE))) {
            List<ItemStack> drops = Block.getDrops(d.block().defaultBlockState(), level, abs, null,
                    null, new ItemStack(Items.IRON_PICKAXE));
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(d.item()), d.block() + " 드롭: " + drops);
        }
        helper.succeed();
    }
}
