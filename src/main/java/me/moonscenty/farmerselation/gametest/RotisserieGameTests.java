package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.RotisserieBlockEntity;
import me.moonscenty.farmerselation.recipe.RotisserieRecipe;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 회전식 구이대: 열원 위에서만 굽기, 꽂고 빼기, 호퍼, 재료와 도네르 케밥 제작 (설계 문서 3장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RotisserieGameTests {
    private static final BlockPos FIRE = new BlockPos(2, 1, 2);
    private static final BlockPos SPIT = FIRE.above();
    private static final int TIME = RotisserieRecipe.DEFAULT_PROCESSING_TIME;

    private RotisserieGameTests() {
    }

    private static RotisserieBlockEntity spit(GameTestHelper helper) {
        helper.setBlock(SPIT, ModBlocks.ROTISSERIE.get());
        return helper.getBlockEntity(SPIT);
    }

    private static void tick(GameTestHelper helper, RotisserieBlockEntity spit, int ticks) {
        for (int i = 0; i < ticks; i++) {
            RotisserieBlockEntity.serverTick(helper.getLevel(), helper.absolutePos(SPIT), helper.getBlockState(SPIT), spit);
        }
    }

    private static void crafts(GameTestHelper helper, Item result, Item... items) {
        ServerLevel level = helper.getLevel();
        CraftingInput grid = CraftingInput.of(3, 3, java.util.stream.IntStream.range(0, 9)
                .mapToObj(i -> i < items.length ? new ItemStack(items[i]) : ItemStack.EMPTY).toList());
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value()
                .assemble(grid, level.registryAccess());
        helper.assertTrue(made.is(result) && made.getCount() == 1, result + ": " + made);
    }

    /** 꺼진 모닥불 위에서는 굽지 않는다. 불을 붙이면 1분 30초 뒤 통닭구이가 되고, 불이 꺼졌다 붙으면 이어서 굽는다. */
    @GameTest(template = "empty_5x4x5")
    public static void roastsOnlyOverHeat(GameTestHelper helper) {
        helper.setBlock(FIRE, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        RotisserieBlockEntity spit = spit(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SEASONED_WHOLE_CHICKEN.get(), 3));
        helper.useBlock(SPIT, player);
        helper.useBlock(SPIT, player);
        helper.useBlock(SPIT, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "두 칸에 하나씩만 꽂힌다: " + player.getMainHandItem());
        tick(helper, spit, TIME);
        helper.assertTrue(spit.getItem(0).is(ModItems.SEASONED_WHOLE_CHICKEN.get()), "불이 없으면 굽지 않는다");
        helper.assertFalse(spit.isRoasting(helper.getLevel(), helper.absolutePos(SPIT)), "불이 없으면 돌지 않는다");

        helper.setBlock(FIRE, Blocks.CAMPFIRE);
        helper.assertTrue(spit.isRoasting(helper.getLevel(), helper.absolutePos(SPIT)), "불이 붙으면 돈다");
        tick(helper, spit, TIME - 1);
        helper.setBlock(FIRE, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        tick(helper, spit, 100);
        helper.assertTrue(spit.getItem(0).is(ModItems.SEASONED_WHOLE_CHICKEN.get()), "아직 굽는 중");
        helper.setBlock(FIRE, Blocks.CAMPFIRE);
        tick(helper, spit, 1);
        helper.assertTrue(spit.getItem(0).is(ModItems.ROTISSERIE_CHICKEN.get()) && spit.isDone(1), "통닭구이: " + spit.getItem(0));
        helper.assertFalse(spit.isRoasting(helper.getLevel(), helper.absolutePos(SPIT)), "다 구우면 멈춘다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(SPIT, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.ROTISSERIE_CHICKEN.get()) == 1, "빈손으로 꺼낸다");
        helper.succeed();
    }

    /** FD 스토브 위에서도 굽는다. 케밥 고기는 넷, 포르케타는 둘이 나오고 한 칸을 통째로 꺼낸다. 양념하지 않은 닭은 꽂히지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void stoveRoastsPortions(GameTestHelper helper) {
        helper.setBlock(FIRE, vectorwing.farmersdelight.common.registry.ModBlocks.STOVE.get().defaultBlockState()
                .setValue(BlockStateProperties.LIT, true));
        RotisserieBlockEntity spit = spit(helper);
        helper.assertFalse(spit.skewer(new ItemStack(Items.CHICKEN)), "생닭은 꽂히지 않는다");
        spit.skewer(new ItemStack(ModItems.RAW_KEBAB_MEAT.get()));
        spit.skewer(new ItemStack(ModItems.RAW_PORCHETTA.get()));
        tick(helper, spit, TIME);
        ItemStack kebab = spit.takeDone();
        ItemStack porchetta = spit.takeDone();
        helper.assertTrue(kebab.is(ModItems.KEBAB_MEAT.get()) && kebab.getCount() == 4, "케밥 고기 넷: " + kebab);
        helper.assertTrue(porchetta.is(ModItems.PORCHETTA.get()) && porchetta.getCount() == 2, "포르케타 둘: " + porchetta);
        helper.assertTrue(spit.hasEmptySlot() && spit.takeDone().isEmpty(), "빈 꼬챙이");
        helper.succeed();
    }

    /** 호퍼: 위·옆으로 꽂고, 옆으로 다 구워진 것만 빠진다. 여러 개짜리 결과는 나누어 빠져도 그대로 익은 채다. 부수면 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void hoppersAndDrops(GameTestHelper helper) {
        helper.setBlock(FIRE, Blocks.CAMPFIRE);
        RotisserieBlockEntity spit = spit(helper);
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(SPIT);
        IItemHandler top = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        IItemHandler side = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.EAST);
        helper.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN) == null, "아래는 열리지 않는다");
        helper.assertTrue(top.insertItem(0, new ItemStack(ModItems.RAW_KEBAB_MEAT.get(), 3), false).getCount() == 2, "한 칸에 하나");
        helper.assertTrue(side.extractItem(0, 1, false).isEmpty(), "덜 된 것은 빠지지 않는다");
        tick(helper, spit, TIME);
        helper.assertTrue(top.extractItem(0, 1, false).isEmpty(), "위로는 꺼내지 않는다");
        helper.assertTrue(side.extractItem(0, 1, false).is(ModItems.KEBAB_MEAT.get()), "옆으로 하나");
        helper.assertTrue(spit.isDone(0) && spit.getItem(0).getCount() == 3, "셋 남는다: " + spit.getItem(0));
        helper.setBlock(SPIT, Blocks.AIR);
        helper.assertItemEntityPresent(ModItems.KEBAB_MEAT.get(), SPIT, 2.0);
        helper.succeed();
    }

    /** 구이대와 세 가지 날고기, 도네르 케밥을 만든다. 구운 것은 먹을 수 있고 날것은 먹을 수 없다. */
    @GameTest(template = "empty_5x4x5")
    public static void spitFoodsAreCrafted(GameTestHelper helper) {
        Item onion = vectorwing.farmersdelight.common.registry.ModItems.ONION.get();
        Item tomato = vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get();
        Item cabbage = vectorwing.farmersdelight.common.registry.ModItems.CABBAGE.get();
        Item i = Items.IRON_INGOT;
        Item s = Items.STICK;
        crafts(helper, ModItems.ROTISSERIE.get(), i, i, i, s, Items.AIR, s, s, Items.AIR, s);
        crafts(helper, ModItems.SEASONED_WHOLE_CHICKEN.get(), Items.CHICKEN, ModItems.BUTTER.get(), ModItems.THYME.get(),
                ModItems.BLACK_PEPPER.get());
        crafts(helper, ModItems.RAW_PORCHETTA.get(), Items.PORKCHOP, Items.PORKCHOP, ModItems.ROSEMARY.get(), ModItems.GARLIC.get(),
                Items.STRING);
        crafts(helper, ModItems.RAW_KEBAB_MEAT.get(), Items.MUTTON, Items.MUTTON, onion, ModItems.OREGANO.get(),
                ModItems.CHILI_POWDER.get());
        crafts(helper, ModItems.DONER_KEBAB.get(), Items.BREAD, ModItems.KEBAB_MEAT.get(), cabbage, tomato, ModItems.MAYONNAISE.get());
        for (Item cooked : List.of(ModItems.ROTISSERIE_CHICKEN.get(), ModItems.PORCHETTA.get(), ModItems.KEBAB_MEAT.get(),
                ModItems.DONER_KEBAB.get())) {
            helper.assertTrue(new ItemStack(cooked).has(DataComponents.FOOD), "먹을 수 있다: " + cooked);
        }
        for (Item raw : List.of(ModItems.SEASONED_WHOLE_CHICKEN.get(), ModItems.RAW_PORCHETTA.get(), ModItems.RAW_KEBAB_MEAT.get())) {
            helper.assertFalse(new ItemStack(raw).has(DataComponents.FOOD), "날것: " + raw);
        }
        helper.succeed();
    }
}
