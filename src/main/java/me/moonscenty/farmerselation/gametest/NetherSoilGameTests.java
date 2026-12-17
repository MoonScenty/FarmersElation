package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.AshCompostBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.NyliumFarmlandBlock;
import me.moonscenty.farmerselation.block.RichSoulSoilBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 네더 흙 (설계 문서 6.2): 진홍빛·뒤틀린 경작지, 비옥한 현무암·화산 토양, 비옥한 영혼 흙, 재 퇴비. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherSoilGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos ABOVE = SOIL.above();
    /** 기운의 원천을 둘 자리: 땅에서 가로 두 칸, 한 칸 위 (찾는 범위 안). */
    private static final BlockPos SOURCE = SOIL.offset(2, 1, 0);

    private NetherSoilGameTests() {
    }

    private static Player hoePlayer(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE));
        return player;
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 괭이로 진홍빛·뒤틀린 나일리움을 갈면 그 숲의 경작지, 비옥한 현무암을 갈면 비옥한 화산 토양이 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void hoeTillsNetherSoils(GameTestHelper helper) {
        Player player = hoePlayer(helper);
        helper.setBlock(SOIL, Blocks.CRIMSON_NYLIUM);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.CRIMSON_FARMLAND.get(), SOIL);
        helper.assertBlockProperty(SOIL, NyliumFarmlandBlock.SPORES, 0);

        helper.setBlock(SOIL, Blocks.WARPED_NYLIUM);
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.WARPED_FARMLAND.get(), SOIL);

        helper.setBlock(SOIL, ModBlocks.RICH_BASALT.get());
        helper.useBlock(SOIL, player);
        helper.assertBlockPresent(ModBlocks.RICH_VOLCANIC_SOIL.get(), SOIL);
        helper.assertBlockProperty(SOIL, VolcanicSoilBlock.HEAT, 0);
        helper.succeed();
    }

    /** 진홍빛 경작지는 진홍빛 균 근처에서 포자가 가득 차고, 뒤틀린 균으로는 안 찬다. 뒤틀린 경작지는 반대. */
    @GameTest(template = "empty_5x4x5")
    public static void nyliumFarmlandFillsNearItsFungus(GameTestHelper helper) {
        helper.setBlock(SOURCE, Blocks.CRIMSON_FUNGUS);
        helper.setBlock(SOIL, ModBlocks.CRIMSON_FARMLAND.get());
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, NyliumFarmlandBlock.SPORES, NyliumFarmlandBlock.MAX_SPORES);

        helper.setBlock(SOIL, ModBlocks.WARPED_FARMLAND.get().defaultBlockState().setValue(NyliumFarmlandBlock.SPORES, 3));
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, NyliumFarmlandBlock.SPORES, 2);

        helper.setBlock(SOURCE, Blocks.WARPED_ROOTS);
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, NyliumFarmlandBlock.SPORES, NyliumFarmlandBlock.MAX_SPORES);
        helper.succeed();
    }

    /** 균이 없으면 포자가 빠지고, 다 빠지면 나일리움으로 돌아간다. 부수면 네더랙이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void nyliumFarmlandDriesBackToNylium(GameTestHelper helper) {
        helper.setBlock(SOIL, ModBlocks.CRIMSON_FARMLAND.get().defaultBlockState().setValue(NyliumFarmlandBlock.SPORES, 1));
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, NyliumFarmlandBlock.SPORES, 0);
        randomTicks(helper, SOIL, 1);
        helper.assertBlockPresent(Blocks.CRIMSON_NYLIUM, SOIL);

        List<ItemStack> drops = Block.getDrops(ModBlocks.WARPED_FARMLAND.get().defaultBlockState(), helper.getLevel(),
                helper.absolutePos(SOIL), null, null, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.NETHERRACK), "네더랙이 나온다: " + drops);
        helper.succeed();
    }

    /** 비옥한 영혼 흙은 영혼 횃불 근처에서 영혼이 차고, 다 빠져도 위가 막혀도 영혼 흙으로 돌아가지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void richSoulSoilChargesAndStays(GameTestHelper helper) {
        helper.setBlock(SOURCE, Blocks.SOUL_TORCH);
        helper.setBlock(SOIL, ModBlocks.RICH_SOUL_SOIL.get());
        randomTicks(helper, SOIL, 1);
        helper.assertBlockProperty(SOIL, RichSoulSoilBlock.SOUL, RichSoulSoilBlock.MAX_SOUL);

        helper.setBlock(SOURCE, Blocks.AIR);
        helper.setBlock(ABOVE, Blocks.STONE);
        randomTicks(helper, SOIL, 20);
        helper.assertBlockPresent(ModBlocks.RICH_SOUL_SOIL.get(), SOIL);
        helper.assertBlockProperty(SOIL, RichSoulSoilBlock.SOUL, 0);
        helper.assertTrue(ModBlocks.RICH_SOUL_SOIL.get().isRich(), "비옥한 땅");
        helper.succeed();
    }

    /** 재 퇴비는 무작위 틱마다 삭아서, 현무암 위에서는 비옥한 현무암, 영혼 흙 위에서는 비옥한 영혼 흙이 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void ashCompostMaturesByGround(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.BASALT);
        helper.setBlock(ABOVE, ModBlocks.ASH_COMPOST.get());
        randomTicks(helper, ABOVE, 400);
        helper.assertBlockPresent(ModBlocks.RICH_BASALT.get(), ABOVE);

        helper.setBlock(SOIL, Blocks.SOUL_SOIL);
        helper.setBlock(ABOVE, ModBlocks.ASH_COMPOST.get().defaultBlockState()
                .setValue(AshCompostBlock.COMPOSTING, AshCompostBlock.MAX_COMPOSTING));
        randomTicks(helper, ABOVE, 1);
        helper.assertBlockPresent(ModBlocks.RICH_SOUL_SOIL.get(), ABOVE);

        // 맞는 땅이 아니면 다 삭은 채로 기다린다.
        helper.setBlock(SOIL, Blocks.STONE);
        helper.setBlock(ABOVE, ModBlocks.ASH_COMPOST.get().defaultBlockState()
                .setValue(AshCompostBlock.COMPOSTING, AshCompostBlock.MAX_COMPOSTING));
        randomTicks(helper, ABOVE, 20);
        helper.assertBlockPresent(ModBlocks.ASH_COMPOST.get(), ABOVE);
        helper.succeed();
    }

    /** 화염고추는 비옥한 화산 토양에도 심기고 자란다. 다 식은 비옥한 화산 토양은 비옥한 현무암으로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherCropsGrowOnRichVolcanicSoil(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.FLAME_PEPPER_SEEDS.get()));
        BlockPos abs = helper.absolutePos(SOIL);
        helper.setBlock(SOIL, ModBlocks.RICH_VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT,
                VolcanicSoilBlock.MAX_HEAT));
        helper.useBlock(SOIL, player, new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false));
        helper.assertBlockPresent(ModBlocks.FLAME_PEPPER_CROP.get(), ABOVE);

        helper.setBlock(ABOVE.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        randomTicks(helper, ABOVE, 400);
        helper.assertBlockProperty(ABOVE, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);

        helper.setBlock(ABOVE, Blocks.AIR);
        helper.setBlock(ABOVE.above(), Blocks.AIR);
        helper.setBlock(SOIL, ModBlocks.RICH_VOLCANIC_SOIL.get());
        randomTicks(helper, SOIL, 1);
        helper.assertBlockPresent(ModBlocks.RICH_BASALT.get(), SOIL);
        helper.succeed();
    }

    /** 재 퇴비: 영혼 흙, 숯 둘, 네더 사마귀 둘, 뼛가루 넷. */
    @GameTest(template = "empty_5x4x5")
    public static void ashCompostRecipe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<ItemStack> items = new ArrayList<>(List.of(new ItemStack(Items.SOUL_SOIL),
                new ItemStack(Items.CHARCOAL), new ItemStack(Items.CHARCOAL),
                new ItemStack(Items.NETHER_WART), new ItemStack(Items.NETHER_WART)));
        items.addAll(Collections.nCopies(4, new ItemStack(Items.BONE_MEAL)));
        CraftingInput grid = CraftingInput.of(3, 3, items);
        ItemStack out = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(out.is(ModItems.ASH_COMPOST.get()), "재 퇴비: " + out);
        helper.succeed();
    }
}
