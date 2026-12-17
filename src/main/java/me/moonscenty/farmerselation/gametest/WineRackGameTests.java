package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.WineBottleShape;
import me.moonscenty.farmerselation.block.WineRackBlock;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WineRackGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private WineRackGameTests() {
    }

    private static ItemStack bottled(Item grape) {
        ItemStack wine = GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), grape);
        wine.set(ModDataComponents.WINE_AGE.get(), WineGrade.FINE.ticks());
        return wine;
    }

    /** 병입 와인 열 병을 꽂으면 아홉 칸이 차고 한 병이 손에 남는다. 미숙성 와인·숙성 와인(유리병)은 꽂지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void holdsNineBottledWines(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_RACK.get());
        WineRackBlockEntity rack = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.RED_GRAPE.get()));
        helper.useBlock(POS, player);
        helper.assertTrue(rack.count() == 0, "숙성 와인(유리병)은 꽂지 않는다");

        player.setItemInHand(InteractionHand.MAIN_HAND, bottled(ModItems.RED_GRAPE.get()).copyWithCount(10));
        for (int i = 0; i < 10; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(rack.count() == WineRackBlockEntity.SLOTS, "아홉 칸이 찬다: " + rack.count());
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "넘치는 한 병은 남는다");
        helper.assertTrue(rack.getBottle(4).getCount() == 1, "칸마다 한 병");
        helper.succeed();
    }

    /** 누른 칸에 꽂고 누른 칸에서 꺼낸다. 북쪽을 보는 보관대에서 모델 x는 동쪽(+x)이다. */
    @GameTest(template = "empty_5x4x5")
    public static void slotFollowsClickedCell(GameTestHelper helper) {
        BlockState north = ModBlocks.WINE_RACK.get().defaultBlockState().setValue(WineRackBlock.FACING, Direction.NORTH);
        BlockPos o = BlockPos.ZERO;
        helper.assertTrue(WineRackBlock.slotAt(north, o, new Vec3(0.1, 0.1, 0)) == 0, "북향 왼쪽 아래(모델 기준) 0번");
        helper.assertTrue(WineRackBlock.slotAt(north, o, new Vec3(0.9, 0.9, 0)) == 8, "북향 오른쪽 위 8번");
        helper.assertTrue(WineRackBlock.slotAt(north, o, new Vec3(0.5, 0.5, 0)) == 4, "가운데 4번");
        BlockState south = north.setValue(WineRackBlock.FACING, Direction.SOUTH);
        helper.assertTrue(WineRackBlock.slotAt(south, o, new Vec3(0.9, 0.1, 1)) == 0, "남향은 좌우가 뒤집힌다");
        BlockState east = north.setValue(WineRackBlock.FACING, Direction.EAST);
        helper.assertTrue(WineRackBlock.slotAt(east, o, new Vec3(1, 0.1, 0.9)) == 2, "동향 모델 x는 남쪽(+z)");

        helper.setBlock(POS, north);
        WineRackBlockEntity rack = helper.getBlockEntity(POS);
        rack.insert(bottled(ModItems.WHITE_GRAPE.get()), 7);
        rack.insert(bottled(ModItems.PINK_GRAPE.get()), 7);
        helper.assertTrue(rack.getBottle(7).get(ModDataComponents.GRAPE.get()) == ModItems.WHITE_GRAPE.get(), "누른 칸");
        helper.assertTrue(rack.getBottle(0).get(ModDataComponents.GRAPE.get()) == ModItems.PINK_GRAPE.get(),
                "차 있으면 첫 빈 칸");
        ItemStack taken = rack.take(7);
        helper.assertTrue(taken.is(ModItems.BOTTLED_WINE.get()) && rack.getBottle(7).isEmpty(), "누른 칸에서 꺼낸다");
        helper.assertTrue(taken.get(ModDataComponents.WINE_AGE.get()) == WineGrade.FINE.ticks(), "숙성 정보가 그대로다");
        helper.succeed();
    }

    /** 빈손 우클릭으로 꺼내고, 부수면 병이 다 떨어진다. 비교기는 병 수를 읽는다. */
    @GameTest(template = "empty_5x4x5")
    public static void takeBreakAndComparator(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.WINE_RACK.get());
        WineRackBlockEntity rack = helper.getBlockEntity(POS);
        for (int i = 0; i < WineRackBlockEntity.SLOTS; i++) {
            rack.insert(bottled(ModItems.RED_GRAPE.get()), i);
        }
        BlockPos abs = helper.absolutePos(POS);
        helper.assertTrue(helper.getBlockState(POS).getAnalogOutputSignal(helper.getLevel(), abs) == 15, "가득이면 15");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.assertTrue(rack.count() == 8, "빈손으로 한 병 꺼낸다");
        helper.assertTrue(player.getInventory().countItem(ModItems.BOTTLED_WINE.get()) == 1, "손에 들어온다");

        helper.getLevel().destroyBlock(abs, true);
        helper.assertItemEntityCountIs(ModItems.BOTTLED_WINE.get(), POS, 2.0, 8);
        helper.assertItemEntityPresent(ModItems.WINE_RACK.get(), POS, 2.0);
        helper.assertBlockPresent(Blocks.AIR, POS);
        helper.succeed();
    }

    /** 판자 넷 + 막대 넷 제작법. */
    @GameTest(template = "empty_5x4x5")
    public static void wineRackRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(Items.SPRUCE_PLANKS);
        ItemStack s = new ItemStack(Items.STICK);
        ItemStack e = ItemStack.EMPTY;
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, s, p, s, e, s, p, s, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.WINE_RACK.get()), "와인 보관대가 나와야 한다: " + result);
        helper.succeed();
    }

    /** 보관대에 누운 품종 병은 품종마다 병 모델과 옆면 그림이 있다 (병입 와인 아이템 그림을 입힘). */
    @GameTest(template = "empty_5x4x5")
    public static void eachVarietyHasItsOwnRackBottle(GameTestHelper helper) {
        helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/models/block/wine_rack_bottle_variety.json") != null,
                "품종 병 바탕 모델이 있어야 함");
        for (String name : WineBottleShape.grapeNames()) {
            helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/models/block/wine_rack_bottle_" + name + ".json") != null,
                    "보관대 병 모델이 있어야 함: " + name);
            helper.assertTrue(FarmersElation.class.getResource("/assets/farmerselation/textures/block/wine_rack_bottle_" + name + ".png") != null,
                    "보관대 병 옆면 그림이 있어야 함: " + name);
        }
        helper.succeed();
    }
}
