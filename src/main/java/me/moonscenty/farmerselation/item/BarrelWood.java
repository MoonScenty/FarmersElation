package me.moonscenty.farmerselation.item;

import java.util.Locale;

import javax.annotation.Nullable;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;

/**
 * 숙성통 나무 (설계 문서 5.3). 나무마다 숙성 속도와 와인 풍미가 다르다. 와인은 마지막으로 익힌 통의 나무를
 * 기억하고({@link me.moonscenty.farmerselation.registry.ModDataComponents#BARREL_WOOD}), 기억이 없으면 오크로 친다.
 * <ul>
 *   <li>오크: 기준. 숙성 속도와 효과 모두 100%.</li>
 *   <li>자작나무: 가벼운 풍미. 1.5배 빨리 익지만 마셨을 때 효과 시간이 3/4이다.</li>
 *   <li>짙은 참나무: 진한 풍미. 0.75배로 느리게 익지만 효과 시간이 1.25배다.</li>
 *   <li>진홍빛: 네더 특산 와인. 평소에는 1배로 익고 네더에 놓으면 2배로 익는다. 마시면 잔마다 힘 30초가 더 붙는다.</li>
 *   <li>뒤틀린: 특수 숙성. 평소에는 1배로 익고 엔드에 놓으면 2배로 익는다. 마시면 잔마다 느린 낙하 30초가 더 붙는다.</li>
 *   <li>수정나무: 엔드 특산 와인. 평소에도 1.25배, 엔드에 놓으면 2.5배로 익는다. 마시면 잔마다 저항 30초가 더 붙는다.</li>
 * </ul>
 * 진홍빛·뒤틀린처럼 고향 차원({@link #isHome})이 있는 나무는 그 차원에 놓인 통에서 따로 정한 속도로 익는다.
 */
public enum BarrelWood implements StringRepresentable {
    OAK(100, 100, ChatFormatting.GOLD),
    BIRCH(150, 75, ChatFormatting.YELLOW),
    DARK_OAK(75, 125, ChatFormatting.RED),
    CRIMSON(100, Level.NETHER, 200, 100, ChatFormatting.DARK_RED),
    WARPED(100, Level.END, 200, 100, ChatFormatting.DARK_AQUA),
    CRYSTAL(125, Level.END, 250, 100, ChatFormatting.LIGHT_PURPLE);

    public static final StringRepresentable.EnumCodec<BarrelWood> CODEC = StringRepresentable.fromEnum(BarrelWood::values);
    public static final StreamCodec<ByteBuf, BarrelWood> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], BarrelWood::ordinal);

    private final int agingPercent;
    @Nullable
    private final ResourceKey<Level> home;
    private final int homeAgingPercent;
    private final int effectPercent;
    private final ChatFormatting color;

    BarrelWood(int agingPercent, int effectPercent, ChatFormatting color) {
        this(agingPercent, null, agingPercent, effectPercent, color);
    }

    BarrelWood(int agingPercent, @Nullable ResourceKey<Level> home, int homeAgingPercent, int effectPercent,
               ChatFormatting color) {
        this.agingPercent = agingPercent;
        this.home = home;
        this.homeAgingPercent = homeAgingPercent;
        this.effectPercent = effectPercent;
        this.color = color;
    }

    /** 이 나무의 고향 차원인지 (진홍빛은 네더, 뒤틀린은 엔드). 고향이 없는 나무는 늘 거짓. */
    public boolean isHome(ResourceKey<Level> dimension) {
        return dimension == home;
    }

    /** 게임 시간 1틱에 와인이 몇 % 틱 익는지. 고향 차원에서는 다를 수 있다 (진홍빛·뒤틀린 2배). */
    public int agingPercent(boolean atHome) {
        return atHome ? homeAgingPercent : agingPercent;
    }

    /** 이 나무에서 익힌 와인의 효과 시간 비율 (%). */
    public int effectPercent() {
        return effectPercent;
    }

    /** 게임 시간 elapsed틱 동안 와인이 익는 틱. */
    public long aged(long elapsed, boolean atHome) {
        return elapsed * agingPercent(atHome) / 100;
    }

    /** 와인이 wineTicks만큼 익는 데 걸리는 게임 시간 (올림). */
    public long gameTicksFor(long wineTicks, boolean atHome) {
        int percent = agingPercent(atHome);
        return (wineTicks * 100 + percent - 1) / percent;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** 와인 설명 줄: "자작나무 숙성 · 가벼운 풍미". */
    public String flavorKey() {
        return "tooltip.farmerselation.barrel_wood." + getSerializedName();
    }

    public Component flavor() {
        return Component.translatable(flavorKey()).withStyle(color);
    }
}
