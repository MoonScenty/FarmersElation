package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.world.ModStructureMaps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** 탐험 지도가 가리키는 구조물 태그 (on_&lt;이름&gt;_maps). 데이터팩으로 태그에 구조물을 더하면 같은 지도가 그곳도 가리킨다. */
final class ModStructureTagsProvider extends TagsProvider<Structure> {
    ModStructureTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper fileHelper) {
        super(output, Registries.STRUCTURE, lookup, FarmersElation.MOD_ID, fileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (ModStructureMaps map : ModStructureMaps.ALL) {
            tag(map.tag()).add(map.structure());
        }
    }
}
