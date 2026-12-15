package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 대나무 찜기. 2단 통 + 뚜껑. FD 화덕, 모닥불 같은 열원 위에 올려 쓴다.
 * 아직은 놓을 수만 있고, 물과 찌기 기능은 블록 엔티티와 함께 붙인다.
 * 위에서 보면 대칭이라 방향 상태가 없다.
 */
public class SteamerBlock extends Block {
    public static final MapCodec<SteamerBlock> CODEC = simpleCodec(SteamerBlock::new);

    /** 모서리를 깎은 통(y0~9: 두 칸 + 뚜껑 아래판), 볼록한 뚜껑(y9~10), 손잡이(y10~11). */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 3, 15, 9, 13),
            Block.box(3, 0, 1, 13, 9, 15),
            Block.box(2, 9, 4, 14, 10, 12),
            Block.box(4, 9, 2, 12, 10, 14),
            Block.box(7, 10, 7, 9, 11, 9));

    public SteamerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
