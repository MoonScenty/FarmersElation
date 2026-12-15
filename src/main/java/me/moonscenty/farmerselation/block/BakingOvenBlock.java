package me.moonscenty.farmerselation.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 화덕. 아래 아궁이에 장작을 때서 위 굽는 칸에서 빵을 굽는다.
 * 아직은 놓을 수만 있고, 연료와 굽기 기능은 블록 엔티티와 함께 붙인다.
 * <ul>
 *   <li>FACING: 입구가 보는 방향. 놓을 때 플레이어 쪽을 본다. 모델은 북쪽이 기준이다.</li>
 *   <li>LIT: 아궁이에 불이 붙었는지. 켜지면 빛(13)을 내고, 굴뚝에서 연기가 나고, 불 소리가 난다.</li>
 * </ul>
 */
public class BakingOvenBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<BakingOvenBlock> CODEC = simpleCodec(BakingOvenBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** 불이 켜졌을 때 밝기. 바닐라 화로와 같다. */
    public static final int LIT_LIGHT = 13;

    /** 받침단, 돔 3단, 굴뚝. 입구와 아궁이 구멍은 작아서 막힌 것으로 둔다. */
    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {0, 0, 0, 16, 4, 16},    // 받침단
            new double[] {1, 4, 1, 15, 11, 15},   // 돔 1단
            new double[] {2, 11, 2, 14, 13, 14},  // 돔 2단
            new double[] {4, 13, 4, 12, 14, 12},  // 돔 3단
            new double[] {6, 13, 9, 10, 16, 13}); // 굴뚝

    public BakingOvenBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    /** 켜져 있으면 굴뚝에서 연기, 아궁이에서 불꽃이 나고 가끔 장작 타는 소리가 난다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        // 굴뚝은 북쪽 기준 (8, 16, 11): 입구 반대쪽으로 3px 들어간 곳
        double chimneyX = pos.getX() + 0.5 - facing.getStepX() * (3.0 / 16.0);
        double chimneyZ = pos.getZ() + 0.5 - facing.getStepZ() * (3.0 / 16.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, chimneyX + (random.nextDouble() - 0.5) * 0.15, pos.getY() + 1.02,
                    chimneyZ + (random.nextDouble() - 0.5) * 0.15, 0.0, 0.04, 0.0);
        }
        // 아궁이 입구: 앞면 가운데, 높이 2px
        double mouthX = pos.getX() + 0.5 + facing.getStepX() * 0.52;
        double mouthZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.52;
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, mouthX + (random.nextDouble() - 0.5) * 0.15 * Math.abs(facing.getStepZ()),
                    pos.getY() + 0.12, mouthZ + (random.nextDouble() - 0.5) * 0.15 * Math.abs(facing.getStepX()), 0.0, 0.0, 0.0);
        }
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.BLOCKS, 0.6F + random.nextFloat() * 0.4F, 0.7F + random.nextFloat() * 0.6F, false);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
