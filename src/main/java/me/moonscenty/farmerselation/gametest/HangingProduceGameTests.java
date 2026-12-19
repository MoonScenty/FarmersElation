package me.moonscenty.farmerselation.gametest;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 오버월드(설계 문서 4.1)와 네더·엔드(6.3, 7.3) 작물 장식: 타래와 줄은 이어 달고, 다발은 하나씩 매단다. 모두 실로 묶고 다시 풀 수 있다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HangingProduceGameTests {
    private HangingProduceGameTests() {
    }

    private static boolean survives(GameTestHelper helper, Block block, BlockPos pos) {
        return block.defaultBlockState().canSurvive(helper.getLevel(), helper.absolutePos(pos));
    }

    private static ItemStack craft(ServerLevel level, int width, int height, ItemLike... items) {
        List<ItemStack> grid = Stream.concat(Arrays.stream(items).map(ItemStack::new),
                Stream.generate(() -> ItemStack.EMPTY).limit((long) width * height - items.length)).toList();
        CraftingInput input = CraftingInput.of(width, height, grid);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void assertStack(GameTestHelper helper, ItemStack stack, Item item, int count) {
        helper.assertTrue(stack.is(item) && stack.getCount() == count, item + " " + count + "개여야 하는데 " + stack);
    }

    /** 마늘 타래와 고추 줄은 저마다 같은 장식 아래에 이어 달리지만 서로는 잇지 못하고, 옥수수 다발은 잇지 못한다. */
    @GameTest(template = "empty_5x4x5")
    public static void braidsChainButCornBunchDoesNot(GameTestHelper helper) {
        Block garlic = ModBlocks.GARLIC_BRAID.get();
        Block chili = ModBlocks.CHILI_PEPPER_STRING.get();
        Block corn = ModBlocks.CORN_BUNCH.get();
        Block[] hanging = {garlic, chili, corn};
        for (int i = 0; i < hanging.length; i++) {
            BlockPos pos = new BlockPos(1 + i, 2, 2);
            helper.assertFalse(survives(helper, hanging[i], pos), "위가 비면 매달 수 없다: " + hanging[i]);
            helper.setBlock(pos.above(), Blocks.OAK_PLANKS);
            helper.assertTrue(survives(helper, hanging[i], pos), "천장에 매달린다: " + hanging[i]);
            helper.setBlock(pos, hanging[i]);
        }
        helper.assertTrue(survives(helper, garlic, new BlockPos(1, 1, 2)), "마늘 타래를 잇는다");
        helper.assertTrue(survives(helper, chili, new BlockPos(2, 1, 2)), "고추 줄을 잇는다");
        helper.assertFalse(survives(helper, garlic, new BlockPos(2, 1, 2)), "고추 줄 아래에 마늘 타래는 못 단다");
        helper.assertFalse(survives(helper, corn, new BlockPos(3, 1, 2)), "옥수수 다발은 잇지 못한다");
        helper.succeed();
    }

    /** 이어 단 고추 줄은 천장을 치우면 위에서부터 모두 떨어져 줄 둘이 그대로 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void chainedStringsFallTogether(GameTestHelper helper) {
        BlockState string = ModBlocks.CHILI_PEPPER_STRING.get().defaultBlockState();
        BlockPos ceiling = new BlockPos(2, 3, 2);
        helper.setBlock(ceiling, Blocks.STONE);
        helper.setBlock(ceiling.below(), string);
        helper.setBlock(ceiling.below(2), string);
        helper.setBlock(ceiling, Blocks.AIR);
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(ModBlocks.CHILI_PEPPER_STRING.get(), ceiling.below());
            helper.assertBlockNotPresent(ModBlocks.CHILI_PEPPER_STRING.get(), ceiling.below(2));
            helper.assertItemEntityCountIs(ModItems.CHILI_PEPPER_STRING.get(), ceiling.below(2), 2.0, 2);
        });
    }

    /** 실 위에 작물 둘이면 타래·줄 둘, 실과 옥수수 셋이면 다발 하나. 풀면 넣은 만큼 작물이 돌아온다. */
    @GameTest(template = "empty_5x4x5")
    public static void hangingProduceRecipesReverse(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item garlic = ModItems.GARLIC.get();
        Item chili = ModItems.CHILI_PEPPER.get();
        Item corn = ModItems.CORN.get();
        assertStack(helper, craft(level, 1, 3, Items.STRING, garlic, garlic), ModItems.GARLIC_BRAID.get(), 2);
        assertStack(helper, craft(level, 1, 3, Items.STRING, chili, chili), ModItems.CHILI_PEPPER_STRING.get(), 2);
        assertStack(helper, craft(level, 2, 2, Items.STRING, corn, corn, corn), ModItems.CORN_BUNCH.get(), 1);
        assertStack(helper, craft(level, 1, 1, ModItems.GARLIC_BRAID.get()), garlic, 1);
        assertStack(helper, craft(level, 1, 1, ModItems.CHILI_PEPPER_STRING.get()), chili, 1);
        assertStack(helper, craft(level, 1, 1, ModItems.CORN_BUNCH.get()), corn, 3);
        helper.succeed();
    }

    /** 말린 홉 다발은 들보와 나뭇잎 아래에 하나씩 매달리고 잇지 못하며, 실과 홉 셋으로 묶고 풀면 홉 셋이 돌아온다. 들보를 치우면 다발이 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void driedHopsBunchHangsAndReverses(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Block bunch = ModBlocks.DRIED_HOPS_BUNCH.get();
        Item hops = ModItems.HOPS.get();
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.assertFalse(survives(helper, bunch, pos), "위가 비면 매달 수 없다");
        helper.setBlock(pos.above(), Blocks.OAK_LEAVES);
        helper.assertTrue(survives(helper, bunch, pos), "나뭇잎 아래");
        helper.setBlock(pos.above(), Blocks.STRIPPED_DARK_OAK_LOG);
        helper.assertTrue(survives(helper, bunch, pos), "들보 아래");
        helper.setBlock(pos, bunch);
        helper.assertFalse(survives(helper, bunch, pos.below()), "잇지 못한다");
        assertStack(helper, craft(level, 2, 2, Items.STRING, hops, hops, hops), ModItems.DRIED_HOPS_BUNCH.get(), 1);
        assertStack(helper, craft(level, 1, 1, ModItems.DRIED_HOPS_BUNCH.get()), hops, 3);
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.runAfterDelay(5, () -> {
            helper.assertBlockNotPresent(bunch, pos);
            helper.assertItemEntityCountIs(ModItems.DRIED_HOPS_BUNCH.get(), pos, 2.0, 1);
            helper.succeed();
        });
    }

    /** 네더·엔드 고추 줄과 버섯 줄은 이어 달리고 밀 다발은 잇지 못하며, 조리법은 오버월드 장식과 같은 비율이다. */
    @GameTest(template = "empty_5x4x5")
    public static void dimensionProduceHangsAndReverses(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos.above(), Blocks.BLACKSTONE);
        Map<Item, Item> strings = Map.of(
                ModItems.FLAME_PEPPER_STRING.get(), ModItems.FLAME_PEPPER.get(),
                ModItems.BLUE_FLAME_PEPPER_STRING.get(), ModItems.BLUE_FLAME_PEPPER.get(),
                ModItems.ENDER_PEPPER_STRING.get(), ModItems.ENDER_PEPPER.get(),
                ModItems.GALAXY_MUSHROOM_STRING.get(), ModItems.GALAXY_MUSHROOM.get());
        strings.forEach((string, crop) -> {
            Block block = Block.byItem(string);
            helper.setBlock(pos, block);
            helper.assertTrue(survives(helper, block, pos.below()), "이어 단다: " + string);
            assertStack(helper, craft(level, 1, 3, Items.STRING, crop, crop), string, 2);
            assertStack(helper, craft(level, 1, 1, string), crop, 1);
        });
        Map<Item, Item> bunches = Map.of(
                ModItems.ASH_WHEAT_BUNCH.get(), ModItems.ASH_WHEAT.get(),
                ModItems.STARLIGHT_WHEAT_BUNCH.get(), ModItems.STARLIGHT_WHEAT.get());
        bunches.forEach((bunch, crop) -> {
            Block block = Block.byItem(bunch);
            helper.setBlock(pos, block);
            helper.assertTrue(survives(helper, block, pos), "천장에 매단다: " + bunch);
            helper.assertFalse(survives(helper, block, pos.below()), "잇지 못한다: " + bunch);
            assertStack(helper, craft(level, 2, 2, Items.STRING, crop, crop, crop), bunch, 1);
            assertStack(helper, craft(level, 1, 1, bunch), crop, 3);
        });
        helper.succeed();
    }
}
