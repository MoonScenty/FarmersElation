package me.moonscenty.farmerselation.client;

import java.util.function.Supplier;

import com.mojang.blaze3d.platform.InputConstants;

import org.lwjgl.glfw.GLFW;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.guide.GuideBook;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

/** 보관함에서 아이템을 가리키고 키를 누르고 있으면 요리책이 없어도 그 아이템의 쪽을 편다. */
public class GuideKeys {
    public static final KeyMapping OPEN = new KeyMapping(FarmersElation.MOD_ID + ".key.guide", KeyConflictContext.GUI,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "itemGroup." + FarmersElation.MOD_ID);
    /** 누르고 있어야 하는 시간 (틱). */
    static final int HOLD_TICKS = 10;

    private static final int BAR_WIDTH = 16;
    private static final int BAR_COLOR = 0xFFFFD27A;
    private static final int BAR_BACK = 0xC0000000;

    /** JEI의 아이템 목록처럼 칸이 아닌 곳에서 가리킨 아이템. */
    private static Supplier<ItemStack> elsewhere = () -> ItemStack.EMPTY;

    private static boolean held;
    /** 한 번 편 뒤에는 키를 떼기 전까지 다시 펴지 않는다. */
    private static boolean opened;
    private static Item pointed;
    private static int ticks;

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> event.register(OPEN));
        NeoForge.EVENT_BUS.addListener(GuideKeys::onKeyPressed);
        NeoForge.EVENT_BUS.addListener(GuideKeys::onTick);
        NeoForge.EVENT_BUS.addListener(GuideKeys::drawProgress);
    }

    public static void setElsewhere(Supplier<ItemStack> pointed) {
        elsewhere = pointed;
    }

    /** 화면이 쓰지 않은 키만 받으므로 검색창에 글을 쓰는 동안에는 펴지 않는다. */
    private static void onKeyPressed(ScreenEvent.KeyPressed.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> && !opened
                && OPEN.isActiveAndMatches(InputConstants.getKey(event.getKeyCode(), event.getScanCode())))
            held = true;
    }

    private static boolean isDown() {
        InputConstants.Key key = OPEN.getKey();
        return key.getType() == InputConstants.Type.KEYSYM && key != InputConstants.UNKNOWN
                && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key.getValue());
    }

    private static void onTick(ClientTickEvent.Post event) {
        if (!held && !opened)
            return;
        if (!isDown()) {
            held = opened = false;
            reset(null);
            return;
        }
        Item now = held && Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen
                ? getPointed(screen) : null;
        if (now != pointed)
            reset(now);
        if (now == null || ++ticks < HOLD_TICKS)
            return;
        held = false;
        opened = true;
        reset(null);
        GuideScreen.open(now);
    }

    private static void reset(Item now) {
        pointed = now;
        ticks = 0;
    }

    /** 가리킨 아이템. 책에 없는 것이면 null */
    private static Item getPointed(AbstractContainerScreen<?> screen) {
        Slot slot = screen.getSlotUnderMouse();
        ItemStack stack = slot != null && slot.hasItem() ? slot.getItem() : elsewhere.get();
        return GuideBook.find(stack.getItem()) == null ? null : stack.getItem();
    }

    /** 얼마나 더 눌러야 하는지 마우스 위에 막대로 보인다. */
    private static void drawProgress(ScreenEvent.Render.Post event) {
        if (pointed == null)
            return;
        float done = Mth.clamp((ticks + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false))
                / HOLD_TICKS, 0, 1);
        int x = event.getMouseX() - BAR_WIDTH / 2, y = event.getMouseY() - 12;
        event.getGuiGraphics().fill(RenderType.guiOverlay(), x - 1, y - 1, x + BAR_WIDTH + 1, y + 3, BAR_BACK);
        event.getGuiGraphics().fill(RenderType.guiOverlay(), x, y, x + Math.round(BAR_WIDTH * done), y + 2, BAR_COLOR);
    }
}
