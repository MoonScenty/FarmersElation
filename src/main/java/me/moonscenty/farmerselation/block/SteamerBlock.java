package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.SteamerBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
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
import net.neoforged.neoforge.items.ItemHandlerHelper;
import vectorwing.farmersdelight.common.registry.ModParticleTypes;
import vectorwing.farmersdelight.common.registry.ModSounds;

/**
 * 대나무 찜기. 2단 통 + 뚜껑. FD 화덕, 모닥불 같은 열원 위에 올려 쓴다. 화면 없이 우클릭으로 다룬다.
 * <ul>
 *   <li>물 양동이를 들고 우클릭: 물을 가득 채우고 빈 양동이를 돌려받는다. 물병은 조금만 채운다.</li>
 *   <li>찔 재료를 들고 우클릭: 재료 칸에 넣는다.</li>
 *   <li>빈손 우클릭: 다 찐 것을 꺼낸다. 웅크리면 다 찐 것, 없으면 재료를 꺼낸다.</li>
 * </ul>
 * 동작은 {@link SteamerBlockEntity} 참고. STEAMING은 지금 쪄지고 있는지이고, 켜지면 뚜껑 틈으로 김이 오른다.
 * 위에서 보면 대칭이라 방향 상태가 없다.
 */
public class SteamerBlock extends BaseEntityBlock {
    public static final MapCodec<SteamerBlock> CODEC = simpleCodec(SteamerBlock::new);
    public static final BooleanProperty STEAMING = BooleanProperty.create("steaming");

    /** 모서리를 깎은 통(y0~9: 두 칸 + 뚜껑 아래판), 볼록한 뚜껑(y9~10), 손잡이(y10~11). */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 3, 15, 9, 13),
            Block.box(3, 0, 1, 13, 9, 15),
            Block.box(2, 9, 4, 14, 10, 12),
            Block.box(4, 9, 2, 12, 10, 14),
            Block.box(7, 10, 7, 9, 11, 9));

    public SteamerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STEAMING, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STEAMING);
    }

    /** BaseEntityBlock은 기본으로 모델을 그리지 않으므로 되돌린다. */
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
        return new SteamerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.STEAMER.get(), SteamerBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof SteamerBlockEntity steamer)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(Items.WATER_BUCKET)) {
            return pourWater(steamer, SteamerBlockEntity.BUCKET_WATER, new ItemStack(Items.BUCKET),
                    SoundEvents.BUCKET_EMPTY, stack, level, pos, player, hand);
        }
        if (isWaterBottle(stack)) {
            return pourWater(steamer, SteamerBlockEntity.BOTTLE_WATER, new ItemStack(Items.GLASS_BOTTLE),
                    SoundEvents.BOTTLE_EMPTY, stack, level, pos, player, hand);
        }
        if (!steamer.isSteamable(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ItemStack remainder = steamer.insert(stack.copy());
        int inserted = stack.getCount() - remainder.getCount();
        if (inserted <= 0) {
            // 다른 재료가 들어 있거나 가득 찼다. 대신 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(inserted, player);
        level.playSound(null, pos, SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 1.2F);
        return ItemInteractionResult.CONSUME;
    }

    private static boolean isWaterBottle(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return stack.is(Items.POTION) && contents != null && contents.is(Potions.WATER);
    }

    private static ItemInteractionResult pourWater(SteamerBlockEntity steamer, int amount, ItemStack empty,
                                                   SoundEvent sound, ItemStack stack, Level level, BlockPos pos,
                                                   Player player, InteractionHand hand) {
        if (steamer.getWater() >= SteamerBlockEntity.MAX_WATER) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        steamer.addWater(amount);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, empty));
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SteamerBlockEntity steamer)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = steamer.takeOutput();
        if (taken.isEmpty() && player.isSecondaryUseActive()) {
            taken = steamer.takeInput();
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
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SteamerBlockEntity steamer) {
            Containers.dropContents(level, pos, steamer.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /** 쪄지는 동안 뚜껑과 칸 사이 틈으로 FD 냄비와 같은 김이 오르고, 가끔 끓는 소리가 난다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(STEAMING)) {
            return;
        }
        if (random.nextInt(2) == 0) {
            // 뚜껑 가장자리(지름 14px 원 둘레) 아무 곳
            double angle = random.nextDouble() * Math.PI * 2.0;
            double x = pos.getX() + 0.5 + Math.cos(angle) * 0.42;
            double z = pos.getZ() + 0.5 + Math.sin(angle) * 0.42;
            level.addParticle(ModParticleTypes.STEAM.get(), x, pos.getY() + 0.6, z, 0.0, 0.04, 0.0);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ModParticleTypes.STEAM.get(), pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3,
                    pos.getY() + 0.7, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3, 0.0, 0.05, 0.0);
        }
        if (random.nextInt(40) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5,
                    ModSounds.BLOCK_COOKING_POT_BOIL.get(), SoundSource.BLOCKS, 0.5F, 1.1F + random.nextFloat() * 0.2F,
                    false);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
