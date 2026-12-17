package me.moonscenty.farmerselation.gametest;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.recipe.FermentingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 드래곤 와인 (설계 문서 7.5, 고급 복합 효과): 드래곤베리 과즙을 공허 효모로 발효하면 품종 자리에 드래곤베리가 담긴 미숙성 와인이
 * 되고, 숙성·병입·와인잔은 포도 와인과 같다. 마시면 재생 II에 힘·흡수가 붙는다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DragonWineGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private DragonWineGameTests() {
    }

    /** 발효통에 드래곤 과즙을 부으면 드래곤 와인이 될 것으로 보인다. 보통 효모로는 안 되고 공허 효모가 필요하다. */
    @GameTest(template = "empty_5x4x5")
    public static void dragonJuiceFermentsWithVoidYeast(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        ItemStack juice = new ItemStack(ModItems.DRAGON_JUICE.get(), 2);
        helper.assertTrue(vat.canPour(juice), "드래곤 과즙을 부을 수 있다");
        vat.pour(juice);
        vat.pour(juice);
        ItemStack preview = vat.getResultPreview();
        helper.assertTrue(preview.is(ModItems.YOUNG_WINE.get()) && preview.getCount() == 2, "미숙성 와인 두 병: " + preview);
        helper.assertTrue(preview.get(ModDataComponents.GRAPE.get()) == ModItems.DRAGON_BERRY.get(), "품종은 드래곤베리");

        vat.addStarter(new ItemStack(ModItems.YEAST.get()));
        helper.assertTrue(vat.isMissingStarter(), "보통 효모로는 발효하지 않는다");
        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get().defaultBlockState());
        vat = helper.getBlockEntity(POS);
        vat.pour(juice);
        vat.addStarter(new ItemStack(ModItems.VOID_YEAST.get()));
        helper.assertFalse(vat.isMissingStarter(), "공허 효모로 발효한다");

        var recipe = helper.getLevel().getRecipeManager().byKey(FarmersElation.id("fermenting/young_dragon_wine"));
        helper.assertTrue(recipe.isPresent() && recipe.get().value() instanceof FermentingRecipe f
                && f.processingTime() == FermentingRecipe.DEFAULT_PROCESSING_TIME * 2, "포도 와인보다 두 배 오래 걸린다");
        helper.succeed();
    }

    /** 숙성한 드래곤 와인: 재생 II, 잔마다 힘·흡수 1분. 이름과 자홍빛 색이 따로 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void dragonWineHasCompoundEffects(GameTestHelper helper) {
        ItemStack wine = GrapeDrinkItem.of(ModItems.AGED_WINE.get(), ModItems.DRAGON_BERRY.get());
        Player drinker = helper.makeMockPlayer(GameType.SURVIVAL);
        ModItems.AGED_WINE.get().affectConsumer(wine, helper.getLevel(), drinker);
        helper.assertTrue(drinker.getEffect(MobEffects.REGENERATION).getAmplifier() == 1, "재생 II");
        var strength = drinker.getEffect(MobEffects.DAMAGE_BOOST);
        var absorption = drinker.getEffect(MobEffects.ABSORPTION);
        helper.assertTrue(strength != null && strength.getDuration() == 1200, "힘 1분: " + strength);
        helper.assertTrue(absorption != null && absorption.getDuration() == 1200, "흡수 1분: " + absorption);

        ItemStack bottled = GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), ModItems.DRAGON_BERRY.get());
        Player bottleDrinker = helper.makeMockPlayer(GameType.SURVIVAL);
        ModItems.BOTTLED_WINE.get().affectConsumer(bottled, helper.getLevel(), bottleDrinker);
        helper.assertTrue(bottleDrinker.getEffect(MobEffects.DAMAGE_BOOST).getDuration() == 2400, "병입 와인은 두 잔 분량");

        helper.assertTrue(ModItems.AGED_WINE.get().color(wine) == 0x8A1F5A, "드래곤 와인 색");
        helper.assertTrue(wine.getHoverName().getString().equals(Component.translatable(
                ModItems.AGED_WINE.get().varietyDescriptionId(ModItems.DRAGON_BERRY.get())).getString()), "드래곤 와인 이름");
        helper.succeed();
    }
}
