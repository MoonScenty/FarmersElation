package me.moonscenty.farmerselation.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.item.BarrelWood;
import me.moonscenty.farmerselation.item.WineGrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 숙성통 (설계 문서 5.3~5.5). 받침대에 눕힌 쇠테 나무 통으로, 화면 없이 우클릭으로 다룬다. 나무({@link BarrelWood})마다
 * 블록이 따로 있고 모양과 다루는 법은 같다. 나무에 따라 숙성 속도와 와인 풍미가 다르다 (오크, 자작나무).
 * <ul>
 *   <li>와인(미숙성·숙성)을 들고 우클릭: 한 병씩 붓고 빈 병을 돌려받는다 (같은 품종끼리 8병까지).</li>
 *   <li>빈 병을 들고 우클릭: 꼭지로 한 병 받는다. 숙성 상태가 병에 담긴다.</li>
 *   <li>빈손 우클릭: 든 와인, 병 수, 등급, 숙성일, 다음 등급까지 남은 날을 행동 표시줄에 알려 준다.</li>
 * </ul>
 * 동작은 {@link AgingBarrelBlockEntity} 참고. 기준 방향은 북쪽(꼭지 쪽)이고 FACING은 놓을 때 플레이어 쪽을 본다.
 */
public class AgingBarrelBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<AgingBarrelBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BarrelWood.CODEC.fieldOf("wood").forGetter(AgingBarrelBlock::wood),
            propertiesCodec()).apply(instance, AgingBarrelBlock::new));

    private static final String EMPTY_KEY = "message.farmerselation.aging_barrel.empty";
    private static final String STATUS_KEY = "message.farmerselation.aging_barrel.status";
    private static final String NEXT_KEY = "message.farmerselation.aging_barrel.next";

    private static final Map<Direction, VoxelShape> SHAPES = HorizontalShapes.of(
            new double[] {1, 0, 2, 15, 6, 14},           // 받침대
            new double[] {1.5, 2.5, 1, 14.5, 15.5, 15},  // 통과 쇠테
            new double[] {7, 15, 7, 9, 15.75, 9},        // 마개
            new double[] {6.75, 4.75, 0, 9.25, 8.75, 1}); // 꼭지 (블록 밖으로 나온 1px은 뺀다)

    private final BarrelWood wood;

    public AgingBarrelBlock(BarrelWood wood, Properties properties) {
        super(properties);
        this.wood = wood;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public BarrelWood wood() {
        return wood;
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
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AgingBarrelBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof AgingBarrelBlockEntity barrel)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (barrel.getBottles() == 0) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (!level.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, barrel.takeBottle()));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 0.8F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (barrel.canPour(stack)) {
            if (!level.isClientSide) {
                barrel.pour(stack);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.8F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** 빈손 우클릭: 숙성 상태를 행동 표시줄에 보여 준다. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AgingBarrelBlockEntity barrel)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.displayClientMessage(status(barrel), true);
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.5F, 0.8F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** "레드 와인 3/8병 · 숙성 · 9일 (다음 등급 고급까지 6일)" */
    public static Component status(AgingBarrelBlockEntity barrel) {
        if (barrel.getBottles() == 0) {
            return Component.translatable(EMPTY_KEY);
        }
        long days = barrel.getAge() / WineGrade.TICKS_PER_DAY;
        Component line = Component.translatable(STATUS_KEY, barrel.bottleNow(1).getHoverName(), barrel.getBottles(),
                AgingBarrelBlockEntity.MAX_BOTTLES, barrel.getGrade().displayName(), days);
        WineGrade next = barrel.getGrade().next();
        if (next != null) {
            long left = (barrel.ticksToNextGrade() + WineGrade.TICKS_PER_DAY - 1) / WineGrade.TICKS_PER_DAY;
            line = line.copy().append(" ").append(Component.translatable(NEXT_KEY, next.displayName(), left));
        }
        return line;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AgingBarrelBlockEntity barrel) {
            Containers.dropContents(level, pos, barrel.getDrops());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
