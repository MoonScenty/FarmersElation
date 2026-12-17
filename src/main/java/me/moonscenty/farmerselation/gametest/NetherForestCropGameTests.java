package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.function.Supplier;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.NyliumFarmlandBlock;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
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

/** 네더 숲 작물: 진홍사과·핏빛 양파는 진홍빛 경작지, 뒤틀린 오이·양배추·청염고추는 뒤틀린 경작지에서 포자가 남았을 때만 자란다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherForestCropGameTests {
    private static final BlockPos SOIL = new BlockPos(2, 1, 2);
    private static final BlockPos CROP = SOIL.above();

    /** 작물, 심는 아이템, 수확물, 제 땅, 남의 땅. */
    private record Crop(Supplier<? extends FourStageCropBlock> block, Supplier<? extends Item> seed,
                        Supplier<? extends Item> product, Supplier<? extends Block> soil, Supplier<? extends Block> otherSoil) {
    }

    private static final List<Crop> CROPS = List.of(
            new Crop(ModBlocks.CRIMSON_APPLE_CROP, ModItems.CRIMSON_APPLE_SEEDS, ModItems.CRIMSON_APPLE, ModBlocks.CRIMSON_FARMLAND, ModBlocks.WARPED_FARMLAND),
            new Crop(ModBlocks.BLOOD_ONION_CROP, ModItems.BLOOD_ONION, ModItems.BLOOD_ONION, ModBlocks.CRIMSON_FARMLAND, ModBlocks.WARPED_FARMLAND),
            new Crop(ModBlocks.WARPED_CUCUMBER_CROP, ModItems.WARPED_CUCUMBER_SEEDS, ModItems.WARPED_CUCUMBER, ModBlocks.WARPED_FARMLAND, ModBlocks.CRIMSON_FARMLAND),
            new Crop(ModBlocks.WARPED_CABBAGE_CROP, ModItems.WARPED_CABBAGE_SEEDS, ModItems.WARPED_CABBAGE, ModBlocks.WARPED_FARMLAND, ModBlocks.CRIMSON_FARMLAND),
            new Crop(ModBlocks.BLUE_FLAME_PEPPER_CROP, ModItems.BLUE_FLAME_PEPPER_SEEDS, ModItems.BLUE_FLAME_PEPPER, ModBlocks.WARPED_FARMLAND, ModBlocks.CRIMSON_FARMLAND));

    private NetherForestCropGameTests() {
    }

    private static BlockState farmland(Supplier<? extends Block> soil, int spores) {
        return soil.get().defaultBlockState().setValue(NyliumFarmlandBlock.SPORES, spores);
    }

    private static void randomTicks(GameTestHelper helper, BlockPos relative, int times) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(relative);
        for (int i = 0; i < times; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
    }

    /** 제 숲의 경작지에만 심긴다. 다른 숲 경작지·화산 토양에는 안 심긴다. */
    @GameTest(template = "empty_5x4x5")
    public static void forestCropsPlantOnlyOnTheirFarmland(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(SOIL);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
        for (Crop crop : CROPS) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(crop.seed().get(), 2));
            for (Block wrong : List.of(crop.otherSoil().get(), ModBlocks.VOLCANIC_SOIL.get(), Blocks.FARMLAND)) {
                helper.setBlock(CROP, Blocks.AIR);
                helper.setBlock(SOIL, wrong);
                helper.useBlock(SOIL, player, top);
                helper.assertBlockNotPresent(crop.block().get(), CROP);
            }
            helper.setBlock(SOIL, crop.soil().get());
            helper.useBlock(SOIL, player, top);
            helper.assertBlockPresent(crop.block().get(), CROP);
            helper.assertTrue(player.getMainHandItem().getCount() == 1, crop.seed().get() + " 하나가 쓰인다");
        }
        helper.succeed();
    }

    /** 네더 온실 유리 아래에서, 포자가 빠진 땅에서는 안 자라고 포자가 찬 땅에서는 다 자란다. */
    @GameTest(template = "empty_5x4x5")
    public static void forestCropsGrowOnlyWithSpores(GameTestHelper helper) {
        helper.setBlock(CROP.above(), ModBlocks.NETHER_GREENHOUSE_GLASS.get());
        for (Crop crop : CROPS) {
            helper.setBlock(SOIL, farmland(crop.soil(), 0));
            helper.setBlock(CROP, crop.block().get());
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, 0);

            helper.setBlock(SOIL, farmland(crop.soil(), NyliumFarmlandBlock.MAX_SPORES));
            randomTicks(helper, CROP, 600);
            helper.assertBlockProperty(CROP, FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE);
        }
        helper.succeed();
    }

    /** 다 자라면 수확물(씨앗 작물은 씨앗도), 덜 자라면 심은 것 하나만. */
    @GameTest(template = "empty_5x4x5")
    public static void forestCropsHarvest(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(CROP);
        for (Crop crop : CROPS) {
            helper.setBlock(SOIL, farmland(crop.soil(), NyliumFarmlandBlock.MAX_SPORES));
            FourStageCropBlock block = crop.block().get();
            List<ItemStack> ripe = Block.getDrops(block.getStateForAge(FourStageCropBlock.MAX_AGE), helper.getLevel(), abs, null);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.product().get())), "다 자라면 수확물: " + ripe);
            helper.assertTrue(ripe.stream().anyMatch(s -> s.is(crop.seed().get())), "다 자라면 심을 것도: " + ripe);
            List<ItemStack> young = Block.getDrops(block.defaultBlockState(), helper.getLevel(), abs, null);
            helper.assertTrue(young.size() == 1 && young.get(0).is(crop.seed().get()), "덜 자라면 하나: " + young);
        }
        helper.succeed();
    }

    /** 야생 진홍사과·핏빛 양파는 진홍빛 나일리움, 뒤틀린 쪽은 뒤틀린 나일리움 위에만 선다. */
    @GameTest(template = "empty_5x4x5")
    public static void wildForestCropsGrowOnTheirNylium(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos above = helper.absolutePos(CROP);
        for (Block wild : List.of(ModBlocks.WILD_CRIMSON_APPLE.get(), ModBlocks.WILD_BLOOD_ONION.get(),
                ModBlocks.WILD_WARPED_CUCUMBER.get(), ModBlocks.WILD_WARPED_CABBAGE.get(), ModBlocks.WILD_BLUE_FLAME_PEPPER.get())) {
            boolean crimson = wild == ModBlocks.WILD_CRIMSON_APPLE.get() || wild == ModBlocks.WILD_BLOOD_ONION.get();
            helper.setBlock(SOIL, crimson ? Blocks.CRIMSON_NYLIUM : Blocks.WARPED_NYLIUM);
            helper.assertTrue(wild.defaultBlockState().canSurvive(level, above), wild + "은 제 나일리움 위에 선다");
            helper.setBlock(SOIL, crimson ? Blocks.WARPED_NYLIUM : Blocks.CRIMSON_NYLIUM);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 다른 나일리움 위에 못 선다");
            helper.setBlock(SOIL, Blocks.NETHERRACK);
            helper.assertFalse(wild.defaultBlockState().canSurvive(level, above), wild + "은 네더랙 위에 못 선다");
        }
        helper.succeed();
    }

    private static ItemStack craft(ServerLevel level, List<ItemStack> items) {
        CraftingInput grid = CraftingInput.of(2, 2, items);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    /** 씨앗 제작 개수, 청염고추 → 청염고춧가루 2, 뒤틀린 채소 샐러드. */
    @GameTest(template = "empty_5x4x5")
    public static void forestCropRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        record Seeds(Item product, Item seed, int count) {
        }
        for (Seeds s : List.of(new Seeds(ModItems.CRIMSON_APPLE.get(), ModItems.CRIMSON_APPLE_SEEDS.get(), 1),
                new Seeds(ModItems.WARPED_CUCUMBER.get(), ModItems.WARPED_CUCUMBER_SEEDS.get(), 2),
                new Seeds(ModItems.WARPED_CABBAGE.get(), ModItems.WARPED_CABBAGE_SEEDS.get(), 1),
                new Seeds(ModItems.BLUE_FLAME_PEPPER.get(), ModItems.BLUE_FLAME_PEPPER_SEEDS.get(), 2))) {
            CraftingInput grid = CraftingInput.of(1, 1, List.of(new ItemStack(s.product())));
            ItemStack out = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess()))
                    .orElse(ItemStack.EMPTY);
            helper.assertTrue(out.is(s.seed()) && out.getCount() == s.count(), s.product() + " -> 씨앗 " + s.count() + ": " + out);
        }

        boolean grinds = level.getRecipeManager().getAllRecipesFor(ModRecipes.GRINDING.get()).stream()
                .map(holder -> holder.value())
                .anyMatch(r -> r.ingredient().test(new ItemStack(ModItems.BLUE_FLAME_PEPPER.get()))
                        && r.result().is(ModItems.BLUE_FLAME_CHILI_POWDER.get()) && r.result().getCount() == 2);
        helper.assertTrue(grinds, "절구: 청염고추 -> 청염고춧가루 2");

        ItemStack salad = craft(level, List.of(new ItemStack(ModItems.WARPED_CABBAGE.get()), new ItemStack(ModItems.WARPED_CUCUMBER.get()),
                new ItemStack(ModItems.CRIMSON_APPLE.get()), new ItemStack(Items.BOWL)));
        helper.assertTrue(salad.is(ModItems.WARPED_SALAD.get()), "뒤틀린 채소 샐러드: " + salad);
        helper.succeed();
    }
}
