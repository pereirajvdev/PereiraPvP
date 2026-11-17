package com.pereirapvp.pvp.keystrokes.positions;

import java.util.function.Consumer;

import com.pereirapvp.pvp.keystrokes.KeystrokeOverlay;
import com.pereirapvp.pvp.keystrokes.components.RowString;
import com.pereirapvp.pvp.keystrokes.config.*;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public class PositionCardinalButton implements Renderable, GuiEventListener, LayoutElement, NarratableEntry {
    private int x;
    private int y;
    private int width;
    private int height;
    private boolean hovered;

    public PositionCardinalButton(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // Determina se o mouse está sobre o botão
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        // Load the current configuration settings.
        KeystrokesConfig config = KeystrokesConfig.loadConfig();

        // Dynamically adjust row dimensions based on the display scaling factor from the configuration.
        int updatedRowWidth = (int) (KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH);
        int updatedRowHeightSmall = (int) (KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL);
        
        while ((updatedRowWidth - 2) % 3 != 0 || (updatedRowWidth - 1) % 2 != 0) {
            updatedRowWidth++;
        }

        if (config.showCardinal) {
            RowString row = new RowString(
                    x,
                    0,
                    updatedRowWidth,
                    updatedRowHeightSmall,
                    KeystrokeOverlay.cardinal,
                    "cardinal"
            );

            // Posição Y fixa no topo do widget
            row.setY(this.y);

            // Renderiza a row
            row.render(context);

            // Ajusta o tamanho do widget
            setHeight(row.getHeight());
            setWidth(updatedRowWidth);
        } else {
            // Nenhuma row visível
            setHeight(0);
            setWidth(updatedRowWidth);
        }

        // Renderiza o fundo do botão (rosa claro)
        context.fill(
                this.x,
                this.y,
                this.x + this.width,
                this.y + this.height,
                0x50FFC0CB
        );
    }

    // Getters e setters para posição
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width)
    {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height)
    {
        this.height = height;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
    }

    @Override
    public void setFocused(boolean focused) {}

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public ScreenRectangle getRectangle()
    {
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