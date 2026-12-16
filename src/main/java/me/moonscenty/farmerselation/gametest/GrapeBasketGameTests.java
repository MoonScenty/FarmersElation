package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.item.GrapeBasketContents;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GrapeBasketGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private GrapeBasketGameTests() {
    }

    /** 든 포도를 한 번에 담고 256개에서 멈춘다. 다른 품종은 담지 않고, 든 채 눌러도 포도가 빠지지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void fillsOneVarietyUpTo256(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.GRAPE_BASKET.get());
        GrapeBasketBlockEntity basket = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 0; i < 4; i++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RED_GRAPE.get(), 64));
            helper.useBlock(POS, player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "든 포도를 한 번에 다 담는다");
        }
        helper.assertTrue(basket.getCount() == GrapeBasketBlockEntity.CAPACITY, "256개: " + basket.getCount());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.RED_GRAPE.get(), 10));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 10, "가득 차면 더 담지 않는다");
        helper.assertTrue(basket.getCount() == GrapeBasketBlockEntity.CAPACITY, "가득 찬 채로 든 포도를 눌러도 빠지지 않는다");
        helper.assertTrue(helper.getLevel().getBlockState(helper.absolutePos(POS))
                .getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POS)) == 15, "가득 차면 비교기 15");

        basket.takeStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WHITE_GRAPE.get(), 5));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 5, "다른 품종은 담지 않는다");
        helper.assertTrue(basket.getGrape() == ModItems.RED_GRAPE.get(), "품종은 그대로");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.APPLE, 3));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 3, "포도가 아니면 담지 않는다");
        helper.succeed();
    }

    /** 빈손으로 한 묶음씩 꺼낸다. 꺼낸 포도가 손에 들지 않아 거듭 눌러 계속 꺼낸다. 다 꺼내면 다른 품종을 담을 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void emptyHandTakesAStack(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.GRAPE_BASKET.get());
        GrapeBasketBlockEntity basket = helper.getBlockEntity(POS);
        basket.insert(new ItemStack(ModItems.BLACK_GRAPE.get(), 64));
        basket.insert(new ItemStack(ModItems.BLACK_GRAPE.get(), 6));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.BLACK_GRAPE.get()) == 64, "한 묶음 64개를 꺼낸다");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "꺼낸 포도는 손이 아닌 칸에 들어간다");
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.BLACK_GRAPE.get()) == 70, "남은 6개를 꺼낸다");
        helper.assertTrue(basket.getCount() == 0 && basket.getGrape() == null, "비면 품종도 비워진다");
        helper.assertTrue(basket.room(new ItemStack(ModItems.PINK_GRAPE.get())) == GrapeBasketBlockEntity.CAPACITY,
                "빈 바구니는 다른 품종도 담는다");
        helper.succeed();
    }

    /** 부수면 담긴 포도째 바구니 아이템이 되고, 다시 놓으면 그대로 담겨 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingKeepsGrapesInTheBasket(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.GRAPE_BASKET.get());
        GrapeBasketBlockEntity basket = helper.getBlockEntity(POS);
        basket.insert(new ItemStack(ModItems.MUSCAT_GRAPE.get(), 64));
        basket.insert(new ItemStack(ModItems.MUSCAT_GRAPE.get(), 36));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.MUSCAT_GRAPE.get(), POS, 2.0, 0);
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(POS)).inflate(2.0), e -> e.getItem().is(ModItems.GRAPE_BASKET.get()));
        helper.assertTrue(drops.size() == 1, "바구니 하나가 떨어진다: " + drops.size());
        ItemStack item = drops.get(0).getItem();
        GrapeBasketContents contents = item.get(ModDataComponents.GRAPE_BASKET_CONTENTS.get());
        helper.assertTrue(contents != null && contents.grape() == ModItems.MUSCAT_GRAPE.get() && contents.count() == 100,
                "아이템에 머스캣 100개가 담겨 있다: " + contents);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, item.copy());
        helper.placeAt(player, item.copy(), POS.below(), Direction.UP);
        GrapeBasketBlockEntity placed = helper.getBlockEntity(POS);
        helper.assertTrue(placed.getGrape() == ModItems.MUSCAT_GRAPE.get() && placed.getCount() == 100,
                "다시 놓으면 그대로 담겨 있다: " + placed.getCount());
        helper.succeed();
    }

    /** 빈 바구니를 부수면 내용물 없는 바구니가 떨어진다 (빈 바구니끼리 쌓이지 않아도 서로 같은 아이템). */
    @GameTest(template = "empty_5x4x5")
    public static void emptyBasketDropsPlainItem(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.GRAPE_BASKET.get());
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(POS)).inflate(2.0), e -> e.getItem().is(ModItems.GRAPE_BASKET.get()));
        helper.assertTrue(drops.size() == 1 && !drops.get(0).getItem().has(ModDataComponents.GRAPE_BASKET_CONTENTS.get()),
                "빈 바구니에는 내용물이 붙지 않는다");
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void grapeBasketRecipe(GameTestHelper helper) {
        ItemStack s = new ItemStack(Items.STICK);
        ItemStack e = ItemStack.EMPTY;
        CraftingInput grid = CraftingInput.of(3, 3, List.of(s, e, s, s, e, s, s, s, s));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.GRAPE_BASKET.get()), "포도 바구니가 나와야 한다: " + result);
        helper.succeed();
    }
}
