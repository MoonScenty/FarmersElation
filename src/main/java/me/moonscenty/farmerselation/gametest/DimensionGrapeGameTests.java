package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
/** 차원 포도 품종 (네더 진홍포도·영혼포도, 엔드 공허포도·별빛포도): 자기 땅에 심기, 빛 없이 자라기, 덤불, 주스·와인. */
public final class DimensionGrapeGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 0, 2);
    private static final BlockPos TRELLIS = new BlockPos(2, 1, 2);

    private DimensionGrapeGameTests() {
    }

    private static void plant(GameTestHelper helper, Player player, net.minecraft.world.level.block.Block soil,
                              net.minecraft.world.item.Item grape) {
        helper.setBlock(SOIL, soil);
        helper.setBlock(TRELLIS, ModBlocks.GRAPE_TRELLIS.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(grape));
        helper.useBlock(TRELLIS, player);
    }

    /** 진홍포도는 나일리움 위 지지대에만 심긴다. 흙 위에는 안 되고, 오버월드 포도는 나일리움에 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonGrapeRootsOnNylium(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        plant(helper, player, Blocks.CRIMSON_NYLIUM, ModItems.CRIMSON_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.CRIMSON_GRAPE_VINE.get(), TRELLIS);

        plant(helper, player, Blocks.WARPED_NYLIUM, ModItems.CRIMSON_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.CRIMSON_GRAPE_VINE.get(), TRELLIS);

        plant(helper, player, Blocks.DIRT, ModItems.CRIMSON_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);

        plant(helper, player, Blocks.CRIMSON_NYLIUM, ModItems.RED_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);
        helper.succeed();
    }

    /** 네더 품종은 빛 없이 자라고 불에 타지 않는다. 오버월드 품종은 빛 9가 필요하고 덩굴처럼 탄다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonVineGrowsInDarkAndResistsFire(GameTestHelper helper) {
        GrapeVineBlock crimson = ModBlocks.CRIMSON_GRAPE_VINE.get();
        GrapeVineBlock red = ModBlocks.RED_GRAPE_VINE.get();
        helper.assertTrue(crimson.isDimensional() && crimson.minLight() == 0, "진홍포도는 빛 조건이 없다");
        helper.assertTrue(!red.isDimensional() && red.minLight() == 9, "적포도는 빛 9가 필요하다");
        helper.setBlock(TRELLIS, crimson.defaultBlockState());
        BlockPos abs = helper.absolutePos(TRELLIS);
        helper.assertTrue(crimson.getFlammability(helper.getBlockState(TRELLIS), helper.getLevel(), abs, Direction.UP) == 0,
                "진홍포도 덩굴은 타지 않는다");
        helper.assertTrue(red.getFlammability(red.defaultBlockState(), helper.getLevel(), abs, Direction.UP) > 0,
                "적포도 덩굴은 탄다");
        helper.succeed();
    }

    /** 진홍포도 덤불은 나일리움 위에 서고 흙 위에는 못 선다. 덤불을 부수면 진홍포도가 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonBushStandsOnNylium(GameTestHelper helper) {
        var bush = ModBlocks.CRIMSON_GRAPE_BUSH.get().defaultBlockState();
        helper.setBlock(SOIL, Blocks.CRIMSON_NYLIUM);
        helper.assertTrue(bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "나일리움 위에 선다");
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.assertTrue(!bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "흙 위에는 못 선다");
        helper.succeed();
    }

    /** 진홍포도도 압착기로 짜면 진홍포도 주스가 되고, 주스·와인에 품종 색이 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonGrapePressesToJuice(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager()
                .byKey(FarmersElation.id("pressing/crimson_grape_juice"));
        helper.assertTrue(recipe.isPresent(), "진홍포도 주스 압착 레시피가 있다");
        ItemStack juice = GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.CRIMSON_GRAPE.get());
        helper.assertTrue(juice.get(ModDataComponents.GRAPE.get()) == ModItems.CRIMSON_GRAPE.get(), "주스에 품종이 담긴다");
        helper.assertTrue(ModItems.GRAPE_JUICE.get().color(juice) == 0xB8203A, "진홍포도 주스 색");
        ItemStack wine = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.CRIMSON_GRAPE.get());
        helper.assertTrue(ModItems.AGED_WINE.get().color(wine) == 0x820C20, "진홍빛 와인 색");
        helper.succeed();
    }

    /** 영혼포도는 영혼 모래·흙 위 지지대에만 심긴다. 나일리움이나 흙 위에는 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulGrapeRootsOnSoulSoil(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        plant(helper, player, Blocks.SOUL_SOIL, ModItems.SOUL_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.SOUL_GRAPE_VINE.get(), TRELLIS);

        plant(helper, player, Blocks.SOUL_SAND, ModItems.SOUL_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.SOUL_GRAPE_VINE.get(), TRELLIS);

        plant(helper, player, Blocks.CRIMSON_NYLIUM, ModItems.SOUL_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);

        plant(helper, player, Blocks.DIRT, ModItems.SOUL_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);

        plant(helper, player, Blocks.SOUL_SOIL, ModItems.CRIMSON_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);
        helper.assertTrue(ModBlocks.SOUL_GRAPE_VINE.get().minLight() == 0, "영혼포도도 빛 조건이 없다");
        helper.succeed();
    }

    /** 영혼포도 덤불은 영혼 흙 위에 서고 나일리움 위에는 못 선다. 주스·와인에 품종 색이 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void soulBushAndDrinks(GameTestHelper helper) {
        var bush = ModBlocks.SOUL_GRAPE_BUSH.get().defaultBlockState();
        helper.setBlock(SOIL, Blocks.SOUL_SOIL);
        helper.assertTrue(bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "영혼 흙 위에 선다");
        helper.setBlock(SOIL, Blocks.CRIMSON_NYLIUM);
        helper.assertTrue(!bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "나일리움 위에는 못 선다");
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(FarmersElation.id("pressing/soul_grape_juice")).isPresent(),
                "영혼포도 주스 압착 레시피가 있다");
        ItemStack juice = GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.SOUL_GRAPE.get());
        helper.assertTrue(ModItems.GRAPE_JUICE.get().color(juice) == 0x429E9A, "영혼포도 주스 색");
        ItemStack wine = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.SOUL_GRAPE.get());
        helper.assertTrue(ModItems.AGED_WINE.get().color(wine) == 0x2A6E6A, "영혼 와인 색");
        helper.succeed();
    }

    /** 공허포도는 엔드 돌 위 지지대에만 심기고 빛 없이 자란다. 덤불도 엔드 돌 위에 선다. 주스·와인에 품종 색. */
    @GameTest(template = "empty_5x4x5")
    public static void voidGrapeRootsOnEndStone(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        plant(helper, player, Blocks.END_STONE, ModItems.VOID_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.VOID_GRAPE_VINE.get(), TRELLIS);
        plant(helper, player, Blocks.DIRT, ModItems.VOID_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);
        plant(helper, player, Blocks.END_STONE, ModItems.RED_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);
        helper.assertTrue(ModBlocks.VOID_GRAPE_VINE.get().minLight() == 0, "공허포도도 빛 조건이 없다");

        var bush = ModBlocks.VOID_GRAPE_BUSH.get().defaultBlockState();
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.assertTrue(bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "엔드 돌 위에 선다");
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.assertTrue(!bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "흙 위에는 못 선다");

        ItemStack juice = GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.VOID_GRAPE.get());
        helper.assertTrue(ModItems.GRAPE_JUICE.get().color(juice) == 0x56287A, "공허포도 주스 색");
        ItemStack wine = GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), ModItems.VOID_GRAPE.get());
        helper.assertTrue(ModItems.BOTTLED_WINE.get().color(wine) == 0x5A2A82, "병입 공허 와인 색");
        // 품종이 열 개를 넘어도 기존 품종 색은 그대로.
        helper.assertTrue(ModItems.GRAPE_JUICE.get().color(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(),
                ModItems.RED_GRAPE.get())) == 0xC03A44, "적포도 주스 색");
        helper.succeed();
    }

    /** 별빛포도도 엔드 돌 위 지지대에 심기고, 덤불은 엔드 돌 위에 선다. 주스·와인에 품종 색. */
    @GameTest(template = "empty_5x4x5")
    public static void starlightGrapeRootsOnEndStone(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        plant(helper, player, Blocks.END_STONE, ModItems.STARLIGHT_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.STARLIGHT_GRAPE_VINE.get(), TRELLIS);
        plant(helper, player, Blocks.SOUL_SOIL, ModItems.STARLIGHT_GRAPE.get());
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), TRELLIS);
        helper.assertTrue(ModBlocks.STARLIGHT_GRAPE_VINE.get().isDimensional(), "별빛포도는 차원 품종");

        var bush = ModBlocks.STARLIGHT_GRAPE_BUSH.get().defaultBlockState();
        helper.setBlock(SOIL, Blocks.END_STONE);
        helper.assertTrue(bush.canSurvive(helper.getLevel(), helper.absolutePos(TRELLIS)), "엔드 돌 위에 선다");

        ItemStack juice = GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.STARLIGHT_GRAPE.get());
        helper.assertTrue(ModItems.GRAPE_JUICE.get().color(juice) == 0x9094D6, "별빛포도 주스 색");
        ItemStack wine = GrapeDrinkItem.of(ModItems.GLASS_OF_WINE.get(), ModItems.STARLIGHT_GRAPE.get());
        helper.assertTrue(ModItems.GLASS_OF_WINE.get().color(wine) == 0x5C62A8, "별빛 와인 한 잔 색");
        helper.succeed();
    }
}
