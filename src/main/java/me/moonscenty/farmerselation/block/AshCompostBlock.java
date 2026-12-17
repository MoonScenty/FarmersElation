package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 재 퇴비 (설계 문서 6.2): FD 유기 퇴비의 네더판. 놓아 두면 무작위 틱마다 조금씩 삭고(COMPOSTING 0~7),
 * 근처에 열(용암, 마그마 블록, 관개로)이나 영혼 불이 있으면 빨리 삭는다. 다 삭으면 아래 블록에 따라 비옥한 땅이 된다.
 * <ul>
 *   <li>현무암 위: 비옥한 현무암 (괭이로 갈면 비옥한 화산 토양)</li>
 *   <li>영혼 흙·영혼 모래 위: 비옥한 영혼 흙</li>
 *   <li>그 밖: 다 삭은 채로 기다린다 (맞는 땅 위로 옮기면 바로 바뀐다)</li>
 * </ul>
 */
public class AshCompostBlock extends Block {
    public static final MapCodec<AshCompostBlock> CODEC = simpleCodec(AshCompostBlock::new);
    public static final int MAX_COMPOSTING = 7;
    public static final IntegerProperty COMPOSTING = IntegerProperty.create("composting", 0, MAX_COMPOSTING);
    /** 무작위 틱 하나에 한 단계 삭을 확률 (FD 유기 퇴비와 같은 20%). 열이나 영혼 불 근처면 두 배. */
    private static final float CHANCE = 0.2F;

    public AshCompostBlock(Properties properties) {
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

    /** 다 삭은 퇴비가 아래 블록에 맞는 비옥한 땅이 된다. 맞는 땅이 아니면 그대로. */
    private static void mature(ServerLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        BlockState rich = null;
        if (below.is(Blocks.BASALT)) {
            rich = ModBlocks.RICH_BASALT.get().defaultBlockState();
        } else if (below.is(BlockTags.SOUL_SPEED_BLOCKS)) {
            rich = ModBlocks.RICH_SOUL_SOIL.get().defaultBlockState();
        }
        if (rich != null) {
            level.setBlockAndUpdate(pos, rich);
        }
    }

    /** 근처에 열이나 영혼 불이 있는지 (화산 토양·비옥한 영혼 흙이 기운을 찾는 범위와 같다). */
    private static boolean isHastened(LevelReader level, BlockPos pos) {
        if (VolcanicSoilBlock.isNearHeat(level, pos)) {
            return true;
        }
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            if (level.getBlockState(p).is(RichSoulSoilBlock.SOUL_SOURCES)) {
                return true;
            }
        }
        return false;
    }
}
