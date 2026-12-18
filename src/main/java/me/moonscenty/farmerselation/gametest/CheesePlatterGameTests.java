package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 치즈 플래터 (연회 음식): 제작대에서 만들고, 빈손으로 4인분을 집어 가며, 다 먹은 판은 치우면 아무것도 남지 않는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CheesePlatterGameTests {
    private static final BlockPos TABLE = new BlockPos(2, 1, 2);
    private static final BlockPos FEAST = TABLE.above();

    private CheesePlatterGameTests() {
    }

    private static int servingsIn(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.CHEESE_PLATTER.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int servings(GameTestHelper helper) {
        return helper.getBlockState(FEAST).getValue(FeastBlock.SERVINGS);
    }

    /** 치즈 조각·포도·치즈 조각 / 빵·훈제 소고기·빵 / 나무 반 블록 → 치즈 플래터. 포도는 품종을 가리지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void cheesePlatterCrafts(GameTestHelper helper) {
        for (var grape : List.of(ModItems.RED_GRAPE.get(), ModItems.VOID_GRAPE.get())) {
            ItemStack c = new ItemStack(ModItems.CHEESE_SLICE.get());
            ItemStack g = new ItemStack(grape);
            ItemStack b = new ItemStack(Items.BREAD);
            ItemStack m = new ItemStack(ModItems.SMOKED_BEEF.get());
            ItemStack s = new ItemStack(Items.SPRUCE_SLAB);
            CraftingInput grid = CraftingInput.of(3, 3, List.of(c, g, c, b, m, b, ItemStack.EMPTY, s, ItemStack.EMPTY));
            ItemStack result = helper.getLevel().getRecipeManager()
                    .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                    .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(ModItems.CHEESE_PLATTER_BLOCK.get()) && result.getCount() == 1,
                    "치즈 플래터가 나와야 한다: " + result);
        }
        helper.succeed();
    }

    /** 두 사람이 번갈아 빈손으로 집어도 4인분만 나온다. 다 먹은 판을 치우면 아무것도 나오지 않는다. 다 찬 채 부수면 블록 그대로. */
    @GameTest(template = "empty_5x4x5")
    public static void platterServesFourByHandThenClears(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.STONE);
        helper.setBlock(FEAST, ModBlocks.CHEESE_PLATTER_BLOCK.get().defaultBlockState());
        helper.assertTrue(servings(helper) == 4, "4인분");

        Player a = helper.makeMockPlayer(GameType.SURVIVAL);
        Player b = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 0; i < 2; i++) {
            helper.useBlock(FEAST, a);
            helper.useBlock(FEAST, b);
        }
        helper.assertTrue(servingsIn(a) + servingsIn(b) == 4, "모두 4인분: " + (servingsIn(a) + servingsIn(b)));
        helper.assertTrue(helper.getBlockState(FEAST).is(ModBlocks.CHEESE_PLATTER_BLOCK.get()) && servings(helper) == 0,
                "빈 판이 남았다");

        helper.useBlock(FEAST, a);
        helper.assertTrue(servingsIn(a) + servingsIn(b) == 4, "다섯 번째는 없다");
        helper.assertBlockPresent(Blocks.AIR, FEAST);
        helper.assertTrue(helper.getEntities(EntityType.ITEM, FEAST, 2.0).isEmpty(), "빈 판을 치우면 아무것도 안 나온다");

        var full = ModBlocks.CHEESE_PLATTER_BLOCK.get().defaultBlockState();
        List<ItemStack> fullDrops = Block.getDrops(full, helper.getLevel(), helper.absolutePos(FEAST), null);
        helper.assertTrue(fullDrops.size() == 1 && fullDrops.get(0).is(ModItems.CHEESE_PLATTER_BLOCK.get()), "다 찬 채 부수면 그대로");
        var half = full.setValue(FeastBlock.SERVINGS, 2);
        helper.assertTrue(Block.getDrops(half, helper.getLevel(), helper.absolutePos(FEAST), null).isEmpty(),
                "집어 가기 시작한 판은 아무것도 안 나온다");
        helper.succeed();
    }

    /** 한 몫을 먹으면 배고픔 12와 편안함 5분, 남는 그릇은 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void cheesePlatterFeeds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        ItemStack left = new ItemStack(ModItems.CHEESE_PLATTER.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(left.isEmpty(), "남는 것이 없다: " + left);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 14, "배고픔 12: " + player.getFoodData().getFoodLevel());
        var comfort = player.getEffect(ModEffects.COMFORT);
        helper.assertTrue(comfort != null && comfort.getDuration() == 6000, "편안함 5분: " + comfort);
        helper.succeed();
    }
}
