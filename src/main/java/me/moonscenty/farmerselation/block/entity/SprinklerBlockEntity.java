package me.moonscenty.farmerselation.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.SprinklerBlock;
import me.moonscenty.farmerselation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.ticket.AABBTicket;

/**
 * 스프링클러 (설계 문서 9장): 도는 동안 둘레 {@link #RADIUS}칸(13×13), 같은 높이부터 {@link #DEPTH}칸 아래까지의 경작지를 적신다.
 * <ul>
 *   <li>NeoForge의 물 범위 표(ticket)를 걸어 두어 경작지가 물 옆에 있는 것처럼 마르지 않는다.</li>
 *   <li>{@link #INTERVAL}틱마다 마른 경작지를 바로 적신다 (무작위 틱을 기다리지 않는다).</li>
 * </ul>
 */
public class SprinklerBlockEntity extends BlockEntity {
    public static final int RADIUS = 6;
    public static final int DEPTH = 2;
    /** 살피는 간격 (2초). */
    public static final int INTERVAL = 40;

    @Nullable
    private AABBTicket ticket;

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SprinklerBlockEntity sprinkler) {
        if ((level.getGameTime() + pos.asLong()) % INTERVAL != 0) {
            return;
        }
        if (!SprinklerBlock.isRunning(state, level, pos)) {
            sprinkler.release();
            return;
        }
        if (sprinkler.ticket == null || !sprinkler.ticket.isValid()) {
            sprinkler.ticket = FarmlandWaterManager.addAABBTicket(level, new AABB(pos).inflate(RADIUS, 0, RADIUS).expandTowards(0, -DEPTH, 0));
        }
        for (BlockPos soil : BlockPos.betweenClosed(pos.offset(-RADIUS, -DEPTH, -RADIUS), pos.offset(RADIUS, 0, RADIUS))) {
            if (!level.isLoaded(soil)) {
                continue;
            }
            BlockState farmland = level.getBlockState(soil);
            if (farmland.getBlock() instanceof FarmBlock && farmland.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                level.setBlock(soil, farmland.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
            }
        }
    }

    private void release() {
        if (ticket != null) {
            ticket.invalidate();
            ticket = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        release();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        release();
    }
}
