package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.FourStageCropBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.item.SickleItem;
import me.moonscenty.farmerselation.registry.ModBlocks;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 낫: 둘레의 다 자란 작물만 거두고 다시 심는다. 수확물 2배 확률, 효율로 넓어지는 범위, 내구도. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SickleGameTests {
    private static final int SOIL_Y = 1;
    private static final int CROP_Y = 2;
    private static final BlockPos CENTER = new BlockPos(2, CROP_Y, 2);

    private SickleGameTests() {
    }

    /** 5×5 밭 전체에 다 자란 밀. */
    private static void wheatField(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, SOIL_Y, z), Blocks.FARMLAND);
                helper.setBlock(new BlockPos(x, CROP_Y, z), ((CropBlock) Blocks.WHEAT).getStateForAge(CropBlock.MAX_AGE));
            }
        }
    }

    private static int age(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(CropBlock.AGE);
    }

    private static int dropped(GameTestHelper helper, Item item) {
        List<ItemEntity> drops = helper.getEntities(EntityType.ITEM, CENTER, 8.0);
        return drops.stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** 늘 같은 값을 내는 난수: 0이면 늘 2배, 0.99면 2배가 없다. */
    private static RandomSource fixed(float value) {
        return new LegacyRandomSource(0L) {
            @Override
            public float nextFloat() {
                return value;
            }
        };
    }

    private static ItemStack enchanted(GameTestHelper helper, Item sickle, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key, int level) {
        ItemStack stack = new ItemStack(sickle);
        stack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key), level);
        return stack;
    }

    /** 다 자란 밀을 누르면 둘레 3×3의 다 자란 밀만 거둬 다시 심는다. 덜 자란 밀과 바깥 칸은 그대로. 거둔 만큼 닳는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sickleHarvestsMatureCropsAroundAndReplants(GameTestHelper helper) {
        wheatField(helper);
        BlockPos young = CENTER.east();
        helper.setBlock(young, ((CropBlock) Blocks.WHEAT).getStateForAge(3));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.IRON_SICKLE.get()));
        helper.useBlock(CENTER, player);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = CENTER.offset(dx, 0, dz);
                if (!pos.equals(young)) {
                    helper.assertBlockPresent(Blocks.WHEAT, pos);
                    helper.assertTrue(age(helper, pos) == 0, "거두고 다시 심었다: " + pos);
                }
            }
        }
        helper.assertTrue(age(helper, young) == 3, "덜 자란 밀은 그대로");
        helper.assertTrue(age(helper, new BlockPos(0, CROP_Y, 0)) == CropBlock.MAX_AGE, "3×3 바깥은 그대로");
        int wheat = dropped(helper, Items.WHEAT);
        helper.assertTrue(wheat >= 8 && wheat <= 16, "밀 여덟 (2배면 더): " + wheat);
        helper.assertTrue(player.getMainHandItem().getDamageValue() == 8, "여덟 번 닳았다: " + player.getMainHandItem().getDamageValue());
        helper.succeed();
    }

    /** 2배가 나면 수확물(밀)만 두 배이고 씨앗은 늘지 않는다. 확률은 30%, 행운 레벨마다 10%씩 더. */
    @GameTest(template = "empty_5x4x5")
    public static void doubleHarvestDoublesProduceOnly(GameTestHelper helper) {
        helper.assertTrue(Math.abs(SickleItem.doubleChance(0) - 0.3F) < 1.0E-4F
                && Math.abs(SickleItem.doubleChance(3) - 0.6F) < 1.0E-4F, "30%, 행운 III이면 60%");
        ServerLevel level = helper.getLevel();
        BlockPos center = helper.absolutePos(CENTER);

        wheatField(helper);
        SickleItem.harvestArea(level, center, new ItemStack(ModItems.DIAMOND_SICKLE.get()), null, EquipmentSlot.MAINHAND, fixed(0.99F));
        helper.assertTrue(dropped(helper, Items.WHEAT) == 9, "2배가 없으면 밀 아홉: " + dropped(helper, Items.WHEAT));
        helper.getEntities(EntityType.ITEM, CENTER, 8.0).forEach(e -> e.discard());

        wheatField(helper);
        SickleItem.harvestArea(level, center, new ItemStack(ModItems.DIAMOND_SICKLE.get()), null, EquipmentSlot.MAINHAND, fixed(0.0F));
        helper.assertTrue(dropped(helper, Items.WHEAT) == 18, "늘 2배면 밀 열여덟: " + dropped(helper, Items.WHEAT));
        helper.succeed();
    }

    /** 효율 레벨마다 범위가 한 칸씩 넓어진다: 효율 I이면 5×5. */
    @GameTest(template = "empty_5x4x5")
    public static void efficiencyWidensSickleRange(GameTestHelper helper) {
        helper.assertTrue(SickleItem.radius(0) == 1 && SickleItem.radius(5) == 6, "3×3, 효율 V면 13×13");
        wheatField(helper);
        ItemStack sickle = enchanted(helper, ModItems.IRON_SICKLE.get(), Enchantments.EFFICIENCY, 1);
        int harvested = SickleItem.harvestArea(helper.getLevel(), helper.absolutePos(CENTER), sickle, null,
                EquipmentSlot.MAINHAND, helper.getLevel().random);
        helper.assertTrue(harvested == 25, "5×5 스물다섯: " + harvested);
        helper.assertTrue(age(helper, new BlockPos(0, CROP_Y, 0)) == 0 && age(helper, new BlockPos(4, CROP_Y, 4)) == 0,
                "구석까지 거뒀다");
        helper.succeed();
    }

    /** 낫이 부서지면 거기서 멈춘다 (남은 내구도 2면 두 칸만). */
    @GameTest(template = "empty_5x4x5")
    public static void sickleStopsWhenItBreaks(GameTestHelper helper) {
        wheatField(helper);
        ItemStack sickle = new ItemStack(ModItems.GOLDEN_SICKLE.get());
        sickle.setDamageValue(sickle.getMaxDamage() - 2);
        int harvested = SickleItem.harvestArea(helper.getLevel(), helper.absolutePos(CENTER), sickle, null,
                EquipmentSlot.MAINHAND, helper.getLevel().random);
        helper.assertTrue(harvested == 2 && sickle.isEmpty(), "두 칸 거두고 부서졌다: " + harvested);
        helper.succeed();
    }

    /** 감자(수확물이 곧 씨앗), 옥수수(2칸 작물), 네더 사마귀도 거둬 다시 심는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sickleHandlesPotatoCornAndNetherWart(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos potato = new BlockPos(0, CROP_Y, 0);
        BlockPos corn = new BlockPos(2, CROP_Y, 2);
        BlockPos wart = new BlockPos(4, CROP_Y, 4);
        helper.setBlock(potato.below(), Blocks.FARMLAND);
        helper.setBlock(potato, ((CropBlock) Blocks.POTATOES).getStateForAge(CropBlock.MAX_AGE));
        helper.setBlock(corn.below(), Blocks.FARMLAND);
        TallCropBlock cornBlock = ModBlocks.CORN_CROP.get();
        helper.setBlock(corn, cornBlock.defaultBlockState().setValue(TallCropBlock.AGE, TallCropBlock.MAX_AGE));
        helper.setBlock(corn.above(), cornBlock.defaultBlockState().setValue(TallCropBlock.AGE, TallCropBlock.MAX_AGE)
                .setValue(TallCropBlock.HALF, DoubleBlockHalf.UPPER));
        helper.setBlock(wart.below(), Blocks.SOUL_SAND);
        helper.setBlock(wart, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE));

        for (BlockPos pos : List.of(potato, corn.above(), wart)) {
            SickleItem.harvestArea(level, helper.absolutePos(pos), new ItemStack(ModItems.IRON_SICKLE.get()), null,
                    EquipmentSlot.MAINHAND, fixed(0.99F));
        }
        helper.assertTrue(helper.getBlockState(potato).is(Blocks.POTATOES) && age(helper, potato) == 0, "감자를 다시 심었다");
        helper.assertTrue(helper.getBlockState(corn).is(cornBlock) && helper.getBlockState(corn).getValue(TallCropBlock.AGE) == 0,
                "옥수수 아랫칸을 다시 심었다 (윗칸을 눌러도)");
        helper.assertBlockPresent(Blocks.AIR, corn.above());
        helper.assertTrue(helper.getBlockState(wart).is(Blocks.NETHER_WART)
                && helper.getBlockState(wart).getValue(NetherWartBlock.AGE) == 0, "네더 사마귀를 다시 심었다");
        helper.assertTrue(dropped(helper, ModItems.CORN.get()) > 0, "옥수수가 나왔다");
        helper.succeed();
    }

    private static List<FourStageCropBlock> desertCrops() {
        return List.of(ModBlocks.DATE_CROP.get(), ModBlocks.DRAGON_FRUIT_CROP.get(), ModBlocks.FIG_CROP.get(), ModBlocks.ALOE_CROP.get());
    }

    /** {@link #desertCrops()}와 같은 차례의 수확물. */
    private static List<Item> desertProducts() {
        return List.of(ModItems.DATE.get(), ModItems.DRAGON_FRUIT.get(), ModItems.FIG.get(), ModItems.ALOE.get());
    }

    /** 모래에 심은 사막 작물 넷도 밀처럼 3×3을 한꺼번에 거둬 모래 위에 다시 심는다. 덜 자란 것과 바깥은 그대로, 거둔 만큼 닳는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sickleHarvestsDesertCropsOnSand(GameTestHelper helper) {
        for (int i = 0; i < 4; i++) {
            FourStageCropBlock crop = desertCrops().get(i);
            Item product = desertProducts().get(i);
            BlockPos young = CENTER.east();
            for (int x = 0; x < 5; x++) {
                for (int z = 0; z < 5; z++) {
                    helper.setBlock(new BlockPos(x, CROP_Y, z), Blocks.AIR);
                    helper.setBlock(new BlockPos(x, SOIL_Y, z), z < 2 ? Blocks.RED_SAND : Blocks.SAND);
                    helper.setBlock(new BlockPos(x, CROP_Y, z), crop.getStateForAge(FourStageCropBlock.MAX_AGE));
                }
            }
            helper.setBlock(young, crop.getStateForAge(FourStageCropBlock.MAX_AGE - 1));
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.IRON_SICKLE.get()));
            helper.useBlock(CENTER, player);

            for (int x = 0; x < 5; x++) {
                for (int z = 0; z < 5; z++) {
                    BlockPos pos = new BlockPos(x, CROP_Y, z);
                    boolean inside = Math.abs(x - 2) <= 1 && Math.abs(z - 2) <= 1;
                    int expected = pos.equals(young) ? FourStageCropBlock.MAX_AGE - 1 : inside ? 0 : FourStageCropBlock.MAX_AGE;
                    helper.assertBlockPresent(crop, pos);
                    helper.assertTrue(helper.getBlockState(pos).getValue(FourStageCropBlock.AGE) == expected,
                            crop + " " + pos + " 단계 " + expected + ": " + helper.getBlockState(pos));
                }
            }
            int count = dropped(helper, product);
            helper.assertTrue(count >= 8, product + " 여덟 이상: " + count);
            helper.assertTrue(player.getMainHandItem().getDamageValue() == 8, "여덟 번 닳았다: " + player.getMainHandItem().getDamageValue());
            helper.getEntities(EntityType.ITEM, CENTER, 8.0).forEach(e -> e.discard());
        }
        helper.succeed();
    }

    /** 사막 작물을 섞어 심은 모래밭도 한 번에 거두고, 칸마다 원래 있던 작물을 다시 심는다. */
    @GameTest(template = "empty_5x4x5")
    public static void sickleReplantsMixedDesertField(GameTestHelper helper) {
        List<FourStageCropBlock> crops = desertCrops();
        for (int i = 0; i < 9; i++) {
            BlockPos pos = new BlockPos(1 + i % 3, CROP_Y, 1 + i / 3);
            helper.setBlock(pos.below(), Blocks.SAND);
            helper.setBlock(pos, crops.get(i % 4).getStateForAge(FourStageCropBlock.MAX_AGE));
        }
        int harvested = SickleItem.harvestArea(helper.getLevel(), helper.absolutePos(CENTER), new ItemStack(ModItems.IRON_SICKLE.get()),
                null, EquipmentSlot.MAINHAND, fixed(0.99F));
        helper.assertTrue(harvested == 9, "아홉 포기: " + harvested);
        for (int i = 0; i < 9; i++) {
            BlockPos pos = new BlockPos(1 + i % 3, CROP_Y, 1 + i / 3);
            helper.assertBlockPresent(crops.get(i % 4), pos);
            helper.assertTrue(helper.getBlockState(pos).getValue(FourStageCropBlock.AGE) == 0, "다시 심었다: " + pos);
        }
        for (Item product : desertProducts()) {
            helper.assertTrue(dropped(helper, product) > 0, "수확물: " + product);
        }
        helper.succeed();
    }

    /** 제작법 (" MM/  M/ S "), 네더라이트 강화, 효율·행운·내구성을 붙일 수 있다. */
    @GameTest(template = "empty_5x4x5")
    public static void sickleRecipesAndEnchantments(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack e = ItemStack.EMPTY;
        ItemStack s = new ItemStack(Items.STICK);
        for (var pair : List.of(List.of(Items.IRON_INGOT, ModItems.IRON_SICKLE.get()),
                List.of(Items.GOLD_INGOT, ModItems.GOLDEN_SICKLE.get()), List.of(Items.DIAMOND, ModItems.DIAMOND_SICKLE.get()))) {
            ItemStack m = new ItemStack(pair.get(0));
            CraftingInput grid = CraftingInput.of(3, 3, List.of(e, m, m, e, e, m, e, s, e));
            ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(recipe -> recipe.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(pair.get(1)), "낫: " + result);
        }
        helper.assertTrue(level.getRecipeManager().byKey(FarmersElation.id("netherite_sickle_smithing")).isPresent(),
                "네더라이트 강화");
        ItemStack sickle = new ItemStack(ModItems.IRON_SICKLE.get());
        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (var key : List.of(Enchantments.EFFICIENCY, Enchantments.FORTUNE, Enchantments.UNBREAKING, Enchantments.MENDING)) {
            helper.assertTrue(enchantments.getOrThrow(key).value().isSupportedItem(sickle), "붙일 수 있다: " + key.location());
        }
        helper.assertTrue(enchantments.getOrThrow(Enchantments.EFFICIENCY).value().isPrimaryItem(sickle), "인챈트 테이블에도 효율이 나온다");
        helper.assertTrue(sickle.is(ItemTags.MINING_LOOT_ENCHANTABLE), "행운 태그");
        helper.assertTrue(new ItemStack(ModItems.NETHERITE_SICKLE.get()).has(net.minecraft.core.component.DataComponents.FIRE_RESISTANT),
                "네더라이트 낫은 불에 타지 않는다");
        helper.succeed();
    }
}
