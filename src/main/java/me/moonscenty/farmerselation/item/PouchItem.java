package me.moonscenty.farmerselation.item;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import me.moonscenty.farmerselation.FarmersElation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 한 가지 물건을 {@link #CAPACITY}개까지 담는 주머니 (설계 문서 9장): {@link SeedPouchItem}, {@link FertilizerPouchItem}. 화면은 없다.
 * <ul>
 *   <li>웅크리고 허공에 우클릭: 인벤토리의 같은 물건을 쓸어 담는다. 비었으면 처음 찾은 종류로 정한다.</li>
 *   <li>인벤토리에서는 꾸러미처럼: 물건을 우클릭으로 넣고, 주머니를 들고 빈칸을 우클릭해 한 묶음 꺼낸다.</li>
 * </ul>
 */
public abstract class PouchItem extends Item {
    public static final int CAPACITY = 256;
    public static final String CONTENTS_KEY = "tooltip." + FarmersElation.MOD_ID + ".pouch.contents";

    private final Supplier<DataComponentType<PouchContents>> component;
    private final String emptyKey;
    private final int barColor;

    protected PouchItem(Supplier<DataComponentType<PouchContents>> component, String emptyKey, int barColor, Properties properties) {
        super(properties);
        this.component = component;
        this.emptyKey = emptyKey;
        this.barColor = barColor;
    }

    /** 이 주머니에 담을 수 있는 물건인지. */
    protected abstract boolean accepts(ItemStack stack);

    @Nullable
    public static PouchContents contents(ItemStack pouch) {
        return pouch.getItem() instanceof PouchItem item ? pouch.get(item.component.get()) : null;
    }

    protected static void set(ItemStack pouch, Item inside, int count) {
        DataComponentType<PouchContents> component = ((PouchItem) pouch.getItem()).component.get();
        if (count <= 0) {
            pouch.remove(component);
        } else {
            pouch.set(component, new PouchContents(inside, count));
        }
    }

    /** 넣을 수 있는 만큼 넣고 그만큼 stack에서 뺀다. 넣은 개수를 돌려준다. */
    public static int insert(ItemStack pouch, ItemStack stack) {
        PouchContents inside = contents(pouch);
        if (!(pouch.getItem() instanceof PouchItem item) || !item.accepts(stack) || inside != null && !stack.is(inside.item())) {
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
        PouchContents inside = contents(pouch);
        if (inside == null) {
            return ItemStack.EMPTY;
        }
        int taken = Math.min(inside.count(), inside.item().getDefaultMaxStackSize());
        set(pouch, inside.item(), inside.count() - taken);
        return new ItemStack(inside.item(), taken);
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

    /** 주머니를 들고 칸을 우클릭: 담을 수 있으면 담고, 빈칸이면 한 묶음 꺼낸다. */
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
        PouchContents inside = contents(pouch);
        if (!accepts(inSlot) || inside != null && !inSlot.is(inside.item())) {
            return false;
        }
        int room = CAPACITY - (inside == null ? 0 : inside.count());
        if (room > 0 && insert(pouch, slot.safeTake(inSlot.getCount(), room, player)) > 0) {
            insertSound(player);
        }
        return true;
    }

    /** 물건을 들고 주머니를 우클릭: 담는다. 빈손이면 한 묶음 꺼낸다. */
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
        PouchContents inside = contents(stack);
        return inside == null ? 0 : Math.min(13, 1 + 12 * inside.count() / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        PouchContents inside = contents(stack);
        tooltip.add((inside == null ? Component.translatable(emptyKey)
                : Component.translatable(CONTENTS_KEY, inside.item().getDescription(), inside.count(), CAPACITY))
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
