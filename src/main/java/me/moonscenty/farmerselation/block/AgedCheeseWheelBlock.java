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
 * 숙성 치즈 덩이: FD 파이처럼 땅에 놓고 칼로 우클릭하면 치즈 조각이 하나씩 나오고(네 조각), 빈손이면 한 입 떼어 먹는다.
 * 자를 때마다 4분의 1씩 줄어든다 (BITES 0~3). 모양만 파이보다 높은 덩이 (높이 6).
 */
public class AgedCheeseWheelBlock extends PieBlock {
    public AgedCheeseWheelBlock(Properties properties, Supplier<Item> slice) {
        super(properties, slice);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CheeseWheelBlock.SHAPE;
    }
}
