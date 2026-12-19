package me.moonscenty.farmerselation.item;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.block.TallCropBlock;
import me.moonscenty.farmerselation.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
 * 종자 주머니 (설계 문서 9장). 씨앗 한 가지를 {@link #CAPACITY}개까지 담고 한 번에 넓게 심는다. 화면은 없다.
 * <ul>
 *   <li>밭에 우클릭: 누른 칸 둘레 3×3의 빈 땅에 심는다 (같은 높이만). 손으로 심는 것과 같은 길이라 땅 보호도 그대로 듣는다.</li>
 *   <li>웅크리고 허공에 우클릭: 인벤토리의 같은 씨앗을 쓸어 담는다. 비었으면 처음 찾은 씨앗 종류로 정한다.</li>
 *   <li>인벤토리에서는 꾸러미처럼: 씨앗을 우클릭으로 넣고, 주머니를 들고 빈칸을 우클릭해 한 묶음 꺼낸다.</li>
 * </ul>
 */
public class SeedPouchItem extends Item {
    public static final int CAPACITY = 256;
    public static final int RADIUS = 1;
    public static final String CONTENTS_KEY = "tooltip." + FarmersElation.MOD_ID + ".seed_pouch.contents";
    public static final String EMPTY_KEY = "tooltip." + FarmersElation.MOD_ID + ".seed_pouch.empty";
    private static final int BAR_COLOR = Mth.color(0.45F, 0.75F, 0.25F);

    public SeedPouchItem(Properties properties) {
        super(properties);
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

    @Nullable
    public static SeedPouchContents contents(ItemStack pouch) {
        return pouch.get(ModDataComponents.SEED_POUCH_CONTENTS.get());
    }

    private static void set(ItemStack pouch, Item seed, int count) {
        if (count <= 0) {
            pouch.remove(ModDataComponents.SEED_POUCH_CONTENTS.get());
        } else {
            pouch.set(ModDataComponents.SEED_POUCH_CONTENTS.get(), new SeedPouchContents(seed, count));
        }
    }

    /** 심을 자리가 비었는지. 물속 작물(연근)은 물도 빈 자리다. */
    private static boolean isOpen(Level level, BlockPos pos, BlockState crop) {
        return level.isEmptyBlock(pos) || !crop.getFluidState().isEmpty() && level.getBlockState(pos).is(Blocks.WATER);
    }

    /** 넣을 수 있는 만큼 넣고 그만큼 stack에서 뺀다. 넣은 개수를 돌려준다. */
    public static int insert(ItemStack pouch, ItemStack stack) {
        SeedPouchContents inside = contents(pouch);
        if (!isSeed(stack) || inside != null && !stack.is(inside.seed())) {
            return 0;
        }
        int count = inside == null ? 0 : inside.count();
        int moved = Math.min(stack.getCount(), CAPACITY - count);
        if (moved > 0) {
            set(pouch, stack.getItem(), count + moved);
            stack.shrink(moved);
        }
        return moved;
    }

    /** 한 묶음까지 꺼낸다. */
    public static ItemStack takeStack(ItemStack pouch) {
        SeedPouchContents inside = contents(pouch);
        if (inside == null) {
            return ItemStack.EMPTY;
        }
        int taken = Math.min(inside.count(), inside.seed().getDefaultMaxStackSize());
        set(pouch, inside.seed(), inside.count() - taken);
        return new ItemStack(inside.seed(), taken);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack pouch = context.getItemInHand();
        SeedPouchContents inside = contents(pouch);
        if (inside == null || !(inside.seed() instanceof BlockItem item)) {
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

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack pouch = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive()) {
            return InteractionResultHolder.pass(pouch);
        }
        int moved = 0;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            moved += insert(pouch, inventory.getItem(slot));
        }
        if (moved == 0) {
            return InteractionResultHolder.pass(pouch);
        }
        insertSound(player);
        return InteractionResultHolder.sidedSuccess(pouch, level.isClientSide);
    }

    /** 주머니를 들고 칸을 우클릭: 씨앗이면 담고, 빈칸이면 한 묶음 꺼낸다. */
    @Override
    public boolean overrideStackedOnOther(ItemStack pouch, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }
        ItemStack inSlot = slot.getItem();
        if (inSlot.isEmpty()) {
            ItemStack out = takeStack(pouch);
            if (out.isEmpty()) {
                return false;
            }
            insert(pouch, slot.safeInsert(out));
            player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1.0F);
            return true;
        }
        SeedPouchContents inside = contents(pouch);
        if (!isSeed(inSlot) || inside != null && !inSlot.is(inside.seed())) {
            return false;
        }
        int room = CAPACITY - (inside == null ? 0 : inside.count());
        if (room > 0 && insert(pouch, slot.safeTake(inSlot.getCount(), room, player)) > 0) {
            insertSound(player);
        }
        return true;
    }

    /** 씨앗을 들고 주머니를 우클릭: 담는다. 빈손이면 한 묶음 꺼낸다. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack pouch, ItemStack other, Slot slot, ClickAction action, Player player,
                                            SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        if (other.isEmpty()) {
            ItemStack out = takeStack(pouch);
            if (out.isEmpty()) {
                return false;
            }
            access.set(out);
            player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1.0F);
            return true;
        }
        if (insert(pouch, other) == 0) {
            return false;
        }
        insertSound(player);
        return true;
    }

    private static void insertSound(Player player) {
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 1.0F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return contents(stack) != null;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        SeedPouchContents inside = contents(stack);
        return inside == null ? 0 : Math.min(13, 1 + 12 * inside.count() / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        SeedPouchContents inside = contents(stack);
        tooltip.add((inside == null ? Component.translatable(EMPTY_KEY)
                : Component.translatable(CONTENTS_KEY, inside.seed().getDescription(), inside.count(), CAPACITY))
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
