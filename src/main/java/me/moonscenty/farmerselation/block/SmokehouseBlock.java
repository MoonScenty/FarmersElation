package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.SmokehouseBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 훈연실 (설계 문서 3장): 불 붙은 모닥불 위에 놓으면 올라오는 연기로 안에 매단 고기·생선을 훈연한다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>훈연할 재료를 들고 우클릭: 빈 갈고리에 하나 건다 (네 개).</li>
 *   <li>빈손 우클릭: 다 훈연된 것을 하나 꺼낸다. 웅크리면 다 된 것이 없을 때 덜 된 재료를 꺼낸다.</li>
 * </ul>
 * 훈연하는 동작은 {@link SmokehouseBlockEntity}. 모델은 북쪽(트인 앞)이 기준이고, FACING은 놓을 때 플레이어 쪽을 본다.
 * 모닥불이 아래에서 타는 동안 굴뚝에서 연기가 오른다.
 */
public class SmokehouseBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<SmokehouseBlock> CODEC = simpleCodec(SmokehouseBlock::new);

    /** 몸통과 한 칸 내민 지붕 (굴뚝은 뺀다). 앞뒤 대칭이라 방향과 상관없다. */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 13, 15),
            Block.box(0, 13, 0, 16, 15, 16));

    public SmokehouseBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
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
        return new SmokehouseBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.SMOKEHOUSE.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<SmokehouseBlockEntity>) SmokehouseBlockEntity::serverTick;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SmokehouseBlockEntity smokehouse) || stack.isEmpty()
                || !smokehouse.isSmokable(stack) || !smokehouse.hasEmptySlot()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && smokehouse.hang(stack.copyWithCount(1))) {
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SmokehouseBlockEntity smokehouse)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = smokehouse.takeDone();
        if (taken.isEmpty() && player.isSecondaryUseActive()) {
            taken = smokehouse.takeRaw();
        }
        if (!taken.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 1.4F + 2.0F);
        }
        return InteractionResult.CONSUME;
    }

    /** 아래 모닥불이 타면 굴뚝(뒤쪽 오른편, 모델 기준 x 9~14, z 9~14)에서 연기가 오르고, 앞 틈으로도 조금 샌다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!SmokehouseBlockEntity.isSmoked(level, pos)) {
            return;
        }
        // 북쪽 기준 굴뚝 가운데 (11.5, 11.5)를 FACING대로 돌린다.
        double cx = 11.5 / 16.0 - 0.5;
        double cz = 11.5 / 16.0 - 0.5;
        Direction facing = state.getValue(FACING);
        double x = cx;
        double z = cz;
        switch (facing) {
            case SOUTH -> { x = -cx; z = -cz; }
            case WEST -> { x = cz; z = -cx; }
            case EAST -> { x = -cz; z = cx; }
            default -> { }
        }
        if (random.nextInt(2) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                    pos.getX() + 0.5 + x + (random.nextDouble() - 0.5) * 0.15, pos.getY() + 1.4,
                    pos.getZ() + 0.5 + z + (random.nextDouble() - 0.5) * 0.15, 0.0, 0.05, 0.0);
        }
        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + 0.5 + facing.getStepX() * 0.45 + (random.nextDouble() - 0.5) * 0.6, pos.getY() + 0.7,
                    pos.getZ() + 0.5 + facing.getStepZ() * 0.45 + (random.nextDouble() - 0.5) * 0.6, 0.0, 0.02, 0.0);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SmokehouseBlockEntity smokehouse) {
            Containers.dropContents(level, pos, smokehouse.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
