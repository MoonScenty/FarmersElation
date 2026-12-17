package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 화산 토양: 현무암을 괭이로 간 네더 경작지 (설계 문서 6.2, 8.2). 규칙은 {@link TilledSoilBlock}.
 * 기운은 열(HEAT 0~7)이다. 근처에 용암이나 {@link #HEAT_SOURCES} 블록이 있으면 달궈지고, 없으면 식는다.
 * 다 식으면 현무암으로 돌아간다. 네더 작물({@link #CROPS})이 이 땅을 쓴다.
 */
public class VolcanicSoilBlock extends TilledSoilBlock {
    public static final MapCodec<VolcanicSoilBlock> CODEC = simpleCodec(VolcanicSoilBlock::new);
    public static final int MAX_HEAT = MAX_CHARGE;
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, MAX_HEAT);
    /** 다 달궈진 땅이 내는 빛 (마그마 블록과 같다). */
    public static final int HEATED_LIGHT = 3;
    /** 용암 말고도 땅을 달구는 블록 (마그마 블록, 용암 관개로). 관개로는 용암이 찼을 때만 친다. */
    public static final TagKey<Block> HEAT_SOURCES = BlockTags.create(FarmersElation.id("heat_sources"));
    /** 화산 토양에서 자라는 네더 작물. 바닐라 작물 성장 계산에서 이 땅을 경작지처럼 쳐 준다. */
    public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("volcanic_soil_crops"));
    /** 네더 작물을 심는 땅: 화산 토양과 비옥한 화산 토양. */
    public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("volcanic_soils"));

    public VolcanicSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty charge() {
        return HEAT;
    }

    @Override
    protected BlockState untilled() {
        return Blocks.BASALT.defaultBlockState();
    }

    @Override
    protected boolean isNearSource(LevelReader level, BlockPos pos) {
        return isNearHeat(level, pos);
    }

    @Override
    protected TagKey<Block> crops() {
        return CROPS;
    }

    @Override
    protected boolean tramples() {
        return CommonConfig.volcanicSoilTrampling();
    }

    public static boolean isHeated(BlockState state) {
        return state.getValue(HEAT) == MAX_HEAT;
    }

    /** 근처(가로 4칸, 같은 높이와 한 칸 위)에 용암이나 열원이 있는지. */
    public static boolean isNearHeat(LevelReader level, BlockPos pos) {
        for (BlockPos p : sourceArea(pos)) {
            if (level.getFluidState(p).is(FluidTags.LAVA) || givesHeat(level.getBlockState(p))) {
                return true;
            }
        }
        return false;
    }

    /** 열원 태그에 든 블록인지. 용암 관개로는 비어 있으면 열을 주지 않는다. */
    public static boolean givesHeat(BlockState state) {
        if (!state.is(HEAT_SOURCES)) {
            return false;
        }
        return !(state.getBlock() instanceof LavaIrrigationChannelBlock) || LavaIrrigationChannelBlock.isFilled(state);
    }

    /** 괭이로 현무암(어느 방향이든)을 갈면 화산 토양, 비옥한 현무암을 갈면 비옥한 화산 토양이 된다. */
    public static void tillBasalt(BlockEvent.BlockToolModificationEvent event) {
        till(event, Blocks.BASALT, ModBlocks.VOLCANIC_SOIL.get().defaultBlockState());
        till(event, ModBlocks.RICH_BASALT.get(), ModBlocks.RICH_VOLCANIC_SOIL.get().defaultBlockState());
    }
}
