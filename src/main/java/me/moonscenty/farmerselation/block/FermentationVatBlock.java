package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * 발효통 (설계 문서 5.3~5.4). 쇠테를 두른 위가 열린 나무 통으로, 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>포도 주스 같은 발효할 액체를 들고 우클릭: 한 병씩 붓고 빈 병을 돌려받는다 (같은 것끼리 4병까지).</li>
 *   <li>효모를 들고 우클릭: 효모를 넣는다. 효모가 들어가면 발효가 시작된다.</li>
 *   <li>빈 병을 들고 우클릭: 한 병씩 떠낸다 (다 된 와인이든, 아직 덜 된 주스든).</li>
 * </ul>
 * 동작은 {@link FermentationVatBlockEntity} 참고. 통 모델은 블록 상태가, 안의 액체는 렌더러가 그린다.
 * FERMENTING은 지금 발효 중인지이고, 켜지면 액체 위로 기포가 오른다.
 */
public class FermentationVatBlock extends BaseEntityBlock {
    public static final MapCodec<FermentationVatBlock> CODEC = simpleCodec(FermentationVatBlock::new);
    public static final BooleanProperty FERMENTING = BooleanProperty.create("fermenting");

    /** 통 안 바닥 높이와 한 병당 차오르는 높이 (픽셀). 4병이면 테두리(12) 바로 아래까지 찬다. */
    public static final float FLOOR = 1.0F;
    public static final float PER_BOTTLE = 2.5F;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 1, 15),
            Block.box(1, 1, 1, 15, 12, 2), Block.box(1, 1, 14, 15, 12, 15),
            Block.box(1, 1, 2, 2, 12, 14), Block.box(14, 1, 2, 15, 12, 14));
    /** 손에 든 것이 통 안을 겨눌 수 있게 겉모양 상자는 꽉 찬 통으로 한다. */
    private static final VoxelShape OUTLINE = Block.box(1, 0, 1, 15, 12, 15);

    public FermentationVatBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FERMENTING, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FERMENTING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** 액체 윗면 높이 (픽셀). */
    public static float surface(int bottles) {
        return FLOOR + bottles * PER_BOTTLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FermentationVatBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.FERMENTATION_VAT.get(), FermentationVatBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof FermentationVatBlockEntity vat)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (vat.getLiquid().isEmpty()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, vat.takeBottle()));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (vat.canAddStarter(stack)) {
            if (!level.isClientSide) {
                vat.addStarter(stack);
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1.0F, 1.2F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (vat.canPour(stack)) {
            if (!level.isClientSide) {
                vat.pour(stack);
                ItemStack empty = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem()
                        : new ItemStack(Items.GLASS_BOTTLE);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, empty));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FermentationVatBlockEntity vat) {
            Containers.dropContents(level, pos, vat.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 발효하는 동안 액체 위로 기포가 터지고, 가끔 보글거린다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(FERMENTING) || !(level.getBlockEntity(pos) instanceof FermentationVatBlockEntity vat)) {
            return;
        }
        double y = pos.getY() + surface(vat.getLiquid().getCount()) / 16.0 + 0.01;
        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + (3.0 + random.nextDouble() * 10.0) / 16.0, y,
                    pos.getZ() + (3.0 + random.nextDouble() * 10.0) / 16.0, 0.0, 0.01, 0.0);
        }
        if (random.nextInt(40) == 0) {
            level.playLocalSound(pos.getX() + 0.5, y, pos.getZ() + 0.5, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT,
                    SoundSource.BLOCKS, 0.3F, 0.8F + random.nextFloat() * 0.3F, false);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
