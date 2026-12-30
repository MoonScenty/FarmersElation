package me.moonscenty.farmerselation.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/** runData 진입점. 결과물은 src/generated/resources에 쓰인다. */
@EventBusSubscriber(modid = FarmersElation.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class DataGenerators {
    private DataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper fileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        // 클라이언트 리소스
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output, fileHelper));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, fileHelper));
        generator.addProvider(event.includeClient(), new ModLanguageProvider.English(output));
        generator.addProvider(event.includeClient(), new ModLanguageProvider.Korean(output));
        generator.addProvider(event.includeClient(), new GuideLootProvider(output, lookup));

        // 서버 데이터
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModHarvestLootProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModMobDropLootProvider::new, LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(ModChestLootProvider::new, LootContextParamSets.CHEST)),
                lookup));
        ModBlockTagsProvider blockTags = generator.addProvider(event.includeServer(),
                new ModBlockTagsProvider(output, lookup, fileHelper));
        generator.addProvider(event.includeServer(),
                new ModItemTagsProvider(output, lookup, blockTags.contentsGetter(), fileHelper));
        generator.addProvider(event.includeServer(), new ModDataMapProvider(output, lookup));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookup));
        generator.addProvider(event.includeServer(), new ModLootModifierProvider(output, lookup));
        generator.addProvider(event.includeServer(), new ModPoiTypeTagsProvider(output, lookup, fileHelper));

        // 월드 생성: 기능·배치·바이옴 수정자를 등록하고, 그 결과가 담긴 lookup으로 바이옴 태그를 만든다.
        ModWorldgenProvider worldgen = generator.addProvider(event.includeServer(), new ModWorldgenProvider(output, lookup));
        generator.addProvider(event.includeServer(),
                new ModBiomeTagsProvider(output, worldgen.getRegistryProvider(), fileHelper));
        generator.addProvider(event.includeServer(),
                new ModStructureTagsProvider(output, worldgen.getRegistryProvider(), fileHelper));
        // 발전과제: 구조물 위치 조건이 이 모드 구조물을 가리키므로 월드 생성 결과가 담긴 lookup을 쓴다.
        generator.addProvider(event.includeServer(),
                new ModAdvancementProvider(output, worldgen.getRegistryProvider(), fileHelper));
    }
}
