package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

/** 계피나무 원목 (설계 문서 4.4): 도끼로 껍질을 벗기면 벗긴 면에서 계피가 {@link #MIN_BARK}~{@link #MAX_BARK}개 나온다. */
public class CinnamonLogBlock extends StrippableLogBlock {
    public static final int MIN_BARK = 1;
    public static final int MAX_BARK = 2;

    public CinnamonLogBlock(Properties properties, Supplier<? extends Block> stripped) {
        super(properties, stripped);
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        BlockState result = super.getToolModifiedState(state, context, ability, simulate);
        Level level = context.getLevel();
        // simulate는 벗길 수 있는지만 묻는 것이라 계피를 내지 않는다.
        if (result != null && !simulate && !level.isClientSide) {
            popResourceFromFace(level, context.getClickedPos(), context.getClickedFace(),
                    new ItemStack(ModItems.CINNAMON.get(), level.random.nextIntBetweenInclusive(MIN_BARK, MAX_BARK)));
        }
        return result;
    }
}
