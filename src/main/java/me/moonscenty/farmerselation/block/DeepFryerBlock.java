package me.moonscenty.farmerselation.block;

import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.DeepFryerBlockEntity;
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
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import vectorwing.farmersdelight.common.registry.ModSounds;

/**
 * 튀김솥. 짧은 다리 위 무쇠 솥에 반투명 기름이 차 있고, 철망 바구니가 잠겨 있다. 찜기처럼 열원 위에 올려 쓴다.
 * 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>식용유(올리브유)를 들고 우클릭: 기름을 붓고 빈 병을 돌려받는다.</li>
 *   <li>튀길 재료를 들고 우클릭: 바구니에 넣는다. 바구니가 기름에 잠긴다.</li>
 *   <li>빈손 우클릭: 다 튀긴 것을 꺼낸다. 웅크리면 다 튀긴 것, 없으면 재료를 꺼낸다.</li>
 * </ul>
 * 동작은 {@link DeepFryerBlockEntity} 참고. FRYING은 지금 튀겨지고 있는지이고, 켜지면 기름이 지글거린다.
 * 블록 상태 모델은 솥(deep_fryer_pot)뿐이고, 기름과 바구니는 렌더러가 그린다.
 * 기준 방향은 북쪽이고 FACING은 놓을 때 플레이어 쪽(바구니 손잡이 쪽)을 본다.
 */
public class DeepFryerBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<DeepFryerBlock> CODEC = simpleCodec(DeepFryerBlock::new);
    public static final BooleanProperty FRYING = BooleanProperty.create("frying");

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {2, 0, 2, 14, 9, 14},       // 솥 (다리 포함)
            new double[] {0, 5, 6, 16, 6, 10},       // 동서 귀 손잡이
            new double[] {7, 9, 0, 9, 10.5, 4.5});   // 바구니 손잡이

    public DeepFryerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FRYING, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FRYING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeepFryerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ModBlockEntities.DEEP_FRYER.get()) {
            return null;
        }
        BlockEntityTicker<DeepFryerBlockEntity> ticker = level.isClientSide
                ? DeepFryerBlockEntity::clientTick : DeepFryerBlockEntity::serverTick;
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof DeepFryerBlockEntity fryer)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (DeepFryerBlockEntity.isCookingOil(stack)) {
            return pourOil(fryer, stack, level, pos, player, hand);
        }
        if (!fryer.isFryable(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack remainder = fryer.insert(stack.copy());
        int inserted = stack.getCount() - remainder.getCount();
        if (inserted <= 0) {
            // 다른 재료가 들어 있거나 가득 찼다. 대신 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(inserted, player);
        level.playSound(null, pos, ModSounds.BLOCK_SKILLET_ADD_FOOD.get(), SoundSource.BLOCKS, 0.8F, 1.0F);
        return ItemInteractionResult.CONSUME;
    }

    private static ItemInteractionResult pourOil(DeepFryerBlockEntity fryer, ItemStack stack, Level level,
                                                 BlockPos pos, Player player, InteractionHand hand) {
        if (fryer.getOil() >= DeepFryerBlockEntity.MAX_OIL) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        fryer.addOil(DeepFryerBlockEntity.BOTTLE_OIL);
        ItemStack empty = stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem()
                : new ItemStack(Items.GLASS_BOTTLE);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, empty));
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.8F);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DeepFryerBlockEntity fryer)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = fryer.takeOutput();
        if (taken.isEmpty() && player.isSecondaryUseActive()) {
            taken = fryer.takeInput();
        }
        if (!taken.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 1.4F + 2.0F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DeepFryerBlockEntity fryer) {
            Containers.dropContents(level, pos, fryer.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 튀겨지는 동안 바구니 둘레 기름 위로 기포가 터지고, 가끔 김이 오르며 FD 프라이팬처럼 지글거린다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(FRYING) || !(level.getBlockEntity(pos) instanceof DeepFryerBlockEntity fryer)) {
            return;
        }
        double surface = pos.getY() + DeepFryerRenderHeights.oilSurface(fryer.getOil()) / 16.0;
        for (int i = 0; i < 2; i++) {
            double x = pos.getX() + (3.5 + random.nextDouble() * 9.0) / 16.0;
            double z = pos.getZ() + (3.5 + random.nextDouble() * 9.0) / 16.0;
            level.addParticle(ParticleTypes.BUBBLE_POP, x, surface + 0.01, z, 0.0, 0.02, 0.0);
        }
        if (random.nextInt(5) == 0) {
            level.addParticle(ParticleTypes.WHITE_SMOKE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4,
                    pos.getY() + 0.6, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4, 0.0, 0.02, 0.0);
        }
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                    ModSounds.BLOCK_SKILLET_SIZZLE.get(), SoundSource.BLOCKS, 0.4F, 0.9F + random.nextFloat() * 0.2F,
                    false);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
