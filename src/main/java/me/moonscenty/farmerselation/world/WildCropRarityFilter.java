package me.moonscenty.farmerselation.world;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModPlacementModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/**
 * 바닐라 rarity_filter(청크당 1/chance 확률)에 설정을 더한 것.
 * enableWildCrops가 꺼져 있으면 생성하지 않고, wildCropFrequencyMultiplier만큼 확률을 곱한다.
 * 설정은 생성 시점에 읽으므로 서버를 다시 켜면 바로 적용된다 (이미 생성된 청크는 그대로).
 */
public final class WildCropRarityFilter extends PlacementFilter {
    public static final MapCodec<WildCropRarityFilter> CODEC = ExtraCodecs.POSITIVE_INT
            .fieldOf("chance")
            .xmap(WildCropRarityFilter::new, filter -> filter.chance);

    private final int chance;

    public WildCropRarityFilter(int chance) {
        this.chance = chance;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        boolean enabled = true;
        double multiplier = 1.0;
        if (CommonConfig.SPEC.isLoaded()) {
            enabled = CommonConfig.ENABLE_WILD_CROPS.get();
            multiplier = CommonConfig.WILD_CROP_FREQUENCY_MULTIPLIER.get();
        }
        return enabled && multiplier > 0.0 && random.nextDouble() < multiplier / chance;
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModPlacementModifiers.WILD_CROP_RARITY.get();
    }
}
