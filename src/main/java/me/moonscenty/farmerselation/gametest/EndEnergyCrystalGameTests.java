package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndEnergyCrystalBlock;
import me.moonscenty.farmerselation.block.EndSoilBlock;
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
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndEnergyCrystalGameTests {
    private static final BlockPos CRYSTAL = new BlockPos(1, 2, 2);
    /** 결정은 엔드 돌 한 칸 위에 올려 두니, 토양은 한 칸 아래 줄 (범위: 같은 높이와 한 칸 위). */
    private static final BlockPos SOIL = new BlockPos(3, 1, 2);

    private EndEnergyCrystalGameTests() {
    }

    private static BlockState crystal(int charge) {
        return ModBlocks.END_ENERGY_CRYSTAL.get().defaultBlockState().setValue(EndEnergyCrystalBlock.CHARGE, charge);
    }

    /** 코러스 열매로 누를 때마다 충전이 하나 오르고 열매를 하나 쓴다. 가득 차면 더 쓰지 않는다. 다른 것으로는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void chorusFruitChargesTheCrystal(GameTestHelper helper) {
        helper.setBlock(CRYSTAL, crystal(0));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POPPED_CHORUS_FRUIT, 3));
        helper.useBlock(CRYSTAL, player);
        helper.assertBlockProperty(CRYSTAL, EndEnergyCrystalBlock.CHARGE, 0);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHORUS_FRUIT, 6));
        helper.useBlock(CRYSTAL, player);
        helper.assertBlockProperty(CRYSTAL, EndEnergyCrystalBlock.CHARGE, 1);
        helper.assertTrue(player.getMainHandItem().getCount() == 5, "열매 하나를 쓴다");
        for (int i = 0; i < EndEnergyCrystalBlock.MAX_CHARGE + 1; i++) {
            helper.useBlock(CRYSTAL, player);
        }
        helper.assertBlockProperty(CRYSTAL, EndEnergyCrystalBlock.CHARGE, EndEnergyCrystalBlock.MAX_CHARGE);
        helper.assertTrue(player.getMainHandItem().getCount() == 6 - EndEnergyCrystalBlock.MAX_CHARGE,
                "가득 차면 열매를 더 쓰지 않는다: " + player.getMainHandItem());
        helper.succeed();
    }

    /** 충전된 결정만 에너지원이다: 한 칸 아래 줄 엔드 토양까지 가득 채운다. 빈 결정은 아니다. 빛도 충전됐을 때만. */
    @GameTest(template = "empty_5x4x5")
    public static void onlyChargedCrystalEnergizesSoil(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos soil = helper.absolutePos(SOIL);
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get());
        helper.setBlock(CRYSTAL, crystal(0));
        helper.assertFalse(EndSoilBlock.isNearEnergy(level, soil), "빈 결정은 에너지원이 아니다");
        helper.assertTrue(crystal(0).getLightEmission() == 0, "빈 결정은 빛이 없다");

        helper.setBlock(CRYSTAL, crystal(1));
        helper.assertTrue(EndSoilBlock.isNearEnergy(level, soil), "충전된 결정은 에너지원이다");
        helper.assertTrue(helper.getBlockState(CRYSTAL).getLightEmission() == EndEnergyCrystalBlock.CHARGED_LIGHT,
                "충전된 결정은 빛난다");
        level.getBlockState(soil).randomTick(level, soil, level.random);
        helper.assertBlockProperty(SOIL, EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY);
        helper.succeed();
    }

    /** 무작위 틱을 받으면 조금씩 닳아 결국 빈 결정이 된다. 빈 결정은 무작위 틱을 받지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalDrainsOverTime(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(CRYSTAL);
        helper.setBlock(CRYSTAL, crystal(EndEnergyCrystalBlock.MAX_CHARGE));
        helper.assertTrue(crystal(1).isRandomlyTicking() && !crystal(0).isRandomlyTicking(), "충전됐을 때만 닳는다");
        int ticks = 0;
        while (EndEnergyCrystalBlock.isCharged(level.getBlockState(abs)) && ticks < 2000) {
            level.getBlockState(abs).randomTick(level, abs, level.random);
            ticks++;
        }
        helper.assertBlockProperty(CRYSTAL, EndEnergyCrystalBlock.CHARGE, 0);
        // 넷이 닳는 데 평균 32번. 한 번에 다 닳지는 않는다.
        helper.assertTrue(ticks > EndEnergyCrystalBlock.MAX_CHARGE, "한 번에 다 닳지 않는다: " + ticks);
        helper.succeed();
    }

    /** 부수면 빈 결정 하나가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalDropsEmpty(GameTestHelper helper) {
        List<ItemStack> drops = Block.getDrops(crystal(EndEnergyCrystalBlock.MAX_CHARGE), helper.getLevel(),
                helper.absolutePos(CRYSTAL), null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.END_ENERGY_CRYSTAL.get())
                && drops.get(0).getCount() == 1, "결정 하나: " + drops);
        helper.succeed();
    }

    /** 튀긴 코러스 열매 셋, 퍼퍼 블록 하나, 엔드 돌 벽돌 셋 ( C / CPC / BBB). */
    @GameTest(template = "empty_5x4x5")
    public static void endEnergyCrystalIsCraftable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack c = new ItemStack(Items.POPPED_CHORUS_FRUIT);
        ItemStack p = new ItemStack(Items.PURPUR_BLOCK);
        ItemStack b = new ItemStack(Items.END_STONE_BRICKS);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, c, ItemStack.EMPTY, c, p, c, b, b, b));
        ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.END_ENERGY_CRYSTAL.get()) && result.getCount() == 1, "결정 하나: " + result);
        helper.succeed();
    }
}
