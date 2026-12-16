package me.moonscenty.farmerselation.item;

import java.util.Locale;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * 숙성통 나무 (설계 문서 5.3). 나무마다 숙성 속도와 와인 풍미가 다르다. 와인은 마지막으로 익힌 통의 나무를
 * 기억하고({@link me.moonscenty.farmerselation.registry.ModDataComponents#BARREL_WOOD}), 기억이 없으면 오크로 친다.
 * <ul>
 *   <li>오크: 기준. 숙성 속도와 효과 모두 100%.</li>
 *   <li>자작나무: 가벼운 풍미. 1.5배 빨리 익지만 마셨을 때 효과 시간이 3/4이다.</li>
 *   <li>짙은 참나무: 진한 풍미. 0.75배로 느리게 익지만 효과 시간이 1.25배다.</li>
 *   <li>진홍빛: 네더 특산 와인. 평소에는 1배로 익고 네더에 놓으면 2배로 익는다. 마시면 잔마다 힘 30초가 더 붙는다.</li>
 * </ul>
 */
public enum BarrelWood implements StringRepresentable {
    OAK(100, 100, ChatFormatting.GOLD),
    BIRCH(150, 75, ChatFormatting.YELLOW),
    DARK_OAK(75, 125, ChatFormatting.RED),
    CRIMSON(100, 200, 100, ChatFormatting.DARK_RED);

    public static final StringRepresentable.EnumCodec<BarrelWood> CODEC = StringRepresentable.fromEnum(BarrelWood::values);
    public static final StreamCodec<ByteBuf, BarrelWood> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], BarrelWood::ordinal);

    private final int agingPercent;
    private final int netherAgingPercent;
    private final int effectPercent;
    private final ChatFormatting color;

    BarrelWood(int agingPercent, int effectPercent, ChatFormatting color) {
        this(agingPercent, agingPercent, effectPercent, color);
    }

    BarrelWood(int agingPercent, int netherAgingPercent, int effectPercent, ChatFormatting color) {
        this.agingPercent = agingPercent;
        this.netherAgingPercent = netherAgingPercent;
        this.effectPercent = effectPercent;
        this.color = color;
    }

    /** 게임 시간 1틱에 와인이 몇 % 틱 익는지. 네더에서는 다를 수 있다 (진홍빛 2배). */
    public int agingPercent(boolean inNether) {
        return inNether ? netherAgingPercent : agingPercent;
    }

    /** 이 나무에서 익힌 와인의 효과 시간 비율 (%). */
    public int effectPercent() {
        return effectPercent;
    }

    /** 게임 시간 elapsed틱 동안 와인이 익는 틱. */
    public long aged(long elapsed, boolean inNether) {
        return elapsed * agingPercent(inNether) / 100;
    }

    /** 와인이 wineTicks만큼 익는 데 걸리는 게임 시간 (올림). */
    public long gameTicksFor(long wineTicks, boolean inNether) {
        int percent = agingPercent(inNether);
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
