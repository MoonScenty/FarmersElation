package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.registry.ModVillagers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** 일터 태그: 무직 주민이 찾아가 직업을 얻는 일터 (와인 양조사의 숙성통, 요리사의 화덕). */
final class ModPoiTypeTagsProvider extends TagsProvider<PoiType> {
    ModPoiTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper fileHelper) {
        super(output, Registries.POINT_OF_INTEREST_TYPE, lookup, FarmersElation.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PoiTypeTags.ACQUIRABLE_JOB_SITE).add(ModVillagers.VINTNER_POI.getKey(), ModVillagers.CHEF_POI.getKey());
    }
}
