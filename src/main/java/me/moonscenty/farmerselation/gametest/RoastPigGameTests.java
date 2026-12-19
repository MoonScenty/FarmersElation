package me.moonscenty.farmerselation.gametest;

import java.util.stream.Stream;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 통돼지구이 (연회 음식): 화덕에 굽고, 4인분을 그릇으로 떠 가며, 다 먹은 쟁반는 치우면 그릇이 나온다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RoastPigGameTests {
    private static final BlockPos TABLE = new BlockPos(2, 1, 2);
    private static final BlockPos FEAST = TABLE.above();

    private RoastPigGameTests() {
    }

    private static int servingsIn(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ROAST_PIG.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int servings(GameTestHelper helper) {
        return helper.getBlockState(FEAST).getValue(FeastBlock.SERVINGS);
    }

    /** 제작대에서 손질해(빈 꿀병이 남는다) 화덕에 구우면 통돼지구이 블록. */
    @GameTest(template = "empty_5x4x5")
    public static void roastPigIsStuffedThenBaked(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = CraftingInput.of(3, 3, Stream.of(vectorwing.farmersdelight.common.registry.ModItems.ONION.get(), Items.APPLE,
                ModItems.GARLIC.get(), Items.PORKCHOP, Items.PORKCHOP, Items.PORKCHOP, Items.HONEY_BOTTLE, Items.PORKCHOP, Items.BOWL).map(ItemStack::new).toList());
        ItemStack raw = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(raw.is(ModItems.RAW_ROAST_PIG.get()), "손질한 통돼지: " + raw);
        helper.assertTrue(level.getRecipeManager().getRemainingItemsFor(RecipeType.CRAFTING, grid, level).stream()
                .anyMatch(s -> s.is(Items.GLASS_BOTTLE)), "꿀병이 남는다");
        SingleRecipeInput input = new SingleRecipeInput(raw);
        ItemStack baked = level.getRecipeManager().getRecipeFor(ModRecipes.BAKING.get(), input, level).orElseThrow()
                .value().assemble(input, level.registryAccess());
        helper.assertTrue(baked.is(ModItems.ROAST_PIG_BLOCK.get()), "통돼지구이: " + baked);
        helper.succeed();
    }

    /** 그릇 없이는 떠 가지 못한다. 두 사람이 번갈아 떠 가도 4인분만 나오고, 다 먹은 쟁반를 치우면 그릇 하나. */
    @GameTest(template = "empty_5x4x5")
    public static void roastPigServesFourBowlsThenClears(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.STONE);
        helper.setBlock(FEAST, ModBlocks.ROAST_PIG_BLOCK.get().defaultBlockState());
        helper.assertTrue(servings(helper) == 4, "4인분");

        Player empty = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(FEAST, empty);
        helper.assertTrue(servings(helper) == 4 && servingsIn(empty) == 0, "그릇 없이는 떠 가지 못한다");

        Player a = helper.makeMockPlayer(GameType.SURVIVAL);
        Player b = helper.makeMockPlayer(GameType.SURVIVAL);
        a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL, 8));
        b.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL, 8));
        for (int i = 0; i < 2; i++) {
            helper.useBlock(FEAST, a);
            helper.useBlock(FEAST, b);
        }
        helper.assertTrue(servingsIn(a) + servingsIn(b) == 4, "모두 4인분: " + (servingsIn(a) + servingsIn(b)));
        helper.assertTrue(a.getMainHandItem().getCount() + b.getMainHandItem().getCount() == 12, "그릇 넷을 썼다");
        helper.assertTrue(helper.getBlockState(FEAST).is(ModBlocks.ROAST_PIG_BLOCK.get()) && servings(helper) == 0,
                "빈 쟁반가 남았다");

        helper.useBlock(FEAST, a);
        helper.assertBlockPresent(Blocks.AIR, FEAST);
        helper.assertTrue(helper.getEntities(EntityType.ITEM, FEAST, 2.0).stream().anyMatch(e -> e.getItem().is(Items.BOWL)),
                "치우면 그릇");
        BlockState full = ModBlocks.ROAST_PIG_BLOCK.get().defaultBlockState();
        helper.assertTrue(Block.getDrops(full, helper.getLevel(), helper.absolutePos(FEAST), null).stream()
                .anyMatch(s -> s.is(ModItems.ROAST_PIG_BLOCK.get())), "다 찬 채 부수면 그대로");
        helper.succeed();
    }

    /** 한 그릇을 먹으면 배고픔 16, 영양 5분, 빈 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void roastPigFeeds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        ItemStack left = new ItemStack(ModItems.ROAST_PIG.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(left.is(Items.BOWL), "빈 그릇: " + left);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 18, "배고픔 16: " + player.getFoodData().getFoodLevel());
        var nourishment = player.getEffect(ModEffects.NOURISHMENT);
        helper.assertTrue(nourishment != null && nourishment.getDuration() == 6000, "영양 5분: " + nourishment);
        helper.succeed();
    }
}
