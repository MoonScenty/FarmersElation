package me.moonscenty.farmerselation.block;

import java.util.Locale;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.PastaMakerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 제면기: 나무 받침판 위의 손잡이 달린 쇠 롤러. 앞(FACING)으로 면이 나와 받이에 쌓인다.
 * <ul>
 *   <li>반죽을 들고 우클릭: 넣는다 (16개까지).</li>
 *   <li>빈손 우클릭: 나온 면이 있으면 꺼내고, 없으면 손잡이를 한 번 돌린다. 돌릴 것이 없으면 넣은 반죽을 꺼낸다.</li>
 *   <li>웅크리고 빈손 우클릭: 칼날을 바꾼다 (넓은 칼날 ↔ 가는 칼날).</li>
 * </ul>
 */
public class PastaMakerBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<PastaMakerBlock> CODEC = simpleCodec(PastaMakerBlock::new);
    public static final EnumProperty<Cutter> CUTTER = EnumProperty.create("cutter", Cutter.class);

    /** 받침판과 롤러 몸통 (손잡이는 뺀다). 앞뒤·좌우가 비슷해 방향과 상관없다. */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 1.5, 15),
            Block.box(2, 1.5, 2, 14, 12.5, 14));

    /** 끼운 칼날: 넓은 칼날(파스타)과 가는 칼날(국수). */
    public enum Cutter implements StringRepresentable {
        WIDE, THIN;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Cutter next() {
            return this == WIDE ? THIN : WIDE;
        }
    }

    public PastaMakerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CUTTER, Cutter.WIDE));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CUTTER);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PastaMakerBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PastaMakerBlockEntity maker) || !maker.isDough(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack left = maker.insert(player.getAbilities().instabuild ? stack.copy() : stack);
            if (left.getCount() == stack.getCount()) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, left);
            }
            level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof PastaMakerBlockEntity maker)) {
            return InteractionResult.PASS;
        }
        if (player.isSecondaryUseActive()) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(CUTTER, state.getValue(CUTTER).next()), Block.UPDATE_ALL);
                maker.resetCranks();
                level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (maker.getOutput().isEmpty() && maker.getInput().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (!maker.getOutput().isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, maker.takeOutput());
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.0F);
            } else if (maker.crank()) {
                level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.35F, 1.6F);
            } else {
                ItemHandlerHelper.giveItemToPlayer(player, maker.takeInput());
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PastaMakerBlockEntity maker) {
            for (ItemStack stack : maker.getDrops()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
