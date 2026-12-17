package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 비옥한 영혼 흙 (설계 문서 6.2): 영혼 흙 위의 재 퇴비가 삭아 된 영혼 계열 작물의 땅. 괭이질 없이 그대로 심는다.
 * 기운은 영혼(SOUL 0~7)이다. 근처에 영혼 불(영혼 불, 영혼 모닥불, 영혼 횃불, 영혼 랜턴)이 있으면 차오르고, 없으면 빠진다.
 * 비옥한 땅이라 위의 작물이 1.5배 빨리 자라고, 다 빠져도 밟혀도 영혼 흙으로 돌아가지 않는다 (퇴비를 들인 땅).
 */
public class RichSoulSoilBlock extends TilledSoilBlock {
    public static final MapCodec<RichSoulSoilBlock> CODEC = simpleCodec(RichSoulSoilBlock::new);
    public static final int MAX_SOUL = MAX_CHARGE;
    public static final IntegerProperty SOUL = IntegerProperty.create("soul", 0, MAX_SOUL);
    /** 비옥한 영혼 흙에 영혼 기운을 주는 블록. */
    public static final TagKey<Block> SOUL_SOURCES = BlockTags.create(FarmersElation.id("soul_sources"));
    /** 영혼 계열 작물을 심는 땅 (비옥한 영혼 흙). */
    public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("rich_soul_soils"));
    /** 비옥한 영혼 흙에서 자라는 영혼 계열 작물. */
    public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("rich_soul_soil_crops"));

    public RichSoulSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected IntegerProperty charge() {
        return SOUL;
    }

    @Override
    protected BlockState untilled() {
        return Blocks.SOUL_SOIL.defaultBlockState();
    }

    @Override
    protected boolean isNearSource(LevelReader level, BlockPos pos) {
        for (BlockPos p : sourceArea(pos)) {
            if (level.getBlockState(p).is(SOUL_SOURCES)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected TagKey<Block> crops() {
        return CROPS;
    }

    @Override
    protected boolean tramples() {
        return false;
    }

    @Override
    public boolean isRich() {
        return true;
    }

    /** 경작지가 아니라 온전한 흙 블록이다. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return false;
    }

    /** 위가 막혀도 그대로다. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    /** 기운만 차오르고 빠진다. 다 빠져도 영혼 흙으로 돌아가지 않는다. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int soul = state.getValue(SOUL);
        if (isNearSource(level, pos)) {
            if (soul < MAX_SOUL) {
                level.setBlock(pos, state.setValue(SOUL, MAX_SOUL), Block.UPDATE_CLIENTS);
            }
        } else if (soul > 0) {
            level.setBlock(pos, state.setValue(SOUL, soul - 1), Block.UPDATE_CLIENTS);
        }
    }
}
