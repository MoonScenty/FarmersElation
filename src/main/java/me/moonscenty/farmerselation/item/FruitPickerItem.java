package me.moonscenty.farmerselation.item;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.block.FruitLeavesBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * 과일 수확기 (설계 문서 9장: 높은 곳의 열매 수확). 긴 막대 끝의 쇠 갈퀴와 고리버들 바구니.
 * <ul>
 *   <li>우클릭하면 {@link #REACH}칸까지 닿는다. 겨눈 과일 잎 둘레(가로·세로·높이 {@link #RADIUS}칸, 3×3×3)의
 *       다 익은 과일 잎을 한꺼번에 딴다. 잎은 처음 단계로 돌아간다.</li>
 *   <li>딴 열매는 떨어지지 않고 바구니로, 곧 인벤토리로 들어온다 (가득 차면 발밑에).</li>
 *   <li>딴 잎 하나마다 내구도 1. 행운은 수확 루트 테이블대로 열매를 늘린다.</li>
 * </ul>
 */
public class FruitPickerItem extends Item {
    public static final int DURABILITY = 250;
    public static final double REACH = 8.0;
    public static final int RADIUS = 1;

    public FruitPickerItem(Properties properties) {
        super(properties);
    }

    /** 손이 닿는 곳의 잎을 누르면 그 자리에서 딴다. 잎이 아니면 넘겨서 {@link #use}가 멀리 겨눈다. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockState(context.getClickedPos()).getBlock() instanceof FruitLeavesBlock)) {
            return InteractionResult.PASS;
        }
        return pickAt(level, context.getClickedPos(), context.getPlayer(), context.getItemInHand(), context.getHand())
                ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.FAIL;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = aim(level, player);
        if (hit.getType() != HitResult.Type.BLOCK || !pickAt(level, hit.getBlockPos(), player, stack, hand)) {
            return InteractionResultHolder.pass(stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** 눈에서 바라보는 쪽으로 {@link #REACH}칸. */
    public static BlockHitResult aim(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(REACH));
        return level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
    }

    /** 이 자리 둘레에서 딸 것이 있으면 (서버에서) 딴다. 딸 것이 있었는지 돌려준다 (클라이언트는 손짓만). */
    private static boolean pickAt(Level level, BlockPos center, @Nullable Player player, ItemStack picker, InteractionHand hand) {
        if (!hasRipeAround(level, center)) {
            return false;
        }
        if (level instanceof ServerLevel server) {
            pickAround(server, center, player, picker, hand);
        }
        return true;
    }

    private static boolean hasRipeAround(Level level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
            if (isRipe(level.getBlockState(pos))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isRipe(BlockState state) {
        return state.getBlock() instanceof FruitLeavesBlock && state.getValue(FruitLeavesBlock.AGE) >= FruitLeavesBlock.MAX_AGE;
    }

    /**
     * 둘레의 다 익은 과일 잎을 딴다. 열매는 플레이어에게(없으면 그 자리에 떨군다). 수확기가 부서지면 멈춘다.
     *
     * @return 딴 잎 수
     */
    public static int pickAround(ServerLevel level, BlockPos center, @Nullable Player player, ItemStack picker,
                                 InteractionHand hand) {
        int picked = 0;
        for (BlockPos mutable : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
            if (picker.isEmpty()) {
                break;
            }
            BlockPos pos = mutable.immutable();
            BlockState state = level.getBlockState(pos);
            if (!isRipe(state) || (player != null && !level.mayInteract(player, pos))) {
                continue;
            }
            for (ItemStack fruit : FruitLeavesBlock.pick(state, level, pos, player, picker)) {
                if (player != null) {
                    ItemHandlerHelper.giveItemToPlayer(player, fruit);
                } else {
                    net.minecraft.world.level.block.Block.popResource(level, pos, fruit);
                }
            }
            picked++;
            if (player != null) {
                picker.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            } else {
                picker.hurtAndBreak(1, level, null, item -> { });
            }
        }
        return picked;
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(Items.STRING);
    }
}
