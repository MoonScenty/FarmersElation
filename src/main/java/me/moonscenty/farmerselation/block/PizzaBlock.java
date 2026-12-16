package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.block.PieBlock;
import net.minecraft.world.level.block.Block;

/**
 * 땅에 놓는 구운 피자 한 판. FD 파이처럼 칼로 우클릭하면 피자 조각이 하나씩 나오고(4쪽), 빈손이면 한 입 먹는다.
 * 지름 14, 높이 2의 납작한 판이다.
 */
public class PizzaBlock extends PieBlock {
    public static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);

    public PizzaBlock(Properties properties, Supplier<Item> slice) {
        super(properties, slice);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
