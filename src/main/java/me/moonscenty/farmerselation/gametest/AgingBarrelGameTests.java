package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.AgingBarrelBlock;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.block.entity.BottlingStationBlockEntity;
import me.moonscenty.farmerselation.config.ServerConfig;
import me.moonscenty.farmerselation.item.AgedWineItem;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.recipe.AgingRecipe;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.recipe.JarFermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AgingBarrelGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private AgingBarrelGameTests() {
    }

    private static ItemStack youngWine(Item grape, int count) {
        return GrapeDrinkItem.of(ModItems.YOUNG_WINE.get(), grape).copyWithCount(count);
    }

    /** 게임 시간을 앞당기지 않고, 저장된 채운 시간을 과거로 옮겨 그만큼 익은 것으로 만든다. */
    private static void agedFor(GameTestHelper helper, AgingBarrelBlockEntity barrel, long ticks) {
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag = barrel.saveWithoutMetadata(registries);
        tag.putLong("fill_time", helper.getLevel().getGameTime() - ticks);
        barrel.loadWithComponents(tag, registries);
    }

    @GameTest(template = "empty_5x4x5")
    public static void gradesFollowDesignTable(GameTestHelper helper) {
        helper.assertTrue(WineGrade.of(0) == WineGrade.YOUNG, "0일은 미숙성");
        helper.assertTrue(WineGrade.of(72_000 - 1) == WineGrade.YOUNG, "3일 직전은 미숙성");
        helper.assertTrue(WineGrade.of(72_000) == WineGrade.COMMON, "3일은 일반");
        helper.assertTrue(WineGrade.of(168_000) == WineGrade.AGED, "7일은 숙성");
        helper.assertTrue(WineGrade.of(360_000) == WineGrade.FINE, "15일은 고급");
        helper.assertTrue(WineGrade.of(720_000) == WineGrade.VINTAGE, "30일은 빈티지");
        helper.assertTrue(WineGrade.of(1_440_000) == WineGrade.LEGENDARY, "60일은 전설");
        helper.assertTrue(WineGrade.of(Long.MAX_VALUE / 2) == WineGrade.LEGENDARY, "전설 위는 없다");
        helper.succeed();
    }

    /** 서버 설정 wineAgingSpeed: 2배면 하루에 이틀, 절반이면 이틀에 하루 익는다. 나무 속도와 곱해지고, 떠낸 병의 숙성은 설정을 바꿔도 그대로다. */
    @GameTest(template = "empty_5x4x5")
    public static void wineAgingSpeedIsConfigurable(GameTestHelper helper) {
        long day = WineGrade.TICKS_PER_DAY;
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity oak = helper.getBlockEntity(POS);
        oak.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        oak.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        agedFor(helper, oak, 4 * day);
        double before = ServerConfig.WINE_AGING_SPEED.get();
        try {
            ServerConfig.WINE_AGING_SPEED.set(2.0);
            helper.assertTrue(oak.getAge() == 8 * day && oak.getGrade() == WineGrade.AGED, "2배: 4일에 8일 익는다: " + oak.getAge());
            helper.assertTrue(oak.ticksToNextGrade() == 7 * day / 2, "고급까지 3.5일: " + oak.ticksToNextGrade());
            ItemStack bottle = oak.takeBottle();
            ServerConfig.WINE_AGING_SPEED.set(0.5);
            helper.assertTrue(oak.getAge() == 2 * day && oak.ticksToNextGrade() == 2 * day, "절반: 4일에 2일 익는다: " + oak.getAge());
            helper.assertTrue(bottle.get(ModDataComponents.WINE_AGE.get()) == 8 * day, "떠낸 병은 그대로다");
            helper.setBlock(POS, ModBlocks.BIRCH_AGING_BARREL.get());
            AgingBarrelBlockEntity birch = helper.getBlockEntity(POS);
            birch.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
            agedFor(helper, birch, 4 * day);
            helper.assertTrue(birch.getAge() == 3 * day, "자작나무 1.5배의 절반: " + birch.getAge());
        } finally {
            ServerConfig.WINE_AGING_SPEED.set(before);
        }
        helper.succeed();
    }

    /** 통 발효, 항아리 발효, 치즈 숙성의 시간은 레시피의 processing_time이 정한다. 모드팩이 같은 레시피를 시간만 바꿔 덮어쓸 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void fermentingTimesComeFromRecipes(GameTestHelper helper) {
        var manager = helper.getLevel().getRecipeManager();
        var ops = helper.getLevel().registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
        int checked = 0;
        for (var holder : manager.getRecipes()) {
            var type = holder.value().getType();
            if (type != ModRecipes.FERMENTING.get() && type != ModRecipes.JAR_FERMENTING.get() && type != ModRecipes.AGING.get()) {
                continue;
            }
            var json = net.minecraft.world.item.crafting.Recipe.CODEC.encodeStart(ops, holder.value()).getOrThrow().getAsJsonObject();
            json.addProperty("processing_time", 1234);
            var changed = net.minecraft.world.item.crafting.Recipe.CODEC.parse(ops, json).getOrThrow();
            int time = changed instanceof FermentingRecipe vat ? vat.processingTime()
                    : changed instanceof JarFermentingRecipe jar ? jar.processingTime() : ((AgingRecipe) changed).processingTime();
            helper.assertTrue(time == 1234, "시간이 레시피를 따른다: " + holder.id());
            checked++;
        }
        helper.assertTrue(checked >= 24, "발효·숙성 레시피 수: " + checked);
        helper.succeed();
    }

    /** 미숙성 레드 와인 두 병을 붓고 9일 익히면 '숙성' 등급 레드 와인을 꼭지로 받는다. 숙성 틱이 병에 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void agesYoungWineIntoGradedWine(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, youngWine(ModItems.RED_GRAPE.get(), 2));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.assertTrue(barrel.getBottles() == 2, "두 병이 들어가야 한다");
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 2, "빈 병 둘을 돌려받아야 한다");
        helper.assertTrue(barrel.getGrade() == WineGrade.YOUNG, "갓 넣은 와인은 미숙성");

        agedFor(helper, barrel, 9 * WineGrade.TICKS_PER_DAY);
        helper.assertTrue(barrel.getGrade() == WineGrade.AGED, "9일이면 숙성 등급: " + barrel.getGrade());
        helper.assertTrue(barrel.ticksToNextGrade() == 6 * WineGrade.TICKS_PER_DAY, "고급까지 6일 남는다");

        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        helper.useBlock(POS, player);
        ItemStack wine = player.getMainHandItem();
        helper.assertTrue(wine.is(ModItems.AGED_WINE.get()), "숙성 와인이 나와야 한다: " + wine);
        helper.assertTrue(wine.get(ModDataComponents.GRAPE.get()) == ModItems.RED_GRAPE.get(), "품종이 이어져야 한다");
        helper.assertTrue(AgedWineItem.grade(wine) == WineGrade.AGED, "등급이 병에 남아야 한다");
        helper.assertTrue(barrel.getBottles() == 1, "한 병만 떠내야 한다");
        helper.succeed();
    }

    /** 일반 등급 전에 떠내면 미숙성 와인이지만, 익은 만큼은 병에 남아 다시 넣으면 이어서 익는다. */
    @GameTest(template = "empty_5x4x5")
    public static void partialAgeIsKeptInBottle(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.WHITE_GRAPE.get(), 1));
        agedFor(helper, barrel, 2 * WineGrade.TICKS_PER_DAY);
        ItemStack taken = barrel.takeBottle();
        helper.assertTrue(taken.is(ModItems.YOUNG_WINE.get()), "3일 전이면 미숙성 와인: " + taken);
        long age = taken.getOrDefault(ModDataComponents.WINE_AGE.get(), 0L);
        helper.assertTrue(age >= 2 * WineGrade.TICKS_PER_DAY, "2일 익은 것이 남아야 한다: " + age);
        helper.assertTrue(barrel.getBottles() == 0 && barrel.getAge() == 0, "통이 비어야 한다");

        barrel.pour(taken);
        helper.assertTrue(barrel.getAge() >= 2 * WineGrade.TICKS_PER_DAY, "다시 넣으면 이어서 익는다");
        helper.succeed();
    }

    /** 같은 품종만 8병까지. 덜 익은 와인을 섞으면 통 전체가 덜 익은 쪽으로 맞춰진다. */
    @GameTest(template = "empty_5x4x5")
    public static void sameVarietyAndYoungestAgeWins(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        helper.assertTrue(!barrel.canPour(new ItemStack(ModItems.YOUNG_WINE.get())), "품종 없는 와인은 안 된다");
        helper.assertTrue(!barrel.canPour(GrapeDrinkItem.of(ModItems.GRAPE_JUICE.get(), ModItems.RED_GRAPE.get())),
                "주스는 숙성하지 않는다");

        ItemStack old = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.RED_GRAPE.get());
        old.set(ModDataComponents.WINE_AGE.get(), WineGrade.FINE.ticks());
        barrel.pour(old);
        helper.assertTrue(barrel.getGrade() == WineGrade.FINE, "고급 와인을 넣으면 고급에서 시작한다");
        helper.assertTrue(!barrel.canPour(youngWine(ModItems.WHITE_GRAPE.get(), 1)), "다른 품종은 섞이지 않는다");

        barrel.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        helper.assertTrue(barrel.getGrade() == WineGrade.YOUNG, "미숙성을 섞으면 미숙성으로 맞춰진다");
        for (int i = barrel.getBottles(); i < AgingBarrelBlockEntity.MAX_BOTTLES; i++) {
            barrel.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        }
        helper.assertTrue(!barrel.canPour(youngWine(ModItems.RED_GRAPE.get(), 1)), "8병이면 가득 찬다");
        helper.succeed();
    }

    /** 부수면 와인이 숙성 상태 그대로 병째 떨어지고, 통은 빈 채로 떨어진다. */
    @GameTest(template = "empty_5x4x5")
    public static void breakingKeepsWineAge(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.PINK_GRAPE.get(), 1));
        barrel.pour(youngWine(ModItems.PINK_GRAPE.get(), 1));
        barrel.pour(youngWine(ModItems.PINK_GRAPE.get(), 1));
        agedFor(helper, barrel, 31 * WineGrade.TICKS_PER_DAY);
        helper.getLevel().destroyBlock(helper.absolutePos(POS), true);

        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(POS)).inflate(2.0));
        int wines = 0;
        for (ItemEntity drop : drops) {
            ItemStack stack = drop.getItem();
            if (stack.is(ModItems.AGED_WINE.get())) {
                helper.assertTrue(AgedWineItem.grade(stack) == WineGrade.VINTAGE, "빈티지 등급이 남아야 한다");
                helper.assertTrue(stack.get(ModDataComponents.GRAPE.get()) == ModItems.PINK_GRAPE.get(), "품종이 남아야 한다");
                wines += stack.getCount();
            }
        }
        helper.assertTrue(wines == 3, "와인 세 병이 떨어져야 한다: " + wines);
        helper.assertItemEntityPresent(ModItems.OAK_AGING_BARREL.get(), POS, 2.0);
        helper.succeed();
    }

    /** 꼭지가 놓은 쪽(앞)을 본다. 빈손 우클릭은 아무것도 꺼내지 않고 상태만 알린다. */
    @GameTest(template = "empty_5x4x5")
    public static void emptyHandOnlyShowsStatus(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        helper.assertTrue(barrel.getBottles() == 1 && player.getInventory().isEmpty(), "빈손으로는 꺼내지 않는다");
        String status = AgingBarrelBlock.status(barrel).getString();
        helper.assertTrue(status.contains("1/8"), "병 수를 알려야 한다: " + status);
        helper.succeed();
    }

    /** 오크 숙성통: 참나무 판자 위아래 줄, 가운데 줄 양끝 철 주괴. */
    @GameTest(template = "empty_5x4x5")
    public static void barrelRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(Items.OAK_PLANKS);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, i, ItemStack.EMPTY, i, p, p, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.OAK_AGING_BARREL.get()), "오크 숙성통이 나와야 한다: " + result);
        helper.succeed();
    }

    /** 자작나무 숙성통은 1.5배 빨리 익는다: 게임 시간 6일이면 와인은 9일 익어 숙성 등급. 떠낸 병에 나무가 남는다. */
    @GameTest(template = "empty_5x4x5")
    public static void birchBarrelAgesFaster(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.BIRCH_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        agedFor(helper, barrel, 6 * WineGrade.TICKS_PER_DAY);
        helper.assertTrue(barrel.getAge() == 9 * WineGrade.TICKS_PER_DAY, "6일이면 9일 익는다: " + barrel.getAge());
        helper.assertTrue(barrel.getGrade() == WineGrade.AGED, "숙성 등급: " + barrel.getGrade());
        // 고급(15일)까지 와인으로 6일 = 게임 시간 4일.
        helper.assertTrue(barrel.ticksToNextGrade() == 4 * WineGrade.TICKS_PER_DAY,
                "고급까지 게임 시간 4일: " + barrel.ticksToNextGrade());
        ItemStack wine = barrel.takeBottle();
        helper.assertTrue(AgedWineItem.wood(wine) == BarrelWood.BIRCH, "자작나무 숙성이 병에 남는다");
        helper.succeed();
    }

    /** 자작나무 와인은 효과 시간이 3/4이고, 병입해도 나무가 이어진다. 다른 나무의 와인은 한 병에 섞지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void birchWineIsLighter(GameTestHelper helper) {
        ItemStack oak = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.RED_GRAPE.get());
        oak.set(ModDataComponents.WINE_AGE.get(), WineGrade.AGED.ticks());
        ItemStack birch = oak.copy();
        birch.set(ModDataComponents.BARREL_WOOD.get(), BarrelWood.BIRCH);

        Player oakDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        Player birchDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        oak.copy().finishUsingItem(helper.getLevel(), oakDrinker);
        birch.copy().finishUsingItem(helper.getLevel(), birchDrinker);
        int oakTicks = oakDrinker.getEffect(MobEffects.REGENERATION).getDuration();
        int birchTicks = birchDrinker.getEffect(MobEffects.REGENERATION).getDuration();
        helper.assertTrue(birchTicks * 4 == oakTicks * 3, "자작나무는 3/4: " + birchTicks + " / " + oakTicks);

        helper.setBlock(POS, ModBlocks.BOTTLING_STATION.get());
        BottlingStationBlockEntity station = helper.getBlockEntity(POS);
        station.placeBottle();
        station.pour(birch);
        helper.assertTrue(!station.canPour(oak), "오크 와인은 자작나무 와인과 섞지 않는다");
        station.pour(birch);
        station.addCorks(1);
        station.cork();
        helper.assertTrue(AgedWineItem.wood(station.getBottle()) == BarrelWood.BIRCH, "병입 와인에도 나무가 이어진다");
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void birchBarrelRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(Items.BIRCH_PLANKS);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, i, ItemStack.EMPTY, i, p, p, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.BIRCH_AGING_BARREL.get()), "자작나무 숙성통이 나와야 한다: " + result);
        helper.succeed();
    }

    /** 짙은 참나무 숙성통은 0.75배로 느리게 익는다: 게임 시간 4일이면 와인은 3일 익어 일반 등급.
     *  그 와인은 효과 시간이 1.25배다. */
    @GameTest(template = "empty_5x4x5")
    public static void darkOakBarrelAgesSlowlyButRicher(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.DARK_OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        agedFor(helper, barrel, 4 * WineGrade.TICKS_PER_DAY);
        helper.assertTrue(barrel.getAge() == 3 * WineGrade.TICKS_PER_DAY, "4일이면 3일 익는다: " + barrel.getAge());
        helper.assertTrue(barrel.getGrade() == WineGrade.COMMON, "일반 등급: " + barrel.getGrade());
        // 숙성(7일)까지 와인으로 4일 = 게임 시간 16/3일, 올림.
        long expected = (4 * WineGrade.TICKS_PER_DAY * 100 + 74) / 75;
        helper.assertTrue(barrel.ticksToNextGrade() == expected, "숙성까지 게임 시간: " + barrel.ticksToNextGrade());
        ItemStack dark = barrel.takeBottle();
        helper.assertTrue(AgedWineItem.wood(dark) == BarrelWood.DARK_OAK, "짙은 참나무 숙성이 병에 남는다");

        ItemStack oak = dark.copy();
        oak.remove(ModDataComponents.BARREL_WOOD.get());
        Player oakDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        Player darkDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        oak.finishUsingItem(helper.getLevel(), oakDrinker);
        dark.finishUsingItem(helper.getLevel(), darkDrinker);
        int oakTicks = oakDrinker.getEffect(MobEffects.REGENERATION).getDuration();
        int darkTicks = darkDrinker.getEffect(MobEffects.REGENERATION).getDuration();
        helper.assertTrue(darkTicks * 4 == oakTicks * 5, "짙은 참나무는 1.25배: " + darkTicks + " / " + oakTicks);
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void darkOakBarrelRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(Items.DARK_OAK_PLANKS);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, i, ItemStack.EMPTY, i, p, p, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.DARK_OAK_AGING_BARREL.get()), "짙은 참나무 숙성통이 나와야 한다: " + result);
        helper.succeed();
    }

    /** 진홍빛 숙성통은 오버월드에서 오크처럼 1배로 익고, 네더에서는 2배로 익는다. 그 와인은 마시면 힘이 붙는다. */
    @GameTest(template = "empty_5x4x5")
    public static void crimsonBarrelMakesNetherWine(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.CRIMSON_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.RED_GRAPE.get(), 1));
        agedFor(helper, barrel, 4 * WineGrade.TICKS_PER_DAY);
        helper.assertTrue(!barrel.atHome(), "시험 세계는 오버월드라 고향이 아니다");
        helper.assertTrue(barrel.getAge() == 4 * WineGrade.TICKS_PER_DAY, "오버월드에서는 1배: " + barrel.getAge());
        helper.assertTrue(BarrelWood.CRIMSON.aged(WineGrade.TICKS_PER_DAY, true) == 2 * WineGrade.TICKS_PER_DAY,
                "네더에서는 2배로 익는다");
        helper.assertTrue(BarrelWood.CRIMSON.gameTicksFor(2 * WineGrade.TICKS_PER_DAY, true) == WineGrade.TICKS_PER_DAY,
                "네더에서 남은 날은 절반");
        helper.assertTrue(BarrelWood.OAK.aged(WineGrade.TICKS_PER_DAY, true) == WineGrade.TICKS_PER_DAY,
                "다른 나무는 네더에서도 그대로");

        ItemStack wine = barrel.takeBottle();
        helper.assertTrue(AgedWineItem.wood(wine) == BarrelWood.CRIMSON, "진홍빛 숙성이 병에 남는다");
        Player drinker = helper.makeMockPlayer(GameType.SURVIVAL);
        wine.finishUsingItem(helper.getLevel(), drinker);
        helper.assertTrue(drinker.hasEffect(MobEffects.DAMAGE_BOOST), "진홍빛 와인은 힘이 붙는다");
        Player other = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack oak = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.RED_GRAPE.get());
        oak.set(ModDataComponents.WINE_AGE.get(), WineGrade.COMMON.ticks());
        oak.finishUsingItem(helper.getLevel(), other);
        helper.assertTrue(!other.hasEffect(MobEffects.DAMAGE_BOOST), "오크 와인에는 힘이 없다");
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void crimsonBarrelRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(Items.CRIMSON_PLANKS);
        ItemStack g = new ItemStack(Items.GOLD_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, g, ItemStack.EMPTY, g, p, p, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.CRIMSON_AGING_BARREL.get()), "진홍빛 숙성통이 나와야 한다: " + result);
        helper.succeed();
    }

    /** 뒤틀린 숙성통은 오버월드에서 1배, 엔드에서 2배로 익는다 (네더는 고향이 아니다). 그 와인은 느린 낙하가 붙는다. */
    @GameTest(template = "empty_5x4x5")
    public static void warpedBarrelAgesInTheEnd(GameTestHelper helper) {
        helper.assertTrue(BarrelWood.WARPED.isHome(Level.END) && !BarrelWood.WARPED.isHome(Level.NETHER),
                "뒤틀린의 고향은 엔드");
        helper.assertTrue(BarrelWood.CRIMSON.isHome(Level.NETHER) && !BarrelWood.CRIMSON.isHome(Level.END),
                "진홍빛의 고향은 네더");
        helper.assertTrue(!BarrelWood.OAK.isHome(Level.OVERWORLD), "오크는 고향이 없다");
        helper.assertTrue(BarrelWood.WARPED.aged(WineGrade.TICKS_PER_DAY, true) == 2 * WineGrade.TICKS_PER_DAY,
                "엔드에서는 2배");

        helper.setBlock(POS, ModBlocks.WARPED_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.WHITE_GRAPE.get(), 1));
        agedFor(helper, barrel, 3 * WineGrade.TICKS_PER_DAY);
        helper.assertTrue(barrel.getAge() == 3 * WineGrade.TICKS_PER_DAY, "오버월드에서는 1배: " + barrel.getAge());
        ItemStack wine = barrel.takeBottle();
        helper.assertTrue(AgedWineItem.wood(wine) == BarrelWood.WARPED, "뒤틀린 숙성이 병에 남는다");
        Player drinker = helper.makeMockPlayer(GameType.SURVIVAL);
        wine.finishUsingItem(helper.getLevel(), drinker);
        helper.assertTrue(drinker.hasEffect(MobEffects.SLOW_FALLING), "뒤틀린 와인은 느린 낙하");
        helper.assertTrue(!drinker.hasEffect(MobEffects.DAMAGE_BOOST), "힘은 진홍빛 와인만");
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void warpedBarrelRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(Items.WARPED_PLANKS);
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, i, ItemStack.EMPTY, i, p, p, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.WARPED_AGING_BARREL.get()), "뒤틀린 숙성통이 나와야 한다: " + result);
        helper.succeed();
    }

    /** 수정나무 숙성통은 오버월드에서도 1.25배, 엔드에서 2.5배로 익는다. 그 와인은 잔마다 저항이 붙는다. */
    @GameTest(template = "empty_5x4x5")
    public static void crystalBarrelAgesFasterInTheEnd(GameTestHelper helper) {
        helper.assertTrue(BarrelWood.CRYSTAL.isHome(Level.END) && !BarrelWood.CRYSTAL.isHome(Level.NETHER), "수정나무의 고향은 엔드");
        helper.assertTrue(BarrelWood.CRYSTAL.aged(4 * WineGrade.TICKS_PER_DAY, true) == 10 * WineGrade.TICKS_PER_DAY,
                "엔드에서는 2.5배");

        helper.setBlock(POS, ModBlocks.CRYSTAL_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        barrel.pour(youngWine(ModItems.WHITE_GRAPE.get(), 1));
        agedFor(helper, barrel, 4 * WineGrade.TICKS_PER_DAY);
        helper.assertTrue(barrel.getAge() == 5 * WineGrade.TICKS_PER_DAY, "오버월드에서는 1.25배: " + barrel.getAge());
        ItemStack wine = barrel.takeBottle();
        helper.assertTrue(AgedWineItem.wood(wine) == BarrelWood.CRYSTAL, "수정나무 숙성이 병에 남는다");
        Player drinker = helper.makeMockPlayer(GameType.SURVIVAL);
        wine.finishUsingItem(helper.getLevel(), drinker);
        var resistance = drinker.getEffect(MobEffects.DAMAGE_RESISTANCE);
        helper.assertTrue(resistance != null && resistance.getDuration() == 600, "수정나무 와인은 저항 30초: " + resistance);
        helper.assertTrue(!drinker.hasEffect(MobEffects.SLOW_FALLING), "느린 낙하는 뒤틀린 와인만");
        helper.succeed();
    }

    @GameTest(template = "empty_5x4x5")
    public static void crystalBarrelRecipe(GameTestHelper helper) {
        ItemStack p = new ItemStack(ModItems.CRYSTAL_PLANKS.get());
        ItemStack i = new ItemStack(Items.IRON_INGOT);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, i, ItemStack.EMPTY, i, p, p, p));
        ItemStack result = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel())
                .map(recipe -> recipe.value().assemble(grid, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(ModItems.CRYSTAL_AGING_BARREL.get()), "수정나무 숙성통이 나와야 한다: " + result);
        helper.succeed();
    }
}
