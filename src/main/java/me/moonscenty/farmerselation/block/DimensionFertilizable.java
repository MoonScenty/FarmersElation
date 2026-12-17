package me.moonscenty.farmerselation.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 차원 비료(마그마 비료, 공허 비료)를 받는 차원 작물. 차원 작물은 뼛가루를 받지 않고, 고향 차원에 맞는 비료로만 자란다
 * (설계 문서 8.2 "작물 종류에 맞는 비료만 적용"). 자라는 조건(땅의 기운, 온실)은 비료에도 그대로 필요하다.
 */
public interface DimensionFertilizable {
    /** 이 작물의 고향 차원. 차원 작물이 아니면 null (오버월드 포도 등). */
    @Nullable
    Greenhouse.Climate climate();

    /** 영혼 계열 작물인지 (영혼 비료만 듣고 마그마 비료는 안 듣는다). */
    default boolean soulCrop() {
        return false;
    }

    /** 지금 비료로 한 단계 키울 수 있는지 (다 자라지 않았고, 자랄 조건이 맞다). */
    boolean canFertilize(LevelReader level, BlockPos pos, BlockState state);

    /** 비료로 한 단계 키운다. */
    void fertilize(ServerLevel level, RandomSource random, BlockPos pos, BlockState state);
}
