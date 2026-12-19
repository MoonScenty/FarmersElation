package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import vectorwing.farmersdelight.common.block.WildCropBlock;

/**
 * 야생 연근: 늪의 한 칸 깊이 물속, 흙이나 진흙 바닥에 난다 ({@link LotusRootCropBlock}과 같은 자리).
 * FD 야생 작물은 뼛가루로 빈칸에만 번지므로, 얕은 물로 번지게 바꿨다.
 */
public class WildLotusRootBlock extends WildCropBlock implements LiquidBlockContainer {
    /** 이만큼 모여 있으면 뼛가루로 더 번지지 않는다 (FD 야생 작물과 같다). */
    private static final int CROWD = 10;

    public WildLotusRootBlock(Holder<MobEffect> stewEffect, int stewSeconds, Properties properties) {
        super(stewEffect, stewSeconds, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return LotusRootCropBlock.isShallowWater(level, pos) && super.canSurvive(state, level, pos);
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
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int nearby = 0;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
            if (level.getBlockState(near).is(this) && ++nearby >= CROWD) {
                return;
            }
        }
        for (int attempt = 0; attempt < 5; attempt++) {
            BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
            if (level.getBlockState(target).is(Blocks.WATER) && state.canSurvive(level, target)) {
                level.setBlock(target, state, UPDATE_CLIENTS);
                return;
            }
        }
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
