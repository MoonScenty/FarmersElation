package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.DeepFryerBlock;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DeepFryerGameTests {
    private static final BlockPos HEAT = new BlockPos(2, 1, 2);
    private static final BlockPos POS = HEAT.above();

    private DeepFryerGameTests() {
    }

    /** 바구니 손잡이는 놓은 방향(앞쪽) 테두리 위에 있고, 귀 손잡이는 그 좌우에 있다. 높이는 한 칸이 안 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void basketHandleFacesFront(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get().defaultBlockState().setValue(DeepFryerBlock.FACING, Direction.NORTH));
        VoxelShape north = shape(helper);
        helper.assertTrue(north.max(Direction.Axis.Y) * 16 < 11, "한 칸보다 낮아야 한다");
        helper.assertTrue(contains(north, 8, 10, 0.5) && !contains(north, 8, 10, 15.5), "북쪽: 손잡이는 북쪽");
        helper.assertTrue(contains(north, 0.5, 5.5, 8) && contains(north, 15.5, 5.5, 8), "북쪽: 귀는 동서");

        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get().defaultBlockState().setValue(DeepFryerBlock.FACING, Direction.EAST));
        VoxelShape east = shape(helper);
        helper.assertTrue(contains(east, 15.5, 10, 8) && !contains(east, 0.5, 10, 8), "동쪽: 손잡이는 동쪽");
        helper.assertTrue(contains(east, 8, 5.5, 0.5) && contains(east, 8, 5.5, 15.5), "동쪽: 귀는 남북");
        helper.succeed();
    }

    /** 모닥불 위에서 감자 조각 넷과 올리브유 한 병으로 감자튀김 둘을 튀긴다. 한 번에 기름 1을 쓴다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 600)
    public static void friesPotatoSlicesOverCampfire(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.CAMPFIRE);
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POTATO_SLICES.get(), 4));
        helper.useBlock(POS, player);
        helper.assertTrue(fryer.getInput().getCount() == 4, "감자 조각이 바구니에 들어가야 한다");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.OLIVE_OIL.get()));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "빈 병을 돌려받아야 한다");
        helper.assertTrue(fryer.getOil() == DeepFryerBlockEntity.BOTTLE_OIL, "기름 한 병만큼 차야 한다");

        helper.startSequence()
                .thenExecuteAfter(2, () -> helper.assertBlockProperty(POS, DeepFryerBlock.FRYING, true))
                .thenWaitUntil(() -> helper.assertTrue(fryer.getOutput().getCount() == 2, "감자튀김 2개가 나와야 한다"))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(fryer.getInput().isEmpty(), "감자 조각을 다 써야 한다");
                    helper.assertTrue(fryer.getOil() == DeepFryerBlockEntity.BOTTLE_OIL - 2, "기름을 2 써야 한다");
                    helper.assertBlockProperty(POS, DeepFryerBlock.FRYING, false);
                    player.getInventory().clearContent();
                    helper.useBlock(POS, player);
                    helper.assertTrue(player.getInventory().countItem(ModItems.FRENCH_FRIES.get()) == 2,
                            "빈손으로 꺼내야 한다");
                })
                .thenSucceed();
    }

    /** 열원이 없으면 기름과 재료가 있어도 튀겨지지 않는다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 300)
    public static void needsHeatToFry(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(POS);
        fryer.insert(new ItemStack(ModItems.POTATO_SLICES.get(), 2));
        fryer.addOil(DeepFryerBlockEntity.BOTTLE_OIL);
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(fryer.getOutput().isEmpty() && fryer.getProgress() == 0, "튀겨지면 안 된다");
            helper.assertBlockProperty(POS, DeepFryerBlock.FRYING, false);
            helper.succeed();
        });
    }

    /** 기름이 없으면 기다리고, 기름을 부으면 이어서 튀긴다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void waitsForOil(GameTestHelper helper) {
        helper.setBlock(HEAT, Blocks.CAMPFIRE);
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(POS);
        fryer.insert(new ItemStack(ModItems.POTATO_SLICES.get(), 2));
        helper.startSequence()
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(fryer.isMissingOil(), "기름이 모자라다고 알려야 한다");
                    helper.assertTrue(fryer.getProgress() == 0, "기름 없이 튀기면 안 된다");
                    fryer.addOil(DeepFryerBlockEntity.BOTTLE_OIL);
                })
                .thenWaitUntil(() -> helper.assertTrue(fryer.getOutput().is(ModItems.FRENCH_FRIES.get()), "기름을 부으면 튀겨야 한다"))
                .thenSucceed();
    }

    /** 두 병이면 가득 차고, 가득 찬 솥에는 붓지 않아 병이 그대로 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void oilFillsUpToTwoBottles(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 0; i < 3; i++) {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.OLIVE_OIL.get()));
            helper.useBlock(POS, player);
        }
        helper.assertTrue(fryer.getOil() == DeepFryerBlockEntity.MAX_OIL, "두 병이면 가득 차야 한다");
        helper.assertTrue(player.getMainHandItem().is(ModItems.OLIVE_OIL.get()), "세 번째 병은 붓지 않아야 한다");
        helper.succeed();
    }

    /** 웅크리고 빈손 우클릭하면 다 튀긴 것이 없을 때 재료를 꺼낸다. 튀길 수 없는 것은 넣지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sneakTakesSlicesBack(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POTATO, 3));
        helper.useBlock(POS, player);
        helper.assertTrue(fryer.getInput().isEmpty(), "통감자는 넣지 않아야 한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POTATO_SLICES.get(), 3));
        helper.useBlock(POS, player);
        player.getInventory().clearContent();
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertTrue(fryer.getInput().isEmpty(), "재료를 꺼내야 한다");
        helper.assertTrue(player.getInventory().countItem(ModItems.POTATO_SLICES.get()) == 3, "꺼낸 재료를 받아야 한다");
        helper.succeed();
    }

    /** 부수면 튀김솥과 바구니 안 내용물이 떨어진다 (기름은 쏟아진다). */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsContents(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DEEP_FRYER.get());
        DeepFryerBlockEntity fryer = helper.getBlockEntity(POS);
        fryer.insert(new ItemStack(ModItems.POTATO_SLICES.get(), 2));
        fryer.addOil(DeepFryerBlockEntity.BOTTLE_OIL);
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.DEEP_FRYER.get(), POS, 2.0, 1);
        helper.assertItemEntityCountIs(ModItems.POTATO_SLICES.get(), POS, 2.0, 2);
        helper.assertItemEntityNotPresent(ModItems.OLIVE_OIL.get(), POS, 2.0);
        helper.succeed();
    }

    /** FD 도마에서 감자를 칼로 썰면 감자 조각 둘이 나오고, 감자튀김은 먹을 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void potatoSlicesComeFromCuttingBoard(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(FarmersElation.id("cutting/potato_slices"));
        helper.assertTrue(recipe.isPresent(), "도마 레시피가 있어야 한다");
        helper.assertTrue(recipe.get().value().getResultItem(helper.getLevel().registryAccess())
                .is(ModItems.POTATO_SLICES.get()), "감자 조각이 나와야 한다");
        helper.assertTrue(new ItemStack(ModItems.FRENCH_FRIES.get()).has(DataComponents.FOOD), "감자튀김은 음식이다");
        helper.succeed();
    }

    private static VoxelShape shape(GameTestHelper helper) {
        return helper.getBlockState(POS).getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty());
    }

    private static boolean contains(VoxelShape shape, double x, double y, double z) {
        Vec3 point = new Vec3(x / 16, y / 16, z / 16);
        return shape.toAabbs().stream().anyMatch(box -> box.contains(point));
    }

    /** 철창 1, 철 주괴 7로 튀김솥 하나. 철창이 바구니, 철 주괴가 솥이다. */
    @GameTest(template = "empty_5x4x5")
    public static void deepFryerIsCraftable(GameTestHelper helper) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(
                ItemStack.EMPTY, new ItemStack(Items.IRON_BARS), ItemStack.EMPTY,
                iron, ItemStack.EMPTY, iron,
                iron, iron, iron));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.DEEP_FRYER.get()) && result.getCount() == 1,
                "튀김솥 1개가 나와야 한다: " + result);
        helper.succeed();
    }

    /** 날닭고기(FD 닭고기 조각 포함)나 양파에 밀가루를 더하면 튀김옷을 입힌 재료가 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void batterNeedsFlour(GameTestHelper helper) {
        ItemStack flour = new ItemStack(ModItems.WHEAT_FLOUR.get());
        assertCrafts(helper, new ItemStack(Items.CHICKEN), flour, ModItems.BATTERED_CHICKEN.get());
        assertCrafts(helper, new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.CHICKEN_CUTS.get()),
                flour, ModItems.BATTERED_CHICKEN.get());
        assertCrafts(helper, new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.ONION.get()),
                flour, ModItems.BATTERED_ONION.get());
        helper.succeed();
    }

    /** 튀김옷 입힌 닭고기 -> 프라이드치킨, 양파 -> 양파링, 치즈 -> 치즈스틱, 소시지 -> 콘도그, FD 밀가루 반죽 -> 도넛, 옥수수 알 둘 -> 팝콘. 모두 먹을 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void friedFoodsHaveFryingRecipes(GameTestHelper helper) {
        assertFries(helper, new ItemStack(ModItems.BATTERED_CHICKEN.get()), ModItems.FRIED_CHICKEN.get());
        assertFries(helper, new ItemStack(ModItems.BATTERED_ONION.get()), ModItems.ONION_RINGS.get());
        assertFries(helper, new ItemStack(ModItems.BATTERED_CHEESE.get()), ModItems.CHEESE_STICKS.get());
        assertFries(helper, new ItemStack(ModItems.BATTERED_SAUSAGE.get()), ModItems.CORN_DOG.get());
        assertFries(helper, new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get()),
                ModItems.DONUT.get());
        assertFries(helper, new ItemStack(ModItems.CORN_KERNELS.get(), 2), ModItems.POPCORN.get());
        helper.assertTrue(helper.getLevel().getRecipeManager().getRecipeFor(ModRecipes.FRYING.get(),
                new SingleRecipeInput(new ItemStack(ModItems.CORN_KERNELS.get(), 1)), helper.getLevel()).isEmpty(),
                "옥수수 알 하나로는 팝콘이 안 된다");
        helper.succeed();
    }

    private static void assertCrafts(GameTestHelper helper, ItemStack base, ItemStack flour, Item expected) {
        CraftingInput grid = CraftingInput.of(2, 1, List.of(base, flour.copy()));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(expected), base + " + 밀가루 -> " + expected + " 이어야 한다: " + result);
    }

    private static void assertFries(GameTestHelper helper, ItemStack input, Item expected) {
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(ModRecipes.FRYING.get(), new SingleRecipeInput(input), helper.getLevel())
                .map(recipe -> recipe.value().assemble(new SingleRecipeInput(input), helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(expected), input + " 을 튀기면 " + expected + " 이어야 한다: " + result);
        helper.assertTrue(result.has(DataComponents.FOOD), expected + " 은 음식이다");
    }
}
