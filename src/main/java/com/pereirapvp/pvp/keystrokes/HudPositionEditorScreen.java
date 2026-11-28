package com.pereirapvp.pvp.keystrokes;

import com.mojang.blaze3d.platform.Window;
import com.pereirapvp.pvp.keystrokes.components.RenderableButtonNumber;
import com.pereirapvp.pvp.keystrokes.components.RenderableButtonString;
import com.pereirapvp.pvp.keystrokes.components.KeystrokeHudRow;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;
import com.pereirapvp.pvp.keystrokes.positions.DraggableHudComponent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Screen for dragging the HUD elements to new positions. */
public class HudPositionEditorScreen extends Screen {

    private static final int TINT_KEYSTROKES = 0x373dff47;
    private static final int TINT_ATK = 0x50FFA500;
    private static final int TINT_DISTANCE = 0x50FF6464;
    private static final int TINT_TEXT = 0x50FFC0CB;

    private final Screen parent;
    private final List<DraggableHudComponent> boxes = new ArrayList<>();

    private DraggableHudComponent keystrokesBox;
    private DraggableHudComponent atkBox;
    private DraggableHudComponent distanceBox;
    private DraggableHudComponent reachBox;
    private DraggableHudComponent coordBox;
    private DraggableHudComponent cardinalBox;

    private DraggableHudComponent dragged;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudPositionEditorScreen(Component title, Screen previous) {
        super(title);
        parent = previous;
    }

    @Override
    protected void init() {
        KeystrokesConfig config = KeystrokesConfig.get();
        if (!boxes.isEmpty()) {
            storePositions(config); // keep unsaved drags when the window is resized
            boxes.clear();
        }
        buildBoxes(config);

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .pos(width / 2 - 100, height - 27)
                .size(200, 20)
                .build());
    }

    private void buildBoxes(KeystrokesConfig config) {
        Minecraft client = Minecraft.getInstance();
        double guiScale = client.getWindow().getGuiScale();

        keystrokesBox = new DraggableHudComponent(
                (int) (config.keystrokesX / guiScale), (int) (config.keystrokesY / guiScale),
                KeystrokesConfigConstants.ROW_WIDTH, TINT_KEYSTROKES,
                () -> KeystrokeRows.totalHeight(config),
                (g, x, y) -> {
                    for (KeystrokeHudRow row : KeystrokeRows.build(client, config, x, y)) {
                        row.render(g);
                    }
                });

        atkBox = box(config.atkButtonX, config.atkButtonY,
                KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH, KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL,
                TINT_ATK, () -> config.showIndependentAtk,
                (g, x, y) -> new KeystrokeHudRow(x, y, KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH,
                        KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL, client.options.keyAttack).render(g));

        String zeroMeters = RenderableButtonNumber.formatMeters(0);
        distanceBox = box(config.distanceButtonX, config.distanceButtonY,
                KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH, KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL,
                TINT_DISTANCE, () -> config.showDistance,
                (g, x, y) -> new RenderableButtonNumber(x, y, KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH,
                        KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL, true, 0, zeroMeters, true, config)
                        .render(g));

        reachBox = box(config.reachButtonX, config.reachButtonY,
                KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH, KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL,
                TINT_TEXT, () -> config.showReach,
                (g, x, y) -> new RenderableButtonNumber(x, y, KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH,
                        KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL, true, 0, zeroMeters, false, config)
                        .render(g));

        coordBox = box(config.coordButtonX, config.coordButtonY,
                KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH, KeystrokesConfigConstants.COORDBUTTON_ROW_HEIGHT_NORMAL,
                TINT_TEXT, () -> config.showCoord,
                (g, x, y) -> new RenderableButtonString(x, y, KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH,
                        KeystrokesConfigConstants.COORDBUTTON_ROW_HEIGHT_NORMAL, false, KeystrokeOverlay.getCoord(), config)
                        .render(g));

        cardinalBox = box(config.cardinalButtonX, config.cardinalButtonY,
                KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH, KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL,
                TINT_TEXT, () -> config.showCardinal,
                (g, x, y) -> new RenderableButtonString(x, y, KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH,
                        KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL, false, KeystrokeOverlay.getCardinal(), config)
                        .render(g));

        // Order is also the grab priority when boxes overlap.
        boxes.addAll(List.of(keystrokesBox, atkBox, distanceBox, reachBox, coordBox, cardinalBox));
        boxes.forEach(this::addWidget);
    }

    private static DraggableHudComponent box(int x, int y, int width, int height, int tint, BooleanSupplier visible,
                                   DraggableHudComponent.Content content) {
        return new DraggableHudComponent(x, y, width, tint, () -> visible.getAsBoolean() ? height : 0, content);
    }

    /** Copies the on-screen positions into the config (in memory). */
    private void storePositions(KeystrokesConfig config) {
        double guiScale = Minecraft.getInstance().getWindow().getGuiScale();
        config.keystrokesX = (int) (keystrokesBox.getX() * guiScale);
        config.keystrokesY = (int) (keystrokesBox.getY() * guiScale);

        config.atkButtonX = atkBox.getX();
        config.atkButtonY = atkBox.getY();
        config.distanceButtonX = distanceBox.getX();
        config.distanceButtonY = distanceBox.getY();
        config.reachButtonX = reachBox.getX();
        config.reachButtonY = reachBox.getY();
        config.coordButtonX = coordBox.getX();
        config.coordButtonY = coordBox.getY();
        config.cardinalButtonX = cardinalBox.getX();
        config.cardinalButtonY = cardinalBox.getY();
    }

    @Override
    public void onClose() {
        KeystrokesConfig config = KeystrokesConfig.get();
        storePositions(config);
        config.save();
        KeystrokePositionPresets.markCustomPosition();

        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        for (DraggableHudComponent box : boxes) {
            box.render(context, mouseX, mouseY, delta);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    // The editor draws its own background above, so the default one must not be drawn a second time.
    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {}

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (dragged == null) {
            return;
        }
        Window window = Minecraft.getInstance().getWindow();
        int maxX = window.getGuiScaledWidth() - dragged.getWidth();
        int maxY = window.getGuiScaledHeight() - dragged.getHeight();

        dragged.setX(Math.max(0, Math.min((int) (mouseX - dragOffsetX), maxX)));
        dragged.setY(Math.max(0, Math.min((int) (mouseY - dragOffsetY), maxY)));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (DraggableHudComponent box : boxes) {
                if (box.isMouseOver(mouseX, mouseY)) {
                    dragged = box;
                    dragOffsetX = (int) (mouseX - box.getX());
                    dragOffsetY = (int) (mouseY - box.getY());
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragged = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
