package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndEnergyCrystalBlock;
import me.moonscenty.farmerselation.block.EndFarmlandBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.TilledSoilBlock;
import me.moonscenty.farmerselation.item.DimensionFertilizerItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 엔드 작물 3차 묶음 (설계 문서 7.3): 공허 경작지의 중력호박·드래곤베리, 별빛 경작지의 별빛멜론·수정연근.
 * 수정연근은 근처에 충전된 엔드 에너지 결정이 있어야 자란다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndFarmlandCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();
    private static final BlockPos ROOF = CROP.above();
    private static final BlockPos CRYSTAL = new BlockPos(0, 1, 0);

    private EndFarmlandCropGameTests() {
    }

    private static BlockState voidFarmland(boolean charged) {
        return ModBlocks.VOID_FARMLAND.get().defaultBlockState().setValue(EndFarmlandBlock.Void.VOID, charged ? TilledSoilBlock.MAX_CHARGE : 0);
    }

    private static BlockState starlightFarmland(boolean charged) {
        return ModBlocks.STARLIGHT_FARMLAND.get().defaultBlockState()
                .setValue(EndFarmlandBlock.Starlight.STARLIGHT, charged ? TilledSoilBlock.MAX_CHARGE : 0);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 공허 경작지 작물은 공허 경작지에만, 별빛 경작지 작물은 별빛 경작지에만 심긴다. 엔드 토양에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void endFarmlandCropsPlantOnTheirFarmland(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        record Plant(Item seed, Block crop, Block soil, Block wrong) {
        }
        for (Plant p : List.of(new Plant(ModItems.GRAVITY_PUMPKIN_SEEDS.get(), ModBlocks.GRAVITY_PUMPKIN_STEM.get(),
                        ModBlocks.VOID_FARMLAND.get(), ModBlocks.STARLIGHT_FARMLAND.get()),
                new Plant(ModItems.DRAGON_BERRY.get(), ModBlocks.DRAGON_BERRY_CROP.get(), ModBlocks.VOID_FARMLAND.get(),
                        ModBlocks.STARLIGHT_FARMLAND.get()),
                new Plant(ModItems.STARLIGHT_MELON_SEEDS.get(), ModBlocks.STARLIGHT_MELON_STEM.get(),
                        ModBlocks.STARLIGHT_FARMLAND.get(), ModBlocks.VOID_FARMLAND.get()),
                new Plant(ModItems.CRYSTAL_LOTUS_ROOT.get(), ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get(),
                        ModBlocks.STARLIGHT_FARMLAND.get(), ModBlocks.VOID_FARMLAND.get()))) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(p.seed(), 2));
            for (Block wrong : List.of(p.wrong(), ModBlocks.END_SOIL.get(), Blocks.END_STONE)) {
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, wrong);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockNotPresent(p.crop(), CROP);
            }
            helper.setBlock(SOIL, p.soil());
            helper.useBlock(SOIL, player, top);
            helper.assertBlockPresent(p.crop(), CROP);
            helper.assertTrue(player.getMainHandItem().getCount() == 1, p.seed() + " 하나가 쓰인다");
        }
        helper.succeed();
    }

    /** 줄기: 기운이 빠진 경작지에서는 안 자라고, 찬 경작지에서는 다 자라 옆 엔드 돌 위에 열매를 맺는다. 중력호박은 공중에서 떨어진다. */
    @GameTest(template = "empty_5x4x5", timeoutTicks = 200)
    public static void endStemsGrowFruitOnEndGround(GameTestHelper helper) {
        record Stem(Block stem, Block fruit, Block attached, boolean voidSoil) {
        }
        for (Stem s : List.of(new Stem(ModBlocks.GRAVITY_PUMPKIN_STEM.get(), ModBlocks.GRAVITY_PUMPKIN.get(),
                        ModBlocks.ATTACHED_GRAVITY_PUMPKIN_STEM.get(), true),
                new Stem(ModBlocks.STARLIGHT_MELON_STEM.get(), ModBlocks.STARLIGHT_MELON.get(),
                        ModBlocks.ATTACHED_STARLIGHT_MELON_STEM.get(), false))) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                helper.setBlock(SOIL.relative(d), Blocks.END_STONE);
                helper.setBlock(CROP.relative(d), Blocks.AIR);
            }
            helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
            helper.setBlock(SOIL, s.voidSoil() ? voidFarmland(false) : starlightFarmland(false));
            helper.setBlock(CROP, s.stem());
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, StemBlock.AGE, 0);

            helper.setBlock(SOIL, s.voidSoil() ? voidFarmland(true) : starlightFarmland(true));
            for (int i = 0; i < 4000 && !helper.getBlockState(CROP).is(s.attached()); i++) {
                randomTicks(helper, CROP, 1);
            }
            helper.assertBlockPresent(s.attached(), CROP);
            Direction facing = helper.getBlockState(CROP).getValue(AttachedStemBlock.FACING);
            helper.assertBlockPresent(s.fruit(), CROP.relative(facing));
            helper.setBlock(CROP.relative(facing), Blocks.AIR);
            helper.assertBlockPresent(s.stem(), CROP);
        }
        // 중력호박은 모래처럼 떨어진다.
        BlockPos high = new BlockPos(0, 3, 4);
        helper.setBlock(new BlockPos(0, 1, 4), Blocks.END_STONE);
        helper.setBlock(high, ModBlocks.GRAVITY_PUMPKIN.get());
        helper.succeedWhen(() -> helper.assertBlockPresent(ModBlocks.GRAVITY_PUMPKIN.get(), new BlockPos(0, 2, 4)));
    }

    /** 수정연근은 기운이 찬 별빛 경작지에서도 충전된 결정이 없으면 안 자란다. 결정이 있으면 다 자란다. 다 닳은 결정은 소용없다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalLotusRootNeedsChargedCrystal(GameTestHelper helper) {
        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, starlightFarmland(true));
        helper.setBlock(CROP, ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

        helper.setBlock(CRYSTAL, ModBlocks.END_ENERGY_CRYSTAL.get().defaultBlockState().setValue(EndEnergyCrystalBlock.CHARGE, 0));
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), helper.getLevel(),
                helper.absolutePos(CROP)), "결정 없이는 비료도 안 듣는다");

        helper.setBlock(CRYSTAL, ModBlocks.END_ENERGY_CRYSTAL.get().defaultBlockState()
                .setValue(EndEnergyCrystalBlock.CHARGE, EndEnergyCrystalBlock.MAX_CHARGE));
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.assertTrue(helper.getBlockState(CROP).getLightEmission() == 5, "다 자란 수정연근은 밝기 5");
        helper.succeed();
    }

    /** 드래곤베리: 기운이 찬 공허 경작지에서 다 자라고 밝기 3. 먹으면 재생. 공허·별빛 비료가 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void dragonBerryGrowsAndHeals(GameTestHelper helper) {
        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, voidFarmland(false));
        helper.setBlock(CROP, ModBlocks.DRAGON_BERRY_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.setBlock(SOIL, voidFarmland(true));
        helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.STARLIGHT_FERTILIZER.get()), helper.getLevel(),
                helper.absolutePos(CROP)), "별빛 비료");
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 2);
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        helper.assertTrue(helper.getBlockState(CROP).getLightEmission() == 3, "다 자란 드래곤베리 덤불은 밝기 3");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(20);
        ItemStack berry = new ItemStack(ModItems.DRAGON_BERRY.get());
        berry.finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION), "배불러도 먹고 재생이 붙는다");
        helper.succeed();
    }

    /** 열매·덤불 드롭과 제작: 별빛멜론 조각 3~7, 중력호박 → 씨앗 넷, 별빛멜론 조각 → 씨앗 하나, 조각 아홉 → 별빛멜론. */
    @GameTest(template = "empty_5x4x5")
    public static void endFarmlandCropDropsAndRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(CROP);
        List<ItemStack> melon = Block.getDrops(ModBlocks.STARLIGHT_MELON.get().defaultBlockState(), level, abs, null);
        int slices = melon.stream().filter(s -> s.is(ModItems.STARLIGHT_MELON_SLICE.get())).mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(slices >= 3 && slices <= 7, "별빛멜론 조각 3~7: " + melon);
        List<ItemStack> pumpkin = Block.getDrops(ModBlocks.GRAVITY_PUMPKIN.get().defaultBlockState(), level, abs, null);
        helper.assertTrue(pumpkin.size() == 1 && pumpkin.get(0).is(ModItems.GRAVITY_PUMPKIN.get()), "중력호박은 그대로: " + pumpkin);
        for (Block crop : List.of(ModBlocks.DRAGON_BERRY_CROP.get(), ModBlocks.CRYSTAL_LOTUS_ROOT_CROP.get())) {
            List<ItemStack> ripe = Block.getDrops(((FourStageCropBlock) crop).getStateForAge(FourStageCropBlock.MAX_AGE), level, abs, null);
            helper.assertTrue(ripe.stream().mapToInt(ItemStack::getCount).sum() >= 2, crop + " 다 자라면 둘 이상: " + ripe);
        }

        record Craft(int size, List<ItemStack> in, Item out, int count) {
        }
        ItemStack slice = new ItemStack(ModItems.STARLIGHT_MELON_SLICE.get());
        for (Craft c : List.of(new Craft(1, List.of(new ItemStack(ModItems.GRAVITY_PUMPKIN.get())), ModItems.GRAVITY_PUMPKIN_SEEDS.get(), 4),
                new Craft(1, List.of(slice), ModItems.STARLIGHT_MELON_SEEDS.get(), 1),
                new Craft(3, List.of(slice, slice, slice, slice, slice, slice, slice, slice, slice), ModItems.STARLIGHT_MELON.get(), 1))) {
            CraftingInput grid = CraftingInput.of(c.size(), c.size(), c.in());
            ItemStack out = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(out.is(c.out()) && out.getCount() == c.count(), c.out() + " x" + c.count() + ": " + out);
        }
        helper.succeed();
    }
}
