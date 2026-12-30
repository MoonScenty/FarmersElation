package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 2칸 작물이 우클릭 수확 모드, 벌, 주민과 맞는지. 모드를 넣고 돌리지는 않고, 1.21.1 소스에서 각 모드가 하는 블록 조작을 그대로 따라 한다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TallCropHarvestGameTests {
    private static final String EMPTY = "empty_5x4x5";
    private static final BlockPos LOWER = new BlockPos(2, 1, 2);
    private static final BlockPos UPPER = LOWER.above();

    private record Tall(TallCropBlock crop, Item product, Block soil) {
    }

    private TallCropHarvestGameTests() {
    }

    private static List<Tall> crops() {
        return List.of(new Tall(ModBlocks.CORN_CROP.get(), ModItems.CORN.get(), Blocks.FARMLAND),
                new Tall(ModBlocks.KIWI_CROP.get(), ModItems.KIWI.get(), Blocks.FARMLAND),
                new Tall(ModBlocks.HOPS_CROP.get(), ModItems.HOPS.get(), Blocks.FARMLAND),
                new Tall(ModBlocks.BLAZE_CORN_CROP.get(), ModItems.BLAZE_CORN.get(), ModBlocks.VOLCANIC_SOIL.get()));
    }

    /** 앞 작물이 떨군 것을 치우고 이 단계의 작물을 세운다. */
    private static void plant(GameTestHelper helper, Tall tall, int age) {
        helper.killAllEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class);
        helper.setBlock(UPPER, Blocks.AIR);
        helper.setBlock(LOWER, Blocks.AIR);
        helper.setBlock(LOWER.below(), tall.soil());
        BlockState lower = tall.crop().getStateForAge(age);
        helper.setBlock(LOWER, lower);
        if (age >= TallCropBlock.DOUBLE_FROM_AGE) {
            helper.setBlock(UPPER, lower.setValue(TallCropBlock.HALF, DoubleBlockHalf.UPPER));
        }
    }

    private static int dropped(GameTestHelper helper, Item item) {
        return helper.getEntities(EntityType.ITEM).stream().filter(entity -> entity.getItem().is(item))
                .mapToInt(entity -> entity.getItem().getCount()).sum();
    }

    private static void assertCrop(GameTestHelper helper, Tall tall, int age, String what) {
        BlockState lower = helper.getBlockState(LOWER);
        BlockState upper = helper.getBlockState(UPPER);
        helper.assertTrue(lower.equals(tall.crop().getStateForAge(age)), what + " 아랫칸: " + lower);
        helper.assertTrue(age < TallCropBlock.DOUBLE_FROM_AGE ? upper.isAir()
                : upper.equals(lower.setValue(TallCropBlock.HALF, DoubleBlockHalf.UPPER)), what + " 윗칸: " + upper);
        helper.assertBlockPresent(Blocks.AIR, UPPER.above());
    }

    /** Right Click Harvest: 누른 칸의 수확물에서 씨앗 하나를 빼고 떨군 뒤 그 칸의 age만 0으로. 어느 칸을 눌러도 거둔다. */
    @GameTest(template = EMPTY)
    public static void rightClickHarvestWorksOnBothHalves(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Tall tall : crops()) {
            for (BlockPos clicked : List.of(LOWER, UPPER)) {
                plant(helper, tall, TallCropBlock.MAX_AGE);
                BlockPos pos = helper.absolutePos(clicked);
                BlockState state = level.getBlockState(pos);
                helper.assertTrue(state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state), "다 자란 작물로 안 보임: " + state);
                Item seed = state.getBlock().getCloneItemStack(level, pos, state).getItem();
                boolean taken = false;
                for (ItemStack drop : Block.getDrops(state, level, pos, null, null, ItemStack.EMPTY)) {
                    if (!taken && drop.is(seed)) {
                        drop.shrink(1);
                        taken = true;
                    }
                    Block.popResource(level, pos, drop);
                }
                level.setBlockAndUpdate(pos, state.setValue(tall.crop().getAgeProperty(), 0));
                assertCrop(helper, tall, 0, "Right Click Harvest " + clicked);
                helper.assertTrue(dropped(helper, tall.product()) > 0, "수확물이 없음: " + state);
                if (tall.crop() == ModBlocks.CORN_CROP.get()) {
                    helper.assertValueEqual(dropped(helper, tall.product()), 1, "옥수수 수");
                }
            }
        }
        helper.succeed();
    }

    /** Harvest with Ease는 아랫칸을, Quark는 {@code getStateForAge(최대)}와 똑같은 칸을 거두고 처음 단계로 되돌린다. */
    @GameTest(template = EMPTY)
    public static void otherHarvestModsResetBothHalves(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Tall tall : crops()) {
            plant(helper, tall, TallCropBlock.MAX_AGE);
            BlockPos pos = helper.absolutePos(LOWER);
            level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(TallCropBlock.AGE, 0));
            assertCrop(helper, tall, 0, "Harvest with Ease");
            helper.assertValueEqual(dropped(helper, tall.product()), 0, "되돌리기만 했는데 나온 수확물");

            plant(helper, tall, TallCropBlock.MAX_AGE);
            helper.assertTrue(level.getBlockState(pos) == tall.crop().getStateForAge(tall.crop().getMaxAge()), "Quark가 찾는 상태");
            level.setBlockAndUpdate(pos, tall.crop().defaultBlockState());
            assertCrop(helper, tall, 0, "Quark");
        }
        helper.succeed();
    }

    /** 벌은 그 자리에 {@code getStateForAge(age + 1)}을 놓는다. 윗칸이든 아랫칸이든 두 칸이 함께 자란다. */
    @GameTest(template = EMPTY)
    public static void beesGrowBothHalves(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Tall tall : crops()) {
            for (int age = 0; age < TallCropBlock.MAX_AGE; age++) {
                plant(helper, tall, age);
                level.setBlockAndUpdate(helper.absolutePos(LOWER), tall.crop().getStateForAge(age + 1));
                assertCrop(helper, tall, age + 1, "벌이 아랫칸을 키움");
                if (age >= TallCropBlock.DOUBLE_FROM_AGE) {
                    plant(helper, tall, age);
                    level.setBlockAndUpdate(helper.absolutePos(UPPER), tall.crop().getStateForAge(age + 1));
                    assertCrop(helper, tall, age + 1, "벌이 윗칸을 키움");
                }
            }
            plant(helper, tall, 0);
            helper.setBlock(UPPER, Blocks.STONE);
            level.setBlockAndUpdate(helper.absolutePos(LOWER), tall.crop().getStateForAge(1));
            helper.assertBlockPresent(Blocks.STONE, UPPER);
            helper.assertBlockProperty(LOWER, TallCropBlock.AGE, 0);
        }
        helper.succeed();
    }

    /** 주민은 아랫칸을 부수고, 플레이어는 아무 칸이나 부순다. 수확물은 늘 한 번만, 크리에이티브에서는 나오지 않는다. */
    @GameTest(template = EMPTY)
    public static void breakingDropsOnce(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Tall corn = crops().getFirst();
        plant(helper, corn, TallCropBlock.MAX_AGE);
        level.destroyBlock(helper.absolutePos(LOWER), true);
        assertBroken(helper, 1, "주민");
        for (GameType mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
            for (BlockPos broken : List.of(LOWER, UPPER)) {
                plant(helper, corn, TallCropBlock.MAX_AGE);
                Player player = helper.makeMockPlayer(mode);
                BlockPos pos = helper.absolutePos(broken);
                BlockState state = level.getBlockState(pos);
                BlockState removed = state.getBlock().playerWillDestroy(level, pos, state, player);
                level.removeBlock(pos, false);
                if (mode == GameType.SURVIVAL) {
                    state.getBlock().playerDestroy(level, player, pos, removed, null, ItemStack.EMPTY);
                }
                assertBroken(helper, mode == GameType.SURVIVAL ? 1 : 0, mode + " " + broken);
            }
        }
        helper.succeed();
    }

    private static void assertBroken(GameTestHelper helper, int corn, String what) {
        helper.assertBlockPresent(Blocks.AIR, LOWER);
        helper.assertBlockPresent(Blocks.AIR, UPPER);
        helper.assertValueEqual(dropped(helper, ModItems.CORN.get()), corn, what + " 옥수수 수");
    }
}
