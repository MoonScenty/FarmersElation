package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.ProduceBasketBlockEntity;
import me.moonscenty.farmerselation.item.ProduceBasketItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 농산물 바구니: 섞어 담기, 들고 다니기, 보조 손에 들고 줍기, 호퍼와 제작 (설계 문서 9장). */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ProduceBasketGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final Item[] NINE = {Items.WHEAT, Items.CARROT, Items.POTATO, Items.BEETROOT, Items.APPLE,
            Items.SWEET_BERRIES, Items.BROWN_MUSHROOM, Items.PUMPKIN, Items.MELON_SLICE};

    private ProduceBasketGameTests() {
    }

    private static ProduceBasketBlockEntity basket(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.PRODUCE_BASKET.get());
        return helper.getBlockEntity(POS);
    }

    private static int count(ItemStack basket, Item item) {
        return basket.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).stream()
                .filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static ItemEntity drop(GameTestHelper helper, ItemStack stack) {
        ItemEntity entity = helper.spawnItem(stack.getItem(), 2.5F, 1.5F, 2.5F);
        entity.getItem().setCount(stack.getCount());
        entity.setNoPickUpDelay();
        return entity;
    }

    /** 여러 수확물을 아홉 묶음까지 섞어 담고, 빈손으로 나중 것부터 꺼낸다. 수확물이 아니면 담지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void mixesNineStacksOfProduce(GameTestHelper helper) {
        ProduceBasketBlockEntity basket = basket(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item item : NINE) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item, 64));
            helper.useBlock(POS, player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "담는다: " + item);
        }
        helper.assertTrue(basket.signal() == 15, "가득 차면 비교기 15: " + basket.signal());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT, 3));
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 3, "가득 차면 더 담지 않는다");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        helper.useBlock(POS, player);
        helper.assertTrue(!ProduceBasketBlockEntity.accepts(new ItemStack(Items.STICK)) && !basket.getItem(8).isEmpty(), "막대기는 담지도 꺼내지도 않는다");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "꺼낸 것은 손에 들지 않는다");
        helper.assertTrue(player.getInventory().countItem(Items.MELON_SLICE) == 64 && player.getInventory().countItem(Items.PUMPKIN) == 64, "나중 것부터 꺼낸다");
        helper.succeed();
    }

    /** 웅크리고 빈손으로 누르거나 바구니를 들고 쓰면 인벤토리의 수확물을 쓸어 담는다. 단축 칸은 건드리지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sneakingSweepsTheInventory(GameTestHelper helper) {
        ProduceBasketBlockEntity basket = basket(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(3, new ItemStack(Items.CARROT, 7));
        player.getInventory().setItem(12, new ItemStack(Items.CARROT, 40));
        player.getInventory().setItem(20, new ItemStack(ModItems.RED_GRAPE.get(), 9));
        player.getInventory().setItem(21, new ItemStack(Items.STICK, 5));
        player.setShiftKeyDown(true);
        helper.useBlock(POS, player);
        helper.assertTrue(basket.getItem(0).is(Items.CARROT) && basket.getItem(0).getCount() == 40 && basket.getItem(1).getCount() == 9, "쓸어 담는다");
        helper.assertTrue(player.getInventory().countItem(Items.CARROT) == 7 && player.getInventory().countItem(Items.STICK) == 5, "단축 칸과 다른 물건은 그대로");

        ItemStack held = new ItemStack(ModItems.PRODUCE_BASKET.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        player.getInventory().setItem(12, new ItemStack(Items.WHEAT, 30));
        held.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(count(held, Items.WHEAT) == 30 && player.getInventory().countItem(Items.WHEAT) == 0, "든 바구니에도 담는다");
        helper.succeed();
    }

    /** 부수면 담긴 것째 떨어지고 다시 놓으면 그대로다. 빈 바구니에는 아무것도 붙지 않는다. 담긴 바구니는 상자 아이템에 들지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingKeepsProduce(GameTestHelper helper) {
        for (boolean filled : new boolean[] {false, true}) {
            ProduceBasketBlockEntity basket = basket(helper);
            if (filled) {
                basket.insert(new ItemStack(Items.WHEAT, 50));
                basket.insert(new ItemStack(Items.APPLE, 4));
            }
            helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
            List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2.0));
            helper.assertTrue(drops.size() == 1 && drops.get(0).getItem().is(ModItems.PRODUCE_BASKET.get()), "바구니 하나만 떨어진다: " + drops);
            ItemStack item = drops.get(0).getItem().copy();
            drops.get(0).discard();
            helper.assertTrue(item.has(DataComponents.CONTAINER) == filled, "내용물: " + filled);
            helper.assertTrue(item.canFitInsideContainerItems() != filled, "담긴 바구니는 셜커 상자에 넣지 못한다");
            if (filled) {
                helper.assertTrue(count(item, Items.WHEAT) == 50 && count(item, Items.APPLE) == 4, "담긴 것째");
                Player player = helper.makeMockPlayer(GameType.SURVIVAL);
                player.setItemInHand(InteractionHand.MAIN_HAND, item);
                helper.placeAt(player, item, POS.below(), Direction.UP);
                ProduceBasketBlockEntity placed = helper.getBlockEntity(POS);
                helper.assertTrue(placed.getItem(0).getCount() == 50 && placed.getItem(1).is(Items.APPLE), "다시 놓아도 그대로");
            }
        }
        helper.succeed();
    }

    /** 보조 손에 들고 있으면 줍는 수확물이 바구니에 담긴다. 넘친 것과 다른 물건은 인벤토리로, 막 던진 것은 그대로 둔다. */
    @GameTest(template = "empty_5x4x5")
    public static void offhandBasketCollectsPickups(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack basket = new ItemStack(ModItems.PRODUCE_BASKET.get());
        player.setItemInHand(InteractionHand.OFF_HAND, basket);
        ItemEntity wheat = drop(helper, new ItemStack(Items.WHEAT, 12));
        wheat.setPickUpDelay(20);
        wheat.playerTouch(player);
        helper.assertTrue(count(basket, Items.WHEAT) == 0 && !wheat.isRemoved(), "막 던진 것은 줍지 않는다");
        wheat.setNoPickUpDelay();
        wheat.playerTouch(player);
        helper.assertTrue(count(basket, Items.WHEAT) == 12 && wheat.isRemoved(), "바구니에 담긴다");
        helper.assertTrue(player.getInventory().countItem(Items.WHEAT) == 0, "인벤토리에는 들어가지 않는다");
        drop(helper, new ItemStack(Items.STICK, 2)).playerTouch(player);
        helper.assertTrue(player.getInventory().countItem(Items.STICK) == 2, "다른 물건은 인벤토리로");

        for (int i = 0; i < ProduceBasketBlockEntity.SLOTS; i++) {
            ProduceBasketItem.insert(basket, new ItemStack(Items.WHEAT, 63));
        }
        helper.assertTrue(count(basket, Items.WHEAT) == 576, "아홉 묶음까지: " + count(basket, Items.WHEAT));
        drop(helper, new ItemStack(Items.WHEAT, 10)).playerTouch(player);
        helper.assertTrue(player.getInventory().countItem(Items.WHEAT) == 10, "가득 차면 평소대로 줍는다");

        basket.remove(DataComponents.CONTAINER);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.OFF_HAND, basket);
        for (int i = 0; i < ProduceBasketBlockEntity.SLOTS; i++) {
            ProduceBasketItem.insert(basket, new ItemStack(Items.WHEAT, i == 0 ? 60 : 64));
        }
        ItemEntity part = drop(helper, new ItemStack(Items.WHEAT, 10));
        part.playerTouch(player);
        helper.assertTrue(count(basket, Items.WHEAT) == 576 && player.getInventory().countItem(Items.WHEAT) == 6 && part.isRemoved(),
                "넷은 바구니에, 여섯은 인벤토리에: " + player.getInventory().countItem(Items.WHEAT));
        helper.succeed();
    }

    /** 상자로 묶는 농산물은 모두 담긴다. 위에서 넣고 아래로 꺼내며, 막대기와 짚으로 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void acceptsAllProduceAndHoppers(GameTestHelper helper) {
        int crates = 0;
        for (var id : BuiltInRegistries.ITEM.keySet()) {
            var produce = id.withPath(path -> path.replaceFirst("_crate$", ""));
            if (id.getNamespace().equals(FarmersElation.MOD_ID) && !produce.equals(id) && BuiltInRegistries.ITEM.containsKey(produce)) {
                crates++;
                helper.assertTrue(ProduceBasketBlockEntity.accepts(new ItemStack(BuiltInRegistries.ITEM.get(produce))), "담을 수 있다: " + produce);
            }
        }
        helper.assertTrue(crates > 60, "상자로 묶는 농산물을 찾았다: " + crates);
        ProduceBasketBlockEntity basket = basket(helper);
        BlockPos at = helper.absolutePos(POS);
        IItemHandler top = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, at, Direction.UP);
        IItemHandler bottom = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, at, Direction.DOWN);
        helper.assertTrue(top.insertItem(0, new ItemStack(Items.WHEAT, 5), false).isEmpty() && basket.getItem(0).getCount() == 5, "위에서 넣는다");
        helper.assertTrue(top.insertItem(1, new ItemStack(Items.STICK), false).getCount() == 1, "막대기는 넣지 못한다");
        helper.assertTrue(bottom.extractItem(0, 5, false).getCount() == 5, "아래로 꺼낸다");

        ItemStack s = new ItemStack(Items.STICK);
        ItemStack w = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.STRAW.get());
        ItemStack e = ItemStack.EMPTY;
        CraftingInput grid = CraftingInput.of(3, 3, List.of(e, s, e, s, e, s, w, w, w));
        var found = helper.getLevel().getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(found.size() == 1 && found.get(0).value().assemble(grid, helper.getLevel().registryAccess()).is(ModItems.PRODUCE_BASKET.get()),
                "제작: " + found);
        helper.succeed();
    }
}
