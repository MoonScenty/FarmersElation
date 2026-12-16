package me.moonscenty.farmerselation.gametest;

import java.util.List;
import java.util.Map;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FermentationJarBlock;
import me.moonscenty.farmerselation.block.entity.FermentationJarBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.registry.ModEffects;

/** 장 담그기: 대두 → 생메주(찜기) → 메주(건조대) → 된장·고추장(발효 항아리), 간장(압착기), 장 요리. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class JangGameTests {
    private static final BlockPos JAR = new BlockPos(2, 1, 2);

    private JangGameTests() {
    }

    /** 장을 만드는 길과 장 요리 레시피가 모두 있고, 결과가 맞다. 소금은 어디에도 들어가지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void jangChainHasRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        Map<String, Item> expected = Map.of(
                "steaming/fresh_meju", ModItems.FRESH_MEJU.get(),
                "drying/meju", ModItems.MEJU.get(),
                "jar_fermenting/doenjang", ModItems.DOENJANG.get(),
                "jar_fermenting/gochujang", ModItems.GOCHUJANG.get(),
                "pressing/soy_sauce", ModItems.SOY_SAUCE.get(),
                "cooking/doenjang_jjigae", ModItems.DOENJANG_JJIGAE.get(),
                "cooking/tteokbokki", ModItems.TTEOKBOKKI.get(),
                "cooking/bibimbap", ModItems.BIBIMBAP.get(),
                "cooking/soy_sauce_egg_rice", ModItems.SOY_SAUCE_EGG_RICE.get());
        expected.forEach((id, result) -> {
            var holder = recipes.byKey(FarmersElation.id(id));
            helper.assertTrue(holder.isPresent(), "레시피가 없다: " + id);
            helper.assertTrue(holder.get().value().getResultItem(helper.getLevel().registryAccess()).is(result), id + " 결과");
        });

        ServerLevel level = helper.getLevel();
        ItemStack rice = new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.RICE.get());
        ItemStack chili = new ItemStack(ModItems.CHILI_POWDER.get());
        CraftingInput grid = CraftingInput.of(3, 2, List.of(new ItemStack(ModItems.MEJU.get()), chili, chili.copy(),
                rice, new ItemStack(Items.SUGAR), ItemStack.EMPTY));
        ItemStack base = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(base.is(ModItems.GOCHUJANG_BASE.get()), "고추장 반죽: " + base);

        helper.assertTrue(new ItemStack(ModItems.SOY_SAUCE.get()).getCraftingRemainingItem().is(Items.GLASS_BOTTLE),
                "간장을 쓰면 병이 남는다");
        for (Item bowl : List.of(ModItems.DOENJANG_JJIGAE.get(), ModItems.TTEOKBOKKI.get(), ModItems.BIBIMBAP.get(),
                ModItems.SOY_SAUCE_EGG_RICE.get())) {
            helper.assertTrue(new ItemStack(bowl).getCraftingRemainingItem().is(Items.BOWL), "그릇이 남는다: " + bowl);
        }
        var stew = new ItemStack(ModItems.DOENJANG_JJIGAE.get()).getFoodProperties(null);
        helper.assertTrue(stew != null && stew.effects().stream().anyMatch(e -> e.effect().is(ModEffects.COMFORT)),
                "된장찌개는 편안함 효과");
        var bibimbap = new ItemStack(ModItems.BIBIMBAP.get()).getFoodProperties(null);
        helper.assertTrue(bibimbap != null && bibimbap.effects().stream().anyMatch(e -> e.effect().is(ModEffects.NOURISHMENT)),
                "비빔밥은 영양 효과");
        helper.succeed();
    }

    /** 메주는 하루 익혀 된장, 고추장 반죽은 하루 익혀 고추장. 다 익으면 항아리 입에 그 장이 보인다. */
    @GameTest(template = "empty_5x4x5")
    public static void jarFermentsMejuAndGochujang(GameTestHelper helper) {
        helper.setBlock(JAR, ModBlocks.FERMENTATION_JAR.get());
        FermentationJarBlockEntity jar = (FermentationJarBlockEntity) helper.getBlockEntity(JAR);
        jar.insert(new ItemStack(ModItems.MEJU.get(), 2));
        ferment(helper, jar, 23999);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.FERMENTING);
        ferment(helper, jar, 1);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.DOENJANG);
        helper.assertTrue(jar.takeOut().getCount() == 2, "된장 둘");

        jar.insert(new ItemStack(ModItems.GOCHUJANG_BASE.get()));
        ferment(helper, jar, 24000);
        helper.assertBlockProperty(JAR, FermentationJarBlock.CONTENTS, FermentationJarBlock.Contents.GOCHUJANG);
        helper.assertTrue(jar.getOutput().is(ModItems.GOCHUJANG.get()), "고추장: " + jar.getOutput());
        helper.succeed();
    }

    private static void ferment(GameTestHelper helper, FermentationJarBlockEntity jar, int ticks) {
        BlockPos pos = helper.absolutePos(JAR);
        for (int i = 0; i < ticks; i++) {
            FermentationJarBlockEntity.serverTick(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), jar);
        }
    }
}
