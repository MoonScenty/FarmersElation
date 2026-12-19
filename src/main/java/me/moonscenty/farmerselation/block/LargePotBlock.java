package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.util.TriState;

/**
 * 대형 화분 (설계 문서 9장: 실내 농업). 어디에나 놓는 경작지다. 바닐라 {@link FarmBlock}이라 경작지에 심는 작물은 무엇이든 심을 수 있고,
 * 스프링클러·관개 수로·허수아비·씨앗 주머니도 경작지처럼 다룬다. 경작지와 다른 점:
 * <ul>
 *   <li>밟거나 말라도, 위에 블록을 올려도 흙이 되지 않는다.</li>
 *   <li>물 양동이를 부으면 둘레 3×3의 대형 화분이 한꺼번에 젖는다. 물에서 멀면 {@link #DRY_CHANCE}배 느리게 마른다.</li>
 *   <li>묘목은 심지 못한다 (나무는 {@link SaplingPotBlock}에).</li>
 * </ul>
 */
public class LargePotBlock extends FarmBlock {
    public static final MapCodec<FarmBlock> CODEC = simpleCodec(LargePotBlock::new);
    /** 무작위 틱마다 1/4 확률로 한 단계 마른다. 가득 젖은 화분이 30분쯤 간다. */
    public static final int DRY_CHANCE = 4;
    public static final int WATERING_RADIUS = 1;

    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 11, 14), Block.box(0, 11, 0, 16, 16, 16));

    public LargePotBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<FarmBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    /** 위에 무엇을 올려도 흙이 되지 않는다. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
        return plant.getBlock() instanceof SaplingBlock ? TriState.FALSE : super.canSustainPlant(state, level, soilPosition, facing, plant);
    }

    /** 물 양동이: 둘레의 마른 화분까지 적시고 양동이를 비운다. 이미 다 젖었으면 물을 쏟지 않고 그대로 둔다. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.WATER_BUCKET) || level.dimensionType().ultraWarm()) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide && water(level, pos)) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean water(Level level, BlockPos center) {
        boolean watered = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-WATERING_RADIUS, 0, -WATERING_RADIUS), center.offset(WATERING_RADIUS, 0, WATERING_RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof LargePotBlock && state.getValue(MOISTURE) < MAX_MOISTURE) {
                level.setBlock(pos, state.setValue(MOISTURE, MAX_MOISTURE), Block.UPDATE_CLIENTS);
                watered = true;
            }
        }
        return watered;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int moisture = state.getValue(MOISTURE);
        if (isNearWater(state, level, pos) || level.isRainingAt(pos.above())) {
            if (moisture < MAX_MOISTURE) {
                level.setBlock(pos, state.setValue(MOISTURE, MAX_MOISTURE), Block.UPDATE_CLIENTS);
            }
        } else if (moisture > 0 && random.nextInt(DRY_CHANCE) == 0) {
            level.setBlock(pos, state.setValue(MOISTURE, moisture - 1), Block.UPDATE_CLIENTS);
        }
    }

    /** 경작지와 같은 규칙: 가로 4칸, 같은 높이와 한 칸 위의 물. */
    private static boolean isNearWater(BlockState state, LevelReader level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (state.canBeHydrated(level, pos, level.getFluidState(near), near)) {
                return true;
            }
        }
        return FarmlandWaterManager.hasBlockWaterTicket(level, pos);
    }

    /** 밟아도 흙이 되지 않는다: 떨어진 피해만 준다. */
    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 1.0F, entity.damageSources().fall());
    }
}
