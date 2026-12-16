package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 엔드 에너지 결정: 주변 엔드 토양에 에너지를 주는 수정 (설계 문서 7.2, 8.2).
 * <ul>
 *   <li>화면 없이: 코러스 열매로 누르면 충전이 하나 오른다 (최대 {@link #MAX_CHARGE}). 열매는 하나 쓴다.</li>
 *   <li>충전이 남은 동안만 에너지원이다 ({@link EndSoilBlock#givesEnergy}). 빛도 그때만 낸다.</li>
 *   <li>무작위 틱마다 {@link #DRAIN_CHANCE}분의 1 확률로 하나씩 닳는다. 열매 하나가 평균 약 9분 간다.</li>
 *   <li>부수면 빈 결정이 나온다 (충전은 사라진다).</li>
 * </ul>
 */
public class EndEnergyCrystalBlock extends Block {
    public static final MapCodec<EndEnergyCrystalBlock> CODEC = simpleCodec(EndEnergyCrystalBlock::new);
    public static final int MAX_CHARGE = 4;
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, MAX_CHARGE);
    /** 충전된 결정의 밝기. */
    public static final int CHARGED_LIGHT = 10;
    /** 무작위 틱 한 번에 닳을 확률의 분모. 무작위 틱은 평균 약 68초마다 온다. */
    public static final int DRAIN_CHANCE = 8;

    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 3, 14), Block.box(4, 3, 4, 12, 5, 12),
            Block.box(5, 5, 5, 11, 13, 11), Block.box(6.5, 13, 6.5, 9.5, 16, 9.5));

    public EndEnergyCrystalBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CHARGE, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGE);
    }

    public static boolean isCharged(BlockState state) {
        return state.getValue(CHARGE) > 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.CHORUS_FRUIT)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        int charge = state.getValue(CHARGE);
        if (charge >= MAX_CHARGE) {
            // 가득 찼으면 열매를 쓰지 않고, 먹는 동작으로도 넘기지 않는다.
            return ItemInteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(CHARGE, charge + 1), Block.UPDATE_ALL);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            stack.consume(1, player);
        }
        level.playSound(player, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F,
                0.8F + 0.15F * charge);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return isCharged(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isCharged(state) && random.nextInt(DRAIN_CHANCE) == 0) {
            int charge = state.getValue(CHARGE) - 1;
            level.setBlock(pos, state.setValue(CHARGE, charge), Block.UPDATE_ALL);
            if (charge == 0) {
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.6F, 0.6F);
            }
        }
    }
}
