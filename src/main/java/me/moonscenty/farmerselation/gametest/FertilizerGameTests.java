package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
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
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 차원 비료: 차원 작물에는 뼛가루가 듣지 않고, 마그마 비료(네더)·공허 비료(엔드)만 듣는다.
 * 게임 테스트는 오버월드라 작물 위에 맞는 온실 유리를 둔다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FertilizerGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();
    private static final BlockPos ROOF = CROP.above();

    private FertilizerGameTests() {
    }

    private static void flamePepperField(GameTestHelper helper) {
        helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState()
                .setValue(VolcanicSoilBlock.HEAT, VolcanicSoilBlock.MAX_HEAT));
        helper.setBlock(CROP, ModBlocks.FLAME_PEPPER_CROP.get());
        helper.setBlock(ROOF, ModBlocks.NETHER_GREENHOUSE_GLASS.get());
    }

    /** 뼛가루는 차원 작물에 안 듣고, 공허 비료도 네더 작물에는 안 듣는다. 마그마 비료를 손에 들고 누르면 한 단계 자라고 하나를 쓴다. */
    @GameTest(template = "empty_5x4x5")
    public static void magmaFertilizerGrowsNetherCrops(GameTestHelper helper) {
        flamePepperField(helper);
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.assertFalse(BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, crop), "뼛가루는 안 듣는다");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.VOID_FERTILIZER.get(), 3));
        helper.useBlock(CROP, player);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.assertTrue(player.getMainHandItem().getCount() == 3, "안 들으면 쓰지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MAGMA_FERTILIZER.get(), 3));
        helper.useBlock(CROP, player);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 1);
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "하나를 쓴다");
        helper.useBlock(CROP, player);
        helper.useBlock(CROP, player);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "세 번 다 썼다");
        helper.succeed();
    }

    /** 공허 비료는 엔드 작물(공허감자, 공허포도 덩굴)에 듣고, 마그마 비료는 안 듣는다. 오버월드 작물에는 둘 다 안 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void voidFertilizerGrowsEndCrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.setBlock(SOIL, ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, EndSoilBlock.MAX_ENERGY));
        helper.setBlock(CROP, ModBlocks.VOID_POTATO_CROP.get());
        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.assertFalse(me.moonscenty.farmerselation.item.DimensionFertilizerItem.fertilize(
                new ItemStack(ModItems.MAGMA_FERTILIZER.get()), level, crop), "마그마 비료는 엔드 작물에 안 듣는다");
        helper.assertTrue(me.moonscenty.farmerselation.item.DimensionFertilizerItem.fertilize(
                new ItemStack(ModItems.VOID_FERTILIZER.get()), level, crop), "공허 비료는 듣는다");
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 1);

        // 공허포도 덩굴: 엔드 돌 위 지지대, 뼛가루는 안 듣고 공허 비료는 듣는다.
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.setBlock(CROP, ModBlocks.VOID_GRAPE_VINE.get());
        helper.assertFalse(BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, crop), "뼛가루는 차원 포도에 안 듣는다");
        helper.assertTrue(me.moonscenty.farmerselation.item.DimensionFertilizerItem.fertilize(
                new ItemStack(ModItems.VOID_FERTILIZER.get()), level, crop), "공허 비료는 공허포도에 듣는다");
        helper.assertBlockProperty(CROP, GrapeVineBlock.AGE, 1);

        // 오버월드 밀에는 차원 비료가 안 듣는다 (뼛가루는 그대로 듣는다).
        helper.setBlock(ROOF, Blocks.AIR);
        helper.setBlock(SOIL, Blocks.FARMLAND);
        helper.setBlock(CROP, Blocks.WHEAT);
        helper.assertFalse(me.moonscenty.farmerselation.item.DimensionFertilizerItem.fertilize(
                new ItemStack(ModItems.VOID_FERTILIZER.get()), level, crop), "밀에는 안 듣는다");
        helper.assertTrue(BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, crop), "밀에는 뼛가루가 듣는다");
        helper.succeed();
    }

    /** 발사기에 넣은 마그마 비료는 앞 칸의 화염고추에 뿌려진다. */
    @GameTest(template = "empty_5x4x5")
    public static void dispenserSpreadsMagmaFertilizer(GameTestHelper helper) {
        flamePepperField(helper);
        BlockPos dispenser = CROP.west();
        helper.setBlock(dispenser.below(), Blocks.STONE);
        helper.setBlock(dispenser, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        DispenserBlockEntity entity = (DispenserBlockEntity) helper.getBlockEntity(dispenser);
        entity.setItem(0, new ItemStack(ModItems.MAGMA_FERTILIZER.get(), 2));
        helper.setBlock(dispenser.west(), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> {
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 1);
            helper.assertTrue(entity.getItem(0).getCount() == 1, "하나를 쓴다");
        });
    }

    /** 블레이즈 가루 + 뼛가루 -> 마그마 비료 둘, 엔더 진주 + 뼛가루 -> 공허 비료 둘. */
    @GameTest(template = "empty_5x4x5")
    public static void fertilizerRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (var pair : List.of(List.of(Items.BLAZE_POWDER, ModItems.MAGMA_FERTILIZER.get()),
                List.of(Items.ENDER_PEARL, ModItems.VOID_FERTILIZER.get()))) {
            CraftingInput grid = CraftingInput.of(2, 1, List.of(new ItemStack(pair.get(0)), new ItemStack(Items.BONE_MEAL)));
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(pair.get(1)) && result.getCount() == 2, "비료 둘: " + result);
        }
        helper.succeed();
    }
}
