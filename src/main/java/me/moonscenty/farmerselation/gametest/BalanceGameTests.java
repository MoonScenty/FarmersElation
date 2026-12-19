package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 수치 균형 (설계 문서 19장 "밸런스 점검"): 다른 값과 견줘야 뜻이 있는 것만 본다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BalanceGameTests {
    private BalanceGameTests() {
    }

    /** 주민이 에메랄드 하나에 사들이는 개수. 거래가 없으면 0. */
    private static int perEmerald(GameTestHelper helper, Item item) {
        Villager villager = EntityType.VILLAGER.create(helper.getLevel());
        for (var levels : VillagerTrades.TRADES.values()) {
            for (VillagerTrades.ItemListing[] listings : levels.values()) {
                for (VillagerTrades.ItemListing listing : listings) {
                    MerchantOffer offer = listing instanceof VillagerTrades.TreasureMapForEmeralds
                            ? null : listing.getOffer(villager, helper.getLevel().random);
                    if (offer != null && offer.getBaseCostA().is(item) && offer.getResult().is(Items.EMERALD)) {
                        return offer.getBaseCostA().getCount();
                    }
                }
            }
        }
        return 0;
    }

    private static FoodProperties food(Item item) {
        return new ItemStack(item).getFoodProperties(null);
    }

    /** 고추를 빻기만 해서 몇 배로 벌지 못하고, 포도를 말리면 생포도보다는 값을 더 받는다. */
    @GameTest(template = "empty_5x4x5")
    public static void processedGoodsSellFairly(GameTestHelper helper) {
        int pepper = perEmerald(helper, ModItems.CHILI_PEPPER.get());
        int powder = perEmerald(helper, ModItems.CHILI_POWDER.get());
        helper.assertTrue(pepper == 22 && powder == 24, "고추 " + pepper + ", 고춧가루 " + powder);
        int raisins = perEmerald(helper, ModItems.RAISINS.get());
        for (Item grape : List.of(ModItems.RED_GRAPE.get(), ModItems.PINK_GRAPE.get(), ModItems.MUSCAT_GRAPE.get())) {
            helper.assertTrue(raisins > 0 && raisins < perEmerald(helper, grape), "건포도 " + raisins + " < " + grape);
        }
        helper.succeed();
    }

    /** 장이 드는 한 그릇은 FD 편안함이 있다. 육포는 빨리 먹고, 드래곤베리 타르트는 라즈베리 타르트만큼 든든하다. */
    @GameTest(template = "empty_5x4x5")
    public static void slowFoodsAreWorthTheWait(GameTestHelper helper) {
        for (Item bowl : List.of(ModItems.TTEOKBOKKI.get(), ModItems.CHEESE_TTEOKBOKKI.get(), ModItems.BIBIM_GUKSU.get(),
                ModItems.SOY_SAUCE_EGG_RICE.get())) {
            int expected = bowl == ModItems.SOY_SAUCE_EGG_RICE.get() ? 60 * 20 : 3 * 60 * 20;
            helper.assertTrue(food(bowl).effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)
                    && e.effect().getDuration() == expected), "편안함: " + bowl);
        }
        helper.assertTrue(food(ModItems.JERKY.get()).eatSeconds() < 1.0F, "육포는 빨리 먹는다");
        helper.assertTrue(food(ModItems.DRAGON_BERRY_TART.get()).nutrition() == food(ModItems.RASPBERRY_TART.get()).nutrition(),
                "드래곤베리 타르트 허기");
        helper.succeed();
    }
}
