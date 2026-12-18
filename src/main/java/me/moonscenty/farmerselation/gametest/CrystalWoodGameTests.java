package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 수정나무 목재 세트: 도끼로 껍질을 벗기고, 바닐라 나무 세트처럼 판자와 목재 블록을 만든다. 불에 타지 않는다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CrystalWoodGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private CrystalWoodGameTests() {
    }

    private static void strip(GameTestHelper helper, Block from, Block to) {
        helper.setBlock(POS, from.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        BlockPos abs = helper.absolutePos(POS);
        helper.useBlock(POS, player, new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false));
        helper.assertBlockPresent(to, POS);
        helper.assertBlockProperty(POS, RotatedPillarBlock.AXIS, Direction.Axis.X);
    }

    /** 원목·목재는 도끼로 우클릭하면 축을 그대로 둔 채 껍질이 벗겨진다. */
    @GameTest(template = "empty_5x4x5")
    public static void axeStripsCrystalLogAndWood(GameTestHelper helper) {
        strip(helper, ModBlocks.CRYSTAL_LOG.get(), ModBlocks.STRIPPED_CRYSTAL_LOG.get());
        strip(helper, ModBlocks.CRYSTAL_WOOD.get(), ModBlocks.STRIPPED_CRYSTAL_WOOD.get());
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, int w, int h, ItemStack... grid) {
        ServerLevel level = helper.getLevel();
        CraftingInput input = CraftingInput.of(w, h, List.of(grid));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 원목 넷 가지 어느 것이든 판자 넷. 판자로 계단·반 블록·울타리·문 같은 바닐라 목재 블록을 만든다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalPlanksAndWoodBlocksCraft(GameTestHelper helper) {
        for (var log : List.of(ModItems.CRYSTAL_LOG, ModItems.CRYSTAL_WOOD, ModItems.STRIPPED_CRYSTAL_LOG, ModItems.STRIPPED_CRYSTAL_WOOD)) {
            ItemStack planks = craft(helper, 1, 1, new ItemStack(log.get()));
            helper.assertTrue(planks.is(ModItems.CRYSTAL_PLANKS.get()) && planks.getCount() == 4, log.getId() + " -> 판자 넷: " + planks);
        }
        ItemStack l = new ItemStack(ModItems.CRYSTAL_LOG.get());
        ItemStack wood = craft(helper, 2, 2, l, l, l, l);
        helper.assertTrue(wood.is(ModItems.CRYSTAL_WOOD.get()) && wood.getCount() == 3, "원목 넷 -> 목재 셋: " + wood);
        ItemStack p = new ItemStack(ModItems.CRYSTAL_PLANKS.get());
        ItemStack e = ItemStack.EMPTY;
        ItemStack slab = craft(helper, 3, 1, p, p, p);
        helper.assertTrue(slab.is(ModItems.CRYSTAL_SLAB.get()) && slab.getCount() == 6, "반 블록 여섯: " + slab);
        ItemStack door = craft(helper, 2, 3, p, p, p, p, p, p);
        helper.assertTrue(door.is(ModItems.CRYSTAL_DOOR.get()) && door.getCount() == 3, "문 셋: " + door);
        ItemStack stairs = craft(helper, 3, 3, p, e, e, p, p, e, p, p, p);
        helper.assertTrue(stairs.is(ModItems.CRYSTAL_STAIRS.get()), "계단: " + stairs);
        ItemStack stick = new ItemStack(Items.STICK);
        ItemStack fence = craft(helper, 3, 2, p, stick, p, p, stick, p);
        helper.assertTrue(fence.is(ModItems.CRYSTAL_FENCE.get()), "울타리: " + fence);
        ItemStack button = craft(helper, 1, 1, p);
        helper.assertTrue(button.is(ModItems.CRYSTAL_BUTTON.get()), "버튼: " + button);
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("crystal_fence_gate", "crystal_trapdoor", "crystal_pressure_plate", "stripped_crystal_wood")) {
            helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(FarmersElation.MOD_ID, id)).isPresent(),
                    id + " 레시피");
        }
        helper.succeed();
    }

    /** 바닐라 목재 태그에 들어가 다른 모드·바닐라 레시피가 받는다. 진홍빛 나무처럼 불에 타지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalWoodIsTaggedAndFireproof(GameTestHelper helper) {
        helper.assertTrue(ModBlocks.CRYSTAL_PLANKS.get().defaultBlockState().is(BlockTags.PLANKS), "판자 태그");
        helper.assertTrue(ModBlocks.STRIPPED_CRYSTAL_LOG.get().defaultBlockState().is(BlockTags.LOGS), "원목 태그");
        helper.assertFalse(ModBlocks.CRYSTAL_LOG.get().defaultBlockState().is(BlockTags.LOGS_THAT_BURN), "타는 원목이 아니다");
        helper.assertTrue(ModBlocks.CRYSTAL_DOOR.get().defaultBlockState().is(BlockTags.WOODEN_DOORS), "나무 문 태그");
        helper.assertTrue(new ItemStack(ModItems.CRYSTAL_PLANKS.get()).is(ItemTags.NON_FLAMMABLE_WOOD), "타지 않는 나무 아이템 태그");
        helper.assertTrue(new ItemStack(ModItems.CRYSTAL_SLAB.get()).is(ItemTags.WOODEN_SLABS), "나무 반 블록 태그");
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        for (Block block : List.of(ModBlocks.CRYSTAL_PLANKS.get(), ModBlocks.CRYSTAL_LOG.get(), ModBlocks.CRYSTAL_FENCE.get())) {
            BlockState state = block.defaultBlockState();
            helper.assertTrue(state.getFlammability(level, abs, Direction.UP) == 0, block + " 타지 않는다");
        }
        helper.succeed();
    }

    /** 문은 두 칸짜리로 놓이고 부수면 문 하나가 떨어진다. 반 블록 두 장을 겹쳐 부수면 둘이 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalDoorAndSlabDrop(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CRYSTAL_DOOR.get()));
        helper.setBlock(POS.below(), net.minecraft.world.level.block.Blocks.STONE);
        BlockPos floor = helper.absolutePos(POS.below());
        helper.useBlock(POS.below(), player, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
        helper.assertBlockPresent(ModBlocks.CRYSTAL_DOOR.get(), POS);
        helper.assertBlockPresent(ModBlocks.CRYSTAL_DOOR.get(), POS.above());
        level.destroyBlock(helper.absolutePos(POS), true, player);
        helper.assertBlockNotPresent(ModBlocks.CRYSTAL_DOOR.get(), POS.above());

        BlockPos slabPos = new BlockPos(0, 1, 0);
        helper.setBlock(slabPos, ModBlocks.CRYSTAL_SLAB.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE));
        level.destroyBlock(helper.absolutePos(slabPos), true);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(6));
        int doors = drops.stream().filter(d -> d.getItem().is(ModItems.CRYSTAL_DOOR.get())).mapToInt(d -> d.getItem().getCount()).sum();
        int slabs = drops.stream().filter(d -> d.getItem().is(ModItems.CRYSTAL_SLAB.get())).mapToInt(d -> d.getItem().getCount()).sum();
        helper.assertTrue(doors == 1, "문 하나: " + doors);
        helper.assertTrue(slabs == 2, "반 블록 둘: " + slabs);
        helper.succeed();
    }

    /** 표지판·매다는 표지판·보트·상자 보트도 바닐라 나무와 같은 제작법. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalSignsAndBoatsCraft(GameTestHelper helper) {
        ItemStack p = new ItemStack(ModItems.CRYSTAL_PLANKS.get());
        ItemStack e = ItemStack.EMPTY;
        ItemStack stick = new ItemStack(Items.STICK);
        ItemStack sign = craft(helper, 3, 3, p, p, p, p, p, p, e, stick, e);
        helper.assertTrue(sign.is(ModItems.CRYSTAL_SIGN.get()) && sign.getCount() == 3, "표지판 셋: " + sign);
        ItemStack chain = new ItemStack(Items.CHAIN);
        ItemStack log = new ItemStack(ModItems.STRIPPED_CRYSTAL_LOG.get());
        ItemStack hanging = craft(helper, 3, 3, chain, e, chain, log, log, log, log, log, log);
        helper.assertTrue(hanging.is(ModItems.CRYSTAL_HANGING_SIGN.get()) && hanging.getCount() == 6, "매다는 표지판 여섯: " + hanging);
        ItemStack boat = craft(helper, 3, 2, p, e, p, p, p, p);
        helper.assertTrue(boat.is(ModItems.CRYSTAL_BOAT.get()) && boat.getCount() == 1, "보트: " + boat);
        ItemStack chestBoat = craft(helper, 2, 1, new ItemStack(Items.CHEST), new ItemStack(ModItems.CRYSTAL_BOAT.get()));
        helper.assertTrue(chestBoat.is(ModItems.CRYSTAL_CHEST_BOAT.get()), "상자 보트: " + chestBoat);
        helper.assertTrue(sign.is(ItemTags.SIGNS) && hanging.is(ItemTags.HANGING_SIGNS) && boat.is(ItemTags.BOATS)
                && chestBoat.is(ItemTags.CHEST_BOATS), "바닐라 표지판·보트 태그");
        helper.assertTrue(sign.is(ItemTags.NON_FLAMMABLE_WOOD), "표지판도 타지 않는 나무");
        helper.succeed();
    }

    /** 네 가지 표지판 블록 모두 바닐라 표지판 블록 엔티티를 받아 글을 쓸 수 있고, 벽 표지판을 부수면 표지판이 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalSignsHoldSignBlockEntity(GameTestHelper helper) {
        List<Block> signs = List.of(ModBlocks.CRYSTAL_SIGN.get(), ModBlocks.CRYSTAL_WALL_SIGN.get(),
                ModBlocks.CRYSTAL_HANGING_SIGN.get(), ModBlocks.CRYSTAL_WALL_HANGING_SIGN.get());
        for (int i = 0; i < signs.size(); i++) {
            BlockPos pos = new BlockPos(i, 1, 0);
            helper.setBlock(pos, signs.get(i));
            var be = helper.getBlockEntity(pos);
            helper.assertTrue(be instanceof net.minecraft.world.level.block.entity.SignBlockEntity, signs.get(i) + " 표지판 블록 엔티티: " + be);
            helper.assertTrue(be.getType().isValid(helper.getBlockState(pos)), signs.get(i) + " 블록 엔티티 종류가 받아들인다");
        }
        helper.assertTrue(helper.getBlockEntity(new BlockPos(2, 1, 0)) instanceof net.minecraft.world.level.block.entity.HangingSignBlockEntity,
                "매다는 표지판은 매다는 표지판 블록 엔티티");
        helper.assertTrue(ModBlocks.CRYSTAL_WALL_SIGN.get().defaultBlockState().is(BlockTags.WALL_SIGNS), "벽 표지판 태그");
        helper.assertTrue(new ItemStack(ModItems.CRYSTAL_SIGN.get()).getHoverName().getString()
                .equals(new ItemStack(ModBlocks.CRYSTAL_WALL_SIGN.get().asItem()).getHoverName().getString()), "벽 표지판도 표지판 아이템");

        ServerLevel level = helper.getLevel();
        BlockPos wall = new BlockPos(1, 1, 0);
        level.destroyBlock(helper.absolutePos(wall), true);
        BlockPos wallHanging = new BlockPos(3, 1, 0);
        level.destroyBlock(helper.absolutePos(wallHanging), true);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(wall)).inflate(4));
        helper.assertTrue(drops.stream().anyMatch(d -> d.getItem().is(ModItems.CRYSTAL_SIGN.get())), "벽 표지판 -> 표지판");
        helper.assertTrue(drops.stream().anyMatch(d -> d.getItem().is(ModItems.CRYSTAL_HANGING_SIGN.get())), "벽 매다는 표지판 -> 매다는 표지판");
        helper.succeed();
    }

    /** 수정나무 보트 종류: 바닐라 보트 엔티티가 그 종류로 수정나무 보트를 떨어뜨리고, 발사기가 보트를 띄운다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalBoatTypeDropsCrystalBoat(GameTestHelper helper) {
        var type = me.moonscenty.farmerselation.registry.ModBoatTypes.CRYSTAL.getValue();
        helper.assertTrue(net.minecraft.world.entity.vehicle.Boat.Type.byName(FarmersElation.MOD_ID + ":crystal") == type, "이름으로 찾는 보트 종류");
        helper.assertTrue(type.getPlanks() == ModBlocks.CRYSTAL_PLANKS.get(), "부서지면 수정나무 판자");
        ServerLevel level = helper.getLevel();
        var boat = new net.minecraft.world.entity.vehicle.Boat(net.minecraft.world.entity.EntityType.BOAT, level);
        boat.setVariant(type);
        helper.assertTrue(boat.getDropItem() == ModItems.CRYSTAL_BOAT.get(), "보트 -> 수정나무 보트: " + boat.getDropItem());
        var chestBoat = new net.minecraft.world.entity.vehicle.ChestBoat(net.minecraft.world.entity.EntityType.CHEST_BOAT, level);
        chestBoat.setVariant(type);
        helper.assertTrue(chestBoat.getDropItem() == ModItems.CRYSTAL_CHEST_BOAT.get(), "상자 보트 -> 수정나무 상자 보트: " + chestBoat.getDropItem());
        helper.assertTrue(boat.getName().getString().equals(new ItemStack(ModItems.CRYSTAL_BOAT.get()).getHoverName().getString()), "보트 이름");

        // 발사기 앞 물에 수정나무 보트가 뜬다.
        BlockPos dispenser = new BlockPos(1, 1, 2);
        helper.setBlock(dispenser, net.minecraft.world.level.block.Blocks.DISPENSER.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DispenserBlock.FACING, Direction.EAST));
        helper.setBlock(dispenser.east(), net.minecraft.world.level.block.Blocks.WATER);
        var be = (net.minecraft.world.level.block.entity.DispenserBlockEntity) helper.getBlockEntity(dispenser);
        be.setItem(0, new ItemStack(ModItems.CRYSTAL_BOAT.get()));
        helper.setBlock(dispenser.north(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> {
            var boats = level.getEntitiesOfClass(net.minecraft.world.entity.vehicle.Boat.class, new AABB(helper.absolutePos(dispenser)).inflate(4));
            helper.assertTrue(boats.stream().anyMatch(b -> b.getVariant() == type && !(b instanceof net.minecraft.world.entity.vehicle.ChestBoat)),
                    "발사기가 띄운 수정나무 보트: " + boats);
        });
    }
}
