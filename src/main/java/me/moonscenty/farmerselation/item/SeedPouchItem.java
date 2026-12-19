package me.moonscenty.farmerselation.item;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 종자 주머니 (설계 문서 9장). 씨앗 한 가지를 {@link #CAPACITY}개까지 담고 한 번에 넓게 심는다. 담고 꺼내는 법은 {@link PouchItem}.
 * 밭에 우클릭: 누른 칸 둘레 3×3의 빈 땅에 심는다 (같은 높이만). 손으로 심는 것과 같은 길이라 땅 보호도 그대로 듣는다.
 */
public class SeedPouchItem extends PouchItem {
    public static final int RADIUS = 1;
    public static final String EMPTY_KEY = "tooltip." + FarmersElation.MOD_ID + ".seed_pouch.empty";
    private static final int BAR_COLOR = Mth.color(0.45F, 0.75F, 0.25F);

    public SeedPouchItem(Properties properties) {
        super(ModDataComponents.SEED_POUCH_CONTENTS, EMPTY_KEY, BAR_COLOR, properties);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return isSeed(stack);
    }

    /** 담을 수 있는 씨앗: 심으면 작물이 되는 것 (당근·감자처럼 수확물이 곧 씨앗인 것도). 이름을 붙이는 등 손댄 것은 담지 않는다. */
    public static boolean isSeed(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem item) || !stack.isComponentsPatchEmpty()) {
            return false;
        }
        Block block = item.getBlock();
        return block instanceof CropBlock || block instanceof TallCropBlock || block instanceof StemBlock
                || block instanceof NetherWartBlock || block.defaultBlockState().is(BlockTags.CROPS);
    }

    /** 심을 자리가 비었는지. 물속 작물(연근)은 물도 빈 자리다. */
    private static boolean isOpen(Level level, BlockPos pos, BlockState crop) {
        return level.isEmptyBlock(pos) || !crop.getFluidState().isEmpty() && level.getBlockState(pos).is(Blocks.WATER);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack pouch = context.getItemInHand();
        PouchContents inside = contents(pouch);
        if (inside == null || !(inside.item() instanceof BlockItem item)) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockState crop = item.getBlock().defaultBlockState();
        // 작물을 눌렀으면 그 밑의 땅을 누른 것으로 친다.
        BlockPos clicked = context.getClickedPos();
        BlockPos center = level.getBlockState(clicked).is(BlockTags.CROPS) ? clicked : clicked.above();
        Player player = context.getPlayer();
        boolean free = player != null && player.getAbilities().instabuild;
        int left = inside.count();
        int planted = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, 0, -RADIUS), center.offset(RADIUS, 0, RADIUS))) {
            if (left <= 0 || !isOpen(level, pos, crop) || !crop.canSurvive(level, pos)) {
                continue;
            }
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            BlockPos soil = pos.below();
            ItemStack seed = new ItemStack(item);
            seed.useOn(new UseOnContext(level, player, context.getHand(), seed,
                    new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, soil.immutable(), false)));
            if (level.getBlockState(pos).is(item.getBlock())) {
                planted++;
                if (!free) {
                    left--;
                }
            }
        }
        if (planted == 0) {
            return InteractionResult.PASS;
        }
        set(pouch, item, left);
        level.playSound(null, center, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 0.9F);
        return InteractionResult.CONSUME;
    }
}
