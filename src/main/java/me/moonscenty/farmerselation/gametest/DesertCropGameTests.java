package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.SandCropBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 사막 작물 (대추야자, 용과, 무화과, 알로에): 경작지 대신 모래에 심고, 물 없이 자라며, 사막 모래 위에 야생으로 난다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DesertCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();

    /** 작물, 심는 것, 수확물, 야생 작물, 씨앗 제작 수(알로에는 잎을 그대로 심으니 0). */
    private record Crop(String name, Supplier<? extends SandCropBlock> block, Supplier<? extends Item> seed,
                        Supplier<? extends Item> product, Supplier<? extends Block> wild, int seedsPerCraft) {
    }

    private static final List<Crop> CROPS = List.of(
            new Crop("date", ModBlocks.DATE_CROP, ModItems.DATE_PIT, ModItems.DATE, ModBlocks.WILD_DATE, 1),
            new Crop("dragon_fruit", ModBlocks.DRAGON_FRUIT_CROP, ModItems.DRAGON_FRUIT_SEEDS, ModItems.DRAGON_FRUIT,
                    ModBlocks.WILD_DRAGON_FRUIT, 2),
            new Crop("fig", ModBlocks.FIG_CROP, ModItems.FIG_SEEDS, ModItems.FIG, ModBlocks.WILD_FIG, 2),
            new Crop("aloe", ModBlocks.ALOE_CROP, ModItems.ALOE, ModItems.ALOE, ModBlocks.WILD_ALOE, 0));

    private DesertCropGameTests() {
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 넷 다 모래·붉은 모래 윗면에만 심긴다. 경작지·흙에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void desertCropsPlantOnlyOnSand(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        for (Crop crop : CROPS) {
            for (Block wrong : List.of(Blocks.FARMLAND, Blocks.DIRT)) {
                Player player = helper.makeMockPlayer(GameType.SURVIVAL);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(crop.seed().get(), 2));
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, wrong);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockNotPresent(crop.block().get(), CROP);
            }
            for (Block sand : List.of(Blocks.SAND, Blocks.RED_SAND)) {
                Player player = helper.makeMockPlayer(GameType.SURVIVAL);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(crop.seed().get(), 2));
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, sand);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockPresent(crop.block().get(), CROP);
                helper.assertTrue(player.getMainHandItem().getCount() == 1, crop.seed().get() + " 하나가 쓰인다");
            }
        }
        helper.succeed();
    }

    /** 물 한 칸 없는 모래 위에서도 다 자란다 (옆에 발광석을 둬 밤에도 밝다). */
    @GameTest(template = "empty_5x4x5")
    public static void desertCropsGrowWithoutWater(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.SAND);
        helper.setBlock(CROP.east(), Blocks.GLOWSTONE);
        for (Crop crop : CROPS) {
            helper.setBlock(CROP, crop.block().get());
            randomTicks(helper, CROP, 1500);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        }
        helper.succeed();
    }

    /** 성장 속도는 모래를 젖은 경작지로 친다: 모래 한 칸이면 4, 모래밭 가운데면 10, 모래가 아니면 1. */
    @GameTest(template = "empty_5x4x5")
    public static void sandCountsAsMoistFarmland(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.setBlock(SOIL, Blocks.SAND);
        helper.assertTrue(ModBlocks.DATE_CROP.get().growthSpeed(level, crop) == 4.0F, "모래 한 칸: " + ModBlocks.DATE_CROP.get().growthSpeed(level, crop));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                helper.setBlock(SOIL.offset(dx, 0, dz), Blocks.RED_SAND);
            }
        }
        helper.assertTrue(ModBlocks.DATE_CROP.get().growthSpeed(level, crop) == 10.0F, "모래밭 가운데: " + ModBlocks.DATE_CROP.get().growthSpeed(level, crop));
        helper.setBlock(SOIL, Blocks.STONE);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                helper.setBlock(SOIL.offset(dx, 0, dz), Blocks.STONE);
            }
        }
        helper.assertTrue(ModBlocks.DATE_CROP.get().growthSpeed(level, crop) == 1.0F, "모래 없음: " + ModBlocks.DATE_CROP.get().growthSpeed(level, crop));
        helper.succeed();
    }

    /** 다 자라면 수확물과 심을 것, 덜 자라면 심은 것 하나만. */
    @GameTest(template = "empty_5x4x5")
    public static void desertCropsHarvest(GameTestHelper helper) {
        helper.setBlock(SOIL, Blocks.SAND);
        BlockPos abs = helper.absolutePos(CROP);
        for (Crop crop : CROPS) {
            FourStageCropBlock block = crop.block().get();
            List<ItemStack> ripe = Block.getDrops(block.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.product().get())), "다 자라면 수확물: " + ripe);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.seed().get())), "다 자라면 심을 것도: " + ripe);
            List<ItemStack> young = Block.getDrops(block.defaultBlockState(), helper.getLevel(), abs, null);
            helper.assertTrue(young.size() == 1 && young.get(0).is(crop.seed().get()), "덜 자라면 하나: " + young);
        }
        helper.succeed();
    }

    /** 야생 사막 작물은 모래·붉은 모래 위에만 서고, 흙·잔디 위에는 못 선다. 부수면 심을 것이 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildDesertCropsStandOnSand(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos above = helper.absolutePos(CROP);
        for (Crop crop : CROPS) {
            Block wild = crop.wild().get();
            for (Block sand : List.of(Blocks.SAND, Blocks.RED_SAND)) {
                helper.setBlock(SOIL, sand);
                helper.assertTrue(wild.defaultBlockState().canSurvive(level, above), wild + " on " + sand);
            }
            for (Block wrong : List.of(Blocks.DIRT, Blocks.GRASS_BLOCK)) {
                helper.setBlock(SOIL, wrong);
                helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 " + wrong + " 위에 못 선다");
            }
            List<ItemStack> drops = Block.getDrops(wild.defaultBlockState(), level, above, null);
            helper.assertTrue(drops.stream().anyMatch(s -> s.is(crop.seed().get())), "야생 " + crop.name() + " 수확: " + drops);
        }
        helper.succeed();
    }

    /** 야생 작물은 사막에 나고, 알로에만 악지(배드랜드)에도 난다. 평원에는 안 난다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildDesertCropsSpawnInDeserts(GameTestHelper helper) {
        Registry<Biome> biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        for (Crop crop : CROPS) {
            TagKey<Biome> tag = TagKey.create(Registries.BIOME, FarmersElation.id("spawns_wild_" + crop.name()));
            helper.assertTrue(biomes.getHolderOrThrow(Biomes.DESERT).is(tag), crop.name() + "은 사막에 난다");
            helper.assertFalse(biomes.getHolderOrThrow(Biomes.PLAINS).is(tag), crop.name() + "은 평원에 안 난다");
            helper.assertTrue(biomes.getHolderOrThrow(Biomes.BADLANDS).is(tag) == crop.name().equals("aloe"),
                    crop.name() + " 악지 여부");
        }
        helper.succeed();
    }

    /** 씨앗 제작(대추야자 하나로 씨 하나, 용과·무화과 하나로 둘), 알로에는 먹으면 화염 저항. */
    @GameTest(template = "empty_5x4x5")
    public static void desertCropSeedsAndAloe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (Crop crop : CROPS) {
            if (crop.seedsPerCraft() == 0) {
                continue;
            }
            CraftingInput grid = CraftingInput.of(1, 1, List.of(new ItemStack(crop.product().get())));
            ItemStack seeds = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
            helper.assertTrue(seeds.is(crop.seed().get()) && seeds.getCount() == crop.seedsPerCraft(),
                    crop.name() + " 씨앗 " + crop.seedsPerCraft() + ": " + seeds);
        }
        FoodProperties aloe = new ItemStack(ModItems.ALOE.get()).get(DataComponents.FOOD);
        helper.assertTrue(aloe != null && aloe.canAlwaysEat()
                        && aloe.effects().stream().anyMatch(e -> e.effect().is(MobEffects.FIRE_RESISTANCE)),
                "알로에는 배불러도 먹고 화염 저항: " + aloe);
        helper.succeed();
    }
}
