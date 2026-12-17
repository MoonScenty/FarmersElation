package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.block.PieBlock;

/**
 * 은하 케이크 (설계 문서 7.5): FD 파이처럼 네 조각으로 나눠 먹거나 칼로 썬다. 모양만 바닐라 케이크처럼 높다 (8픽셀).
 */
public class GalaxyCakeBlock extends PieBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 8, 15);

    public GalaxyCakeBlock(Properties properties, Supplier<Item> slice) {
        super(properties, slice);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
