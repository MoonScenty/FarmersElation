package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 엔드 과일나무(공허사과·별빛사과, 설계 문서 7.3·8.1 "수정형 나무")의 열매 잎. 오버월드 열매 잎과 같이 자라고 따지만,
 * 엔드 작물처럼 엔드에서만(다른 차원은 위에 엔드 온실 유리가 있을 때만) 자라고, 뼛가루 대신 공허·별빛 비료가 듣는다.
 * 엔드 나무라 불에 타지 않는다.
 */
public class EndFruitLeavesBlock extends FruitLeavesBlock implements DimensionFertilizable {
    public static final MapCodec<EndFruitLeavesBlock> CODEC = simpleCodec(EndFruitLeavesBlock::new);

    public EndFruitLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canGrowHere(LevelReader level, BlockPos pos) {
        return Greenhouse.allowsGrowth(Greenhouse.Climate.END, level, pos);
    }

    @Override
    protected boolean acceptsBonemeal() {
        return false;
    }

    @Override
    public Greenhouse.Climate climate() {
        return Greenhouse.Climate.END;
    }

    @Override
    public boolean canFertilize(LevelReader level, BlockPos pos, BlockState state) {
        return canGrowNow(level, pos, state);
    }

    @Override
    public void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, Math.min(MAX_AGE, state.getValue(AGE) + 1)), Block.UPDATE_CLIENTS);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }
}
