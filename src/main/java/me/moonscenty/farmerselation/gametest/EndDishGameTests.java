package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.ChorusJellyItem;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.FoodValues;
import vectorwing.farmersdelight.common.block.PieBlock;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 엔드 특산 요리 (설계 문서 7.5): 조리 냄비 요리, 디저트, 파이·케이크, 코러스 젤리, 공허·별빛 와인. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EndDishGameTests {
    private static final BlockPos HEAT = new BlockPos(2, 1, 2);
    private static final BlockPos POT = HEAT.above();

    private EndDishGameTests() {
    }

    private static void cooks(GameTestHelper helper, Item meal, ItemStack... ingredients) {
        helper.setBlock(HEAT, Blocks.MAGMA_BLOCK);
        helper.setBlock(POT, vectorwing.farmersdelight.common.registry.ModBlocks.COOKING_POT.get());
        CookingPotBlockEntity pot = (CookingPotBlockEntity) helper.getBlockEntity(POT);
        ItemStackHandler inventory = pot.getInventory();
        for (int i = 0; i < ingredients.length; i++) {
            inventory.setStackInSlot(i, ingredients[i]);
        }
        inventory.setStackInSlot(CookingPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL));
        helper.succeedWhen(() -> {
            ItemStack out = inventory.getStackInSlot(CookingPotBlockEntity.OUTPUT_SLOT);
            helper.assertTrue(out.is(meal), "그릇에 담긴 요리: " + out);
        });
    }

    private static ItemStack s(Item item) {
        return new ItemStack(item);
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void voidMushroomStewCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.VOID_MUSHROOM_STEW.get(), s(ModItems.VOID_MUSHROOM.get()), s(ModItems.VOID_MUSHROOM.get()),
                s(ModItems.MOONLIGHT_CARROT.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void gravityPumpkinSoupCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.GRAVITY_PUMPKIN_SOUP.get(), s(ModItems.GRAVITY_PUMPKIN_SLICE.get()), s(ModItems.GRAVITY_PUMPKIN_SLICE.get()),
                s(ModItems.VOID_POTATO.get()), s(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void enderPepperFriedRiceCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.ENDER_PEPPER_FRIED_RICE.get(), s(ModItems.VOID_RICE.get()), s(ModItems.ENDER_PEPPER.get()),
                s(ModItems.MOONLIGHT_CARROT.get()), s(Items.EGG));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void endSpecialMealCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.END_SPECIAL_MEAL.get(), s(ModItems.VOID_RICE.get()), s(ModItems.VOID_POTATO.get()),
                s(ModItems.MOONLIGHT_CARROT.get()), s(ModItems.ENDER_PEPPER.get()), s(ModItems.GRAVITY_PUMPKIN_SLICE.get()),
                s(ModItems.VOID_MUSHROOM.get()));
    }

    private static void eats(GameTestHelper helper, Item food, Holder<MobEffect> effect, int ticks, Item remainder) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        ItemStack left = new ItemStack(food).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(remainder == null ? left.isEmpty() : left.is(remainder), food + " 남는 것: " + left);
        var instance = player.getEffect(effect);
        helper.assertTrue(instance != null && instance.getDuration() == ticks, food + " 효과 " + ticks + ": " + instance);
    }

    /** 요리마다 설계 문서 7.5의 효과가 붙는다. 그릇 요리는 그릇이 남고, 그릇 요리 넷은 수프 태그다. */
    @GameTest(template = "empty_5x4x5")
    public static void endDishesGiveTheirEffects(GameTestHelper helper) {
        int minute = ModItems.DIMENSION_MEAL_EFFECT_TICKS;
        eats(helper, ModItems.VOID_MUSHROOM_STEW.get(), MobEffects.NIGHT_VISION, minute, Items.BOWL);
        eats(helper, ModItems.GRAVITY_PUMPKIN_SOUP.get(), MobEffects.SLOW_FALLING, minute, Items.BOWL);
        eats(helper, ModItems.ENDER_PEPPER_FRIED_RICE.get(), MobEffects.MOVEMENT_SPEED, minute, Items.BOWL);
        eats(helper, ModItems.CHORUS_FRUIT_SALAD.get(), ModEffects.NOURISHMENT, FoodValues.SHORT_DURATION, Items.BOWL);
        eats(helper, ModItems.STARLIGHT_CROISSANT.get(), ModEffects.NOURISHMENT, FoodValues.SHORT_DURATION, null);
        eats(helper, ModItems.STARLIGHT_BERRY_PIE_SLICE.get(), MobEffects.GLOWING, FoodValues.BRIEF_DURATION, null);
        eats(helper, ModItems.GALAXY_CAKE_SLICE.get(), MobEffects.REGENERATION, 200, null);
        eats(helper, ModItems.DRAGON_BERRY_TART.get(), MobEffects.ABSORPTION, FoodValues.SHORT_DURATION, null);
        eats(helper, ModItems.STARLIGHT_ICE_CREAM.get(), ModEffects.COMFORT, FoodValues.SHORT_DURATION, Items.BOWL);
        eats(helper, ModItems.VOID_ICE_CREAM.get(), MobEffects.NIGHT_VISION, FoodValues.SHORT_DURATION, Items.BOWL);
        for (var effect : List.of(MobEffects.SLOW_FALLING, MobEffects.NIGHT_VISION, MobEffects.MOVEMENT_SPEED, ModEffects.NOURISHMENT)) {
            eats(helper, ModItems.END_SPECIAL_MEAL.get(), effect, FoodValues.MEDIUM_DURATION, Items.BOWL);
        }
        for (Item soup : List.of(ModItems.VOID_MUSHROOM_STEW.get(), ModItems.GRAVITY_PUMPKIN_SOUP.get(),
                ModItems.ENDER_PEPPER_FRIED_RICE.get(), ModItems.END_SPECIAL_MEAL.get())) {
            helper.assertTrue(new ItemStack(soup).is(Tags.Items.FOODS_SOUP), soup + " 수프 태그");
        }
        helper.succeed();
    }

    private static ItemStack craft(GameTestHelper helper, int w, int h, ItemStack... grid) {
        ServerLevel level = helper.getLevel();
        CraftingInput input = CraftingInput.of(w, h, List.of(grid));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    /** 제작대 요리와 튀김솥·화덕 레시피가 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void endDessertsCraft(GameTestHelper helper) {
        ItemStack salad = craft(helper, 2, 2, s(Items.CHORUS_FRUIT), s(ModItems.VOID_APPLE.get()),
                s(ModItems.STARLIGHT_MELON_SLICE.get()), s(Items.BOWL));
        helper.assertTrue(salad.is(ModItems.CHORUS_FRUIT_SALAD.get()), "코러스 과일 샐러드: " + salad);
        ItemStack tart = craft(helper, 2, 2, s(vectorwing.farmersdelight.common.registry.ModItems.PIE_CRUST.get()),
                s(ModItems.DRAGON_BERRY.get()), s(ModItems.DRAGON_BERRY.get()), s(ModItems.VOID_SUGAR.get()));
        helper.assertTrue(tart.is(ModItems.DRAGON_BERRY_TART.get()), "드래곤베리 타르트: " + tart);
        ItemStack ice = craft(helper, 2, 2, s(ModItems.STARLIGHT_CREAM.get()), s(ModItems.VOID_BERRY.get()), s(Items.ICE), s(Items.BOWL));
        helper.assertTrue(ice.is(ModItems.VOID_ICE_CREAM.get()), "공허 아이스크림: " + ice);
        ItemStack jelly = craft(helper, 3, 1, s(ModItems.CHORUS_SYRUP.get()), s(Items.POPPED_CHORUS_FRUIT), s(ModItems.VOID_SUGAR.get()));
        helper.assertTrue(jelly.is(ModItems.CHORUS_JELLY.get()) && jelly.getCount() == 2, "코러스 젤리 둘: " + jelly);
        ItemStack raw = craft(helper, 3, 1, s(vectorwing.farmersdelight.common.registry.ModItems.WHEAT_DOUGH.get()),
                s(ModItems.BUTTER.get()), s(ModItems.STARLIGHT_FLOUR.get()));
        helper.assertTrue(raw.is(ModItems.RAW_STARLIGHT_CROISSANT.get()) && raw.getCount() == 2, "크루아상 반죽 둘: " + raw);
        ItemStack cream = s(ModItems.STARLIGHT_CREAM.get());
        ItemStack sugar = s(ModItems.VOID_SUGAR.get());
        ItemStack flour = s(ModItems.STARLIGHT_FLOUR.get());
        ItemStack cake = craft(helper, 3, 3, cream, cream, cream, sugar, s(Items.EGG), sugar, flour, flour, flour);
        helper.assertTrue(cake.is(ModItems.GALAXY_CAKE.get()), "은하 케이크: " + cake);
        var recipes = helper.getLevel().getRecipeManager();
        helper.assertTrue(recipes.byKey(FarmersElation.id("frying/void_potato_fries")).isPresent(), "공허 감자튀김 튀김 레시피");
        helper.assertTrue(recipes.byKey(FarmersElation.id("baking/starlight_croissant")).isPresent(), "별빛 크루아상 화덕 레시피");
        helper.assertTrue(recipes.byKey(FarmersElation.id("cutting/galaxy_cake")).isPresent(), "은하 케이크 썰기");
        helper.assertTrue(recipes.byKey(FarmersElation.id("cutting/starlight_berry_pie")).isPresent(), "별빛 베리 파이 썰기");
        helper.succeed();
    }

    /** 은하 케이크는 파이처럼 빈손으로 눌러 한 조각씩 먹는다. 네 조각을 먹으면 사라진다. */
    @GameTest(template = "empty_5x4x5")
    public static void galaxyCakeEatsInFourBites(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.GALAXY_CAKE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        BlockPos abs = helper.absolutePos(pos);
        for (int bite = 1; bite <= 4; bite++) {
            player.getFoodData().setFoodLevel(2);
            helper.useBlock(pos, player, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
            if (bite < 4) {
                helper.assertBlockProperty(pos, PieBlock.BITES, bite);
            }
        }
        helper.assertBlockNotPresent(ModBlocks.GALAXY_CAKE.get(), pos);
        helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "조각마다 재생");
        helper.succeed();
    }

    /** 코러스 젤리는 코러스 열매처럼 순간이동하되 반경이 절반이다 (가로 4칸 안). 1초 동안 다시 못 먹는다. */
    @GameTest(template = "empty_5x4x5")
    public static void chorusJellyTeleportsNearby(GameTestHelper helper) {
        helper.assertTrue(ChorusJellyItem.RANGE == 8, "범위는 코러스 열매(16)의 절반");
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 start = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2, 1, 2)));
        player.moveTo(start);
        new ItemStack(ModItems.CHORUS_JELLY.get()).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(Math.abs(player.getX() - start.x) <= 4 && Math.abs(player.getZ() - start.z) <= 4,
                "가로 4칸 안: " + player.position() + " / " + start);
        helper.assertTrue(player.getCooldowns().isOnCooldown(ModItems.CHORUS_JELLY.get()), "다시 먹기 대기");
        helper.succeed();
    }

    /** 공허 와인은 느린 낙하 1분, 별빛 와인은 재생이 한 단계 세다 (재생 II). 다른 품종은 재생 I. */
    @GameTest(template = "empty_5x4x5")
    public static void endWinesHaveVarietyEffects(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Player voidDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        ModItems.AGED_WINE.get().affectConsumer(GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.VOID_GRAPE.get()), level, voidDrinker);
        var fall = voidDrinker.getEffect(MobEffects.SLOW_FALLING);
        helper.assertTrue(fall != null && fall.getDuration() == 1200, "공허 와인 느린 낙하 1분: " + fall);
        helper.assertTrue(voidDrinker.getEffect(MobEffects.REGENERATION).getAmplifier() == 0, "공허 와인 재생 I");

        Player starDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        ModItems.AGED_WINE.get().affectConsumer(GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.STARLIGHT_GRAPE.get()), level, starDrinker);
        helper.assertTrue(starDrinker.getEffect(MobEffects.REGENERATION).getAmplifier() == 1, "별빛 와인 재생 II");
        helper.assertFalse(starDrinker.hasEffect(MobEffects.SLOW_FALLING), "별빛 와인은 느린 낙하가 없다");
        helper.succeed();
    }

    // 남은 엔드 재료 요리: 코러스 토마토·엔더 향신료, 은하버섯·수정 소금, 수정연근·공허 식초가 쓰인다.
    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void chorusTomatoPastaCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.CHORUS_TOMATO_PASTA.get(), s(ModItems.RAW_NOODLES.get()), s(ModItems.CHORUS_TOMATO.get()),
                s(ModItems.CHORUS_TOMATO.get()), s(ModItems.ENDER_SPICE.get()));
    }

    @GameTest(template = "empty_5x4x5", timeoutTicks = 400)
    public static void galaxyMushroomRisottoCooksInPot(GameTestHelper helper) {
        cooks(helper, ModItems.GALAXY_MUSHROOM_RISOTTO.get(), s(ModItems.VOID_RICE.get()), s(ModItems.GALAXY_MUSHROOM.get()),
                s(ModItems.GALAXY_MUSHROOM.get()), s(ModItems.CRYSTAL_SALT.get()),
                s(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get()));
    }

    /** 파스타는 점프 강화 1분, 리조또는 행운 3분 (그릇이 남는다), 절임은 공허 식초·수정 소금으로 둘을 만들고 저항 30초. */
    @GameTest(template = "empty_5x4x5")
    public static void leftoverEndIngredientDishes(GameTestHelper helper) {
        eats(helper, ModItems.CHORUS_TOMATO_PASTA.get(), MobEffects.JUMP, ModItems.DIMENSION_MEAL_EFFECT_TICKS, Items.BOWL);
        eats(helper, ModItems.GALAXY_MUSHROOM_RISOTTO.get(), MobEffects.LUCK, FoodValues.MEDIUM_DURATION, Items.BOWL);
        eats(helper, ModItems.CRYSTAL_LOTUS_PICKLE.get(), MobEffects.DAMAGE_RESISTANCE, FoodValues.BRIEF_DURATION, null);
        for (Item soup : List.of(ModItems.CHORUS_TOMATO_PASTA.get(), ModItems.GALAXY_MUSHROOM_RISOTTO.get())) {
            helper.assertTrue(new ItemStack(soup).is(Tags.Items.FOODS_SOUP), soup + " 수프 태그");
        }
        ItemStack pickle = craft(helper, 2, 2, s(ModItems.CRYSTAL_LOTUS_ROOT.get()), s(ModItems.CRYSTAL_LOTUS_ROOT.get()),
                s(ModItems.VOID_VINEGAR.get()), s(ModItems.CRYSTAL_SALT.get()));
        helper.assertTrue(pickle.is(ModItems.CRYSTAL_LOTUS_PICKLE.get()) && pickle.getCount() == 2, "수정연근 절임 둘: " + pickle);
        helper.succeed();
    }
}
