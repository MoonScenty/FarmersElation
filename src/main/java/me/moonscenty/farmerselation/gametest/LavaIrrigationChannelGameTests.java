package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.LavaIrrigationChannelBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LavaIrrigationChannelGameTests {
    private static final BlockPos CHANNEL = new BlockPos(1, 1, 2);
    private static final BlockPos SOIL = CHANNEL.east(3);

    private LavaIrrigationChannelGameTests() {
    }

    private static Player holding(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player;
    }

    private static BlockState channel(boolean filled) {
        return ModBlocks.LAVA_IRRIGATION_CHANNEL.get().defaultBlockState().setValue(LavaIrrigationChannelBlock.FILLED, filled);
    }

    /** 용암 양동이로 누르면 채워지고 빈 양동이가 남는다. 빈 양동이로 누르면 다시 용암 양동이가 된다. 용암이 흘러나오지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void bucketsFillAndEmptyTheChannel(GameTestHelper helper) {
        helper.setBlock(CHANNEL, channel(false));
        Player player = holding(helper, new ItemStack(Items.LAVA_BUCKET));
        helper.useBlock(CHANNEL, player);
        helper.assertBlockProperty(CHANNEL, LavaIrrigationChannelBlock.FILLED, true);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "빈 양동이가 남는다: " + player.getMainHandItem());
        helper.assertTrue(helper.getBlockState(CHANNEL).getLightEmission() == LavaIrrigationChannelBlock.FILLED_LIGHT,
                "찬 관개로는 용암처럼 밝다");
        helper.assertTrue(channel(false).getLightEmission() == 0, "빈 관개로는 빛이 없다");

        // 이미 찼으면 용암 양동이를 또 붓지 않는다.
        Player another = holding(helper, new ItemStack(Items.LAVA_BUCKET));
        helper.useBlock(CHANNEL, another);
        helper.assertTrue(another.getMainHandItem().is(Items.LAVA_BUCKET), "찬 관개로에는 붓지 않는다");

        helper.useBlock(CHANNEL, player);
        helper.assertBlockProperty(CHANNEL, LavaIrrigationChannelBlock.FILLED, false);
        helper.assertTrue(player.getMainHandItem().is(Items.LAVA_BUCKET), "용암을 떠낸다: " + player.getMainHandItem());

        helper.assertBlockPresent(Blocks.AIR, CHANNEL.above());
        helper.assertBlockPresent(Blocks.AIR, CHANNEL.east());
        helper.succeed();
    }

    /** 옆에 관개로를 놓으면 서로 이어지고, 하나를 부수면 다시 막힌다. 위아래는 잇지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void channelsConnectSideBySide(GameTestHelper helper) {
        Player player = holding(helper, new ItemStack(ModItems.LAVA_IRRIGATION_CHANNEL.get(), 2));
        BlockPos floor = CHANNEL.below();
        helper.setBlock(floor, Blocks.STONE);
        helper.setBlock(floor.east(), Blocks.STONE);
        // 바닥 윗면을 눌러 놓는다 (실제로 손으로 놓는 경로).
        helper.placeAt(player, player.getMainHandItem(), floor, net.minecraft.core.Direction.UP);
        helper.placeAt(player, player.getMainHandItem(), floor.east(), net.minecraft.core.Direction.UP);
        helper.assertBlockProperty(CHANNEL, LavaIrrigationChannelBlock.EAST, true);
        helper.assertBlockProperty(CHANNEL.east(), LavaIrrigationChannelBlock.WEST, true);
        helper.assertBlockProperty(CHANNEL, LavaIrrigationChannelBlock.NORTH, false);

        helper.setBlock(CHANNEL.east(), Blocks.AIR);
        helper.assertBlockProperty(CHANNEL, LavaIrrigationChannelBlock.EAST, false);
        helper.succeed();
    }

    /** 용암이 찬 관개로만 가로 4칸 안의 화산 토양을 달군다. 빈 관개로는 열원이 아니다. */
    @GameTest(template = "empty_5x4x5")
    public static void onlyFilledChannelHeatsSoil(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos soil = helper.absolutePos(SOIL);
        helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get());
        helper.setBlock(CHANNEL, channel(false));
        helper.assertFalse(VolcanicSoilBlock.isNearHeat(level, soil), "빈 관개로는 열원이 아니다");

        helper.setBlock(CHANNEL, channel(true));
        helper.assertTrue(VolcanicSoilBlock.isNearHeat(level, soil), "찬 관개로는 열원이다");
        level.getBlockState(soil).randomTick(level, soil, level.random);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT);
        helper.succeed();
    }

    /** 찬 관개로 위에는 설 수 있다 (용암 높이 13). 빈 관개로는 바닥(10)까지 빠진다. 부수면 빈 관개로 하나가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void channelShapeAndDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(CHANNEL);
        helper.setBlock(CHANNEL, channel(true));
        double filledTop = helper.getBlockState(CHANNEL).getCollisionShape(level, abs).max(net.minecraft.core.Direction.Axis.Y);
        helper.assertTrue(Math.abs(filledTop - 15 / 16.0) < 1e-6, "테두리까지 15: " + filledTop);
        double filledCenter = helper.getBlockState(CHANNEL).getCollisionShape(level, abs)
                .clip(new net.minecraft.world.phys.Vec3(abs.getX() + 0.5, abs.getY() + 1, abs.getZ() + 0.5),
                        new net.minecraft.world.phys.Vec3(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5), abs)
                .getLocation().y - abs.getY();
        helper.assertTrue(Math.abs(filledCenter - 13 / 16.0) < 1e-6, "찬 관개로 가운데는 13: " + filledCenter);

        helper.setBlock(CHANNEL, channel(false));
        double emptyCenter = helper.getBlockState(CHANNEL).getCollisionShape(level, abs)
                .clip(new net.minecraft.world.phys.Vec3(abs.getX() + 0.5, abs.getY() + 1, abs.getZ() + 0.5),
                        new net.minecraft.world.phys.Vec3(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5), abs)
                .getLocation().y - abs.getY();
        helper.assertTrue(Math.abs(emptyCenter - 10 / 16.0) < 1e-6, "빈 관개로 가운데는 10: " + emptyCenter);

        List<ItemStack> drops = Block.getDrops(channel(true), level, abs, null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.LAVA_IRRIGATION_CHANNEL.get())
                && drops.get(0).getCount() == 1, "관개로 하나: " + drops);
        helper.succeed();
    }

    /** 윤나는 흑암 벽돌 다섯 (B B / BBB)으로 관개로 둘. */
    @GameTest(template = "empty_5x4x5")
    public static void lavaIrrigationChannelIsCraftable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack b = new ItemStack(Items.POLISHED_BLACKSTONE_BRICKS);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(b, ItemStack.EMPTY, b, b, b, b));
        ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.LAVA_IRRIGATION_CHANNEL.get()) && result.getCount() == 2, "관개로 둘: " + result);
        helper.succeed();
    }
}
