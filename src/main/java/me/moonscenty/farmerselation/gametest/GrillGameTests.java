package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrillBlock;
import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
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
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 석쇠: 숯을 넣고 불을 붙여야 굽는다. 모닥불 레시피는 절반 시간, 양념 고기는 석쇠 굽기 레시피로. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GrillGameTests {
    private static final BlockPos GRILL = new BlockPos(2, 1, 2);

    private GrillGameTests() {
    }

    /** 불이 꺼진 석쇠는 굽지 않는다. 숯을 넣고 부싯돌로 불을 붙이면 소고기가 모닥불(600틱)의 절반에 스테이크가 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void grillCooksOnlyWhenLit(GameTestHelper helper) {
        helper.setBlock(GRILL, ModBlocks.GRILL.get());
        GrillBlockEntity grill = grill(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(Items.BEEF));
        helper.assertTrue(grill.getItem(0).is(Items.BEEF), "그물에 소고기가 올라간다");

        use(helper, player, new ItemStack(Items.FLINT_AND_STEEL));
        helper.assertBlockProperty(GRILL, GrillBlock.LIT, false); // 숯이 없으면 불이 붙지 않는다
        tick(helper, grill, 400);
        helper.assertTrue(grill.getItem(0).is(Items.BEEF), "불이 없으면 굽지 않는다");

        use(helper, player, new ItemStack(Items.CHARCOAL, 3));
        helper.assertTrue(grill.getFuel().getCount() == 3, "숯 셋: " + grill.getFuel());
        use(helper, player, new ItemStack(Items.FLINT_AND_STEEL));
        helper.assertBlockProperty(GRILL, GrillBlock.LIT, true);
        tick(helper, grill, 299);
        helper.assertTrue(grill.getItem(0).is(Items.BEEF), "아직 굽는 중");
        tick(helper, grill, 1);
        helper.assertTrue(grill.getItem(0).is(Items.COOKED_BEEF), "스테이크: " + grill.getItem(0));
        tick(helper, grill, 2000);
        helper.assertTrue(grill.getItem(0).is(Items.COOKED_BEEF), "다 구운 것은 타지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(GRILL, player);
        helper.assertTrue(player.getInventory().countItem(Items.COOKED_BEEF) == 1, "빈손으로 꺼낸다");
        helper.succeed();
    }

    /** 소고기 둘·간장·설탕·마늘·대파는 간장 양념 소고기 둘, 석쇠에 구우면 불고기. 돼지고기·고추장·마늘은 제육. */
    @GameTest(template = "empty_5x4x5")
    public static void marinatedMeatGrillsIntoBulgogiAndJeyuk(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack beef = new ItemStack(Items.BEEF);
        CraftingInput grid = CraftingInput.of(3, 2, List.of(beef, beef.copy(), new ItemStack(ModItems.SOY_SAUCE.get()),
                new ItemStack(Items.SUGAR), new ItemStack(ModItems.GARLIC.get()), new ItemStack(ModItems.GREEN_ONION.get())));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        ItemStack marinated = recipe.value().assemble(grid, level.registryAccess());
        helper.assertTrue(marinated.is(ModItems.MARINATED_BEEF.get()) && marinated.getCount() == 2, "양념 소고기 둘: " + marinated);
        helper.assertTrue(recipe.value().getRemainingItems(grid).stream().anyMatch(s -> s.is(Items.GLASS_BOTTLE)),
                "간장 병이 남는다");

        helper.setBlock(GRILL, ModBlocks.GRILL.get().defaultBlockState().setValue(GrillBlock.LIT, true));
        GrillBlockEntity grill = grill(helper);
        grill.addFuel(new ItemStack(Items.COAL));
        grill.place(new ItemStack(ModItems.MARINATED_BEEF.get()));
        grill.place(new ItemStack(ModItems.MARINATED_PORK.get()));
        tick(helper, grill, 300);
        helper.assertTrue(grill.getItem(0).is(ModItems.BULGOGI.get()), "불고기: " + grill.getItem(0));
        helper.assertTrue(grill.getItem(1).is(ModItems.JEYUK.get()), "제육: " + grill.getItem(1));
        helper.succeed();
    }

    /** 숯 하나는 1600틱 탄다. 다 타면 불이 꺼지고, 삽으로도 끌 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void fuelBurnsOutAndShovelDouses(GameTestHelper helper) {
        helper.setBlock(GRILL, ModBlocks.GRILL.get().defaultBlockState().setValue(GrillBlock.LIT, true));
        GrillBlockEntity grill = grill(helper);
        grill.addFuel(new ItemStack(Items.COAL));
        tick(helper, grill, GrillBlockEntity.BURN_TIME);
        helper.assertBlockProperty(GRILL, GrillBlock.LIT, true);
        tick(helper, grill, 1);
        helper.assertBlockProperty(GRILL, GrillBlock.LIT, false);

        grill.addFuel(new ItemStack(Items.COAL));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(Items.FLINT_AND_STEEL));
        helper.assertBlockProperty(GRILL, GrillBlock.LIT, true);
        use(helper, player, new ItemStack(Items.IRON_SHOVEL));
        helper.assertBlockProperty(GRILL, GrillBlock.LIT, false);
        helper.succeed();
    }

    /** 호퍼: 위에서 재료, 옆에서 숯을 넣고, 아래로는 다 구운 것만 빠진다. */
    @GameTest(template = "empty_5x4x5")
    public static void grillWorksWithHoppers(GameTestHelper helper) {
        helper.setBlock(GRILL, ModBlocks.GRILL.get().defaultBlockState().setValue(GrillBlock.LIT, true));
        GrillBlockEntity grill = grill(helper);
        IItemHandler top = grill.automation(Direction.UP);
        IItemHandler side = grill.automation(Direction.NORTH);
        IItemHandler bottom = grill.automation(Direction.DOWN);
        helper.assertTrue(top.insertItem(0, new ItemStack(Items.POTATO, 4), false).getCount() == 3, "칸마다 하나씩");
        helper.assertTrue(side.insertItem(GrillBlockEntity.FUEL, new ItemStack(Items.COAL, 2), false).isEmpty(), "옆에서 숯");
        helper.assertTrue(top.insertItem(1, new ItemStack(Items.STONE), false).getCount() == 1, "구울 수 없는 것은 안 들어간다");
        helper.assertTrue(bottom.extractItem(0, 1, false).isEmpty(), "덜 구운 감자는 빠지지 않는다");
        tick(helper, grill, 300);
        ItemStack out = bottom.extractItem(0, 1, false);
        helper.assertTrue(out.is(Items.BAKED_POTATO), "구운 감자: " + out);
        helper.succeed();
    }

    private static GrillBlockEntity grill(GameTestHelper helper) {
        return (GrillBlockEntity) helper.getBlockEntity(GRILL);
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(GRILL, player);
    }

    private static void tick(GameTestHelper helper, GrillBlockEntity grill, int ticks) {
        BlockPos pos = helper.absolutePos(GRILL);
        for (int i = 0; i < ticks; i++) {
            GrillBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), grill);
        }
    }
}
