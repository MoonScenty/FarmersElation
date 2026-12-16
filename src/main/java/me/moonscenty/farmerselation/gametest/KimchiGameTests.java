package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FermentationJarBlock;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 김치 묶음: 배추·무·대파·생강 작물, 양념 버무리기, 발효 항아리, 김치 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class KimchiGameTests {
    private static final BlockPos JAR = new BlockPos(2, 1, 2);

    private KimchiGameTests() {
    }

    /** 네 작물은 다 자라면 수확물이 나오고, 생강 말고는 수확물을 씨앗으로 바꾼다. 야생 작물은 저마다의 바이옴에 난다. */
    @GameTest(template = "empty_5x4x5")
    public static void kimchiCropsGrowAndGiveSeeds(GameTestHelper helper) {
        Map<FourStageCropBlock, Item> crops = Map.of(
                ModBlocks.NAPA_CABBAGE_CROP.get(), ModItems.NAPA_CABBAGE.get(),
                ModBlocks.RADISH_CROP.get(), ModItems.RADISH.get(),
                ModBlocks.GREEN_ONION_CROP.get(), ModItems.GREEN_ONION.get(),
                ModBlocks.GINGER_CROP.get(), ModItems.GINGER.get());
        int i = 0;
        for (var entry : crops.entrySet()) {
            BlockPos plant = new BlockPos(i++, 1, 0);
            helper.setBlock(plant.below(), Blocks.FARMLAND);
            helper.setBlock(plant, entry.getKey().defaultBlockState().setValue(FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE));
            helper.getLevel().destroyBlock(helper.absolutePos(plant), true);
            helper.assertItemEntityPresent(entry.getValue(), plant, 1.0);
        }
        helper.assertTrue(new ItemStack(ModItems.GINGER.get()).getItem() instanceof net.minecraft.world.item.ItemNameBlockItem,
                "생강은 그대로 심는다");

        ServerLevel level = helper.getLevel();
        Map<Item, ItemStack> seeds = Map.of(
                ModItems.NAPA_CABBAGE.get(), new ItemStack(ModItems.NAPA_CABBAGE_SEEDS.get(), 1),
                ModItems.RADISH.get(), new ItemStack(ModItems.RADISH_SEEDS.get(), 1),
                ModItems.GREEN_ONION.get(), new ItemStack(ModItems.GREEN_ONION_SEEDS.get(), 2));
        seeds.forEach((product, expected) -> {
            CraftingInput grid = CraftingInput.of(1, 1, List.of(new ItemStack(product)));
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
            helper.assertTrue(ItemStack.isSameItem(result, expected) && result.getCount() == expected.getCount(),
                    product + " -> " + expected + " 이어야 하는데 " + result);
        });

        Map<ResourceKey<Biome>, String> wild = Map.of(
                Biomes.TAIGA, "patch_wild_napa_cabbage",
                Biomes.PLAINS, "patch_wild_radish",
                Biomes.FOREST, "patch_wild_green_onion",
                Biomes.JUNGLE, "patch_wild_ginger");
        wild.forEach((biome, feature) -> helper.assertTrue(hasFeature(helper, biome, feature),
                biome.location() + " 바이옴에 " + feature + "가 없다"));
        helper.succeed();
    }

    /** 양념 버무리기: 배추+고춧가루+마늘+대파, 무+고춧가루+마늘+생강. 소금은 들어가지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void seasoningRecipesNeedNoSalt(GameTestHelper helper) {
        assertCrafts(helper, List.of(ModItems.NAPA_CABBAGE.get(), ModItems.CHILI_POWDER.get(), ModItems.GARLIC.get(),
                ModItems.GREEN_ONION.get()), ModItems.SEASONED_NAPA_CABBAGE.get());
        assertCrafts(helper, List.of(ModItems.RADISH.get(), ModItems.CHILI_POWDER.get(), ModItems.GARLIC.get(),
                ModItems.GINGER.get()), ModItems.SEASONED_RADISH.get());
        assertCrafts(helper, List.of(Items.BRICK, Items.AIR, Items.BRICK, Items.BRICK, Items.AIR, Items.BRICK,
                Items.BRICK, Items.BRICK, Items.BRICK), ModItems.FERMENTATION_JAR.get());
        helper.succeed();
    }

    /**
     * 발효 항아리: 버무린 배추를 넣으면 뚜껑이 덮이고, 반나절이 지나면 넣은 수만큼 김치가 되어 뚜껑이 열린다.
     * 다 익은 것이 남은 동안은 새로 넣지 못하고, 빈손 우클릭으로 꺼내면 다시 빈 항아리.
     */
    @GameTest(template = "empty_5x4x5")
    public static void jarFermentsSeasonedCabbageIntoKimchi(GameTestHelper helper) {
        helper.setBlock(JAR, ModBlocks.FERMENTATION_JAR.get());
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.EMPTY);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SEASONED_NAPA_CABBAGE.get(), 3));
        helper.useBlock(JAR, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "셋 다 들어가야 한다: " + player.getMainHandItem());
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.FERMENTING);

        FermentationJarBlockEntity jar = jar(helper);
        ferment(helper, jar, 12000);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.KIMCHI);
        helper.assertTrue(jar.getOutput().is(ModItems.KIMCHI.get()) && jar.getOutput().getCount() == 3,
                "김치 셋: " + jar.getOutput());

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SEASONED_NAPA_CABBAGE.get(), 1));
        helper.useBlock(JAR, player);
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "다 익은 김치가 있으면 넣지 못한다");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.useBlock(JAR, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.KIMCHI.get()) == 3, "김치 셋을 꺼낸다");
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.EMPTY);
        helper.succeed();
    }

    /** 익는 중에 빈손으로 열면 재료를 돌려받는다. 다른 재료는 섞이지 않고, 김치가 될 수 없는 것은 넣지 못한다. */
    @GameTest(template = "empty_5x4x5")
    public static void jarReturnsIngredientsAndRejectsOthers(GameTestHelper helper) {
        helper.setBlock(JAR, ModBlocks.FERMENTATION_JAR.get());
        FermentationJarBlockEntity jar = jar(helper);
        helper.assertTrue(jar.insert(new ItemStack(Items.CARROT)).getCount() == 1, "당근은 익지 않는다");
        helper.assertTrue(jar.insert(new ItemStack(ModItems.SEASONED_RADISH.get(), 20)).getCount() == 20 - FermentationJarBlockEntity.CAPACITY,
                "16개까지만 든다");
        helper.assertTrue(jar.insert(new ItemStack(ModItems.SEASONED_NAPA_CABBAGE.get())).getCount() == 1, "다른 재료는 섞이지 않는다");
        ferment(helper, jar, 100);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(JAR, player);
        helper.assertTrue(player.getInventory().countItem(ModItems.SEASONED_RADISH.get()) == FermentationJarBlockEntity.CAPACITY,
                "덜 익은 무를 돌려받는다");
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.EMPTY);
        helper.succeed();
    }

    /** 호퍼: 위에서 버무린 무를 넣고, 다 익은 깍두기만 아래로 꺼낸다 (덜 익은 재료는 아래로 빠지지 않는다). */
    @GameTest(template = "empty_5x4x5")
    public static void jarWorksWithHoppers(GameTestHelper helper) {
        helper.setBlock(JAR, ModBlocks.FERMENTATION_JAR.get());
        FermentationJarBlockEntity jar = jar(helper);
        IItemHandler top = jar.automation(Direction.UP);
        IItemHandler bottom = jar.automation(Direction.DOWN);
        helper.assertTrue(top.insertItem(FermentationJarBlockEntity.INPUT, new ItemStack(ModItems.SEASONED_RADISH.get(), 2), false).isEmpty(),
                "위에서 넣는다");
        helper.assertTrue(bottom.extractItem(FermentationJarBlockEntity.INPUT, 64, false).isEmpty(), "덜 익은 것은 빠지지 않는다");
        ferment(helper, jar, 9600);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.KKAKDUGI);
        ItemStack out = bottom.extractItem(FermentationJarBlockEntity.OUTPUT, 64, false);
        helper.assertTrue(out.is(ModItems.KKAKDUGI.get()) && out.getCount() == 2, "깍두기 둘: " + out);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.EMPTY);
        helper.succeed();
    }

    /** 김치찌개(편안함)·김치볶음밥은 조리 냄비 요리라 그릇이 남고, 배숙에는 생강이 들어간다. */
    @GameTest(template = "empty_5x4x5")
    public static void kimchiDishesHaveRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (var entry : Map.of("cooking/kimchi_jjigae", ModItems.KIMCHI_JJIGAE.get(),
                "cooking/kimchi_fried_rice", ModItems.KIMCHI_FRIED_RICE.get(),
                "jar_fermenting/kimchi", ModItems.KIMCHI.get(),
                "jar_fermenting/kkakdugi", ModItems.KKAKDUGI.get()).entrySet()) {
            var holder = recipes.byKey(FarmersElation.id(entry.getKey()));
            helper.assertTrue(holder.isPresent(), "레시피가 없다: " + entry.getKey());
            helper.assertTrue(holder.get().value().getResultItem(helper.getLevel().registryAccess()).is(entry.getValue()),
                    entry.getKey() + " 결과");
        }
        for (Item bowl : List.of(ModItems.KIMCHI_JJIGAE.get(), ModItems.KIMCHI_FRIED_RICE.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        var food = new ItemStack(ModItems.KIMCHI_JJIGAE.get()).getFoodProperties(null);
        helper.assertTrue(food != null && food.effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)),
                "김치찌개는 편안함 효과");
        var pear = recipes.byKey(FarmersElation.id("cooking/steamed_pear")).orElseThrow().value();
        helper.assertTrue(pear.getIngredients().stream().anyMatch(ing -> ing.test(new ItemStack(ModItems.GINGER.get()))),
                "배숙에 생강이 들어간다");
        helper.succeed();
    }

    /**
     * 오이와 피클: 다 자란 오이를 부수면 오이, 오이 하나는 오이씨 둘, 야생 오이는 늪에 난다.
     * 오이 둘·설탕·마늘로 피클용 썬 오이 둘, 항아리에서 익히면 피클이 보인다.
     */
    @GameTest(template = "empty_5x4x5")
    public static void cucumbersBecomePicklesInTheJar(GameTestHelper helper) {
        BlockPos plant = new BlockPos(0, 1, 0);
        helper.setBlock(plant.below(), Blocks.FARMLAND);
        helper.setBlock(plant, ModBlocks.CUCUMBER_CROP.get().defaultBlockState()
                .setValue(FourStageCropBlock.AGE, FourStageCropBlock.MAX_AGE));
        helper.getLevel().destroyBlock(helper.absolutePos(plant), true);
        helper.assertItemEntityPresent(ModItems.CUCUMBER.get(), plant, 1.0);
        helper.assertTrue(hasFeature(helper, Biomes.SWAMP, "patch_wild_cucumber"), "늪에 야생 오이가 없다");

        ServerLevel level = helper.getLevel();
        CraftingInput one = CraftingInput.of(1, 1, List.of(new ItemStack(ModItems.CUCUMBER.get())));
        ItemStack seeds = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, one, level)
                .map(r -> r.value().assemble(one, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(seeds.is(ModItems.CUCUMBER_SEEDS.get()) && seeds.getCount() == 2, "오이 → 오이씨 둘: " + seeds);
        CraftingInput grid = CraftingInput.of(2, 2, List.of(new ItemStack(ModItems.CUCUMBER.get()),
                new ItemStack(ModItems.CUCUMBER.get()), new ItemStack(Items.SUGAR), new ItemStack(ModItems.GARLIC.get())));
        ItemStack sliced = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(sliced.is(ModItems.PICKLING_CUCUMBERS.get()) && sliced.getCount() == 2, "피클용 썬 오이 둘: " + sliced);

        helper.setBlock(JAR, ModBlocks.FERMENTATION_JAR.get());
        FermentationJarBlockEntity jar = jar(helper);
        jar.insert(sliced);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.FERMENTING);
        ferment(helper, jar, 9600);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.PICKLE);
        helper.assertTrue(jar.getOutput().is(ModItems.PICKLE.get()) && jar.getOutput().getCount() == 2, "피클 둘: " + jar.getOutput());
        helper.succeed();
    }

    private static FermentationJarBlockEntity jar(GameTestHelper helper) {
        return (FermentationJarBlockEntity) helper.getBlockEntity(JAR);
    }

    /** 틱을 기다리지 않고 항아리를 ticks번 돌린다. */
    private static void ferment(GameTestHelper helper, FermentationJarBlockEntity jar, int ticks) {
        BlockPos pos = helper.absolutePos(JAR);
        for (int i = 0; i < ticks; i++) {
            FermentationJarBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), jar);
        }
    }

    private static void assertCrafts(GameTestHelper helper, List<Item> items, Item expected) {
        ServerLevel level = helper.getLevel();
        int width = items.size() == 9 ? 3 : 2;
        List<ItemStack> stacks = items.stream().map(ItemStack::new).toList();
        CraftingInput grid = CraftingInput.of(width, items.size() / width, stacks);
        ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(expected), expected + " 이어야 하는데 " + result);
    }

    private static boolean hasFeature(GameTestHelper helper, ResourceKey<Biome> biome, String feature) {
        ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE, FarmersElation.id(feature));
        Biome value = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(biome);
        return value.getGenerationSettings().features().stream()
                .flatMap(step -> step.stream())
                .anyMatch((Holder<PlacedFeature> holder) -> holder.is(key));
    }
}
