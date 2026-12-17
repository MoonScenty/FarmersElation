package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 코러스 퇴비 (설계 문서 7.2): 재 퇴비의 엔드판. 놓아 두면 무작위 틱마다 조금씩 삭고(COMPOSTING 0~7),
 * 근처에 엔드 에너지원(엔드 막대, 충전된 엔드 에너지 결정, 별빛 등불)이 있으면 빨리 삭는다.
 * 엔드 돌 위에서 다 삭으면 비옥한 엔드 돌이 된다 (괭이로 갈면 비옥한 엔드 토양). 다른 땅 위에서는 다 삭은 채로 기다린다.
 */
public class ChorusCompostBlock extends Block {
    public static final MapCodec<ChorusCompostBlock> CODEC = simpleCodec(ChorusCompostBlock::new);
    public static final int MAX_COMPOSTING = 7;
    public static final IntegerProperty COMPOSTING = IntegerProperty.create("composting", 0, MAX_COMPOSTING);
    /** 무작위 틱 하나에 한 단계 삭을 확률 (FD 유기 퇴비와 같은 20%). 엔드 에너지원 근처면 두 배. */
    private static final float CHANCE = 0.2F;

    public ChorusCompostBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(COMPOSTING, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COMPOSTING);
    }

    /** 퇴비 그림 단계 (0~3): FD 유기 퇴비처럼 네 모습. */
    public static int stage(BlockState state) {
        return state.getValue(COMPOSTING) * 4 / (MAX_COMPOSTING + 1);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int composting = state.getValue(COMPOSTING);
        if (composting == MAX_COMPOSTING) {
            mature(level, pos);
            return;
        }
        float chance = isHastened(level, pos) ? CHANCE * 2 : CHANCE;
        if (random.nextFloat() < chance) {
            level.setBlock(pos, state.setValue(COMPOSTING, composting + 1), Block.UPDATE_CLIENTS);
        }
    }

    /** 다 삭은 퇴비가 엔드 돌 위면 비옥한 엔드 돌이 된다. 아니면 그대로. */
    private static void mature(ServerLevel level, BlockPos pos) {
        if (level.getBlockState(pos.below()).is(Blocks.END_STONE)) {
            level.setBlockAndUpdate(pos, ModBlocks.RICH_END_STONE.get().defaultBlockState());
        }
    }

    /** 근처에 엔드 에너지원이 있는지 (엔드 토양이 에너지를 찾는 범위와 같다). */
    private static boolean isHastened(LevelReader level, BlockPos pos) {
        return EndSoilBlock.isNearEnergy(level, pos);
    }
}
