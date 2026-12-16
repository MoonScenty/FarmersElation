package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import me.moonscenty.farmerselation.item.FruitPickerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 과일 수확기: 둘레 3×3×3의 익은 과일 잎만 한꺼번에 따서 인벤토리로 넣고, 멀리서도 닿는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FruitPickerGameTests {
    private static final BlockPos CENTER = new BlockPos(3, 2, 2);

    private FruitPickerGameTests() {
    }

    private static BlockState leaves(int age) {
        return ModBlocks.ORANGE_LEAVES.get().defaultBlockState().setValue(FruitLeavesBlock.AGE, age)
                .setValue(FruitLeavesBlock.PERSISTENT, true);
    }

    private static int age(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(FruitLeavesBlock.AGE);
    }

    private static int count(Player player, Item item) {
        return player.getInventory().items.stream().filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    /** 가운데 둘레 3×3×3에 익은 잎 다섯, 덜 익은 잎 하나, 바깥에 익은 잎 하나. */
    private static void orchard(GameTestHelper helper) {
        for (BlockPos pos : List.of(CENTER, CENTER.above(), CENTER.below(), CENTER.north(), CENTER.east().south())) {
            helper.setBlock(pos, leaves(FruitLeavesBlock.MAX_AGE));
        }
        helper.setBlock(CENTER.south(), leaves(1));
        helper.setBlock(new BlockPos(0, 2, 4), leaves(FruitLeavesBlock.MAX_AGE));
    }

    private static Player picker(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.FRUIT_PICKER.get()));
        return player;
    }

    /** 손이 닿는 잎을 누르면 둘레의 익은 잎 다섯을 따서 열매가 인벤토리로 들어온다. 덜 익은 잎과 바깥은 그대로. */
    @GameTest(template = "empty_5x4x5")
    public static void pickerHarvestsRipeLeavesAroundIntoInventory(GameTestHelper helper) {
        orchard(helper);
        Player player = picker(helper);
        helper.useBlock(CENTER, player);
        for (BlockPos pos : List.of(CENTER, CENTER.above(), CENTER.below(), CENTER.north(), CENTER.east().south())) {
            helper.assertTrue(age(helper, pos) == 0, "땄다: " + pos);
        }
        helper.assertTrue(age(helper, CENTER.south()) == 1, "덜 익은 잎은 그대로");
        helper.assertTrue(age(helper, new BlockPos(0, 2, 4)) == FruitLeavesBlock.MAX_AGE, "둘레 바깥은 그대로");
        helper.assertTrue(count(player, ModItems.ORANGE.get()) >= 5, "오렌지가 인벤토리로: " + count(player, ModItems.ORANGE.get()));
        helper.assertTrue(helper.getEntities(EntityType.ITEM, CENTER, 4.0).isEmpty(), "떨어진 열매가 없다");
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 5, "다섯 번 닳았다");
        helper.succeed();
    }

    /** 허공에서 우클릭해도 바라보는 쪽으로 닿는 잎을 딴다 (8칸까지). */
    @GameTest(template = "empty_5x4x5")
    public static void pickerReachesLeavesFarAway(GameTestHelper helper) {
        helper.assertTrue(FruitPickerItem.REACH == 8.0, "8칸");
        BlockPos target = new BlockPos(4, 2, 2);
        helper.setBlock(target, leaves(FruitLeavesBlock.MAX_AGE));
        Player player = picker(helper);
        Vec3 feet = helper.absoluteVec(new Vec3(0.5, 2.5 - player.getEyeHeight(), 2.5));
        player.moveTo(feet.x, feet.y, feet.z);
        player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                Vec3.atCenterOf(helper.absolutePos(target)));
        ItemStack stack = player.getMainHandItem();
        stack.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(age(helper, target) == 0, "멀리 있는 잎을 땄다");
        helper.assertTrue(count(player, ModItems.ORANGE.get()) >= 1, "오렌지");
        helper.succeed();
    }

    /** 제작법, 행운·내구성·수선을 붙일 수 있고 실로 고친다. 빈손으로 누르면 예전처럼 한 잎만 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void pickerRecipeAndEnchantments(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack e = ItemStack.EMPTY;
        ItemStack t = new ItemStack(Items.STRING);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        ItemStack s = new ItemStack(Items.STICK);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(e, t, i, e, s, t, s, e, e));
        ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.FRUIT_PICKER.get()), "과일 수확기: " + result);
        ItemStack picker = new ItemStack(ModItems.FRUIT_PICKER.get());
        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (var key : List.of(Enchantments.FORTUNE, Enchantments.UNBREAKING, Enchantments.MENDING)) {
            helper.assertTrue(enchantments.getOrThrow(key).value().isSupportedItem(picker), "붙일 수 있다: " + key.location());
        }
        helper.assertTrue(picker.getMaxDamage() == FruitPickerItem.DURABILITY && picker.isEnchantable(), "내구도 250, 인챈트");
        helper.assertTrue(picker.getItem().isValidRepairItem(picker, new ItemStack(Items.STRING)), "실로 고친다");

        helper.setBlock(CENTER, leaves(FruitLeavesBlock.MAX_AGE));
        helper.setBlock(CENTER.above(), leaves(FruitLeavesBlock.MAX_AGE));
        helper.useBlock(CENTER, helper.makeMockPlayer(GameType.SURVIVAL));
        helper.assertTrue(age(helper, CENTER) == 0 && age(helper, CENTER.above()) == FruitLeavesBlock.MAX_AGE,
                "빈손이면 한 잎만");
        helper.assertTrue(helper.getEntities(EntityType.ITEM, CENTER, 3.0).stream()
                .anyMatch(en -> en.getItem().is(ModItems.ORANGE.get())), "빈손이면 열매가 떨어진다");
        helper.succeed();
    }
}
