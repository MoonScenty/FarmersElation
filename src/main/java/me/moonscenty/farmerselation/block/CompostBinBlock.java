package me.moonscenty.farmerselation.block;

import java.util.Locale;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.block.entity.CompostBinBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 퇴비 상자 (설계 문서 9장). 남는 작물을 모아 Farmer's Delight 유기 퇴비로 삭힌다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>바닐라 퇴비통에 넣을 수 있는 것을 들고 우클릭: 하나씩 넣는다. 확률 없이 넣은 만큼 늘 찬다.</li>
 *   <li>가득 차면 더 받지 않고 삭기 시작한다. 다 삭으면 빈손 우클릭으로 유기 퇴비를 꺼낸다.</li>
 *   <li>호퍼로 위·옆에서 넣고, 아래로 다 삭은 퇴비를 꺼낸다. 비교기는 찬 정도를 읽는다.</li>
 *   <li>부수면 다 삭은 퇴비만 나온다. 삭는 중이던 것은 흩어진다 (바닐라 퇴비통과 같다).</li>
 * </ul>
 * 삭는 동작은 {@link CompostBinBlockEntity}.
 */
public class CompostBinBlock extends BaseEntityBlock {
    public static final MapCodec<CompostBinBlock> CODEC = simpleCodec(CompostBinBlock::new);
    public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);
    private static final VoxelShape SHAPE = Shapes.join(Shapes.block(), Block.box(1.5, 1, 1.5, 14.5, 16, 14.5),
            net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST);

    /** 상자 모습: 비었음, 셋으로 나눈 찬 정도, 가득 차 삭는 중, 다 삭음 (모델 이름에 쓴다). */
    public enum Contents implements StringRepresentable {
        EMPTY, FILL1, FILL2, FILL3, FULL, READY;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public CompostBinBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CONTENTS, Contents.EMPTY));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONTENTS);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** 속을 겨냥해도 상자를 누른 것으로 친다. */
    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CompostBinBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.COMPOST_BIN.get(), CompostBinBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (CompostBinBlockEntity.value(stack) <= 0 || !(level.getBlockEntity(pos) instanceof CompostBinBlockEntity bin)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (state.getValue(CONTENTS).ordinal() >= Contents.FULL.ordinal()) {
            // 다 삭았으면 작물을 든 채로도 꺼낸다. 삭는 중이면 아무 일도 없다 (씨앗이 옆에 심기지 않게 막는다).
            return state.getValue(CONTENTS) == Contents.READY ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                    : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            bin.add(stack, 1);
            stack.consume(1, player);
            level.playSound(null, pos, SoundEvents.COMPOSTER_FILL_SUCCESS, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (state.getValue(CONTENTS) != Contents.READY || !(level.getBlockEntity(pos) instanceof CompostBinBlockEntity bin)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemHandlerHelper.giveItemToPlayer(player, bin.takeOut(64));
            level.playSound(null, pos, SoundEvents.COMPOSTER_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CompostBinBlockEntity bin) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), bin.getOutput().copy());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** 빈 상자 0, 한 단계마다 3, 다 삭으면 15. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(CONTENTS).ordinal() * 3;
    }

    /** 삭는 동안 더미 위로 김이 오른다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CONTENTS) == Contents.FULL && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.95,
                    pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.02, 0);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
