package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * 연근 (설계 문서 4.4): 한 칸 깊이의 물속, 흙이나 진흙 바닥에 심는다. 거둔 연근을 그대로 심는다.
 * 물은 고인 물(물 원천)이어야 하고, 위로 물이 더 차면 뽑힌다. 거두거나 부순 자리에는 물이 그대로 남는다.
 */
public class LotusRootCropBlock extends BareSoilCropBlock implements LiquidBlockContainer {
    public LotusRootCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, properties);
    }

    /** 물 원천이 있고 바로 위에는 물이 없는 칸인지 (연근과 야생 연근이 사는 깊이). */
    static boolean isShallowWater(BlockGetter level, BlockPos pos) {
        return level.getFluidState(pos).isSourceOfType(Fluids.WATER) && level.getFluidState(pos.above()).isEmpty();
    }

    @Override
    protected boolean isSoil(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT) && level.getFluidState(pos.above()).isSourceOfType(Fluids.WATER);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return isShallowWater(level, pos) && super.canSurvive(state, level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        if (!updated.isAir()) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return updated;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return Fluids.WATER.getSource(false);
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return false;
    }
}
