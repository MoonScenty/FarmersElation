package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 공허·별빛 경작지 (설계 문서 7.2): 엔드 토양에 엔드 재료를 먹여 바꾼 엔드 특수 경작지. 규칙은 {@link TilledSoilBlock}.
 * 엔드 토양을 엔더 진주로 누르면 공허 경작지, 발광석 가루로 누르면 별빛 경작지가 된다 ({@link EndSoilBlock}).
 * 기운은 각각 공허(흑요석·우는 흑요석 근처), 별빛(별빛 등불 근처)이다. 다 빠지면 엔드 돌로 돌아가고, 부수면 엔드 돌이 나온다.
 * 공허 계열·별빛 계열 엔드 작물이 이 땅을 쓴다.
 */
public abstract class EndFarmlandBlock extends TilledSoilBlock {
    protected EndFarmlandBlock(Properties properties) {
        super(properties);
    }

    /** 기운을 주는 블록. */
    protected abstract TagKey<Block> sources();

    @Override
    protected BlockState untilled() {
        return Blocks.END_STONE.defaultBlockState();
    }

    @Override
    protected boolean isNearSource(LevelReader level, BlockPos pos) {
        for (BlockPos p : sourceArea(pos)) {
            if (level.getBlockState(p).is(sources())) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean tramples() {
        return CommonConfig.endSoilTrampling();
    }

    /** 공허 경작지: 엔드 기둥의 흑요석 곁에서 공허 기운이 차는 땅. 공허 계열 엔드 작물의 땅. */
    public static class Void extends EndFarmlandBlock {
        public static final MapCodec<Void> CODEC = simpleCodec(Void::new);
        public static final IntegerProperty VOID = IntegerProperty.create("void", 0, MAX_CHARGE);
        /** 공허 기운을 주는 블록: 흑요석, 우는 흑요석. */
        public static final TagKey<Block> SOURCES = BlockTags.create(FarmersElation.id("void_sources"));
        public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("void_farmland_crops"));
        /** 공허 계열 작물을 심는 땅. */
        public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("void_farmlands"));

        public Void(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected IntegerProperty charge() {
            return VOID;
        }

        @Override
        protected TagKey<Block> sources() {
            return SOURCES;
        }

        @Override
        protected TagKey<Block> crops() {
            return CROPS;
        }
    }

    /** 별빛 경작지: 별빛 등불 곁에서 별빛이 차는 땅. 별빛 계열 엔드 작물의 땅. */
    public static class Starlight extends EndFarmlandBlock {
        public static final MapCodec<Starlight> CODEC = simpleCodec(Starlight::new);
        public static final IntegerProperty STARLIGHT = IntegerProperty.create("starlight", 0, MAX_CHARGE);
        /** 별빛을 주는 블록: 별빛 등불. */
        public static final TagKey<Block> SOURCES = BlockTags.create(FarmersElation.id("starlight_sources"));
        public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("starlight_farmland_crops"));
        /** 별빛 계열 작물을 심는 땅. */
        public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("starlight_farmlands"));

        public Starlight(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected IntegerProperty charge() {
            return STARLIGHT;
        }

        @Override
        protected TagKey<Block> sources() {
            return SOURCES;
        }

        @Override
        protected TagKey<Block> crops() {
            return CROPS;
        }
    }
}
