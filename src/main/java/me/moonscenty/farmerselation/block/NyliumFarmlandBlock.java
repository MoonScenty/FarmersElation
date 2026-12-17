package me.moonscenty.farmerselation.block;

import com.mojang.serialization.MapCodec;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 진홍빛·뒤틀린 경작지 (설계 문서 6.2): 나일리움을 괭이로 간 네더 숲 경작지. 규칙은 {@link TilledSoilBlock}.
 * 기운은 포자(SPORES 0~7)다. 근처에 그 숲의 균류(균, 뿌리, 덩굴, 사마귀 블록, 버섯불)가 있으면 차오르고, 없으면 빠진다.
 * 다 빠지면 나일리움으로 돌아가고, 부수면 나일리움처럼 네더랙이 나온다. 진홍빛·뒤틀린 작물이 이 땅을 쓴다.
 */
public abstract class NyliumFarmlandBlock extends TilledSoilBlock {
    public static final int MAX_SPORES = MAX_CHARGE;
    public static final IntegerProperty SPORES = IntegerProperty.create("spores", 0, MAX_SPORES);

    protected NyliumFarmlandBlock(Properties properties) {
        super(properties);
    }

    /** 포자를 주는 블록. */
    protected abstract TagKey<Block> sporeSources();

    @Override
    protected IntegerProperty charge() {
        return SPORES;
    }

    @Override
    protected boolean isNearSource(LevelReader level, BlockPos pos) {
        for (BlockPos p : sourceArea(pos)) {
            if (level.getBlockState(p).is(sporeSources())) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean tramples() {
        return CommonConfig.netherFarmlandTrampling();
    }

    /** 괭이로 진홍빛·뒤틀린 나일리움을 갈면 그 숲의 경작지가 된다. */
    public static void tillNylium(BlockEvent.BlockToolModificationEvent event) {
        till(event, Blocks.CRIMSON_NYLIUM, ModBlocks.CRIMSON_FARMLAND.get().defaultBlockState());
        till(event, Blocks.WARPED_NYLIUM, ModBlocks.WARPED_FARMLAND.get().defaultBlockState());
    }

    /** 진홍빛 경작지: 진홍빛 숲 작물(진홍사과, 핏빛 양파)의 땅. */
    public static class Crimson extends NyliumFarmlandBlock {
        public static final MapCodec<Crimson> CODEC = simpleCodec(Crimson::new);
        /** 진홍빛 경작지에 포자를 주는 블록: 진홍빛 균·뿌리, 휘어진 덩굴, 네더 사마귀 블록, 버섯불. */
        public static final TagKey<Block> SPORE_SOURCES = BlockTags.create(FarmersElation.id("crimson_spore_sources"));
        public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("crimson_farmland_crops"));
        /** 진홍빛 숲 작물을 심는 땅. */
        public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("crimson_farmlands"));

        public Crimson(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected TagKey<Block> sporeSources() {
            return SPORE_SOURCES;
        }

        @Override
        protected BlockState untilled() {
            return Blocks.CRIMSON_NYLIUM.defaultBlockState();
        }

        @Override
        protected TagKey<Block> crops() {
            return CROPS;
        }
    }

    /** 뒤틀린 경작지: 뒤틀린 숲 작물(뒤틀린 오이, 뒤틀린 양배추, 청염고추)의 땅. */
    public static class Warped extends NyliumFarmlandBlock {
        public static final MapCodec<Warped> CODEC = simpleCodec(Warped::new);
        /** 뒤틀린 경작지에 포자를 주는 블록: 뒤틀린 균·뿌리, 네더 새싹, 꼬인 덩굴, 뒤틀린 사마귀 블록, 버섯불. */
        public static final TagKey<Block> SPORE_SOURCES = BlockTags.create(FarmersElation.id("warped_spore_sources"));
        public static final TagKey<Block> CROPS = BlockTags.create(FarmersElation.id("warped_farmland_crops"));
        /** 뒤틀린 숲 작물을 심는 땅. */
        public static final TagKey<Block> SOILS = BlockTags.create(FarmersElation.id("warped_farmlands"));

        public Warped(Properties properties) {
            super(properties);
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return CODEC;
        }

        @Override
        protected TagKey<Block> sporeSources() {
            return SPORE_SOURCES;
        }

        @Override
        protected BlockState untilled() {
            return Blocks.WARPED_NYLIUM.defaultBlockState();
        }

        @Override
        protected TagKey<Block> crops() {
            return CROPS;
        }
    }
}
