package com.pereirapvp.pvp.keystrokes.positions;

import java.util.ArrayList;
import java.util.function.Consumer;

import com.pereirapvp.pvp.BindManager;
import com.pereirapvp.pvp.keystrokes.config.*;
import com.pereirapvp.pvp.keystrokes.PositionGui;
import com.pereirapvp.pvp.keystrokes.components.Row;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public class PositionWidget implements Renderable, GuiEventListener, LayoutElement, NarratableEntry {
    protected int width;
    protected int height;
    private int x;
    private int y;

    private boolean focused;
    protected boolean hovered;

    public PositionWidget(int x, int y, int width, int height)
    {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Renders the widget on the screen, along with all associated rows. Calculates and adjusts layout dynamically.
     *
     * @param context The rendering context.
     * @param mouseX  The current X-coordinate of the mouse.
     * @param mouseY  The current Y-coordinate of the mouse.
     * @param delta   The tick delta for smoother animations.
     */
    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // Determine if the mouse is currently hovering over the widget based on its dimensions and mouse position.
        this.hovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;

        // Load the current configuration settings.
        KeystrokesConfig config = KeystrokesConfig.loadConfig();
        Minecraft client = Minecraft.getInstance();

        // Check and log an error if the Minecraft client is unavailable.
        if (client == null) {
            BindManager.LOGGER.error("Client was null, making all renders fail.");
            return;
        }

        ArrayList<Row> unfinishedRows = new ArrayList<>();

        // Dynamically adjust row dimensions based on the display scaling factor from the configuration.
        int updatedRowWidth = PositionGui.ROW_WIDTH;
        int updatedRowHeightNormal = PositionGui.ROW_HEIGHT_NORMAL;
        int updatedRowHeightSmall = PositionGui.ROW_HEIGHT_SMALL;

        // Ensure row widths align properly for grid-like rendering.
        while ((updatedRowWidth - 2) % 3 != 0 || (updatedRowWidth - 1) % 2 != 0) {
            updatedRowWidth++;
        }

        // Add movement key rows to the list if the movement display is enabled in the configuration.
        if (config.showMovement) {
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, null, client.options.keyUp, null));
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, client.options.keyLeft, client.options.keyDown, client.options.keyRight));
        }

        // Add click key rows if the click display is enabled.
        if (config.showClick) {
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, client.options.keyAttack, client.options.keyUse));
        }

        // Add jump key row if the jump display is enabled.
        if (config.showJump) {
            unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightSmall, client.options.keyJump));
        }

        // Process each row to compute its position and height dynamically.
        ArrayList<Row> rows = new ArrayList<>();
        for (int i = 0; i < unfinishedRows.size(); i++) {
            Row row = unfinishedRows.get(i);
            // Compute the vertical position of the row, taking spacing and the heights of previous rows into account.
            int height = this.y + PositionGui.ROW_SEPARATOR_SIZE * i;
            for (int j = 0; j < i; j++) {
                height += rows.get(j).getHeight();
            }
            row.setY(height);
            rows.add(row); // Add the processed row to the list of final rows.
        }

        // Render all processed rows to the screen.
        for (Row row : rows) {
            row.render(context);
        }

        // Calculate the total height of all rows combined and update the widget's height.
        int rowHeight = 0;
        for (Row row : rows) {
            rowHeight += row.getHeight();
        }
        setHeight(rowHeight);

        // Update the widget's width to the dynamically adjusted row width.
        setWidth(updatedRowWidth);

        // Fill the background of the widget with a semi-transparent green color.
        context.fill(this.x, this.y, this.x + updatedRowWidth, rows.get(rows.size() - 1).getY() + rows.get(rows.size() - 1).getHeight(), 0x373dff47);
    }

    /**
     * Determines if the mouse is hovering over the widget based on its current position.
     *
     * @param mouseX The X-coordinate of the mouse.
     * @param mouseY The Y-coordinate of the mouse.
     * @return True if the mouse is within widget bounds, False otherwise.
     */
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= (double) this.getX() && mouseY >= (double) this.getY() && mouseX < (double) (this.getX() + this.width) && mouseY < (double) (this.getY() + this.height);
    }

    @Override
    public void setFocused(boolean focused)
    {
        this.focused = focused;
    }

    @Override
    public boolean isFocused()
    {
        return this.focused;
    }

    public boolean isHovered()
    {
        return this.hovered;
    }

    @Override
    public ScreenRectangle getRectangle()
    {
        return GuiEventListener.super.getRectangle();
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority()
    {
        if (this.isFocused())
        {
            return NarratableEntry.NarrationPriority.FOCUSED;
        }
        else
        {
            return this.hovered ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
        }
    }

    @Override
    public void setX(int x) {
        this.x = x;
    }

    @Override
    public void setY(int y) {
        this.y = y;
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public int getY() {
        return this.y;
    }

    public void setWidth(int width)
    {
        this.width = width;
    }

    @Override
    public int getWidth()
    {
        return this.width;
    }

    public void setHeight(int height)
    {
        this.height = height;
    }

    @Override
    public int getHeight()
    {
        return this.height;
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> consumer) {}

    @Override
    public void updateNarration(NarrationElementOutput builder) {}
}
