package me.moonscenty.farmerselation.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.MortarBlockEntity;
import me.moonscenty.farmerselation.block.entity.WineRackBlockEntity;
import me.moonscenty.farmerselation.item.GrapeDrinkItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 안정성: 여러 사람이 같은 장비를 같이 쓸 때 (설계 문서 T-19), 저장된 값이나 레시피가 잘못됐을 때 (T-20).
 * 장비와 레시피는 등록 목록에서 찾으므로, 새로 더한 것도 저절로 검사된다.
 */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StabilityGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    /** 부은 것이 음료·우유로 바뀌거나 넣자마자 쓰이는 장비: 같은 아이템 수로 셀 수 없다. 늘지 않는지만 본다. */
    private static final Set<String> TRANSFORMING = Set.of("fermentation_vat", "oak_aging_barrel", "butter_churn",
            "cheese_station", "compost_bin");
    /** 포도 종류를 이름으로 저장하는 장비. */
    private static final Set<String> GRAPE_HOLDERS = Set.of("oak_aging_barrel", "bottling_station", "grape_basket");
    private static final Set<String> REQUIRED = Set.of("ingredient", "ingredients", "fruit", "cutter", "result", "coagulant", "bottle", "cork", "grade");
    private static final Map<String, List<String>> NUMBERS = Map.of(
            "kneading", List.of("kneads"), "pressing", List.of("turns"), "grinding", List.of("pounds"),
            "pasta_making", List.of("cranks"), "frying", List.of("processing_time", "oil"),
            "churning", List.of("churns"), "bottling", List.of("servings"), "chilling", List.of("processing_time", "ice"));

    private StabilityGameTests() {
    }

    private static void check(GameTestHelper helper, List<String> problems) {
        helper.assertTrue(problems.isEmpty(), problems.size() + "가지: " + String.join(" / ", problems));
        helper.succeed();
    }

    private static int dropped(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(1)).stream()
                .map(ItemEntity::getItem).filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static void clear(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.AIR);
        helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(1)).forEach(ItemEntity::discard);
    }

    /** 두 사람이 같은 틱에 번갈아 넣고 꺼내다가 한 사람이 부순다. 재료가 늘지도 사라지지도 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void twoPlayersShareEveryMachine(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        int checked = 0;
        for (Block block : Equipment.blocks()) {
            helper.setBlock(POS, block);
            IItemHandler handler = Equipment.top(helper.getLevel(), helper.absolutePos(POS));
            ItemStack input = handler == null ? ItemStack.EMPTY : Equipment.accepted(handler);
            if (input.isEmpty()) {
                clear(helper);
                continue;
            }
            checked++;
            Item item = input.getItem();
            Player one = helper.makeMockPlayer(GameType.SURVIVAL);
            Player two = helper.makeMockPlayer(GameType.SURVIVAL);
            one.setItemInHand(InteractionHand.MAIN_HAND, input.copyWithCount(Math.min(5, input.getMaxStackSize())));
            two.setItemInHand(InteractionHand.MAIN_HAND, input.copyWithCount(Math.min(5, input.getMaxStackSize())));
            int before = one.getInventory().countItem(item) + two.getInventory().countItem(item);
            for (int i = 0; i < 4; i++) {
                helper.useBlock(POS, one);
                helper.useBlock(POS, two);
                if (i == 1) {
                    one.setShiftKeyDown(true);
                    ItemStack held = one.getMainHandItem();
                    one.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    helper.useBlock(POS, one);
                    helper.useBlock(POS, two);
                    one.setShiftKeyDown(false);
                    if (one.getMainHandItem().isEmpty()) {
                        one.setItemInHand(InteractionHand.MAIN_HAND, held);
                    } else {
                        one.getInventory().add(held);
                    }
                }
            }
            helper.getLevel().destroyBlock(helper.absolutePos(POS), false);
            helper.useBlock(POS, two); // 부서진 자리를 늦게 누른다
            int after = one.getInventory().countItem(item) + two.getInventory().countItem(item) + dropped(helper, item);
            boolean transforming = TRANSFORMING.contains(Equipment.name(block));
            if (transforming ? after > before : after != before) {
                problems.add(Equipment.name(block) + " " + item + " " + before + " → " + after);
            }
            clear(helper);
        }
        helper.assertTrue(checked >= 20, "검사한 장비 수: " + checked);
        check(helper, problems);
    }

    /** 병 하나를 두 사람이 같이 꺼내면 한 사람만 갖는다. 절구를 둘이 나눠 빻아도 결과는 한 번만 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void onlyOnePlayerGetsTheResult(GameTestHelper helper) {
        Player one = helper.makeMockPlayer(GameType.SURVIVAL);
        Player two = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.setBlock(POS, ModBlocks.WINE_RACK.get());
        WineRackBlockEntity rack = helper.getBlockEntity(POS);
        rack.insert(GrapeDrinkItem.of(ModItems.BOTTLED_WINE.get(), ModItems.RED_GRAPE.get()), 0);
        for (int slot = 0; slot < WineRackBlockEntity.SLOTS; slot++) {
            one.getInventory().add(rack.take(slot));
            two.getInventory().add(rack.take(slot));
        }
        helper.assertTrue(one.getInventory().countItem(ModItems.BOTTLED_WINE.get())
                + two.getInventory().countItem(ModItems.BOTTLED_WINE.get()) == 1, "와인은 한 병");

        helper.setBlock(POS, ModBlocks.MORTAR.get());
        MortarBlockEntity mortar = helper.getBlockEntity(POS);
        mortar.insert(new ItemStack(ModItems.CHILI_PEPPER.get()));
        for (int i = 0; i < 4; i++) {
            helper.useBlock(POS, one);
            helper.useBlock(POS, two);
        }
        helper.assertTrue(one.getInventory().countItem(ModItems.CHILI_POWDER.get())
                + two.getInventory().countItem(ModItems.CHILI_POWDER.get()) == 2, "고추 하나에 고춧가루 둘");
        helper.succeed();
    }

    /** 모든 장비: 저장된 값이 빠지거나 깨져도 불러오기·틱·사용·저장·부수기가 예외를 내지 않는다. */
    @GameTest(template = "empty_5x4x5")
    public static void brokenSavesDoNotCrash(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        HolderLookup.Provider registries = level.registryAccess();
        BlockPos pos = helper.absolutePos(POS);
        for (Block block : Equipment.blocks()) {
            helper.setBlock(POS, block);
            IItemHandler handler = Equipment.top(level, pos);
            if (handler != null) {
                Equipment.fill(handler);
            }
            useDrinksAndSaplings(helper);
            CompoundTag saved = level.getBlockEntity(pos).saveWithFullMetadata(registries);
            if (GRAPE_HOLDERS.contains(Equipment.name(block)) && !saved.contains("grape")) {
                problems.add(Equipment.name(block) + ": 포도를 담지 못해 검사가 비었다");
            }
            clear(helper);
            for (Breakage breakage : Breakage.values()) {
                try {
                    helper.setBlock(POS, block);
                    use(helper, breakage.apply(saved));
                } catch (Exception e) {
                    problems.add(Equipment.name(block) + " " + breakage + ": " + e);
                }
                try {
                    clear(helper);
                } catch (Exception e) {
                    level.removeBlockEntity(pos);
                    clear(helper);
                }
            }
        }
        check(helper, problems);
    }

    /** 호퍼로 넣을 수 없는 것(포도 종류가 붙는 술, 묘목)을 손으로 넣어 본다. 장비가 받는 것만 들어간다. */
    private static void useDrinksAndSaplings(GameTestHelper helper) {
        for (Item item : List.of(ModItems.RED_GRAPE.get(), ModItems.EMPTY_WINE_BOTTLE.get(), ModItems.YOUNG_WINE.get(), ModItems.AGED_WINE.get(),
                ModItems.BOTTLED_WINE.get(), Items.OAK_SAPLING)) {
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack stack = item instanceof GrapeDrinkItem
                    ? GrapeDrinkItem.of(item, ModItems.RED_GRAPE.get()) : new ItemStack(item);
            helper.getLevel().getBlockState(helper.absolutePos(POS)).useItemOn(stack, helper.getLevel(), player,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(POS)),
                            Direction.UP, helper.absolutePos(POS), false));
        }
    }

    /** 월드를 불러올 때처럼 저장값에서 되살려 쓰고 부순다. */
    private static void use(GameTestHelper helper, CompoundTag tag) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        BlockState state = level.getBlockState(pos);
        BlockEntity loaded = BlockEntity.loadStatic(pos, state, tag, level.registryAccess());
        if (loaded == null) {
            throw new IllegalStateException("불러오지 못해 블록 엔티티가 통째로 사라진다");
        }
        level.setBlockEntity(loaded);
        tick(level, pos, 40);
        loaded.getUpdateTag(level.registryAccess());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.DIRT));
        helper.useBlock(POS, player);
        if (level.getBlockEntity(pos) != null) {
            level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
        }
        level.destroyBlock(pos, false);
    }

    @SuppressWarnings("unchecked")
    private static void tick(ServerLevel level, BlockPos pos, int times) {
        for (int i = 0; i < times; i++) {
            BlockState state = level.getBlockState(pos);
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity == null) {
                return;
            }
            var ticker = (BlockEntityTicker<BlockEntity>) state.getTicker(level, entity.getType());
            if (ticker == null) {
                return;
            }
            ticker.tick(level, pos, state, entity);
        }
    }

    private enum Breakage {
        /** 값이 하나도 없다. */
        MISSING,
        /** 숫자가 음수다. */
        NEGATIVE,
        /** 숫자가 있을 수 있는 값보다 크다. */
        TOO_LARGE,
        /** 이름이 아이템이 될 수 없는 글자다. */
        BAD_NAME,
        /** 지워진 모드의 아이템이다. */
        UNKNOWN_ITEM,
        /** 칸 수가 지금보다 적던 옛 버전의 저장값이다. */
        FEWER_SLOTS,
        /** 칸 수가 지금보다 많다. */
        MORE_SLOTS;

        private CompoundTag apply(CompoundTag saved) {
            CompoundTag tag = new CompoundTag();
            for (String key : saved.getAllKeys()) {
                if (Set.of("id", "x", "y", "z").contains(key)) {
                    tag.put(key, saved.get(key).copy());
                } else if (this != MISSING) {
                    tag.put(key, breakTag(key, saved.get(key)));
                }
            }
            return tag;
        }

        private Tag breakTag(String key, Tag value) {
            return switch (value) {
                case CompoundTag compound -> {
                    CompoundTag broken = new CompoundTag();
                    compound.getAllKeys().forEach(k -> broken.put(k, breakTag(k, compound.get(k))));
                    yield broken;
                }
                case ListTag list -> {
                    ListTag broken = new ListTag();
                    list.forEach(element -> broken.add(breakTag(key, element)));
                    yield broken;
                }
                case IntTag number when key.equals("Size") -> switch (this) {
                    case FEWER_SLOTS, NEGATIVE -> IntTag.valueOf(0);
                    case MORE_SLOTS, TOO_LARGE -> IntTag.valueOf(number.getAsInt() + 10);
                    default -> number.copy();
                };
                case IntTag number when this == NEGATIVE -> IntTag.valueOf(-5);
                case IntTag number when this == TOO_LARGE -> IntTag.valueOf(1000);
                case LongTag number when this == NEGATIVE -> LongTag.valueOf(-5);
                case LongTag number when this == TOO_LARGE -> LongTag.valueOf(Long.MAX_VALUE);
                case IntArrayTag array when this == FEWER_SLOTS -> new IntArrayTag(new int[0]);
                case IntArrayTag array when this == MORE_SLOTS -> new IntArrayTag(new int[100]);
                case StringTag text when this == BAD_NAME -> StringTag.valueOf("이름이 아니다!");
                case StringTag text when this == UNKNOWN_ITEM -> StringTag.valueOf("removed_mod:gone");
                default -> value.copy();
            };
        }
    }

    /** 이 모드 레시피를 종류마다 하나씩 망가뜨린다. 예외 없이 오류로 돌려줘야, 게임이 그 레시피만 건너뛴다. */
    @GameTest(template = "empty_5x4x5")
    public static void brokenRecipesAreRejected(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        DynamicOps<JsonElement> ops = helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        Map<String, Recipe<?>> samples = new java.util.TreeMap<>();
        for (RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes()) {
            var serializer = BuiltInRegistries.RECIPE_SERIALIZER.getKey(holder.value().getSerializer());
            if (serializer.getNamespace().equals(FarmersElation.MOD_ID) && !serializer.getPath().startsWith("crafting")) {
                samples.putIfAbsent(serializer.getPath(), holder.value());
            }
        }
        helper.assertTrue(samples.size() >= 24, "레시피 종류: " + samples.keySet());
        samples.forEach((type, recipe) -> {
            JsonObject good = Recipe.CODEC.encodeStart(ops, recipe).getOrThrow().getAsJsonObject();
            reject(problems, ops, type + " 그대로", good, false);
            for (String field : good.keySet()) {
                if (REQUIRED.contains(field)) {
                    JsonObject missing = good.deepCopy();
                    missing.remove(field);
                    reject(problems, ops, type + " " + field + " 없음", missing, true);
                }
            }
            for (String field : List.of("ingredient", "fruit")) {
                if (good.has(field)) {
                    JsonObject unknown = good.deepCopy();
                    JsonObject item = new JsonObject();
                    item.addProperty("item", "removed_mod:gone");
                    unknown.add(field, item);
                    reject(problems, ops, type + " " + field + " 모르는 아이템", unknown, true);
                }
            }
            if (good.has("ingredients")) {
                JsonObject empty = good.deepCopy();
                empty.add("ingredients", new JsonArray());
                reject(problems, ops, type + " 빈 ingredients", empty, true);
            }
            if (good.has("result")) {
                JsonObject result = good.deepCopy();
                JsonObject gone = new JsonObject();
                gone.addProperty("id", "removed_mod:gone");
                result.add("result", gone);
                reject(problems, ops, type + " result 모르는 아이템", result, true);
            }
            for (String field : type.equals("baking") ? List.<String>of() : NUMBERS.getOrDefault(type, List.of("processing_time"))) {
                for (JsonPrimitive value : List.of(new JsonPrimitive(0), new JsonPrimitive(-1), new JsonPrimitive("x"))) {
                    JsonObject number = good.deepCopy();
                    number.add(field, value);
                    reject(problems, ops, type + " " + field + "=" + value, number, true);
                }
            }
        });
        check(helper, problems);
    }

    private static void reject(List<String> problems, DynamicOps<JsonElement> ops, String name, JsonObject json, boolean bad) {
        try {
            if (Recipe.CODEC.parse(ops, json).isError() != bad) {
                problems.add(name + (bad ? ": 받아들인다" : ": 거부한다"));
            }
        } catch (Exception e) {
            problems.add(name + ": " + e);
        }
    }

    /** 일하는 중에 데이터팩이 바뀌어 레시피가 모두 사라져도 멈추기만 한다. 재료는 남고, 부수면 그대로 나온다. */
    @GameTest(template = "empty_5x4x5")
    public static void machinesSurviveRecipeReload(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        ServerLevel level = helper.getLevel();
        RecipeManager manager = level.getRecipeManager();
        List<RecipeHolder<?>> all = List.copyOf(manager.getRecipes());
        BlockPos pos = helper.absolutePos(POS);
        for (Block block : Equipment.blocks()) {
            helper.setBlock(POS, block);
            IItemHandler handler = Equipment.top(level, pos);
            ItemStack input = handler == null ? ItemStack.EMPTY : Equipment.accepted(handler);
            if (!input.isEmpty()) {
                Equipment.insert(handler, input.copy(), false);
            }
            tick(level, pos, 5);
            // 한 틱 안에서 바꿨다가 되돌리므로 다른 테스트는 바뀐 레시피를 보지 못한다.
            try {
                manager.replaceRecipes(List.of());
                tick(level, pos, 40);
                Player player = helper.makeMockPlayer(GameType.SURVIVAL);
                helper.useBlock(POS, player);
                level.destroyBlock(pos, false);
                int left = dropped(helper, input.getItem()) + player.getInventory().countItem(input.getItem());
                if (!input.isEmpty() && !TRANSFORMING.contains(Equipment.name(block)) && left != 1) {
                    problems.add(Equipment.name(block) + " " + input.getItem() + " 1 → " + left);
                }
            } catch (Exception e) {
                problems.add(Equipment.name(block) + ": " + e);
            } finally {
                manager.replaceRecipes(all);
            }
            clear(helper);
        }
        helper.assertTrue(manager.getRecipes().size() == all.size(), "레시피를 되돌린다");
        check(helper, problems);
    }
}
