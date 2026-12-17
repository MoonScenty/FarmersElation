package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EndSoilBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 엔드 작물 1·2차 묶음 (설계 문서 7.3): 코러스 토마토·달빛당근·별빛밀·공허쌀·엔더고추,
 * 달빛베리·공허베리·별빛딸기·공허버섯·은하버섯·별꽃허브.
 * 공허감자처럼 에너지가 남은 엔드 토양에서만 자라고, 엔드 밖에서는 엔드 온실 유리 아래에서만 자란다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();
    private static final BlockPos ROOF = CROP.above();

    /** 작물, 심는 것, 수확물, 다 자랐을 때 밝기. */
    private record Crop(Supplier<? extends FourStageCropBlock> block, Supplier<? extends Item> seed,
                        Supplier<? extends Item> product, int light) {
    }

    private static final List<Crop> CROPS = List.of(
            new Crop(ModBlocks.CHORUS_TOMATO_CROP, ModItems.CHORUS_TOMATO_SEEDS, ModItems.CHORUS_TOMATO, 0),
            new Crop(ModBlocks.MOONLIGHT_CARROT_CROP, ModItems.MOONLIGHT_CARROT, ModItems.MOONLIGHT_CARROT, 5),
            new Crop(ModBlocks.STARLIGHT_WHEAT_CROP, ModItems.STARLIGHT_WHEAT_SEEDS, ModItems.STARLIGHT_WHEAT, 6),
            new Crop(ModBlocks.VOID_RICE_CROP, ModItems.VOID_RICE, ModItems.VOID_RICE, 0),
            new Crop(ModBlocks.ENDER_PEPPER_CROP, ModItems.ENDER_PEPPER_SEEDS, ModItems.ENDER_PEPPER, 0),
            // 2차 묶음
            new Crop(ModBlocks.MOONLIGHT_BERRY_CROP, ModItems.MOONLIGHT_BERRY, ModItems.MOONLIGHT_BERRY, 7),
            new Crop(ModBlocks.VOID_BERRY_CROP, ModItems.VOID_BERRY, ModItems.VOID_BERRY, 0),
            new Crop(ModBlocks.STARLIGHT_STRAWBERRY_CROP, ModItems.STARLIGHT_STRAWBERRY_SEEDS, ModItems.STARLIGHT_STRAWBERRY, 5),
            new Crop(ModBlocks.VOID_MUSHROOM_CROP, ModItems.VOID_MUSHROOM, ModItems.VOID_MUSHROOM, 0),
            new Crop(ModBlocks.GALAXY_MUSHROOM_CROP, ModItems.GALAXY_MUSHROOM, ModItems.GALAXY_MUSHROOM, 6),
            new Crop(ModBlocks.STARFLOWER_HERB_CROP, ModItems.STARFLOWER_HERB, ModItems.STARFLOWER_HERB, 4));

    private EndCropGameTests() {
    }

    private static BlockState endSoil(int energy) {
        return ModBlocks.END_SOIL.get().defaultBlockState().setValue(EndSoilBlock.ENERGY, energy);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 엔드 토양·비옥한 엔드 토양에만 심긴다. 엔드 돌·경작지·화산 토양에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void endCropsPlantOnlyOnEndSoil(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        for (Crop crop : CROPS) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(crop.seed().get(), 3));
            for (Block wrong : List.of(Blocks.END_STONE, Blocks.FARMLAND, ModBlocks.VOLCANIC_SOIL.get())) {
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, wrong);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockNotPresent(crop.block().get(), CROP);
            }
            for (Block soil : List.of(ModBlocks.END_SOIL.get(), ModBlocks.RICH_END_SOIL.get())) {
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, soil);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockPresent(crop.block().get(), CROP);
            }
            helper.assertTrue(player.getMainHandItem().getCount() == 1, crop.seed().get() + " 둘이 쓰인다");
        }
        helper.succeed();
    }

    /** 엔드 온실 유리 아래에서, 에너지가 빠진 흙에서는 안 자라고 찬 흙에서는 다 자란다. 달빛당근·별빛밀은 자랄수록 밝아진다. */
    @GameTest(template = "empty_5x4x5")
    public static void endCropsGrowOnlyWithEnergy(GameTestHelper helper) {
        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        for (Crop crop : CROPS) {
            helper.setBlock(SOIL, endSoil(0));
            helper.setBlock(CROP, crop.block().get());
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

            helper.setBlock(SOIL, endSoil(EndSoilBlock.MAX_ENERGY));
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
            int light = helper.getBlockState(CROP).getLightEmission();
            helper.assertTrue(light == crop.light(), crop.block().get() + " 다 자란 밝기 " + crop.light() + ": " + light);
        }
        // 엔드 밖에서 온실 유리가 없으면 자라지 않는다.
        helper.setBlock(ROOF, Blocks.AIR);
        helper.setBlock(SOIL, endSoil(EndSoilBlock.MAX_ENERGY));
        helper.setBlock(CROP, ModBlocks.ENDER_PEPPER_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
        helper.succeed();
    }

    /** 다 자라면 수확물이 나오고(씨앗을 따로 받는 작물은 씨앗도), 덜 자라면 심은 것 하나만. */
    @GameTest(template = "empty_5x4x5")
    public static void endCropsHarvest(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(CROP);
        helper.setBlock(SOIL, endSoil(EndSoilBlock.MAX_ENERGY));
        for (Crop crop : CROPS) {
            FourStageCropBlock block = crop.block().get();
            List<ItemStack> ripe = Block.getDrops(block.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.product().get())), block + " 수확물: " + ripe);
            List<ItemStack> young = Block.getDrops(block.defaultBlockState(), helper.getLevel(), abs, null);
            helper.assertTrue(young.size() == 1 && young.get(0).is(crop.seed().get()), block + " 덜 자라면 하나: " + young);
        }
        helper.succeed();
    }

    /** 공허 비료·별빛 비료가 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void endFertilizersWorkOnEndCrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(CROP);
        helper.setBlock(ROOF, ModBlocks.END_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, endSoil(EndSoilBlock.MAX_ENERGY));
        for (Crop crop : CROPS) {
            helper.setBlock(CROP, crop.block().get());
            helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.VOID_FERTILIZER.get()), level, pos),
                    crop.block().get() + " 공허 비료");
            helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.STARLIGHT_FERTILIZER.get()), level, pos),
                    crop.block().get() + " 별빛 비료");
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        }
        helper.succeed();
    }

    /** 야생 엔드 작물은 엔드 돌 위에만 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildEndCropsGrowOnEndStone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos above = helper.absolutePos(CROP);
        for (Block wild : List.of(ModBlocks.WILD_CHORUS_TOMATO.get(), ModBlocks.WILD_MOONLIGHT_CARROT.get(),
                ModBlocks.WILD_STARLIGHT_WHEAT.get(), ModBlocks.WILD_VOID_RICE.get(), ModBlocks.WILD_ENDER_PEPPER.get(),
                ModBlocks.WILD_MOONLIGHT_BERRY.get(), ModBlocks.WILD_VOID_BERRY.get(), ModBlocks.WILD_STARLIGHT_STRAWBERRY.get(),
                ModBlocks.WILD_VOID_MUSHROOM.get(), ModBlocks.WILD_GALAXY_MUSHROOM.get(), ModBlocks.WILD_STARFLOWER_HERB.get())) {
            helper.setBlock(SOIL, Blocks.END_STONE);
            helper.assertTrue(wild.defaultBlockState().canSurvive(level, above), wild + "은 엔드 돌 위에 선다");
            helper.setBlock(SOIL, Blocks.GRASS_BLOCK);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 잔디 위에 못 선다");
        }
        helper.succeed();
    }

    /** 수확물 하나 → 씨앗: 코러스 토마토·엔더고추 둘, 별빛밀·별빛딸기 하나. */
    @GameTest(template = "empty_5x4x5")
    public static void endCropSeedRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        record Seed(Item product, Item seed, int count) {
        }
        for (Seed s : List.of(new Seed(ModItems.CHORUS_TOMATO.get(), ModItems.CHORUS_TOMATO_SEEDS.get(), 2),
                new Seed(ModItems.ENDER_PEPPER.get(), ModItems.ENDER_PEPPER_SEEDS.get(), 2),
                new Seed(ModItems.STARLIGHT_WHEAT.get(), ModItems.STARLIGHT_WHEAT_SEEDS.get(), 1),
                new Seed(ModItems.STARLIGHT_STRAWBERRY.get(), ModItems.STARLIGHT_STRAWBERRY_SEEDS.get(), 1))) {
            CraftingInput grid = CraftingInput.of(1, 1, List.of(new ItemStack(s.product())));
            ItemStack out = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(out.is(s.seed()) && out.getCount() == s.count(), s.product() + " → " + out);
        }
        helper.assertTrue(new ItemStack(ModItems.MOONLIGHT_CARROT.get()).has(net.minecraft.core.component.DataComponents.FOOD),
                "달빛당근은 날로 먹는다");
        helper.succeed();
    }
}
