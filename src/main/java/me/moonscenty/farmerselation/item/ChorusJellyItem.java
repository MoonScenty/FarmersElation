package me.moonscenty.farmerselation.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

/**
 * 코러스 젤리 (설계 문서 7.5, 제한적 순간이동): 코러스 열매처럼 먹으면 순간이동하지만 반경이 절반이다.
 * 코러스 열매는 가로 16칸·세로 16칸 안으로 뛰는데, 젤리는 가로 {@value #RANGE}칸·세로 {@value #RANGE}칸 안으로만 뛴다.
 * 안전한 자리를 못 찾으면 제자리에 있다. 코러스 열매처럼 1초 동안 다시 못 먹는다.
 */
public class ChorusJellyItem extends Item {
    /** 순간이동 범위 (한 변). 코러스 열매(16)의 절반. */
    public static final int RANGE = 8;

    public ChorusJellyItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (level instanceof ServerLevel server) {
            for (int i = 0; i < 16; i++) {
                double x = entity.getX() + (entity.getRandom().nextDouble() - 0.5) * RANGE;
                double y = Mth.clamp(entity.getY() + (entity.getRandom().nextInt(RANGE) - RANGE / 2),
                        level.getMinBuildHeight(), level.getMinBuildHeight() + server.getLogicalHeight() - 1);
                double z = entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * RANGE;
                if (entity.isPassenger()) {
                    entity.stopRiding();
                }
                Vec3 from = entity.position();
                EntityTeleportEvent.ChorusFruit event = EventHooks.onChorusFruitTeleport(entity, x, y, z);
                if (event.isCanceled()) {
                    return result;
                }
                if (entity.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true)) {
                    level.gameEvent(GameEvent.TELEPORT, from, GameEvent.Context.of(entity));
                    level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CHORUS_FRUIT_TELEPORT,
                            SoundSource.PLAYERS);
                    entity.resetFallDistance();
                    break;
                }
            }
            if (entity instanceof Player player) {
                player.resetCurrentImpulseContext();
                player.getCooldowns().addCooldown(this, 20);
            }
        }
        return result;
    }
}
