package me.moonscenty.farmerselation.gametest;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.EnderHiveBlock;
import me.moonscenty.farmerselation.block.CheeseStationBlock;
import me.moonscenty.farmerselation.block.CompostBinBlock;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.ButterChurnBlockEntity;
import me.moonscenty.farmerselation.block.entity.CheeseStationBlockEntity;
import me.moonscenty.farmerselation.block.entity.CompostBinBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineCoolerBlockEntity;
import me.moonscenty.farmerselation.block.entity.YeastCultivatorBlockEntity;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.recipe.BottlingRecipe;
import me.moonscenty.farmerselation.recipe.CheeseMakingRecipe;
import me.moonscenty.farmerselation.recipe.ChillingRecipe;
import me.moonscenty.farmerselation.recipe.ChurningRecipe;
import me.moonscenty.farmerselation.recipe.CompostingRecipe;
import me.moonscenty.farmerselation.recipe.CulturingRecipe;
import me.moonscenty.farmerselation.recipe.HoneyMakingRecipe;
import me.moonscenty.farmerselation.recipe.WineAgingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 장비의 시간·횟수·재료가 모두 레시피에서 오는지. 모드팩이 레시피를 바꾸거나 지웠을 때의 동작과 옛 저장 데이터도 본다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MachineRecipeGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private MachineRecipeGameTests() {
    }

    private static Set<RecipeType<?>> machineTypes() {
        return Set.of(ModRecipes.CHURNING.get(), ModRecipes.CHEESE_MAKING.get(), ModRecipes.CULTURING.get(), ModRecipes.COMPOSTING.get(),
                ModRecipes.HONEY_MAKING.get(), ModRecipes.CHILLING.get(), ModRecipes.BOTTLING.get(), ModRecipes.WINE_AGING.get());
    }

    /** 장비 레시피를 모두 치우고 recipes만 남긴 채 body를 돌린 뒤 되돌린다. 한 틱 안에서 끝나므로 다른 테스트는 못 느낀다. */
    private static void with(GameTestHelper helper, List<Recipe<?>> recipes, Runnable body) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        List<RecipeHolder<?>> before = List.copyOf(manager.getRecipes());
        Set<RecipeType<?>> machines = machineTypes();
        List<RecipeHolder<?>> changed = before.stream().filter(holder -> !machines.contains(holder.value().getType()))
                .collect(Collectors.toCollection(ArrayList::new));
        for (Recipe<?> recipe : recipes) {
            changed.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("pack", "r" + changed.size()), recipe));
        }
        manager.replaceRecipes(changed);
        try {
            body.run();
        } finally {
            manager.replaceRecipes(before);
        }
    }

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> T place(GameTestHelper helper, net.minecraft.world.level.block.Block block) {
        helper.setBlock(POS, net.minecraft.world.level.block.Blocks.AIR);
        helper.setBlock(POS, block);
        return helper.getBlockEntity(POS);
    }

    private static ItemStack wine(net.minecraft.world.item.Item item) {
        ItemStack wine = GrapeDrinkItem.of(item, ModItems.RED_GRAPE.get());
        wine.set(ModDataComponents.WINE_AGE.get(), WineGrade.AGED.ticks());
        return wine;
    }

    /** 기본 레시피의 시간과 횟수는 설계 문서 값 그대로다. */
    @GameTest(template = "empty_5x4x5")
    public static void defaultRecipesKeepDesignTimes(GameTestHelper helper) {
        RecipeManager manager = helper.getLevel().getRecipeManager();
        long count = manager.getRecipes().stream().filter(holder -> machineTypes().contains(holder.value().getType())).count();
        helper.assertTrue(count == 12, "장비 레시피 12개: " + count);
        ChurningRecipe butter = only(manager, ModRecipes.CHURNING.get());
        helper.assertTrue(butter.churns() == 8 && butter.result().is(ModItems.BUTTER.get()) && butter.result().getCount() == 2, "버터");
        helper.assertTrue(only(manager, ModRecipes.CHEESE_MAKING.get()).processingTime() == 2400, "생치즈 2분");
        helper.assertTrue(only(manager, ModRecipes.CULTURING.get()).processingTime() == 2400, "효모 2분");
        helper.assertTrue(only(manager, ModRecipes.COMPOSTING.get()).processingTime() == 6000, "퇴비 5분");
        helper.assertTrue(only(manager, ModRecipes.HONEY_MAKING.get()).processingTime() == 6000, "꿀 5분");
        ChillingRecipe chilling = only(manager, ModRecipes.CHILLING.get());
        helper.assertTrue(chilling.processingTime() == 1200 && chilling.ice() == 1, "냉각 1분, 얼음 한 칸");
        helper.assertTrue(only(manager, ModRecipes.BOTTLING.get()).servings() == 2, "병입 두 병");
        long age = 0;
        for (WineGrade grade = WineGrade.COMMON; grade != null; grade = grade.next()) {
            WineGrade target = grade;
            age += ModRecipes.first(helper.getLevel(), ModRecipes.WINE_AGING.get(), r -> r.grade() == target).processingTime();
            helper.assertTrue(age == grade.ticks(), grade + "까지 걸리는 시간: " + age);
        }
        var young = com.google.gson.JsonParser.parseString("{\"type\":\"farmerselation:wine_aging\",\"grade\":\"young\",\"processing_time\":5}");
        helper.assertTrue(Recipe.CODEC.parse(JsonOps.INSTANCE, young).isError(), "미숙성은 숙성 결과가 될 수 없다");
        helper.succeed();
    }

    private static <I extends net.minecraft.world.item.crafting.RecipeInput, T extends Recipe<I>> T only(RecipeManager manager, RecipeType<T> type) {
        return manager.getAllRecipesFor(type).getFirst().value();
    }

    /** 시간이 걸리는 가공은 모두 processing_time을 쓴다. 그 값만 바꿔 덮어쓰면 그대로 읽힌다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyProcessingTimeCanBeOverridden(GameTestHelper helper) {
        var ops = helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        Set<RecipeType<?>> seen = new java.util.HashSet<>();
        for (RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes()) {
            if (!holder.id().getNamespace().equals(FarmersElation.MOD_ID)) {
                continue;
            }
            boolean timed = Arrays.stream(holder.value().getClass().getRecordComponents() == null ? new java.lang.reflect.RecordComponent[0]
                    : holder.value().getClass().getRecordComponents()).anyMatch(c -> c.getName().equals("processingTime"));
            if (!timed) {
                continue;
            }
            var json = Recipe.CODEC.encodeStart(ops, holder.value()).getOrThrow().getAsJsonObject();
            json.addProperty("processing_time", 1234);
            JsonElement again = Recipe.CODEC.encodeStart(ops, Recipe.CODEC.parse(ops, json).getOrThrow()).getOrThrow();
            helper.assertTrue(again.equals(json), "시간이 레시피를 따른다: " + holder.id() + " " + again);
            seen.add(holder.value().getType());
        }
        helper.assertTrue(seen.containsAll(List.of(ModRecipes.FERMENTING.get(), ModRecipes.JAR_FERMENTING.get(), ModRecipes.AGING.get(),
                ModRecipes.CHEESE_MAKING.get(), ModRecipes.CULTURING.get(), ModRecipes.COMPOSTING.get(), ModRecipes.HONEY_MAKING.get(),
                ModRecipes.CHILLING.get(), ModRecipes.WINE_AGING.get())), "시간이 있는 레시피 타입: " + seen);
        helper.succeed();
    }

    /** 새 레시피 타입은 모두 네트워크로 보냈다 받아도 같다 (클라이언트의 JEI와 우클릭 판정이 이 값을 쓴다). */
    @GameTest(template = "empty_5x4x5")
    public static void machineRecipesSurviveTheNetwork(GameTestHelper helper) {
        var level = helper.getLevel();
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), level.registryAccess());
        for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
            if (machineTypes().contains(holder.value().getType())) {
                Recipe.STREAM_CODEC.encode(buffer, holder.value());
                Recipe<?> received = Recipe.STREAM_CODEC.decode(buffer);
                helper.assertTrue(received.getClass() == holder.value().getClass() && !buffer.isReadable(), "끝까지 읽는다: " + holder.id());
                if (received instanceof WineAgingRecipe || received instanceof CompostingRecipe || received instanceof HoneyMakingRecipe) {
                    // 재료가 없는 것은 JSON까지 같다. 재료 태그는 네트워크에서 아이템 목록으로 풀린다.
                    helper.assertTrue(Recipe.CODEC.encodeStart(ops, received).getOrThrow()
                            .equals(Recipe.CODEC.encodeStart(ops, holder.value()).getOrThrow()), "같은 레시피: " + holder.id());
                }
            }
        }
        buffer.release();
        helper.succeed();
    }

    /** 레시피를 바꾸면 장비가 그 재료·시간·횟수·결과를 따른다. */
    @GameTest(template = "empty_5x4x5")
    public static void machinesFollowChangedRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        with(helper, List.of(
                new ChurningRecipe(Ingredient.of(Items.HONEY_BOTTLE), new ItemStack(Items.HONEYCOMB, 3), 2),
                new CheeseMakingRecipe(Ingredient.of(Items.MILK_BUCKET), Ingredient.of(Items.SLIME_BALL), new ItemStack(Items.SLIME_BLOCK, 2), 5),
                new CulturingRecipe(Ingredient.of(Items.RED_MUSHROOM), Ingredient.of(Items.WHEAT), new ItemStack(Items.BREAD, 2), 3),
                new CompostingRecipe(new ItemStack(Items.BONE_MEAL, 4), 7),
                new HoneyMakingRecipe(new ItemStack(Items.HONEY_BOTTLE), 11),
                new ChillingRecipe(Ingredient.of(ModItems.BOTTLED_WINE.get()), 3, 4),
                new BottlingRecipe(Ingredient.of(ModItems.AGED_WINE.get()), 1, Ingredient.of(Items.GLASS_BOTTLE), Ingredient.of(Items.OAK_BUTTON),
                        new ItemStack(ModItems.BOTTLED_WINE.get()))), () -> {
            ButterChurnBlockEntity churn = place(helper, ModBlocks.BUTTER_CHURN.get());
            helper.assertTrue(!churn.isIngredient(new ItemStack(Items.MILK_BUCKET)), "우유는 이제 재료가 아니다");
            helper.assertTrue(churn.automation(net.minecraft.core.Direction.UP).insertItem(ButterChurnBlockEntity.MILK,
                    new ItemStack(Items.HONEY_BOTTLE), false).isEmpty() && churn.getBuckets().is(Items.GLASS_BOTTLE), "꿀을 붓고 빈 병이 남는다");
            churn.churn();
            helper.assertTrue(churn.getButter().isEmpty(), "한 번으로는 부족하다");
            churn.churn();
            helper.assertTrue(churn.getButter().is(Items.HONEYCOMB) && churn.getButter().getCount() == 3, "두 번에 셋: " + churn.getButter());

            CheeseStationBlockEntity cheese = place(helper, ModBlocks.CHEESE_STATION.get());
            cheese.add(new ItemStack(Items.MILK_BUCKET));
            helper.assertTrue(!cheese.accepts(new ItemStack(ModItems.LEMON_JUICE.get())) && cheese.accepts(new ItemStack(Items.SLIME_BALL)), "응고제가 바뀐다");
            cheese.add(new ItemStack(Items.SLIME_BALL));
            for (int i = 0; i < 5; i++) {
                helper.assertTrue(cheese.getCheese().isEmpty(), "아직 엉기는 중 " + i);
                CheeseStationBlockEntity.serverTick(level, abs, level.getBlockState(abs), cheese);
            }
            helper.assertTrue(cheese.getCheese().is(Items.SLIME_BLOCK) && cheese.getCheese().getCount() == 2, "5틱에 둘: " + cheese.getCheese());

            YeastCultivatorBlockEntity yeast = place(helper, ModBlocks.YEAST_CULTIVATOR.get());
            helper.assertTrue(!yeast.canSeed(new ItemStack(Items.BROWN_MUSHROOM)) && yeast.canSeed(new ItemStack(Items.RED_MUSHROOM)), "씨가 바뀐다");
            yeast.seed(new ItemStack(Items.RED_MUSHROOM));
            helper.assertTrue(!yeast.canFeed(new ItemStack(Items.SUGAR)) && yeast.canFeed(new ItemStack(Items.WHEAT)), "먹이가 바뀐다");
            yeast.feed(new ItemStack(Items.WHEAT, 8));
            for (int i = 0; i < 30; i++) {
                YeastCultivatorBlockEntity.serverTick(level, abs, level.getBlockState(abs), yeast);
            }
            helper.assertTrue(yeast.getYeastStack().is(Items.BREAD) && yeast.getYeast() == 8 && yeast.getSugar() == 4, "둘씩 여덟에서 멈춘다: " + yeast.getYeastStack());

            CompostBinBlockEntity bin = place(helper, ModBlocks.COMPOST_BIN.get());
            bin.add(new ItemStack(ModItems.GARLIC.get()), 25);
            for (int i = 0; i < 7; i++) {
                helper.assertTrue(bin.getOutput().isEmpty(), "아직 삭는 중 " + i);
                CompostBinBlockEntity.serverTick(level, abs, level.getBlockState(abs), bin);
            }
            helper.assertTrue(bin.takeOut(3).getCount() == 3 && bin.getOutput().getCount() == 1 && bin.getAmount() > 0, "나눠 꺼내면 남는다");
            helper.assertTrue(bin.takeOut(64).is(Items.BONE_MEAL) && bin.getAmount() == 0, "다 꺼내면 빈다");
            helper.assertBlockProperty(POS, CompostBinBlock.CONTENTS, CompostBinBlock.Contents.EMPTY);

            helper.assertTrue(EnderHiveBlock.productionTicks(level) == 11 && EnderHiveBlock.honeyBottles(level, 2).is(Items.HONEY_BOTTLE), "벌통");

            WineCoolerBlockEntity cooler = place(helper, ModBlocks.WINE_COOLER.get());
            cooler.addIce(new ItemStack(Items.PACKED_ICE));
            helper.assertTrue(cooler.accepts(wine(ModItems.BOTTLED_WINE.get())), "병입 와인을 받는다");
            cooler.insert(wine(ModItems.BOTTLED_WINE.get()));
            for (int i = 0; i < 4; i++) {
                helper.assertTrue(!AgedWineItem.isChilled(cooler.getBottle(0)), "아직 식는 중 " + i);
                WineCoolerBlockEntity.serverTick(level, abs, level.getBlockState(abs), cooler);
            }
            helper.assertTrue(AgedWineItem.isChilled(cooler.getBottle(0)) && cooler.getIce() == 1, "4틱에 얼음 셋: " + cooler.getIce());

            BottlingStationBlockEntity station = place(helper, ModBlocks.BOTTLING_STATION.get());
            helper.assertTrue(!station.canPlaceBottle(new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get())) && station.canPlaceBottle(new ItemStack(Items.GLASS_BOTTLE)), "병이 바뀐다");
            station.placeBottle(new ItemStack(Items.GLASS_BOTTLE));
            station.pour(wine(ModItems.AGED_WINE.get()));
            helper.assertTrue(!station.canPour(wine(ModItems.AGED_WINE.get())), "한 병이면 가득");
            station.addCorks(new ItemStack(Items.OAK_BUTTON));
            helper.assertTrue(station.canCork(), "막을 수 있다");
            station.cork();
            helper.assertTrue(station.hasFinishedBottle() && AgedWineItem.grade(station.getBottle()) == WineGrade.AGED
                    && station.getBottle().get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(), "품종과 등급이 이어진다");
        });
        helper.succeed();
    }

    /** 와인 숙성: 구간마다 걸리는 시간이 레시피를 따르고, 떠낸 병의 등급은 레시피를 바꿔도 그대로다. 레시피가 없는 등급 앞에서 멈춘다. */
    @GameTest(template = "empty_5x4x5")
    public static void wineAgingFollowsRecipes(GameTestHelper helper) {
        int day = (int) WineGrade.TICKS_PER_DAY;
        AgingBarrelBlockEntity barrel = place(helper, ModBlocks.OAK_AGING_BARREL.get());
        ItemStack young = GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), ModItems.RED_GRAPE.get());
        barrel.pour(young);
        barrel.pour(young);
        AgingBarrelGameTests.agedFor(helper, barrel, 4L * day);
        helper.assertTrue(barrel.getAge() == 4L * day && barrel.ticksToNextGrade() == 3L * day, "기본 레시피는 하루에 하루: " + barrel.getAge());
        ItemStack[] bottle = new ItemStack[1];
        // 일반까지 1일(기본 3일), 숙성까지 2일(기본 4일), 고급까지 4일(기본 8일)
        with(helper, List.of(new WineAgingRecipe(WineGrade.COMMON, day), new WineAgingRecipe(WineGrade.AGED, 2 * day),
                new WineAgingRecipe(WineGrade.FINE, 4 * day)), () -> {
            helper.assertTrue(barrel.getAge() == 9L * day && barrel.getGrade() == WineGrade.AGED, "1+2일 뒤 하루에 이틀: " + barrel.getAge());
            helper.assertTrue(barrel.nextGrade() == WineGrade.FINE && barrel.ticksToNextGrade() == 3L * day, "고급까지 3일: " + barrel.ticksToNextGrade());
            AgingBarrelGameTests.agedFor(helper, barrel, 100L * day);
            helper.assertTrue(barrel.getGrade() == WineGrade.FINE && barrel.nextGrade() == null && barrel.ticksToNextGrade() == 0,
                    "빈티지 레시피가 없으면 고급에서 멈춘다: " + barrel.getAge());
            bottle[0] = barrel.takeBottle();
        });
        helper.assertTrue(AgedWineItem.grade(bottle[0]) == WineGrade.FINE, "떠낸 병은 그대로 고급");
        helper.assertTrue(barrel.getGrade() == WineGrade.LEGENDARY, "통에 남은 와인은 지금 레시피로 100일");
        with(helper, List.of(), () -> {
            helper.assertTrue(barrel.getGrade() == WineGrade.YOUNG && barrel.nextGrade() == null, "레시피가 없으면 익지 않는다");
            helper.useBlock(POS, helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL)); // 등급 문구를 만들 때도 멈추지 않는다
        });
        helper.succeed();
    }

    /** 레시피를 지운 장비는 멈추기만 하고 든 것을 잃지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void machinesKeepContentsWithoutRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos abs = helper.absolutePos(POS);
        ButterChurnBlockEntity churn = place(helper, ModBlocks.BUTTER_CHURN.get());
        churn.pour(new ItemStack(Items.MILK_BUCKET));
        with(helper, List.of(), () -> helper.assertTrue(!churn.churn() && churn.hasMilk() && churn.getRequiredChurns() == 0, "우유가 남는다"));

        CheeseStationBlockEntity cheese = place(helper, ModBlocks.CHEESE_STATION.get());
        cheese.add(new ItemStack(Items.MILK_BUCKET));
        cheese.add(new ItemStack(ModItems.LEMON_JUICE.get()));
        with(helper, List.of(), () -> {
            CheeseStationBlockEntity.serverTick(level, abs, level.getBlockState(abs), cheese);
            helper.assertTrue(cheese.isCoagulated() && cheese.getProgressRatio() == 0, "응고제가 남는다");
        });

        YeastCultivatorBlockEntity yeast = place(helper, ModBlocks.YEAST_CULTIVATOR.get());
        yeast.seed(new ItemStack(Items.BROWN_MUSHROOM));
        yeast.feed(new ItemStack(Items.SUGAR, 5));
        with(helper, List.of(), () -> {
            YeastCultivatorBlockEntity.serverTick(level, abs, level.getBlockState(abs), yeast);
            helper.assertTrue(yeast.isSeeded() && yeast.getSugar() == 5 && yeast.getDrops().get(1).is(Items.BROWN_MUSHROOM), "씨와 설탕이 남는다");
        });

        CompostBinBlockEntity bin = place(helper, ModBlocks.COMPOST_BIN.get());
        bin.add(new ItemStack(ModItems.GARLIC.get()), 25);
        with(helper, List.of(), () -> {
            CompostBinBlockEntity.serverTick(level, abs, level.getBlockState(abs), bin);
            helper.assertTrue(bin.getAmount() == CompostBinBlockEntity.CAPACITY && bin.getProgressRatio() == 0, "퇴비거리가 남는다");
        });

        helper.setBlock(POS, ModBlocks.ENDER_HIVE.get());
        with(helper, List.of(), () -> {
            level.getBlockState(abs).tick(level, abs, level.random);
            helper.assertBlockProperty(POS, EnderHiveBlock.HONEY, 0);
            helper.assertTrue(level.getBlockTicks().hasScheduledTick(abs, ModBlocks.ENDER_HIVE.get()), "다시 확인하는 틱은 이어진다");
            helper.assertTrue(EnderHiveBlock.honeyBottles(level, 1).is(ModItems.STARLIGHT_HONEY_BOTTLE.get()), "이미 담긴 꿀은 꺼낼 수 있다");
        });

        BottlingStationBlockEntity station = place(helper, ModBlocks.BOTTLING_STATION.get());
        station.placeBottle(new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get()));
        station.pour(wine(ModItems.AGED_WINE.get()));
        station.pour(wine(ModItems.AGED_WINE.get()));
        station.addCorks(new ItemStack(ModItems.CORK.get(), 2));
        with(helper, List.of(), () -> helper.assertTrue(!station.canCork() && station.getServings() == 2 && station.getCorks() == 2, "와인과 코르크가 남는다"));
        helper.assertTrue(station.canCork(), "레시피가 돌아오면 이어서 한다");
        helper.succeed();
    }

    /** 레시피 타입이 되기 전에 저장한 장비도 든 것과 진행이 그대로 이어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void oldSavesStillLoad(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        ButterChurnBlockEntity churn = place(helper, ModBlocks.BUTTER_CHURN.get());
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("milk", true);
        tag.putInt("churns", 7);
        churn.loadWithComponents(tag, registries);
        helper.assertTrue(churn.churn() && churn.getButter().getCount() == 2, "한 번만 더 저으면 버터");

        helper.setBlock(POS, ModBlocks.CHEESE_STATION.get().defaultBlockState().setValue(CheeseStationBlock.CONTENTS, CheeseStationBlock.Contents.MILK));
        CheeseStationBlockEntity cheese = helper.getBlockEntity(POS);
        tag = new CompoundTag();
        tag.putBoolean("coagulated", true);
        tag.putInt("progress", 2399);
        cheese.loadWithComponents(tag, registries);
        CheeseStationBlockEntity.serverTick(helper.getLevel(), helper.absolutePos(POS), helper.getBlockState(POS), cheese);
        helper.assertTrue(cheese.getCheese().is(ModItems.FRESH_CHEESE_WHEEL.get()), "한 틱 뒤 생치즈");

        YeastCultivatorBlockEntity yeast = place(helper, ModBlocks.YEAST_CULTIVATOR.get());
        tag = new CompoundTag();
        tag.putBoolean("seeded", true);
        tag.putInt("sugar", 3);
        tag.putInt("yeast", 2);
        yeast.loadWithComponents(tag, registries);
        helper.assertTrue(yeast.isGrowing() && yeast.getSugar() == 3 && yeast.getYeast() == 2, "효모 배양통");

        helper.setBlock(POS, ModBlocks.COMPOST_BIN.get().defaultBlockState().setValue(CompostBinBlock.CONTENTS, CompostBinBlock.Contents.READY));
        CompostBinBlockEntity bin = helper.getBlockEntity(POS);
        tag = new CompoundTag();
        tag.putInt("amount", CompostBinBlockEntity.CAPACITY);
        tag.putInt("progress", 6000);
        bin.loadWithComponents(tag, registries);
        helper.assertTrue(bin.takeOut(64).getCount() == 1 && bin.getAmount() == 0, "다 삭은 퇴비 상자");

        BottlingStationBlockEntity station = place(helper, ModBlocks.BOTTLING_STATION.get());
        station.placeBottle(new ItemStack(ModItems.EMPTY_WINE_BOTTLE.get()));
        station.pour(wine(ModItems.AGED_WINE.get()));
        station.pour(wine(ModItems.AGED_WINE.get()));
        tag = station.saveWithoutMetadata(registries);
        tag.remove("corked");
        tag.remove("wine");
        tag.putInt("corks", 4);
        station.loadWithComponents(tag, registries);
        helper.assertTrue(station.canCork() && station.getCorks() == 4, "병입기");
        station.cork();
        tag = station.saveWithoutMetadata(registries);
        tag.remove("corked");
        station.loadWithComponents(tag, registries);
        helper.assertTrue(station.hasFinishedBottle(), "다 막은 병");
        helper.succeed();
    }
}
