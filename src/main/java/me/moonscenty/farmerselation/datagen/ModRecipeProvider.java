package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.recipe.BakingRecipe;
import me.moonscenty.farmerselation.recipe.BottlingRecipe;
import me.moonscenty.farmerselation.recipe.CheeseMakingRecipe;
import me.moonscenty.farmerselation.recipe.ChillingRecipe;
import me.moonscenty.farmerselation.recipe.ChurningRecipe;
import me.moonscenty.farmerselation.recipe.CompostingRecipe;
import me.moonscenty.farmerselation.recipe.CulturingRecipe;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.recipe.FryingRecipe;
import me.moonscenty.farmerselation.recipe.HoneyMakingRecipe;
import me.moonscenty.farmerselation.recipe.KneadingRecipe;
import me.moonscenty.farmerselation.recipe.GrindingRecipe;
import me.moonscenty.farmerselation.recipe.PressingRecipe;
import me.moonscenty.farmerselation.recipe.MillingRecipe;
import me.moonscenty.farmerselation.recipe.SteamingRecipe;
import me.moonscenty.farmerselation.recipe.DryingRecipe;
import me.moonscenty.farmerselation.recipe.JarFermentingRecipe;
import me.moonscenty.farmerselation.recipe.GrillingRecipe;
import me.moonscenty.farmerselation.recipe.RotisserieRecipe;
import me.moonscenty.farmerselation.recipe.SmokehouseRecipe;
import me.moonscenty.farmerselation.recipe.AgingRecipe;
import me.moonscenty.farmerselation.block.PastaMakerBlock;
import me.moonscenty.farmerselation.recipe.PastaMakingRecipe;
import me.moonscenty.farmerselation.recipe.WineAgingRecipe;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
import vectorwing.farmersdelight.common.tag.CommonTags;
import me.moonscenty.farmerselation.block.entity.GrapeBasketBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;
import vectorwing.farmersdelight.data.builder.CuttingBoardRecipeBuilder;

final class ModRecipeProvider extends RecipeProvider {
    ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    private static void sickle(RecipeOutput output, Item sickle, Item material) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, sickle)
                .pattern(" MM")
                .pattern("  M")
                .pattern(" S ")
                .define('M', material)
                .define('S', Items.STICK)
                .unlockedBy("has_material", has(material))
                .save(output);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        desertCropFoods(output);
        wildCropCutting(output);
        barleyFoods(output);
        beers(output);
        fruitWines(output);
        riceWines(output);
        tavernFoods(output);
        japaneseFoods(output);
        chineseFoods(output);
        ricebowlsAndOvenDishes(output);
        breadsAndDesserts(output);
        roastPig(output);
        teaAndCoffee(output);
        newCropFoods(output);
        spiceFoods(output);
        vegetableAndBeanFoods(output);
        saladsAndFruitFoods(output);
        rootAndRyeFoods(output);
        herbFoods(output);
        newOrchardFoods(output);
        wetlandFoods(output);
        mangoAndNutFoods(output);
        tropicalAndNewCropFoods(output);
        cinnamonAndVanillaFoods(output);
        sausageAndSauces(output);
        middleIngredients(output);
        creamAndChocolate(output);
        // 설계 문서 3.4: 맷돌 - 밀 2개 -> 밀가루 2개
        milling(output, "wheat_flour", SizedIngredient.of(Items.WHEAT, 2), ModItems.WHEAT_FLOUR.get(), 2);

        // 맷돌: 막대기(어처구니) 아래로 돌 반 블록 두 줄(윗돌·아랫돌). 바닐라 숫돌과 비슷한 초반 재료.
        // 밀을 처음 얻으면 레시피 책에 열린다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MILLSTONE.get())
                .pattern(" | ")
                .pattern("SSS")
                .pattern("SSS")
                .define('|', Items.STICK)
                .define('S', Items.STONE_SLAB)
                .unlockedBy("has_wheat", has(Items.WHEAT))
                .unlockedBy("has_stone_slab", has(Items.STONE_SLAB))
                .save(output);

        // 반죽대: 막대기(밀대) 아래로 나무 반 블록 한 줄(얇은 판). 맷돌과 같은 모양이라 외우기 쉽다.
        // 밀가루를 처음 얻으면 레시피 책에 열린다. FD 도마(막대기 + 판자 2x2)와 겹치지 않는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.KNEADING_BOARD.get())
                .pattern(" | ")
                .pattern("SSS")
                .define('|', Items.STICK)
                .define('S', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_wheat_flour", has(ModItems.WHEAT_FLOUR.get()))
                .unlockedBy("has_wooden_slab", has(ItemTags.WOODEN_SLABS))
                .save(output);

        // 포도 지지대: 막대기 기둥 셋에 실로 가로대를 묶는다. 포도밭은 여러 칸을 이어 쓰므로 4개.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GRAPE_TRELLIS.get(), 4)
                .pattern(" | ")
                .pattern("~|~")
                .pattern(" | ")
                .define('|', Tags.Items.RODS_WOODEN)
                .define('~', Tags.Items.STRINGS)
                .unlockedBy("has_string", has(Tags.Items.STRINGS))
                .save(output);

        // 철제 지지대: 철 주괴 기둥 셋에 철창 가로대. 나무 지지대보다 비싼 만큼 8개.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.IRON_TRELLIS.get(), 8)
                .pattern(" I ")
                .pattern("#I#")
                .pattern(" I ")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('#', Items.IRON_BARS)
                .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
                .save(output);

        // 설계 문서 3.4: 반죽대 - 밀가루 2개 + 물 -> 빵 반죽 2개.
        // 반죽은 FD의 밀가루 반죽을 쓴다 (10장: 이미 있는 재료는 새로 만들지 않는다). 빈 양동이는 돌려준다.
        output.accept(FarmersElation.id("kneading/wheat_dough"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(ModItems.WHEAT_FLOUR.get(), 2),
                                SizedIngredient.of(Tags.Items.BUCKETS_WATER, 1)),
                        new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), 2),
                        KneadingRecipe.DEFAULT_KNEADS),
                null);

        // 화덕: 벽돌 블록으로 돔(가운데 빈칸이 굽는 칸), 아래 줄은 돌벽돌 받침단 가운데에 모닥불(장작 아궁이).
        // 모델 모양 그대로다. FD 화덕(stove, 철 주괴 + 벽돌 + 모닥불)과 겹치지 않는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BAKING_OVEN.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("SCS")
                .define('B', Items.BRICKS)
                .define('S', Items.STONE_BRICKS)
                .define('C', Items.CAMPFIRE)
                .unlockedBy("has_bricks", has(Items.BRICKS))
                .unlockedBy("has_wheat_dough", has(WHEAT_DOUGH))
                .save(output);

        // 절구: 돌 세 개로 오목한 그릇(V자), 위에 막대 공이. 모델 모양 그대로다.
        // 돌 도구처럼 조약돌·흑암·심층암 조약돌 아무거나 쓴다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MORTAR.get())
                .pattern(" | ")
                .pattern("S S")
                .pattern(" S ")
                .define('|', Items.STICK)
                .define('S', ItemTags.STONE_CRAFTING_MATERIALS)
                .unlockedBy("has_cobblestone", has(ItemTags.STONE_CRAFTING_MATERIALS))
                .unlockedBy("has_chili_pepper", has(ModItems.CHILI_PEPPER.get()))
                .save(output);

        // 찜기: 대나무로 두른 통(ㄷ자) 위에 대나무 반 블록 뚜껑. 모델 모양 그대로다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STEAMER.get())
                .pattern(" S ")
                .pattern("B B")
                .pattern("BBB")
                .define('S', Items.BAMBOO_SLAB)
                .define('B', Items.BAMBOO)
                .unlockedBy("has_bamboo", has(Items.BAMBOO))
                .save(output);

        // 수정나무 목재 세트: 바닐라 나무 세트와 같은 레시피 (원목 하나 -> 판자 넷, 원목 넷 -> 목재 셋 ...).
        planksFromLogs(output, ModItems.CRYSTAL_PLANKS.get(), ModItemTagsProvider.CRYSTAL_LOGS, 4);
        woodFromLogs(output, ModItems.CRYSTAL_WOOD.get(), ModItems.CRYSTAL_LOG.get());
        woodFromLogs(output, ModItems.STRIPPED_CRYSTAL_WOOD.get(), ModItems.STRIPPED_CRYSTAL_LOG.get());
        Ingredient crystalPlanks = Ingredient.of(ModItems.CRYSTAL_PLANKS.get());
        var hasPlanks = has(ModItems.CRYSTAL_PLANKS.get());
        stairBuilder(ModItems.CRYSTAL_STAIRS.get(), crystalPlanks).group("wooden_stairs").unlockedBy("has_planks", hasPlanks).save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, ModItems.CRYSTAL_SLAB.get(), ModItems.CRYSTAL_PLANKS.get());
        fenceBuilder(ModItems.CRYSTAL_FENCE.get(), crystalPlanks).group("wooden_fence").unlockedBy("has_planks", hasPlanks).save(output);
        fenceGateBuilder(ModItems.CRYSTAL_FENCE_GATE.get(), crystalPlanks).group("wooden_fence_gate").unlockedBy("has_planks", hasPlanks).save(output);
        doorBuilder(ModItems.CRYSTAL_DOOR.get(), crystalPlanks).group("wooden_door").unlockedBy("has_planks", hasPlanks).save(output);
        trapdoorBuilder(ModItems.CRYSTAL_TRAPDOOR.get(), crystalPlanks).group("wooden_trapdoor").unlockedBy("has_planks", hasPlanks).save(output);
        pressurePlate(output, ModItems.CRYSTAL_PRESSURE_PLATE.get(), ModItems.CRYSTAL_PLANKS.get());
        buttonBuilder(ModItems.CRYSTAL_BUTTON.get(), crystalPlanks).group("wooden_button").unlockedBy("has_planks", hasPlanks).save(output);
        signBuilder(ModItems.CRYSTAL_SIGN.get(), crystalPlanks).group("wooden_sign").unlockedBy("has_planks", hasPlanks).save(output);
        hangingSign(output, ModItems.CRYSTAL_HANGING_SIGN.get(), ModItems.STRIPPED_CRYSTAL_LOG.get());
        woodenBoat(output, ModItems.CRYSTAL_BOAT.get(), ModItems.CRYSTAL_PLANKS.get());
        chestBoat(output, ModItems.CRYSTAL_CHEST_BOAT.get(), ModItems.CRYSTAL_BOAT.get());

        // 온실 유리: 유리 여덟로 그 차원 재료 하나를 둘러 여덟 장 (네더는 마그마 크림, 엔드는 튀긴 코러스 열매).
        // 그 차원에 가야 얻는 재료라 차원에 가지 않고 특산물을 키우는 길은 막힌다 (설계 문서 8.3).
        greenhouseGlass(output, ModItems.NETHER_GREENHOUSE_GLASS.get(), Items.MAGMA_CREAM);
        greenhouseGlass(output, ModItems.END_GREENHOUSE_GLASS.get(), Items.POPPED_CHORUS_FRUIT);

        // 차원 특산 요리: FD 조리 냄비에서 끓여 그릇에 담는다 (FD 스튜처럼 200틱, 경험치 1).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.FLAME_PEPPER_STEW.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.FLAME_PEPPER.get(), 2)
                .addIngredient(Items.BAKED_POTATO)
                .addIngredient(Items.CRIMSON_FUNGUS)
                .unlockedByAnyIngredient(ModItems.FLAME_PEPPER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/flame_pepper_stew"));
        // 네더 특산 요리 (설계 문서 6.5). 마그마 토마토 파스타: 생면과 마그마 토마토 둘, 마늘.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MAGMA_TOMATO_PASTA.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.MAGMA_TOMATO.get(), 2)
                .addIngredient(ModItems.GARLIC.get())
                .unlockedByAnyIngredient(ModItems.MAGMA_TOMATO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/magma_tomato_pasta"));
        // 지옥의 매운 스튜: 네더 작물 넷 (화염고추, 마그마 토마토, 잿빛 감자, 황금뿌리). 효과가 세 배 길다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.INFERNAL_SPICY_STEW.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.FLAME_PEPPER.get())
                .addIngredient(ModItems.MAGMA_TOMATO.get())
                .addIngredient(ModItems.ASH_POTATO.get())
                .addIngredient(ModItems.GOLDEN_ROOT.get())
                .unlockedByAnyIngredient(ModItems.GOLDEN_ROOT.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/infernal_spicy_stew"));
        // 청염고추 볶음면: 생면, 청염고추, 뒤틀린 양배추, 핏빛 양파 (설계 문서 6.5, 이동 속도).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BLUE_FLAME_PEPPER_NOODLES.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.BLUE_FLAME_PEPPER.get())
                .addIngredient(ModItems.WARPED_CABBAGE.get())
                .addIngredient(ModItems.BLOOD_ONION.get())
                .unlockedByAnyIngredient(ModItems.BLUE_FLAME_PEPPER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/blue_flame_pepper_noodles"));
        // 영혼버섯 스튜: 유령버섯 둘과 영혼당근 (설계 문서 6.5, 야간 투시).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SOUL_MUSHROOM_STEW.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.GHOST_MUSHROOM.get())
                .addIngredient(ModItems.GHOST_MUSHROOM.get())
                .addIngredient(ModItems.SOUL_CARROT.get())
                .unlockedByAnyIngredient(ModItems.GHOST_MUSHROOM.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/soul_mushroom_stew"));
        // 지옥호박 수프: 지옥호박 조각 둘, 잿빛 감자, FD 우유병 (설계 문서 6.5, 편안함).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.INFERNAL_PUMPKIN_SOUP.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.INFERNAL_PUMPKIN_SLICE.get())
                .addIngredient(ModItems.INFERNAL_PUMPKIN_SLICE.get())
                .addIngredient(ModItems.ASH_POTATO.get())
                .addIngredient(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get())
                .unlockedByAnyIngredient(ModItems.INFERNAL_PUMPKIN_SLICE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/infernal_pumpkin_soup"));
        // 요리책: 책 한 권과 씨앗 하나. 처음 얻는 씨앗으로 바로 만든다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.COOKBOOK.get())
                .requires(net.minecraft.world.item.Items.BOOK)
                .requires(net.neoforged.neoforge.common.Tags.Items.SEEDS)
                .unlockedBy("has_book", has(net.minecraft.world.item.Items.BOOK))
                .save(output);
        // 줄기 작물 씨앗: 바닐라처럼 지옥호박 하나에 씨앗 넷, 용암멜론 조각 하나에 씨앗 하나. 용암멜론 조각 아홉이면 용암멜론.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.INFERNAL_PUMPKIN_SEEDS.get(), 4)
                .requires(ModItems.INFERNAL_PUMPKIN.get())
                .unlockedBy("has_infernal_pumpkin", has(ModItems.INFERNAL_PUMPKIN.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LAVA_MELON_SEEDS.get())
                .requires(ModItems.LAVA_MELON_SLICE.get())
                .unlockedBy("has_lava_melon_slice", has(ModItems.LAVA_MELON_SLICE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.LAVA_MELON.get())
                .pattern("###").pattern("###").pattern("###")
                .define('#', ModItems.LAVA_MELON_SLICE.get())
                .unlockedBy("has_lava_melon_slice", has(ModItems.LAVA_MELON_SLICE.get()))
                .save(output);
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.INFERNAL_PUMPKIN.get()), Ingredient.of(KNIVES),
                        ModItems.INFERNAL_PUMPKIN_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/infernal_pumpkin"));
        // 멜론은 FD가 바닐라 수박을 썰듯 조각 아홉.
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.LAVA_MELON.get()), Ingredient.of(KNIVES),
                        ModItems.LAVA_MELON_SLICE.get(), 9)
                .build(output, FarmersElation.id("cutting/lava_melon"));
        // 엔드 줄기 작물: 네더와 같다. 중력호박 하나에 씨앗 넷·조각 넷, 별빛멜론 조각 하나에 씨앗 하나, 조각 아홉이면 별빛멜론.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GRAVITY_PUMPKIN_SEEDS.get(), 4)
                .requires(ModItems.GRAVITY_PUMPKIN.get())
                .unlockedBy("has_gravity_pumpkin", has(ModItems.GRAVITY_PUMPKIN.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.STARLIGHT_MELON_SEEDS.get())
                .requires(ModItems.STARLIGHT_MELON_SLICE.get())
                .unlockedBy("has_starlight_melon_slice", has(ModItems.STARLIGHT_MELON_SLICE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.STARLIGHT_MELON.get())
                .pattern("###").pattern("###").pattern("###")
                .define('#', ModItems.STARLIGHT_MELON_SLICE.get())
                .unlockedBy("has_starlight_melon_slice", has(ModItems.STARLIGHT_MELON_SLICE.get()))
                .save(output);
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.GRAVITY_PUMPKIN.get()), Ingredient.of(KNIVES),
                        ModItems.GRAVITY_PUMPKIN_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/gravity_pumpkin"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.STARLIGHT_MELON.get()), Ingredient.of(KNIVES),
                        ModItems.STARLIGHT_MELON_SLICE.get(), 9)
                .build(output, FarmersElation.id("cutting/starlight_melon"));
        // 구운 잿빛 버섯: 구운 잿빛 감자처럼 화로·훈연기·모닥불에서.
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.ASH_MUSHROOM.get()), RecipeCategory.FOOD,
                        ModItems.ROASTED_ASH_MUSHROOM.get(), 0.35F, 200)
                .unlockedBy("has_ash_mushroom", has(ModItems.ASH_MUSHROOM.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.ASH_MUSHROOM.get()), RecipeCategory.FOOD,
                        ModItems.ROASTED_ASH_MUSHROOM.get(), 0.35F, 100)
                .unlockedBy("has_ash_mushroom", has(ModItems.ASH_MUSHROOM.get()))
                .save(output, FarmersElation.id("roasted_ash_mushroom_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.ASH_MUSHROOM.get()), RecipeCategory.FOOD,
                        ModItems.ROASTED_ASH_MUSHROOM.get(), 0.35F, 600)
                .unlockedBy("has_ash_mushroom", has(ModItems.ASH_MUSHROOM.get()))
                .save(output, FarmersElation.id("roasted_ash_mushroom_from_campfire_cooking"));
        // 뒤틀린 채소 샐러드: FD 혼합 샐러드처럼 그릇에 채소를 담는 무형 제작.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WARPED_SALAD.get())
                .requires(ModItems.WARPED_CABBAGE.get())
                .requires(ModItems.WARPED_CUCUMBER.get())
                .requires(ModItems.CRIMSON_APPLE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_warped_cabbage", has(ModItems.WARPED_CABBAGE.get()))
                .save(output);
        // 네더 몹 드롭 (설계 문서 6.4): 스트라이더 고기는 화로·훈연기·모닥불, 호글린 갈비는 양념해 석쇠에.
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_STRIDER.get()), RecipeCategory.FOOD,
                        ModItems.COOKED_STRIDER.get(), 0.35F, 200)
                .unlockedBy("has_raw_strider", has(ModItems.RAW_STRIDER.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_STRIDER.get()), RecipeCategory.FOOD,
                        ModItems.COOKED_STRIDER.get(), 0.35F, 100)
                .unlockedBy("has_raw_strider", has(ModItems.RAW_STRIDER.get()))
                .save(output, FarmersElation.id("cooked_strider_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.RAW_STRIDER.get()), RecipeCategory.FOOD,
                        ModItems.COOKED_STRIDER.get(), 0.35F, 600)
                .unlockedBy("has_raw_strider", has(ModItems.RAW_STRIDER.get()))
                .save(output, FarmersElation.id("cooked_strider_from_campfire_cooking"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MARINATED_HOGLIN_RIBS.get())
                .requires(ModItems.HOGLIN_RIBS.get())
                .requires(ModItems.MAGMA_SYRUP.get())
                .requires(ModItems.FLAME_CHILI_POWDER.get())
                .requires(ModItems.VOLCANIC_SALT.get())
                .unlockedBy("has_hoglin_ribs", has(ModItems.HOGLIN_RIBS.get()))
                .save(output);
        grilling(output, "hoglin_barbecue", ModItems.MARINATED_HOGLIN_RIBS.get(), ModItems.HOGLIN_BARBECUE.get());

        // 네더 가공품 (설계 문서 6.4).
        milling(output, "volcanic_salt", SizedIngredient.of(Items.MAGMA_BLOCK, 1), ModItems.VOLCANIC_SALT.get(), 4);
        milling(output, "ash_flour", SizedIngredient.of(ModItems.ASH_WHEAT.get(), 2), ModItems.ASH_FLOUR.get(), 2);
        // 엔드 가공품 (설계 문서 7.4). 네더 가공품과 같은 기계·수량.
        milling(output, "starlight_flour", SizedIngredient.of(ModItems.STARLIGHT_WHEAT.get(), 2), ModItems.STARLIGHT_FLOUR.get(), 2);
        output.accept(FarmersElation.id("kneading/starlight_flour_dough"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(ModItems.STARLIGHT_FLOUR.get(), 2), SizedIngredient.of(Tags.Items.BUCKETS_WATER, 1)),
                        new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), 2),
                        KneadingRecipe.DEFAULT_KNEADS),
                null);
        // 수정 소금: 엔드 돌은 흔하니 둘을 갈아 하나.
        milling(output, "crystal_salt", SizedIngredient.of(Items.END_STONE, 2), ModItems.CRYSTAL_SALT.get(), 1);
        preserving(output, "chorus_syrup", Ingredient.of(Items.CHORUS_FRUIT), ModItems.CHORUS_SYRUP.get());
        preserving(output, "moonlight_jam", Ingredient.of(ModItems.MOONLIGHT_BERRY.get()), ModItems.MOONLIGHT_JAM.get());
        // 공허 식초: 공허포도 주스만.
        output.accept(FarmersElation.id("jar_fermenting/void_vinegar"),
                new JarFermentingRecipe(DataComponentIngredient.of(false, me.moonscenty.farmerselation.registry.ModDataComponents.GRAPE.get(),
                        ModItems.VOID_GRAPE.get(), ModItems.GRAPE_JUICE.get()),
                        new ItemStack(ModItems.VOID_VINEGAR.get()), 12000),
                null);
        output.accept(FarmersElation.id("pressing/starlight_cooking_oil"),
                new PressingRecipe(new SizedIngredient(Ingredient.of(ModItems.STARLIGHT_MELON_SEEDS.get(), ModItems.STARLIGHT_WHEAT_SEEDS.get()), 4),
                        Ingredient.of(Items.GLASS_BOTTLE), new ItemStack(ModItems.STARLIGHT_COOKING_OIL.get()), PressingRecipe.DEFAULT_TURNS),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.ENDER_SPICE.get(), 2)
                .requires(ModItems.ENDER_PEPPER.get())
                .requires(ModItems.STARFLOWER_HERB.get())
                .unlockedBy("has_ender_pepper", has(ModItems.ENDER_PEPPER.get()))
                .save(output);
        // 공허 효모: 효모처럼 버섯 + 단맛 + 곡물, 엔드 재료로 (공허버섯, 공허 설탕, 별빛밀).
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.VOID_YEAST.get(), 2)
                .requires(ModItems.VOID_MUSHROOM.get())
                .requires(ModItems.VOID_SUGAR.get())
                .requires(ModItems.STARLIGHT_WHEAT.get())
                .unlockedBy("has_void_mushroom", has(ModItems.VOID_MUSHROOM.get()))
                .save(output);
        // 엔더 벌통: 바닐라 벌통 모양에 판자 대신 수정나무 원목, 벌집 대신 튀긴 코러스 열매와 엔더 진주.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.ENDER_HIVE.get())
                .pattern("LLL")
                .pattern("CEC")
                .pattern("LLL")
                .define('L', ModItems.CRYSTAL_LOG.get())
                .define('C', Items.POPPED_CHORUS_FRUIT)
                .define('E', Items.ENDER_PEARL)
                .unlockedBy("has_crystal_log", has(ModItems.CRYSTAL_LOG.get()))
                .save(output);
        // 별빛 꿀: 꿀병처럼 설탕 셋 (공허 설탕). 병은 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.VOID_SUGAR.get(), 3)
                .requires(ModItems.STARLIGHT_HONEY_BOTTLE.get())
                .unlockedBy("has_starlight_honey_bottle", has(ModItems.STARLIGHT_HONEY_BOTTLE.get()))
                .save(output, FarmersElation.id("void_sugar_from_starlight_honey"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.STARLIGHT_CREAM.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get())
                .requires(ModItems.STARLIGHT_STRAWBERRY.get())
                .requires(ModItems.VOID_SUGAR.get())
                .unlockedBy("has_starlight_strawberry", has(ModItems.STARLIGHT_STRAWBERRY.get()))
                .save(output);
        output.accept(FarmersElation.id("kneading/ash_flour_dough"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(ModItems.ASH_FLOUR.get(), 2), SizedIngredient.of(Tags.Items.BUCKETS_WATER, 1)),
                        new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get(), 2),
                        KneadingRecipe.DEFAULT_KNEADS),
                null);
        preserving(output, "magma_syrup", Ingredient.of(ModItems.MAGMA_TOMATO.get()), ModItems.MAGMA_SYRUP.get());
        preserving(output, "crimson_jam", Ingredient.of(ModItems.CRIMSON_APPLE.get()), ModItems.CRIMSON_JAM.get());
        // 진홍빛 식초: 진홍포도 주스만 (다른 품종 주스는 안 된다). 김치처럼 오래 삭힌다.
        output.accept(FarmersElation.id("jar_fermenting/crimson_vinegar"),
                new JarFermentingRecipe(DataComponentIngredient.of(false, me.moonscenty.farmerselation.registry.ModDataComponents.GRAPE.get(),
                        ModItems.CRIMSON_GRAPE.get(), ModItems.GRAPE_JUICE.get()),
                        new ItemStack(ModItems.CRIMSON_VINEGAR.get()), 12000),
                null);
        output.accept(FarmersElation.id("pressing/nether_cooking_oil"),
                new PressingRecipe(SizedIngredient.of(ModItems.INFERNAL_PUMPKIN_SEEDS.get(), 4), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(ModItems.NETHER_COOKING_OIL.get()), PressingRecipe.DEFAULT_TURNS),
                null);
        // 영혼 효모: 효모처럼 버섯 + 단맛 + 곡물, 네더 재료로 (유령버섯, 영혼 설탕, 재밀).
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SOUL_YEAST.get(), 2)
                .requires(ModItems.GHOST_MUSHROOM.get())
                .requires(ModItems.SOUL_SUGAR.get())
                .requires(ModItems.ASH_WHEAT.get())
                .unlockedBy("has_ghost_mushroom", has(ModItems.GHOST_MUSHROOM.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WARPED_PICKLE.get(), 2)
                .requires(ModItems.WARPED_CUCUMBER.get(), 2)
                .requires(ModItems.CRIMSON_VINEGAR.get())
                .requires(ModItems.VOLCANIC_SALT.get())
                .unlockedBy("has_crimson_vinegar", has(ModItems.CRIMSON_VINEGAR.get()))
                .save(output);
        // 재밀빵: 바닐라 빵처럼 재밀 셋을 가로로.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.ASH_BREAD.get())
                .pattern("WWW")
                .define('W', ModItems.ASH_WHEAT.get())
                .unlockedBy("has_ash_wheat", has(ModItems.ASH_WHEAT.get()))
                .save(output);
        // 잿빛 감자구이: 바닐라 감자처럼 화로·훈연기·모닥불에서.
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.ASH_POTATO.get()), RecipeCategory.FOOD,
                        ModItems.BAKED_ASH_POTATO.get(), 0.35F, 200)
                .unlockedBy("has_ash_potato", has(ModItems.ASH_POTATO.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.ASH_POTATO.get()), RecipeCategory.FOOD,
                        ModItems.BAKED_ASH_POTATO.get(), 0.35F, 100)
                .unlockedBy("has_ash_potato", has(ModItems.ASH_POTATO.get()))
                .save(output, FarmersElation.id("baked_ash_potato_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.ASH_POTATO.get()), RecipeCategory.FOOD,
                        ModItems.BAKED_ASH_POTATO.get(), 0.35F, 600)
                .unlockedBy("has_ash_potato", has(ModItems.ASH_POTATO.get()))
                .save(output, FarmersElation.id("baked_ash_potato_from_campfire_cooking"));
        // 연회 음식: 포도주 소고기찜. FD 연회 요리(속을 채운 호박)처럼 400틱, 경험치 2. 그릇에 담아 낸다 (와인 잔은 돌려받는다).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.WINE_BRAISED_BEEF_BLOCK.get(), 1, 400, 2.0F, Items.BOWL)
                .addIngredient(Items.BEEF, 2)
                .addIngredient(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops/onion")))
                .addIngredient(ModItems.GARLIC.get())
                .addIngredient(Items.BROWN_MUSHROOM)
                .addIngredient(ModItems.GLASS_OF_WINE.get())
                .unlockedByAnyIngredient(ModItems.GLASS_OF_WINE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/wine_braised_beef_block"));
        // 연회 음식: 해산물 모둠. 포도주 소고기찜처럼 조리 냄비 400틱, 경험치 2, 그릇에 담아 낸다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SEAFOOD_PLATTER_BLOCK.get(), 1, 400, 2.0F, Items.BOWL)
                .addIngredient(Items.COD)
                .addIngredient(Items.SALMON)
                .addIngredient(Items.DRIED_KELP)
                .addIngredient(ModItems.LEMON.get())
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(ModItems.GARLIC.get())
                .unlockedByAnyIngredient(Items.COD, Items.SALMON)
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/seafood_platter_block"));
        // 연회 음식: 치즈 플래터. 제작대에서 나무 반 블록 위에 치즈 조각 둘, 포도, 빵 둘, 훈제 소고기를 올린다.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CHEESE_PLATTER_BLOCK.get())
                .pattern("CGC")
                .pattern("BMB")
                .pattern(" S ")
                .define('C', ModItems.CHEESE_SLICE.get())
                .define('G', GrapeBasketBlockEntity.GRAPES)
                .define('B', Items.BREAD)
                .define('M', Ingredient.of(ModItems.SMOKED_BEEF.get(), ModItems.SALAMI.get()))
                .define('S', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output, FarmersElation.id("cheese_platter_block"));
        // 복숭아 콤포트: 복숭아 둘을 설탕에 졸여 그릇에 (FD 디저트처럼 200틱, 경험치 1).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PEACH_COMPOTE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.PEACH.get(), 2)
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.PEACH.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/peach_compote"));
        // 배숙: 배를 꿀물에 쪄 그릇에. 꿀병의 빈 병은 냄비가 돌려준다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.STEAMED_PEAR.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.PEAR.get())
                .addIngredient(Items.HONEY_BOTTLE)
                .addIngredient(ModItems.GINGER.get())
                .unlockedByAnyIngredient(ModItems.PEAR.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/steamed_pear"));

        // 김치 (설계 문서 10.1): 배추·무를 양념에 버무려 발효 항아리에 넣는다. 소금은 쓰지 않는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SEASONED_NAPA_CABBAGE.get())
                .requires(ModItems.NAPA_CABBAGE.get())
                .requires(ModItems.CHILI_POWDER.get())
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.GREEN_ONION.get())
                .unlockedBy("has_napa_cabbage", has(ModItems.NAPA_CABBAGE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SEASONED_RADISH.get())
                .requires(ModItems.RADISH.get())
                .requires(ModItems.CHILI_POWDER.get())
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.GINGER.get())
                .unlockedBy("has_radish", has(ModItems.RADISH.get()))
                .save(output);
        // 발효 항아리: 벽돌(구운 흙)로 빚은 옹기. 화분(벽돌 셋)보다 크다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FERMENTATION_JAR.get())
                .pattern("B B")
                .pattern("B B")
                .pattern("BBB")
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(output);
        // 피클: 오이 둘을 썰어 설탕·마늘과 버무린다 (소금 없이). 둘이 나와 항아리에서 피클 둘이 된다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PICKLING_CUCUMBERS.get(), 2)
                .requires(ModItems.CUCUMBER.get(), 2)
                .requires(Items.SUGAR)
                .requires(ModItems.GARLIC.get())
                .unlockedBy("has_cucumber", has(ModItems.CUCUMBER.get()))
                .save(output);
        jarFermenting(output, "pickle", ModItems.PICKLING_CUCUMBERS.get(), ModItems.PICKLE.get(), 9600);
        // 장 담그기 (소금 없이): 대두 셋을 찜기에 쪄 생메주, 건조대에 말려 메주, 항아리에서 하루 익혀 된장.
        // 고추장은 메주·고춧가루·쌀·설탕 반죽을 하루 익힌다. 간장은 된장 둘을 압착기에 짜 병에 받는다.
        steaming(output, "fresh_meju", SizedIngredient.of(ModItems.SOYBEAN.get(), 3), new ItemStack(ModItems.FRESH_MEJU.get()));
        drying(output, "meju", Ingredient.of(ModItems.FRESH_MEJU.get()), ModItems.MEJU.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        jarFermenting(output, "doenjang", ModItems.MEJU.get(), ModItems.DOENJANG.get(), 24000);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.GOCHUJANG_BASE.get())
                .requires(ModItems.MEJU.get())
                .requires(ModItems.CHILI_POWDER.get(), 2)
                .requires(RICE)
                .requires(Items.SUGAR)
                .unlockedBy("has_meju", has(ModItems.MEJU.get()))
                .save(output);
        jarFermenting(output, "gochujang", ModItems.GOCHUJANG_BASE.get(), ModItems.GOCHUJANG.get(), 24000);
        pressing(output, "soy_sauce", ModItems.DOENJANG.get(), ModItems.SOY_SAUCE.get());
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.DOENJANG_JJIGAE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.DOENJANG.get())
                .addIngredient(Items.POTATO)
                .addIngredient(Items.BROWN_MUSHROOM)
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.DOENJANG.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/doenjang_jjigae"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.TTEOKBOKKI.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RICE_CAKE.get(), 2)
                .addIngredient(ModItems.GOCHUJANG.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.GOCHUJANG.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/tteokbokki"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BIBIMBAP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.GOCHUJANG.get())
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(Items.CARROT)
                .addIngredient(Items.BEEF)
                .unlockedByAnyIngredient(ModItems.GOCHUJANG.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/bibimbap"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SOY_SAUCE_EGG_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .unlockedByAnyIngredient(ModItems.SOY_SAUCE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/soy_sauce_egg_rice"));
        // 김밥: 쌀밥 그릇은 주먹밥처럼 제작대에 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.KIMBAP.get(), 2)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get())
                .requires(Items.DRIED_KELP)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.FRIED_EGG.get())
                .requires(Items.CARROT)
                .requires(ModItems.CUCUMBER.get())
                .unlockedBy("has_cooked_rice", has(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get()))
                .save(output);
        // 석쇠: 쇠창살 그물을 무쇠 화로(철 주괴 다섯) 위에 얹는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRILL.get())
                .pattern("BBB")
                .pattern("I I")
                .pattern("III")
                .define('B', Items.IRON_BARS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
                .save(output);
        // 불고기: 소고기를 간장·설탕·마늘·대파에 재워 석쇠에. 제육: 돼지고기를 고추장·마늘에 재워 석쇠에.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MARINATED_BEEF.get(), 2)
                .requires(Items.BEEF, 2)
                .requires(ModItems.SOY_SAUCE.get())
                .requires(Items.SUGAR)
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.GREEN_ONION.get())
                .unlockedBy("has_soy_sauce", has(ModItems.SOY_SAUCE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MARINATED_PORK.get(), 2)
                .requires(Items.PORKCHOP, 2)
                .requires(ModItems.GOCHUJANG.get())
                .requires(ModItems.GARLIC.get())
                .unlockedBy("has_gochujang", has(ModItems.GOCHUJANG.get()))
                .save(output);
        grilling(output, "bulgogi", ModItems.MARINATED_BEEF.get(), ModItems.BULGOGI.get());
        // 마늘 버터 스테이크: 소고기에 마늘과 버터를 발라 석쇠에.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SEASONED_STEAK.get())
                .requires(CommonTags.Items.FOODS_RAW_BEEF)
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.BUTTER.get())
                .unlockedBy("has_butter", has(ModItems.BUTTER.get()))
                .save(output);
        grilling(output, "garlic_butter_steak", ModItems.SEASONED_STEAK.get(), ModItems.GARLIC_BUTTER_STEAK.get());
        grilling(output, "jeyuk", ModItems.MARINATED_PORK.get(), ModItems.JEYUK.get());
        // 훈연실: 판자 상자에 벽돌 굴뚝, 안에 쇠창살 갈고리.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SMOKEHOUSE.get())
                .pattern("PBP")
                .pattern("PIP")
                .pattern("PPP")
                .define('P', ItemTags.PLANKS)
                .define('B', Items.BRICK)
                .define('I', Items.IRON_BARS)
                .unlockedBy("has_campfire", has(Items.CAMPFIRE))
                .save(output);
        // 훈연은 2분. FD 햄도 훈연실에서 훈제 햄이 된다.
        smoking(output, "smoked_salmon", Items.SALMON, ModItems.SMOKED_SALMON.get());
        smoking(output, "smoked_chicken", Items.CHICKEN, ModItems.SMOKED_CHICKEN.get());
        smoking(output, "smoked_beef", Items.BEEF, ModItems.SMOKED_BEEF.get());
        smoking(output, "smoked_ham", vectorwing.farmersdelight.common.registry.ModItems.HAM.get(),
                vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get());
        // 회전식 구이대: 쇠꼬챙이 하나를 나무 기둥 둘에 걸친다. 굽는 데 1분 30초.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ROTISSERIE.get())
                .pattern("III")
                .pattern("S S")
                .pattern("S S")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_campfire", has(Items.CAMPFIRE))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SEASONED_WHOLE_CHICKEN.get())
                .requires(Items.CHICKEN)
                .requires(ModItems.BUTTER.get())
                .requires(Ingredient.of(ModItems.THYME.get(), ModItems.HERB_POWDER.get()))
                .requires(ModItems.BLACK_PEPPER.get())
                .unlockedBy("has_rotisserie", has(ModItems.ROTISSERIE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_PORCHETTA.get())
                .requires(Items.PORKCHOP)
                .requires(Items.PORKCHOP)
                .requires(Ingredient.of(ModItems.ROSEMARY.get(), ModItems.HERB_POWDER.get()))
                .requires(ModItems.GARLIC.get())
                .requires(Items.STRING)
                .unlockedBy("has_rotisserie", has(ModItems.ROTISSERIE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_KEBAB_MEAT.get())
                .requires(RAW_MUTTON)
                .requires(RAW_MUTTON)
                .requires(ONIONS)
                .requires(ModItems.OREGANO.get())
                .requires(ModItems.CHILI_POWDER.get())
                .unlockedBy("has_rotisserie", has(ModItems.ROTISSERIE.get()))
                .save(output);
        spitRoasting(output, "rotisserie_chicken", ModItems.SEASONED_WHOLE_CHICKEN.get(), ModItems.ROTISSERIE_CHICKEN.get(), 1);
        spitRoasting(output, "porchetta", ModItems.RAW_PORCHETTA.get(), ModItems.PORCHETTA.get(), 2);
        spitRoasting(output, "kebab_meat", ModItems.RAW_KEBAB_MEAT.get(), ModItems.KEBAB_MEAT.get(), 4);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DONER_KEBAB.get())
                .requires(Items.BREAD)
                .requires(ModItems.KEBAB_MEAT.get())
                .requires(CABBAGES)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get())
                .requires(ModItems.MAYONNAISE.get())
                .unlockedBy("has_kebab_meat", has(ModItems.KEBAB_MEAT.get()))
                .save(output);
        // 유제품 장비: 버터 제조기는 판자 통에 양동이와 막대(교반봉), 치즈 제조대는 막대 다리 위 판자 통, 숙성 선반은 판자 두 칸.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BUTTER_CHURN.get())
                .pattern(" S ")
                .pattern("PBP")
                .pattern("PPP")
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .define('B', Items.BUCKET)
                .unlockedBy("has_milk_bucket", has(Items.MILK_BUCKET))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CHEESE_STATION.get())
                .pattern("P P")
                .pattern("PPP")
                .pattern("S S")
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_milk_bucket", has(Items.MILK_BUCKET))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AGING_RACK.get())
                .pattern("PPP")
                .pattern("S S")
                .pattern("PPP")
                .define('S', Items.STICK)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_fresh_cheese_wheel", has(ModItems.FRESH_CHEESE_WHEEL.get()))
                .save(output);
        // 생치즈 덩이는 숙성 선반에서 하루 지나 숙성 치즈 덩이가 된다.
        machineRecipes(output);
        output.accept(FarmersElation.id("aging/aged_cheese_wheel"), new AgingRecipe(Ingredient.of(ModItems.FRESH_CHEESE_WHEEL.get()),
                new ItemStack(ModItems.AGED_CHEESE_WHEEL.get()), AgingRecipe.DEFAULT_PROCESSING_TIME), null);
        // 치즈 샌드위치: 빵에 버터를 바르고 치즈 조각을 끼워, 석쇠에 굽는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHEESE_SANDWICH.get())
                .requires(Items.BREAD)
                .requires(ModItems.BUTTER.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output);
        grilling(output, "grilled_cheese_sandwich", ModItems.CHEESE_SANDWICH.get(), ModItems.GRILLED_CHEESE_SANDWICH.get());
        // 제면기: 철 롤러 몸통에 막대 손잡이, 판자 받침.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PASTA_MAKER.get())
                .pattern("III")
                .pattern("ISI")
                .pattern("PPP")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('S', Tags.Items.RODS_WOODEN)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_wheat_dough", has(WHEAT_DOUGH))
                .save(output);
        // 제면: 밀 반죽 하나로 넓은 칼날은 FD 생파스타 둘, 가는 칼날은 생면 둘.
        output.accept(FarmersElation.id("pasta_making/raw_pasta"), new PastaMakingRecipe(Ingredient.of(WHEAT_DOUGH),
                PastaMakerBlock.Cutter.WIDE, new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.RAW_PASTA.get(), 2),
                PastaMakingRecipe.DEFAULT_CRANKS), null);
        output.accept(FarmersElation.id("pasta_making/raw_noodles"), new PastaMakingRecipe(Ingredient.of(WHEAT_DOUGH),
                PastaMakerBlock.Cutter.THIN, new ItemStack(ModItems.RAW_NOODLES.get(), 2), PastaMakingRecipe.DEFAULT_CRANKS), null);
        // 면 요리 (FD 조리 냄비).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KALGUKSU.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(RAW_CHICKEN)
                .addIngredient(ModItems.GREEN_ONION.get())
                .addIngredient(Items.POTATO)
                .unlockedByAnyIngredient(ModItems.RAW_NOODLES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/kalguksu"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BIBIM_GUKSU.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.SOMYEON.get())
                .addIngredient(ModItems.GOCHUJANG.get())
                .addIngredient(ModItems.CUCUMBER.get())
                .addIngredient(Tags.Items.EGGS)
                .unlockedByAnyIngredient(ModItems.SOMYEON.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/bibim_guksu"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CREAM_PASTA.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/pasta")))
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .addIngredient(Tags.Items.MUSHROOMS)
                .unlockedByAnyIngredient(ModItems.BUTTER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/cream_pasta"));
        // 보존용 항아리: 유리 병에 천(양탄자)을 덮어 실로 묶는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRESERVING_JAR.get())
                .pattern("SCS")
                .pattern("G G")
                .pattern("GGG")
                .define('S', Tags.Items.STRINGS)
                .define('C', ItemTags.WOOL_CARPETS)
                .define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .unlockedBy("has_sugar", has(Items.SUGAR))
                .save(output);
        // 잼 담그기: 과일 4개와 설탕 하나로 하루 지나 네 번 떠낼 잼이 된다.
        preserving(output, "strawberry_jam", Ingredient.of(ModItems.STRAWBERRY.get()), ModItems.STRAWBERRY_JAM.get());
        preserving(output, "cherry_jam", Ingredient.of(ModItems.CHERRY.get()), ModItems.CHERRY_JAM.get());
        preserving(output, "peach_jam", Ingredient.of(ModItems.PEACH.get()), ModItems.PEACH_JAM.get());
        preserving(output, "grape_jam", Ingredient.of(GrapeBasketBlockEntity.GRAPES), ModItems.GRAPE_JAM.get());
        preserving(output, "orange_marmalade", Ingredient.of(ModItems.ORANGE.get()), ModItems.ORANGE_MARMALADE.get());
        preserving(output, "lemon_cheong", Ingredient.of(ModItems.LEMON.get()), ModItems.LEMON_CHEONG.get());
        // 버터 잼 토스트: 빵에 버터와 아무 잼 (잼 병은 돌려받는다). 레몬차: 레몬청을 물병에 탄다 (레몬청 병은 돌려받는다).
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.JAM_TOAST.get())
                .requires(Items.BREAD)
                .requires(ModItems.BUTTER.get())
                .requires(ItemTags.create(FarmersElation.id("jams")))
                .unlockedBy("has_butter", has(ModItems.BUTTER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.LEMON_TEA.get())
                .requires(ModItems.LEMON_CHEONG.get())
                .requires(DataComponentIngredient.of(false, DataComponents.POTION_CONTENTS,
                        new PotionContents(Potions.WATER), Items.POTION))
                .unlockedBy("has_lemon_cheong", has(ModItems.LEMON_CHEONG.get()))
                .save(output);
        // 피자: 반죽대에서 밀가루 반죽에 FD 토마토 소스(그릇이 돌아온다)와 치즈 조각을 올려 날 치즈 피자를 빚는다.
        // 반죽대 재료 칸이 셋이라 버섯·훈제 고기는 조합대에서 날 치즈 피자에 얹는다. 화덕에서 굽는다.
        output.accept(FarmersElation.id("kneading/raw_cheese_pizza"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(WHEAT_DOUGH, 1),
                                SizedIngredient.of(vectorwing.farmersdelight.common.registry.ModItems.TOMATO_SAUCE.get(), 1),
                                SizedIngredient.of(ModItems.CHEESE_SLICE.get(), 2)),
                        new ItemStack(ModItems.RAW_CHEESE_PIZZA.get()), KneadingRecipe.DEFAULT_KNEADS),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_MUSHROOM_PIZZA.get())
                .requires(ModItems.RAW_CHEESE_PIZZA.get())
                .requires(Tags.Items.MUSHROOMS)
                .requires(Tags.Items.MUSHROOMS)
                .unlockedBy("has_raw_cheese_pizza", has(ModItems.RAW_CHEESE_PIZZA.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_SMOKED_MEAT_PIZZA.get())
                .requires(ModItems.RAW_CHEESE_PIZZA.get())
                .requires(Ingredient.of(ModItems.SMOKED_BEEF.get(), ModItems.SMOKED_CHICKEN.get(), ModItems.SALAMI.get(), vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get()))
                .unlockedBy("has_raw_cheese_pizza", has(ModItems.RAW_CHEESE_PIZZA.get()))
                .save(output);
        for (var pizza : List.of(List.of(ModItems.RAW_CHEESE_PIZZA, ModItems.CHEESE_PIZZA),
                List.of(ModItems.RAW_MUSHROOM_PIZZA, ModItems.MUSHROOM_PIZZA),
                List.of(ModItems.RAW_MARGHERITA_PIZZA, ModItems.MARGHERITA_PIZZA),
                List.of(ModItems.RAW_HAWAIIAN_PIZZA, ModItems.HAWAIIAN_PIZZA),
                List.of(ModItems.RAW_SMOKED_MEAT_PIZZA, ModItems.SMOKED_MEAT_PIZZA))) {
            output.accept(FarmersElation.id("baking/" + pizza.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(pizza.get(0).get()),
                            new ItemStack(pizza.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME * 2),
                    null);
        }
        // 치즈 요리: 버터 감자구이는 구운 감자에 버터·대파, 치즈 떡볶이는 떡볶이에 치즈를 얹는다. 치즈 오믈렛은 조리 냄비에서.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BUTTER_POTATO.get())
                .requires(Items.BAKED_POTATO)
                .requires(ModItems.BUTTER.get())
                .requires(ModItems.GREEN_ONION.get())
                .unlockedBy("has_butter", has(ModItems.BUTTER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHEESE_TTEOKBOKKI.get())
                .requires(ModItems.TTEOKBOKKI.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHEESE_OMELETTE.get(), 1, 200, 1.0F)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .addIngredient(ModItems.BUTTER.get())
                .unlockedByAnyIngredient(ModItems.CHEESE_SLICE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/cheese_omelette"));
        // 김치는 반나절, 깍두기는 무가 빨리 익어 조금 짧다.
        jarFermenting(output, "kimchi", ModItems.SEASONED_NAPA_CABBAGE.get(), ModItems.KIMCHI.get(),
                JarFermentingRecipe.DEFAULT_PROCESSING_TIME);
        jarFermenting(output, "kkakdugi", ModItems.SEASONED_RADISH.get(), ModItems.KKAKDUGI.get(), 9600);
        // 김치찌개·김치볶음밥: FD 조리 냄비에서 끓여 그릇에 (FD 스튜처럼 200틱, 경험치 1).
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KIMCHI_JJIGAE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.KIMCHI.get(), 2)
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.KIMCHI.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/kimchi_jjigae"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KIMCHI_FRIED_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.KIMCHI.get())
                .addIngredient(RICE)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.KIMCHI.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/kimchi_fried_rice"));

        // 체리 파이: FD 사과 파이와 같은 틀 (밀 셋, 체리 셋, 설탕 둘, FD 파이 껍질). 조각 넷을 모아도 되고, 칼로 넷으로 자른다.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CHERRY_PIE.get())
                .pattern("###")
                .pattern("ccc")
                .pattern("xOx")
                .define('#', TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops/wheat")))
                .define('c', ModItems.CHERRY.get())
                .define('x', Items.SUGAR)
                .define('O', vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .unlockedBy("has_cherry", has(ModItems.CHERRY.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CHERRY_PIE.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.CHERRY_PIE_SLICE.get())
                .unlockedBy("has_cherry_pie_slice", has(ModItems.CHERRY_PIE_SLICE.get()))
                .save(output, FarmersElation.id("cherry_pie_from_slices"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.CHERRY_PIE.get()), Ingredient.of(KNIVES),
                        ModItems.CHERRY_PIE_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/cherry_pie"));
        // 영혼베리 파이: 체리 파이와 같은 틀에 영혼베리 셋, 영혼 설탕 둘.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.SOUL_BERRY_PIE.get())
                .pattern("###")
                .pattern("ccc")
                .pattern("xOx")
                .define('#', TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops/wheat")))
                .define('c', ModItems.SOUL_BERRY.get())
                .define('x', ModItems.SOUL_SUGAR.get())
                .define('O', vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .unlockedBy("has_soul_berry", has(ModItems.SOUL_BERRY.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.SOUL_BERRY_PIE.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.SOUL_BERRY_PIE_SLICE.get())
                .unlockedBy("has_soul_berry_pie_slice", has(ModItems.SOUL_BERRY_PIE_SLICE.get()))
                .save(output, FarmersElation.id("soul_berry_pie_from_slices"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.SOUL_BERRY_PIE.get()), Ingredient.of(KNIVES),
                        ModItems.SOUL_BERRY_PIE_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/soul_berry_pie"));
        // 진홍사과 파이: 체리 파이와 같은 틀에 진홍사과 셋, 설탕 둘.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CRIMSON_APPLE_PIE.get())
                .pattern("###")
                .pattern("ccc")
                .pattern("xOx")
                .define('#', TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops/wheat")))
                .define('c', ModItems.CRIMSON_APPLE.get())
                .define('x', Items.SUGAR)
                .define('O', vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .unlockedBy("has_crimson_apple", has(ModItems.CRIMSON_APPLE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.CRIMSON_APPLE_PIE.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.CRIMSON_APPLE_PIE_SLICE.get())
                .unlockedBy("has_crimson_apple_pie_slice", has(ModItems.CRIMSON_APPLE_PIE_SLICE.get()))
                .save(output, FarmersElation.id("crimson_apple_pie_from_slices"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.CRIMSON_APPLE_PIE.get()), Ingredient.of(KNIVES),
                        ModItems.CRIMSON_APPLE_PIE_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/crimson_apple_pie"));

        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.VOID_POTATO_SOUP.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.VOID_POTATO.get(), 2)
                .addIngredient(Tags.Items.DRINKS_MILK)
                .addIngredient(Items.POPPED_CHORUS_FRUIT)
                .unlockedByAnyIngredient(ModItems.VOID_POTATO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/void_potato_soup"));

        // 엔드 특산 요리 (설계 문서 7.5). 그릇 요리는 네더 특산 요리처럼 FD 조리 냄비에서 끓인다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.VOID_MUSHROOM_STEW.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.VOID_MUSHROOM.get(), 2)
                .addIngredient(ModItems.MOONLIGHT_CARROT.get())
                .unlockedByAnyIngredient(ModItems.VOID_MUSHROOM.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/void_mushroom_stew"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.GRAVITY_PUMPKIN_SOUP.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.GRAVITY_PUMPKIN_SLICE.get(), 2)
                .addIngredient(ModItems.VOID_POTATO.get())
                .addIngredient(Tags.Items.DRINKS_MILK)
                .unlockedByAnyIngredient(ModItems.GRAVITY_PUMPKIN_SLICE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/gravity_pumpkin_soup"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.ENDER_PEPPER_FRIED_RICE.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.VOID_RICE.get())
                .addIngredient(ModItems.ENDER_PEPPER.get())
                .addIngredient(ModItems.MOONLIGHT_CARROT.get())
                .addIngredient(Tags.Items.EGGS)
                .unlockedByAnyIngredient(ModItems.ENDER_PEPPER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/ender_pepper_fried_rice"));
        // 엔드 특선 정식: 엔드 작물 여섯을 한 냄비에.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.END_SPECIAL_MEAL.get(), 1, 200, 2.0F)
                .addIngredient(ModItems.VOID_RICE.get())
                .addIngredient(ModItems.VOID_POTATO.get())
                .addIngredient(ModItems.MOONLIGHT_CARROT.get())
                .addIngredient(ModItems.ENDER_PEPPER.get())
                .addIngredient(ModItems.GRAVITY_PUMPKIN_SLICE.get())
                .addIngredient(ModItems.VOID_MUSHROOM.get())
                .unlockedByAnyIngredient(ModItems.VOID_RICE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/end_special_meal"));
        // 남은 엔드 재료 요리: 코러스 토마토·엔더 향신료 파스타, 은하버섯·수정 소금 리조또, 수정연근·공허 식초 절임.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHORUS_TOMATO_PASTA.get(), 1, 200, 1.0F)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.CHORUS_TOMATO.get(), 2)
                .addIngredient(ModItems.ENDER_SPICE.get())
                .unlockedByAnyIngredient(ModItems.CHORUS_TOMATO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/chorus_tomato_pasta"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.GALAXY_MUSHROOM_RISOTTO.get(), 1, 200, 1.5F)
                .addIngredient(ModItems.VOID_RICE.get())
                .addIngredient(ModItems.GALAXY_MUSHROOM.get(), 2)
                .addIngredient(ModItems.CRYSTAL_SALT.get())
                .addIngredient(Tags.Items.DRINKS_MILK)
                .unlockedByAnyIngredient(ModItems.GALAXY_MUSHROOM.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/galaxy_mushroom_risotto"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CRYSTAL_LOTUS_PICKLE.get(), 2)
                .requires(ModItems.CRYSTAL_LOTUS_ROOT.get(), 2)
                .requires(ModItems.VOID_VINEGAR.get())
                .requires(ModItems.CRYSTAL_SALT.get())
                .unlockedBy("has_void_vinegar", has(ModItems.VOID_VINEGAR.get()))
                .save(output);
        // 코러스 과일 샐러드: 뒤틀린 채소 샐러드처럼 그릇에 담는 무형 제작.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHORUS_FRUIT_SALAD.get())
                .requires(Items.CHORUS_FRUIT)
                .requires(ModItems.VOID_APPLE.get())
                .requires(ModItems.STARLIGHT_MELON_SLICE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_void_apple", has(ModItems.VOID_APPLE.get()))
                .save(output);
        // 공허 감자튀김: 튀김솥에 공허감자 하나 (감자튀김은 감자 조각 둘, 곧 감자 하나).
        output.accept(FarmersElation.id("frying/void_potato_fries"),
                new FryingRecipe(SizedIngredient.of(ModItems.VOID_POTATO.get(), 1),
                        new ItemStack(ModItems.VOID_POTATO_FRIES.get()), FryingRecipe.DEFAULT_PROCESSING_TIME,
                        FryingRecipe.DEFAULT_OIL),
                null);
        // 별빛 크루아상: 반죽에 버터와 별빛 밀가루를 접어 둘, 화덕에 굽는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_STARLIGHT_CROISSANT.get(), 2)
                .requires(WHEAT_DOUGH)
                .requires(ModItems.BUTTER.get())
                .requires(ModItems.STARLIGHT_FLOUR.get())
                .unlockedBy("has_starlight_flour", has(ModItems.STARLIGHT_FLOUR.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/starlight_croissant"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_STARLIGHT_CROISSANT.get()),
                        new ItemStack(ModItems.STARLIGHT_CROISSANT.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        // 별빛 베리 파이: 체리 파이와 같은 틀에 별빛딸기 셋, 공허 설탕 둘.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.STARLIGHT_BERRY_PIE.get())
                .pattern("###")
                .pattern("ccc")
                .pattern("xOx")
                .define('#', TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops/wheat")))
                .define('c', ModItems.STARLIGHT_STRAWBERRY.get())
                .define('x', ModItems.VOID_SUGAR.get())
                .define('O', vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .unlockedBy("has_starlight_strawberry", has(ModItems.STARLIGHT_STRAWBERRY.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.STARLIGHT_BERRY_PIE.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.STARLIGHT_BERRY_PIE_SLICE.get())
                .unlockedBy("has_starlight_berry_pie_slice", has(ModItems.STARLIGHT_BERRY_PIE_SLICE.get()))
                .save(output, FarmersElation.id("starlight_berry_pie_from_slices"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.STARLIGHT_BERRY_PIE.get()), Ingredient.of(KNIVES),
                        ModItems.STARLIGHT_BERRY_PIE_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/starlight_berry_pie"));
        // 은하 케이크: 바닐라 케이크 틀 (우유 셋 -> 별빛 크림 셋, 설탕 둘 -> 공허 설탕 둘, 달걀, 밀 셋 -> 별빛 밀가루 셋).
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.GALAXY_CAKE.get())
                .pattern("CCC")
                .pattern("SES")
                .pattern("FFF")
                .define('C', ModItems.STARLIGHT_CREAM.get())
                .define('S', ModItems.VOID_SUGAR.get())
                .define('E', Tags.Items.EGGS)
                .define('F', ModItems.STARLIGHT_FLOUR.get())
                .unlockedBy("has_starlight_cream", has(ModItems.STARLIGHT_CREAM.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.GALAXY_CAKE.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.GALAXY_CAKE_SLICE.get())
                .unlockedBy("has_galaxy_cake_slice", has(ModItems.GALAXY_CAKE_SLICE.get()))
                .save(output, FarmersElation.id("galaxy_cake_from_slices"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.GALAXY_CAKE.get()), Ingredient.of(KNIVES),
                        ModItems.GALAXY_CAKE_SLICE.get(), 4)
                .build(output, FarmersElation.id("cutting/galaxy_cake"));
        // 드래곤베리 타르트: FD 파이 껍질에 드래곤베리 둘과 공허 설탕.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DRAGON_BERRY_TART.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .requires(ModItems.DRAGON_BERRY.get(), 2)
                .requires(ModItems.VOID_SUGAR.get())
                .unlockedBy("has_dragon_berry", has(ModItems.DRAGON_BERRY.get()))
                .save(output);
        // 아이스크림: 그릇에 별빛 크림, 과일, 얼음.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.STARLIGHT_ICE_CREAM.get())
                .requires(ModItems.STARLIGHT_CREAM.get())
                .requires(ModItems.STARLIGHT_STRAWBERRY.get())
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_starlight_cream", has(ModItems.STARLIGHT_CREAM.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.VOID_ICE_CREAM.get())
                .requires(ModItems.STARLIGHT_CREAM.get())
                .requires(ModItems.VOID_BERRY.get())
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_starlight_cream", has(ModItems.STARLIGHT_CREAM.get()))
                .save(output);
        // 코러스 젤리: 코러스 시럽(병이 남는다), 튀긴 코러스 열매, 공허 설탕으로 둘.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHORUS_JELLY.get(), 2)
                .requires(ModItems.CHORUS_SYRUP.get())
                .requires(Items.POPPED_CHORUS_FRUIT)
                .requires(ModItems.VOID_SUGAR.get())
                .unlockedBy("has_chorus_syrup", has(ModItems.CHORUS_SYRUP.get()))
                .save(output);

        // 재 퇴비: FD 유기 퇴비(흙, 썩은 살점, 짚, 뼛가루 아홉 칸)의 네더판. 영혼 흙에 숯·네더 사마귀·뼛가루를 섞는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ASH_COMPOST.get())
                .requires(Items.SOUL_SOIL)
                .requires(Items.CHARCOAL, 2)
                .requires(Items.NETHER_WART, 2)
                .requires(Items.BONE_MEAL, 4)
                .unlockedBy("has_nether_wart", has(Items.NETHER_WART))
                .save(output);

        // 차원 비료: 그 차원 재료 하나와 뼛가루 하나로 둘 (네더는 블레이즈 가루, 엔드는 엔더 진주).
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MAGMA_FERTILIZER.get(), 2)
                .requires(Items.BLAZE_POWDER)
                .requires(Items.BONE_MEAL)
                .unlockedBy("has_blaze_powder", has(Items.BLAZE_POWDER))
                .save(output);
        // 영혼 비료: 영혼 모래 하나와 뼛가루 하나로 둘. 영혼 계열 작물에만 듣는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SOUL_FERTILIZER.get(), 2)
                .requires(Items.SOUL_SAND)
                .requires(Items.BONE_MEAL)
                .unlockedBy("has_soul_sand", has(Items.SOUL_SAND))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.VOID_FERTILIZER.get(), 2)
                .requires(Items.ENDER_PEARL)
                .requires(Items.BONE_MEAL)
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(output);
        // 별빛 비료: 공허 비료 둘에 발광석 가루 하나로 둘. 공허 비료 두 번만큼 키운다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.STARLIGHT_FERTILIZER.get(), 2)
                .requires(ModItems.VOID_FERTILIZER.get(), 2)
                .requires(Items.GLOWSTONE_DUST)
                .unlockedBy("has_void_fertilizer", has(ModItems.VOID_FERTILIZER.get()))
                .save(output);
        // 코러스 퇴비: 재 퇴비의 엔드판. 엔드 돌에 튀긴 코러스 열매·코러스 열매·뼛가루를 섞는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CHORUS_COMPOST.get())
                .requires(Items.END_STONE)
                .requires(Items.POPPED_CHORUS_FRUIT, 2)
                .requires(Items.CHORUS_FRUIT, 2)
                .requires(Items.BONE_MEAL, 4)
                .unlockedBy("has_chorus_fruit", has(Items.CHORUS_FRUIT))
                .save(output);
        // 별빛 등불: 바닐라 등불처럼 철 조각 여덟 칸 가운데에 엔드 막대.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.STARLIGHT_LANTERN.get())
                .pattern("NNN")
                .pattern("NEN")
                .pattern("NNN")
                .define('N', Items.IRON_NUGGET)
                .define('E', Items.END_ROD)
                .unlockedBy("has_end_rod", has(Items.END_ROD))
                .save(output);

        // 구운 공허감자: 바닐라 감자처럼 화로·훈연기·모닥불에서 (경험치·시간도 같다).
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.VOID_POTATO.get()), RecipeCategory.FOOD,
                        ModItems.BAKED_VOID_POTATO.get(), 0.35F, 200)
                .unlockedBy("has_void_potato", has(ModItems.VOID_POTATO.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.VOID_POTATO.get()), RecipeCategory.FOOD,
                        ModItems.BAKED_VOID_POTATO.get(), 0.35F, 100)
                .unlockedBy("has_void_potato", has(ModItems.VOID_POTATO.get()))
                .save(output, FarmersElation.id("baked_void_potato_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.VOID_POTATO.get()), RecipeCategory.FOOD,
                        ModItems.BAKED_VOID_POTATO.get(), 0.35F, 600)
                .unlockedBy("has_void_potato", has(ModItems.VOID_POTATO.get()))
                .save(output, FarmersElation.id("baked_void_potato_from_campfire_cooking"));

        // 엔드 에너지 결정: 모델 모양 그대로 위에서부터 수정(튀긴 코러스 열매 셋), 단(퍼퍼 블록), 받침(엔드 돌 벽돌 셋).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.END_ENERGY_CRYSTAL.get())
                .pattern(" C ")
                .pattern("CPC")
                .pattern("BBB")
                .define('C', Items.POPPED_CHORUS_FRUIT)
                .define('P', Items.PURPUR_BLOCK)
                .define('B', Items.END_STONE_BRICKS)
                .unlockedBy("has_popped_chorus_fruit", has(Items.POPPED_CHORUS_FRUIT))
                .save(output);

        // 용암 관개로: 가마솥처럼 윤나는 흑암 벽돌 다섯으로 수로 둘 (밭에 길게 놓으니 둘씩).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LAVA_IRRIGATION_CHANNEL.get(), 2)
                .pattern("B B")
                .pattern("BBB")
                .define('B', Items.POLISHED_BLACKSTONE_BRICKS)
                .unlockedBy("has_polished_blackstone_bricks", has(Items.POLISHED_BLACKSTONE_BRICKS))
                .save(output);

        // 건조대: 모델 모양 그대로 위에서부터 그물(실 셋), 틀(막대 셋), 다리(막대 둘).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DRYING_RACK.get())
                .pattern("SSS")
                .pattern("|||")
                .pattern("| |")
                .define('S', Items.STRING)
                .define('|', Items.STICK)
                .unlockedBy("has_string", has(Items.STRING))
                .save(output);

        // 압착기: 모델 모양 그대로 위에서부터 손잡이(막대)와 쇠 나사(철 주괴), 기둥(판자) 사이의 통(나무통),
        // 받침 쟁반(나무 반 블록). 과일을 처음 얻으면 알려 준다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FOOD_PRESS.get())
                .pattern("|I|")
                .pattern("PBP")
                .pattern("SSS")
                .define('|', Items.STICK)
                .define('I', Items.IRON_INGOT)
                .define('P', ItemTags.PLANKS)
                .define('B', Items.BARREL)
                .define('S', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_apple", has(Items.APPLE))
                .unlockedBy("has_orange", has(ModItems.ORANGE.get()))
                .unlockedBy("has_barrel", has(Items.BARREL))
                .save(output);

        // 튀김솥: 모델 모양 그대로 위에 튀김 바구니(철창), 아래에 쇠솥(철 주괴 ㄷ자). 감자나 식용유를 처음 얻으면 알려 준다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DEEP_FRYER.get())
                .pattern(" B ")
                .pattern("I I")
                .pattern("III")
                .define('B', Items.IRON_BARS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_potato", has(Items.POTATO))
                .unlockedBy("has_olive_oil", has(ModItems.OLIVE_OIL.get()))
                .save(output);

        // 발효통: 모델 모양 그대로 나무 통에 쇠테 두 줄. 포도 주스를 처음 얻으면 알려 준다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FERMENTATION_VAT.get())
                .pattern("P P")
                .pattern("I I")
                .pattern("PPP")
                .define('P', ItemTags.PLANKS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_grape_juice", has(ModItems.GRAPE_JUICE.get()))
                .save(output);

        // 오크 숙성통: 참나무 판자 통에 쇠테. 가운데가 빈 통 모양이라 바닐라 통(판자+반 블록)과 겹치지 않는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.OAK_AGING_BARREL.get())
                .pattern("PPP")
                .pattern("I I")
                .pattern("PPP")
                .define('P', Items.OAK_PLANKS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_young_wine", has(ModItems.YOUNG_WINE.get()))
                .save(output);
        // 자작나무 숙성통: 오크 숙성통과 같은 모양에 자작나무 판자.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BIRCH_AGING_BARREL.get())
                .pattern("PPP")
                .pattern("I I")
                .pattern("PPP")
                .define('P', Items.BIRCH_PLANKS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_young_wine", has(ModItems.YOUNG_WINE.get()))
                .save(output);
        // 짙은 참나무 숙성통: 같은 모양에 짙은 참나무 판자.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DARK_OAK_AGING_BARREL.get())
                .pattern("PPP")
                .pattern("I I")
                .pattern("PPP")
                .define('P', Items.DARK_OAK_PLANKS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_young_wine", has(ModItems.YOUNG_WINE.get()))
                .save(output);
        // 진홍빛 숙성통: 같은 모양에 진홍빛 판자, 테가 금이라 철 대신 금 주괴.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRIMSON_AGING_BARREL.get())
                .pattern("PPP")
                .pattern("G G")
                .pattern("PPP")
                .define('P', Items.CRIMSON_PLANKS)
                .define('G', Items.GOLD_INGOT)
                .unlockedBy("has_young_wine", has(ModItems.YOUNG_WINE.get()))
                .save(output);
        // 뒤틀린 숙성통: 같은 모양에 뒤틀린 판자, 짙은 테는 철 주괴 (네더라이트 주괴는 너무 귀하다).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WARPED_AGING_BARREL.get())
                .pattern("PPP")
                .pattern("I I")
                .pattern("PPP")
                .define('P', Items.WARPED_PLANKS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_young_wine", has(ModItems.YOUNG_WINE.get()))
                .save(output);
        // 수정나무 숙성통: 같은 모양에 수정나무 판자, 은빛 테는 철 주괴.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CRYSTAL_AGING_BARREL.get())
                .pattern("PPP")
                .pattern("I I")
                .pattern("PPP")
                .define('P', ModItems.CRYSTAL_PLANKS.get())
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_young_wine", has(ModItems.YOUNG_WINE.get()))
                .save(output);

        // 병입기: 모델 모양 그대로 위에 쇠 팔(철 주괴), 가운데 쇠기둥과 레버(막대), 아래 나무 받침판(반 블록).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BOTTLING_STATION.get())
                .pattern("II ")
                .pattern("IS ")
                .pattern("PPP")
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .define('P', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_aged_wine", has(ModItems.AGED_WINE.get()))
                .save(output);
        // 효모 배양통: 테라코타로 빚은 단지(U자) 위에 나무 반 블록 뚜껑. 모델 모양 그대로다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.YEAST_CULTIVATOR.get())
                .pattern(" S ")
                .pattern("T T")
                .pattern("TTT")
                .define('S', ItemTags.WOODEN_SLABS)
                .define('T', Items.TERRACOTTA)
                .unlockedBy("has_yeast", has(ModItems.YEAST.get()))
                .unlockedBy("has_terracotta", has(Items.TERRACOTTA))
                .save(output);
        // 비료 살포기: 위가 열린 판자 통, 가운데 쇠 주괴(깔때기와 원판), 막대기 다리 둘.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FERTILIZER_SPREADER.get())
                .pattern("P P")
                .pattern("PIP")
                .pattern("S S")
                .define('P', ItemTags.PLANKS)
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_bone_meal", has(Items.BONE_MEAL))
                .save(output);
        // 관개 수로: 용암 관개로와 같은 모양, 벽돌로. 밭을 따라 길게 놓으니 넷씩 나온다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.IRRIGATION_CHANNEL.get(), 4)
                .pattern("B B")
                .pattern("BBB")
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(output);
        // 퇴비 상자: 판자 상자 바닥에 짚을 깐다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COMPOST_BIN.get())
                .pattern("P P")
                .pattern("PSP")
                .pattern("PPP")
                .define('P', ItemTags.PLANKS)
                .define('S', vectorwing.farmersdelight.common.registry.ModItems.STRAW.get())
                .unlockedBy("has_straw", has(vectorwing.farmersdelight.common.registry.ModItems.STRAW.get()))
                .save(output);
        // 스프링클러: 구리 노즐 둘과 쇠 대롱 머리, 구리 기둥.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SPRINKLER.get())
                .pattern("CIC")
                .pattern(" C ")
                .pattern(" C ")
                .define('C', Items.COPPER_INGOT)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_copper", has(Items.COPPER_INGOT))
                .save(output);
        // 허수아비: 조각한 호박 머리, 건초 몸통, 막대기 팔과 다리.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCARECROW.get())
                .pattern(" P ")
                .pattern("SHS")
                .pattern(" S ")
                .define('P', Items.CARVED_PUMPKIN)
                .define('H', Items.HAY_BLOCK)
                .define('S', Items.STICK)
                .unlockedBy("has_carved_pumpkin", has(Items.CARVED_PUMPKIN))
                .unlockedBy("has_hay", has(Items.HAY_BLOCK))
                .save(output);
        // 종자 주머니: FD 캔버스 셋을 실로 여민다.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SEED_POUCH.get())
                .pattern(" T ")
                .pattern("C C")
                .pattern(" C ")
                .define('T', Items.STRING)
                .define('C', vectorwing.farmersdelight.common.registry.ModItems.CANVAS.get())
                .unlockedBy("has_canvas", has(vectorwing.farmersdelight.common.registry.ModItems.CANVAS.get()))
                .save(output);
        // 비료 주머니: 종자 주머니 한가운데에 뼈를 넣는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FERTILIZER_POUCH.get())
                .pattern(" T ")
                .pattern("CBC")
                .pattern(" C ")
                .define('T', Items.STRING)
                .define('B', Items.BONE)
                .define('C', vectorwing.farmersdelight.common.registry.ModItems.CANVAS.get())
                .unlockedBy("has_canvas", has(vectorwing.farmersdelight.common.registry.ModItems.CANVAS.get()))
                .save(output);
        // 농산물 상자·곡물 자루: FD 상자처럼 농산물 아홉 개로 짜고, 다시 아홉 개로 푼다.
        for (StorageBlockSet set : StorageBlockSet.ALL) {
            Item produce = set.produce().get();
            Block block = set.block().get();
            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, block)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .define('#', produce)
                    .unlockedBy("has_" + set.produceName(), has(produce))
                    .save(output);
            ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, produce, 9)
                    .requires(block)
                    .unlockedBy("has_" + BuiltInRegistries.BLOCK.getKey(block).getPath(), has(block))
                    .save(output, FarmersElation.id(set.produceName() + "_from_" + (set.crate() ? "crate" : "bag")));
        }
        // 사막 작물 장식: 실에 대추야자 여섯을 묶은 송이, 실에 말린 무화과 셋을 꿴 줄. 다시 풀면 과일만 돌아온다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.DATE_BUNCH.get())
                .requires(Items.STRING)
                .requires(ModItems.DATE.get(), 6)
                .unlockedBy("has_date", has(ModItems.DATE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DATE.get(), 6)
                .requires(ModItems.DATE_BUNCH.get())
                .unlockedBy("has_date_bunch", has(ModItems.DATE_BUNCH.get()))
                .save(output, FarmersElation.id("date_from_bunch"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.DRIED_FIG_STRING.get(), 2)
                .pattern("S")
                .pattern("F")
                .pattern("F")
                .define('S', Items.STRING)
                .define('F', ModItems.DRIED_FIG.get())
                .unlockedBy("has_dried_fig", has(ModItems.DRIED_FIG.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DRIED_FIG.get())
                .requires(ModItems.DRIED_FIG_STRING.get())
                .unlockedBy("has_dried_fig_string", has(ModItems.DRIED_FIG_STRING.get()))
                .save(output, FarmersElation.id("dried_fig_from_string"));
        // 오버월드 작물 장식: 무화과 줄처럼 꿴 마늘 타래와 고추 줄, 실에 옥수수 셋을 묶은 다발. 다시 풀면 작물만 돌아온다.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.GARLIC_BRAID.get(), 2)
                .pattern("S")
                .pattern("P")
                .pattern("P")
                .define('S', Items.STRING)
                .define('P', ModItems.GARLIC.get())
                .unlockedBy("has_garlic", has(ModItems.GARLIC.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.GARLIC.get())
                .requires(ModItems.GARLIC_BRAID.get())
                .unlockedBy("has_garlic_braid", has(ModItems.GARLIC_BRAID.get()))
                .save(output, FarmersElation.id("garlic_from_braid"));
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.CHILI_PEPPER_STRING.get(), 2)
                .pattern("S")
                .pattern("P")
                .pattern("P")
                .define('S', Items.STRING)
                .define('P', ModItems.CHILI_PEPPER.get())
                .unlockedBy("has_chili_pepper", has(ModItems.CHILI_PEPPER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHILI_PEPPER.get())
                .requires(ModItems.CHILI_PEPPER_STRING.get())
                .unlockedBy("has_chili_pepper_string", has(ModItems.CHILI_PEPPER_STRING.get()))
                .save(output, FarmersElation.id("chili_pepper_from_string"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModItems.CORN_BUNCH.get())
                .requires(Items.STRING)
                .requires(ModItems.CORN.get(), 3)
                .unlockedBy("has_corn", has(ModItems.CORN.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CORN.get(), 3)
                .requires(ModItems.CORN_BUNCH.get())
                .unlockedBy("has_corn_bunch", has(ModItems.CORN_BUNCH.get()))
                .save(output, FarmersElation.id("corn_from_bunch"));
        produceBunch(output, ModItems.HOPS.get(), ModItems.DRIED_HOPS_BUNCH.get());
        // 네더·엔드 작물 장식: 오버월드 장식과 같은 비율로 묶고 푼다.
        produceString(output, ModItems.FLAME_PEPPER.get(), ModItems.FLAME_PEPPER_STRING.get());
        produceString(output, ModItems.BLUE_FLAME_PEPPER.get(), ModItems.BLUE_FLAME_PEPPER_STRING.get());
        produceString(output, ModItems.ENDER_PEPPER.get(), ModItems.ENDER_PEPPER_STRING.get());
        produceString(output, ModItems.GALAXY_MUSHROOM.get(), ModItems.GALAXY_MUSHROOM_STRING.get());
        produceBunch(output, ModItems.ASH_WHEAT.get(), ModItems.ASH_WHEAT_BUNCH.get());
        produceBunch(output, ModItems.STARLIGHT_WHEAT.get(), ModItems.STARLIGHT_WHEAT_BUNCH.get());
        // 과일 수확기: 막대기 둘이 긴 자루, 실 둘이 바구니, 철 주괴가 갈퀴 (오른쪽 위로 뻗는다).
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FRUIT_PICKER.get())
                .pattern(" TI")
                .pattern(" ST")
                .pattern("S  ")
                .define('T', Items.STRING)
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_orange", has(ModItems.ORANGE.get()))
                .save(output);
        // 낫: 재료 셋이 오른쪽 위로 휜 날, 막대기 하나가 자루 ("_MM/__M/_S_"). 네더라이트 낫은 다이아몬드 낫을 강화한다.
        sickle(output, ModItems.IRON_SICKLE.get(), Items.IRON_INGOT);
        sickle(output, ModItems.GOLDEN_SICKLE.get(), Items.GOLD_INGOT);
        sickle(output, ModItems.DIAMOND_SICKLE.get(), Items.DIAMOND);
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ModItems.DIAMOND_SICKLE.get()), Ingredient.of(Items.NETHERITE_INGOT),
                        RecipeCategory.TOOLS, ModItems.NETHERITE_SICKLE.get())
                .unlocks("has_netherite_ingot", has(Items.NETHERITE_INGOT))
                .save(output, FarmersElation.id("netherite_sickle_smithing"));
        // 포도 수확 가위: 바닐라 가위(대각선 철 주괴 둘)와 달리 철 주괴 둘을 나란히 날로, 아래에 막대기 손잡이 둘.
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.PRUNING_SHEARS.get())
                .pattern("II")
                .pattern("SS")
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .unlockedBy("has_red_grape", has(ModItems.RED_GRAPE.get()))
                .save(output);
        // 포도 바구니: 막대기로 엮은 낮은 바구니 (사다리 "S S/SSS/S S"와 다른 모양).
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRAPE_BASKET.get())
                .pattern("S S")
                .pattern("S S")
                .pattern("SSS")
                .define('S', Items.STICK)
                .unlockedBy("has_red_grape", has(ModItems.RED_GRAPE.get()))
                .save(output);
        // 농산물 바구니: 막대기 셋으로 둥근 손잡이, 짚 셋으로 엮은 바닥.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PRODUCE_BASKET.get())
                .pattern(" S ")
                .pattern("S S")
                .pattern("WWW")
                .define('S', Items.STICK)
                .define('W', vectorwing.farmersdelight.common.registry.ModItems.STRAW.get())
                .unlockedBy("has_straw", has(vectorwing.farmersdelight.common.registry.ModItems.STRAW.get()))
                .save(output);
        // 대형 화분: 테라코타 다섯에 흙을 담는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.LARGE_POT.get())
                .pattern("TDT")
                .pattern("TTT")
                .define('T', Items.TERRACOTTA)
                .define('D', ItemTags.DIRT)
                .unlockedBy("has_terracotta", has(Items.TERRACOTTA))
                .save(output);
        // 묘목 화분: 벽돌 다섯에 흙을 담는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SAPLING_POT.get())
                .pattern("BDB")
                .pattern("BBB")
                .define('B', Items.BRICK)
                .define('D', ItemTags.DIRT)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(output);
        // 와인 냉각통: 철 주괴로 양동이(U자 두 줄 + 바닥), 맨 위 양옆에 철 조각 손잡이. 가마솥(맨 위가 철 주괴)과 다르다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WINE_COOLER.get())
                .pattern("N N")
                .pattern("I I")
                .pattern("III")
                .define('N', Items.IRON_NUGGET)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_bottled_wine", has(ModItems.BOTTLED_WINE.get()))
                .save(output);
        // 와인잔: 유리 셋으로 잔(V자), 가운데 아래 유리판 받침. 바닐라 유리병(V자 두 줄)과 줄 수가 달라 겹치지 않는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.WINE_GLASS.get(), 2)
                .pattern("G G")
                .pattern(" G ")
                .pattern(" P ")
                .define('G', Items.GLASS)
                .define('P', Items.GLASS_PANE)
                .unlockedBy("has_bottled_wine", has(ModItems.BOTTLED_WINE.get()))
                .unlockedBy("has_aged_wine", has(ModItems.AGED_WINE.get()))
                .save(output);
        // 맥주잔: 유리 넷으로 통, 오른쪽에 철 조각 둘로 손잡이.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.BEER_MUG.get(), 2)
                .pattern("GGN")
                .pattern("GGN")
                .define('G', Items.GLASS)
                .define('N', Items.IRON_NUGGET)
                .unlockedBy("has_mug_drink", has(me.moonscenty.farmerselation.block.entity.BeerMugBlockEntity.MUG_DRINKS))
                .save(output);
        // 서빙 접시: 벽돌 셋을 빚고 하얀 유약을 바른다.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SERVING_PLATE.get(), 2)
                .pattern(" W ")
                .pattern("BBB")
                .define('W', Tags.Items.DYES_WHITE)
                .define('B', Items.BRICK)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(output);
        // 조미료 선반: 나무 반 블록 두 줄 사이에 막대 기둥 둘과 유리병.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.SEASONING_SHELF.get())
                .pattern("HHH")
                .pattern("SBS")
                .pattern("HHH")
                .define('H', ItemTags.WOODEN_SLABS)
                .define('S', Items.STICK)
                .define('B', Items.GLASS_BOTTLE)
                .unlockedBy("has_seasoning", has(me.moonscenty.farmerselation.block.entity.SeasoningShelfBlockEntity.SEASONINGS))
                .save(output);
        // 와인 보관대: 네 귀퉁이 판자, 가운데 열십자로 막대 넷 (칸막이). 가운데는 비운다.
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModItems.WINE_RACK.get())
                .pattern("PSP")
                .pattern("S S")
                .pattern("PSP")
                .define('P', ItemTags.PLANKS)
                .define('S', Items.STICK)
                .unlockedBy("has_bottled_wine", has(ModItems.BOTTLED_WINE.get()))
                .save(output);
        // 빈 와인병: 유리 넷(마름모)으로 목 긴 병 셋. 바닐라 유리병(유리 셋, V자)과 모양이 겹치지 않는다.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EMPTY_WINE_BOTTLE.get(), 3)
                .pattern(" G ")
                .pattern("G G")
                .pattern(" G ")
                .define('G', Items.GLASS)
                .unlockedBy("has_glass", has(Items.GLASS))
                .save(output);
        // 코르크: FD 나무껍질 하나로 넷. 도마에서 칼로 깎아도 된다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CORK.get(), 4)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.TREE_BARK.get())
                .unlockedBy("has_tree_bark", has(vectorwing.farmersdelight.common.registry.ModItems.TREE_BARK.get()))
                .save(output);
        CuttingBoardRecipeBuilder.cuttingRecipe(
                        Ingredient.of(vectorwing.farmersdelight.common.registry.ModItems.TREE_BARK.get()),
                        Ingredient.of(KNIVES), ModItems.CORK.get(), 4)
                .build(output, FarmersElation.id("cutting/cork"));

        // 설계 문서 3.4: 화덕 - 빵 반죽 -> 빵. 화로 레시피는 재료가 1개라 반죽 1개 -> 빵 1개로 같은 비율이다.
        // FD 밀가루 반죽 태그를 받아 다른 모드의 밀 반죽도 구울 수 있다. 경험치는 바닐라 음식 굽기와 같다.
        output.accept(FarmersElation.id("baking/bread"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(WHEAT_DOUGH), new ItemStack(Items.BREAD),
                        0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);

        // 찜기: 한 번에 물 1을 쓴다. 감자는 바닐라 구운 감자로 대신해 2개씩 찐다.
        output.accept(FarmersElation.id("steaming/baked_potato"),
                new SteamingRecipe(SizedIngredient.of(Items.POTATO, 2), new ItemStack(Items.BAKED_POTATO, 2),
                        SteamingRecipe.DEFAULT_PROCESSING_TIME),
                null);
        // 설계 문서 3.2 찜기: 만두, 찐빵. 찜기는 재료 한 가지만 받으므로 만두는 제작대에서 먼저 빚는다.
        // 만두피는 FD 밀가루 반죽, 소는 날고기(FD 태그: 닭·돼지·소·양) 또는 양배추. 반죽 하나로 둘을 빚는다.
        dumpling(output, "raw_dumpling", RAW_MEAT, "raw_meat");
        dumpling(output, "raw_dumpling_from_cabbage", CABBAGES, "cabbage");
        steaming(output, "steamed_dumpling", SizedIngredient.of(ModItems.RAW_DUMPLING.get(), 2),
                new ItemStack(ModItems.STEAMED_DUMPLING.get(), 2));
        steaming(output, "steamed_bun", SizedIngredient.of(WHEAT_DOUGH, 1), new ItemStack(ModItems.STEAMED_BUN.get()));
        steaming(output, "steamed_corn", SizedIngredient.of(ModItems.CORN.get(), 1),
                new ItemStack(ModItems.STEAMED_CORN.get()));
        steaming(output, "rice_cake", SizedIngredient.of(RICE, 2), new ItemStack(ModItems.RICE_CAKE.get()));

        // 건조대: 설계 문서 3.4 포도 → 건포도, 3.2 육포. 반나절(12000틱) 비를 맞지 않으면 마른다.
        // 건포도는 어느 품종을 말려도 같다. 육포는 소·돼지·양·토끼 날고기 한 덩이로 하나.
        drying(output, "raisins", Ingredient.of(GrapeBasketBlockEntity.GRAPES), ModItems.RAISINS.get(),
                DryingRecipe.DEFAULT_PROCESSING_TIME);
        drying(output, "jerky", Ingredient.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.RABBIT),
                ModItems.JERKY.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        // 다시마는 얇아 빨리 마른다 (화로의 열 배쯤 걸린다).
        drying(output, "dried_infernal_date", Ingredient.of(ModItems.INFERNAL_DATE.get()), ModItems.DRIED_INFERNAL_DATE.get(),
                DryingRecipe.DEFAULT_PROCESSING_TIME);
        drying(output, "dried_kelp", Ingredient.of(Items.KELP), Items.DRIED_KELP, 2000);

        // 절구: 설계 문서 10장의 조미료 - 고추를 빻아 고춧가루. 4번 빻는다.
        output.accept(FarmersElation.id("grinding/chili_powder"),
                new GrindingRecipe(SizedIngredient.of(ModItems.CHILI_PEPPER.get(), 1),
                        new ItemStack(ModItems.CHILI_POWDER.get(), 2), GrindingRecipe.DEFAULT_POUNDS),
                null);
        // 설계 문서 6.4: 화염고추를 빻아 화염고춧가루. 고추와 같다.
        output.accept(FarmersElation.id("grinding/flame_chili_powder"),
                new GrindingRecipe(SizedIngredient.of(ModItems.FLAME_PEPPER.get(), 1),
                        new ItemStack(ModItems.FLAME_CHILI_POWDER.get(), 2), GrindingRecipe.DEFAULT_POUNDS),
                null);
        // 설계 문서 6.4: 영혼베리를 빻아 영혼 설탕.
        output.accept(FarmersElation.id("grinding/soul_sugar"),
                new GrindingRecipe(SizedIngredient.of(ModItems.SOUL_BERRY.get(), 1),
                        new ItemStack(ModItems.SOUL_SUGAR.get(), 1), GrindingRecipe.DEFAULT_POUNDS),
                null);
        // 설계 문서 6.4: 청염고추를 빻아 청염고춧가루.
        output.accept(FarmersElation.id("grinding/blue_flame_chili_powder"),
                new GrindingRecipe(SizedIngredient.of(ModItems.BLUE_FLAME_PEPPER.get(), 1),
                        new ItemStack(ModItems.BLUE_FLAME_CHILI_POWDER.get(), 2), GrindingRecipe.DEFAULT_POUNDS),
                null);
        // 설계 문서 7.4: 공허베리를 빻아 공허 설탕 (영혼 설탕과 같다).
        output.accept(FarmersElation.id("grinding/void_sugar"),
                new GrindingRecipe(SizedIngredient.of(ModItems.VOID_BERRY.get(), 1),
                        new ItemStack(ModItems.VOID_SUGAR.get(), 1), GrindingRecipe.DEFAULT_POUNDS),
                null);

        // 압착기: 설계 문서 8장(과일 → 압착 → 주스). 과일 둘을 유리병 하나에 받는다. 손잡이 한 바퀴(4번).
        pressing(output, "orange_juice", ModItems.ORANGE.get(), ModItems.ORANGE_JUICE.get());
        pressing(output, "apple_juice", Items.APPLE, ModItems.APPLE_JUICE.get());
        pressing(output, "lemon_juice", ModItems.LEMON.get(), ModItems.LEMON_JUICE.get());
        pressing(output, "peach_juice", ModItems.PEACH.get(), ModItems.PEACH_JUICE.get());
        pressing(output, "pear_juice", ModItems.PEAR.get(), ModItems.PEAR_JUICE.get());
        // 베리 주스: 즙을 낼 수 있는 베리 태그로 받는다. 과즙이 따로 있는 드래곤베리는 들지 않는다.
        output.accept(FarmersElation.id("pressing/berry_juice"),
                new PressingRecipe(SizedIngredient.of(ModItemTagsProvider.JUICE_BERRIES, 2), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(ModItems.BERRY_JUICE.get()), PressingRecipe.DEFAULT_TURNS),
                null);
        pressing(output, "lava_melon_juice", ModItems.LAVA_MELON_SLICE.get(), ModItems.LAVA_MELON_JUICE.get());
        pressing(output, "dragon_juice", ModItems.DRAGON_BERRY.get(), ModItems.DRAGON_JUICE.get());
        // 포도즙: 품종마다 레시피 하나, 결과에 품종을 담는다 (설계 문서 5.4). 다른 과일처럼 2개를 짠다.
        for (var vine : ModBlocks.GRAPE_VINES) {
            Item grape = vine.get().getGrape().asItem();
            output.accept(FarmersElation.id("pressing/" + BuiltInRegistries.ITEM.getKey(grape).getPath() + "_juice"),
                    new PressingRecipe(SizedIngredient.of(grape, 2), Ingredient.of(Items.GLASS_BOTTLE),
                            GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), grape), PressingRecipe.DEFAULT_TURNS),
                    null);
        }
        // 설계 문서 5.4: 발효통 - 포도 주스 + 효모 -> 미숙성 와인. 품종은 레시피가 주스에서 와인으로 옮긴다.
        output.accept(FarmersElation.id("fermenting/young_wine"),
                new FermentingRecipe(Ingredient.of(ModItems.GRAPE_JUICE.get()), Ingredient.of(ModItems.YEAST.get(), ModItems.SOUL_YEAST.get(), ModItems.VOID_YEAST.get()),
                        new ItemStack(ModItems.YOUNG_WINE.get()), FermentingRecipe.DEFAULT_PROCESSING_TIME),
                null);
        // 드래곤 와인 (설계 문서 7.5): 드래곤베리 과즙을 공허 효모로만 띄운다. 품종 자리에 드래곤베리가 담긴 미숙성 와인이
        // 되고, 그 뒤 숙성·병입은 포도 와인과 같다. 귀한 술이라 포도 와인보다 두 배 오래 걸린다.
        output.accept(FarmersElation.id("fermenting/young_dragon_wine"),
                new FermentingRecipe(Ingredient.of(ModItems.DRAGON_JUICE.get()), Ingredient.of(ModItems.VOID_YEAST.get()),
                        me.moonscenty.farmerselation.item.GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), ModItems.DRAGON_BERRY.get()),
                        FermentingRecipe.DEFAULT_PROCESSING_TIME * 2),
                null);
        // 효모: 효모 배양통(설계 문서 5.3)이 생기기 전까지는 갈색 버섯 + 설탕 + 밀로 띄운다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.YEAST.get(), 2)
                .requires(Items.BROWN_MUSHROOM)
                .requires(Items.SUGAR)
                .requires(Items.WHEAT)
                .unlockedBy("has_brown_mushroom", has(Items.BROWN_MUSHROOM))
                .save(output);

        // 설계 문서 3.4: 압착기 - 올리브 4개 -> 올리브유 1병.
        output.accept(FarmersElation.id("pressing/olive_oil"),
                new PressingRecipe(SizedIngredient.of(ModItems.OLIVE.get(), 4), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(ModItems.OLIVE_OIL.get()), PressingRecipe.DEFAULT_TURNS),
                null);

        // 설계 문서 3.4: 튀김솥 - 감자 조각 + 식용유 -> 감자튀김. 감자는 FD 도마에서 칼로 썰어 두 조각을 낸다.
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(Items.POTATO), Ingredient.of(KNIVES),
                        ModItems.POTATO_SLICES.get(), 2)
                .build(output, FarmersElation.id("cutting/potato_slices"));
        output.accept(FarmersElation.id("frying/french_fries"),
                new FryingRecipe(SizedIngredient.of(ModItems.POTATO_SLICES.get(), 2),
                        new ItemStack(ModItems.FRENCH_FRIES.get()), FryingRecipe.DEFAULT_PROCESSING_TIME,
                        FryingRecipe.DEFAULT_OIL),
                null);

        // 설계 문서 11.1 튀김: 프라이드치킨, 양파링. 튀김솥은 재료 한 가지만 받으므로 튀김옷은 제작대에서 먼저 입힌다.
        // 날닭고기는 FD 태그라 FD 닭고기 조각도 된다.
        battered(output, ModItems.BATTERED_CHICKEN.get(), RAW_CHICKEN, "raw_chicken");
        battered(output, ModItems.BATTERED_ONION.get(), ONIONS, "onion");
        frying(output, "fried_chicken", SizedIngredient.of(ModItems.BATTERED_CHICKEN.get(), 1),
                ModItems.FRIED_CHICKEN.get(), FryingRecipe.DEFAULT_PROCESSING_TIME);
        frying(output, "onion_rings", SizedIngredient.of(ModItems.BATTERED_ONION.get(), 1),
                ModItems.ONION_RINGS.get(), FryingRecipe.DEFAULT_PROCESSING_TIME);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BATTERED_CHEESE.get())
                .requires(Ingredient.of(ModItems.CHEESE_SLICE.get(), ModItems.MOZZARELLA.get()))
                .requires(ModItems.WHEAT_FLOUR.get())
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output);
        frying(output, "cheese_sticks", SizedIngredient.of(ModItems.BATTERED_CHEESE.get(), 1),
                ModItems.CHEESE_STICKS.get(), FryingRecipe.DEFAULT_PROCESSING_TIME);
        // 밀가루 반죽은 화덕에 구우면 빵, 튀기면 도넛. 옥수수 하나(알 둘)로 팝콘 한 봉지, 금방 튀겨진다.
        frying(output, "donut", SizedIngredient.of(WHEAT_DOUGH, 1), ModItems.DONUT.get(),
                FryingRecipe.DEFAULT_PROCESSING_TIME);
        frying(output, "popcorn", SizedIngredient.of(ModItems.CORN_KERNELS.get(), 2), ModItems.POPCORN.get(), 100);
        // 화염고추 튀김 (설계 문서 6.5): 화염고추에 재밀가루 튀김옷을 입혀 튀긴다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BATTERED_FLAME_PEPPER.get())
                .requires(ModItems.FLAME_PEPPER.get())
                .requires(ModItems.ASH_FLOUR.get())
                .unlockedBy("has_ash_flour", has(ModItems.ASH_FLOUR.get()))
                .save(output);
        frying(output, "flame_pepper_fritters", SizedIngredient.of(ModItems.BATTERED_FLAME_PEPPER.get(), 1),
                ModItems.FLAME_PEPPER_FRITTERS.get(), FryingRecipe.DEFAULT_PROCESSING_TIME);
        frying(output, "blaze_popcorn", SizedIngredient.of(ModItems.BLAZE_CORN_KERNELS.get(), 2), ModItems.BLAZE_POPCORN.get(), 100);

        seeds(output);
    }

    private static void pressing(RecipeOutput output, String name, Item fruit, Item juice) {
        output.accept(FarmersElation.id("pressing/" + name),
                new PressingRecipe(SizedIngredient.of(fruit, 2), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(juice), PressingRecipe.DEFAULT_TURNS),
                null);
    }

    /** 재료 + 밀가루 -> 튀김옷 입힌 재료 (무형 제작). */
    private static void battered(RecipeOutput output, ItemLike result, TagKey<Item> base, String baseName) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, result)
                .requires(base)
                .requires(ModItems.WHEAT_FLOUR.get())
                .unlockedBy("has_wheat_flour", has(ModItems.WHEAT_FLOUR.get()))
                .unlockedBy("has_" + baseName, has(base))
                .save(output);
    }

    /** FD 밀가루 반죽 + 소 -> 생만두 2 (무형 제작). */
    private static void dumpling(RecipeOutput output, String id, TagKey<Item> filling, String fillingName) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_DUMPLING.get(), 2)
                .requires(WHEAT_DOUGH)
                .requires(filling)
                .unlockedBy("has_wheat_dough", has(WHEAT_DOUGH))
                .unlockedBy("has_" + fillingName, has(filling))
                .save(output, FarmersElation.id(id));
    }

    private static void steaming(RecipeOutput output, String name, SizedIngredient ingredient, ItemStack result) {
        output.accept(FarmersElation.id("steaming/" + name),
                new SteamingRecipe(ingredient, result, SteamingRecipe.DEFAULT_PROCESSING_TIME), null);
    }

    private static void spitRoasting(RecipeOutput output, String name, ItemLike ingredient, ItemLike result, int count) {
        output.accept(FarmersElation.id("spit_roasting/" + name), new RotisserieRecipe(Ingredient.of(ingredient),
                new ItemStack(result, count), RotisserieRecipe.DEFAULT_PROCESSING_TIME), null);
    }

    private static void smoking(RecipeOutput output, String name, ItemLike ingredient, ItemLike result) {
        output.accept(FarmersElation.id("smoking/" + name), new SmokehouseRecipe(Ingredient.of(ingredient),
                new ItemStack(result), SmokehouseRecipe.DEFAULT_PROCESSING_TIME), null);
    }

    /**
     * 맥주 (설계 문서 5.6): 보리(또는 볶은 보리, 밀) 둘과 홉을 요리 냄비에 끓여 맥즙을 병에 담고, 발효통에서 효모로 띄운다.
     * 효모는 와인과 똑같이 세 가지를 다 받고 시간도 같다.
     */
    private void beers(RecipeOutput output) {
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.WORT.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(BARLEY)
                .addIngredient(BARLEY)
                .addIngredient(ModItems.HOPS.get())
                .unlockedByAnyIngredient(ModItems.HOPS.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/wort"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.DARK_WORT.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.ROASTED_BARLEY.get(), 2)
                .addIngredient(ModItems.HOPS.get())
                .unlockedByAnyIngredient(ModItems.HOPS.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/dark_wort"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.WHEAT_WORT.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(Items.WHEAT, 2)
                .addIngredient(ModItems.HOPS.get())
                .unlockedByAnyIngredient(ModItems.HOPS.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/wheat_wort"));
        fermenting(output, "beer", ModItems.WORT.get(), ModItems.BEER.get());
        fermenting(output, "dark_beer", ModItems.DARK_WORT.get(), ModItems.DARK_BEER.get());
        fermenting(output, "wheat_beer", ModItems.WHEAT_WORT.get(), ModItems.WHEAT_BEER.get());
    }

    /** 안주 요리 (설계 문서 11.1): 술을 넣은 요리. 술병은 제작대와 냄비가 빈 병으로 돌려준다. */
    private void tavernFoods(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BATTERED_FISH.get(), 2)
                .requires(RAW_FISH)
                .requires(RAW_FISH)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(ModItems.BEER.get())
                .unlockedBy("has_beer", has(ModItems.BEER.get()))
                .save(output);
        frying(output, "fried_fish", SizedIngredient.of(ModItems.BATTERED_FISH.get(), 1), ModItems.FRIED_FISH.get(),
                FryingRecipe.DEFAULT_PROCESSING_TIME);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.DARK_BEER_BEEF_STEW.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_BEEF)
                .addIngredient(Tags.Items.CROPS_CARROT)
                .addIngredient(Tags.Items.CROPS_POTATO)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.DARK_BEER.get())
                .unlockedByAnyIngredient(ModItems.DARK_BEER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/dark_beer_beef_stew"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CIDER_BRAISED_PORK.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(Items.APPLE)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.APPLE_CIDER.get())
                .unlockedByAnyIngredient(ModItems.APPLE_CIDER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/cider_braised_pork"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PEAR_WINE_CHICKEN.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_CHICKEN)
                .addIngredient(ModItems.PEAR.get())
                .addIngredient(ModItems.GARLIC.get())
                .addIngredient(ModItems.PEAR_WINE.get())
                .unlockedByAnyIngredient(ModItems.PEAR_WINE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pear_wine_chicken"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PEACH_WINE_SALMON.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(CommonTags.Items.FOODS_RAW_SALMON)
                .addIngredient(ModItems.PEACH.get())
                .addIngredient(ModItems.LEMON.get())
                .addIngredient(ModItems.PEACH_WINE.get())
                .unlockedByAnyIngredient(ModItems.PEACH_WINE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/peach_wine_salmon"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MEAD_RABBIT.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(Items.RABBIT)
                .addIngredient(Items.CARROT)
                .addIngredient(ModItems.GINGER.get())
                .addIngredient(ModItems.MEAD.get())
                .unlockedByAnyIngredient(ModItems.MEAD.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/mead_rabbit"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BERRY_WINE_LAMB.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_MUTTON)
                .addIngredient(ModItemTagsProvider.JUICE_BERRIES)
                .addIngredient(ModItems.GARLIC.get())
                .addIngredient(ModItems.BERRY_WINE.get())
                .unlockedByAnyIngredient(ModItems.BERRY_WINE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/berry_wine_lamb"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHEONGJU_COD.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(CommonTags.Items.FOODS_RAW_COD)
                .addIngredient(ModItems.RADISH.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .addIngredient(ModItems.CHEONGJU.get())
                .unlockedByAnyIngredient(ModItems.CHEONGJU.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/cheongju_cod"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PAJEON_BATTER.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(Tags.Items.EGGS)
                .requires(ModItems.GREEN_ONION.get(), 2)
                .requires(ModItems.MAKGEOLLI.get())
                .unlockedBy("has_makgeolli", has(ModItems.MAKGEOLLI.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.PAJEON_BATTER.get()), RecipeCategory.FOOD, ModItems.PAJEON.get(), 0.35F, 200)
                .unlockedBy("has_pajeon_batter", has(ModItems.PAJEON_BATTER.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.PAJEON_BATTER.get()), RecipeCategory.FOOD, ModItems.PAJEON.get(), 0.35F, 100)
                .unlockedBy("has_pajeon_batter", has(ModItems.PAJEON_BATTER.get()))
                .save(output, FarmersElation.id("pajeon_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.PAJEON_BATTER.get()), RecipeCategory.FOOD, ModItems.PAJEON.get(), 0.35F, 600)
                .unlockedBy("has_pajeon_batter", has(ModItems.PAJEON_BATTER.get()))
                .save(output, FarmersElation.id("pajeon_from_campfire_cooking"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BEER_CHEESE_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(ONIONS)
                .addIngredient(ModItems.WHEAT_BEER.get())
                .unlockedByAnyIngredient(ModItems.WHEAT_BEER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/beer_cheese_soup"));
    }

    /** 쌀 술 (설계 문서 5.6): 쌀 둘과 밀은 술밑, 쌀 셋은 맑은 술밑. 발효통에서 막걸리와 청주가 된다. */
    private void riceWines(RecipeOutput output) {
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.RICE_MASH.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(RICE)
                .addIngredient(RICE)
                .addIngredient(Items.WHEAT)
                .unlockedByAnyIngredient(vectorwing.farmersdelight.common.registry.ModItems.RICE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/rice_mash"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CLEAR_RICE_MASH.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(RICE)
                .addIngredient(RICE)
                .addIngredient(RICE)
                .unlockedByAnyIngredient(vectorwing.farmersdelight.common.registry.ModItems.RICE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/clear_rice_mash"));
        fermenting(output, "makgeolli", ModItems.RICE_MASH.get(), ModItems.MAKGEOLLI.get());
        fermenting(output, "cheongju", ModItems.CLEAR_RICE_MASH.get(), ModItems.CHEONGJU.get());
    }

    /** 과일주와 베리 와인, 매실주, 스파클링 와인, 벌꿀주 (설계 문서 5.6): 압착기로 짠 주스나 꿀병, 매실청, 포도 밑술을 발효통에 붓고 효모로 띄운다. */
    private void fruitWines(RecipeOutput output) {
        fermenting(output, "apple_cider", ModItems.APPLE_JUICE.get(), ModItems.APPLE_CIDER.get());
        fermenting(output, "pear_wine", ModItems.PEAR_JUICE.get(), ModItems.PEAR_WINE.get());
        fermenting(output, "peach_wine", ModItems.PEACH_JUICE.get(), ModItems.PEACH_WINE.get());
        fermenting(output, "berry_wine", ModItems.BERRY_JUICE.get(), ModItems.BERRY_WINE.get());
        // 매실주: 매실 셋과 설탕을 병에 재워 항아리에서 반나절 우린 매실청을 띄운다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SUGARED_GREEN_PLUMS.get())
                .requires(ModItems.GREEN_PLUM.get(), 3)
                .requires(Items.SUGAR)
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_green_plum", has(ModItems.GREEN_PLUM.get()))
                .save(output);
        jarFermenting(output, "green_plum_syrup", ModItems.SUGARED_GREEN_PLUMS.get(), ModItems.GREEN_PLUM_SYRUP.get(),
                JarFermentingRecipe.DEFAULT_PROCESSING_TIME);
        fermenting(output, "green_plum_wine", ModItems.GREEN_PLUM_SYRUP.get(), ModItems.GREEN_PLUM_WINE.get());
        // 스파클링 와인: 포도(품종 무관) 둘과 설탕을 끓인 밑술을 띄운다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SPARKLING_MUST.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(GrapeBasketBlockEntity.GRAPES)
                .addIngredient(GrapeBasketBlockEntity.GRAPES)
                .addIngredient(Items.SUGAR)
                .unlockedBy("has_grapes", has(GrapeBasketBlockEntity.GRAPES))
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/sparkling_must"));
        fermenting(output, "sparkling_wine", ModItems.SPARKLING_MUST.get(), ModItems.SPARKLING_WINE.get());
        // 벌꿀주: 꿀병을 그대로 붓는다. 꿀병도 한 병이라 빈 병이 돌아온다.
        fermenting(output, "mead", Items.HONEY_BOTTLE, ModItems.MEAD.get());
    }

    /** 발효통: 액체 한 병이 술 한 병이 된다. 효모는 와인과 똑같이 세 가지를 다 받고 시간도 같다. */
    private static void fermenting(RecipeOutput output, String name, Item liquid, Item result) {
        output.accept(FarmersElation.id("fermenting/" + name), new FermentingRecipe(Ingredient.of(liquid),
                Ingredient.of(ModItems.YEAST.get(), ModItems.SOUL_YEAST.get(), ModItems.VOID_YEAST.get()),
                new ItemStack(result), FermentingRecipe.DEFAULT_PROCESSING_TIME), null);
    }

    /** 보리 음식 (설계 문서 4.1): 볶은 보리와 보리차, 보리빵, 보리밥, 소고기 보리 수프. 보리는 공용 태그로 받는다. */
    private void barleyFoods(RecipeOutput output) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(BARLEY), RecipeCategory.MISC, ModItems.ROASTED_BARLEY.get(), 0.1F, 200)
                .unlockedBy("has_barley", has(BARLEY))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(BARLEY), RecipeCategory.MISC, ModItems.ROASTED_BARLEY.get(), 0.1F, 100)
                .unlockedBy("has_barley", has(BARLEY))
                .save(output, FarmersElation.id("roasted_barley_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(BARLEY), RecipeCategory.MISC, ModItems.ROASTED_BARLEY.get(), 0.1F, 600)
                .unlockedBy("has_barley", has(BARLEY))
                .save(output, FarmersElation.id("roasted_barley_from_campfire_cooking"));
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.BARLEY_BREAD.get())
                .pattern("BBB")
                .define('B', BARLEY)
                .unlockedBy("has_barley", has(BARLEY))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BARLEY_TEA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.ROASTED_BARLEY.get(), 2)
                .unlockedByAnyIngredient(ModItems.ROASTED_BARLEY.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/barley_tea"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BARLEY_RICE.get(), 1, 100, 0.35F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(BARLEY)
                .unlockedByAnyIngredient(ModItems.BARLEY.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/barley_rice"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BEEF_BARLEY_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_BEEF)
                .addIngredient(BARLEY)
                .addIngredient(Tags.Items.CROPS_CARROT)
                .addIngredient(ONIONS)
                .unlockedByAnyIngredient(ModItems.BARLEY.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/beef_barley_soup"));
    }

    /** 실 위에 작물 둘을 세로로 꿰면 줄 둘, 줄 하나를 풀면 작물 하나. */
    private void produceString(RecipeOutput output, Item crop, Item string) {
        String name = BuiltInRegistries.ITEM.getKey(crop).getPath();
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, string, 2)
                .pattern("S")
                .pattern("P")
                .pattern("P")
                .define('S', Items.STRING)
                .define('P', crop)
                .unlockedBy("has_" + name, has(crop))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, crop)
                .requires(string)
                .unlockedBy("has_" + name + "_string", has(string))
                .save(output, FarmersElation.id(name + "_from_string"));
    }

    /** 실에 작물 셋을 묶으면 다발 하나, 풀면 작물 셋. */
    private void produceBunch(RecipeOutput output, Item crop, Item bunch) {
        String name = BuiltInRegistries.ITEM.getKey(crop).getPath();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, bunch)
                .requires(Items.STRING)
                .requires(crop, 3)
                .unlockedBy("has_" + name, has(crop))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, crop, 3)
                .requires(bunch)
                .unlockedBy("has_" + name + "_bunch", has(bunch))
                .save(output, FarmersElation.id(name + "_from_bunch"));
    }

    /** 오야코동과 소바, 화덕에 굽는 라자냐와 감자 그라탱 (설계 문서 11.1). */
    private void ricebowlsAndOvenDishes(RecipeOutput output) {
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.OYAKODON.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(CommonTags.Items.FOODS_RAW_CHICKEN)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .unlockedByAnyIngredient(ModItems.SOY_SAUCE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/oyakodon"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SOBA.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(Items.DRIED_KELP)
                .addIngredient(ModItems.RADISH.get())
                .unlockedByAnyIngredient(ModItems.RAW_NOODLES.get(), ModItems.SOY_SAUCE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/soba"));
        // 토마토 소스 그릇은 제작대에 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_LASAGNA.get(), 2)
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/pasta")))
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/pasta")))
                .requires(vectorwing.farmersdelight.common.registry.ModItems.TOMATO_SAUCE.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.MINCED_BEEF.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_POTATO_GRATIN.get())
                .requires(ModItems.POTATO_SLICES.get(), 2)
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .requires(ModItems.BUTTER.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output);
        for (var dish : List.of(List.of(ModItems.RAW_LASAGNA, ModItems.LASAGNA), List.of(ModItems.RAW_POTATO_GRATIN, ModItems.POTATO_GRATIN))) {
            output.accept(FarmersElation.id("baking/" + dish.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(dish.get(0).get()),
                            new ItemStack(dish.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
    }

    /** 빵과 디저트 (설계 문서 11.1): 반죽을 빚어 화덕에 굽고, 푸딩은 냄비에 굳힌다. */
    private void breadsAndDesserts(RecipeOutput output) {
        // 바게트는 반죽 둘을 길게, 베이글은 넷을 고리로, 프레첼은 셋을 꼬아 버터를 바른다.
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.RAW_BAGUETTE.get())
                .pattern(" D")
                .pattern("D ")
                .define('D', WHEAT_DOUGH)
                .unlockedBy("has_dough", has(WHEAT_DOUGH))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.RAW_BAGEL.get(), 4)
                .pattern(" D ")
                .pattern("D D")
                .pattern(" D ")
                .define('D', WHEAT_DOUGH)
                .unlockedBy("has_dough", has(WHEAT_DOUGH))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.RAW_PRETZEL.get(), 4)
                .pattern("DBD")
                .pattern(" D ")
                .define('D', WHEAT_DOUGH)
                .define('B', ModItems.BUTTER.get())
                .unlockedBy("has_butter", has(ModItems.BUTTER.get()))
                .save(output);
        output.accept(FarmersElation.id("kneading/raw_milk_bread"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(WHEAT_DOUGH, 2), SizedIngredient.of(ModItems.BUTTER.get(), 1), SizedIngredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")), 1)),
                        new ItemStack(ModItems.RAW_MILK_BREAD.get()), KneadingRecipe.DEFAULT_KNEADS),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_CHEESECAKE.get(), 2)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .requires(ModItems.CHEESE_SLICE.get(), 2)
                .requires(Tags.Items.EGGS)
                .requires(Items.SUGAR)
                .requires(ModItems.LEMON.get())
                .unlockedBy("has_cheese_slice", has(ModItems.CHEESE_SLICE.get()))
                .save(output);
        // 마카롱: 잼은 어느 것이든 되고 빈 병이 제작대에 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_MACARON.get(), 4)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(Items.SUGAR)
                .requires(Tags.Items.EGGS)
                .requires(Ingredient.of(ModItems.STRAWBERRY_JAM.get(), ModItems.CHERRY_JAM.get(), ModItems.PEACH_JAM.get(), ModItems.GRAPE_JAM.get(), ModItems.BLUEBERRY_JAM.get(), ModItems.RASPBERRY_JAM.get(), ModItems.BLACKBERRY_JAM.get(), ModItems.PLUM_JAM.get(), ModItems.CRANBERRY_JAM.get()))
                .unlockedBy("has_wheat_flour", has(ModItems.WHEAT_FLOUR.get()))
                .save(output);
        for (var bake : List.of(List.of(ModItems.RAW_BAGUETTE, ModItems.BAGUETTE), List.of(ModItems.RAW_MILK_BREAD, ModItems.MILK_BREAD),
                List.of(ModItems.RAW_PRETZEL, ModItems.PRETZEL), List.of(ModItems.RAW_BAGEL, ModItems.BAGEL),
                List.of(ModItems.RAW_CHEESECAKE, ModItems.CHEESECAKE), List.of(ModItems.RAW_MACARON, ModItems.MACARON))) {
            output.accept(FarmersElation.id("baking/" + bake.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(bake.get(0).get()),
                            new ItemStack(bake.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CUSTARD_PUDDING.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(Items.EGG)
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/custard_pudding"));
    }

    /** 통돼지구이 (설계 문서 11.3): 날돼지고기 넷에 속을 채우고 꿀을 발라 화덕에 통째로 굽는다. 꿀병은 제작대에 남는다. */
    private void roastPig(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ModItems.RAW_ROAST_PIG.get())
                .pattern("OAG")
                .pattern("PPP")
                .pattern("HPB")
                .define('O', ONIONS)
                .define('A', Items.APPLE)
                .define('G', ModItems.GARLIC.get())
                .define('P', CommonTags.Items.FOODS_RAW_PORK)
                .define('H', Items.HONEY_BOTTLE)
                .define('B', Items.BOWL)
                .unlockedBy("has_raw_pork", has(CommonTags.Items.FOODS_RAW_PORK))
                .save(output);
        output.accept(FarmersElation.id("baking/roast_pig_block"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_ROAST_PIG.get()),
                        new ItemStack(ModItems.ROAST_PIG_BLOCK.get()), 2.0F, BakingRecipe.DEFAULT_COOKING_TIME * 2),
                null);
    }

    /** 차와 커피 (설계 문서 5.7): 찻잎은 찌면 녹차 잎, 말리면 홍차 잎. 생두는 볶아서 절구에 빻는다. 냄비에 우려 병에 담는다. */
    private void teaAndCoffee(RecipeOutput output) {
        steaming(output, "green_tea_leaves", SizedIngredient.of(ModItems.TEA_LEAVES.get(), 1), new ItemStack(ModItems.GREEN_TEA_LEAVES.get()));
        drying(output, "black_tea_leaves", Ingredient.of(ModItems.TEA_LEAVES.get()), ModItems.BLACK_TEA_LEAVES.get(),
                DryingRecipe.DEFAULT_PROCESSING_TIME / 2);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.GREEN_COFFEE_BEANS.get()), RecipeCategory.MISC, ModItems.COFFEE_BEANS.get(), 0.1F, 200)
                .unlockedBy("has_green_coffee_beans", has(ModItems.GREEN_COFFEE_BEANS.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.GREEN_COFFEE_BEANS.get()), RecipeCategory.MISC, ModItems.COFFEE_BEANS.get(), 0.1F, 100)
                .unlockedBy("has_green_coffee_beans", has(ModItems.GREEN_COFFEE_BEANS.get()))
                .save(output, FarmersElation.id("coffee_beans_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.GREEN_COFFEE_BEANS.get()), RecipeCategory.MISC, ModItems.COFFEE_BEANS.get(), 0.1F, 600)
                .unlockedBy("has_green_coffee_beans", has(ModItems.GREEN_COFFEE_BEANS.get()))
                .save(output, FarmersElation.id("coffee_beans_from_campfire_cooking"));
        output.accept(FarmersElation.id("grinding/ground_coffee"),
                new GrindingRecipe(SizedIngredient.of(ModItems.COFFEE_BEANS.get(), 1),
                        new ItemStack(ModItems.GROUND_COFFEE.get(), 1), GrindingRecipe.DEFAULT_POUNDS),
                null);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.GREEN_TEA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.GREEN_TEA_LEAVES.get(), 2)
                .unlockedByAnyIngredient(ModItems.GREEN_TEA_LEAVES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/green_tea"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BLACK_TEA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.BLACK_TEA_LEAVES.get(), 2)
                .unlockedByAnyIngredient(ModItems.BLACK_TEA_LEAVES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/black_tea"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MILK_TEA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.BLACK_TEA_LEAVES.get(), 2)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.BLACK_TEA_LEAVES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/milk_tea"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.COFFEE.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.GROUND_COFFEE.get(), 2)
                .unlockedByAnyIngredient(ModItems.GROUND_COFFEE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/coffee"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CAFE_LATTE.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.GROUND_COFFEE.get(), 2)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .unlockedByAnyIngredient(ModItems.GROUND_COFFEE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/cafe_latte"));
    }

    /** 허브 (절구에 빻는다)와 퓌레로 으깰 과일. */
    static final TagKey<Item> HERBS = ItemTags.create(FarmersElation.id("herbs"));
    static final TagKey<Item> PUREE_FRUITS = ItemTags.create(FarmersElation.id("puree_fruits"));

    /** 중간 식재료 스물셋 (설계 문서 10장)과 그것을 쓰는 요리 여덟. */
    /** 장비마다 하나뿐인 가공. 시간과 재료를 데이터팩·KubeJS로 바꿀 수 있게 레시피로 둔다 (설계 문서 15.5). */
    private void machineRecipes(RecipeOutput output) {
        output.accept(FarmersElation.id("churning/butter"), new ChurningRecipe(Ingredient.of(Items.MILK_BUCKET),
                new ItemStack(ModItems.BUTTER.get(), 2), ChurningRecipe.DEFAULT_CHURNS), null);
        output.accept(FarmersElation.id("cheese_making/fresh_cheese_wheel"), new CheeseMakingRecipe(Ingredient.of(Items.MILK_BUCKET),
                Ingredient.of(CheeseStationBlockEntity.COAGULANTS), new ItemStack(ModItems.FRESH_CHEESE_WHEEL.get()),
                CheeseMakingRecipe.DEFAULT_PROCESSING_TIME), null);
        output.accept(FarmersElation.id("culturing/yeast"), new CulturingRecipe(Ingredient.of(Items.BROWN_MUSHROOM, ModItems.YEAST.get()),
                Ingredient.of(Items.SUGAR), new ItemStack(ModItems.YEAST.get()), CulturingRecipe.DEFAULT_PROCESSING_TIME), null);
        output.accept(FarmersElation.id("composting/organic_compost"), new CompostingRecipe(
                new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.ORGANIC_COMPOST.get()),
                CompostingRecipe.DEFAULT_PROCESSING_TIME), null);
        output.accept(FarmersElation.id("honey_making/starlight_honey_bottle"), new HoneyMakingRecipe(
                new ItemStack(ModItems.STARLIGHT_HONEY_BOTTLE.get()), HoneyMakingRecipe.DEFAULT_PROCESSING_TIME), null);
        output.accept(FarmersElation.id("chilling/bottled_wine"), new ChillingRecipe(Ingredient.of(ModItems.BOTTLED_WINE.get()),
                ChillingRecipe.DEFAULT_ICE, ChillingRecipe.DEFAULT_PROCESSING_TIME), null);
        output.accept(FarmersElation.id("bottling/bottled_wine"), new BottlingRecipe(Ingredient.of(ModItems.AGED_WINE.get()),
                BottlingRecipe.DEFAULT_SERVINGS, Ingredient.of(ModItems.EMPTY_WINE_BOTTLE.get()), Ingredient.of(ModItems.CORK.get()),
                new ItemStack(ModItems.BOTTLED_WINE.get())), null);
        for (WineGrade grade = WineGrade.YOUNG; grade.next() != null; grade = grade.next()) {
            output.accept(FarmersElation.id("wine_aging/" + grade.next().getSerializedName()),
                    new WineAgingRecipe(grade.next(), (int) (grade.next().ticks() - grade.ticks())), null);
        }
    }

    private void middleIngredients(RecipeOutput output) {
        // 가루: 곡물과 콩, 감자 둘에 가루 둘.
        milling(output, "cornmeal", SizedIngredient.of(ModItems.CORN.get(), 2), ModItems.CORNMEAL.get(), 2);
        milling(output, "potato_starch", SizedIngredient.of(Items.POTATO, 2), ModItems.POTATO_STARCH.get(), 2);
        milling(output, "barley_flour", SizedIngredient.of(BARLEY, 2), ModItems.BARLEY_FLOUR.get(), 2);
        milling(output, "soybean_flour", SizedIngredient.of(ModItems.SOYBEAN.get(), 2), ModItems.SOYBEAN_FLOUR.get(), 2);
        output.accept(FarmersElation.id("grinding/herb_powder"), new GrindingRecipe(SizedIngredient.of(HERBS, 1),
                new ItemStack(ModItems.HERB_POWDER.get()), GrindingRecipe.DEFAULT_POUNDS), null);
        output.accept(FarmersElation.id("grinding/fruit_puree"), new GrindingRecipe(SizedIngredient.of(PUREE_FRUITS, 1),
                new ItemStack(ModItems.FRUIT_PUREE.get()), GrindingRecipe.DEFAULT_POUNDS), null);
        // 면.
        output.accept(FarmersElation.id("kneading/udon_noodles"),
                new KneadingRecipe(List.of(SizedIngredient.of(WHEAT_DOUGH, 1), SizedIngredient.of(ModItems.POTATO_STARCH.get(), 1)),
                        new ItemStack(ModItems.UDON_NOODLES.get(), 3), KneadingRecipe.DEFAULT_KNEADS),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAMEN_NOODLES.get(), 3)
                .requires(ModItems.RAW_NOODLES.get(), 2)
                .requires(Tags.Items.EGGS)
                .unlockedBy("has_raw_noodles", has(ModItems.RAW_NOODLES.get()))
                .save(output);
        drying(output, "somyeon", Ingredient.of(ModItems.RAW_NOODLES.get()), ModItems.SOMYEON.get(), DryingRecipe.DEFAULT_PROCESSING_TIME / 2);
        // 유제품: 모차렐라는 생치즈 덩이를 뜨거운 물에 늘이고, 체다치즈는 숙성 치즈 덩이를 썬다. 놓고 썰 때와 같은 넷.
        jarFermenting(output, "yogurt", vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get(), ModItems.YOGURT.get(), 4800);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CONDENSED_MILK.get(), 1, 200, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(Items.SUGAR, 2)
                .unlockedByAnyIngredient(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/condensed_milk"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MOZZARELLA.get(), 4, 200, 0.35F)
                .addIngredient(ModItems.FRESH_CHEESE_WHEEL.get())
                .unlockedByAnyIngredient(ModItems.FRESH_CHEESE_WHEEL.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/mozzarella"));
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.AGED_CHEESE_WHEEL.get()), Ingredient.of(KNIVES), ModItems.CHEDDAR.get(), 4)
                .build(output, FarmersElation.id("cutting/cheddar"));
        // 제과 재료.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.VANILLA_CREAM.get(), 2)
                .requires(ModItems.WHIPPED_CREAM.get(), 2)
                .requires(ModItems.VANILLA_BEAN.get())
                .unlockedBy("has_vanilla_bean", has(ModItems.VANILLA_BEAN.get()))
                .save(output);
        output.accept(FarmersElation.id("pressing/cocoa_butter"), new PressingRecipe(SizedIngredient.of(Items.COCOA_BEANS, 2), Ingredient.EMPTY,
                new ItemStack(ModItems.COCOA_BUTTER.get()), PressingRecipe.DEFAULT_TURNS), null);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHOCOLATE.get(), 3, 200, 0.35F)
                .addIngredient(Items.COCOA_BEANS)
                .addIngredient(ModItems.COCOA_BUTTER.get())
                .addIngredient(Items.SUGAR)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .unlockedByAnyIngredient(ModItems.COCOA_BUTTER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/chocolate_from_cocoa_butter"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.COOKIE_DOUGH.get(), 4)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(ModItems.BUTTER.get())
                .requires(Items.SUGAR)
                .requires(Items.COCOA_BEANS)
                .unlockedBy("has_butter", has(ModItems.BUTTER.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/cookie"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.COOKIE_DOUGH.get()),
                        new ItemStack(Items.COOKIE, 3), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        // 기름과 소스, 살라미.
        pressing(output, "corn_oil", ModItems.CORN.get(), ModItems.CORN_OIL.get());
        pressing(output, "peanut_oil", ModItems.PEANUT.get(), ModItems.PEANUT_OIL.get());
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BARBECUE_SAUCE.get(), 2, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.KETCHUP.get())
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(Items.SUGAR)
                .addIngredient(ModItems.BLACK_PEPPER.get())
                .unlockedByAnyIngredient(ModItems.KETCHUP.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/barbecue_sauce"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHILI_SAUCE.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.CHILI_PEPPER.get(), 2)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/tomato")))
                .addIngredient(ModItems.GARLIC.get())
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.CHILI_PEPPER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/chili_sauce"));
        drying(output, "salami", Ingredient.of(ModItems.RAW_SAUSAGE.get()), ModItems.SALAMI.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        // 콩 가공품.
        pressing(output, "soy_milk", ModItems.SOYBEAN.get(), ModItems.SOY_MILK.get());
        frying(output, "fried_tofu", SizedIngredient.of(ModItems.TOFU.get(), 1), ModItems.FRIED_TOFU.get(), FryingRecipe.DEFAULT_PROCESSING_TIME);
        // 요리.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.FRUIT_YOGURT.get())
                .requires(ModItems.YOGURT.get())
                .requires(ModItems.FRUIT_PUREE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_yogurt", has(ModItems.YOGURT.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHEESEBURGER.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.HAMBURGER.get())
                .requires(ModItems.CHEDDAR.get())
                .unlockedBy("has_cheddar", has(ModItems.CHEDDAR.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BARBECUE_RIBS.get(), 2)
                .requires(Items.COOKED_PORKCHOP, 2)
                .requires(ModItems.BARBECUE_SAUCE.get())
                .unlockedBy("has_barbecue_sauce", has(ModItems.BARBECUE_SAUCE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.YANGNYEOM_CHICKEN.get(), 2)
                .requires(ModItems.FRIED_CHICKEN.get(), 2)
                .requires(ModItems.CHILI_SAUCE.get())
                .requires(ModItems.GARLIC.get())
                .unlockedBy("has_chili_sauce", has(ModItems.CHILI_SAUCE.get()))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KONGGUKSU.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.SOMYEON.get())
                .addIngredient(ModItems.SOY_MILK.get())
                .addIngredient(ModItems.CUCUMBER.get())
                .addIngredient(ModItems.SESAME.get())
                .unlockedByAnyIngredient(ModItems.SOY_MILK.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/kongguksu"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.YUBUCHOBAP.get(), 2)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get())
                .requires(ModItems.FRIED_TOFU.get(), 2)
                .unlockedBy("has_fried_tofu", has(ModItems.FRIED_TOFU.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.INJEOLMI.get(), 2)
                .requires(ModItems.RICE_CAKE.get(), 2)
                .requires(ModItems.SOYBEAN_FLOUR.get())
                .unlockedBy("has_soybean_flour", has(ModItems.SOYBEAN_FLOUR.get()))
                .save(output);
        steaming(output, "barley_cake", SizedIngredient.of(ModItems.BARLEY_FLOUR.get(), 2), new ItemStack(ModItems.BARLEY_CAKE.get()));
    }

    /** 소시지와 소스 (설계 문서 10장), 그것을 쓰는 요리 여섯. 케첩은 냄비에 졸이고, 마요네즈는 식용유와 달걀, 레몬을 섞는다. */
    private void sausageAndSauces(RecipeOutput output) {
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KETCHUP.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/tomato")))
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/tomato")))
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/ketchup"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MAYONNAISE.get())
                .requires(DeepFryerBlockEntity.COOKING_OILS)
                .requires(Tags.Items.EGGS)
                .requires(ModItems.LEMON.get())
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_cooking_oil", has(DeepFryerBlockEntity.COOKING_OILS))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_SAUSAGE.get(), 2)
                .requires(CommonTags.Items.FOODS_RAW_PORK)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.MINCED_BEEF.get())
                .requires(ModItems.GARLIC.get())
                .unlockedBy("has_minced_beef", has(vectorwing.farmersdelight.common.registry.ModItems.MINCED_BEEF.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_SAUSAGE.get()), RecipeCategory.FOOD, ModItems.SAUSAGE.get(), 0.35F, 200)
                .unlockedBy("has_raw_sausage", has(ModItems.RAW_SAUSAGE.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_SAUSAGE.get()), RecipeCategory.FOOD, ModItems.SAUSAGE.get(), 0.35F, 100)
                .unlockedBy("has_raw_sausage", has(ModItems.RAW_SAUSAGE.get()))
                .save(output, FarmersElation.id("sausage_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.RAW_SAUSAGE.get()), RecipeCategory.FOOD, ModItems.SAUSAGE.get(), 0.35F, 600)
                .unlockedBy("has_raw_sausage", has(ModItems.RAW_SAUSAGE.get()))
                .save(output, FarmersElation.id("sausage_from_campfire_cooking"));
        grilling(output, "sausage", ModItems.RAW_SAUSAGE.get(), ModItems.SAUSAGE.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.HOT_DOG.get(), 2)
                .requires(Tags.Items.FOODS_BREAD)
                .requires(Tags.Items.FOODS_BREAD)
                .requires(ModItems.SAUSAGE.get(), 2)
                .requires(ModItems.KETCHUP.get())
                .unlockedBy("has_sausage", has(ModItems.SAUSAGE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BATTERED_SAUSAGE.get())
                .requires(ModItems.SAUSAGE.get())
                .requires(ModItems.CORNMEAL.get())
                .requires(Items.STICK)
                .unlockedBy("has_sausage", has(ModItems.SAUSAGE.get()))
                .save(output);
        frying(output, "corn_dog", SizedIngredient.of(ModItems.BATTERED_SAUSAGE.get(), 1), ModItems.CORN_DOG.get(),
                FryingRecipe.DEFAULT_PROCESSING_TIME);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.POTATO_SALAD.get())
                .requires(Items.BAKED_POTATO, 2)
                .requires(Items.CARROT)
                .requires(ModItems.CUCUMBER.get())
                .requires(ModItems.MAYONNAISE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_mayonnaise", has(ModItems.MAYONNAISE.get()))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.OMURICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.KETCHUP.get())
                .unlockedByAnyIngredient(ModItems.KETCHUP.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/omurice"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHICKEN_MAYO_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.FRIED_CHICKEN.get())
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(ModItems.MAYONNAISE.get())
                .unlockedByAnyIngredient(ModItems.MAYONNAISE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/chicken_mayo_rice"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BUDAE_JJIGAE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.SAUSAGE.get(), 2)
                .addIngredient(ModItems.KIMCHI.get())
                .addIngredient(ModItems.RAMEN_NOODLES.get())
                .addIngredient(ModItems.TOFU.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.SAUSAGE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/budae_jjigae"));
    }

    /** 생크림, 초콜릿, 캐러멜 (설계 문서 10장)과 디저트. 초콜릿과 캐러멜은 냄비에 졸이고, 슈는 화덕에 구워 생크림을 채운다. */
    private void creamAndChocolate(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.WHIPPED_CREAM.get())
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .requires(Items.SUGAR)
                .unlockedBy("has_milk", has(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk"))))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHOCOLATE.get(), 2, 200, 0.35F)
                .addIngredient(Items.COCOA_BEANS, 2)
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(Items.SUGAR)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .unlockedByAnyIngredient(Items.COCOA_BEANS)
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/chocolate"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CARAMEL.get(), 2, 200, 0.35F)
                .addIngredient(Items.SUGAR, 2)
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .unlockedByAnyIngredient(ModItems.BUTTER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/caramel"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_CHOUX.get(), 4)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(ModItems.BUTTER.get())
                .requires(Tags.Items.EGGS)
                .unlockedBy("has_butter", has(ModItems.BUTTER.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/choux"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_CHOUX.get()),
                        new ItemStack(ModItems.CHOUX.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CREAM_PUFF.get(), 2)
                .requires(ModItems.CHOUX.get(), 2)
                .requires(Ingredient.of(ModItems.WHIPPED_CREAM.get(), ModItems.VANILLA_CREAM.get()))
                .unlockedBy("has_choux", has(ModItems.CHOUX.get()))
                .save(output);
        // 티라미수: 커피 병이 제작대에 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.TIRAMISU.get(), 2)
                .requires(ModItems.MILK_BREAD.get())
                .requires(ModItems.COFFEE.get())
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(Items.COCOA_BEANS)
                .unlockedBy("has_coffee", has(ModItems.COFFEE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.STRAWBERRY_SHORTCAKE.get(), 2)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.CAKE_SLICE.get(), 2)
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(ModItems.STRAWBERRY.get(), 2)
                .unlockedBy("has_whipped_cream", has(ModItems.WHIPPED_CREAM.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MILK_ICE_CREAM.get())
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(Items.SUGAR)
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_whipped_cream", has(ModItems.WHIPPED_CREAM.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.STRAWBERRY_ICE_CREAM.get())
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(ModItems.STRAWBERRY.get())
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_whipped_cream", has(ModItems.WHIPPED_CREAM.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHOCOLATE_ICE_CREAM.get())
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(ModItems.CHOCOLATE.get())
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_whipped_cream", has(ModItems.WHIPPED_CREAM.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CARAMEL_POPCORN.get(), 2)
                .requires(ModItems.POPCORN.get(), 2)
                .requires(ModItems.CARAMEL.get())
                .unlockedBy("has_caramel", has(ModItems.CARAMEL.get()))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CAFE_MOCHA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.GROUND_COFFEE.get(), 2)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(ModItems.CHOCOLATE.get())
                .unlockedByAnyIngredient(ModItems.GROUND_COFFEE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/cafe_mocha"));
    }

    /** 고구마, 가지, 땅콩, 참깨, 블루베리 (설계 문서 4.1)로 만드는 재료와 요리. */
    private void newCropFoods(RecipeOutput output) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.SWEET_POTATO.get()), RecipeCategory.FOOD, ModItems.BAKED_SWEET_POTATO.get(), 0.35F, 200)
                .unlockedBy("has_sweet_potato", has(ModItems.SWEET_POTATO.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.SWEET_POTATO.get()), RecipeCategory.FOOD, ModItems.BAKED_SWEET_POTATO.get(), 0.35F, 100)
                .unlockedBy("has_sweet_potato", has(ModItems.SWEET_POTATO.get()))
                .save(output, FarmersElation.id("baked_sweet_potato_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.SWEET_POTATO.get()), RecipeCategory.FOOD, ModItems.BAKED_SWEET_POTATO.get(), 0.35F, 600)
                .unlockedBy("has_sweet_potato", has(ModItems.SWEET_POTATO.get()))
                .save(output, FarmersElation.id("baked_sweet_potato_from_campfire_cooking"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.EGGPLANT.get()), RecipeCategory.FOOD, ModItems.GRILLED_EGGPLANT.get(), 0.35F, 200)
                .unlockedBy("has_eggplant", has(ModItems.EGGPLANT.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.EGGPLANT.get()), RecipeCategory.FOOD, ModItems.GRILLED_EGGPLANT.get(), 0.35F, 100)
                .unlockedBy("has_eggplant", has(ModItems.EGGPLANT.get()))
                .save(output, FarmersElation.id("grilled_eggplant_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.EGGPLANT.get()), RecipeCategory.FOOD, ModItems.GRILLED_EGGPLANT.get(), 0.35F, 600)
                .unlockedBy("has_eggplant", has(ModItems.EGGPLANT.get()))
                .save(output, FarmersElation.id("grilled_eggplant_from_campfire_cooking"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.PEANUT.get()), RecipeCategory.FOOD, ModItems.ROASTED_PEANUTS.get(), 0.35F, 200)
                .unlockedBy("has_peanut", has(ModItems.PEANUT.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.PEANUT.get()), RecipeCategory.FOOD, ModItems.ROASTED_PEANUTS.get(), 0.35F, 100)
                .unlockedBy("has_peanut", has(ModItems.PEANUT.get()))
                .save(output, FarmersElation.id("roasted_peanuts_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.PEANUT.get()), RecipeCategory.FOOD, ModItems.ROASTED_PEANUTS.get(), 0.35F, 600)
                .unlockedBy("has_peanut", has(ModItems.PEANUT.get()))
                .save(output, FarmersElation.id("roasted_peanuts_from_campfire_cooking"));
        grilling(output, "baked_sweet_potato", ModItems.SWEET_POTATO.get(), ModItems.BAKED_SWEET_POTATO.get());
        grilling(output, "grilled_eggplant", ModItems.EGGPLANT.get(), ModItems.GRILLED_EGGPLANT.get());
        // 당면: 고구마를 맷돌에 갈아 전분을 내고, 물에 반죽해 뽑는다.
        milling(output, "sweet_potato_starch", SizedIngredient.of(ModItems.SWEET_POTATO.get(), 2), ModItems.SWEET_POTATO_STARCH.get(), 2);
        output.accept(FarmersElation.id("kneading/glass_noodles"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(ModItems.SWEET_POTATO_STARCH.get(), 2), SizedIngredient.of(Tags.Items.BUCKETS_WATER, 1)),
                        new ItemStack(ModItems.GLASS_NOODLES.get(), 2), KneadingRecipe.DEFAULT_KNEADS),
                null);
        output.accept(FarmersElation.id("pressing/sesame_oil"),
                new PressingRecipe(SizedIngredient.of(ModItems.SESAME.get(), 4), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(ModItems.SESAME_OIL.get()), PressingRecipe.DEFAULT_TURNS),
                null);
        output.accept(FarmersElation.id("pressing/peanut_butter"),
                new PressingRecipe(SizedIngredient.of(ModItems.ROASTED_PEANUTS.get(), 4), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(ModItems.PEANUT_BUTTER.get()), PressingRecipe.DEFAULT_TURNS),
                null);
        preserving(output, "blueberry_jam", Ingredient.of(ModItems.BLUEBERRY.get()), ModItems.BLUEBERRY_JAM.get());
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CANDIED_SWEET_POTATO.get(), 2, 200, 1.0F)
                .addIngredient(ModItems.SWEET_POTATO.get(), 2)
                .addIngredient(DeepFryerBlockEntity.COOKING_OILS)
                .addIngredient(Items.SUGAR)
                .addIngredient(ModItems.SESAME.get())
                .unlockedByAnyIngredient(ModItems.SWEET_POTATO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/candied_sweet_potato"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.JAPCHAE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.GLASS_NOODLES.get())
                .addIngredient(CommonTags.Items.FOODS_RAW_BEEF)
                .addIngredient(Items.CARROT)
                .addIngredient(Items.BROWN_MUSHROOM)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(ModItems.SESAME_OIL.get())
                .unlockedByAnyIngredient(ModItems.GLASS_NOODLES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/japchae"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.YUXIANG_EGGPLANT.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.EGGPLANT.get(), 2)
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(ModItems.GOCHUJANG.get())
                .addIngredient(ModItems.GARLIC.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.EGGPLANT.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/yuxiang_eggplant"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.DANDAN_NOODLES.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(ModItems.CHILI_POWDER.get())
                .addIngredient(ModItems.SESAME.get())
                .addIngredient(ModItems.ROASTED_PEANUTS.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.SESAME.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/dandan_noodles"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PEANUT_BUTTER_SANDWICH.get(), 2)
                .requires(Tags.Items.FOODS_BREAD)
                .requires(Tags.Items.FOODS_BREAD)
                .requires(ModItems.PEANUT_BUTTER.get())
                .requires(ItemTags.create(FarmersElation.id("jams")))
                .unlockedBy("has_peanut_butter", has(ModItems.PEANUT_BUTTER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_BLUEBERRY_MUFFIN.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(Tags.Items.EGGS)
                .requires(Items.SUGAR)
                .requires(ModItems.BLUEBERRY.get(), 2)
                .unlockedBy("has_blueberry", has(ModItems.BLUEBERRY.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/blueberry_muffin"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_BLUEBERRY_MUFFIN.get()),
                        new ItemStack(ModItems.BLUEBERRY_MUFFIN.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
    }

    /** 향신료 (설계 문서 4.1): 후추, 겨자, 바질, 민트, 고수로 만드는 재료와 요리. */
    private void spiceFoods(RecipeOutput output) {
        output.accept(FarmersElation.id("grinding/black_pepper"),
                new GrindingRecipe(SizedIngredient.of(ModItems.PEPPERCORN.get(), 1),
                        new ItemStack(ModItems.BLACK_PEPPER.get(), 2), GrindingRecipe.DEFAULT_POUNDS),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CURRY_POWDER.get(), 2)
                .requires(ModItems.BLACK_PEPPER.get())
                .requires(ModItems.CHILI_POWDER.get())
                .requires(ModItems.GINGER.get())
                .requires(ModItems.MUSTARD_SEED.get())
                .unlockedBy("has_black_pepper", has(ModItems.BLACK_PEPPER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MUSTARD.get())
                .requires(ModItems.MUSTARD_SEED.get(), 3)
                .requires(ModItems.LEMON.get())
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_mustard_seed", has(ModItems.MUSTARD_SEED.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PESTO.get())
                .requires(ModItems.BASIL.get(), 3)
                .requires(ModItems.OLIVE_OIL.get())
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_basil", has(ModItems.BASIL.get()))
                .save(output);
        // 쌀국수 면: 쌀을 맷돌에 갈아 물에 반죽해 뽑는다 (당면과 같다).
        milling(output, "rice_flour", SizedIngredient.of(vectorwing.farmersdelight.common.registry.ModItems.RICE.get(), 2), ModItems.RICE_FLOUR.get(), 2);
        output.accept(FarmersElation.id("kneading/rice_noodles"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(ModItems.RICE_FLOUR.get(), 2), SizedIngredient.of(Tags.Items.BUCKETS_WATER, 1)),
                        new ItemStack(ModItems.RICE_NOODLES.get(), 2), KneadingRecipe.DEFAULT_KNEADS),
                null);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CURRY_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(CommonTags.Items.FOODS_RAW_BEEF)
                .addIngredient(Items.POTATO)
                .addIngredient(Items.CARROT)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.CURRY_POWDER.get())
                .unlockedByAnyIngredient(ModItems.CURRY_POWDER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/curry_rice"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KATSU_CURRY.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.TONKATSU.get())
                .addIngredient(Items.POTATO)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.CURRY_POWDER.get())
                .unlockedByAnyIngredient(ModItems.CURRY_POWDER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/katsu_curry"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CARBONARA.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(vectorwing.farmersdelight.common.registry.ModItems.BACON.get())
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .addIngredient(ModItems.BLACK_PEPPER.get())
                .unlockedByAnyIngredient(ModItems.BLACK_PEPPER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/carbonara"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PESTO_PASTA.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.PESTO.get())
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .unlockedByAnyIngredient(ModItems.PESTO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pesto_pasta"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PHO.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RICE_NOODLES.get())
                .addIngredient(CommonTags.Items.FOODS_RAW_BEEF)
                .addIngredient(ModItems.CILANTRO.get())
                .addIngredient(ONIONS)
                .addIngredient(ModItems.BLACK_PEPPER.get())
                .unlockedByAnyIngredient(ModItems.RICE_NOODLES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pho"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MINT_TEA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.MINT.get(), 2)
                .unlockedByAnyIngredient(ModItems.MINT.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/mint_tea"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.HONEY_MUSTARD_CHICKEN.get(), 2)
                .requires(ModItems.FRIED_CHICKEN.get(), 2)
                .requires(ModItems.MUSTARD.get())
                .requires(Items.HONEY_BOTTLE)
                .unlockedBy("has_mustard", has(ModItems.MUSTARD.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BANH_MI.get(), 2)
                .requires(ModItems.BAGUETTE.get())
                .requires(CommonTags.Items.FOODS_COOKED_PORK)
                .requires(ModItems.CILANTRO.get())
                .requires(ModItems.CUCUMBER.get())
                .requires(ModItems.MAYONNAISE.get())
                .unlockedBy("has_cilantro", has(ModItems.CILANTRO.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_MARGHERITA_PIZZA.get())
                .requires(ModItems.RAW_CHEESE_PIZZA.get())
                .requires(ModItems.MOZZARELLA.get())
                .requires(ModItems.BASIL.get(), 2)
                .unlockedBy("has_basil", has(ModItems.BASIL.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.MINT_CHOCOLATE_ICE_CREAM.get())
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(ModItems.CHOCOLATE.get())
                .requires(ModItems.MINT.get())
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_mint", has(ModItems.MINT.get()))
                .save(output);
    }

    /** 채소와 콩 (설계 문서 4.1): 시금치, 애호박, 팥, 완두콩으로 만드는 재료와 요리. */
    private void vegetableAndBeanFoods(RecipeOutput output) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.ZUCCHINI.get()), RecipeCategory.FOOD, ModItems.GRILLED_ZUCCHINI.get(), 0.35F, 200)
                .unlockedBy("has_zucchini", has(ModItems.ZUCCHINI.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.ZUCCHINI.get()), RecipeCategory.FOOD, ModItems.GRILLED_ZUCCHINI.get(), 0.35F, 100)
                .unlockedBy("has_zucchini", has(ModItems.ZUCCHINI.get()))
                .save(output, FarmersElation.id("grilled_zucchini_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.ZUCCHINI.get()), RecipeCategory.FOOD, ModItems.GRILLED_ZUCCHINI.get(), 0.35F, 600)
                .unlockedBy("has_zucchini", has(ModItems.ZUCCHINI.get()))
                .save(output, FarmersElation.id("grilled_zucchini_from_campfire_cooking"));
        grilling(output, "grilled_zucchini", ModItems.ZUCCHINI.get(), ModItems.GRILLED_ZUCCHINI.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_ZUCCHINI_JEON.get(), 3)
                .requires(ModItems.ZUCCHINI.get())
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(Tags.Items.EGGS)
                .unlockedBy("has_zucchini", has(ModItems.ZUCCHINI.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_ZUCCHINI_JEON.get()), RecipeCategory.FOOD, ModItems.ZUCCHINI_JEON.get(), 0.35F, 200)
                .unlockedBy("has_raw_zucchini_jeon", has(ModItems.RAW_ZUCCHINI_JEON.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_ZUCCHINI_JEON.get()), RecipeCategory.FOOD, ModItems.ZUCCHINI_JEON.get(), 0.35F, 100)
                .unlockedBy("has_raw_zucchini_jeon", has(ModItems.RAW_ZUCCHINI_JEON.get()))
                .save(output, FarmersElation.id("zucchini_jeon_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.RAW_ZUCCHINI_JEON.get()), RecipeCategory.FOOD, ModItems.ZUCCHINI_JEON.get(), 0.35F, 600)
                .unlockedBy("has_raw_zucchini_jeon", has(ModItems.RAW_ZUCCHINI_JEON.get()))
                .save(output, FarmersElation.id("zucchini_jeon_from_campfire_cooking"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SPINACH_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.SPINACH.get(), 2)
                .addIngredient(ModItems.DOENJANG.get())
                .addIngredient(ModItems.TOFU.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.SPINACH.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/spinach_soup"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SPINACH_CURRY.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.SPINACH.get(), 2)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .addIngredient(ModItems.CURRY_POWDER.get())
                .unlockedByAnyIngredient(ModItems.SPINACH.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/spinach_curry"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.RED_BEAN_PASTE.get(), 2, 200, 0.35F)
                .addIngredient(ModItems.RED_BEAN.get(), 3)
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.RED_BEAN.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/red_bean_paste"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.RED_BEAN_PORRIDGE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RED_BEAN.get(), 2)
                .addIngredient(RICE)
                .addIngredient(ModItems.RICE_CAKE.get())
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.RED_BEAN.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/red_bean_porridge"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PEA_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.PEAS.get(), 2)
                .addIngredient(Items.POTATO)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.BUTTER.get())
                .unlockedByAnyIngredient(ModItems.PEAS.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pea_soup"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_RED_BEAN_BUN.get(), 2)
                .requires(WHEAT_DOUGH)
                .requires(ModItems.RED_BEAN_PASTE.get())
                .requires(ModItems.BUTTER.get())
                .unlockedBy("has_red_bean_paste", has(ModItems.RED_BEAN_PASTE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_BUNGEOPPANG.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(Tags.Items.EGGS)
                .requires(ModItems.RED_BEAN_PASTE.get())
                .unlockedBy("has_red_bean_paste", has(ModItems.RED_BEAN_PASTE.get()))
                .save(output);
        for (var bake : List.of(List.of(ModItems.RAW_RED_BEAN_BUN, ModItems.RED_BEAN_BUN), List.of(ModItems.RAW_BUNGEOPPANG, ModItems.BUNGEOPPANG))) {
            output.accept(FarmersElation.id("baking/" + bake.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(bake.get(0).get()),
                            new ItemStack(bake.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PATBINGSU.get())
                .requires(Items.ICE)
                .requires(ModItems.RED_BEAN_PASTE.get())
                .requires(ModItems.RICE_CAKE.get())
                .requires(ModItems.CONDENSED_MILK.get())
                .requires(Items.BOWL)
                .unlockedBy("has_red_bean_paste", has(ModItems.RED_BEAN_PASTE.get()))
                .save(output);
    }

    /** 상추, 파프리카, 브로콜리, 귀리, 파인애플, 라즈베리 (설계 문서 4.1)로 만드는 요리. */
    private void saladsAndFruitFoods(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CAESAR_SALAD.get())
                .requires(ModItems.LETTUCE.get(), 2)
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(Tags.Items.FOODS_BREAD)
                .requires(ModItems.MAYONNAISE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_lettuce", has(ModItems.LETTUCE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BLT_SANDWICH.get(), 2)
                .requires(Tags.Items.FOODS_BREAD)
                .requires(Tags.Items.FOODS_BREAD)
                .requires(ModItems.LETTUCE.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get())
                .requires(CommonTags.Items.FOODS_COOKED_BACON)
                .requires(ModItems.MAYONNAISE.get())
                .unlockedBy("has_lettuce", has(ModItems.LETTUCE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PORK_SSAM.get(), 2)
                .requires(ModItems.LETTUCE.get(), 2)
                .requires(CommonTags.Items.FOODS_COOKED_PORK)
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.GOCHUJANG.get())
                .unlockedBy("has_lettuce", has(ModItems.LETTUCE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_STUFFED_BELL_PEPPER.get(), 2)
                .requires(ModItems.BELL_PEPPER.get(), 2)
                .requires(CommonTags.Items.FOODS_RAW_BEEF)
                .requires(ONIONS)
                .requires(ModItems.CHEESE_SLICE.get())
                .unlockedBy("has_bell_pepper", has(ModItems.BELL_PEPPER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_OATMEAL_COOKIE.get(), 4)
                .requires(ModItems.OATS.get(), 2)
                .requires(ModItems.BUTTER.get())
                .requires(Tags.Items.EGGS)
                .requires(Items.SUGAR)
                .unlockedBy("has_oats", has(ModItems.OATS.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_HAWAIIAN_PIZZA.get())
                .requires(ModItems.RAW_CHEESE_PIZZA.get())
                .requires(ModItems.PINEAPPLE.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get())
                .unlockedBy("has_pineapple", has(ModItems.PINEAPPLE.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RASPBERRY_TART.get(), 2)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get())
                .requires(ModItems.WHIPPED_CREAM.get())
                .requires(ModItems.RASPBERRY.get(), 3)
                .unlockedBy("has_raspberry", has(ModItems.RASPBERRY.get()))
                .save(output);
        for (var bake : List.of(List.of(ModItems.RAW_STUFFED_BELL_PEPPER, ModItems.STUFFED_BELL_PEPPER), List.of(ModItems.RAW_OATMEAL_COOKIE, ModItems.OATMEAL_COOKIE))) {
            output.accept(FarmersElation.id("baking/" + bake.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(bake.get(0).get()),
                            new ItemStack(bake.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
        pressing(output, "pineapple_juice", ModItems.PINEAPPLE.get(), ModItems.PINEAPPLE_JUICE.get());
        preserving(output, "raspberry_jam", Ingredient.of(ModItems.RASPBERRY.get()), ModItems.RASPBERRY_JAM.get());
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BROCCOLI_CHEESE_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.BROCCOLI.get(), 2)
                .addIngredient(ModItems.CHEESE_SLICE.get())
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(ONIONS)
                .unlockedByAnyIngredient(ModItems.BROCCOLI.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/broccoli_cheese_soup"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.OATMEAL.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.OATS.get(), 2)
                .addIngredient(Tags.Items.DRINKS_MILK)
                .addIngredient(Items.HONEY_BOTTLE)
                .unlockedByAnyIngredient(ModItems.OATS.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/oatmeal"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PINEAPPLE_FRIED_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.PINEAPPLE.get())
                .addIngredient(vectorwing.farmersdelight.common.registry.ModItems.SMOKED_HAM.get())
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(Items.CARROT)
                .addIngredient(ONIONS)
                .unlockedByAnyIngredient(ModItems.PINEAPPLE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pineapple_fried_rice"));
    }

    /** 순무, 콜리플라워, 아스파라거스, 셀러리, 호밀, 블랙베리 (설계 문서 4.1)로 만드는 요리. */
    private void rootAndRyeFoods(RecipeOutput output) {
        milling(output, "rye_flour", SizedIngredient.of(ModItems.RYE.get(), 2), ModItems.RYE_FLOUR.get(), 2);
        output.accept(FarmersElation.id("kneading/raw_rye_bread"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(ModItems.RYE_FLOUR.get(), 3), SizedIngredient.of(Tags.Items.BUCKETS_WATER, 1), SizedIngredient.of(ModItems.YEAST.get(), 1)),
                        new ItemStack(ModItems.RAW_RYE_BREAD.get(), 2), KneadingRecipe.DEFAULT_KNEADS),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.PASTRAMI_SANDWICH.get(), 2)
                .requires(ModItems.RYE_BREAD.get(), 2)
                .requires(ModItems.SMOKED_BEEF.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(ModItems.MUSTARD.get())
                .unlockedBy("has_rye_bread", has(ModItems.RYE_BREAD.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_CAULIFLOWER_GRATIN.get())
                .requires(ModItems.CAULIFLOWER.get(), 2)
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .requires(ModItems.BUTTER.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(Items.BOWL)
                .unlockedBy("has_cauliflower", has(ModItems.CAULIFLOWER.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get(), 2)
                .requires(ModItems.ASPARAGUS.get(), 2)
                .requires(vectorwing.farmersdelight.common.registry.ModItems.BACON.get())
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get()), RecipeCategory.FOOD, ModItems.BACON_WRAPPED_ASPARAGUS.get(), 0.35F, 200)
                .unlockedBy("has_raw_bacon_wrapped_asparagus", has(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get()), RecipeCategory.FOOD, ModItems.BACON_WRAPPED_ASPARAGUS.get(), 0.35F, 100)
                .unlockedBy("has_raw_bacon_wrapped_asparagus", has(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get()))
                .save(output, FarmersElation.id("bacon_wrapped_asparagus_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get()), RecipeCategory.FOOD, ModItems.BACON_WRAPPED_ASPARAGUS.get(), 0.35F, 600)
                .unlockedBy("has_raw_bacon_wrapped_asparagus", has(ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get()))
                .save(output, FarmersElation.id("bacon_wrapped_asparagus_from_campfire_cooking"));
        grilling(output, "bacon_wrapped_asparagus", ModItems.RAW_BACON_WRAPPED_ASPARAGUS.get(), ModItems.BACON_WRAPPED_ASPARAGUS.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_BLACKBERRY_COBBLER.get(), 2)
                .requires(ModItems.BLACKBERRY.get(), 3)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(ModItems.BUTTER.get())
                .requires(Items.SUGAR)
                .unlockedBy("has_blackberry", has(ModItems.BLACKBERRY.get()))
                .save(output);
        for (var bake : List.of(List.of(ModItems.RAW_RYE_BREAD, ModItems.RYE_BREAD), List.of(ModItems.RAW_CAULIFLOWER_GRATIN, ModItems.CAULIFLOWER_GRATIN),
                List.of(ModItems.RAW_BLACKBERRY_COBBLER, ModItems.BLACKBERRY_COBBLER))) {
            output.accept(FarmersElation.id("baking/" + bake.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(bake.get(0).get()),
                            new ItemStack(bake.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
        preserving(output, "blackberry_jam", Ingredient.of(ModItems.BLACKBERRY.get()), ModItems.BLACKBERRY_JAM.get());
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.POT_AU_FEU.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(CommonTags.Items.FOODS_RAW_BEEF)
                .addIngredient(ModItems.TURNIP.get())
                .addIngredient(ModItems.CELERY.get())
                .addIngredient(Items.CARROT)
                .addIngredient(Items.POTATO)
                .addIngredient(ONIONS)
                .unlockedByAnyIngredient(ModItems.TURNIP.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pot_au_feu"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MINESTRONE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.CELERY.get())
                .addIngredient(vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get())
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/pasta")))
                .addIngredient(Items.CARROT)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.GARLIC.get())
                .unlockedByAnyIngredient(ModItems.CELERY.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/minestrone"));
    }

    /** 허브 (설계 문서 4.1): 로즈마리, 타임, 파슬리, 오레가노, 사프란, 라벤더로 만드는 요리. */
    private void herbFoods(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_ROSEMARY_LAMB_CHOPS.get())
                .requires(RAW_MUTTON)
                .requires(ModItems.ROSEMARY.get())
                .requires(ModItems.GARLIC.get())
                .requires(ModItems.BLACK_PEPPER.get())
                .unlockedBy("has_rosemary", has(ModItems.ROSEMARY.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get()), RecipeCategory.FOOD, ModItems.ROSEMARY_LAMB_CHOPS.get(), 0.35F, 200)
                .unlockedBy("has_raw_rosemary_lamb_chops", has(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get()), RecipeCategory.FOOD, ModItems.ROSEMARY_LAMB_CHOPS.get(), 0.35F, 100)
                .unlockedBy("has_raw_rosemary_lamb_chops", has(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get()))
                .save(output, FarmersElation.id("rosemary_lamb_chops_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get()), RecipeCategory.FOOD, ModItems.ROSEMARY_LAMB_CHOPS.get(), 0.35F, 600)
                .unlockedBy("has_raw_rosemary_lamb_chops", has(ModItems.RAW_ROSEMARY_LAMB_CHOPS.get()))
                .save(output, FarmersElation.id("rosemary_lamb_chops_from_campfire_cooking"));
        grilling(output, "rosemary_lamb_chops", ModItems.RAW_ROSEMARY_LAMB_CHOPS.get(), ModItems.ROSEMARY_LAMB_CHOPS.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.GREEK_SALAD.get())
                .requires(vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get())
                .requires(ModItems.CUCUMBER.get())
                .requires(ModItems.OLIVE.get())
                .requires(ModItems.CHEESE_SLICE.get())
                .requires(ModItems.OREGANO.get())
                .requires(Items.BOWL)
                .unlockedBy("has_oregano", has(ModItems.OREGANO.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_LAVENDER_SHORTBREAD.get(), 4)
                .requires(ModItems.LAVENDER.get())
                .requires(ModItems.WHEAT_FLOUR.get(), 2)
                .requires(ModItems.BUTTER.get())
                .requires(Items.SUGAR)
                .unlockedBy("has_lavender", has(ModItems.LAVENDER.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/lavender_shortbread"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_LAVENDER_SHORTBREAD.get()),
                        new ItemStack(ModItems.LAVENDER_SHORTBREAD.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CREAM_OF_MUSHROOM_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(Items.BROWN_MUSHROOM, 2)
                .addIngredient(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .addIngredient(ModItems.BUTTER.get())
                .addIngredient(ONIONS)
                .addIngredient(ModItems.THYME.get())
                .unlockedByAnyIngredient(ModItems.THYME.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/cream_of_mushroom_soup"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.AGLIO_E_OLIO.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.GARLIC.get(), 2)
                .addIngredient(ModItems.OLIVE_OIL.get())
                .addIngredient(ModItems.CHILI_POWDER.get())
                .addIngredient(ModItems.PARSLEY.get())
                .unlockedByAnyIngredient(ModItems.PARSLEY.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/aglio_e_olio"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PAELLA.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.SAFFRON.get())
                .addIngredient(RAW_FISH)
                .addIngredient(ModItems.BELL_PEPPER.get())
                .addIngredient(ONIONS)
                .addIngredient(vectorwing.farmersdelight.common.registry.ModItems.TOMATO.get())
                .unlockedByAnyIngredient(ModItems.SAFFRON.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/paella"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.LAVENDER_TEA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.LAVENDER.get(), 2)
                .unlockedByAnyIngredient(ModItems.LAVENDER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/lavender_tea"));
    }

    /** 라임, 자두, 감, 석류 (설계 문서 4.2)로 만드는 음식. */
    private void newOrchardFoods(RecipeOutput output) {
        drying(output, "dried_persimmon", Ingredient.of(ModItems.PERSIMMON.get()), ModItems.DRIED_PERSIMMON.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        pressing(output, "pomegranate_juice", ModItems.POMEGRANATE.get(), ModItems.POMEGRANATE_JUICE.get());
        preserving(output, "plum_jam", Ingredient.of(ModItems.PLUM.get()), ModItems.PLUM_JAM.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CEVICHE.get())
                .requires(RAW_FISH)
                .requires(RAW_FISH)
                .requires(ModItems.LIME.get())
                .requires(ONIONS)
                .requires(ModItems.CILANTRO.get())
                .requires(ModItems.CHILI_PEPPER.get())
                .requires(Items.BOWL)
                .unlockedBy("has_lime", has(ModItems.LIME.get()))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.PAD_THAI.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RICE_NOODLES.get())
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.PEANUT.get())
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(ModItems.LIME.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.LIME.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pad_thai"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.POMEGRANATE_CHICKEN.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_CHICKEN)
                .addIngredient(ModItems.POMEGRANATE.get(), 2)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.BLACK_PEPPER.get())
                .unlockedByAnyIngredient(ModItems.POMEGRANATE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/pomegranate_chicken"));
    }

    /** 물가 작물인 연근과 크랜베리 (설계 문서 4.1)로 만드는 음식. */
    private void wetlandFoods(RecipeOutput output) {
        frying(output, "lotus_root_chips", SizedIngredient.of(ModItems.LOTUS_ROOT.get(), 1), ModItems.LOTUS_ROOT_CHIPS.get(), 100);
        pressing(output, "cranberry_juice", ModItems.CRANBERRY.get(), ModItems.CRANBERRY_JUICE.get());
        preserving(output, "cranberry_jam", Ingredient.of(ModItems.CRANBERRY.get()), ModItems.CRANBERRY_JAM.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_CRANBERRY_SCONE.get(), 3)
                .requires(ModItems.CRANBERRY.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get(), 2)
                .requires(ModItems.BUTTER.get())
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .requires(Items.SUGAR)
                .unlockedBy("has_cranberry", has(ModItems.CRANBERRY.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/cranberry_scone"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_CRANBERRY_SCONE.get()),
                        new ItemStack(ModItems.CRANBERRY_SCONE.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BRAISED_LOTUS_ROOT.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.LOTUS_ROOT.get(), 2)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(Items.SUGAR)
                .addIngredient(ModItems.SESAME.get())
                .unlockedByAnyIngredient(ModItems.LOTUS_ROOT.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/braised_lotus_root"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CRANBERRY_CHICKEN.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_CHICKEN)
                .addIngredient(ModItems.CRANBERRY.get(), 2)
                .addIngredient(ModItems.ROSEMARY.get())
                .addIngredient(ModItems.BUTTER.get())
                .unlockedByAnyIngredient(ModItems.CRANBERRY.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/cranberry_chicken"));
    }

    /** 망고, 아몬드, 호두, 밤 (설계 문서 4.2)으로 만드는 음식. */
    private void mangoAndNutFoods(RecipeOutput output) {
        pressing(output, "mango_juice", ModItems.MANGO.get(), ModItems.MANGO_JUICE.get());
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.CHESTNUT.get()), RecipeCategory.FOOD, ModItems.ROASTED_CHESTNUTS.get(), 0.35F, 200)
                .unlockedBy("has_chestnut", has(ModItems.CHESTNUT.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.CHESTNUT.get()), RecipeCategory.FOOD, ModItems.ROASTED_CHESTNUTS.get(), 0.35F, 100)
                .unlockedBy("has_chestnut", has(ModItems.CHESTNUT.get()))
                .save(output, FarmersElation.id("roasted_chestnuts_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.CHESTNUT.get()), RecipeCategory.FOOD, ModItems.ROASTED_CHESTNUTS.get(), 0.35F, 600)
                .unlockedBy("has_chestnut", has(ModItems.CHESTNUT.get()))
                .save(output, FarmersElation.id("roasted_chestnuts_from_campfire_cooking"));
        grilling(output, "roasted_chestnuts", ModItems.CHESTNUT.get(), ModItems.ROASTED_CHESTNUTS.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_ALMOND_COOKIE.get(), 4)
                .requires(ModItems.ALMOND.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(ModItems.BUTTER.get())
                .requires(Items.SUGAR)
                .unlockedBy("has_almond", has(ModItems.ALMOND.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_WALNUT_PASTRY.get(), 3)
                .requires(ModItems.WALNUT.get())
                .requires(ModItems.WHEAT_FLOUR.get())
                .requires(Tags.Items.EGGS)
                .requires(ModItems.RED_BEAN_PASTE.get())
                .unlockedBy("has_walnut", has(ModItems.WALNUT.get()))
                .save(output);
        for (var bake : List.of(List.of(ModItems.RAW_ALMOND_COOKIE, ModItems.ALMOND_COOKIE), List.of(ModItems.RAW_WALNUT_PASTRY, ModItems.WALNUT_PASTRY))) {
            output.accept(FarmersElation.id("baking/" + bake.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(bake.get(0).get()),
                            new ItemStack(bake.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MANGO_STICKY_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.MANGO.get())
                .addIngredient(net.neoforged.neoforge.common.crafting.CompoundIngredient.of(Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk"))), Ingredient.of(ModItems.COCONUT_MILK.get())))
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.MANGO.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/mango_sticky_rice"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.CHESTNUT_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.CHESTNUT.get(), 2)
                .unlockedByAnyIngredient(ModItems.CHESTNUT.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/chestnut_rice"));
    }

    /** 바나나, 코코넛, 키위, 죽순, 해바라기씨, 머스크멜론 (설계 문서 4.1, 4.2)으로 만드는 음식. */
    private void tropicalAndNewCropFoods(RecipeOutput output) {
        pressing(output, "coconut_milk", ModItems.COCONUT.get(), ModItems.COCONUT_MILK.get());
        pressing(output, "kiwi_juice", ModItems.KIWI.get(), ModItems.KIWI_JUICE.get());
        pressing(output, "muskmelon_juice", ModItems.MUSKMELON_SLICE.get(), ModItems.MUSKMELON_JUICE.get());
        output.accept(FarmersElation.id("pressing/sunflower_oil"),
                new PressingRecipe(SizedIngredient.of(ModItems.SUNFLOWER_SEEDS.get(), 4), Ingredient.of(Items.GLASS_BOTTLE),
                        new ItemStack(ModItems.SUNFLOWER_OIL.get()), PressingRecipe.DEFAULT_TURNS),
                null);
        // 바나나 우유: 양동이 하나로 세 병을 담는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BANANA_MILK.get(), 3)
                .requires(ModItems.BANANA.get(), 2)
                .requires(Tags.Items.BUCKETS_MILK)
                .requires(Items.SUGAR)
                .requires(Items.GLASS_BOTTLE, 3)
                .unlockedBy("has_banana", has(ModItems.BANANA.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.SUNFLOWER_SEEDS.get()), RecipeCategory.FOOD, ModItems.ROASTED_SUNFLOWER_SEEDS.get(), 0.35F, 200)
                .unlockedBy("has_sunflower_seeds", has(ModItems.SUNFLOWER_SEEDS.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.SUNFLOWER_SEEDS.get()), RecipeCategory.FOOD, ModItems.ROASTED_SUNFLOWER_SEEDS.get(), 0.35F, 100)
                .unlockedBy("has_sunflower_seeds", has(ModItems.SUNFLOWER_SEEDS.get()))
                .save(output, FarmersElation.id("roasted_sunflower_seeds_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.SUNFLOWER_SEEDS.get()), RecipeCategory.FOOD, ModItems.ROASTED_SUNFLOWER_SEEDS.get(), 0.35F, 600)
                .unlockedBy("has_sunflower_seeds", has(ModItems.SUNFLOWER_SEEDS.get()))
                .save(output, FarmersElation.id("roasted_sunflower_seeds_from_campfire_cooking"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_BANANA_BREAD.get(), 2)
                .requires(ModItems.BANANA.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get(), 2)
                .requires(ModItems.BUTTER.get())
                .requires(Tags.Items.EGGS)
                .requires(Items.SUGAR)
                .unlockedBy("has_banana", has(ModItems.BANANA.get()))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_MELON_BREAD.get(), 2)
                .requires(ModItems.MUSKMELON_SLICE.get(), 2)
                .requires(ModItems.WHEAT_FLOUR.get(), 2)
                .requires(ModItems.BUTTER.get())
                .requires(Tags.Items.EGGS)
                .requires(Items.SUGAR)
                .unlockedBy("has_muskmelon_slice", has(ModItems.MUSKMELON_SLICE.get()))
                .save(output);
        for (var bake : List.of(List.of(ModItems.RAW_BANANA_BREAD, ModItems.BANANA_BREAD), List.of(ModItems.RAW_MELON_BREAD, ModItems.MELON_BREAD))) {
            output.accept(FarmersElation.id("baking/" + bake.get(1).getId().getPath()),
                    new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(bake.get(0).get()),
                            new ItemStack(bake.get(1).get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                    null);
        }
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.GREEN_CURRY.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_CHICKEN)
                .addIngredient(ModItems.COCONUT_MILK.get())
                .addIngredient(ModItems.BASIL.get())
                .addIngredient(ModItems.CHILI_PEPPER.get())
                .addIngredient(ModItems.GARLIC.get())
                .unlockedByAnyIngredient(ModItems.COCONUT_MILK.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/green_curry"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.BAMBOO_SHOOT_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.BAMBOO_SHOOT.get())
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.BAMBOO_SHOOT.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/bamboo_shoot_rice"));
        // 머스크멜론: 바닐라 수박처럼 조각 하나에 씨앗 하나, 조각 아홉이면 머스크멜론, 도마에서 조각 아홉.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MUSKMELON_SEEDS.get())
                .requires(ModItems.MUSKMELON_SLICE.get())
                .unlockedBy("has_muskmelon_slice", has(ModItems.MUSKMELON_SLICE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.MUSKMELON.get())
                .pattern("###").pattern("###").pattern("###")
                .define('#', ModItems.MUSKMELON_SLICE.get())
                .unlockedBy("has_muskmelon_slice", has(ModItems.MUSKMELON_SLICE.get()))
                .save(output);
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.MUSKMELON.get()), Ingredient.of(KNIVES),
                        ModItems.MUSKMELON_SLICE.get(), 9)
                .build(output, FarmersElation.id("cutting/muskmelon"));
    }

    /** 계피와 바닐라 (설계 문서 4.4): 원목 켜기와 껍질 벗기기, 꼬투리 말리기, 그것으로 만드는 음식. */
    private void cinnamonAndVanillaFoods(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Items.JUNGLE_PLANKS, 4)
                .requires(ModItemTagsProvider.CINNAMON_LOGS)
                .group("planks")
                .unlockedBy("has_cinnamon_log", has(ModItemTagsProvider.CINNAMON_LOGS))
                .save(output, FarmersElation.id("jungle_planks_from_cinnamon_logs"));
        // FD가 바닐라 원목을 벗기듯 도마에서도 벗긴다. 손으로 벗길 때의 가장 많은 만큼 나온다.
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(ModItems.CINNAMON_LOG.get()), Ingredient.of(ItemTags.AXES),
                        ModItems.STRIPPED_CINNAMON_LOG.get())
                .addResult(ModItems.CINNAMON.get(), me.moonscenty.farmerselation.block.CinnamonLogBlock.MAX_BARK)
                .addSound(net.minecraft.sounds.SoundEvents.AXE_STRIP)
                .build(output, FarmersElation.id("cutting/cinnamon_log"));
        drying(output, "vanilla_bean", Ingredient.of(ModItems.VANILLA_POD.get()), ModItems.VANILLA_BEAN.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_CINNAMON_ROLL.get(), 2)
                .requires(ModItems.CINNAMON.get())
                .requires(WHEAT_DOUGH)
                .requires(ModItems.BUTTER.get())
                .requires(Items.SUGAR)
                .unlockedBy("has_cinnamon", has(ModItems.CINNAMON.get()))
                .save(output);
        output.accept(FarmersElation.id("baking/cinnamon_roll"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_CINNAMON_ROLL.get()),
                        new ItemStack(ModItems.CINNAMON_ROLL.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.RAW_HOTTEOK.get(), 2)
                .requires(ModItems.CINNAMON.get())
                .requires(WHEAT_DOUGH)
                .requires(ModItems.WALNUT.get())
                .requires(Items.SUGAR)
                .unlockedBy("has_cinnamon", has(ModItems.CINNAMON.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_HOTTEOK.get()), RecipeCategory.FOOD, ModItems.HOTTEOK.get(), 0.35F, 200)
                .unlockedBy("has_raw_hotteok", has(ModItems.RAW_HOTTEOK.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.RAW_HOTTEOK.get()), RecipeCategory.FOOD, ModItems.HOTTEOK.get(), 0.35F, 100)
                .unlockedBy("has_raw_hotteok", has(ModItems.RAW_HOTTEOK.get()))
                .save(output, FarmersElation.id("hotteok_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.RAW_HOTTEOK.get()), RecipeCategory.FOOD, ModItems.HOTTEOK.get(), 0.35F, 600)
                .unlockedBy("has_raw_hotteok", has(ModItems.RAW_HOTTEOK.get()))
                .save(output, FarmersElation.id("hotteok_from_campfire_cooking"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.EGG_DIPPED_BREAD.get(), 2)
                .requires(Items.BREAD, 2)
                .requires(Tags.Items.EGGS)
                .requires(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "drinks/milk")))
                .requires(ModItems.CINNAMON.get())
                .unlockedBy("has_cinnamon", has(ModItems.CINNAMON.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.EGG_DIPPED_BREAD.get()), RecipeCategory.FOOD, ModItems.FRENCH_TOAST.get(), 0.35F, 200)
                .unlockedBy("has_egg_dipped_bread", has(ModItems.EGG_DIPPED_BREAD.get()))
                .save(output);
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.EGG_DIPPED_BREAD.get()), RecipeCategory.FOOD, ModItems.FRENCH_TOAST.get(), 0.35F, 100)
                .unlockedBy("has_egg_dipped_bread", has(ModItems.EGG_DIPPED_BREAD.get()))
                .save(output, FarmersElation.id("french_toast_from_smoking"));
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.EGG_DIPPED_BREAD.get()), RecipeCategory.FOOD, ModItems.FRENCH_TOAST.get(), 0.35F, 600)
                .unlockedBy("has_egg_dipped_bread", has(ModItems.EGG_DIPPED_BREAD.get()))
                .save(output, FarmersElation.id("french_toast_from_campfire_cooking"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SUJEONGGWA.get(), 1, 100, 0.35F, Items.GLASS_BOTTLE)
                .addIngredient(ModItems.CINNAMON.get())
                .addIngredient(ModItems.GINGER.get())
                .addIngredient(ModItems.DRIED_PERSIMMON.get())
                .addIngredient(Items.SUGAR)
                .unlockedByAnyIngredient(ModItems.CINNAMON.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.DRINKS)
                .save(output, FarmersElation.id("cooking/sujeonggwa"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.VANILLA_ICE_CREAM.get())
                .requires(ModItems.VANILLA_CREAM.get())
                .requires(Items.ICE)
                .requires(Items.BOWL)
                .unlockedBy("has_vanilla_bean", has(ModItems.VANILLA_BEAN.get()))
                .save(output);
        // 바닐라 밀크셰이크: 딸기 밀크셰이크처럼 양동이 하나로 세 병을 담는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.VANILLA_MILKSHAKE.get(), 3)
                .requires(ModItems.VANILLA_BEAN.get())
                .requires(Tags.Items.BUCKETS_MILK)
                .requires(Items.SUGAR)
                .requires(Items.SNOWBALL)
                .requires(Items.GLASS_BOTTLE, 3)
                .unlockedBy("has_vanilla_bean", has(ModItems.VANILLA_BEAN.get()))
                .save(output);
    }

    /** 중국 요리 (설계 문서 11.1): 콩으로 두부를 만들고, 냄비에 마파두부, 탕수육, 마라탕을 끓인다. */
    private void chineseFoods(RecipeOutput output) {
        // 두부: 물 양동이는 빈 양동이로 돌아온다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.TOFU.get(), 2, 200, 1.0F)
                .addIngredient(ModItems.SOYBEAN.get(), 3)
                .addIngredient(Items.WATER_BUCKET)
                .unlockedByAnyIngredient(ModItems.SOYBEAN.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MISC)
                .save(output, FarmersElation.id("cooking/tofu"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MAPO_TOFU.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.TOFU.get(), 2)
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(ModItems.CHILI_POWDER.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .addIngredient(ModItems.GARLIC.get())
                .unlockedByAnyIngredient(ModItems.TOFU.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/mapo_tofu"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.YANGZHOU_FRIED_RICE.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(ModItems.GREEN_ONION.get())
                .addIngredient(ModItems.SOY_SAUCE.get())
                .unlockedByAnyIngredient(ModItems.SOY_SAUCE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/yangzhou_fried_rice"));
        // 짜장면: 춘장 대신 된장을 설탕과 함께 볶는다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.JAJANGMYEON.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.DOENJANG.get())
                .addIngredient(Items.SUGAR)
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.CUCUMBER.get())
                .unlockedByAnyIngredient(ModItems.DOENJANG.get(), ModItems.RAW_NOODLES.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/jajangmyeon"));
        // 탕수육: 튀긴 돼지고기(돈카츠)에 설탕과 간장 소스, 당근과 오이.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.SWEET_AND_SOUR_PORK.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.TONKATSU.get())
                .addIngredient(Items.SUGAR)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(Items.CARROT)
                .addIngredient(ModItems.CUCUMBER.get())
                .unlockedByAnyIngredient(ModItems.TONKATSU.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/sweet_and_sour_pork"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.MALATANG.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAW_NOODLES.get())
                .addIngredient(ModItems.TOFU.get())
                .addIngredient(ModItems.CHILI_POWDER.get())
                .addIngredient(ModItems.NAPA_CABBAGE.get())
                .addIngredient(Items.BROWN_MUSHROOM)
                .addIngredient(Items.BEEF)
                .unlockedByAnyIngredient(ModItems.TOFU.get(), ModItems.CHILI_POWDER.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/malatang"));
    }

    /** 일본 요리 (설계 문서 11.1): 제작대 주먹밥, 냄비 우동·라멘·가츠동, 튀김솥 돈카츠·덴푸라. */
    private void japaneseFoods(RecipeOutput output) {
        // 쌀밥 그릇은 FD 초밥처럼 제작대에 남는다.
        Item cookedRice = vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.ONIGIRI.get(), 2)
                .requires(cookedRice)
                .requires(COOKED_FISH)
                .requires(Items.DRIED_KELP)
                .unlockedBy("has_cooked_rice", has(cookedRice))
                .save(output);
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.UDON.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.UDON_NOODLES.get())
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(Items.DRIED_KELP)
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.UDON_NOODLES.get(), ModItems.SOY_SAUCE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/udon"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.RAMEN.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(ModItems.RAMEN_NOODLES.get())
                .addIngredient(CommonTags.Items.FOODS_RAW_PORK)
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .addIngredient(ModItems.GREEN_ONION.get())
                .unlockedByAnyIngredient(ModItems.RAMEN_NOODLES.get(), ModItems.SOY_SAUCE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/ramen"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.KATSUDON.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.TONKATSU.get())
                .addIngredient(Tags.Items.EGGS)
                .addIngredient(ONIONS)
                .addIngredient(ModItems.SOY_SAUCE.get())
                .unlockedByAnyIngredient(ModItems.TONKATSU.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/katsudon"));
        // 돈카츠는 베이컨이 아닌 통돼지고기로만 (공용 날돼지고기 태그에는 FD 베이컨이 든다).
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BATTERED_PORK.get())
                .requires(Items.PORKCHOP)
                .requires(ModItems.WHEAT_FLOUR.get())
                .unlockedBy("has_wheat_flour", has(ModItems.WHEAT_FLOUR.get()))
                .unlockedBy("has_porkchop", has(Items.PORKCHOP))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.BATTERED_TEMPURA.get(), 2)
                .requires(RAW_FISH)
                .requires(Tags.Items.FOODS_VEGETABLE)
                .requires(ModItems.WHEAT_FLOUR.get())
                .unlockedBy("has_wheat_flour", has(ModItems.WHEAT_FLOUR.get()))
                .unlockedBy("has_raw_fish", has(RAW_FISH))
                .save(output);
        frying(output, "tonkatsu", SizedIngredient.of(ModItems.BATTERED_PORK.get(), 1), ModItems.TONKATSU.get(),
                FryingRecipe.DEFAULT_PROCESSING_TIME);
        frying(output, "tempura", SizedIngredient.of(ModItems.BATTERED_TEMPURA.get(), 1), ModItems.TEMPURA.get(),
                FryingRecipe.DEFAULT_PROCESSING_TIME);
    }

    /** 사막 작물 요리 (설계 문서 4.1 사막 작물): 건조대·압착기·보존용 항아리 가공품과 샐러드·타르트·강정·스무디. */
    private void desertCropFoods(RecipeOutput output) {
        drying(output, "dried_date", Ingredient.of(ModItems.DATE.get()), ModItems.DRIED_DATE.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        drying(output, "dried_fig", Ingredient.of(ModItems.FIG.get()), ModItems.DRIED_FIG.get(), DryingRecipe.DEFAULT_PROCESSING_TIME);
        pressing(output, "dragon_fruit_juice", ModItems.DRAGON_FRUIT.get(), ModItems.DRAGON_FRUIT_JUICE.get());
        pressing(output, "aloe_juice", ModItems.ALOE.get(), ModItems.ALOE_JUICE.get());
        preserving(output, "fig_jam", Ingredient.of(ModItems.FIG.get()), ModItems.FIG_JAM.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DESERT_FRUIT_SALAD.get())
                .requires(ModItems.DRAGON_FRUIT.get())
                .requires(ModItems.FIG.get())
                .requires(ModItems.DATE.get())
                .requires(Items.MELON_SLICE)
                .requires(Items.BOWL)
                .unlockedBy("has_dragon_fruit", has(ModItems.DRAGON_FRUIT.get()))
                .save(output);
        // 무화과 타르트: 반죽대에서 반죽에 무화과 둘과 설탕을 얹고, 화덕에 굽는다.
        output.accept(FarmersElation.id("kneading/raw_fig_tart"),
                new KneadingRecipe(
                        List.of(SizedIngredient.of(WHEAT_DOUGH, 1), SizedIngredient.of(ModItems.FIG.get(), 2),
                                SizedIngredient.of(Items.SUGAR, 1)),
                        new ItemStack(ModItems.RAW_FIG_TART.get()), KneadingRecipe.DEFAULT_KNEADS),
                null);
        output.accept(FarmersElation.id("baking/fig_tart"),
                new BakingRecipe("", CookingBookCategory.FOOD, Ingredient.of(ModItems.RAW_FIG_TART.get()),
                        new ItemStack(ModItems.FIG_TART.get()), 0.35F, BakingRecipe.DEFAULT_COOKING_TIME),
                null);
        // 대추야자 꿀 강정: 꿀병의 빈 병은 제작대에 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DATE_HONEY_BAR.get(), 3)
                .requires(ModItems.DRIED_DATE.get())
                .requires(ModItems.DRIED_DATE.get())
                .requires(Items.HONEY_BOTTLE)
                .requires(Items.WHEAT)
                .unlockedBy("has_dried_date", has(ModItems.DRIED_DATE.get()))
                .save(output);
        // 용과 스무디: 우유 양동이는 빈 양동이로 남는다. 빈 병 셋에 나눠 담는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.DRAGON_FRUIT_SMOOTHIE.get(), 3)
                .requires(ModItems.DRAGON_FRUIT.get())
                .requires(ModItems.DRAGON_FRUIT.get())
                .requires(Tags.Items.BUCKETS_MILK)
                .requires(Items.SUGAR)
                .requires(Items.GLASS_BOTTLE)
                .requires(Items.GLASS_BOTTLE)
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("has_dragon_fruit", has(ModItems.DRAGON_FRUIT.get()))
                .save(output);
        // 밀크셰이크: 눈덩이로 차갑게. 용과 스무디처럼 빈 병 셋에 나눠 담고 양동이가 남는다.
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.STRAWBERRY_MILKSHAKE.get(), 3)
                .requires(ModItems.STRAWBERRY.get(), 2)
                .requires(Tags.Items.BUCKETS_MILK)
                .requires(Items.SUGAR)
                .requires(Items.SNOWBALL)
                .requires(Items.GLASS_BOTTLE, 3)
                .unlockedBy("has_milk", has(Tags.Items.BUCKETS_MILK))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CHOCOLATE_MILKSHAKE.get(), 3)
                .requires(Items.COCOA_BEANS, 2)
                .requires(Tags.Items.BUCKETS_MILK)
                .requires(Items.SUGAR)
                .requires(Items.SNOWBALL)
                .requires(Items.GLASS_BOTTLE, 3)
                .unlockedBy("has_milk", has(Tags.Items.BUCKETS_MILK))
                .save(output);
        // FD 요리 냄비: 고기·채소·쌀은 공용 태그라 다른 모드 재료도 받는다.
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.DATE_MUTTON_STEW.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_MUTTON)
                .addIngredient(ModItems.DRIED_DATE.get())
                .addIngredient(ONIONS)
                .addIngredient(Tags.Items.CROPS_CARROT)
                .unlockedByAnyIngredient(ModItems.DRIED_DATE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/date_mutton_stew"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.ALOE_CHICKEN_SOUP.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RAW_CHICKEN)
                .addIngredient(ModItems.ALOE.get(), 2)
                .addIngredient(ONIONS)
                .unlockedByAnyIngredient(ModItems.ALOE.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/aloe_chicken_soup"));
        CookingPotRecipeBuilder.cookingPotRecipe(ModItems.DRIED_FRUIT_PILAF.get(), 1, 200, 1.0F, Items.BOWL)
                .addIngredient(RICE)
                .addIngredient(ModItems.DRIED_DATE.get())
                .addIngredient(ModItems.DRIED_FIG.get())
                .addIngredient(ONIONS)
                .unlockedByAnyIngredient(ModItems.DRIED_DATE.get(), ModItems.DRIED_FIG.get())
                .setRecipeBookTab(CookingPotRecipeBookTab.MEALS)
                .save(output, FarmersElation.id("cooking/dried_fruit_pilaf"));
    }

    /** 야생 작물과 야생 포도 덤불을 썰 때 나오는 염료: 꽃이나 열매 색을 따른다. */
    private static final Map<DyeColor, List<String>> WILD_CROP_DYES = Map.ofEntries(
            Map.entry(DyeColor.WHITE, List.of("cauliflower", "cilantro", "tea", "sesame", "garlic", "green_onion", "starlight_wheat")),
            Map.entry(DyeColor.LIGHT_GRAY, List.of("ash_wheat", "ash_mushroom", "ghost_mushroom")),
            Map.entry(DyeColor.BLACK, List.of("blackberry", "peppercorn", "black_grape")),
            Map.entry(DyeColor.BROWN, List.of("rye", "oats", "date", "coffee")),
            Map.entry(DyeColor.RED, List.of("cranberry", "bell_pepper", "red_bean", "chili_pepper", "strawberry", "ginger", "crimson_apple", "blood_onion", "red_grape",
                    "crimson_grape")),
            Map.entry(DyeColor.ORANGE, List.of("saffron", "flame_pepper", "magma_tomato", "ash_potato", "infernal_date", "golden_grape")),
            Map.entry(DyeColor.YELLOW, List.of("sunflower_seeds", "pineapple", "zucchini", "mustard_seed", "peanut", "corn", "barley", "napa_cabbage", "cucumber", "golden_root", "blaze_corn",
                    "starflower_herb", "muscat_grape")),
            Map.entry(DyeColor.LIME, List.of("bamboo_shoot", "celery", "lettuce", "peas", "mint", "soybean", "hops", "white_grape")),
            Map.entry(DyeColor.GREEN, List.of("kiwi", "parsley", "asparagus", "broccoli", "spinach", "basil", "aloe", "ender_pepper")),
            Map.entry(DyeColor.CYAN, List.of("warped_cucumber", "warped_cabbage", "soul_grape")),
            Map.entry(DyeColor.LIGHT_BLUE, List.of("rosemary", "soul_carrot", "soul_berry", "moonlight_carrot", "moonlight_berry",
                    "crystal_lotus_root", "frost_grape")),
            Map.entry(DyeColor.BLUE, List.of("blueberry", "blue_flame_pepper", "void_mushroom", "starlight_grape")),
            Map.entry(DyeColor.PURPLE, List.of("lavender", "turnip", "eggplant", "fig", "void_potato", "chorus_tomato", "void_rice", "void_berry", "wild_grape",
                    "void_grape")),
            Map.entry(DyeColor.MAGENTA, List.of("oregano", "sweet_potato", "radish", "dragon_fruit", "galaxy_mushroom")),
            Map.entry(DyeColor.PINK, List.of("lotus_root", "thyme", "raspberry", "starlight_strawberry", "dragon_berry", "pink_grape")));

    /** FD 도마: 모든 야생 작물과 포도 덤불을 FD 야생 작물처럼 썬다. 염료를 정하지 않은 작물이 있으면 데이터 생성이 멈춘다. */
    private static void wildCropCutting(RecipeOutput output) {
        for (CropSet set : CropSet.ALL) {
            cutWildCrop(output, "wild_" + set.name(), set.wild().get(), set.seed().get(), set.product().get(), wildCropDye(set.name()));
        }
        for (GrapeBushSet set : GrapeBushSet.ALL) {
            cutWildCrop(output, set.name() + "_bush", set.bush().get(), set.grape().get(), set.grape().get(), wildCropDye(set.name()));
        }
    }

    private static Item wildCropDye(String crop) {
        return WILD_CROP_DYES.entrySet().stream().filter(e -> e.getValue().contains(crop)).findFirst()
                .map(e -> (Item) DyeItem.byColor(e.getKey()))
                .orElseThrow(() -> new IllegalStateException("야생 작물 염료가 없음: " + crop));
    }

    /** 야생 작물 하나를 칼로 썰어 심을 것 1, 20%로 수확물 1 (FD 야생 토마토와 같다), 염료 1. */
    private static void cutWildCrop(RecipeOutput output, String name, ItemLike wild, ItemLike seed, ItemLike crop, ItemLike dye) {
        CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(wild), Ingredient.of(KNIVES), seed, 1)
                .addResultWithChance(crop, 0.2F)
                .addResult(dye)
                .build(output, FarmersElation.id("cutting/" + name));
    }

    private static void preserving(RecipeOutput output, String name, Ingredient fruit, ItemLike jam) {
        output.accept(FarmersElation.id("preserving/" + name),
                new PreservingRecipe(fruit, new ItemStack(jam, 4), PreservingRecipe.DEFAULT_PROCESSING_TIME), null);
    }

    private static void grilling(RecipeOutput output, String name, ItemLike ingredient, ItemLike result) {
        output.accept(FarmersElation.id("grilling/" + name), new GrillingRecipe(Ingredient.of(ingredient),
                new ItemStack(result), GrillingRecipe.DEFAULT_PROCESSING_TIME), null);
    }

    private static void jarFermenting(RecipeOutput output, String name, ItemLike ingredient, ItemLike result, int time) {
        output.accept(FarmersElation.id("jar_fermenting/" + name),
                new JarFermentingRecipe(Ingredient.of(ingredient), new ItemStack(result), time), null);
    }

    private static void drying(RecipeOutput output, String name, Ingredient ingredient, ItemLike result, int time) {
        output.accept(FarmersElation.id("drying/" + name), new DryingRecipe(ingredient, new ItemStack(result), time),
                null);
    }

    private static void frying(RecipeOutput output, String name, SizedIngredient ingredient, ItemLike result,
                               int time) {
        output.accept(FarmersElation.id("frying/" + name),
                new FryingRecipe(ingredient, new ItemStack(result), time, FryingRecipe.DEFAULT_OIL), null);
    }

    /** FD가 만드는 공통 태그: 날닭고기(닭고기, FD 닭고기 조각), 양파. */
    private static final TagKey<Item> RAW_CHICKEN =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/raw_chicken"));
    /** FD가 만드는 공통 태그: 독 없는 날생선(대구·연어와 조각), 익힌 생선. */
    private static final TagKey<Item> RAW_FISH =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/safe_raw_fish"));
    private static final TagKey<Item> COOKED_FISH =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/cooked_fish"));
    private static final TagKey<Item> RAW_BEEF =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/raw_beef"));
    /** 이 모드의 보리 태그 (다른 모드의 보리도 받는다). */
    private static final TagKey<Item> BARLEY =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/barley"));
    private static final TagKey<Item> RAW_MUTTON =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/raw_mutton"));
    private static final TagKey<Item> ONIONS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/onion"));
    /** FD가 만드는 공통 태그: 날고기(닭·돼지·소·양), 양배추(통·잎), 쌀. */
    private static final TagKey<Item> RAW_MEAT =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/raw_meat"));
    private static final TagKey<Item> CABBAGES =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/cabbage"));
    private static final TagKey<Item> RICE =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/rice"));
    /** FD가 만드는 공통 태그: 밀 반죽. */
    /** FD 칼 (c:tools/knife). FD 도마 레시피가 쓰는 것과 같다. */
    private static final TagKey<Item> KNIVES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));
    private static final TagKey<Item> WHEAT_DOUGH =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "foods/dough/wheat"));

    /**
     * 수확물 1개 -> 씨앗 (바닐라 호박 -> 호박씨와 같은 무형 제작). 대두는 수확물을 그대로 심으므로 없다.
     * 개수: 마늘 한 통은 여러 쪽으로 쪼개지니 4, 고추·화염고추·마그마 토마토·옥수수·대파·오이는 2, 보리·재밀·딸기·배추·무는 1.
     */
    private static void seeds(RecipeOutput output) {
        Map<String, Integer> counts = Map.ofEntries(
                Map.entry("garlic", 4),
                Map.entry("chili_pepper", 2),
                Map.entry("flame_pepper", 2),
                Map.entry("magma_tomato", 2),
                Map.entry("ash_wheat", 1),
                Map.entry("chorus_tomato", 2),
                Map.entry("starlight_wheat", 1),
                Map.entry("ender_pepper", 2),
                Map.entry("starlight_strawberry", 1),
                Map.entry("crimson_apple", 1),
                Map.entry("warped_cucumber", 2),
                Map.entry("warped_cabbage", 1),
                Map.entry("blue_flame_pepper", 2),
                Map.entry("corn", 2),
                Map.entry("blaze_corn", 2),
                Map.entry("barley", 1),
                Map.entry("strawberry", 1),
                Map.entry("napa_cabbage", 1),
                Map.entry("radish", 1),
                Map.entry("green_onion", 2),
                Map.entry("cucumber", 2),
                Map.entry("hops", 2),
                Map.entry("kiwi", 2),
                Map.entry("tea", 2),
                Map.entry("coffee", 2),
                Map.entry("eggplant", 2),
                Map.entry("thyme", 2),
                Map.entry("parsley", 2),
                Map.entry("oregano", 2),
                Map.entry("saffron", 1),
                Map.entry("turnip", 2),
                Map.entry("cauliflower", 2),
                Map.entry("asparagus", 2),
                Map.entry("celery", 2),
                Map.entry("lettuce", 2),
                Map.entry("bell_pepper", 2),
                Map.entry("broccoli", 2),
                Map.entry("spinach", 2),
                Map.entry("zucchini", 2),
                Map.entry("basil", 2),
                Map.entry("cilantro", 2),
                Map.entry("date", 1),
                Map.entry("dragon_fruit", 2),
                Map.entry("fig", 2));
        for (CropSet set : CropSet.ALL) {
            if (set.seedIsProduct()) {
                continue;
            }
            Integer count = counts.get(set.name());
            if (count == null) {
                throw new IllegalStateException("씨앗 개수가 정해지지 않은 작물: " + set.name());
            }
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, set.seed().get(), count)
                    .requires(set.product().get())
                    .unlockedBy("has_" + set.name(), has(set.product().get()))
                    .save(output);
        }
    }

    private static void greenhouseGlass(RecipeOutput output, ItemLike glass, ItemLike core) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, glass, 8)
                .pattern("GGG")
                .pattern("GCG")
                .pattern("GGG")
                .define('G', Items.GLASS)
                .define('C', core)
                .unlockedBy("has_" + BuiltInRegistries.ITEM.getKey(core.asItem()).getPath(), has(core))
                .save(output);
    }

    private static void milling(RecipeOutput output, String name, SizedIngredient input, ItemLike result, int count) {
        output.accept(FarmersElation.id("milling/" + name),
                new MillingRecipe(input, new ItemStack(result, count), MillingRecipe.DEFAULT_PROCESSING_TIME),
                null);
    }
}
