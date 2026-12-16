package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.SoilBoundCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 공허감자: 화염고추와 같은 틀(SoilBoundCropBlock)을 엔드 토양에. 감자처럼 수확물을 그대로 심는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VoidPotatoGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();

    private VoidPotatoGameTests() {
    }

    private static BlockState soil(int energy) {
        return ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, energy);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 공허감자는 엔드 토양 윗면에만 심긴다. 경작지에도, 화산 토양에도 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void voidPotatoPlantsOnlyOnEndSoil(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.VOID_POTATO.get(), 2));
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);

        helper.setBlock(SOIL, Blocks.FARMLAND);
        helper.useBlock(SOIL, player, top);
        helper.assertBlockNotPresent(ModBlocks.VOID_POTATO_CROP.get(), CROP);
        helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, 7));
        helper.useBlock(SOIL, player, top);
        helper.assertBlockNotPresent(ModBlocks.VOID_POTATO_CROP.get(), CROP);

        helper.setBlock(SOIL, soil(0));
        helper.useBlock(SOIL, player, top);
        helper.assertBlockPresent(ModBlocks.VOID_POTATO_CROP.get(), CROP);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "공허감자 하나가 쓰인다");
        helper.succeed();
    }

    /** 에너지 없는 땅에서는 자라지 않고 (작물은 살아 있다), 에너지를 받은 땅에서는 자란다. 공허 비료도 그때만. */
    @GameTest(template = "empty_5x4x5")
    public static void voidPotatoNeedsEnergizedSoil(GameTestHelper helper) {
        // 게임 테스트는 오버월드에서 돈다: 엔드 작물은 엔드 온실 유리 아래에서 키운다.
        helper.setBlock(CROP.above(), ModBlocks.END_GREENHOUSE_GLASS.get());
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.setBlock(SOIL, soil(0));
        helper.setBlock(CROP, ModBlocks.VOID_POTATO_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, crop),
                "에너지 없으면 공허 비료가 안 듣는다");

        helper.setBlock(SOIL, soil(2));
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, crop),
                "에너지가 있으면 듣는다");
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 1);

        helper.setBlock(SOIL, soil(EndSoilBlock.MAX_ENERGY));
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.assertTrue(ModBlocks.VOID_POTATO_CROP.get().isSoilCharged(level, crop), "에너지 받은 땅");
        helper.succeed();
    }

    /** 다 자라면 바닐라 감자처럼 공허감자 2~5개, 덜 자라면 하나. 화염고추는 엔드 토양에 못 산다. 땅이 사라지면 작물이 부서진다. */
    @GameTest(template = "empty_5x4x5")
    public static void voidPotatoHarvest(GameTestHelper helper) {
        helper.setBlock(SOIL, soil(EndSoilBlock.MAX_ENERGY));
        SoilBoundCropBlock crop = ModBlocks.VOID_POTATO_CROP.get();
        BlockPos abs = helper.absolutePos(CROP);
        for (int i = 0; i < 20; i++) {
            List<ItemStack> ripe = Block.getDrops(crop.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
            int count = ripe.stream().filter(s -> s.is(ModItems.VOID_POTATO.get())).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(count >= 2 && count <= 5 && ripe.stream().allMatch(s -> s.is(ModItems.VOID_POTATO.get())),
                    "다 자라면 공허감자 2~5개: " + ripe);
        }
        List<ItemStack> young = Block.getDrops(crop.defaultBlockState(), helper.getLevel(), abs, null);
        helper.assertTrue(young.size() == 1 && young.get(0).is(ModItems.VOID_POTATO.get()) && young.get(0).getCount() == 1,
                "덜 자라면 하나: " + young);
        helper.assertFalse(ModBlocks.FLAME_PEPPER_CROP.get().defaultBlockState().canSurvive(helper.getLevel(), abs),
                "화염고추는 엔드 토양에 못 산다");

        helper.setBlock(CROP, crop);
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.succeedWhen(() -> helper.assertBlockNotPresent(crop, CROP));
    }

    /** 야생 공허감자는 엔드 돌 위에만 선다. 부수면 공허감자가 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildVoidPotatoGrowsOnEndStone(GameTestHelper helper) {
        BlockState wild = ModBlocks.WILD_VOID_POTATO.get().defaultBlockState();
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(CROP);
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.assertTrue(wild.canSurvive(level, abs), "엔드 돌 위");
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.assertFalse(wild.canSurvive(level, abs), "흙 위는 안 된다");

        List<ItemStack> drops = Block.getDrops(wild, level, abs, null);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(ModItems.VOID_POTATO.get())), "공허감자가 나온다: " + drops);
        helper.succeed();
    }

    /** 공허감자는 날로 먹을 수 있고, 화로·훈연기·모닥불에서 구운 공허감자가 된다 (바닐라 감자와 같은 수치). */
    @GameTest(template = "empty_5x4x5")
    public static void voidPotatoBakes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        SingleRecipeInput input = new SingleRecipeInput(new ItemStack(ModItems.VOID_POTATO.get()));
        for (RecipeType<?> type : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            @SuppressWarnings("unchecked")
            RecipeType<net.minecraft.world.item.crafting.AbstractCookingRecipe> cooking =
                    (RecipeType<net.minecraft.world.item.crafting.AbstractCookingRecipe>) type;
            ItemStack result = level.getRecipeManager().getRecipeFor(cooking, input, level)
                    .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(ModItems.BAKED_VOID_POTATO.get()), type + ": " + result);
        }
        helper.assertTrue(new ItemStack(ModItems.VOID_POTATO.get()).get(DataComponents.FOOD).nutrition()
                == new ItemStack(Items.POTATO).get(DataComponents.FOOD).nutrition(), "날것은 감자와 같다");
        helper.assertTrue(new ItemStack(ModItems.BAKED_VOID_POTATO.get()).get(DataComponents.FOOD).nutrition()
                == new ItemStack(Items.BAKED_POTATO).get(DataComponents.FOOD).nutrition(), "구운 것은 구운 감자와 같다");
        helper.succeed();
    }
}
