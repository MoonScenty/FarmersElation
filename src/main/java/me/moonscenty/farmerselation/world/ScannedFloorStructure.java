package me.moonscenty.farmerselation.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalInt;
import me.moonscenty.farmerselation.registry.ModStructureTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/**
 * 훑어 찾은 바닥 구조물. 네더처럼 천장이 막혀 지표 높이맵을 쓸 수 없는 곳이나, 엔드처럼 바닥 없는 공허가 섞인 곳
 * (높이맵이 공허 바닥을 가리킨다)에 쓴다. 청크 가운데 기둥을 scan_from 높이에서 아래로 훑어
 * 단단한 바닥 위로 headroom칸이 비어 있는 바닥을 차례로 시험하고, 네 귀퉁이(half_width칸 떨어진 기둥)의 바닥도
 * {@value #MAX_SLOPE}칸 안쪽 높이인 첫 바닥에 틀 하나를 아무렇게나 돌려 가운데 맞춰 놓는다. 바닥은 용암 바다(해수면)보다 높아야 한다.
 * 틀 맨 아래 층이 바닥 블록을 대신한다 (오버월드 지면 구조물과 같다). 시작 풀에서 틀 하나만 고르고 지그소 연결은 따르지 않는다.
 */
public class ScannedFloorStructure extends Structure {
    public static final MapCodec<ScannedFloorStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
            HeightProvider.CODEC.fieldOf("scan_from").forGetter(s -> s.scanFrom),
            Codec.intRange(1, 32).fieldOf("headroom").forGetter(s -> s.headroom),
            Codec.intRange(0, 16).fieldOf("half_width").forGetter(s -> s.halfWidth)
    ).apply(instance, ScannedFloorStructure::new));

    /** 귀퉁이 바닥이 가운데 바닥과 이만큼까지 높낮이가 달라도 된다 (나머지는 지형 맞춤이 메운다). */
    private static final int MAX_SLOPE = 3;

    private final Holder<StructureTemplatePool> startPool;
    private final HeightProvider scanFrom;
    private final int headroom;
    private final int halfWidth;

    public ScannedFloorStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, HeightProvider scanFrom,
                                int headroom, int halfWidth) {
        super(settings);
        this.startPool = startPool;
        this.scanFrom = scanFrom;
        this.headroom = headroom;
        this.halfWidth = halfWidth;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int top = scanFrom.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        int bottom = Math.max(context.heightAccessor().getMinBuildHeight(), context.chunkGenerator().getSeaLevel()) + 1;
        NoiseColumn center = column(context, x, z);
        // 가운데 기둥의 바닥을 위에서부터 차례로 시험해, 네 귀퉁이 바닥도 비슷한 높이인 첫 바닥에 놓는다.
        for (int y = top; y > bottom; ) {
            OptionalInt floor = floor(center, y, bottom);
            if (floor.isEmpty()) {
                break;
            }
            int floorY = floor.getAsInt();
            if (cornersMatch(context, x, z, floorY)) {
                return Optional.of(place(context, x, floorY, z));
            }
            y = floorY - 2;
        }
        return Optional.empty();
    }

    private boolean cornersMatch(GenerationContext context, int x, int z, int y) {
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                OptionalInt corner = floor(column(context, x + dx * halfWidth, z + dz * halfWidth),
                        y + MAX_SLOPE + headroom, y - MAX_SLOPE - 1);
                if (corner.isEmpty() || Math.abs(corner.getAsInt() - y) > MAX_SLOPE) {
                    return false;
                }
            }
        }
        return true;
    }

    /** 틀을 아무렇게나 돌려 가운데가 (x, z)에 오게 놓는다. 틀 맨 아래 층이 바닥 블록(floorY - 1)을 대신한다. */
    private GenerationStub place(GenerationContext context, int x, int floorY, int z) {
        WorldgenRandom random = context.random();
        Rotation rotation = Rotation.getRandom(random);
        StructurePoolElement element = startPool.value().getRandomTemplate(random);
        StructureTemplateManager templates = context.structureTemplateManager();
        BlockPos probe = new BlockPos(x, floorY - 1, z);
        BoundingBox box = element.getBoundingBox(templates, probe, rotation);
        BlockPos origin = probe.offset(x - box.getCenter().getX(), 0, z - box.getCenter().getZ());
        PoolElementStructurePiece piece = new PoolElementStructurePiece(templates, element, origin, element.getGroundLevelDelta(),
                rotation, element.getBoundingBox(templates, origin, rotation), LiquidSettings.APPLY_WATERLOGGING);
        return new GenerationStub(origin, builder -> builder.addPiece(piece));
    }

    private static NoiseColumn column(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
    }

    /** top에서 아래로 훑어, 단단한 블록 바로 위에 headroom칸 빈 자리가 있는 첫 높이 (그 빈칸의 맨 아래 y). */
    private OptionalInt floor(NoiseColumn column, int top, int bottom) {
        int open = 0;
        for (int y = top; y > bottom; y--) {
            BlockState state = column.getBlock(y);
            if (state.isAir()) {
                open++;
                continue;
            }
            if (open >= headroom && state.getFluidState().isEmpty()) {
                return OptionalInt.of(y + 1);
            }
            open = 0;
        }
        return OptionalInt.empty();
    }

    @Override
    public StructureType<?> type() {
        return ModStructureTypes.SCANNED_FLOOR.get();
    }
}
