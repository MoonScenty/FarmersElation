package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 대형 화분: 작물 심기, 물 주기와 마르기, 흙이 되지 않기, 제작 (설계 문서 9장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LargePotGameTests {
    private static final BlockPos POT = new BlockPos(2, 1, 2);

    private LargePotGameTests() {
    }

    private static int moisture(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(FarmBlock.MOISTURE);
    }

    private static boolean plant(GameTestHelper helper, Player player, ItemLike seed) {
        helper.setBlock(POT.above(), Blocks.AIR);
        ItemStack stack = new ItemStack(seed);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos at = helper.absolutePos(POT);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
        return !helper.getBlockState(POT.above()).isAir();
    }

    /** 경작지 작물은 바닐라, FD, 이 모드 것 모두 심고, 묘목은 심지 못한다. */
    @GameTest(template = "empty_5x4x5")
    public static void growsFarmlandCropsButNotSaplings(GameTestHelper helper) {
        helper.setBlock(POT, ModBlocks.LARGE_POT.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (ItemLike seed : new ItemLike[] {Items.WHEAT_SEEDS, Items.CARROT, Items.MELON_SEEDS, ModItems.EGGPLANT_SEEDS.get(), ModItems.CORN_KERNELS.get(),
                vectorwing.farmersdelight.common.registry.ModItems.CABBAGE_SEEDS.get()}) {
            helper.assertTrue(plant(helper, player, seed), "심는다: " + seed);
        }
        for (ItemLike sapling : new ItemLike[] {Items.OAK_SAPLING, ModItems.APPLE_SAPLING.get()}) {
            helper.assertFalse(plant(helper, player, sapling), "묘목은 심지 못한다: " + sapling);
        }
        helper.succeed();
    }

    /** 물 양동이 하나로 3×3 화분이 젖는다. 다 젖었으면 양동이도 물도 그대로다. */
    @GameTest(template = "empty_5x4x5")
    public static void oneBucketWatersNinePots(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(POT.offset(-2, 0, -1), POT.offset(1, 0, 1))) {
            helper.setBlock(pos, ModBlocks.LARGE_POT.get());
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(POT, player);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "양동이가 빈다");
        for (BlockPos pos : BlockPos.betweenClosed(POT.offset(-1, 0, -1), POT.offset(1, 0, 1))) {
            helper.assertTrue(moisture(helper, pos) == FarmBlock.MAX_MOISTURE, "젖는다: " + pos);
            helper.assertTrue(helper.getBlockState(pos).isFertile(helper.getLevel(), helper.absolutePos(pos)), "젖은 경작지처럼 빨리 자란다");
        }
        helper.assertTrue(moisture(helper, POT.offset(-2, 0, 0)) == 0, "두 칸 밖은 그대로");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.useBlock(POT, player);
        helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET) && helper.getBlockState(POT.above()).isAir(), "다 젖었으면 쏟지 않는다");
        helper.succeed();
    }

    /** 말라도, 밟아도, 위를 막아도 화분 그대로다. 물이 가까우면 저절로 젖는다. */
    @GameTest(template = "empty_5x4x5")
    public static void neverTurnsToDirt(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(POT);
        helper.setBlock(POT, ModBlocks.LARGE_POT.get().defaultBlockState().setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE));
        helper.setBlock(POT.above(), Blocks.WHEAT);
        // 비가 오면 젖으므로 지붕을 덮는다.
        helper.setBlock(POT.above(2), Blocks.GLASS);
        for (int i = 0; i < 400; i++) {
            BlockState state = helper.getBlockState(POT);
            state.randomTick(helper.getLevel(), at, helper.getLevel().random);
        }
        helper.assertBlockPresent(ModBlocks.LARGE_POT.get(), POT);
        helper.assertTrue(moisture(helper, POT) == 0, "마른다: " + moisture(helper, POT));
        helper.assertBlockPresent(Blocks.WHEAT, POT.above());
        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, POT.above());
        ModBlocks.LARGE_POT.get().fallOn(helper.getLevel(), helper.getBlockState(POT), at, zombie, 10.0F);
        zombie.discard();
        helper.assertBlockPresent(ModBlocks.LARGE_POT.get(), POT);

        helper.setBlock(POT.east(2), Blocks.WATER);
        helper.getBlockState(POT).randomTick(helper.getLevel(), at, helper.getLevel().random);
        helper.assertTrue(moisture(helper, POT) == FarmBlock.MAX_MOISTURE, "물이 가까우면 젖는다");
        helper.setBlock(POT.east(2), Blocks.AIR);
        helper.setBlock(POT.above(), Blocks.STONE);
        helper.runAfterDelay(5, () -> {
            helper.assertBlockPresent(ModBlocks.LARGE_POT.get(), POT);
            helper.succeed();
        });
    }

    /** 테라코타 다섯과 흙으로 만들고, 부수면 화분이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void largePotRecipeAndDrop(GameTestHelper helper) {
        ItemStack t = new ItemStack(Items.TERRACOTTA);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(t, new ItemStack(Items.DIRT), t, t, t, t));
        var found = helper.getLevel().getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(found.size() == 1 && found.get(0).value().assemble(grid, helper.getLevel().registryAccess()).is(ModItems.LARGE_POT.get()), "제작: " + found);
        helper.setBlock(POT, ModBlocks.LARGE_POT.get());
        helper.getLevel().destroyBlock(helper.absolutePos(POT), true);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(ModItems.LARGE_POT.get(), POT, 2.0));
    }
}
