package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.MortarBlock;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MortarGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private MortarGameTests() {
    }

    /**
     * 공이 손잡이는 북쪽 기준으로 동쪽 위(x 9~12, y 7~12)에 있다.
     * 남쪽을 보게 놓으면 반 바퀴 돌아 서쪽 위에 있어야 하고, 그릇 가운데 위는 비어 있다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void pestleTurnsWithFacing(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MORTAR.get().defaultBlockState().setValue(MortarBlock.FACING, Direction.NORTH));
        VoxelShape north = shape(helper);
        helper.assertTrue(north.max(Direction.Axis.Y) * 16 > 11.9, "공이까지 높이 12px이어야 한다");
        helper.assertTrue(contains(north, 10.5, 10, 8) && !contains(north, 5.5, 10, 8), "북쪽: 공이는 동쪽 위");

        helper.setBlock(POS, ModBlocks.MORTAR.get().defaultBlockState().setValue(MortarBlock.FACING, Direction.SOUTH));
        VoxelShape south = shape(helper);
        helper.assertTrue(contains(south, 5.5, 10, 8) && !contains(south, 10.5, 10, 8), "남쪽: 공이는 서쪽 위");
        helper.assertTrue(contains(south, 8, 3, 8), "그릇 몸통이 있어야 한다");
        helper.succeed();
    }

    /** 빻을 때마다 횟수를 클라이언트로 보내 공이를 움직인다. 빻을 것이 없으면 세지 않는다. 저장했다 불러와도 이어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void eachPoundMovesThePestle(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MORTAR.get());
        MortarBlockEntity mortar = helper.getBlockEntity(POS);
        var registries = helper.getLevel().registryAccess();
        helper.assertFalse(mortar.pound(), "빈 절구는 빻지 못한다");
        helper.assertTrue(mortar.getUpdateTag(registries).getInt("strikes") == 0, "빻지 못하면 공이가 움직이지 않는다");
        mortar.insert(new ItemStack(ModItems.CHILI_PEPPER.get(), 2));
        for (int i = 1; i <= 5; i++) {
            helper.assertTrue(mortar.pound(), i + "번째 빻기");
            helper.assertTrue(mortar.getUpdateTag(registries).getInt("strikes") == i, "결과가 나온 뒤에도 횟수는 계속 는다: " + i);
        }
        MortarBlockEntity loaded = new MortarBlockEntity(helper.absolutePos(POS), mortar.getBlockState());
        loaded.loadWithComponents(mortar.saveWithoutMetadata(registries), registries);
        helper.assertTrue(loaded.getStrikes() == 5 && loaded.getProgress() == 1, "저장과 불러오기");
        helper.assertTrue(loaded.getStrike(0.0F) == 0.0F, "불러온 절구의 공이는 가만히 있다");
        helper.succeed();
    }

    /** 고추 2개를 넣고 빈손으로 4번 빻으면 고춧가루 2개, 다시 4번이면 4개가 된다. 다 빻으면 빈손으로 꺼낸다. */
    @GameTest(template = "empty_5x4x5")
    public static void playerGrindsChiliPowder(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MORTAR.get());
        MortarBlockEntity mortar = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CHILI_PEPPER.get(), 2));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "고추 2개가 다 들어가야 한다");
        helper.assertTrue(mortar.getRequiredPounds() == 4, "4번 빻아야 한다");

        for (int i = 0; i < 3; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(mortar.getProgress() == 3 && mortar.getOutput().isEmpty(), "3번으로는 아직이다");
        helper.useBlock(POS, player);
        helper.assertTrue(mortar.getOutput().is(ModItems.CHILI_POWDER.get()) && mortar.getOutput().getCount() == 2,
                "4번째에 고춧가루 2개가 나와야 한다");
        helper.assertTrue(mortar.getInput().getCount() == 1, "고추 1개를 써야 한다");

        for (int i = 0; i < 4; i++) {
            helper.useBlock(POS, player);
        }
        helper.assertTrue(mortar.getInput().isEmpty() && mortar.getOutput().getCount() == 4, "고춧가루 4개");

        helper.useBlock(POS, player); // 빻을 것이 없으니 꺼낸다
        helper.assertTrue(player.getInventory().countItem(ModItems.CHILI_POWDER.get()) == 4, "빈손으로 꺼내야 한다");
        helper.succeed();
    }

    /** 빻을 수 없는 것은 안 들어가고, 웅크리고 빈손 우클릭하면 재료를 돌려받으며 진행도가 처음으로 돌아간다. */
    @GameTest(template = "empty_5x4x5")
    public static void sneakTakesIngredientBack(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MORTAR.get());
        MortarBlockEntity mortar = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
        helper.useBlock(POS, player);
        helper.assertTrue(mortar.getInput().isEmpty(), "흙은 안 들어가야 한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CHILI_PEPPER.get()));
        helper.useBlock(POS, player);
        player.getInventory().clearContent();
        helper.useBlock(POS, player);
        helper.assertTrue(mortar.getProgress() == 1, "한 번 빻았다");

        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertTrue(mortar.getInput().isEmpty() && mortar.getProgress() == 0, "재료를 꺼내면 진행도가 0");
        helper.assertTrue(player.getInventory().countItem(ModItems.CHILI_PEPPER.get()) == 1, "고추를 돌려받는다");
        helper.succeed();
    }

    /** 조약돌 3개와 막대기 하나로 절구 하나를 만든다. 심층암 조약돌도 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void mortarIsCraftable(GameTestHelper helper) {
        for (Item stone : List.of(Items.COBBLESTONE, Items.COBBLED_DEEPSLATE)) {
            ItemStack s = new ItemStack(stone);
            CraftingInput grid = CraftingInput.of(3, 3, List.of(
                    ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY,
                    s, ItemStack.EMPTY, s,
                    ItemStack.EMPTY, s, ItemStack.EMPTY));
            ItemStack result = helper.getLevel().getRecipeManager()
                    .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                    .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(ModItems.MORTAR.get()) && result.getCount() == 1,
                    stone + "로 절구 1개가 나와야 한다: " + result);
        }
        helper.succeed();
    }

    /** 부수면 그릇 안의 것도 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingDropsContents(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.MORTAR.get());
        MortarBlockEntity mortar = helper.getBlockEntity(POS);
        mortar.insert(new ItemStack(ModItems.CHILI_PEPPER.get(), 3));
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
        helper.assertItemEntityCountIs(ModItems.CHILI_PEPPER.get(), POS, 2.0, 3);
        helper.assertItemEntityCountIs(ModItems.MORTAR.get(), POS, 2.0, 1);
        helper.succeed();
    }

    private static VoxelShape shape(GameTestHelper helper) {
        return helper.getBlockState(POS).getShape(helper.getLevel(), helper.absolutePos(POS), CollisionContext.empty());
    }

    private static boolean contains(VoxelShape shape, double x, double y, double z) {
        Vec3 point = new Vec3(x / 16, y / 16, z / 16);
        return shape.toAabbs().stream().anyMatch(box -> box.contains(point));
    }
}
