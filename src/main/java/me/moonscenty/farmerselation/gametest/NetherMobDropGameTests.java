package me.moonscenty.farmerselation.gametest;

import java.util.List;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.config.CommonConfig;
import me.moonscenty.farmerselation.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 네더 몹 드롭 (설계 문서 6.4): 바닐라 드롭은 그대로, 스트라이더 고기·호글린 갈비가 더해지고 설정으로 끈다. */
@GameTestHolder(FarmersElation.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetherMobDropGameTests {
    private static final BlockPos POS = new BlockPos(2, 2, 2);

    private NetherMobDropGameTests() {
    }

    /** 몹을 죽이고 떨어진 아이템을 모은다. */
    private static List<ItemStack> killAndCollect(GameTestHelper helper, EntityType<? extends Mob> type) {
        ServerLevel level = helper.getLevel();
        AABB area = new AABB(helper.absolutePos(POS)).inflate(4);
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
        Mob mob = helper.spawn(type, POS);
        mob.setNoAi(true);
        mob.hurt(level.damageSources().playerAttack(helper.makeMockPlayer(GameType.SURVIVAL)), 1000);
        List<ItemStack> drops = level.getEntitiesOfClass(ItemEntity.class, area).stream().map(ItemEntity::getItem).toList();
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
        return drops;
    }

    private static int count(List<ItemStack> drops, Item item) {
        return drops.stream().filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    /** 스트라이더는 실과 함께 고기 1~2, 호글린은 돼지고기·가죽과 함께 갈비 1. 설정을 끄면 바닐라 드롭만. */
    @GameTest(template = "empty_5x4x5")
    public static void stridersAndHoglinsDropExtraMeat(GameTestHelper helper) {
        boolean before = CommonConfig.ENABLE_OPTIONAL_MOB_DROPS.get();
        try {
            CommonConfig.ENABLE_OPTIONAL_MOB_DROPS.set(true);
            List<ItemStack> strider = killAndCollect(helper, EntityType.STRIDER);
            int meat = count(strider, ModItems.RAW_STRIDER.get());
            helper.assertTrue(meat >= 1 && meat <= 2, "스트라이더 고기 1~2: " + strider);
            List<ItemStack> hoglin = killAndCollect(helper, EntityType.HOGLIN);
            helper.assertTrue(count(hoglin, ModItems.HOGLIN_RIBS.get()) == 1, "호글린 갈비 1: " + hoglin);
            helper.assertTrue(count(hoglin, Items.PORKCHOP) + count(hoglin, Items.COOKED_PORKCHOP) >= 2, "바닐라 돼지고기도 그대로: " + hoglin);

            CommonConfig.ENABLE_OPTIONAL_MOB_DROPS.set(false);
            strider = killAndCollect(helper, EntityType.STRIDER);
            hoglin = killAndCollect(helper, EntityType.HOGLIN);
            helper.assertTrue(count(strider, ModItems.RAW_STRIDER.get()) + count(strider, ModItems.COOKED_STRIDER.get()) == 0,
                    "설정을 끄면 스트라이더 고기가 없다: " + strider);
            helper.assertTrue(count(hoglin, ModItems.HOGLIN_RIBS.get()) == 0, "설정을 끄면 갈비가 없다: " + hoglin);
            helper.assertTrue(count(hoglin, Items.PORKCHOP) + count(hoglin, Items.COOKED_PORKCHOP) >= 2, "바닐라 드롭은 남는다: " + hoglin);
        } finally {
            CommonConfig.ENABLE_OPTIONAL_MOB_DROPS.set(before);
        }
        helper.succeed();
    }

    /** 스트라이더 고기는 구우면 화염 저항 10초, 호글린 갈비는 양념해 석쇠에 구우면 호글린 바비큐. */
    @GameTest(template = "empty_5x4x5")
    public static void netherMeatRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var smelted = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,
                new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(ModItems.RAW_STRIDER.get())), level);
        helper.assertTrue(smelted.isPresent() && smelted.get().value().getResultItem(level.registryAccess()).is(ModItems.COOKED_STRIDER.get()),
                "스트라이더 고기를 구우면 구운 고기");
        CraftingInput grid = CraftingInput.of(2, 2, List.of(new ItemStack(ModItems.HOGLIN_RIBS.get()), new ItemStack(ModItems.MAGMA_SYRUP.get()),
                new ItemStack(ModItems.FLAME_CHILI_POWDER.get()), new ItemStack(ModItems.VOLCANIC_SALT.get())));
        ItemStack marinated = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(r -> r.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(marinated.is(ModItems.MARINATED_HOGLIN_RIBS.get()), "양념한 호글린 갈비: " + marinated);
        var grill = level.getRecipeManager().byKey(FarmersElation.id("grilling/hoglin_barbecue"));
        helper.assertTrue(grill.isPresent() && grill.get().value().getResultItem(level.registryAccess()).is(ModItems.HOGLIN_BARBECUE.get()),
                "석쇠에 구우면 호글린 바비큐");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getFoodData().setFoodLevel(2);
        new ItemStack(ModItems.COOKED_STRIDER.get()).finishUsingItem(level, player);
        var fire = player.getEffect(MobEffects.FIRE_RESISTANCE);
        helper.assertTrue(fire != null && fire.getDuration() == 200, "구운 스트라이더 고기는 화염 저항 10초: " + fire);
        helper.assertTrue(new ItemStack(ModItems.HOGLIN_BARBECUE.get()).getFoodProperties(player).nutrition() == 12, "호글린 바비큐 배부름 12");
        helper.succeed();
    }
}
