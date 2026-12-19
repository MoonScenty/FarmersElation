package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

/** 맥주, 과일주, 쌀 술: 2칸으로 자라는 홉, 요리 냄비의 맥즙 셋과 술밑 둘, 발효통의 맥주 셋, 과일주 셋, 쌀 술 둘. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BeerGameTests {
    private static final String EMPTY = "empty_5x4x5";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private BeerGameTests() {
    }

    private static ItemStack cook(ServerLevel level, Item... ingredients) {
        ItemStackHandler pot = new ItemStackHandler(6);
        for (int i = 0; i < ingredients.length; i++) {
            pot.setStackInSlot(i, new ItemStack(ingredients[i]));
        }
        return level.getRecipeManager().getRecipeFor(ModRecipeTypes.COOKING.get(), new RecipeWrapper(pot), level)
                .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static FermentationVatBlockEntity vat(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        return helper.getBlockEntity(POS);
    }

    private static void use(GameTestHelper helper, Player player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.useBlock(POS, player);
    }

    /** 발효를 기다리지 않도록 진행도를 끝 직전으로 옮긴다. */
    private static void nearlyDone(GameTestHelper helper, FermentationVatBlockEntity vat) {
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag = vat.saveWithoutMetadata(registries);
        tag.putInt("progress", FermentingRecipe.DEFAULT_PROCESSING_TIME - 5);
        vat.loadWithComponents(tag, registries);
    }

    /** 홉은 옥수수처럼 2칸으로 자라고, 다 자라면 홉을 떨어뜨린다. */
    @GameTest(template = EMPTY)
    public static void hopsClimbTwoBlocksAndDropHops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos lower = POS.above();
        helper.setBlock(POS, Blocks.FARMLAND);
        helper.setBlock(lower, ModBlocks.HOPS_CROP.get());
        TallCropBlock crop = ModBlocks.HOPS_CROP.get();
        for (int i = 0; i < TallCropBlock.MAX_AGE; i++) {
            crop.performBonemeal(level, level.random, helper.absolutePos(lower), helper.getBlockState(lower));
        }
        helper.assertBlockPresent(crop, lower.above());
        helper.assertBlockProperty(lower, TallCropBlock.AGE, TallCropBlock.MAX_AGE);
        level.destroyBlock(helper.absolutePos(lower), true);
        helper.assertBlockNotPresent(crop, lower.above());
        helper.assertItemEntityPresent(ModItems.HOPS.get(), lower, 3.0);
        helper.succeed();
    }

    /** 보리 둘과 홉은 맥즙, 볶은 보리 둘과 홉은 흑맥즙, 밀 둘과 홉은 밀맥즙. 홉이 빠지면 맥즙이 아니고, 볶은 보리 둘은 그대로 보리차다. */
    @GameTest(template = EMPTY)
    public static void potBoilsWort(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item barley = ModItems.BARLEY.get();
        Item roasted = ModItems.ROASTED_BARLEY.get();
        Item hops = ModItems.HOPS.get();
        helper.assertTrue(cook(level, barley, barley, hops).is(ModItems.WORT.get()), "맥즙");
        helper.assertTrue(cook(level, roasted, roasted, hops).is(ModItems.DARK_WORT.get()), "흑맥즙");
        helper.assertTrue(cook(level, barley, barley).isEmpty(), "홉 없이는 아무것도 안 된다");
        helper.assertTrue(cook(level, roasted, roasted).is(ModItems.BARLEY_TEA.get()), "보리차는 그대로");
        helper.assertTrue(cook(level, Items.WHEAT, Items.WHEAT, hops).is(ModItems.WHEAT_WORT.get()), "밀맥즙");
        helper.succeed();
    }

    /** 맥즙 두 병과 효모를 넣으면 맥주 두 병이 되고 빈 병으로 떠낸다. 흑맥즙은 섞어 부을 수 없다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void wortFermentsIntoBeer(GameTestHelper helper) {
        ferment(helper, ModItems.WORT.get(), ModItems.DARK_WORT.get(), ModItems.YEAST.get(), ModItems.BEER.get());
    }

    /** 흑맥즙은 흑맥주가 된다. 네더 효모로도 띄운다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void darkWortFermentsIntoDarkBeer(GameTestHelper helper) {
        ferment(helper, ModItems.DARK_WORT.get(), ModItems.WORT.get(), ModItems.SOUL_YEAST.get(), ModItems.DARK_BEER.get());
    }

    /** 밀맥즙은 밀맥주가 된다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void wheatWortFermentsIntoWheatBeer(GameTestHelper helper) {
        ferment(helper, ModItems.WHEAT_WORT.get(), ModItems.WORT.get(), ModItems.YEAST.get(), ModItems.WHEAT_BEER.get());
    }

    /** 사과 주스는 사과주가 된다. 다른 과일 주스는 섞어 부을 수 없다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void appleJuiceFermentsIntoCider(GameTestHelper helper) {
        ferment(helper, ModItems.APPLE_JUICE.get(), ModItems.PEAR_JUICE.get(), ModItems.YEAST.get(), ModItems.APPLE_CIDER.get());
    }

    /** 배 주스는 배주가 된다. 공허 효모로도 띄운다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void pearJuiceFermentsIntoPearWine(GameTestHelper helper) {
        ferment(helper, ModItems.PEAR_JUICE.get(), ModItems.PEACH_JUICE.get(), ModItems.VOID_YEAST.get(), ModItems.PEAR_WINE.get());
    }

    /** 복숭아 주스는 복숭아주가 된다. 술이 되지 않는 오렌지 주스는 아예 부을 수 없다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void peachJuiceFermentsIntoPeachWine(GameTestHelper helper) {
        helper.setBlock(POS.above(2), ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity empty = helper.getBlockEntity(POS.above(2));
        helper.assertFalse(empty.canPour(new ItemStack(ModItems.ORANGE_JUICE.get())), "오렌지 주스로는 술을 못 빚는다");
        ferment(helper, ModItems.PEACH_JUICE.get(), ModItems.APPLE_JUICE.get(), ModItems.SOUL_YEAST.get(), ModItems.PEACH_WINE.get());
    }

    /** 꿀병은 그대로 벌꿀주가 된다. 베리 주스와는 섞이지 않는다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void honeyFermentsIntoMead(GameTestHelper helper) {
        ferment(helper, Items.HONEY_BOTTLE, ModItems.BERRY_JUICE.get(), ModItems.YEAST.get(), ModItems.MEAD.get());
    }

    /** 베리 주스는 베리 와인이 된다. 꿀병과는 섞이지 않는다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void berryJuiceFermentsIntoBerryWine(GameTestHelper helper) {
        ferment(helper, ModItems.BERRY_JUICE.get(), Items.HONEY_BOTTLE, ModItems.SOUL_YEAST.get(), ModItems.BERRY_WINE.get());
    }

    /** 매실청은 매실주가 된다. 베리 주스와는 섞이지 않는다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void greenPlumSyrupFermentsIntoGreenPlumWine(GameTestHelper helper) {
        ferment(helper, ModItems.GREEN_PLUM_SYRUP.get(), ModItems.BERRY_JUICE.get(), ModItems.YEAST.get(), ModItems.GREEN_PLUM_WINE.get());
    }

    /** 스파클링 밑술은 스파클링 와인이 된다. 포도 주스와는 섞이지 않는다. 공허 효모로도 띄운다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void sparklingMustFermentsIntoSparklingWine(GameTestHelper helper) {
        ferment(helper, ModItems.SPARKLING_MUST.get(), ModItems.GRAPE_JUICE.get(), ModItems.VOID_YEAST.get(), ModItems.SPARKLING_WINE.get());
    }

    /** 포도 둘과 설탕을 끓이면 스파클링 밑술. 품종은 섞여도 되고, 설탕이 빠지면 안 된다. */
    @GameTest(template = EMPTY)
    public static void grapesCookIntoSparklingMust(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item red = ModItems.RED_GRAPE.get();
        helper.assertTrue(cook(level, red, red, Items.SUGAR).is(ModItems.SPARKLING_MUST.get()), "적포도 둘");
        helper.assertTrue(cook(level, red, ModItems.GOLDEN_GRAPE.get(), Items.SUGAR).is(ModItems.SPARKLING_MUST.get()), "섞은 포도");
        helper.assertFalse(cook(level, red, red).is(ModItems.SPARKLING_MUST.get()), "설탕 없이는 안 된다");
        helper.succeed();
    }

    /** 매실 셋과 설탕, 빈 병으로 재운 매실은 항아리에서 매실청이 되고, 항아리에 매실청 모습이 보인다. */
    @GameTest(template = EMPTY)
    public static void sugaredGreenPlumsSteepIntoSyrup(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item plum = ModItems.GREEN_PLUM.get();
        var grid = net.minecraft.world.item.crafting.CraftingInput.of(3, 2, java.util.stream.Stream.of(plum, plum, plum, Items.SUGAR, Items.GLASS_BOTTLE, Items.AIR)
                .map(ItemStack::new).toList());
        var recipe = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, grid, level).orElseThrow().value();
        ItemStack sugared = recipe.assemble(grid, level.registryAccess());
        helper.assertTrue(sugared.is(ModItems.SUGARED_GREEN_PLUMS.get()) && sugared.getCount() == 1, "재운 매실: " + sugared);
        helper.setBlock(POS, ModBlocks.FERMENTATION_JAR.get());
        me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity jar = helper.getBlockEntity(POS);
        helper.assertTrue(jar.insert(sugared.copyWithCount(2)).isEmpty(), "항아리에 들어간다");
        for (int i = 0; i < me.moonscenty.farmerselation.recipe.JarFermentingRecipe.DEFAULT_PROCESSING_TIME; i++) {
            me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity.serverTick(level, helper.absolutePos(POS), helper.getBlockState(POS), jar);
        }
        helper.assertTrue(jar.getOutput().is(ModItems.GREEN_PLUM_SYRUP.get()) && jar.getOutput().getCount() == 2, "매실청 둘: " + jar.getOutput());
        helper.assertBlockProperty(POS, me.moonscenty.farmerselation.block.FermentationJarBlock.CONTENTS,
                me.moonscenty.farmerselation.block.FermentationJarBlock.Contents.GREEN_PLUM_SYRUP);
        helper.succeed();
    }

    /** 쌀 둘과 밀은 술밑, 쌀 셋은 맑은 술밑. 쌀 하나는 그대로 FD 쌀밥이고, 쌀과 보리는 그대로 보리밥이다. */
    @GameTest(template = EMPTY)
    public static void riceCooksIntoMash(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Item rice = vectorwing.farmersdelight.common.registry.ModItems.RICE.get();
        helper.assertTrue(cook(level, rice, rice, Items.WHEAT).is(ModItems.RICE_MASH.get()), "술밑");
        helper.assertTrue(cook(level, rice, rice, rice).is(ModItems.CLEAR_RICE_MASH.get()), "맑은 술밑");
        helper.assertTrue(cook(level, rice).is(vectorwing.farmersdelight.common.registry.ModItems.COOKED_RICE.get()), "쌀밥은 그대로");
        helper.assertTrue(cook(level, rice, ModItems.BARLEY.get()).is(ModItems.BARLEY_RICE.get()), "보리밥은 그대로");
        helper.succeed();
    }

    /** 술밑은 막걸리가 된다. 맑은 술밑은 섞어 부을 수 없다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void riceMashFermentsIntoMakgeolli(GameTestHelper helper) {
        ferment(helper, ModItems.RICE_MASH.get(), ModItems.CLEAR_RICE_MASH.get(), ModItems.YEAST.get(), ModItems.MAKGEOLLI.get());
    }

    /** 맑은 술밑은 청주가 된다. 영혼 효모로도 띄운다. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void clearRiceMashFermentsIntoCheongju(GameTestHelper helper) {
        ferment(helper, ModItems.CLEAR_RICE_MASH.get(), ModItems.RICE_MASH.get(), ModItems.SOUL_YEAST.get(), ModItems.CHEONGJU.get());
    }

    private static void ferment(GameTestHelper helper, Item wort, Item other, Item yeast, Item beer) {
        FermentationVatBlockEntity vat = vat(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(wort, 2));
        helper.useBlock(POS, player);
        helper.assertTrue(vat.getLiquid().is(wort) && vat.getLiquid().getCount() == 2, "두 병을 붓는다: " + vat.getLiquid());
        helper.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 2, "빈 병 둘을 돌려받는다");
        helper.assertFalse(vat.canPour(new ItemStack(other)), "다른 액체는 섞이지 않는다");
        int raw = vat.getLiquidColor();
        use(helper, player, new ItemStack(yeast));
        helper.assertTrue(vat.getResultPreview().is(beer), "무슨 술이 될지 보인다: " + vat.getResultPreview());
        nearlyDone(helper, vat);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(vat.getLiquid().is(beer), "술이 돼야 한다: " + vat.getLiquid()))
                .thenExecute(() -> {
                    helper.assertTrue(vat.getLiquid().getCount() == 2, "두 병 그대로");
                    helper.assertTrue(vat.getLiquidColor() != raw, "색이 바뀐다");
                    player.getInventory().clearContent();
                    use(helper, player, new ItemStack(Items.GLASS_BOTTLE));
                    helper.assertTrue(player.getInventory().countItem(beer) == 1, "빈 병으로 술 한 병을 뜬다");
                    helper.assertTrue(vat.getLiquid().getCount() == 1, "통에는 한 병이 남는다");
                })
                .thenSucceed();
    }

    /** 맥주는 성급함, 흑맥주는 저항, 밀맥주는 점프 강화, 과일주는 신속·화염 저항·흡수, 막걸리는 편안함, 청주는 야간 투시, 베리 와인은 행운, 매실주는 영양 공급, 스파클링 와인은 느린 낙하를 2분, 벌꿀주는 재생을 20초 주고 잠깐 어지럽다. 맥즙과 술밑은 효과가 없다. 모두 배불러도 마시고 병이 남는다. */
    @GameTest(template = EMPTY)
    public static void beerEffects(GameTestHelper helper) {
        for (Item drink : List.of(ModItems.WORT.get(), ModItems.DARK_WORT.get(), ModItems.WHEAT_WORT.get(), ModItems.BEER.get(),
                ModItems.DARK_BEER.get(), ModItems.WHEAT_BEER.get(), ModItems.APPLE_CIDER.get(), ModItems.PEAR_WINE.get(),
                ModItems.PEACH_WINE.get(), ModItems.RICE_MASH.get(), ModItems.CLEAR_RICE_MASH.get(), ModItems.MAKGEOLLI.get(),
                ModItems.CHEONGJU.get(), ModItems.MEAD.get(), ModItems.BERRY_WINE.get(), ModItems.GREEN_PLUM_SYRUP.get(),
                ModItems.SPARKLING_MUST.get(), ModItems.GREEN_PLUM_WINE.get(), ModItems.SPARKLING_WINE.get())) {
            ItemStack stack = new ItemStack(drink);
            helper.assertTrue(stack.getCraftingRemainingItem().is(Items.GLASS_BOTTLE), "병이 남는다: " + stack);
            helper.assertTrue(stack.get(DataComponents.FOOD).canAlwaysEat(), "배불러도 마신다: " + stack);
        }
        assertDrunk(helper, ModItems.BEER.get(), MobEffects.DIG_SPEED);
        assertDrunk(helper, ModItems.DARK_BEER.get(), MobEffects.DAMAGE_RESISTANCE, 45);
        assertDrunk(helper, ModItems.WHEAT_BEER.get(), MobEffects.JUMP);
        assertDrunk(helper, ModItems.APPLE_CIDER.get(), MobEffects.MOVEMENT_SPEED);
        assertDrunk(helper, ModItems.PEAR_WINE.get(), MobEffects.FIRE_RESISTANCE);
        assertDrunk(helper, ModItems.PEACH_WINE.get(), MobEffects.ABSORPTION, 30);
        assertDrunk(helper, ModItems.BERRY_WINE.get(), MobEffects.LUCK);
        assertDrunk(helper, ModItems.GREEN_PLUM_WINE.get(), vectorwing.farmersdelight.common.registry.ModEffects.NOURISHMENT);
        assertDrunk(helper, ModItems.SPARKLING_WINE.get(), MobEffects.SLOW_FALLING);
        Player mead = drink(helper, ModItems.MEAD.get());
        helper.assertTrue(mead.hasEffect(MobEffects.REGENERATION) && mead.getEffect(MobEffects.REGENERATION).getDuration() == 400
                && mead.hasEffect(MobEffects.CONFUSION), "벌꿀주: 재생 20초, 잠깐 어지럽다");
        assertDrunk(helper, ModItems.MAKGEOLLI.get(), vectorwing.farmersdelight.common.registry.ModEffects.COMFORT);
        assertDrunk(helper, ModItems.CHEONGJU.get(), MobEffects.NIGHT_VISION);
        helper.assertTrue(drink(helper, ModItems.WORT.get()).getActiveEffects().isEmpty(), "맥즙은 술이 아니다");
        helper.assertTrue(drink(helper, ModItems.RICE_MASH.get()).getActiveEffects().isEmpty(), "술밑은 술이 아니다");
        helper.assertTrue(drink(helper, ModItems.GREEN_PLUM_SYRUP.get()).getActiveEffects().isEmpty(), "매실청은 술이 아니다");
        helper.assertTrue(drink(helper, ModItems.SPARKLING_MUST.get()).getActiveEffects().isEmpty(), "밑술은 술이 아니다");
        helper.succeed();
    }

    private static Player drink(GameTestHelper helper, Item item) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        new ItemStack(item).finishUsingItem(helper.getLevel(), player);
        return player;
    }

    private static void assertDrunk(GameTestHelper helper, Item item, Holder<MobEffect> effect) {
        assertDrunk(helper, item, effect, 120);
    }

    private static void assertDrunk(GameTestHelper helper, Item item, Holder<MobEffect> effect, int seconds) {
        Player player = drink(helper, item);
        helper.assertTrue(player.hasEffect(effect) && player.getEffect(effect).getDuration() == seconds * 20, "효과 " + seconds + "초: " + item);
        helper.assertTrue(player.hasEffect(MobEffects.CONFUSION) && player.getEffect(MobEffects.CONFUSION).getDuration() == 100,
                "잠깐 어지럽다: " + item);
    }
}
