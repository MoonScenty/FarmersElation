package me.moonscenty.farmerselation.item;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.CranberryCropBlock;
import me.moonscenty.farmerselation.block.TallCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * 낫 (설계 문서 9장). 다 자란 작물을 우클릭하면 둘레의 다 자란 작물을 한꺼번에 거두고 그 자리에 다시 심는다.
 * <ul>
 *   <li>범위: 누른 작물을 가운데로 한 정사각형. 기본 3×3이고 효율 레벨마다 바깥으로 한 칸씩 넓어진다 (효율 V면 13×13).
 *       누른 작물과 같은 높이의 작물만 거둔다. 덜 자란 작물은 건드리지 않는다.</li>
 *   <li>2배: 작물 하나마다 {@link #BASE_DOUBLE_CHANCE} 확률(행운 레벨마다 {@link #FORTUNE_DOUBLE_BONUS}씩 더)로
 *       수확물이 두 배가 된다. 씨앗은 늘지 않는다 (감자처럼 수확물이 곧 씨앗이면 수확물이 는다).</li>
 *   <li>다시 심기: 나온 것에서 씨앗(작물을 집어 들 때 나오는 것) 하나를 써서 처음 단계로 다시 심는다. 없으면 빈 땅이 된다.</li>
 *   <li>거둔 작물 하나마다 내구도 1. 낫이 부서지면 거기서 멈춘다.</li>
 *   <li>다른 플레이어의 땅·보호 구역은 블록을 부술 때와 같은 이벤트로 확인한다.</li>
 * </ul>
 * 다루는 작물: 일반 작물(바닐라·Farmer's Delight·이 모드), 2칸 작물(아랫칸 기준), 네더 사마귀.
 */
public class SickleItem extends TieredItem {
    public static final float BASE_DOUBLE_CHANCE = 0.3F;
    public static final float FORTUNE_DOUBLE_BONUS = 0.1F;

    public SickleItem(Tier tier, Properties properties) {
        super(tier, properties.attributes(DiggerItem.createAttributes(tier, 1.5F, -2.4F)));
    }

    /** 수확물이 두 배가 될 확률. */
    public static float doubleChance(int fortune) {
        return BASE_DOUBLE_CHANCE + FORTUNE_DOUBLE_BONUS * Math.max(0, fortune);
    }

    /** 가운데에서 바깥까지 칸 수 (3×3이면 1). */
    public static int radius(int efficiency) {
        return 1 + Math.max(0, efficiency);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos base = cropBase(level, context.getClickedPos(), level.getBlockState(context.getClickedPos()));
        if (base == null) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return isMature(level.getBlockState(base)) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        EquipmentSlot slot = LivingEntity.getSlotForHand(context.getHand());
        int harvested = harvestArea(server, base, context.getItemInHand(), player, slot, server.random);
        if (harvested == 0) {
            return InteractionResult.PASS;
        }
        server.playSound(null, base, SoundEvents.CROP_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResult.CONSUME;
    }

    /**
     * 둘레의 다 자란 작물을 거둔다.
     *
     * @return 거둔 작물 수
     */
    public static int harvestArea(ServerLevel level, BlockPos center, ItemStack sickle, @Nullable Player player,
                                  EquipmentSlot slot, RandomSource random) {
        BlockPos base = cropBase(level, center, level.getBlockState(center));
        if (base != null) {
            center = base; // 2칸 작물의 윗칸을 눌러도 아랫칸 높이에서 거둔다
        }
        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        int radius = radius(EnchantmentHelper.getItemEnchantmentLevel(enchantments.getOrThrow(Enchantments.EFFICIENCY), sickle));
        float chance = doubleChance(EnchantmentHelper.getItemEnchantmentLevel(enchantments.getOrThrow(Enchantments.FORTUNE), sickle));
        int harvested = 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (sickle.isEmpty()) {
                    return harvested;
                }
                if (harvest(level, center.offset(dx, 0, dz), sickle, player, chance, random)) {
                    harvested++;
                    sickle.hurtAndBreak(1, level, player instanceof ServerPlayer serverPlayer ? serverPlayer : null,
                            item -> {
                                if (player != null) {
                                    player.onEquippedItemBroken(item, slot);
                                }
                            });
                }
            }
        }
        return harvested;
    }

    /** 이 자리의 다 자란 작물 하나를 거두고 다시 심는다. 거뒀으면 true. */
    private static boolean harvest(ServerLevel level, BlockPos pos, ItemStack sickle, @Nullable Player player,
                                   float doubleChance, RandomSource random) {
        BlockState state = level.getBlockState(pos);
        if (!pos.equals(cropBase(level, pos, state)) || !isMature(state)) {
            return false;
        }
        if (player != null && !level.mayInteract(player, pos)) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer
                && CommonHooks.fireBlockBreak(level, serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer, pos, state).isCanceled()) {
            return false;
        }

        List<ItemStack> drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, sickle);
        ItemStack seed = state.getBlock().getCloneItemStack(level, pos, state);
        if (random.nextFloat() < doubleChance) {
            doubleProduce(drops, seed);
        }
        boolean replant = takeOne(drops, seed);

        if (state.getBlock() instanceof TallCropBlock) {
            // 윗칸을 먼저 조용히 지운다 (이웃 갱신이 아랫칸을 같이 지우지 않게).
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        // 물속 작물(연근)을 다시 심지 못하면 빈칸이 아니라 물이 남는다.
        level.setBlock(pos, replant ? replanted(state) : state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Block.popResource(level, pos, drop);
            }
        }
        return true;
    }

    /** 수확물을 두 배로: 씨앗이 아닌 것만. 나온 것이 모두 씨앗이면(감자 등) 그것을 늘린다. */
    private static void doubleProduce(List<ItemStack> drops, ItemStack seed) {
        boolean hasProduce = drops.stream().anyMatch(drop -> !drop.isEmpty() && !drop.is(seed.getItem()));
        for (ItemStack drop : drops) {
            if (!drop.isEmpty() && (!hasProduce || !drop.is(seed.getItem()))) {
                drop.grow(drop.getCount());
            }
        }
    }

    private static boolean takeOne(List<ItemStack> drops, ItemStack seed) {
        if (seed.isEmpty()) {
            return false;
        }
        for (ItemStack drop : drops) {
            if (drop.is(seed.getItem())) {
                drop.shrink(1);
                return true;
            }
        }
        return false;
    }

    /** 낫이 다루는 작물이면 그 밑동 자리 (2칸 작물은 아랫칸), 아니면 null. */
    @Nullable
    public static BlockPos cropBase(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof CropBlock || state.getBlock() instanceof NetherWartBlock) {
            return pos;
        }
        if (state.getBlock() instanceof TallCropBlock) {
            return state.getValue(TallCropBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        }
        return null;
    }

    public static boolean isMature(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        if (state.getBlock() instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
        }
        if (state.getBlock() instanceof TallCropBlock) {
            return state.getValue(TallCropBlock.AGE) >= TallCropBlock.MAX_AGE;
        }
        return false;
    }

    /** 처음 단계로 다시 심은 모습. 나이 말고 다른 속성(밧줄 등)은 그대로 둔다. */
    private static BlockState replanted(BlockState state) {
        if (state.getBlock() instanceof CranberryCropBlock cranberry) {
            return cranberry.getStateForAge(CranberryCropBlock.PICKED_AGE); // 덤불은 남는다
        }
        if (state.getBlock() instanceof CropBlock crop) {
            // 나이 속성은 감춰져 있어(protected) 이름으로 찾는다. 못 찾으면 기본 모습의 처음 단계.
            for (var property : state.getProperties()) {
                if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                    return state.setValue(age, 0);
                }
            }
            return crop.getStateForAge(0);
        }
        if (state.getBlock() instanceof NetherWartBlock) {
            return state.setValue(NetherWartBlock.AGE, 0);
        }
        return state.setValue(TallCropBlock.AGE, 0);
    }
}
