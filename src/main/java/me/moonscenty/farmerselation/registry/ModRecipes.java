package me.moonscenty.farmerselation.registry;

import java.util.Comparator;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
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
import me.moonscenty.farmerselation.recipe.MachineRecipe;
import me.moonscenty.farmerselation.recipe.MillingRecipe;
import me.moonscenty.farmerselation.recipe.PressingRecipe;
import me.moonscenty.farmerselation.recipe.SteamingRecipe;
import me.moonscenty.farmerselation.recipe.DryingRecipe;
import me.moonscenty.farmerselation.recipe.JarFermentingRecipe;
import me.moonscenty.farmerselation.recipe.GrillingRecipe;
import me.moonscenty.farmerselation.recipe.RotisserieRecipe;
import me.moonscenty.farmerselation.recipe.SmokehouseRecipe;
import me.moonscenty.farmerselation.recipe.AgingRecipe;
import me.moonscenty.farmerselation.recipe.PreservingRecipe;
import me.moonscenty.farmerselation.recipe.PastaMakingRecipe;
import me.moonscenty.farmerselation.recipe.WineAgingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, FarmersElation.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FarmersElation.MOD_ID);

    /** 맷돌 제분. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<MillingRecipe>> MILLING =
            RECIPE_TYPES.register("milling", () -> RecipeType.simple(FarmersElation.id("milling")));
    public static final DeferredHolder<RecipeSerializer<?>, MillingRecipe.Serializer> MILLING_SERIALIZER =
            RECIPE_SERIALIZERS.register("milling", MillingRecipe.Serializer::new);

    /** 반죽대 반죽. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<KneadingRecipe>> KNEADING =
            RECIPE_TYPES.register("kneading", () -> RecipeType.simple(FarmersElation.id("kneading")));
    public static final DeferredHolder<RecipeSerializer<?>, KneadingRecipe.Serializer> KNEADING_SERIALIZER =
            RECIPE_SERIALIZERS.register("kneading", KneadingRecipe.Serializer::new);

    /** 화덕 굽기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<BakingRecipe>> BAKING =
            RECIPE_TYPES.register("baking", () -> RecipeType.simple(FarmersElation.id("baking")));
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCookingSerializer<BakingRecipe>> BAKING_SERIALIZER =
            RECIPE_SERIALIZERS.register("baking",
                    () -> new SimpleCookingSerializer<>(BakingRecipe::new, BakingRecipe.DEFAULT_COOKING_TIME));

    /** 찜기 찌기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<SteamingRecipe>> STEAMING =
            RECIPE_TYPES.register("steaming", () -> RecipeType.simple(FarmersElation.id("steaming")));
    public static final DeferredHolder<RecipeSerializer<?>, SteamingRecipe.Serializer> STEAMING_SERIALIZER =
            RECIPE_SERIALIZERS.register("steaming", SteamingRecipe.Serializer::new);

    /** 건조대 말리기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<DryingRecipe>> DRYING =
            RECIPE_TYPES.register("drying", () -> RecipeType.simple(FarmersElation.id("drying")));
    public static final DeferredHolder<RecipeSerializer<?>, DryingRecipe.Serializer> DRYING_SERIALIZER =
            RECIPE_SERIALIZERS.register("drying", DryingRecipe.Serializer::new);

    /** 발효 항아리 익히기 (김치·깍두기). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<JarFermentingRecipe>> JAR_FERMENTING =
            RECIPE_TYPES.register("jar_fermenting", () -> RecipeType.simple(FarmersElation.id("jar_fermenting")));
    public static final DeferredHolder<RecipeSerializer<?>, JarFermentingRecipe.Serializer> JAR_FERMENTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("jar_fermenting", JarFermentingRecipe.Serializer::new);

    /** 석쇠 굽기 (불고기·제육). 이 레시피가 없는 재료는 모닥불 레시피로 굽는다. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<GrillingRecipe>> GRILLING =
            RECIPE_TYPES.register("grilling", () -> RecipeType.simple(FarmersElation.id("grilling")));
    public static final DeferredHolder<RecipeSerializer<?>, GrillingRecipe.Serializer> GRILLING_SERIALIZER =
            RECIPE_SERIALIZERS.register("grilling", GrillingRecipe.Serializer::new);

    /** 훈연실 훈연 (훈제 연어·닭·소고기, FD 햄). 모닥불 위에서만 익는다. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<SmokehouseRecipe>> SMOKEHOUSE =
            RECIPE_TYPES.register("smoking", () -> RecipeType.simple(FarmersElation.id("smoking")));
    public static final DeferredHolder<RecipeSerializer<?>, SmokehouseRecipe.Serializer> SMOKEHOUSE_SERIALIZER =
            RECIPE_SERIALIZERS.register("smoking", SmokehouseRecipe.Serializer::new);

    /** 회전식 구이대 꼬챙이 구이 (통닭구이, 케밥 고기, 포르케타). 열원 위에서만 익는다. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<RotisserieRecipe>> ROTISSERIE =
            RECIPE_TYPES.register("spit_roasting", () -> RecipeType.simple(FarmersElation.id("spit_roasting")));
    public static final DeferredHolder<RecipeSerializer<?>, RotisserieRecipe.Serializer> ROTISSERIE_SERIALIZER =
            RECIPE_SERIALIZERS.register("spit_roasting", RotisserieRecipe.Serializer::new);

    /** 숙성 선반 숙성 (생치즈 덩이 → 숙성 치즈 덩이). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<AgingRecipe>> AGING =
            RECIPE_TYPES.register("aging", () -> RecipeType.simple(FarmersElation.id("aging")));
    public static final DeferredHolder<RecipeSerializer<?>, AgingRecipe.Serializer> AGING_SERIALIZER =
            RECIPE_SERIALIZERS.register("aging", AgingRecipe.Serializer::new);

    /** 제면기 제면 (반죽 → 칼날에 따라 파스타·국수 면). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<PastaMakingRecipe>> PASTA_MAKING =
            RECIPE_TYPES.register("pasta_making", () -> RecipeType.simple(FarmersElation.id("pasta_making")));
    public static final DeferredHolder<RecipeSerializer<?>, PastaMakingRecipe.Serializer> PASTA_MAKING_SERIALIZER =
            RECIPE_SERIALIZERS.register("pasta_making", PastaMakingRecipe.Serializer::new);

    /** 보존용 항아리 잼 담그기 (과일 4개 + 설탕 → 잼). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<PreservingRecipe>> PRESERVING =
            RECIPE_TYPES.register("preserving", () -> RecipeType.simple(FarmersElation.id("preserving")));
    public static final DeferredHolder<RecipeSerializer<?>, PreservingRecipe.Serializer> PRESERVING_SERIALIZER =
            RECIPE_SERIALIZERS.register("preserving", PreservingRecipe.Serializer::new);

    /** 절구 빻기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<GrindingRecipe>> GRINDING =
            RECIPE_TYPES.register("grinding", () -> RecipeType.simple(FarmersElation.id("grinding")));
    public static final DeferredHolder<RecipeSerializer<?>, GrindingRecipe.Serializer> GRINDING_SERIALIZER =
            RECIPE_SERIALIZERS.register("grinding", GrindingRecipe.Serializer::new);

    /** 압착기 압착. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<PressingRecipe>> PRESSING =
            RECIPE_TYPES.register("pressing", () -> RecipeType.simple(FarmersElation.id("pressing")));
    public static final DeferredHolder<RecipeSerializer<?>, PressingRecipe.Serializer> PRESSING_SERIALIZER =
            RECIPE_SERIALIZERS.register("pressing", PressingRecipe.Serializer::new);

    /** 튀김솥 튀기기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<FryingRecipe>> FRYING =
            RECIPE_TYPES.register("frying", () -> RecipeType.simple(FarmersElation.id("frying")));
    public static final DeferredHolder<RecipeSerializer<?>, FryingRecipe.Serializer> FRYING_SERIALIZER =
            RECIPE_SERIALIZERS.register("frying", FryingRecipe.Serializer::new);

    /** 발효통 발효. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<FermentingRecipe>> FERMENTING =
            RECIPE_TYPES.register("fermenting", () -> RecipeType.simple(FarmersElation.id("fermenting")));
    public static final DeferredHolder<RecipeSerializer<?>, FermentingRecipe.Serializer> FERMENTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("fermenting", FermentingRecipe.Serializer::new);

    private ModRecipes() {
    }

    /** 버터 제조기 젓기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<ChurningRecipe>> CHURNING =
            RECIPE_TYPES.register("churning", () -> RecipeType.simple(FarmersElation.id("churning")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<ChurningRecipe>> CHURNING_SERIALIZER =
            RECIPE_SERIALIZERS.register("churning", () -> new MachineRecipe.Serializer<>(ChurningRecipe.CODEC, ChurningRecipe.STREAM_CODEC));

    /** 치즈 제조대 엉기기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<CheeseMakingRecipe>> CHEESE_MAKING =
            RECIPE_TYPES.register("cheese_making", () -> RecipeType.simple(FarmersElation.id("cheese_making")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<CheeseMakingRecipe>> CHEESE_MAKING_SERIALIZER =
            RECIPE_SERIALIZERS.register("cheese_making", () -> new MachineRecipe.Serializer<>(CheeseMakingRecipe.CODEC, CheeseMakingRecipe.STREAM_CODEC));

    /** 효모 배양통 배양. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<CulturingRecipe>> CULTURING =
            RECIPE_TYPES.register("culturing", () -> RecipeType.simple(FarmersElation.id("culturing")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<CulturingRecipe>> CULTURING_SERIALIZER =
            RECIPE_SERIALIZERS.register("culturing", () -> new MachineRecipe.Serializer<>(CulturingRecipe.CODEC, CulturingRecipe.STREAM_CODEC));

    /** 퇴비 상자 삭히기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<CompostingRecipe>> COMPOSTING =
            RECIPE_TYPES.register("composting", () -> RecipeType.simple(FarmersElation.id("composting")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<CompostingRecipe>> COMPOSTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("composting", () -> new MachineRecipe.Serializer<>(CompostingRecipe.CODEC, CompostingRecipe.STREAM_CODEC));

    /** 엔더 벌통 꿀 채우기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<HoneyMakingRecipe>> HONEY_MAKING =
            RECIPE_TYPES.register("honey_making", () -> RecipeType.simple(FarmersElation.id("honey_making")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<HoneyMakingRecipe>> HONEY_MAKING_SERIALIZER =
            RECIPE_SERIALIZERS.register("honey_making", () -> new MachineRecipe.Serializer<>(HoneyMakingRecipe.CODEC, HoneyMakingRecipe.STREAM_CODEC));

    /** 숙성통 와인 숙성 (등급마다 하나). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<WineAgingRecipe>> WINE_AGING =
            RECIPE_TYPES.register("wine_aging", () -> RecipeType.simple(FarmersElation.id("wine_aging")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<WineAgingRecipe>> WINE_AGING_SERIALIZER =
            RECIPE_SERIALIZERS.register("wine_aging", () -> new MachineRecipe.Serializer<>(WineAgingRecipe.CODEC, WineAgingRecipe.STREAM_CODEC));

    /** 병입기 병입. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<BottlingRecipe>> BOTTLING =
            RECIPE_TYPES.register("bottling", () -> RecipeType.simple(FarmersElation.id("bottling")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<BottlingRecipe>> BOTTLING_SERIALIZER =
            RECIPE_SERIALIZERS.register("bottling", () -> new MachineRecipe.Serializer<>(BottlingRecipe.CODEC, BottlingRecipe.STREAM_CODEC));

    /** 와인 냉각통 식히기. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<ChillingRecipe>> CHILLING =
            RECIPE_TYPES.register("chilling", () -> RecipeType.simple(FarmersElation.id("chilling")));
    public static final DeferredHolder<RecipeSerializer<?>, MachineRecipe.Serializer<ChillingRecipe>> CHILLING_SERIALIZER =
            RECIPE_SERIALIZERS.register("chilling", () -> new MachineRecipe.Serializer<>(ChillingRecipe.CODEC, ChillingRecipe.STREAM_CODEC));

    /** 재료를 고르지 않는 장비(퇴비 상자, 엔더 벌통, 숙성통)의 레시피: 조건에 맞는 것 중 이름 순으로 첫 번째. 없으면 null. */
    @Nullable
    public static <I extends RecipeInput, T extends Recipe<I>> T first(@Nullable Level level, RecipeType<T> type, Predicate<T> filter) {
        return level == null ? null : level.getRecipeManager().getAllRecipesFor(type).stream()
                .filter(holder -> filter.test(holder.value()))
                .min(Comparator.comparing(RecipeHolder::id)).map(RecipeHolder::value).orElse(null);
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
