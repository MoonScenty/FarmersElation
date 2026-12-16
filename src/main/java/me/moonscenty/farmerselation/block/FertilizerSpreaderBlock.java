package me.moonscenty.farmerselation.block;

import java.util.Locale;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.FertilizerSpreaderBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 비료 살포기 (설계 문서 9장). 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>비료(뼛가루·마그마 비료·공허 비료)를 들고 우클릭: 통에 넣는다. 한 가지 비료만 64개까지.</li>
 *   <li>빈손 우클릭: 든 비료를 모두 꺼낸다.</li>
 *   <li>호퍼로 위·옆에서 채운다 (꺼내지는 못한다).</li>
 * </ul>
 * 뿌리는 동작은 {@link FertilizerSpreaderBlockEntity}. 통 안 비료의 종류와 양(3단계)은 블록 상태로 보인다.
 */
public class FertilizerSpreaderBlock extends BaseEntityBlock {
    public static final MapCodec<FertilizerSpreaderBlock> CODEC = simpleCodec(FertilizerSpreaderBlock::new);
    public static final EnumProperty<Fill> FILL = EnumProperty.create("fill", Fill.class);
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 7, 1, 15, 16, 15),  // 통
            Block.box(2, 0, 2, 14, 7, 14));  // 다리와 원판

    /** 통에 든 비료 종류 (모델 이름에 쓴다). */
    public enum Fill implements StringRepresentable {
        NONE, BONE_MEAL, MAGMA, VOID;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Fill of(ItemStack stack) {
            if (stack.isEmpty()) {
                return NONE;
            }
            if (stack.is(Items.BONE_MEAL)) {
                return BONE_MEAL;
            }
            return stack.is(ModItems.MAGMA_FERTILIZER.get()) ? MAGMA : VOID;
        }
    }

    public FertilizerSpreaderBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILL, Fill.NONE).setValue(LEVEL, 0));
    }

    /** 든 양에 맞는 모습: 비었으면 0, 21개까지 1, 42개까지 2, 그 위로 3. */
    public static BlockState withContents(BlockState state, ItemStack contents) {
        int level = contents.isEmpty() ? 0 : Math.min(3, (contents.getCount() + 20) / 21);
        return state.setValue(FILL, Fill.of(contents)).setValue(LEVEL, level);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL, LEVEL);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FertilizerSpreaderBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.FERTILIZER_SPREADER.get(), FertilizerSpreaderBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!FertilizerSpreaderBlockEntity.isFertilizer(stack)
                || !(level.getBlockEntity(pos) instanceof FertilizerSpreaderBlockEntity spreader)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!spreader.getInventory().isItemValid(0, stack)
                || spreader.getContents().getCount() >= FertilizerSpreaderBlockEntity.CAPACITY) {
            // 다른 비료이거나 가득 찼다: 빈손 꺼내기로 넘기지 않는다.
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            ItemStack left = spreader.insert(player.getAbilities().instabuild ? stack.copy() : stack);
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, left);
            }
            level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        // 빈손일 때만 꺼낸다 (다른 물건을 들고 누르면 이리로도 온다).
        if (!player.getMainHandItem().isEmpty()
                || !(level.getBlockEntity(pos) instanceof FertilizerSpreaderBlockEntity spreader) || spreader.getContents().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, spreader.takeAll());
            level.playSound(null, pos, SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.6F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FertilizerSpreaderBlockEntity spreader) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), spreader.getContents().copy());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
