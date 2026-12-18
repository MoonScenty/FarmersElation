package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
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

/** 해산물 모둠 (연회 음식): 조리 냄비로 끓이고, 4인분을 그릇으로 떠 가며, 다 먹은 접시는 치우면 그릇이 나온다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SeafoodPlatterGameTests {
    private static final BlockPos TABLE = new BlockPos(2, 1, 2);
    private static final BlockPos FEAST = TABLE.above();

    private SeafoodPlatterGameTests() {
    }

    private static int servingsIn(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.SEAFOOD_PLATTER.get())) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int servings(GameTestHelper helper) {
        return helper.getBlockState(FEAST).getValue(FeastBlock.SERVINGS);
    }

    /** 마그마 블록 위 조리 냄비: 대구, 연어, 말린 다시마, 레몬, 버터, 마늘에 그릇 → 해산물 모둠 블록. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void seafoodPlatterCooksInPot(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.MAGMA_BLOCK);
        helper.setBlock(FEAST, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get());
        CookingPotBlockEntity pot = (CookingPotBlockEntity) helper.getBlockEntity(FEAST);
        ItemStackHandler inventory = pot.getInventory();
        ItemStack[] ingredients = {new ItemStack(Items.COD), new ItemStack(Items.SALMON), new ItemStack(Items.DRIED_KELP),
                new ItemStack(ModItems.LEMON.get()), new ItemStack(ModItems.BUTTER.get()), new ItemStack(ModItems.GARLIC.get())};
        for (int i = 0; i < ingredients.length; i++) {
            inventory.setStackInSlot(i, ingredients[i]);
        }
        inventory.setStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL));
        helper.succeedWhen(() -> {
            ItemStack out = inventory.getStackInSlot(CookingPotBlockEntity.OUTPUT_SLOT);
            helper.assertTrue(out.is(ModItems.SEAFOOD_PLATTER_BLOCK.get()), "해산물 모둠 블록이 나왔다: " + out);
        });
    }

    /** 그릇 없이는 떠 가지 못한다. 두 사람이 번갈아 떠 가도 4인분만 나오고, 다 먹은 접시를 치우면 그릇 하나. */
    @GameTest(template = "empty_5x4x5")
    public static void seafoodPlatterServesFourBowlsThenClears(GameTestHelper helper) {
        helper.setBlock(TABLE, Blocks.STONE);
        helper.setBlock(FEAST, ModBlocks.SEAFOOD_PLATTER_BLOCK.get().defaultBlockState());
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
        helper.assertTrue(helper.getBlockState(FEAST).is(ModBlocks.SEAFOOD_PLATTER_BLOCK.get()) && servings(helper) == 0,
                "빈 접시가 남았다");

        helper.useBlock(FEAST, a);
        helper.assertBlockPresent(Blocks.AIR, FEAST);
        helper.assertTrue(helper.getEntities(EntityType.ITEM, FEAST, 2.0).stream().anyMatch(e -> e.getItem().is(Items.BOWL)),
                "치우면 그릇");
        BlockState full = ModBlocks.SEAFOOD_PLATTER_BLOCK.get().defaultBlockState();
        helper.assertTrue(Block.getDrops(full, helper.getLevel(), helper.absolutePos(FEAST), null).stream()
                .anyMatch(s -> s.is(ModItems.SEAFOOD_PLATTER_BLOCK.get())), "다 찬 채 부수면 그대로");
        helper.succeed();
    }

    /** 한 그릇을 먹으면 배고픔 12, 영양 5분, 수중 호흡 1분, 빈 그릇이 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void seafoodPlatterFeeds(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        ItemStack left = new ItemStack(ModItems.SEAFOOD_PLATTER.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(left.is(Items.BOWL), "빈 그릇: " + left);
        helper.assertTrue(player.getFoodData().getFoodLevel() == 14, "배고픔 12: " + player.getFoodData().getFoodLevel());
        var nourishment = player.getEffect(ModEffects.NOURISHMENT);
        helper.assertTrue(nourishment != null && nourishment.getDuration() == 6000, "영양 5분: " + nourishment);
        var breathing = player.getEffect(MobEffects.WATER_BREATHING);
        helper.assertTrue(breathing != null && breathing.getDuration() == 1200, "수중 호흡 1분: " + breathing);
        helper.succeed();
    }
}
