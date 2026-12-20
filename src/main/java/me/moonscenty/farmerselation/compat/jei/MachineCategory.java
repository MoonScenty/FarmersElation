package me.moonscenty.farmerselation.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.item.WineGrade;
import me.moonscenty.farmerselation.recipe.BottlingRecipe;
import me.moonscenty.farmerselation.recipe.CheeseMakingRecipe;
import me.moonscenty.farmerselation.recipe.ChillingRecipe;
import me.moonscenty.farmerselation.recipe.ChurningRecipe;
import me.moonscenty.farmerselation.recipe.CompostingRecipe;
import me.moonscenty.farmerselation.recipe.CulturingRecipe;
import me.moonscenty.farmerselation.recipe.HoneyMakingRecipe;
import me.moonscenty.farmerselation.recipe.MachineInput;
import me.moonscenty.farmerselation.recipe.WineAgingRecipe;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * 장비마다 하나뿐인 가공(버터 젓기, 치즈 엉기기, 효모 배양, 퇴비, 별빛 꿀, 냉각, 병입, 와인 숙성)의 화면.
 * 왼쪽에 재료를 위에서부터 쌓고, 가운데 화살표, 오른쪽에 결과, 아래에 시간이나 횟수를 적는다.
 */
public abstract class MachineCategory<R extends Recipe<?>> extends AbstractRecipeCategory<RecipeHolder<R>> {
    public static final RecipeType<RecipeHolder<ChurningRecipe>> CHURNING = type("churning");
    public static final RecipeType<RecipeHolder<CheeseMakingRecipe>> CHEESE_MAKING = type("cheese_making");
    public static final RecipeType<RecipeHolder<CulturingRecipe>> CULTURING = type("culturing");
    public static final RecipeType<RecipeHolder<CompostingRecipe>> COMPOSTING = type("composting");
    public static final RecipeType<RecipeHolder<HoneyMakingRecipe>> HONEY_MAKING = type("honey_making");
    public static final RecipeType<RecipeHolder<ChillingRecipe>> CHILLING = type("chilling");
    public static final RecipeType<RecipeHolder<BottlingRecipe>> BOTTLING = type("bottling");
    public static final RecipeType<RecipeHolder<WineAgingRecipe>> WINE_AGING = type("wine_aging");

    static final String CHURNS_KEY = key("churning.churns");
    static final String ICE_KEY = key("chilling.ice");
    static final String DAYS_KEY = key("wine_aging.days");

    private static final int WIDTH = 100;
    private static final int SLOT = 19;

    private final int inputs;

    private MachineCategory(IGuiHelper guiHelper, RecipeType<RecipeHolder<R>> type, Item machine, int inputs) {
        super(type, Component.translatable(key(type.getUid().getPath())), guiHelper.createDrawableItemLike(machine),
                WIDTH, inputs * SLOT + 14);
        this.inputs = inputs;
    }

    private static <R extends Recipe<?>> RecipeType<RecipeHolder<R>> type(String name) {
        return RecipeType.createRecipeHolderType(FarmersElation.id(name));
    }

    private static String key(String name) {
        return "jei." + FarmersElation.MOD_ID + "." + name;
    }

    /** 재료 칸마다 돌아가며 보일 것들. */
    protected abstract List<List<ItemStack>> inputs(R recipe);

    /** 결과. 여러 개면 첫 재료와 같은 차례로 바뀐다 (품종이 이어지는 와인). */
    protected abstract List<ItemStack> outputs(R recipe);

    /** 화살표가 차오르는 틱. 손으로 하는 일이면 0. */
    protected abstract int ticks(R recipe);

    protected Component note(R recipe) {
        return Component.translatable(MillingCategory.TIME_KEY, MillingCategory.seconds(ticks(recipe)));
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<R> holder, IFocusGroup focuses) {
        IIngredientAcceptor<?> first = null;
        List<List<ItemStack>> all = inputs(holder.value());
        for (int i = 0; i < all.size(); i++) {
            IIngredientAcceptor<?> slot = builder.addInputSlot(1, 1 + i * SLOT).setStandardSlotBackground().addItemStacks(all.get(i));
            first = first == null ? slot : first;
        }
        List<ItemStack> results = outputs(holder.value());
        IIngredientAcceptor<?> output = builder.addOutputSlot(WIDTH - 21, middle()).setOutputSlotBackground().addItemStacks(results);
        if (first != null && results.size() > 1) {
            builder.createFocusLink(first, output);
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<R> holder, IFocusGroup focuses) {
        int ticks = ticks(holder.value());
        (ticks > 0 ? builder.addAnimatedRecipeArrowWidget(ticks) : builder.addRecipeArrowWidget()).setPosition(36, middle());
        builder.addText(note(holder.value()), WIDTH, 10)
                .setPosition(0, getHeight() - 10)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0xFF808080);
    }

    private int middle() {
        return (inputs - 1) * SLOT / 2 + 2;
    }

    private static List<ItemStack> items(Ingredient ingredient) {
        return Arrays.asList(ingredient.getItems());
    }

    /** 와인이면 품종마다 하나씩, 아니면 그대로. */
    private static List<ItemStack> varieties(List<ItemStack> stacks) {
        List<ItemStack> all = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack.getItem() instanceof GrapeDrinkItem) {
                for (var vine : ModBlocks.GRAPE_VINES) {
                    ItemStack variety = stack.copy();
                    variety.set(me.moonscenty.farmerselation.registry.ModDataComponents.GRAPE.get(), vine.get().getGrape().asItem());
                    all.add(variety);
                }
            } else {
                all.add(stack);
            }
        }
        return all;
    }

    static final class Churning extends MachineCategory<ChurningRecipe> {
        Churning(IGuiHelper guiHelper) {
            super(guiHelper, CHURNING, ModItems.BUTTER_CHURN.get(), 1);
        }

        @Override
        protected List<List<ItemStack>> inputs(ChurningRecipe recipe) {
            return List.of(items(recipe.ingredient()));
        }

        @Override
        protected List<ItemStack> outputs(ChurningRecipe recipe) {
            return List.of(recipe.result());
        }

        @Override
        protected int ticks(ChurningRecipe recipe) {
            return 0;
        }

        @Override
        protected Component note(ChurningRecipe recipe) {
            return Component.translatable(CHURNS_KEY, recipe.churns());
        }
    }

    static final class CheeseMaking extends MachineCategory<CheeseMakingRecipe> {
        CheeseMaking(IGuiHelper guiHelper) {
            super(guiHelper, CHEESE_MAKING, ModItems.CHEESE_STATION.get(), 2);
        }

        @Override
        protected List<List<ItemStack>> inputs(CheeseMakingRecipe recipe) {
            return List.of(items(recipe.ingredient()), items(recipe.coagulant()));
        }

        @Override
        protected List<ItemStack> outputs(CheeseMakingRecipe recipe) {
            return List.of(recipe.result());
        }

        @Override
        protected int ticks(CheeseMakingRecipe recipe) {
            return recipe.processingTime();
        }
    }

    static final class Culturing extends MachineCategory<CulturingRecipe> {
        Culturing(IGuiHelper guiHelper) {
            super(guiHelper, CULTURING, ModItems.YEAST_CULTIVATOR.get(), 2);
        }

        @Override
        protected List<List<ItemStack>> inputs(CulturingRecipe recipe) {
            return List.of(items(recipe.starter()), items(recipe.ingredient()));
        }

        @Override
        protected List<ItemStack> outputs(CulturingRecipe recipe) {
            return List.of(recipe.result());
        }

        @Override
        protected int ticks(CulturingRecipe recipe) {
            return recipe.processingTime();
        }
    }

    /** 재료는 바닐라 퇴비통에 들어가는 것 모두. */
    static final class Composting extends MachineCategory<CompostingRecipe> {
        Composting(IGuiHelper guiHelper) {
            super(guiHelper, COMPOSTING, ModItems.COMPOST_BIN.get(), 1);
        }

        @Override
        protected List<List<ItemStack>> inputs(CompostingRecipe recipe) {
            return List.of(BuiltInRegistries.ITEM.getDataMap(NeoForgeDataMaps.COMPOSTABLES).keySet().stream()
                    .map(key -> new ItemStack(BuiltInRegistries.ITEM.getOrThrow(key))).toList());
        }

        @Override
        protected List<ItemStack> outputs(CompostingRecipe recipe) {
            return List.of(recipe.result());
        }

        @Override
        protected int ticks(CompostingRecipe recipe) {
            return recipe.processingTime();
        }
    }

    static final class HoneyMaking extends MachineCategory<HoneyMakingRecipe> {
        HoneyMaking(IGuiHelper guiHelper) {
            super(guiHelper, HONEY_MAKING, ModItems.ENDER_HIVE.get(), 1);
        }

        @Override
        protected List<List<ItemStack>> inputs(HoneyMakingRecipe recipe) {
            return List.of(List.of(new ItemStack(Items.GLASS_BOTTLE)));
        }

        @Override
        protected List<ItemStack> outputs(HoneyMakingRecipe recipe) {
            return List.of(recipe.result());
        }

        @Override
        protected int ticks(HoneyMakingRecipe recipe) {
            return recipe.processingTime();
        }
    }

    static final class Chilling extends MachineCategory<ChillingRecipe> {
        Chilling(IGuiHelper guiHelper) {
            super(guiHelper, CHILLING, ModItems.WINE_COOLER.get(), 1);
        }

        @Override
        protected List<List<ItemStack>> inputs(ChillingRecipe recipe) {
            return List.of(varieties(items(recipe.ingredient())));
        }

        @Override
        protected List<ItemStack> outputs(ChillingRecipe recipe) {
            return inputs(recipe).getFirst().stream().map(ChillingRecipe::chilled).toList();
        }

        @Override
        protected int ticks(ChillingRecipe recipe) {
            return recipe.processingTime();
        }

        @Override
        protected Component note(ChillingRecipe recipe) {
            return Component.translatable(ICE_KEY, recipe.ice(), MillingCategory.seconds(recipe.processingTime()));
        }
    }

    static final class Bottling extends MachineCategory<BottlingRecipe> {
        Bottling(IGuiHelper guiHelper) {
            super(guiHelper, BOTTLING, ModItems.BOTTLING_STATION.get(), 3);
        }

        @Override
        protected List<List<ItemStack>> inputs(BottlingRecipe recipe) {
            List<ItemStack> wine = varieties(items(recipe.ingredient())).stream()
                    .map(stack -> stack.copyWithCount(recipe.servings())).toList();
            return List.of(wine, items(recipe.bottle()), items(recipe.cork()));
        }

        @Override
        protected List<ItemStack> outputs(BottlingRecipe recipe) {
            var registries = net.minecraft.client.Minecraft.getInstance().level.registryAccess();
            return inputs(recipe).getFirst().stream()
                    .map(wine -> recipe.assemble(MachineInput.of(ItemStack.EMPTY, wine, ItemStack.EMPTY), registries)).toList();
        }

        @Override
        protected int ticks(BottlingRecipe recipe) {
            return 0;
        }

        @Override
        protected Component note(BottlingRecipe recipe) {
            return Component.empty();
        }
    }

    /** 바로 아래 등급의 와인이 이 등급이 된다. 시간은 오크 숙성통 기준 날 수로 적는다. */
    static final class WineAging extends MachineCategory<WineAgingRecipe> {
        WineAging(IGuiHelper guiHelper) {
            super(guiHelper, WINE_AGING, ModItems.OAK_AGING_BARREL.get(), 1);
        }

        @Override
        protected List<List<ItemStack>> inputs(WineAgingRecipe recipe) {
            return List.of(varieties(List.of(WineAgingRecipe.wine(WineGrade.values()[recipe.grade().ordinal() - 1]))));
        }

        @Override
        protected List<ItemStack> outputs(WineAgingRecipe recipe) {
            return varieties(List.of(recipe.result()));
        }

        @Override
        protected int ticks(WineAgingRecipe recipe) {
            return recipe.processingTime();
        }

        @Override
        protected Component note(WineAgingRecipe recipe) {
            double days = recipe.processingTime() / (double) WineGrade.TICKS_PER_DAY;
            return Component.translatable(DAYS_KEY, days == Math.rint(days) ? Integer.toString((int) days) : String.format("%.1f", days));
        }
    }
}
