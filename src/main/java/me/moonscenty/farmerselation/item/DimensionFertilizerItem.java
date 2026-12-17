package me.moonscenty.farmerselation.item;

import me.moonscenty.farmerselation.block.DimensionFertilizable;
import me.moonscenty.farmerselation.block.Greenhouse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * 차원 비료: 마그마 비료(네더 고온성 작물), 영혼 비료(네더 영혼 계열 작물), 공허 비료(엔드 작물), 별빛 비료(엔드 작물, 두 배). 뼛가루처럼 작물을 눌러 한 단계 키우고 하나를 쓴다.
 * 자기 차원 작물에만 듣고, 그 작물이 자랄 조건(땅의 기운, 다른 차원이면 온실 유리)이 맞아야 한다. 발사기로도 뿌린다.
 */
public class DimensionFertilizerItem extends Item {
    private final Greenhouse.Climate climate;
    private final boolean soul;
    private final int strength;

    public DimensionFertilizerItem(Greenhouse.Climate climate, Properties properties) {
        this(climate, false, properties);
    }

    /** @param soul 영혼 비료인지: 영혼 계열 작물에만 듣는다. 아니면 영혼 계열이 아닌 작물에만 듣는다. */
    public DimensionFertilizerItem(Greenhouse.Climate climate, boolean soul, Properties properties) {
        this(climate, soul, 1, properties);
    }

    /** @param strength 한 번 뿌릴 때 키우는 횟수 (별빛 비료는 2: 공허 비료 두 번 몫). */
    public DimensionFertilizerItem(Greenhouse.Climate climate, boolean soul, int strength, Properties properties) {
        super(properties);
        this.climate = climate;
        this.soul = soul;
        this.strength = strength;
    }

    /** 한 번 뿌릴 때 키우는 횟수. */
    public int strength() {
        return strength;
    }

    /** 이 비료가 듣는 종류의 작물인지 (고향 차원과 영혼 계열 여부가 맞는다). 자랄 조건은 따로 본다. */
    public boolean suits(DimensionFertilizable crop) {
        return crop.climate() == climate && crop.soulCrop() == soul;
    }

    public Greenhouse.Climate climate() {
        return climate;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!fertilize(context.getItemInHand(), level, pos)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.gameEvent(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * 이 비료가 듣는 작물이면 (서버에서) 한 단계 키우고 비료 하나를 쓴다. 뼛가루처럼 초록 입자를 낸다.
     *
     * @return 들었는지 (클라이언트에서는 들을 작물인지만 본다)
     */
    public static boolean fertilize(ItemStack stack, Level level, BlockPos pos) {
        if (!(stack.getItem() instanceof DimensionFertilizerItem fertilizer)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof DimensionFertilizable crop) || !fertilizer.suits(crop)
                || !crop.canFertilize(level, pos, state)) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            crop.fertilize(server, server.random, pos, state);
            // 센 비료는 자랄 수 있는 동안 몇 번 더 키운다.
            for (int i = 1; i < fertilizer.strength(); i++) {
                BlockState now = server.getBlockState(pos);
                if (!(now.getBlock() instanceof DimensionFertilizable more) || !more.canFertilize(server, pos, now)) {
                    break;
                }
                more.fertilize(server, server.random, pos, now);
            }
            stack.shrink(1);
            server.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 15);
        }
        return true;
    }

    /** 발사기에 넣으면 앞 칸의 맞는 작물에 뿌린다 (뼛가루와 같다). */
    public static void registerDispenseBehavior(Item item) {
        DispenserBlock.registerBehavior(item, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                setSuccess(fertilize(stack, source.level(), target));
                return stack;
            }
        });
    }
}
