package me.moonscenty.farmerselation.datagen;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModItems;
import me.moonscenty.farmerselation.world.ModStructures;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * 이 모드의 발전과제 탭 (설계 문서 12.3). 뿌리는 들어오자마자 받고, 구조물 여덟 곳은 처음 들어서면 받는다.
 * 여덟 곳을 모두 찾으면 도전 과제(경험치 100). 구조물 안에 섰는지는 바닐라 위치 조건(structure)으로 잰다.
 */
final class ModAdvancementProvider extends AdvancementProvider {
    static final ResourceLocation ROOT = FarmersElation.id("root");
    static final ResourceLocation ALL_STRUCTURES = FarmersElation.id("explore/all_structures");

    /** 구조물 발전과제: 이름(발전과제 explore/이름, 번역 키), 구조물, 아이콘, 부모 이름 (null이면 뿌리). 순서가 탭의 배치 순서. */
    record Discovery(String name, ResourceKey<Structure> structure, Supplier<? extends ItemLike> icon, String parent) {
        ResourceLocation id() {
            return FarmersElation.id("explore/" + name);
        }
    }

    static final List<Discovery> DISCOVERIES = List.of(
            new Discovery("vineyard", ModStructures.VINEYARD, ModItems.RED_GRAPE, null),
            new Discovery("winery", ModStructures.WINERY, ModItems.BOTTLED_WINE, "vineyard"),
            new Discovery("orchard", ModStructures.ORCHARD, ModItems.PEACH, null),
            new Discovery("windmill", ModStructures.WINDMILL, ModItems.MILLSTONE, null),
            new Discovery("bakery", ModStructures.BAKERY, ModItems.CHERRY_PIE, "windmill"),
            new Discovery("abandoned_nether_farm", ModStructures.ABANDONED_NETHER_FARM, ModItems.ASH_POTATO, null),
            new Discovery("soul_brewery", ModStructures.SOUL_BREWERY, ModItems.SOUL_GRAPE, "abandoned_nether_farm"),
            new Discovery("ancient_greenhouse", ModStructures.ANCIENT_GREENHOUSE, ModItems.STARLIGHT_APPLE, null));

    ModAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper fileHelper) {
        super(output, registries, fileHelper, List.of(ModAdvancementProvider::generate));
    }

    static String titleKey(String name) {
        return "advancements." + FarmersElation.MOD_ID + "." + name + ".title";
    }

    static String descriptionKey(String name) {
        return "advancements." + FarmersElation.MOD_ID + "." + name + ".description";
    }

    private static void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper fileHelper) {
        HolderGetter<Structure> structures = registries.lookupOrThrow(Registries.STRUCTURE);
        AdvancementHolder root = net.minecraft.advancements.Advancement.Builder.advancement()
                .display(ModItems.RED_GRAPE.get(), Component.translatable(titleKey("root")), Component.translatable(descriptionKey("root")),
                        ResourceLocation.withDefaultNamespace("textures/block/rooted_dirt.png"), AdvancementType.TASK, false, false, false)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(saver, ROOT, fileHelper);
        Map<String, AdvancementHolder> saved = new LinkedHashMap<>();
        Map<String, Criterion<PlayerTrigger.TriggerInstance>> criteria = new LinkedHashMap<>();
        for (Discovery discovery : DISCOVERIES) {
            Criterion<PlayerTrigger.TriggerInstance> entered = PlayerTrigger.TriggerInstance.located(
                    LocationPredicate.Builder.inStructure(structures.getOrThrow(discovery.structure())));
            criteria.put(discovery.name(), entered);
            AdvancementHolder parent = discovery.parent() == null ? root : saved.get(discovery.parent());
            saved.put(discovery.name(), net.minecraft.advancements.Advancement.Builder.advancement()
                    .parent(parent)
                    .display(discovery.icon().get(), Component.translatable(titleKey(discovery.name())),
                            Component.translatable(descriptionKey(discovery.name())), null, AdvancementType.TASK, true, true, false)
                    .addCriterion("entered", entered)
                    .save(saver, discovery.id(), fileHelper));
        }
        var all = net.minecraft.advancements.Advancement.Builder.advancement()
                .parent(saved.get("ancient_greenhouse"))
                .display(Items.FILLED_MAP, Component.translatable(titleKey("all_structures")),
                        Component.translatable(descriptionKey("all_structures")), null, AdvancementType.CHALLENGE, true, true, false)
                .rewards(AdvancementRewards.Builder.experience(100))
                .requirements(AdvancementRequirements.Strategy.AND);
        criteria.forEach(all::addCriterion);
        all.save(saver, ALL_STRUCTURES, fileHelper);
    }
}
