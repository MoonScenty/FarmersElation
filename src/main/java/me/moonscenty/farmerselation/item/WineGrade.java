package me.moonscenty.farmerselation.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/**
 * 와인 숙성 등급 (설계 문서 5.5). 숙성통에서 보낸 게임 틱 수로 정해진다. 1일 = 24,000틱.
 * 시간은 서버의 단조 증가하는 게임 시간이라 잠이나 /time set으로 앞당겨지지 않는다.
 */
public enum WineGrade implements StringRepresentable {
    YOUNG(0, ChatFormatting.GRAY),
    COMMON(3, ChatFormatting.WHITE),
    AGED(7, ChatFormatting.YELLOW),
    FINE(15, ChatFormatting.GREEN),
    VINTAGE(30, ChatFormatting.AQUA),
    LEGENDARY(60, ChatFormatting.LIGHT_PURPLE);

    public static final long TICKS_PER_DAY = 24_000L;

    private final int days;
    private final ChatFormatting color;

    WineGrade(int days, ChatFormatting color) {
        this.days = days;
        this.color = color;
    }

    /** 이 등급이 되는 누적 숙성 틱. */
    public long ticks() {
        return days * TICKS_PER_DAY;
    }

    public int days() {
        return days;
    }

    /** 미숙성(0)부터 전설(5)까지. */
    public int level() {
        return ordinal();
    }

    /** 다음 등급. 전설이면 null. */
    public WineGrade next() {
        return this == LEGENDARY ? null : values()[ordinal() + 1];
    }

    public static WineGrade of(long ageTicks) {
        WineGrade grade = YOUNG;
        for (WineGrade g : values()) {
            if (ageTicks >= g.ticks()) {
                grade = g;
            }
        }
        return grade;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public String translationKey() {
        return "wine_grade.farmerselation." + name().toLowerCase(java.util.Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable(translationKey()).withStyle(color);
    }
}
