package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/** 퇴비통 확률. Farmer's Delight와 같게 씨앗 30%, 수확물·야생 작물 65%. */
final class ModDataMapProvider extends DataMapProvider {
    private static final float SEED_CHANCE = 0.3F;
    private static final float CROP_CHANCE = 0.65F;

    ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void gather() {
        Builder<Compostable, Item> compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
        for (CropSet set : CropSet.OVERWORLD) {
            add(compostables, set.product().get(), CROP_CHANCE);
            if (!set.seedIsProduct()) {
                add(compostables, set.seed().get(), SEED_CHANCE);
            }
            add(compostables, set.wild().get(), CROP_CHANCE);
        }
    }

    private static void add(Builder<Compostable, Item> builder, ItemLike item, float chance) {
        builder.add(item.asItem().builtInRegistryHolder(), new Compostable(chance), false);
    }
}
