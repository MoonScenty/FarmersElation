package me.moonscenty.farmerselation.block;

import java.util.function.Supplier;
import me.moonscenty.farmerselation.item.SickleItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 크랜베리 (설계 문서 4.1): 젖은 땅에 바로 심는다. 진흙과 진흙투성이 맹그로브 뿌리는 그대로 되고, 다른 흙은 옆에 물이 닿아 있어야 한다.
 * 다 자라면 우클릭으로 열매만 {@link #MIN_PICK}~{@link #MAX_PICK}개 따고, 덤불은 {@link #PICKED_AGE}단계로 돌아가 다시 익는다.
 * 낫은 우클릭 따기보다 먼저 듣는다. 물이 마르면 더 자라지 않는다.
 */
public class CranberryCropBlock extends BareSoilCropBlock {
    /** 열매를 딴 뒤의 단계. */
    public static final int PICKED_AGE = 1;
    public static final int MIN_PICK = 1;
    public static final int MAX_PICK = 2;

    public CranberryCropBlock(Supplier<? extends ItemLike> seed, Properties properties) {
        super(seed, properties);
    }

    @Override
    protected boolean isSoil(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.is(Blocks.MUD) || state.is(Blocks.MUDDY_MANGROVE_ROOTS)) {
            return true;
        }
        if (state.is(BlockTags.DIRT)) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (level.getFluidState(pos.relative(side)).is(FluidTags.WATER)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        return stack.getItem() instanceof SickleItem ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
                : super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!isMaxAge(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            popResource(level, pos, new ItemStack(getBaseSeedId(), level.random.nextIntBetweenInclusive(MIN_PICK, MAX_PICK)));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
                    0.8F + level.random.nextFloat() * 0.4F);
            BlockState picked = getStateForAge(PICKED_AGE);
            level.setBlock(pos, picked, UPDATE_CLIENTS);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
