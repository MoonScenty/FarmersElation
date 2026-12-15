package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.BakingOvenBlock;
import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BakingOvenGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final Supplier<Item> DOUGH = vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH;

    private BakingOvenGameTests() {
    }

    /** 불이 켜지면 화로만큼 밝고, 꺼지면 어둡다. 놓을 때는 꺼진 채로 놓인다. */
    @GameTest(template = "empty_5x4x5")
    public static void litOvenGivesLight(GameTestHelper helper) {
        BlockState off = ModBlocks.BAKING_OVEN.get().defaultBlockState();
        helper.assertFalse(off.getValue(BakingOvenBlock.LIT), "기본 상태는 꺼져 있어야 한다");
        helper.setBlock(POS, off.setValue(BakingOvenBlock.LIT, true));
        helper.assertTrue(helper.getBlockState(POS).getLightEmission(helper.getLevel(), helper.absolutePos(POS))
                == BakingOvenBlock.LIT_LIGHT, "켜진 화덕은 빛 13을 내야 한다");
        helper.setBlock(POS, off);
        helper.assertTrue(helper.getBlockState(POS).getLightEmission(helper.getLevel(), helper.absolutePos(POS)) == 0,
                "꺼진 화덕은 빛을 내지 않아야 한다");
        helper.succeed();
    }

    /** 굴뚝 히트박스가 입구 반대쪽(뒤)에 있고, 방향을 따라 돈다. */
    @GameTest(template = "empty_5x4x5")
    public static void chimneyStaysAtTheBack(GameTestHelper helper) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState state = ModBlocks.BAKING_OVEN.get().defaultBlockState().setValue(BakingOvenBlock.FACING, facing);
            var shape = state.getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty());
            // 굴뚝 높이(15px)에서 블록 가운데로부터 뒤로 3px은 막혀 있고, 앞으로 3px은 비어 있어야 한다.
            double back = 3 / 16.0, y = 15 / 16.0;
            Vec3 chimney = new Vec3(0.5 - facing.getStepX() * back, y, 0.5 - facing.getStepZ() * back);
            Vec3 front = new Vec3(0.5 + facing.getStepX() * back, y, 0.5 + facing.getStepZ() * back);
            helper.assertTrue(contains(shape, chimney), facing + ": 굴뚝이 뒤에 있어야 한다");
            helper.assertFalse(contains(shape, front), facing + ": 앞쪽 위는 비어 있어야 한다");
        }
        helper.succeed();
    }

    /**
     * 반죽 2개와 참나무 판자 1개를 손으로 넣으면 불이 붙고, 반죽이 하나씩 빵이 된다.
     * 판자는 화로에서 1.5개를 굽지만 화덕은 두 배 빠른 대신 연료도 절반만 타므로 역시 1.5개 분량이다.
     * 연료가 다 타면 꺼지고, 빈손 우클릭으로 빵을 꺼낸다.
     * (경험치 0.35는 확률로 구슬이 나오므로 여기서는 확인하지 않는다.)
     */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void playerBakesDoughIntoBread(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BAKING_OVEN.get());
        BakingOvenBlockEntity oven = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DOUGH.get(), 2));
        helper.useBlock(POS, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_PLANKS));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "든 것을 모두 넣어야 한다");
        helper.assertTrue(oven.getItem(BakingOvenBlockEntity.INPUT).getCount() == 2
                        && oven.getItem(BakingOvenBlockEntity.FUEL).is(Items.OAK_PLANKS),
                "반죽은 굽는 칸, 판자는 아궁이에 들어가야 한다");

        helper.startSequence()
                .thenExecuteAfter(2, () -> helper.assertBlockProperty(POS, BakingOvenBlock.LIT, true))
                .thenExecuteAfter(40, () -> {
                    float ratio = oven.getCookingRatio();
                    helper.assertTrue(ratio > 0.3F && ratio < 0.6F, "40틱쯤이면 절반 가까이 구워져야 한다: " + ratio);
                    helper.assertTrue(oven.getRemainingBurnTicks() > 0, "불이 남아 있어야 한다");
                })
                .thenWaitUntil(() -> helper.assertTrue(oven.getItem(BakingOvenBlockEntity.RESULT).is(Items.BREAD),
                        "빵이 나와야 한다"))
                .thenExecute(() -> helper.assertBlockProperty(POS, BakingOvenBlock.LIT, true))
                .thenWaitUntil(() -> helper.assertBlockProperty(POS, BakingOvenBlock.LIT, false))
                .thenExecute(() -> {
                    helper.assertTrue(oven.getItem(BakingOvenBlockEntity.RESULT).getCount() == 1
                                    && oven.getItem(BakingOvenBlockEntity.INPUT).getCount() == 1,
                            "판자 하나로는 반죽 1개만 구워야 한다");
                    helper.useBlock(POS, player);
                    helper.assertTrue(player.getInventory().countItem(Items.BREAD) == 1, "빵을 꺼내야 한다");
                })
                .thenSucceed();
    }

    /** 굽기 재료도 연료도 아닌 것(화로에서는 녹는 철)은 들어가지 않는다. 웅크리면 재료, 그다음 연료를 돌려받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void onlyAcceptsBakeablesAndFuel(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BAKING_OVEN.get());
        BakingOvenBlockEntity oven = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.RAW_IRON, 3));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 3 && oven.isEmpty(), "철은 들어가면 안 된다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL, 2));
        helper.useBlock(POS, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(DOUGH.get()));
        helper.useBlock(POS, player);

        player.getInventory().clearContent();
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(DOUGH.get()) == 1, "굽던 반죽을 먼저 돌려받아야 한다");
        player.getInventory().clearContent();
        helper.useBlock(POS, player);
        helper.assertTrue(player.getInventory().countItem(Items.COAL) >= 1, "그다음 연료를 돌려받아야 한다");
        helper.succeed();
    }

    /** 부서지면 내용물이 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsContents(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BAKING_OVEN.get());
        BakingOvenBlockEntity oven = helper.getBlockEntity(POS);
        oven.insert(new ItemStack(DOUGH.get(), 3));
        oven.insert(new ItemStack(Items.OAK_LOG, 2));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(DOUGH.get(), POS, 2.0, 3);
        helper.assertItemEntityCountIs(Items.OAK_LOG, POS, 2.0, 2);
        helper.succeed();
    }

    /** 벽돌 블록 5개로 돔, 돌벽돌 2개와 모닥불로 받침단을 놓으면 화덕이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void bakingOvenIsCraftable(GameTestHelper helper) {
        ItemStack b = new ItemStack(Items.BRICKS);
        ItemStack s = new ItemStack(Items.STONE_BRICKS);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(
                b, b, b,
                b, ItemStack.EMPTY, b,
                s, new ItemStack(Items.CAMPFIRE), s));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.BAKING_OVEN.get()) && result.getCount() == 1,
                "화덕 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    private static boolean contains(VoxelShape shape, Vec3 point) {
        return shape.toAabbs().stream().anyMatch(box -> box.contains(point));
    }
}
