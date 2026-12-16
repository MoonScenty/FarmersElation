package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 석쇠 (설계 문서 3장): 숯불 화로 위 쇠그물에 고기·생선·채소를 올려 직화로 굽는다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>숯·석탄을 들고 우클릭: 화로에 넣는다 (16개까지).</li>
 *   <li>부싯돌과 부시·화염구를 들고 우클릭: 숯이 있으면 불을 붙인다. 삽으로 우클릭하면 끈다.</li>
 *   <li>구울 재료를 들고 우클릭: 그물 위 빈 칸에 하나 올린다 (네 칸).</li>
 *   <li>빈손 우클릭: 다 구운 것을 하나 꺼낸다. 웅크리면 다 구운 것이 없을 때 덜 구운 재료를 꺼낸다.</li>
 * </ul>
 * 굽는 동작은 {@link GrillBlockEntity}. 불이 붙으면 모닥불처럼 밝고 연기가 오른다.
 */
public class GrillBlock extends BaseEntityBlock {
    public static final MapCodec<GrillBlock> CODEC = simpleCodec(GrillBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    /** 다리와 화로(y0~8), 손잡이를 뺀 그물(y9~9.5). */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 9, 14),
            Block.box(1, 9, 1, 15, 9.5, 15));

    public GrillBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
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
        return new GrillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.GRILL.get(), GrillBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean lit = state.getValue(LIT);
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            if (lit || !grill.hasFuel()) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; // 이미 탄다, 숯이 없다
            }
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                if (stack.is(Items.FLINT_AND_STEEL)) {
                    level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                } else {
                    level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                    stack.consume(1, player);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ItemTags.SHOVELS) && lit) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (GrillBlockEntity.isFuel(stack)) {
            if (grill.getFuel().getCount() >= GrillBlockEntity.MAX_FUEL) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                ItemStack left = grill.addFuel(player.getAbilities().instabuild ? stack.copy() : stack);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, left);
                }
                level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.isEmpty() || !grill.isCookable(stack) || !grill.hasEmptySlot()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && grill.place(stack.copyWithCount(1))) {
            stack.consume(1, player);
            level.playSound(null, pos, lit ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.METAL_PLACE, SoundSource.BLOCKS,
                    lit ? 0.3F : 0.6F, 1.6F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrillBlockEntity grill)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = grill.takeDone();
        if (taken.isEmpty() && player.isSecondaryUseActive()) {
            taken = grill.takeRaw();
        }
        if (!taken.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 1.4F + 2.0F);
        }
        return InteractionResult.CONSUME;
    }

    /** 불이 붙으면 숯에서 연기가 오르고, 굽는 것이 있으면 지글거린다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 0.65,
                    pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0.0, 0.04, 0.0);
        }
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.BLOCKS, 0.5F + random.nextFloat(), random.nextFloat() * 0.7F + 0.6F, false);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GrillBlockEntity grill) {
            Containers.dropContents(level, pos, grill.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
