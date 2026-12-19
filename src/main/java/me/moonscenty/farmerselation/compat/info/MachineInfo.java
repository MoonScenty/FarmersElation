package me.moonscenty.farmerselation.compat.info;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * 정보 창(Jade)에 보일 장비 하나의 내용. 장비마다 모양이 달라지지 않게 모든 장비가 {@link Builder}로만 만든다.
 * 줄 순서는 늘 같다: 내용물(없으면 "비어 있음") → 진행률이나 "완료" → 남은 양 → 멈춘 까닭(빨간 글씨).
 */
public record MachineInfo(List<Row> rows) {
    private static final String KEY = "jade." + FarmersElation.MOD_ID + ".";
    public static final String EMPTY_KEY = KEY + "empty";
    public static final String DONE_KEY = KEY + "done";
    public static final String PROGRESS_KEY = KEY + "progress";
    public static final String PROGRESS_STEPS_KEY = KEY + "progress_steps";
    public static final String GAUGE_KEY = KEY + "gauge";

    public static final StreamCodec<RegistryFriendlyByteBuf, MachineInfo> STREAM_CODEC =
            Row.STREAM_CODEC.apply(ByteBufCodecs.list()).map(MachineInfo::new, MachineInfo::rows);

    /**
     * 한 줄. 화살표가 있으면 [재료들] → [결과], 없으면 아이템 그림들 뒤에 글.
     *
     * @param arrow 화살표가 찬 정도(%). 화살표가 없는 줄이면 {@link #NO_ARROW}
     */
    public record Row(List<ItemStack> items, ItemStack output, int arrow, Component text) {
        public static final int NO_ARROW = -1;

        static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_LIST_STREAM_CODEC, Row::items,
                ItemStack.OPTIONAL_STREAM_CODEC, Row::output,
                ByteBufCodecs.VAR_INT, Row::arrow,
                ComponentSerialization.STREAM_CODEC, Row::text,
                Row::new);

        private static Row text(Component text) {
            return new Row(List.of(), ItemStack.EMPTY, NO_ARROW, text);
        }
    }

    /** 남은 양에 붙는 이름. 번역 키는 jade.farmerselation.label.이름. */
    public enum Label {
        WATER, OIL, ICE, FUEL, BOTTLES, WINE, CORKS, YEAST, SUGAR, HONEY, SLOTS;

        public String key() {
            return KEY + "label." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** 숫자 두 개로 나타낼 수 없는 줄. 번역 키는 jade.farmerselation.detail.이름. */
    public enum Detail {
        FIRE, CUTTER, GRADE, NEXT_GRADE, COMPOST;

        public String key() {
            return KEY + "detail." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** 든 것이 있는데 멈춰 있는 까닭. 번역 키는 jade.farmerselation.stopped.이름. */
    public enum Stopped {
        NO_HEAT, NO_CAMPFIRE, NO_FUEL, UNLIT, NO_WATER, NO_OIL, NO_ICE, NO_STARTER, NO_COAGULANT, NO_SUGAR, FEW_FRUITS,
        NO_CONTAINER, NO_GLASS_BOTTLE, NO_WINE_BOTTLE, NO_AGED_WINE, NO_CORK, RAIN, REDSTONE;

        public String key() {
            return KEY + "stopped." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final class Builder {
        private final List<Row> contents = new ArrayList<>();
        private final List<Component> progress = new ArrayList<>();
        private final List<Component> details = new ArrayList<>();
        private final List<Component> stopped = new ArrayList<>();
        private boolean empty = true;

        /**
         * 재료를 넣으면 결과가 나오는 장비: [재료들] → [다 된 것]. 오른쪽에는 지금 꺼낼 수 있는 것만 둔다.
         *
         * @param working 지금 재료로 할 일이 있는지. 있으면 진행률을, 없고 다 된 것만 있으면 "완료"를 보인다.
         */
        public Builder process(List<ItemStack> inputs, ItemStack output, float ratio, boolean working) {
            return process(inputs, output, ratio, working, Component.translatable(PROGRESS_KEY, percent(ratio)));
        }

        /** 손으로 여러 번 돌리거나 치는 장비: 진행률에 횟수가 붙는다. 할 일이 없으면 required는 0. */
        public Builder steps(List<ItemStack> inputs, ItemStack output, int done, int required) {
            float ratio = required <= 0 ? 0.0F : done / (float) required;
            return process(inputs, output, ratio, required > 0,
                    Component.translatable(PROGRESS_STEPS_KEY, percent(ratio), done, required));
        }

        private Builder process(List<ItemStack> inputs, ItemStack output, float ratio, boolean working, Component line) {
            List<ItemStack> held = inputs.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
            if (held.isEmpty() && output.isEmpty() && !working) {
                return this;
            }
            contents.add(new Row(held, output.copy(), working ? percent(ratio) : 0, Component.empty()));
            if (working) {
                progress.add(line);
            } else if (!output.isEmpty()) {
                progress.add(done());
            }
            return this;
        }

        /** 칸마다 따로 익는 장비의 한 칸: [그림] 이름 · 45% 또는 "완료". 빈 칸은 건너뛴다. */
        public Builder slot(ItemStack stack, boolean done, float ratio) {
            return line(stack, done ? done() : Component.literal(percent(ratio) + "%"));
        }

        /** 한 가지를 담아 두는 블록: [그림] 이름 · 12/64. */
        public Builder stored(ItemStack stack, int count, int max) {
            return line(stack, Component.literal(count + "/" + max));
        }

        /** 호퍼가 쓰고 남긴 빈 병·양동이. 없으면 보이지 않는다. */
        public Builder leftover(ItemStack stack, int max) {
            return stored(stack, stack.getCount(), max);
        }

        /** 한 가지가 든 블록: [그림] 이름. */
        public Builder held(ItemStack stack) {
            return line(stack, Component.empty());
        }

        private Builder line(ItemStack stack, Component state) {
            if (!stack.isEmpty()) {
                var text = Component.empty().append(stack.getHoverName());
                contents.add(new Row(List.of(stack.copyWithCount(1)), ItemStack.EMPTY, Row.NO_ARROW,
                        state.getString().isEmpty() ? text : text.append(" · ").append(state)));
            }
            return this;
        }

        /** 여러 가지를 담아 두는 블록: 그림 한 줄과 찬 칸 수. */
        public Builder shelf(List<ItemStack> stacks, int slots) {
            List<ItemStack> held = stacks.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
            if (!held.isEmpty()) {
                contents.add(new Row(held, ItemStack.EMPTY, Row.NO_ARROW, Component.empty()));
            }
            return gauge(Label.SLOTS, held.size(), slots);
        }

        /** 진행률 줄에 들어갈 다른 글 (숙성통의 다음 등급까지 등). */
        public Builder progress(Component line) {
            progress.add(line);
            return this;
        }

        /** 남은 양: "물: 3/8". 비어 있어도 보인다. */
        public Builder gauge(Label label, int amount, int max) {
            details.add(Component.translatable(GAUGE_KEY, Component.translatable(label.key()), amount, max));
            return this;
        }

        public Builder detail(Detail detail, Object... args) {
            details.add(Component.translatable(detail.key(), args));
            return this;
        }

        public Builder stoppedIf(boolean condition, Stopped why) {
            if (condition) {
                stopped.add(Component.translatable(why.key()).withStyle(ChatFormatting.RED));
            }
            return this;
        }

        /** 그림으로 보일 것은 없지만 비어 있지는 않다 ("비어 있음"을 쓰지 않는다). */
        public Builder notEmptyIf(boolean condition) {
            empty &= !condition;
            return this;
        }

        public MachineInfo build() {
            List<Row> rows = new ArrayList<>(contents);
            if (rows.isEmpty() && empty) {
                rows.add(Row.text(Component.translatable(EMPTY_KEY).withStyle(ChatFormatting.GRAY)));
            }
            progress.forEach(line -> rows.add(Row.text(line)));
            details.forEach(line -> rows.add(Row.text(line)));
            stopped.forEach(line -> rows.add(Row.text(line)));
            return new MachineInfo(List.copyOf(rows));
        }

        private static Component done() {
            return Component.translatable(DONE_KEY).withStyle(ChatFormatting.GREEN);
        }

        /** 다 되기 전에는 100%로 올려 보이지 않는다. */
        private static int percent(float ratio) {
            return Math.clamp((int) (ratio * 100.0F), 0, 100);
        }
    }
}
