package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.DimensionStemBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.block.VolcanicSoilBlock;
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
import net.minecraft.world.item.BoneMealItem;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 네더 작물 3차 묶음: 불꽃옥수수(2칸), 지옥대추·잿빛 버섯, 줄기 작물 지옥호박·용암멜론. 모두 달궈진 화산 토양에서 자란다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherLateCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();

    private NetherLateCropGameTests() {
    }

    private static BlockState heated(int heat) {
        return ModBlocks.VOLCANIC_SOIL.get().defaultBlockState().setValue(VolcanicSoilBlock.HEAT, heat);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    private static void plant(GameTestHelper helper, Player player, Item seed) {
        BlockPos abs = helper.absolutePos(SOIL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(seed));
        helper.useBlock(SOIL, player, new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false));
    }

    /** 다섯 작물 모두 화산 토양에만 심긴다. 경작지·네더랙에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void lateNetherCropsPlantOnlyOnVolcanicSoil(GameTestHelper helper) {
        record Seed(Item item, Block crop) {
        }
        for (Seed seed : List.of(new Seed(ModItems.BLAZE_CORN_KERNELS.get(), ModBlocks.BLAZE_CORN_CROP.get()),
                new Seed(ModItems.INFERNAL_DATE.get(), ModBlocks.INFERNAL_DATE_CROP.get()),
                new Seed(ModItems.ASH_MUSHROOM.get(), ModBlocks.ASH_MUSHROOM_CROP.get()),
                new Seed(ModItems.INFERNAL_PUMPKIN_SEEDS.get(), ModBlocks.INFERNAL_PUMPKIN_STEM.get()),
                new Seed(ModItems.LAVA_MELON_SEEDS.get(), ModBlocks.LAVA_MELON_STEM.get()))) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            for (Block wrong : List.of(Blocks.FARMLAND, Blocks.NETHERRACK, ModBlocks.CRIMSON_FARMLAND.get())) {
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, wrong);
                plant(helper, player, seed.item());
                helper.assertBlockNotPresent(seed.crop(), CROP);
            }
            helper.setBlock(SOIL, ModBlocks.VOLCANIC_SOIL.get());
            plant(helper, player, seed.item());
            helper.assertBlockPresent(seed.crop(), CROP);
        }
        helper.succeed();
    }

    /** 불꽃옥수수: 식은 땅에서는 안 자라고, 달궈진 땅에서는 2칸으로 다 자란다. 다 자라면 불꽃옥수수와 알갱이. */
    @GameTest(template = "empty_5x4x5")
    public static void blazeCornGrowsTwoTall(GameTestHelper helper) {
        helper.setBlock(CROP.above(2), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, heated(0));
        helper.setBlock(CROP, ModBlocks.BLAZE_CORN_CROP.get());
        randomTicks(helper, CROP, 600);
        helper.assertBlockProperty(CROP, TallCropBlock.AGE, 0);

        helper.setBlock(SOIL, heated(VolcanicSoilBlock.MAX_HEAT));
        randomTicks(helper, CROP, 900);
        helper.assertBlockProperty(CROP, TallCropBlock.AGE, TallCropBlock.MAX_AGE);
        helper.assertBlockProperty(CROP.above(), TallCropBlock.HALF, DoubleBlockHalf.UPPER);
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(CROP), helper.getLevel(), helper.absolutePos(CROP), null);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(ModItems.BLAZE_CORN.get())), "불꽃옥수수: " + drops);
        helper.assertTrue(drops.stream().anyMatch(s -> s.is(ModItems.BLAZE_CORN_KERNELS.get())), "알갱이: " + drops);
        helper.succeed();
    }

    /** 지옥대추·잿빛 버섯: 달궈진 땅에서만 자라고, 다 자라면 둘 이상 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void datesAndAshMushroomsGrowOnHeat(GameTestHelper helper) {
        helper.setBlock(CROP.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        for (var pair : List.of(List.of(ModBlocks.INFERNAL_DATE_CROP.get(), ModItems.INFERNAL_DATE.get()),
                List.of(ModBlocks.ASH_MUSHROOM_CROP.get(), ModItems.ASH_MUSHROOM.get()))) {
            FourStageCropBlock crop = (FourStageCropBlock) pair.get(0);
            Item item = (Item) pair.get(1);
            helper.setBlock(SOIL, heated(0));
            helper.setBlock(CROP, crop);
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);
            helper.setBlock(SOIL, heated(VolcanicSoilBlock.MAX_HEAT));
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
            int count = Block.getDrops(helper.getBlockState(CROP), helper.getLevel(), helper.absolutePos(CROP), null).stream()
                    .filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(count >= 2, item + " 둘 이상: " + count);
        }
        helper.succeed();
    }

    /** 줄기 작물: 식은 땅에서는 안 자라고, 달궈진 땅에서는 다 자라 옆 네더랙 위에 열매를 맺고 붙은 줄기가 된다. */
    @GameTest(template = "empty_5x4x5")
    public static void netherStemsGrowFruitOnNetherGround(GameTestHelper helper) {
        for (var pair : List.of(List.of(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), ModBlocks.INFERNAL_PUMPKIN.get(), ModBlocks.ATTACHED_INFERNAL_PUMPKIN_STEM.get()),
                List.of(ModBlocks.LAVA_MELON_STEM.get(), ModBlocks.LAVA_MELON.get(), ModBlocks.ATTACHED_LAVA_MELON_STEM.get()))) {
            Block stem = pair.get(0);
            Block fruit = pair.get(1);
            Block attached = pair.get(2);
            for (Direction d : Direction.Plane.HORIZONTAL) {
                helper.setBlock(SOIL.relative(d), Blocks.NETHERRACK);
                helper.setBlock(CROP.relative(d), Blocks.AIR);
            }
            helper.setBlock(CROP.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
            helper.setBlock(SOIL, heated(0));
            helper.setBlock(CROP, stem);
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, StemBlock.AGE, 0);

            helper.setBlock(SOIL, heated(VolcanicSoilBlock.MAX_HEAT));
            for (int i = 0; i < 4000 && !helper.getBlockState(CROP).is(attached); i++) {
                randomTicks(helper, CROP, 1);
            }
            helper.assertBlockPresent(attached, CROP);
            Direction facing = helper.getBlockState(CROP).getValue(AttachedStemBlock.FACING);
            helper.assertBlockPresent(fruit, CROP.relative(facing));
            // 열매를 캐면 줄기는 다 자란 줄기로 돌아간다 (바닐라와 같다).
            helper.setBlock(CROP.relative(facing), Blocks.AIR);
            helper.assertBlockPresent(stem, CROP);
            helper.assertBlockProperty(CROP, StemBlock.AGE, StemBlock.MAX_AGE);
        }
        helper.succeed();
    }

    /** 줄기·불꽃옥수수에 뼛가루는 안 듣고 마그마 비료가 듣는다. 영혼 비료는 안 듣는다. */
    @GameTest(template = "empty_5x4x5")
    public static void magmaFertilizerGrowsStemsAndBlazeCorn(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos crop = helper.absolutePos(CROP);
        helper.setBlock(CROP.above(2), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        helper.setBlock(SOIL, heated(VolcanicSoilBlock.MAX_HEAT));
        for (Block block : List.of(ModBlocks.INFERNAL_PUMPKIN_STEM.get(), ModBlocks.LAVA_MELON_STEM.get(), ModBlocks.BLAZE_CORN_CROP.get())) {
            helper.setBlock(CROP.above(), Blocks.AIR);
            helper.setBlock(CROP, block);
            helper.assertFalse(BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, crop), block + ": 뼛가루는 안 듣는다");
            helper.assertFalse(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.SOUL_FERTILIZER.get()), level, crop),
                    block + ": 영혼 비료는 안 듣는다");
            helper.assertTrue(DimensionFertilizerItem.fertilize(new ItemStack(ModItems.MAGMA_FERTILIZER.get()), level, crop),
                    block + ": 마그마 비료는 듣는다");
            var age = block instanceof DimensionStemBlock ? StemBlock.AGE : TallCropBlock.AGE;
            helper.assertTrue(helper.getBlockState(CROP).getValue(age) >= 1, block + " 자랐다");
        }
        helper.succeed();
    }

    /** 지옥호박은 그대로, 용암멜론은 조각 3~7, 줄기는 씨앗. 야생 작물과 열매는 제 바이옴 바닥에 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void lateNetherDropsAndWildSoils(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(CROP);
        List<ItemStack> pumpkin = Block.getDrops(ModBlocks.INFERNAL_PUMPKIN.get().defaultBlockState(), level, abs, null);
        helper.assertTrue(pumpkin.size() == 1 && pumpkin.get(0).is(ModItems.INFERNAL_PUMPKIN.get()), "지옥호박: " + pumpkin);
        List<ItemStack> melon = Block.getDrops(ModBlocks.LAVA_MELON.get().defaultBlockState(), level, abs, null);
        int slices = melon.stream().filter(s -> s.is(ModItems.LAVA_MELON_SLICE.get())).mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(slices >= 3 && slices <= 7, "용암멜론 조각 3~7: " + melon);
        helper.assertTrue(ModBlocks.LAVA_MELON.get().defaultBlockState().getLightEmission() == 6, "용암멜론은 빛난다");

        record Wild(Block block, Block ground, Block wrong) {
        }
        for (Wild w : List.of(new Wild(ModBlocks.WILD_BLAZE_CORN.get(), Blocks.NETHERRACK, Blocks.BASALT),
                new Wild(ModBlocks.WILD_INFERNAL_DATE.get(), Blocks.NETHERRACK, Blocks.BASALT),
                new Wild(ModBlocks.WILD_ASH_MUSHROOM.get(), Blocks.BASALT, Blocks.NETHERRACK))) {
            helper.setBlock(SOIL, w.ground());
            helper.assertTrue(w.block().defaultBlockState().canSurvive(level, abs), w.block() + "은 " + w.ground() + " 위에 선다");
            helper.setBlock(SOIL, w.wrong());
            helper.assertFalse(w.block().defaultBlockState().canSurvive(level, abs), w.block() + "은 " + w.wrong() + " 위에 못 선다");
        }
        helper.succeed();
    }

    private static ItemStack craft(ServerLevel level, int width, int height, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(width, height, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    private static void assertRecipe(GameTestHelper helper, String id, Item result) {
        var holder = helper.getLevel().getRecipeManager().byKey(FarmersElation.id(id));
        helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
        ItemStack out = holder.get().value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(out.is(result), id + " 결과: " + out);
    }

    /** 씨앗(지옥호박 → 4, 조각 → 1, 불꽃옥수수 → 알갱이 2), 조각 9 → 용암멜론, 썰기·말리기·튀기기·짜기·굽기. */
    @GameTest(template = "empty_5x4x5")
    public static void lateNetherRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack seeds = craft(level, 1, 1, List.of(new ItemStack(ModItems.INFERNAL_PUMPKIN.get())));
        helper.assertTrue(seeds.is(ModItems.INFERNAL_PUMPKIN_SEEDS.get()) && seeds.getCount() == 4, "지옥호박씨 4: " + seeds);
        seeds = craft(level, 1, 1, List.of(new ItemStack(ModItems.LAVA_MELON_SLICE.get())));
        helper.assertTrue(seeds.is(ModItems.LAVA_MELON_SEEDS.get()) && seeds.getCount() == 1, "용암멜론씨 1: " + seeds);
        seeds = craft(level, 1, 1, List.of(new ItemStack(ModItems.BLAZE_CORN.get())));
        helper.assertTrue(seeds.is(ModItems.BLAZE_CORN_KERNELS.get()) && seeds.getCount() == 2, "불꽃옥수수 알갱이 2: " + seeds);
        ItemStack slice = new ItemStack(ModItems.LAVA_MELON_SLICE.get());
        ItemStack melon = craft(level, 3, 3, List.of(slice, slice, slice, slice, slice, slice, slice, slice, slice));
        helper.assertTrue(melon.is(ModItems.LAVA_MELON.get()), "조각 9 -> 용암멜론: " + melon);

        assertRecipe(helper, "cutting/infernal_pumpkin", ModItems.INFERNAL_PUMPKIN_SLICE.get());
        assertRecipe(helper, "drying/dried_infernal_date", ModItems.DRIED_INFERNAL_DATE.get());
        assertRecipe(helper, "frying/blaze_popcorn", ModItems.BLAZE_POPCORN.get());
        assertRecipe(helper, "pressing/lava_melon_juice", ModItems.LAVA_MELON_JUICE.get());
        assertRecipe(helper, "roasted_ash_mushroom", ModItems.ROASTED_ASH_MUSHROOM.get());

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack left = new ItemStack(ModItems.LAVA_MELON_JUICE.get()).finishUsingItem(level, player);
        helper.assertTrue(left.is(Items.GLASS_BOTTLE), "병이 남는다: " + left);
        var fire = player.getEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
        helper.assertTrue(fire != null && fire.getDuration() == 400, "용암멜론 주스는 화염 저항 20초: " + fire);
        helper.assertTrue(new ItemStack(ModItems.BLAZE_POPCORN.get()).getFoodProperties(player).eatDurationTicks() < 32,
                "불꽃옥수수 팝콘은 빨리 먹는다");
        helper.succeed();
    }
}
