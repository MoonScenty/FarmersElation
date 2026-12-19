package me.moonscenty.farmerselation.item;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.entity.FertilizerSpreaderBlockEntity;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;

/**
 * 비료 주머니 (설계 문서 9장). 뼛가루나 차원 비료 한 가지를 {@link #CAPACITY}개까지 담고 한 번에 넓게 뿌린다. 담고 꺼내는 법은 {@link PouchItem}.
 * <ul>
 *   <li>작물이나 밭에 우클릭: 누른 칸 둘레 3×3에서 그 비료가 듣는 작물마다 하나씩 뿌린다 (같은 높이만).
 *       비료 살포기와 같은 작물에만 듣는다: 풀밭이나 다 자란 작물에는 쓰지 않는다.</li>
 *   <li>비료 살포기에 우클릭: 통을 채운다.</li>
 * </ul>
 */
public class FertilizerPouchItem extends PouchItem {
    public static final int RADIUS = 1;
    public static final String EMPTY_KEY = "tooltip." + FarmersElation.MOD_ID + ".fertilizer_pouch.empty";
    private static final int BAR_COLOR = Mth.color(0.85F, 0.87F, 0.8F);

    public FertilizerPouchItem(Properties properties) {
        super(ModDataComponents.FERTILIZER_POUCH_CONTENTS, EMPTY_KEY, BAR_COLOR, properties);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return FertilizerSpreaderBlockEntity.isFertilizer(stack) && stack.isComponentsPatchEmpty();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack pouch = context.getItemInHand();
        PouchContents inside = contents(pouch);
        if (inside == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        Player player = context.getPlayer();
        boolean free = player != null && player.getAbilities().instabuild;
        if (level.getBlockEntity(clicked) instanceof FertilizerSpreaderBlockEntity spreader) {
            return fill(spreader, level, clicked, pouch, inside, free);
        }
        ItemStack fertilizer = new ItemStack(inside.item());
        // 작물을 눌렀으면 그 높이, 땅을 눌렀으면 그 위 칸에 뿌린다.
        boolean plant = level.getBlockState(clicked).is(BlockTags.CROPS) || FertilizerSpreaderBlockEntity.accepts(level, clicked, fertilizer);
        BlockPos center = plant ? clicked : clicked.above();
        int left = inside.count();
        int used = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, 0, -RADIUS), center.offset(RADIUS, 0, RADIUS))) {
            if (left <= 0 || !FertilizerSpreaderBlockEntity.accepts(level, pos, fertilizer) || player != null
                    && (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, pouch))) {
                continue;
            }
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (spread(fertilizer.copy(), level, pos.immutable(), player)) {
                used++;
                if (!free) {
                    left--;
                }
            }
        }
        if (used == 0) {
            return InteractionResult.PASS;
        }
        set(pouch, inside.item(), left);
        return InteractionResult.CONSUME;
    }

    /** 비료 하나를 뿌린다. 들었으면 true. */
    private static boolean spread(ItemStack one, Level level, BlockPos pos, Player player) {
        if (one.getItem() instanceof DimensionFertilizerItem) {
            return DimensionFertilizerItem.fertilize(one, level, pos);
        }
        // 손으로 뿌리는 것과 같은 길이라 다른 모드의 뼛가루 이벤트도 그대로 듣는다.
        if (!BoneMealItem.applyBonemeal(one, level, pos, player)) {
            return false;
        }
        level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, pos, 15);
        return true;
    }

    private static InteractionResult fill(FertilizerSpreaderBlockEntity spreader, Level level, BlockPos pos, ItemStack pouch,
                                          PouchContents inside, boolean free) {
        ItemStack loaded = spreader.getContents();
        int room = FertilizerSpreaderBlockEntity.CAPACITY - loaded.getCount();
        if (room <= 0 || !loaded.isEmpty() && !loaded.is(inside.item())) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int moved = Math.min(room, inside.count());
            moved -= spreader.insert(new ItemStack(inside.item(), moved)).getCount();
            if (!free) {
                set(pouch, inside.item(), inside.count() - moved);
            }
            level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
