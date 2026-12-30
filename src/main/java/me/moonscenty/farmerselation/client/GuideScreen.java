package me.moonscenty.farmerselation.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.platform.InputConstants;

import org.lwjgl.glfw.GLFW;

import me.moonscenty.farmerselation.FarmersElation;
import me.moonscenty.farmerselation.guide.GuideBook;
import me.moonscenty.farmerselation.guide.GuideCategory;
import me.moonscenty.farmerselation.guide.GuideEntry;
import me.moonscenty.farmerselation.guide.GuideRecipe;
import me.moonscenty.farmerselation.guide.GuideSources;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** 요리책. 차례에서 항목을 고르면 설명과 얻는 곳, 만드는 법, 쓰이는 곳이 좌우 두 쪽에 걸쳐 이어진다. */
public class GuideScreen extends Screen {
    private static final ResourceLocation TEXTURE = FarmersElation.id("textures/gui/cookbook.png");
    private static final int BOOK_WIDTH = 312;
    private static final int BOOK_HEIGHT = 208;
    private static final int PAGE_WIDTH = 132;
    private static final int PAGE_HEIGHT = 168;
    private static final int MARGIN = 14;
    private static final int RIGHT = BOOK_WIDTH - MARGIN - PAGE_WIDTH;
    private static final int BUTTON_Y = BOOK_HEIGHT - 24;

    private static final int INK = 0xFF35271A;
    private static final int FADED = 0xFF84705A;
    private static final int ACCENT = 0xFF9B2B1F;
    private static final int RULE = 0x5584705A;
    private static final int HOVER = 0x30A0703A;
    private static final int SELECTED = 0x55A0703A;
    private static final int SLOT = 0x30402A14;

    private static final int LINE = 10;
    private static final int CELL = 18;
    private static final int CATEGORY_TOP = 18;
    private static final int CATEGORY_ROW = 13;
    private static final int ENTRY_TOP = 16;
    private static final int ENTRY_ROW = 16;
    private static final int ENTRIES = 9;
    private static final int CYCLE_MILLIS = 1000;

    /** 펼쳤던 항목과 쪽. 뒤로 가면 여기로 돌아간다. */
    private record Place(GuideEntry entry, Item item, int page) {
    }

    /** 쪽에 차례로 쌓는 조각. */
    private abstract static class Part {
        final int height;

        Part(int height) {
            this.height = height;
        }

        abstract void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY);

        /** @param x 조각의 왼쪽 위에서 잰 자리 */
        boolean click(double x, double y) {
            return false;
        }
    }

    private record Placed(Part part, int y) {
    }

    /** 보관함에서 열었으면 닫을 때 돌아갈 화면. */
    private final Screen previous;
    private final Deque<Place> history = new ArrayDeque<>();
    private final List<List<Placed>> pages = new ArrayList<>();

    private int left;
    private int top;
    private EditBox search;
    private String query = "";
    private GuideCategory category = GuideCategory.BASICS;
    private int listPage;
    private GuideEntry entry;
    private Item item;
    private int page;
    private PageButton back;
    private PageButton forward;

    private GuideScreen(Screen previous) {
        super(Component.translatable("item." + FarmersElation.MOD_ID + ".cookbook"));
        this.previous = previous;
    }

    /** 차례를 편다. */
    public static void openContents() {
        Minecraft.getInstance().setScreen(new GuideScreen(null));
    }

    /** 이 아이템의 쪽을 편다. 책에 없으면 아무 일도 하지 않는다. */
    public static void open(Item item) {
        GuideEntry entry = GuideBook.find(item);
        if (entry == null)
            return;
        Minecraft minecraft = Minecraft.getInstance();
        GuideScreen screen = new GuideScreen(minecraft.screen);
        screen.category = entry.category();
        screen.entry = entry;
        screen.item = item;
        minecraft.setScreen(screen);
    }

    @Override
    protected void init() {
        left = (width - BOOK_WIDTH) / 2;
        top = (height - BOOK_HEIGHT) / 2;
        search = new EditBox(font, left + MARGIN + 12, top + MARGIN, PAGE_WIDTH - 14, 11, title);
        search.setBordered(false);
        search.setTextColor(INK);
        search.setTextShadow(false);
        search.setMaxLength(40);
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            listPage = 0;
            updateButtons();
        });
        addRenderableWidget(search);
        back = addRenderableWidget(new PageButton(left + MARGIN, top + BUTTON_Y, false, button -> turnPage(-1), true));
        forward = addRenderableWidget(
                new PageButton(left + BOOK_WIDTH - MARGIN - 23, top + BUTTON_Y, true, button -> turnPage(1), true));
        layOut();
        updateButtons();
    }

    private void updateButtons() {
        search.visible = entry == null;
        if (entry != null)
            search.setFocused(false);
        int at = entry == null ? listPage : page;
        back.visible = at > 0;
        forward.visible = at < getPageCount() - 1;
        back.setX(left + (entry == null ? RIGHT : MARGIN));
    }

    /** 차례의 목록은 한 쪽씩, 항목은 두 쪽씩 넘긴다. */
    private int getPageCount() {
        return entry == null ? Math.max(1, Mth.positiveCeilDiv(getListed().size(), ENTRIES))
                : Mth.positiveCeilDiv(pages.size(), 2);
    }

    private void turnPage(int by) {
        if (entry == null)
            listPage = Mth.clamp(listPage + by, 0, getPageCount() - 1);
        else
            page = Mth.clamp(page + by, 0, getPageCount() - 1);
        updateButtons();
    }

    private void show(GuideEntry next, Item shown) {
        if (next == entry && shown == item)
            return;
        // 한 묶음 안에서 아이템만 바꾼 것은 뒤로 갈 곳으로 세지 않는다.
        if (next != entry)
            history.push(new Place(entry, item, page));
        go(new Place(next, shown, 0));
    }

    private void go(Place place) {
        entry = place.entry;
        item = place.item;
        layOut();
        page = Math.min(place.page, Math.max(0, getPageCount() - 1));
        updateButtons();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
    }

    private boolean goBack() {
        if (entry == null)
            return false;
        go(history.isEmpty() ? new Place(null, null, 0) : history.pop());
        return true;
    }

    /** 검색어가 있으면 갈래와 상관없이 이름이 맞는 것만 보인다. 묶음 안의 아이템 이름으로도 찾는다. */
    private List<GuideEntry> getListed() {
        String text = query.strip().toLowerCase(Locale.ROOT);
        if (text.isEmpty())
            return GuideBook.getEntries(category);
        return GuideBook.getEntries().stream().filter(listed -> matches(listed.getName(), text)
                || !listed.isChapter() && listed.items().stream().anyMatch(each -> matches(each.getDescription(), text)))
                .toList();
    }

    private static boolean matches(Component name, String text) {
        return name.getString().toLowerCase(Locale.ROOT).contains(text);
    }

    // 항목을 쪽에 나누어 담는다.

    private void layOut() {
        pages.clear();
        if (entry == null)
            return;
        List<Part> parts = new ArrayList<>();
        parts.add(new Heading(entry.getIcon(), entry.getName()));
        if (entry.isChapter())
            for (int i = 0; i < entry.paragraphs(); i++) {
                addText(parts, entry.getParagraph(i, GuideKeys.OPEN.getTranslatedKeyMessage()), INK);
                parts.add(new Gap(5));
            }
        else
            addItem(parts);
        int y = 0;
        List<Placed> current = new ArrayList<>();
        for (Part part : parts) {
            if (y + part.height > PAGE_HEIGHT) {
                pages.add(current);
                current = new ArrayList<>();
                y = 0;
            }
            if (current.isEmpty() && part instanceof Gap)
                continue;
            current.add(new Placed(part, y));
            y += part.height;
        }
        if (!current.isEmpty())
            pages.add(current);
    }

    private void addItem(List<Part> parts) {
        if (entry.items().size() > 1) {
            parts.add(new Variants(entry.items()));
            addText(parts, item.getDescription(), ACCENT);
            parts.add(new Gap(3));
        }
        Component description = GuideBook.getDescription(item);
        if (description != null) {
            addText(parts, description, INK);
            parts.add(new Gap(3));
        }
        FoodProperties food = item.getDefaultInstance().get(DataComponents.FOOD);
        if (food != null) {
            addText(parts, text("food", food.nutrition(), "%.1f".formatted(food.saturation())), FADED);
            parts.add(new Gap(3));
        }
        List<Component> lines = new ArrayList<>();
        item.appendHoverText(new ItemStack(item), Item.TooltipContext.of(minecraft.level), lines, TooltipFlag.NORMAL);
        for (Component line : lines) {
            addText(parts, line, INK);
            parts.add(new Gap(2));
        }
        List<Component> sources = GuideSources.find(entry, item, minecraft.level.registryAccess());
        if (!sources.isEmpty()) {
            parts.add(new Gap(3));
            addText(parts, text("source.title"), ACCENT);
            for (Component source : sources) {
                addText(parts, source, INK);
                parts.add(new Gap(2));
            }
        }
        for (GuideRecipe recipe : GuideRecipe.find(minecraft.level.getRecipeManager(),
                minecraft.level.registryAccess(), item)) {
            parts.add(new Gap(5));
            parts.add(new RecipePart(recipe));
        }
        List<Item> uses = GuideRecipe.findUses(minecraft.level.getRecipeManager(), minecraft.level.registryAccess(),
                item);
        for (int i = 0; i < uses.size(); i += UsesPart.COLUMNS) {
            if (i == 0)
                parts.add(new Gap(5));
            parts.add(new UsesPart(uses.subList(i, Math.min(uses.size(), i + UsesPart.COLUMNS)), i == 0));
        }
    }

    private static Component text(String key, Object... values) {
        return Component.translatable(FarmersElation.MOD_ID + ".guide." + key, values);
    }

    /** 툴팁의 색은 종이 위에서 읽기 어려워 잉크색으로 다시 칠한다. */
    private void addText(List<Part> parts, Component text, int color) {
        for (FormattedCharSequence line : font.split(FormattedText.of(text.getString()), PAGE_WIDTH))
            parts.add(new Line(line, color));
    }

    private static class Gap extends Part {
        Gap(int height) {
            super(height);
        }

        @Override
        void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        }
    }

    private class Line extends Part {
        private final FormattedCharSequence text;
        private final int color;

        Line(FormattedCharSequence text, int color) {
            super(LINE);
            this.text = text;
            this.color = color;
        }

        @Override
        void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
            graphics.drawString(font, text, x, y, color, false);
        }
    }

    private class Heading extends Part {
        private final ItemStack icon;
        private final Component name;

        Heading(Item icon, Component name) {
            super(24);
            this.icon = new ItemStack(icon);
            this.name = name;
        }

        @Override
        void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
            graphics.renderItem(icon, x, y);
            drawFitting(graphics, name, x + 20, y + 5, PAGE_WIDTH - 20, ACCENT);
            graphics.fill(x, y + 18, x + PAGE_WIDTH, y + 19, RULE);
        }
    }

    /** 폭을 넘는 이름은 줄여 쓴다. */
    private void drawFitting(GuiGraphics graphics, Component text, int x, int y, int width, int color) {
        float scale = Math.min(1, (float) width / font.width(text));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y + (1 - scale) * 4, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    /** 한 묶음에 든 것들: 수확물, 씨앗, 야생 작물, 상자 등. 누르면 그것으로 바꾼다. */
    private class Variants extends Part {
        private static final int COLUMNS = PAGE_WIDTH / CELL;

        private final List<Item> items;

        Variants(List<Item> items) {
            super(Mth.positiveCeilDiv(items.size(), COLUMNS) * CELL + 4);
            this.items = items;
        }

        @Override
        void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
            for (int i = 0; i < items.size(); i++) {
                int cellX = x + i % COLUMNS * CELL, cellY = y + i / COLUMNS * CELL;
                if (items.get(i) == item)
                    graphics.fill(cellX, cellY, cellX + CELL, cellY + CELL, SELECTED);
                drawStack(graphics, new ItemStack(items.get(i)), cellX + 1, cellY + 1, mouseX, mouseY, null);
            }
        }

        @Override
        boolean click(double x, double y) {
            int column = Mth.floor(x / CELL), index = column + Mth.floor(y / CELL) * COLUMNS;
            if (column >= COLUMNS || index >= items.size())
                return false;
            show(entry, items.get(index));
            return true;
        }
    }

    private void drawStack(GuiGraphics graphics, ItemStack stack, int x, int y, int mouseX, int mouseY,
            Component hint) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(font, stack, x, y);
        if (mouseX < x || mouseY < y || mouseX >= x + 16 || mouseY >= y + 16)
            return;
        graphics.fill(x, y, x + 16, y + 16, HOVER);
        List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, stack));
        if (hint != null)
            lines.add(hint.copy().withStyle(ChatFormatting.GRAY));
        setTooltipForNextRenderPass(lines.stream().map(Component::getVisualOrderText).toList());
    }

    /** 이 아이템으로 만드는 것 한 줄. 많으면 다음 쪽으로 이어진다. */
    private class UsesPart extends Part {
        private static final int COLUMNS = PAGE_WIDTH / CELL;
        private static final int TITLE = 11;

        private final List<Item> uses;
        private final int title;

        UsesPart(List<Item> uses, boolean titled) {
            super(CELL + (titled ? TITLE : 0));
            this.uses = uses;
            title = titled ? TITLE : 0;
        }

        @Override
        void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
            if (title > 0)
                graphics.drawString(font, text("uses"), x, y, FADED, false);
            for (int i = 0; i < uses.size(); i++)
                drawStack(graphics, new ItemStack(uses.get(i)), x + i * CELL, y + title, mouseX, mouseY, null);
        }

        @Override
        boolean click(double x, double y) {
            int column = Mth.floor(x / CELL);
            GuideEntry found = y < title || column < 0 || column >= uses.size() ? null : GuideBook.find(uses.get(column));
            if (found != null)
                show(found, uses.get(column));
            return found != null;
        }
    }

    /** 만드는 곳의 이름 아래에 재료와 결과를 그린다. 이 책에 있는 것을 누르면 그 항목으로 간다. */
    private class RecipePart extends Part {
        private static final int TITLE = 11;
        private static final int ARROW = 22;

        private record Cell(List<ItemStack> stacks, Component hint, int x, int y) {
        }

        private final GuideRecipe recipe;
        private final List<Cell> cells = new ArrayList<>();
        private final int arrowX;
        private final int arrowY;

        RecipePart(GuideRecipe recipe) {
            super(TITLE + (recipe.columns() == 0 ? 1 : Math.max(1,
                    Mth.positiveCeilDiv(recipe.inputs().size(), recipe.columns()))) * CELL);
            this.recipe = recipe;
            int columns = recipe.columns() == 0 ? recipe.inputs().size() : recipe.columns();
            int rows = Math.max(1, Mth.positiveCeilDiv(recipe.inputs().size(), Math.max(1, columns)));
            for (int i = 0; i < recipe.inputs().size(); i++)
                cells.add(new Cell(recipe.inputs().get(i), i < recipe.hints().size() ? recipe.hints().get(i) : null,
                        i % columns * CELL, TITLE + i / columns * CELL));
            arrowX = columns * CELL;
            arrowY = TITLE + (rows - 1) * CELL / 2;
            for (int i = 0; i < recipe.outputs().size(); i++)
                cells.add(new Cell(List.of(recipe.outputs().get(i)), null, arrowX + ARROW + i * CELL, arrowY));
        }

        /** 여러 가지를 쓸 수 있는 칸은 하나씩 돌아가며 보인다. */
        private ItemStack getShown(Cell cell) {
            return cell.stacks.isEmpty() ? ItemStack.EMPTY
                    : cell.stacks.get((int) (Util.getMillis() / CYCLE_MILLIS % cell.stacks.size()));
        }

        @Override
        void draw(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
            drawFitting(graphics, recipe.station().getHoverName(), x, y, PAGE_WIDTH, FADED);
            for (Cell cell : cells) {
                int cellX = x + cell.x, cellY = y + cell.y;
                graphics.fill(cellX, cellY, cellX + CELL - 1, cellY + CELL - 1, SLOT);
                ItemStack stack = getShown(cell);
                if (!stack.isEmpty())
                    drawStack(graphics, stack, cellX, cellY, mouseX, mouseY, cell.hint);
            }
            graphics.drawString(font, "→", x + arrowX + 6, y + arrowY + 4, FADED, false);
        }

        @Override
        boolean click(double x, double y) {
            for (Cell cell : cells) {
                if (x < cell.x || y < cell.y || x >= cell.x + CELL || y >= cell.y + CELL)
                    continue;
                Item target = getShown(cell).getItem();
                GuideEntry found = GuideBook.find(target);
                if (found != null)
                    show(found, target);
                return found != null;
            }
            return false;
        }
    }

    // 그리기

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.renderBackground(graphics, mouseX, mouseY, partialTicks);
        graphics.blit(TEXTURE, left, top, 0, 0, BOOK_WIDTH, BOOK_HEIGHT, BOOK_WIDTH, BOOK_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        if (entry == null)
            drawContents(graphics, mouseX, mouseY);
        else
            for (int side = 0; side < 2 && page * 2 + side < pages.size(); side++)
                for (Placed placed : pages.get(page * 2 + side))
                    placed.part.draw(graphics, left + (side == 0 ? MARGIN : RIGHT), top + MARGIN + placed.y, mouseX,
                            mouseY);
        if (entry != null) {
            Component hint = text("back");
            int x = getBackX(hint), y = top + BUTTON_Y + 3;
            graphics.drawString(font, hint, x, y, isOverBack(mouseX, mouseY) ? ACCENT : FADED, false);
        }
    }

    private int getBackX(Component hint) {
        return left + MARGIN + PAGE_WIDTH - font.width(hint);
    }

    private boolean isOverBack(double mouseX, double mouseY) {
        int x = getBackX(text("back")), y = top + BUTTON_Y;
        return entry != null && mouseX >= x - 2 && mouseX < left + MARGIN + PAGE_WIDTH + 2 && mouseY >= y
                && mouseY < y + 14;
    }

    private void drawContents(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = left + MARGIN, y = top + MARGIN;
        graphics.drawString(font, "⌕", x + 1, y - 1, FADED, false);
        graphics.fill(x, y + 11, x + PAGE_WIDTH, y + 12, RULE);
        if (query.isEmpty() && !search.isFocused())
            graphics.drawString(font, text("search"), x + 12, y, FADED, false);
        for (GuideCategory each : GuideCategory.values()) {
            int rowY = y + CATEGORY_TOP + each.ordinal() * CATEGORY_ROW;
            boolean hovered = isInRow(mouseX, mouseY, x, rowY, CATEGORY_ROW);
            if (hovered || each == category && query.isBlank())
                graphics.fill(x, rowY, x + PAGE_WIDTH, rowY + CATEGORY_ROW, hovered ? HOVER : SELECTED);
            drawSmall(graphics, each.getIcon(), x + 1, rowY + 1, 11);
            graphics.drawString(font, each.getName(), x + 16, rowY + 3, INK, false);
        }
        x = left + RIGHT;
        graphics.drawString(font, query.isBlank() ? category.getName() : text("results"), x, y, ACCENT, false);
        graphics.fill(x, y + 11, x + PAGE_WIDTH, y + 12, RULE);
        List<GuideEntry> listed = getListed();
        if (listed.isEmpty())
            graphics.drawString(font, text("no_results"), x, y + ENTRY_TOP + 3, FADED, false);
        for (int i = 0; i < ENTRIES && listPage * ENTRIES + i < listed.size(); i++) {
            GuideEntry each = listed.get(listPage * ENTRIES + i);
            int rowY = y + ENTRY_TOP + i * ENTRY_ROW;
            if (isInRow(mouseX, mouseY, x, rowY, ENTRY_ROW))
                graphics.fill(x, rowY, x + PAGE_WIDTH, rowY + ENTRY_ROW, HOVER);
            graphics.renderItem(new ItemStack(each.getIcon()), x, rowY);
            drawFitting(graphics, each.getName(), x + 20, rowY + 4, PAGE_WIDTH - 20, INK);
        }
    }

    private static void drawSmall(GuiGraphics graphics, Item icon, int x, int y, int size) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(size / 16f, size / 16f, 1);
        graphics.renderItem(new ItemStack(icon), 0, 0);
        graphics.pose().popPose();
    }

    private static boolean isInRow(double mouseX, double mouseY, int x, int y, int height) {
        return mouseX >= x && mouseX < x + PAGE_WIDTH && mouseY >= y && mouseY < y + height;
    }

    // 입력

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
            return goBack();
        if (super.mouseClicked(mouseX, mouseY, button))
            return true;
        setFocused(null);
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT)
            return false;
        if (entry == null)
            return clickContents(mouseX, mouseY);
        if (isOverBack(mouseX, mouseY))
            return goBack();
        for (int side = 0; side < 2 && page * 2 + side < pages.size(); side++) {
            double x = mouseX - left - (side == 0 ? MARGIN : RIGHT), y = mouseY - top - MARGIN;
            if (x < 0 || x >= PAGE_WIDTH)
                continue;
            for (Placed placed : pages.get(page * 2 + side))
                if (y >= placed.y && y < placed.y + placed.part.height)
                    return placed.part.click(x, y - placed.y);
        }
        return false;
    }

    private boolean clickContents(double mouseX, double mouseY) {
        for (GuideCategory each : GuideCategory.values())
            if (isInRow(mouseX, mouseY, left + MARGIN,
                    top + MARGIN + CATEGORY_TOP + each.ordinal() * CATEGORY_ROW, CATEGORY_ROW)) {
                category = each;
                listPage = 0;
                search.setValue("");
                updateButtons();
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                return true;
            }
        List<GuideEntry> listed = getListed();
        for (int i = 0; i < ENTRIES && listPage * ENTRIES + i < listed.size(); i++)
            if (isInRow(mouseX, mouseY, left + RIGHT, top + MARGIN + ENTRY_TOP + i * ENTRY_ROW, ENTRY_ROW)) {
                GuideEntry chosen = listed.get(listPage * ENTRIES + i);
                show(chosen, chosen.getIcon());
                return true;
            }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0)
            turnPage(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (super.keyPressed(key, scan, modifiers) || search.isFocused())
            return true;
        if (key == GLFW.GLFW_KEY_BACKSPACE)
            return goBack();
        if (key != GLFW.GLFW_KEY_LEFT && key != GLFW.GLFW_KEY_RIGHT) {
            if (!minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(key, scan)))
                return false;
            onClose();
            return true;
        }
        turnPage(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
        return true;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(previous);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
