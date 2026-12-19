package me.moonscenty.farmerselation.gametest;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.buffer.Unpooled;
import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.AgingBarrelBlockEntity;
import me.moonscenty.farmerselation.block.entity.BakingOvenBlockEntity;
import me.moonscenty.farmerselation.block.entity.FermentationVatBlockEntity;
import me.moonscenty.farmerselation.block.entity.GrillBlockEntity;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import me.moonscenty.farmerselation.compat.info.MachineInfo;
import me.moonscenty.farmerselation.compat.info.MachineInfos;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 정보 창(Jade)의 내용: 장비마다 형식과 줄 순서가 같은지. 화면에 그리는 쪽은 클라이언트라 여기서 보지 못한다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MachineInfoGameTests {
    private static final BlockPos POS = new BlockPos(2, 2, 2);

    private MachineInfoGameTests() {
    }

    private static List<Block> modBlocks() {
        return BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(FarmersElation.MOD_ID)).toList();
    }

    private static MachineInfo info(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(POS);
        var state = helper.getLevel().getBlockState(at);
        var entry = MachineInfos.ALL.stream().filter(e -> e.blockClass().isInstance(state.getBlock())).findFirst().orElseThrow();
        return entry.describe(helper.getLevel(), at, state, helper.getLevel().getBlockEntity(at));
    }

    private static String key(Component text) {
        return text.getContents() instanceof TranslatableContents t ? t.getKey() : "";
    }

    private static List<String> keys(MachineInfo info) {
        return info.rows().stream().map(row -> key(row.text())).filter(key -> !key.isEmpty()).toList();
    }

    /** 줄 종류의 차례: 내용물 0, 진행률·완료 1, 남은 양 2, 멈춘 까닭 3. */
    private static int order(MachineInfo.Row row) {
        String key = key(row.text());
        if (!row.items().isEmpty() || row.arrow() != MachineInfo.Row.NO_ARROW || key.equals(MachineInfo.EMPTY_KEY)) {
            return 0;
        }
        if (key.contains(".stopped.")) {
            return 3;
        }
        return key.equals(MachineInfo.GAUGE_KEY) || key.contains(".detail.") && !key.equals(MachineInfo.Detail.NEXT_GRADE.key()) ? 2 : 1;
    }

    /** 빈 장비는 모두 "비어 있음"으로 시작하고, 재료를 넣으면 그림이 먼저 나온다. 줄 순서는 늘 같고 보냈다 받아도 그대로다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyMachineUsesTheSameLayout(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        for (MachineInfos.Entry entry : MachineInfos.ALL) {
            for (Block block : modBlocks().stream().filter(entry.blockClass()::isInstance).toList()) {
                helper.setBlock(POS, Blocks.AIR);
                helper.setBlock(POS, block);
                MachineInfo empty = info(helper);
                if (!keys(empty).getFirst().equals(MachineInfo.EMPTY_KEY) || keys(empty).stream().anyMatch(k -> k.contains(".stopped."))) {
                    problems.add(entry.id() + " 빔: " + keys(empty));
                }
                IItemHandler handler = Equipment.top(helper.getLevel(), helper.absolutePos(POS));
                boolean filled = handler != null && !Equipment.accepted(handler).isEmpty();
                if (filled) {
                    Equipment.fill(handler);
                }
                MachineInfo full = info(helper);
                if (filled && (full.rows().getFirst().items().isEmpty() && full.rows().getFirst().output().isEmpty()
                        && !entry.id().equals("compost_bin") || keys(full).contains(MachineInfo.EMPTY_KEY))) {
                    problems.add(entry.id() + " 채움: " + full.rows());
                }
                // Jade의 내용물 표시를 껐으니, 칸에 든 것은 하나도 빠짐없이 우리 정보에 있어야 한다 (연료는 남은 양으로 보인다).
                IItemHandler all = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(POS), null);
                for (int slot = 0; all != null && slot < all.getSlots(); slot++) {
                    ItemStack held = all.getStackInSlot(slot);
                    boolean fuel = (entry.id().equals("grill") || entry.id().equals("baking_oven")) && held.getBurnTime(null) > 0;
                    if (!held.isEmpty() && !fuel && full.rows().stream().noneMatch(row -> row.output().is(held.getItem())
                            || row.items().stream().anyMatch(stack -> stack.is(held.getItem())))) {
                        problems.add(entry.id() + " 안 보이는 것: " + held);
                    }
                }
                for (MachineInfo info : List.of(empty, full)) {
                    List<Integer> order = info.rows().stream().map(MachineInfoGameTests::order).toList();
                    if (!order.equals(order.stream().sorted().toList())) {
                        problems.add(entry.id() + " 순서: " + keys(info));
                    }
                    var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
                    MachineInfo.STREAM_CODEC.encode(buffer, info);
                    if (!keys(MachineInfo.STREAM_CODEC.decode(buffer)).equals(keys(info)) || buffer.isReadable()) {
                        problems.add(entry.id() + " 보내기");
                    }
                }
            }
        }
        helper.setBlock(POS, Blocks.AIR);
        helper.assertTrue(problems.isEmpty(), String.join(" / ", problems));
        helper.succeed();
    }

    /** 호퍼와 이어지는 블록은 모두 목록에 있다. 빠지면 Jade가 제 방식으로 내용물을 그려 모양이 달라진다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyInventoryBlockIsListed(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (Block block : modBlocks()) {
            helper.setBlock(POS, block);
            BlockPos at = helper.absolutePos(POS);
            boolean inventory = Stream.of(null, Direction.UP, Direction.DOWN)
                    .map(side -> helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, at, side)).anyMatch(Objects::nonNull);
            if (inventory && MachineInfos.ALL.stream().noneMatch(entry -> entry.blockClass().isInstance(block))) {
                missing.add(Equipment.name(block));
            }
        }
        helper.setBlock(POS, Blocks.AIR);
        helper.assertTrue(missing.isEmpty(), "정보 창에 없는 블록: " + missing);
        helper.succeed();
    }

    /** 쓰는 글과 설정 항목 이름이 영어·한국어에 다 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void everyTextIsTranslated(GameTestHelper helper) throws Exception {
        List<String> keys = new ArrayList<>(List.of(MachineInfo.EMPTY_KEY, MachineInfo.DONE_KEY, MachineInfo.PROGRESS_KEY,
                MachineInfo.PROGRESS_STEPS_KEY, MachineInfo.GAUGE_KEY, "config.jade.plugin_farmerselation.sapling_pot",
                "config.jade.plugin_farmerselation.crop_growth"));
        Stream.of(MachineInfo.Label.values()).map(MachineInfo.Label::key).forEach(keys::add);
        Stream.of(MachineInfo.Detail.values()).map(MachineInfo.Detail::key).forEach(keys::add);
        Stream.of(MachineInfo.Stopped.values()).map(MachineInfo.Stopped::key).forEach(keys::add);
        MachineInfos.ALL.forEach(entry -> keys.add("config.jade.plugin_farmerselation." + entry.id()));
        for (String lang : List.of("en_us", "ko_kr")) {
            try (var in = FarmersElation.class.getResourceAsStream("/assets/farmerselation/lang/" + lang + ".json")) {
                JsonObject texts = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                List<String> missing = keys.stream().filter(key -> !texts.has(key)).toList();
                helper.assertTrue(missing.isEmpty(), lang + "에 없는 글: " + missing);
            }
        }
        helper.succeed();
    }

    /** 멈춘 까닭은 든 것이 있을 때만, 같은 말로 나온다. 다 된 것만 남으면 "완료"다. */
    @GameTest(template = "empty_5x4x5")
    public static void stoppedMachinesSayWhy(GameTestHelper helper) {
        helper.setBlock(POS, ModBlocks.GRILL.get());
        GrillBlockEntity grill = helper.getBlockEntity(POS);
        grill.place(new ItemStack(Items.BEEF));
        helper.assertTrue(keys(info(helper)).getLast().equals(MachineInfo.Stopped.NO_FUEL.key()), "석쇠: " + keys(info(helper)));

        helper.setBlock(POS, ModBlocks.BAKING_OVEN.get());
        BakingOvenBlockEntity oven = helper.getBlockEntity(POS);
        oven.setItem(BakingOvenBlockEntity.INPUT, new ItemStack(Items.POTATO));
        helper.assertTrue(keys(info(helper)).getLast().equals(MachineInfo.Stopped.NO_FUEL.key()), "화덕: " + keys(info(helper)));
        oven.setItem(BakingOvenBlockEntity.INPUT, ItemStack.EMPTY);
        oven.setItem(BakingOvenBlockEntity.RESULT, new ItemStack(Items.BAKED_POTATO));
        helper.assertTrue(keys(info(helper)).getFirst().equals(MachineInfo.DONE_KEY), "화덕 완료: " + keys(info(helper)));

        helper.setBlock(POS, ModBlocks.FERMENTATION_VAT.get());
        FermentationVatBlockEntity vat = helper.getBlockEntity(POS);
        vat.pour(new ItemStack(ModItems.BEER.get()));
        MachineInfo beer = info(helper);
        helper.assertTrue(beer.rows().getFirst().output().is(ModItems.BEER.get()) && keys(beer).getFirst().equals(MachineInfo.DONE_KEY),
                "다 된 맥주는 결과 자리에: " + beer.rows());

        helper.setBlock(POS, ModBlocks.OAK_AGING_BARREL.get());
        AgingBarrelBlockEntity barrel = helper.getBlockEntity(POS);
        ItemStack young = new ItemStack(ModItems.YOUNG_WINE.get());
        young.set(ModDataComponents.GRAPE.get(), ModItems.RED_GRAPE.get());
        helper.assertTrue(barrel.canPour(young), "숙성통이 미숙성 와인을 받아야 한다");
        barrel.pour(young);
        helper.assertTrue(info(helper).rows().getFirst().items().getFirst().is(ModItems.YOUNG_WINE.get())
                && keys(info(helper)).equals(List.of(MachineInfo.Detail.NEXT_GRADE.key(), MachineInfo.Detail.GRADE.key(), MachineInfo.GAUGE_KEY)),
                "숙성통: " + info(helper).rows());

        helper.setBlock(POS, ModBlocks.MORTAR.get());
        MortarBlockEntity mortar = helper.getBlockEntity(POS);
        helper.assertTrue(keys(info(helper)).equals(List.of(MachineInfo.EMPTY_KEY)), "빈 절구: " + keys(info(helper)));
        Equipment.fill(Equipment.top(helper.getLevel(), helper.absolutePos(POS)));
        helper.assertTrue(!mortar.getInput().isEmpty() && keys(info(helper)).equals(List.of(MachineInfo.PROGRESS_STEPS_KEY)),
                "절구: " + keys(info(helper)));
        helper.succeed();
    }
}
