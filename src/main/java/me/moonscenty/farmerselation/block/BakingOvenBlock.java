package me.moonscenty.farmerselation.block;

import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 화덕. 아래 아궁이에 장작을 때서 위 굽는 칸에서 빵을 굽는다.
 * 화면 없이 맷돌·반죽대처럼 우클릭으로 다룬다. 굽기 동작은 {@link BakingOvenBlockEntity} 참고.
 * <ul>
 *   <li>구울 재료를 들고 우클릭: 굽는 칸에 넣는다. 장작 같은 연료를 들고 우클릭: 아궁이에 넣는다.</li>
 *   <li>빈손 우클릭: 다 구운 것을 꺼내고 경험치를 받는다.</li>
 *   <li>웅크리고 빈손 우클릭: 다 구운 것, 없으면 굽던 재료, 없으면 연료를 꺼낸다.</li>
 * </ul>
 * <ul>
 *   <li>FACING: 입구가 보는 방향. 놓을 때 플레이어 쪽을 본다. 모델은 북쪽이 기준이다.</li>
 *   <li>LIT: 아궁이에 불이 붙었는지. 켜지면 빛(13)을 내고, 굴뚝에서 연기가 나고, 불 소리가 난다.</li>
 * </ul>
 */
public class BakingOvenBlock extends AbstractFurnaceBlock {
    public static final MapCodec<BakingOvenBlock> CODEC = simpleCodec(BakingOvenBlock::new);
    /** 불이 켜졌을 때 밝기. 바닐라 화로와 같다. */
    public static final int LIT_LIGHT = 13;

    /** 받침단, 돔 3단, 굴뚝. 입구와 아궁이 구멍은 작아서 막힌 것으로 둔다. */
    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {0, 0, 0, 16, 4, 16},    // 받침단
            new double[] {1, 4, 1, 15, 11, 15},   // 돔 1단
            new double[] {2, 11, 2, 14, 13, 14},  // 돔 2단
            new double[] {4, 13, 4, 12, 14, 12},  // 돔 3단
            new double[] {6, 13, 9, 10, 16, 13}); // 굴뚝

    /** FACING(북쪽)과 LIT(꺼짐) 기본값, 놓는 방향, 부서질 때 내용물·경험치 드롭은 AbstractFurnaceBlock이 한다. */
    public BakingOvenBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends AbstractFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BakingOvenBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.BAKING_OVEN.get(), BakingOvenBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof BakingOvenBlockEntity oven)
                || !(oven.isBakeable(stack) || oven.isOvenFuel(stack))) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        boolean fuel = !oven.isBakeable(stack);
        ItemStack remainder = oven.insert(stack.copy());
        int inserted = stack.getCount() - remainder.getCount();
        if (inserted <= 0) {
            // 칸에 다른 것이 있거나 가득 찼다. 대신 꺼내도록 넘긴다.
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        stack.consume(inserted, player);
        level.playSound(null, pos, fuel ? SoundEvents.WOOD_PLACE : SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS,
                0.8F, 0.9F);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof BakingOvenBlockEntity oven)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack taken = oven.takeResult(player);
        if (taken.isEmpty() && player.isSecondaryUseActive()) {
            taken = oven.takeInputOrFuel();
        }
        if (!taken.isEmpty()) {
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                    (level.random.nextFloat() - level.random.nextFloat()) * 1.4F + 2.0F);
        }
        return InteractionResult.CONSUME;
    }

    /** 화면이 없으므로 아무것도 열지 않는다 (우클릭은 위의 두 메서드가 처리한다). */
    @Override
    protected void openContainer(Level level, BlockPos pos, Player player) {
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    /** 켜져 있으면 굴뚝에서 연기, 아궁이에서 불꽃이 나고 가끔 장작 타는 소리가 난다. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        // 굴뚝은 북쪽 기준 (8, 16, 11): 입구 반대쪽으로 3px 들어간 곳
        double chimneyX = pos.getX() + 0.5 - facing.getStepX() * (3.0 / 16.0);
        double chimneyZ = pos.getZ() + 0.5 - facing.getStepZ() * (3.0 / 16.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMOKE, chimneyX + (random.nextDouble() - 0.5) * 0.15, pos.getY() + 1.02,
                    chimneyZ + (random.nextDouble() - 0.5) * 0.15, 0.0, 0.04, 0.0);
        }
        // 아궁이 입구: 앞면 가운데, 높이 2px
        double mouthX = pos.getX() + 0.5 + facing.getStepX() * 0.52;
        double mouthZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.52;
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, mouthX + (random.nextDouble() - 0.5) * 0.15 * Math.abs(facing.getStepZ()),
                    pos.getY() + 0.12, mouthZ + (random.nextDouble() - 0.5) * 0.15 * Math.abs(facing.getStepX()), 0.0, 0.0, 0.0);
        }
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.BLOCKS, 0.6F + random.nextFloat() * 0.4F, 0.7F + random.nextFloat() * 0.6F, false);
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
