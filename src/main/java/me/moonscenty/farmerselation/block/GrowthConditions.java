package me.moonscenty.farmerselation.block;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * 차원 작물의 성장 조건 안내 (Jade 정보 창 등). 블록 상태와 주변 블록만 보므로 클라이언트에서도 같은 답을 낸다.
 * 작물의 실제 성장 판정(canGrowHere)과 같은 조건을 하나씩 나눠, 무엇이 모자라는지 말해 준다.
 * <ul>
 *   <li>땅의 기운: 작물 밑이 차원 땅({@link TilledSoilBlock})이면 남은 기운을 보이고, 다 빠졌으면 원천이 필요하다고 한다.</li>
 *   <li>온실: 고향 차원이 아니고 위 {@link Greenhouse#REACH}칸 안에 그 차원의 온실 유리가 없으면 알린다.</li>
 *   <li>수정연근: 둘레에 충전된 엔드 에너지 결정이 없으면 알린다.</li>
 * </ul>
 */
public final class GrowthConditions {
    private static final String KEY = "jade." + FarmersElation.MOD_ID + ".growth.";
    public static final String CHARGE_KEY = KEY + "charge";
    public static final String NO_CHARGE_KEY = KEY + "no_charge";
    public static final String NETHER_GREENHOUSE_KEY = KEY + "greenhouse.nether";
    public static final String END_GREENHOUSE_KEY = KEY + "greenhouse.end";
    public static final String NO_CRYSTAL_KEY = KEY + "no_crystal";

    private GrowthConditions() {
    }

    /** 안내할 차원 작물인지 (차원 비료를 받는 작물 중 고향 차원이 있는 것). */
    public static boolean applies(BlockState state) {
        return state.getBlock() instanceof DimensionFertilizable crop && crop.climate() != null;
    }

    /** 땅을 보는 칸: 2칸 작물의 윗칸이면 아랫칸. */
    private static BlockPos base(BlockState state, BlockPos pos) {
        return state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }

    /** 다 자란 4단계·2칸 작물은 더 볼 조건이 없다. */
    private static boolean fullyGrown(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        return state.getBlock() instanceof TallCropBlock && TallCropBlock.isMaxAge(state);
    }

    /** 안내 줄: 남은 땅의 기운과 모자란 조건들. 차원 작물이 아니면 빈 목록. */
    public static List<Component> describe(BlockGetter level, BlockPos pos, BlockState state) {
        List<Component> lines = new ArrayList<>();
        if (!(state.getBlock() instanceof DimensionFertilizable crop) || crop.climate() == null) {
            return lines;
        }
        BlockPos base = base(state, pos);
        BlockState soil = level.getBlockState(base.below());
        if (soil.getBlock() instanceof TilledSoilBlock tilled) {
            int charge = tilled.chargeOf(soil);
            lines.add(Component.translatable(CHARGE_KEY, charge, TilledSoilBlock.MAX_CHARGE));
            if (charge == 0 && !fullyGrown(state)) {
                lines.add(Component.translatable(NO_CHARGE_KEY, soil.getBlock().getName()).withStyle(ChatFormatting.RED));
            }
        }
        if (fullyGrown(state)) {
            return lines;
        }
        @Nullable Component greenhouse = greenhouseProblem(crop.climate(), level, base);
        if (greenhouse != null) {
            lines.add(greenhouse);
        }
        if (state.getBlock() instanceof CrystalLotusRootCropBlock
                && !CrystalLotusRootCropBlock.isNearChargedCrystal(level, base.below())) {
            lines.add(Component.translatable(NO_CRYSTAL_KEY).withStyle(ChatFormatting.RED));
        }
        return lines;
    }

    @Nullable
    static Component greenhouseProblem(Greenhouse.Climate climate, BlockGetter level, BlockPos pos) {
        if (Greenhouse.allowsGrowth(climate, level, pos)) {
            return null;
        }
        return Component.translatable(climate == Greenhouse.Climate.NETHER ? NETHER_GREENHOUSE_KEY : END_GREENHOUSE_KEY,
                Greenhouse.REACH).withStyle(ChatFormatting.RED);
    }
}
