package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.ServingPlateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 서빙 접시 (설계 문서 3.2). 요리를 차려 놓고 그 자리에서 먹는 도자기 접시로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>음식을 들고 우클릭: 하나씩 담는다. 한 가지 음식을 네 개까지 (마실 것은 잔에).</li>
 *   <li>빈손 우클릭: 배가 고프면 하나 먹는다. 허기와 효과, 남는 그릇은 들고 먹을 때와 같다.</li>
 *   <li>웅크리고 빈손 우클릭: 하나 집는다. 빈 접시면 접시를 집는다.</li>
 *   <li>호퍼로 위·옆에서 채우고 아래로 꺼낸다. 비교기는 찬 정도를 읽는다.</li>
 * </ul>
 * 아래가 받쳐 주지 않으면 떨어지고, 담긴 음식은 쏟아진다.
 */
public class ServingPlateBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<ServingPlateBlock> CODEC = simpleCodec(ServingPlateBlock::new);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 1.5, 14);

    public ServingPlateBlock(Properties properties) {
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
        return new ServingPlateBlockEntity(pos, state);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        // 담지 못하면 든 것을 그냥 쓴다 (접시가 찼으면 든 음식을 먹는다).
        if (!(level.getBlockEntity(pos) instanceof ServingPlateBlockEntity plate) || !plate.canServe(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            plate.serve(stack.copyWithCount(1));
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.6F, 1.3F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof ServingPlateBlockEntity plate)) {
            return InteractionResult.PASS;
        }
        ItemStack food = plate.getFood();
        if (player.isSecondaryUseActive()) {
            if (!level.isClientSide) {
                if (food.isEmpty()) {
                    level.removeBlock(pos, false);
                    ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(this));
                } else {
                    ItemHandlerHelper.giveItemToPlayer(player, plate.take());
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        FoodProperties properties = food.getFoodProperties(player);
        if (properties == null || !player.canEat(properties.canAlwaysEat())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack serving = plate.take();
            ItemStack left = serving.copy().finishUsingItem(level, player);
            // 남는 그릇을 돌려준다. 크리에이티브에서는 먹은 음식이 그대로 돌아오므로 버린다.
            if (!left.isEmpty() && !left.is(serving.getItem())) {
                ItemHandlerHelper.giveItemToPlayer(player, left);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ServingPlateBlockEntity plate) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), plate.getFood().copy());
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ServingPlateBlockEntity plate ? plate.signal() : 0;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
