package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.GrapeVineBlock;
import me.moonscenty.farmerselation.item.GrapeCuttingItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PruningGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 0, 2);
    private static final BlockPos VINE = new BlockPos(2, 1, 2);

    private PruningGameTests() {
    }

    private static void ripeVine(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.setBlock(VINE, ModBlocks.RED_GRAPE_VINE.get().defaultBlockState().setValue(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE));
    }

    private static List<ItemEntity> drops(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(VINE)).inflate(2.0));
    }

    private static int count(List<ItemEntity> drops, net.minecraft.world.item.Item item) {
        return drops.stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** 가위로 익은 덩굴을 거두면 포도가 3~4개 (손은 2~3개) 나오고 덩굴은 AGE 2로 돌아간다. 가위가 1 닳는다. */
    @GameTest(template = "empty_5x4x5")
    public static void shearsHarvestGivesExtraGrape(GameTestHelper helper) {
        ripeVine(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PRUNING_SHEARS.get()));
        helper.useBlock(VINE, player);
        int grapes = count(drops(helper), ModItems.RED_GRAPE.get());
        helper.assertTrue(grapes >= 3 && grapes <= 4, "가위로는 포도 3~4개: " + grapes);
        helper.assertBlockProperty(VINE, GrapeVineBlock.AGE, GrapeVineBlock.SPREAD_AGE);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "가위가 1 닳는다");

        drops(helper).forEach(ItemEntity::discard);
        helper.setBlock(VINE, helper.getBlockState(VINE).setValue(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE));
        Player hand = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(VINE, hand);
        int byHand = count(drops(helper), ModItems.RED_GRAPE.get());
        helper.assertTrue(byHand >= 2 && byHand <= 3, "손으로는 포도 2~3개: " + byHand);
        helper.assertTrue(count(drops(helper), ModItems.GRAPE_CUTTING.get()) == 0, "손으로는 삽목이 안 나온다");
        helper.succeed();
    }

    /** 가위로 여러 번 거두면 언젠가 그 품종 삽목이 나온다 (1/4 확률, 40번이면 거의 반드시). */
    @GameTest(template = "empty_5x4x5")
    public static void shearsSometimesGiveACutting(GameTestHelper helper) {
        ripeVine(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PRUNING_SHEARS.get()));
        for (int i = 0; i < 40; i++) {
            helper.setBlock(VINE, helper.getBlockState(VINE).setValue(GrapeVineBlock.AGE, GrapeVineBlock.MAX_AGE));
            helper.useBlock(VINE, player);
        }
        List<ItemEntity> cuttings = drops(helper).stream().filter(e -> e.getItem().is(ModItems.GRAPE_CUTTING.get())).toList();
        helper.assertTrue(!cuttings.isEmpty(), "삽목이 나와야 한다");
        helper.assertTrue(cuttings.get(0).getItem().get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(),
                "적포도 덩굴에서는 적포도 삽목");
        helper.succeed();
    }

    /** 삽목을 흙 위 지지대에 심으면 그 품종 덩굴이 한 단계 자란 채(AGE 1)로 시작한다. 포도알은 AGE 0. */
    @GameTest(template = "empty_5x4x5")
    public static void cuttingPlantsAStartedVine(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.DIRT);
        helper.setBlock(VINE, ModBlocks.GRAPE_TRELLIS.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, GrapeCuttingItem.of(ModItems.MUSCAT_GRAPE.get()));
        helper.useBlock(VINE, player);
        BlockState planted = helper.getBlockState(VINE);
        helper.assertTrue(planted.is(ModBlocks.MUSCAT_GRAPE_VINE.get()), "머스캣 덩굴이 생긴다: " + planted);
        helper.assertTrue(planted.getValue(GrapeVineBlock.AGE) == 1, "삽목은 AGE 1로 시작");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "삽목을 쓴다");

        helper.setBlock(VINE, ModBlocks.GRAPE_TRELLIS.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MUSCAT_GRAPE.get()));
        helper.useBlock(VINE, player);
        helper.assertTrue(helper.getBlockState(VINE).getValue(GrapeVineBlock.AGE) == 0, "포도알은 AGE 0으로 시작");

        helper.setBlock(VINE, ModBlocks.GRAPE_TRELLIS.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GRAPE_CUTTING.get()));
        helper.useBlock(VINE, player);
        helper.assertBlockPresent(ModBlocks.GRAPE_TRELLIS.get(), VINE);
        helper.succeed();
    }

    /** 포도 수확 가위는 가위 기능(양털 깎기)도 하고 이름이 품종을 따른다. 제작법: 철 주괴 둘 위, 막대기 둘 아래. */
    @GameTest(template = "empty_5x4x5")
    public static void shearsAreShearsAndCraftable(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(ModItems.PRUNING_SHEARS.get()).canPerformAction(ItemAbilities.SHEARS_HARVEST),
                "가위 기능이 있다");
        var name = GrapeCuttingItem.of(ModItems.RED_GRAPE.get()).getHoverName().getContents();
        helper.assertTrue(name instanceof net.minecraft.network.chat.contents.TranslatableContents key
                        && key.getKey().equals("item.farmerselation.grape_cutting.red_grape"),
                "삽목 이름은 품종을 따른다: " + name);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        ItemStack s = new ItemStack(Items.STICK);
        CraftingInput grid = CraftingInput.of(2, 2, List.of(i, i, s, s));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.PRUNING_SHEARS.get()), "포도 수확 가위가 나와야 한다: " + result);
        helper.succeed();
    }
}
