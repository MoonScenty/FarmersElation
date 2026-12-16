package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 포도주 소고기찜 (연회 음식): 조리 냄비로 끓이고, 4인분을 그릇으로 떠 가며, 다 먹은 냄비는 치우면 그릇이 나온다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FeastGameTests {
    private static final BlockPos TABLE = new BlockPos(2, 1, 2);
    private static final BlockPos FEAST = TABLE.above();

    private FeastGameTests() {
    }

    private static int servingsIn(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.WINE_BRAISED_BEEF.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int servings(GameTestHelper helper) {
        return helper.getBlockState(FEAST).getValue(FeastBlock.SERVINGS);
    }

    /** 마그마 블록 위 조리 냄비: 날소고기 둘, 양파, 마늘, 갈색 버섯, 와인 한 잔에 그릇 → 연회 블록. 와인 잔은 돌려받는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void wineBraisedBeefCooksInPot(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.MAGMA_BLOCK);
        helper.setBlock(FEAST, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get());
        CookingPotBlockEntity pot = (CookingPotBlockEntity) helper.getBlockEntity(FEAST);
        ItemStackHandler inventory = pot.getInventory();
        ItemStack[] ingredients = {new ItemStack(Items.BEEF), new ItemStack(Items.BEEF),
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.ONION.get()), new ItemStack(ModItems.GARLIC.get()),
                new ItemStack(Items.BROWN_MUSHROOM), new ItemStack(ModItems.GLASS_OF_WINE.get())};
        for (int i = 0; i < ingredients.length; i++) {
            inventory.setStackInSlot(i, ingredients[i]);
        }
        inventory.setStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL));
        helper.succeedWhen(() -> {
            ItemStack out = inventory.getStackInSlot(CookingPotBlockEntity.OUTPUT_SLOT);
            helper.assertTrue(out.is(ModItems.WINE_BRAISED_BEEF_BLOCK.get()), "연회 블록이 나왔다: " + out);
            helper.assertTrue(helper.getEntities(EntityType.ITEM, FEAST, 3.0).stream()
                    .anyMatch(e -> e.getItem().is(ModItems.WINE_GLASS.get())), "와인 잔을 돌려받았다");
        });
    }

    /** 두 사람이 번갈아 그릇으로 떠 가도 4인분만 나온다. 그릇이 없으면 떠 가지 못한다. 다 먹은 냄비를 치우면 그릇 하나. */
    @GameTest(template = "empty_5x4x5")
    public static void feastServesFourBowlsThenClears(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.STONE);
        helper.setBlock(FEAST, ModBlocks.WINE_BRAISED_BEEF_BLOCK.get().defaultBlockState());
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
        BlockState leftovers = helper.getBlockState(FEAST);
        helper.assertTrue(leftovers.is(ModBlocks.WINE_BRAISED_BEEF_BLOCK.get()) && servings(helper) == 0, "빈 냄비가 남았다");

        // 다 먹은 냄비 치우기: 그릇을 들고 있어도 더 떠 가지 못하고 치워지며 그릇이 나온다. 다 찬 채 부수면 블록 그대로.
        helper.useBlock(FEAST, a);
        helper.assertTrue(servingsIn(a) + servingsIn(b) == 4, "다섯 번째는 없다");
        helper.assertBlockPresent(Blocks.AIR, FEAST);
        helper.assertTrue(helper.getEntities(EntityType.ITEM, FEAST, 2.0).stream().anyMatch(e -> e.getItem().is(Items.BOWL)),
                "치우면 그릇");
        BlockState full = ModBlocks.WINE_BRAISED_BEEF_BLOCK.get().defaultBlockState();
        helper.assertTrue(Block.getDrops(full, helper.getLevel(), helper.absolutePos(FEAST), null).stream()
                .anyMatch(s -> s.is(ModItems.WINE_BRAISED_BEEF_BLOCK.get())), "다 찬 채 부수면 그대로");
        helper.succeed();
    }

    /** 한 그릇을 먹으면 배고픔 14와 영양 5분, 빈 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void wineBraisedBeefFeeds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        ItemStack left = new ItemStack(ModItems.WINE_BRAISED_BEEF.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(left.is(Items.BOWL), "빈 그릇: " + left);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 16, "배고픔 14: " + player.getFoodData().getFoodLevel());
        var nourishment = player.getEffect(ModEffects.NOURISHMENT);
        helper.assertTrue(nourishment != null && nourishment.getDuration() == 6000, "영양 5분: " + nourishment);
        helper.succeed();
    }
}
