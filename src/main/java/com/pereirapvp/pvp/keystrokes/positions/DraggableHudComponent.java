package com.pereirapvp.pvp.keystrokes.positions;

import java.util.function.Consumer;
import java.util.function.IntSupplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/**
 * A draggable HUD element in the position editor: a preview of the real element with a colored tint on top.
 * The height comes from a supplier so a disabled element collapses to nothing and cannot be grabbed.
 */
public class DraggableHudComponent implements Renderable, GuiEventListener, LayoutElement, NarratableEntry {

    /** Draws the preview of the element with its top-left corner at ({@code x}, {@code y}). */
    @FunctionalInterface
    public interface Content {
        void render(GuiGraphics context, int x, int y);
    }

    private int x;
    private int y;
    private final int width;
    private final int tint;
    private final IntSupplier height;
    private final Content content;
    private boolean hovered;

    public DraggableHudComponent(int x, int y, int width, int tint, IntSupplier height, Content content) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.tint = tint;
        this.height = height;
        this.content = content;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        hovered = isMouseOver(mouseX, mouseY);

        int h = getHeight();
        if (h <= 0) {
            return;
        }
        content.render(context, x, y);
        context.fill(x, y, x + width, y + h, tint);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + getHeight();
    }

    @Override
    public int getX() { return x; }

    @Override
    public void setX(int x) { this.x = x; }

    @Override
    public int getY() { return y; }

    @Override
    public void setY(int y) { this.y = y; }

    @Override
    public int getWidth() { return width; }

    @Override
    public int getHeight() { return height.getAsInt(); }

    @Override
    public void setFocused(boolean focused) {}

    @Override
    public boolean isFocused() { return false; }

    @Override
    public ScreenRectangle getRectangle() {
        return GuiEventListener.super.getRectangle();
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority() {
        return hovered ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> consumer) {}

    @Override
    public void updateNarration(NarrationElementOutput builder) {}
}
