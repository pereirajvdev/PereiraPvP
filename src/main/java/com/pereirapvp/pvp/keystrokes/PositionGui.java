package com.pereirapvp.pvp.keystrokes;

import com.pereirapvp.pvp.keystrokes.config.*;
import com.pereirapvp.pvp.keystrokes.positions.*;
import com.pereirapvp.pvp.BindManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;

public class PositionGui extends Screen
{

    public static final int ROW_SEPARATOR_SIZE = KeystrokesConfigConstants.ROW_SEPARATOR_SIZE;

    public static final int ROW_WIDTH = KeystrokesConfigConstants.ROW_WIDTH;
    public static final int ROW_HEIGHT_NORMAL = KeystrokesConfigConstants.ROW_HEIGHT_NORMAL;
    public static final int ROW_HEIGHT_SMALL = KeystrokesConfigConstants.ROW_HEIGHT_SMALL;

    private boolean dragging;
    private int dragX;
    private int dragY;

    private boolean draggingAtkButton;
    private int dragAtkX;
    private int dragAtkY;

    private boolean draggingDistanceButton;
    private int dragDistanceX;
    private int dragDistanceY;

    private boolean draggingReachButton;
    private int dragReachX;
    private int dragReachY;

    private boolean draggingCoordButton;
    private int dragCoordX;
    private int dragCoordY;

    private boolean draggingCardinalButton;
    private int dragCardinalX;
    private int dragCardinalY;

    // Represents the draggable/resizable widget displayed in the positioning GUI screen.
    private PositionWidget widget;
    private PositionAtkButton atkButton;
    private PositionDistanceButton distanceButton;
    private PositionReachButton reachButton;
    private PositionCoordButton coordButton;
    private PositionCardinalButton cardinalButton;

    private final Screen parent;

    // Constructor for the PositionGui class, sets the screen title and stores a reference to the parent screen.
    public PositionGui(Component title, Screen previous) {
        super(title); // Initializes the screen with the given title text.
        parent = previous; // Retains a reference to the screen for returning after closing this GUI.
    }

    @Override
    protected void init() {
        KeystrokesConfig config = KeystrokesConfig.loadConfig();
        Minecraft client = Minecraft.getInstance();

        if (client == null) {
            BindManager.LOGGER.error("Client was null, failed to open positioning screen.");
            return;
        }

        widget = new PositionWidget(
                (int) (KeystrokesConfigConstants.HORIZONTAL_SLIDER / client.getWindow().getGuiScale()),
                (int) (KeystrokesConfigConstants.VERTICAL_SLIDER / client.getWindow().getGuiScale()),
                200, 50
        );
        this.addWidget(widget);

        atkButton = new PositionAtkButton(
                config.atkButtonX,
                config.atkButtonY,
                KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH,
                KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL
        );
        this.addWidget(atkButton);

        distanceButton = new PositionDistanceButton(
                config.distanceButtonX,
                config.distanceButtonY,
                KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH,
                KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL
        );
        this.addWidget(distanceButton);

        reachButton = new PositionReachButton(
                config.reachButtonX,
                config.reachButtonY,
                KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH,
                KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL
        );
        this.addWidget(reachButton);

        coordButton = new PositionCoordButton(
                config.coordButtonX,
                config.coordButtonY,
                KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH,
                KeystrokesConfigConstants.COORDBUTTON_ROW_HEIGHT_NORMAL
        );
        this.addWidget(reachButton);

        cardinalButton = new PositionCardinalButton(
                config.cardinalButtonX,
                config.cardinalButtonY,
                KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH,
                KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL
        );
        this.addWidget(cardinalButton);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (button) -> onClose())
                .pos(this.width / 2 - 100, this.height - 27)
                .size(200, 20)
                .build());
    }

    public void onClose() {
        Minecraft client = Minecraft.getInstance();
        if (client == null) {
            BindManager.LOGGER.error("Failed to save position and close screen, Minecraft client was null.");
            return;
        }

        client.setScreen(parent);

        // Save the current widget position back to the configuration
        KeystrokesConfig config = KeystrokesConfig.loadConfig();

        KeystrokesConfigConstants.HORIZONTAL_SLIDER = (int) (widget.getX() * client.getWindow().getGuiScale());
        KeystrokesConfigConstants.VERTICAL_SLIDER = (int) (widget.getY() * client.getWindow().getGuiScale());

        config.atkButtonX = atkButton.getX();
        config.atkButtonY = atkButton.getY();

        config.distanceButtonY = distanceButton.getY();
        config.distanceButtonX = distanceButton.getX();

        config.reachButtonX = reachButton.getX();
        config.reachButtonY = reachButton.getY();

        config.coordButtonX = coordButton.getX();
        config.coordButtonY = coordButton.getY();

        config.cardinalButtonX = cardinalButton.getX();
        config.cardinalButtonY = cardinalButton.getY();

        config.saveConfig();
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        widget.render(context, mouseX, mouseY, delta);
        atkButton.render(context, mouseX, mouseY, delta);
        distanceButton.render(context, mouseX, mouseY, delta);
        reachButton.render(context, mouseX, mouseY, delta);
        coordButton.render(context, mouseX, mouseY, delta);
        cardinalButton.render(context, mouseX, mouseY, delta);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {}

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        // Movimentar o widget principal
        if (dragging) {
            Window window = Minecraft.getInstance().getWindow();

            int maxX = window.getGuiScaledWidth() - widget.getWidth();
            int newX = Math.max(0, Math.min((int) (mouseX - dragX), maxX));

            int maxY = window.getGuiScaledHeight() - widget.getHeight();
            int newY = Math.max(0, Math.min((int) (mouseY - dragY), maxY));

            widget.setX(newX);
            widget.setY(newY);
        }

        // Movimentar o botão de ataque
        if (draggingAtkButton) {
            Window window = Minecraft.getInstance().getWindow();

            // Calcular os novos valores com limites
            int maxAtkX = window.getGuiScaledWidth() - atkButton.getWidth();
            int maxAtkY = window.getGuiScaledHeight() - atkButton.getHeight();

            int newAtkX = Math.max(0, Math.min((int) mouseX - dragAtkX, maxAtkX));
            int newAtkY = Math.max(0, Math.min((int) mouseY - dragAtkY, maxAtkY));

            atkButton.setX(newAtkX);
            atkButton.setY(newAtkY);
        }

        // Movimentar o botão de ataque
        if (draggingDistanceButton) {
            Window window = Minecraft.getInstance().getWindow();

            // Calcular os novos valores com limites
            int maxDistanceX = window.getGuiScaledWidth() - distanceButton.getWidth();
            int maxDistanceY = window.getGuiScaledHeight() - distanceButton.getHeight();

            int newDistanceX = Math.max(0, Math.min((int) mouseX - dragDistanceX, maxDistanceX));
            int newDistanceY = Math.max(0, Math.min((int) mouseY - dragDistanceY, maxDistanceY));

            distanceButton.setX(newDistanceX);
            distanceButton.setY(newDistanceY);
        }

        // Movimentar o reach
        if (draggingReachButton) {
            Window window = Minecraft.getInstance().getWindow();

            // Calcular os novos valores com limites
            int maxReachX = window.getGuiScaledWidth() - reachButton.getWidth();
            int maxReachY = window.getGuiScaledHeight() - reachButton.getHeight();

            int newReachX = Math.max(0, Math.min((int) mouseX - dragReachX, maxReachX));
            int newReachY = Math.max(0, Math.min((int) mouseY - dragReachY, maxReachY));

            reachButton.setX(newReachX);
            reachButton.setY(newReachY);
        }

        // Movimentar o coord
        if (draggingCoordButton) {
            Window window = Minecraft.getInstance().getWindow();

            // Calcular os novos valores com limites
            int maxCoordX = window.getGuiScaledWidth() - coordButton.getWidth();
            int maxCoordY = window.getGuiScaledHeight() - coordButton.getHeight();

            int newCoordX = Math.max(0, Math.min((int) mouseX - dragCoordX, maxCoordX));
            int newCoordY = Math.max(0, Math.min((int) mouseY - dragCoordY, maxCoordY));

            coordButton.setX(newCoordX);
            coordButton.setY(newCoordY);
        }

        // Movimentar o cardinal
        if (draggingCardinalButton) {
            Window window = Minecraft.getInstance().getWindow();

            // Calcular os novos valores com limites
            int maxCardinalX = window.getGuiScaledWidth() - cardinalButton.getWidth();
            int maxCardinalY = window.getGuiScaledHeight() - cardinalButton.getHeight();

            int newCardinalX = Math.max(0, Math.min((int) mouseX - dragCardinalX, maxCardinalX));
            int newCardinalY = Math.max(0, Math.min((int) mouseY - dragCardinalY, maxCardinalY));

            cardinalButton.setX(newCardinalX);
            cardinalButton.setY(newCardinalY);
        }
    }

    /**
     * Handles mouse click events. Initiates dragging if the left mouse button (button 0) is clicked
     * over the main widget or the independent attack button.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            
            if (isHoveringOverWidget(mouseX, mouseY)) {
                dragging = true;
                dragX = (int) (mouseX - widget.getX());
                dragY = (int) (mouseY - widget.getY());
                return true;
            }

            if (isHoveringOverAtk(mouseX, mouseY)) {
                draggingAtkButton = true;
                dragAtkX = (int) (mouseX - atkButton.getX());
                dragAtkY = (int) (mouseY - atkButton.getY());
                return true;
            }

            if (isHoveringOverDistance(mouseX, mouseY)) {
                draggingDistanceButton = true;
                dragDistanceX = (int) (mouseX - distanceButton.getX());
                dragDistanceY = (int) (mouseY - distanceButton.getY());
                return true;
            }

            if (isHoveringOverReach(mouseX, mouseY)) {
                draggingReachButton = true;
                dragReachX = (int) (mouseX - reachButton.getX());
                dragReachY = (int) (mouseY - reachButton.getY());
                return true;
            }

            if (isHoveringOverCoord(mouseX, mouseY)) {
                draggingCoordButton = true;
                dragCoordX = (int) (mouseX - coordButton.getX());
                dragCoordY = (int) (mouseY - coordButton.getY());
                return true;
            }

            if (isHoveringOverCardinal(mouseX, mouseY)) {
                draggingCardinalButton = true;
                dragCardinalX = (int) (mouseX - cardinalButton.getX());
                dragCardinalY = (int) (mouseY - cardinalButton.getY());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * Handles mouse release events. Resets the dragging states when the left mouse button (button 0) is released.
     */
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
            draggingAtkButton = false;
            draggingDistanceButton = false;
            draggingReachButton = false;
            draggingCoordButton = false;
            draggingCardinalButton = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    /**
     * Checks if the mouse is hovering over the main widget.
     *
     * @param mouseX The current X-coordinate of the mouse.
     * @param mouseY The current Y-coordinate of the mouse.
     * @return True if the mouse is within the widget's bounds, False otherwise.
     */

    public boolean isHoveringOverWidget(double mouseX, double mouseY) {
        return mouseX > widget.getX() && mouseX < widget.getX() + widget.getWidth() && mouseY > widget.getY() && mouseY < widget.getY() + widget.getHeight();
    }

    public boolean isHoveringOverAtk(double mouseX, double mouseY) {
        return mouseX > atkButton.getX() && mouseX < atkButton.getX() + atkButton.getWidth() && mouseY > atkButton.getY() && mouseY < atkButton.getY() + atkButton.getHeight();
    }

    public boolean isHoveringOverDistance(double mouseX, double mouseY) {
        return mouseX > distanceButton.getX() && mouseX < distanceButton.getX() + distanceButton.getWidth() && mouseY > distanceButton.getY() && mouseY < distanceButton.getY() + distanceButton.getHeight();
    }

    public boolean isHoveringOverReach(double mouseX, double mouseY) {
        return mouseX > reachButton.getX() && mouseX < reachButton.getX() + reachButton.getWidth() && mouseY > reachButton.getY() && mouseY < reachButton.getY() + reachButton.getHeight();
    }

    public boolean isHoveringOverCoord(double mouseX, double mouseY) {
        return mouseX > coordButton.getX() && mouseX < coordButton.getX() + coordButton.getWidth() && mouseY > coordButton.getY() && mouseY < coordButton.getY() + coordButton.getHeight();
    }

    public boolean isHoveringOverCardinal(double mouseX, double mouseY) {
        return mouseX > cardinalButton.getX() && mouseX < cardinalButton.getX() + cardinalButton.getWidth() && mouseY > cardinalButton.getY() && mouseY < cardinalButton.getY() + cardinalButton.getHeight();
    }   
}