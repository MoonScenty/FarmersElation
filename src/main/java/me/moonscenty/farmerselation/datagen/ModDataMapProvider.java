package me.moonscenty.farmerselation.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.farmerselation.registry.ModItems;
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
        for (CropSet set : CropSet.ALL) {
            add(compostables, set.product().get(), CROP_CHANCE);
            if (!set.seedIsProduct()) {
                add(compostables, set.seed().get(), SEED_CHANCE);
            }
            add(compostables, set.wild().get(), CROP_CHANCE);
        }
        // 줄기 작물: 바닐라 호박·수박과 같은 값 (씨앗 0.3, 조각 0.5, 열매 블록 0.65).
        for (var seed : java.util.List.of(ModItems.INFERNAL_PUMPKIN_SEEDS, ModItems.LAVA_MELON_SEEDS,
                ModItems.GRAVITY_PUMPKIN_SEEDS, ModItems.STARLIGHT_MELON_SEEDS, ModItems.MUSKMELON_SEEDS)) {
            add(compostables, seed.get(), SEED_CHANCE);
        }
        add(compostables, ModItems.MUSKMELON_SLICE.get(), 0.5F);
        add(compostables, ModItems.MUSKMELON.get(), CROP_CHANCE);
        add(compostables, ModItems.INFERNAL_PUMPKIN_SLICE.get(), 0.5F);
        add(compostables, ModItems.LAVA_MELON_SLICE.get(), 0.5F);
        add(compostables, ModItems.INFERNAL_PUMPKIN.get(), CROP_CHANCE);
        add(compostables, ModItems.LAVA_MELON.get(), CROP_CHANCE);
        add(compostables, ModItems.GRAVITY_PUMPKIN_SLICE.get(), 0.5F);
        add(compostables, ModItems.STARLIGHT_MELON_SLICE.get(), 0.5F);
        add(compostables, ModItems.GRAVITY_PUMPKIN.get(), CROP_CHANCE);
        add(compostables, ModItems.STARLIGHT_MELON.get(), CROP_CHANCE);
        // 바닐라 잎·묘목·사과와 같은 값.
        for (FruitTreeSet tree : FruitTreeSet.ALL) {
            add(compostables, tree.leaves().get(), SEED_CHANCE);
            add(compostables, tree.sapling().get(), SEED_CHANCE);
        }
        add(compostables, ModItems.ORANGE.get(), CROP_CHANCE);
        add(compostables, ModItems.VOID_APPLE.get(), CROP_CHANCE);
        add(compostables, ModItems.STARLIGHT_APPLE.get(), CROP_CHANCE);
        add(compostables, ModItems.CRYSTAL_LEAVES.get(), SEED_CHANCE);
        add(compostables, ModItems.CINNAMON_LEAVES.get(), SEED_CHANCE);
        add(compostables, ModItems.CINNAMON_SAPLING.get(), SEED_CHANCE);
        add(compostables, ModItems.CINNAMON.get(), CROP_CHANCE);
        add(compostables, ModItems.VANILLA_POD.get(), CROP_CHANCE);
        add(compostables, ModItems.VANILLA_BEAN.get(), CROP_CHANCE);
        add(compostables, ModItems.OLIVE.get(), CROP_CHANCE);
        for (var fruit : java.util.List.of(ModItems.LEMON, ModItems.PEACH, ModItems.PEAR, ModItems.CHERRY,
                ModItems.LIME, ModItems.PLUM, ModItems.PERSIMMON, ModItems.POMEGRANATE,
                ModItems.MANGO, ModItems.ALMOND, ModItems.WALNUT, ModItems.CHESTNUT, ModItems.BANANA, ModItems.COCONUT, ModItems.GREEN_PLUM)) {
            add(compostables, fruit.get(), CROP_CHANCE);
        }
    }

    private static void add(Builder<Compostable, Item> builder, ItemLike item, float chance) {
        builder.add(item.asItem().builtInRegistryHolder(), new Compostable(chance), false);
    }
}
