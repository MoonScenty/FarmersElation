package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 중력호박 (설계 문서 7.3, 중력 계열): 공허 경작지의 줄기에 맺히는 엔드 호박. 모래처럼 아래가 비면 떨어진다.
 * 그 밖에는 바닐라 호박과 같다 (도끼로 캐고, 칼로 썰면 조각 넷, 호박 하나에 씨앗 넷).
 */
public class GravityPumpkinBlock extends FallingBlock {
    public static final MapCodec<GravityPumpkinBlock> CODEC = simpleCodec(GravityPumpkinBlock::new);
    /** 떨어질 때 날리는 가루 색 (호박 껍질의 짙은 보라). */
    private static final int DUST_COLOR = 0x5A2E78;

    public GravityPumpkinBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return DUST_COLOR;
    }
}
