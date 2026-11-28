package com.pereirapvp.pvp.configmenu;

import com.mojang.blaze3d.platform.InputConstants;
import com.pereirapvp.pvp.hitbox.Hitbox;
import com.pereirapvp.pvp.keystrokes.KeystrokePositionPresets;
import com.pereirapvp.pvp.keystrokes.KeystrokePositionPresets.ResetPositionMode;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;
import com.pereirapvp.pvp.message.QuickMessageEntry;
import com.pereirapvp.pvp.message.QuickMessagesConfig;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

public class PereiraPvpConfigScreen extends Screen {

    // =====================================================
    // LAYOUT CONSTANTS
    // =====================================================
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_WIDTH = 90;
    private static final int BUTTON_BG_WIDTH = 60;
    private static final int BUTTON_SPACING = 4;
    private static final int BUTTON_X = 180;

    private static final int PADDING = 5;
    private static final int BASE_Y = 80;

    private static final int KEY_WIDTH = 100;
    private static final int MSG_WIDTH = 200;
    private static final int ADD_WIDTH = 20;
    private static final int SPACING = 3;

    private static final int QUICK_MSG_ROW_HEIGHT = 24;
    /** Row of the first quick message on the messages page. */
    private static final int QUICK_MSG_FIRST_ROW = 3;

    private static final float TITLE_SCALE = 3.0F;

    private static final int PAGE_CONFIG = 0;
    private static final int PAGE_CUSTOM = 1;
    private static final int PAGE_MESSAGES = 2;
    private static final int PAGE_COUNT = 3;

    // =====================================================
    // STATE
    // =====================================================
    private final KeystrokesConfig config = KeystrokesConfig.get();
    private final List<QuickMessageEntry> quickMessageEntries = new ArrayList<>();
    /** True while the quick message rows on screen hold edits that are not yet in {@link QuickMessagesConfig}. */
    private boolean quickMessagesBuilt = false;

    private int page = PAGE_CONFIG;

    private boolean listeningFreeLookKey = false;
    private Button freeLookKeyButton;

    public PereiraPvpConfigScreen() {
        super(Component.literal("Configuration Menu"));
    }

    // =====================================================
    // LIFECYCLE
    // =====================================================
    @Override
    protected void init() {
        listeningFreeLookKey = false;
        freeLookKeyButton = null;

        addPageNavigation();

        switch (page) {
            case PAGE_CONFIG -> configPage();
            case PAGE_CUSTOM -> customPage();
            case PAGE_MESSAGES -> messagePage();
            default -> { }
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 60, height - 30, 120, BUTTON_HEIGHT).build());
    }

    /** Runs whenever the screen closes (Done, Escape, or another screen replacing it). */
    @Override
    public void removed() {
        commitQuickMessages();
        config.save();
    }

    private void rebuild() {
        commitQuickMessages();
        clearWidgets();
        init();
    }

    private void addPageNavigation() {
        int size = 20;
        int y = height - size - 10;

        addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(-1))
                .bounds(width - (size * 2) - 10, y, size, size).build());

        addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(1))
                .bounds(width - size - 5, y, size, size).build());
    }

    private void changePage(int delta) {
        int newPage = page + delta;
        if (newPage >= 0 && newPage < PAGE_COUNT) {
            commitQuickMessages();
            page = newPage;
            clearWidgets();
            init();
        }
    }

    // =====================================================
    // PAGE 0 - CONFIG
    // =====================================================
    private void configPage() {
        int bgX = BUTTON_X + BUTTON_WIDTH + BUTTON_SPACING;
        int row = 1;

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showDistance, () -> toggleAndSave(() -> config.showDistance = !config.showDistance),
                () -> config.showDistanceButtonBackground, () -> toggleAndSave(() -> config.showDistanceButtonBackground = !config.showDistanceButtonBackground));

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showReach, () -> toggleAndSave(() -> config.showReach = !config.showReach),
                () -> config.showReachButtonBackground, () -> toggleAndSave(() -> config.showReachButtonBackground = !config.showReachButtonBackground));

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showCoord, () -> toggleAndSave(() -> config.showCoord = !config.showCoord),
                () -> config.showCoordButtonBackground, () -> toggleAndSave(() -> config.showCoordButtonBackground = !config.showCoordButtonBackground));

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showCardinal, () -> toggleAndSave(() -> config.showCardinal = !config.showCardinal),
                () -> config.showCardinalButtonBackground, () -> toggleAndSave(() -> config.showCardinalButtonBackground = !config.showCardinalButtonBackground));

        row++;

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showIndependentAtk, () -> toggleAndSave(() -> config.showIndependentAtk = !config.showIndependentAtk),
                () -> config.showIndependentAtkButtonBackground, () -> toggleAndSave(() -> config.showIndependentAtkButtonBackground = !config.showIndependentAtkButtonBackground));

        int cpsY = rowY(row++);
        addToggleButton(BUTTON_X, cpsY, BUTTON_WIDTH, BUTTON_HEIGHT, () -> config.limitCPSEnabled,
                () -> toggleAndSave(() -> config.limitCPSEnabled = !config.limitCPSEnabled));

        EditBox maxCpsField = new EditBox(font, bgX, cpsY, BUTTON_BG_WIDTH, BUTTON_HEIGHT, Component.literal("CPS"));
        maxCpsField.setValue(String.valueOf(config.maxCPS));
        maxCpsField.setFilter(t -> t.matches("\\d{0,3}"));
        maxCpsField.setResponder(this::onCpsChanged);
        addRenderableWidget(maxCpsField);

        row++;

        addToggleButton(BUTTON_X, rowY(row++), BUTTON_WIDTH, BUTTON_HEIGHT, () -> config.showFps,
                () -> toggleAndSave(() -> config.showFps = !config.showFps));
        addToggleButton(BUTTON_X, rowY(row++), BUTTON_WIDTH, BUTTON_HEIGHT, () -> config.sprintEnabled,
                () -> toggleAndSave(() -> config.sprintEnabled = !config.sprintEnabled));
        // The hitbox toggle is intentionally not persisted: it always starts off.
        addToggleButton(BUTTON_X, rowY(row++), BUTTON_WIDTH, BUTTON_HEIGHT, () -> Hitbox.showHitbox,
                () -> Hitbox.showHitbox = !Hitbox.showHitbox);
        addFreeLookKeyButton(BUTTON_X, rowY(row), BUTTON_WIDTH, BUTTON_HEIGHT);

        // second column
        int x = width / 2;
        row = 1;
        addApplyButton(x, rowY(row++), 160, "Apply PvP Configs", OptionPresets::applyPvp);
        addApplyButton(x, rowY(row), 160, "Apply Visual Configs", OptionPresets::applyVisual);
    }

    private void addToggleRow(int x1, int x2, int row,
                              BooleanSupplier s1, Runnable t1,
                              BooleanSupplier s2, Runnable t2) {
        addToggleButton(x1, rowY(row), BUTTON_WIDTH, BUTTON_HEIGHT, s1, t1);
        addToggleButton(x2, rowY(row), BUTTON_BG_WIDTH, BUTTON_HEIGHT, s2, t2);
    }

    private void addApplyButton(int x, int y, int w, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, BUTTON_HEIGHT).build());
    }

    private void addFreeLookKeyButton(int x, int y, int w, int h) {
        String label = config.freeLookKey < 0 ? "Get Key" : formatKeyName(config.freeLookKey);

        freeLookKeyButton = Button.builder(Component.literal(label), b -> {
            listeningFreeLookKey = true;
            b.setMessage(Component.literal("Press a key..."));
        }).bounds(x, y, w, h).build();

        addRenderableWidget(freeLookKeyButton);
    }

    private void setFreeLookKey(int key) {
        config.freeLookKey = key;
        config.save();
        freeLookKeyButton.setMessage(Component.literal(formatKeyName(key)));
    }

    // =====================================================
    // PAGE 1 - CUSTOM
    // =====================================================
    private void customPage() {
        int x = BUTTON_X;
        int w = 100;
        int row = 1;

        addHexEditBox(x, rowY(row++), w, config.backgroundColor, c -> config.backgroundColor = c);
        addHexEditBox(x, rowY(row++), w, config.keyColor, c -> config.keyColor = c);
        addHexEditBox(x, rowY(row++), w, config.keyColorDistanceClose, c -> config.keyColorDistanceClose = c);
        addHexEditBox(x, rowY(row++), w, config.sprintBackgroundColor, c -> config.sprintBackgroundColor = c);
        addToggleButton(x, rowY(row++), w, BUTTON_HEIGHT, () -> config.rainbowMode,
                () -> toggleAndSave(() -> config.rainbowMode = !config.rainbowMode));
        addToggleButton(x, rowY(row++), w, BUTTON_HEIGHT, () -> config.keyShadow,
                () -> toggleAndSave(() -> config.keyShadow = !config.keyShadow));

        int resetY = rowY(row);
        int radioWidth = 48;
        addResetRadioButton(x, resetY, radioWidth, "L", ResetPositionMode.LEFT);
        addResetRadioButton(x + radioWidth + 6, resetY, radioWidth, "C", ResetPositionMode.CENTER);

        int column2 = width / 2;
        row = 1;
        addApplyButton(column2, rowY(row++), 160, "Default Custom Config", () -> {
            config.applyDefaultsCustom();
            rebuild();
        });
        addApplyButton(column2, rowY(row++), 160, "Dark Mode", () -> {
            applyColors(0x77111111, 0xFFFFFFFF, 0xFFFC0FC0, 0xAAFC0FC0);
        });
        addApplyButton(column2, rowY(row), 160, "Light Mode", () -> {
            applyColors(0x33FFFFFF, 0xFF555555, 0xFFFF0000, 0xAAFF0000);
        });
    }

    private void applyColors(int background, int key, int distanceClose, int sprintBackground) {
        config.backgroundColor = background;
        config.keyColor = key;
        config.keyColorDistanceClose = distanceClose;
        config.sprintBackgroundColor = sprintBackground;
        config.save();
        rebuild(); // refresh the color boxes
    }

    private void addResetRadioButton(int x, int y, int w, String label, ResetPositionMode mode) {
        Button button = Button.builder(Component.literal(label), b -> {
            KeystrokePositionPresets.setResetPositionMode(mode);
            rebuild();
        }).bounds(x, y, w, BUTTON_HEIGHT).build();

        button.active = KeystrokePositionPresets.resetPositionMode != mode;
        addRenderableWidget(button);
    }

    private void addHexEditBox(int x, int y, int w, int color, IntConsumer set) {
        EditBox box = new EditBox(font, x, y, w, BUTTON_HEIGHT, Component.literal("HEX"));
        box.setValue(String.format("%08X", color));
        box.setFilter(s -> s.matches("#?[0-9a-fA-F]{0,8}"));
        box.setResponder(v -> {
            String hex = v.replace("#", "");
            if (!hex.isEmpty()) {
                // The filter guarantees 1-8 hex digits, so this cannot overflow or fail.
                set.accept(Integer.parseUnsignedInt(hex, 16));
            }
        });
        addRenderableWidget(box);
    }

    // =====================================================
    // PAGE 2 - MESSAGES
    // =====================================================
    private void messagePage() {
        int x = BUTTON_X;
        int logY = rowY(1);

        addToggleButton(x, logY, 100, BUTTON_HEIGHT, () -> config.autoLogEnabled,
                () -> toggleAndSave(() -> config.autoLogEnabled = !config.autoLogEnabled));

        EditBox passwordBox = new EditBox(font, x + 104, logY, KEY_WIDTH + MSG_WIDTH + ADD_WIDTH - 96,
                BUTTON_HEIGHT, Component.literal(""));
        passwordBox.setMaxLength(256);
        passwordBox.setValue(config.autoLogPassword);
        passwordBox.setResponder(s -> config.autoLogPassword = s); // saved when the screen closes
        addRenderableWidget(passwordBox);

        quickMessageEntries.clear();
        quickMessagesBuilt = true;

        int index = QUICK_MSG_FIRST_ROW;
        for (Map.Entry<Integer, String> message : QuickMessagesConfig.getQuickMessages().entrySet()) {
            addQuickMessageRow(x, message.getKey(), message.getValue(), rowY(index++));
        }
        addQuickMessageRow(x, -1, "", rowY(index));
    }

    private void addQuickMessageRow(int x, int key, String msg, int y) {
        QuickMessageEntry e = new QuickMessageEntry(key);

        e.keyButton = Button.builder(
                Component.literal(key == -1 ? "Get Key" : formatKeyName(key)),
                b -> e.listeningKey = true
        ).bounds(x, y, KEY_WIDTH, BUTTON_HEIGHT).build();

        e.messageBox = new EditBox(font, x + KEY_WIDTH + SPACING, y, MSG_WIDTH, BUTTON_HEIGHT, Component.literal(""));
        e.messageBox.setMaxLength(256);
        e.messageBox.setValue(msg);

        e.addButton = Button.builder(
                Component.literal(key == -1 && msg.isEmpty() ? "+" : "-"),
                b -> handleAddRemove(e, x)
        ).bounds(x + KEY_WIDTH + SPACING + MSG_WIDTH + SPACING, y, ADD_WIDTH, BUTTON_HEIGHT).build();

        addRenderableWidget(e.keyButton);
        addRenderableWidget(e.messageBox);
        addRenderableWidget(e.addButton);

        quickMessageEntries.add(e);
    }

    private void handleAddRemove(QuickMessageEntry e, int x) {
        if (e.addButton.getMessage().getString().equals("+")) {
            e.addButton.setMessage(Component.literal("-"));
            addQuickMessageRow(x, -1, "", rowY(QUICK_MSG_FIRST_ROW + quickMessageEntries.size()));
        } else {
            removeWidget(e.keyButton);
            removeWidget(e.messageBox);
            removeWidget(e.addButton);
            quickMessageEntries.remove(e);
        }
        repositionQuickMessages(x);
    }

    private void repositionQuickMessages(int x) {
        int startY = rowY(QUICK_MSG_FIRST_ROW);
        for (int i = 0; i < quickMessageEntries.size(); i++) {
            QuickMessageEntry e = quickMessageEntries.get(i);
            int y = startY + i * QUICK_MSG_ROW_HEIGHT;

            e.keyButton.setPosition(x, y);
            e.messageBox.setPosition(x + KEY_WIDTH + SPACING, y);
            e.addButton.setPosition(x + KEY_WIDTH + SPACING + MSG_WIDTH + SPACING, y);
        }
    }

    /**
     * Writes the rows on screen back to the quick message store. Does nothing unless the messages page was
     * built, so closing the menu from another page can never wipe the saved messages.
     */
    private void commitQuickMessages() {
        if (!quickMessagesBuilt) {
            return;
        }
        Map<Integer, String> messages = new LinkedHashMap<>();
        for (QuickMessageEntry e : quickMessageEntries) {
            String text = e.messageBox.getValue().trim();
            if (e.key != -1 && !text.isEmpty()) {
                messages.put(e.key, text);
            }
        }
        QuickMessagesConfig.replaceAll(messages);

        quickMessageEntries.clear();
        quickMessagesBuilt = false;
    }

    // =====================================================
    // HELPERS
    // =====================================================
    private int rowY(int row) {
        return BASE_Y + row * (BUTTON_HEIGHT + PADDING);
    }

    private void addToggleButton(int x, int y, int w, int h, BooleanSupplier state, Runnable toggle) {
        addRenderableWidget(Button.builder(
                Component.literal(state.getAsBoolean() ? "On" : "Off"),
                b -> {
                    toggle.run();
                    b.setMessage(Component.literal(state.getAsBoolean() ? "On" : "Off"));
                }).bounds(x, y, w, h).build());
    }

    private void toggleAndSave(Runnable change) {
        change.run();
        config.save();
    }

    private void onCpsChanged(String value) {
        if (!value.isEmpty()) {
            // The filter allows at most 3 digits, so parsing cannot overflow.
            config.maxCPS = Math.clamp(Integer.parseInt(value), KeystrokesConfig.MIN_CPS, KeystrokesConfig.MAX_CPS);
        }
    }

    private static String formatKeyName(int key) {
        if (key < 0) {
            return "UNBOUND";
        }
        if (key >= 1000) {
            return "MOUSE " + (key - 999);
        }
        var inputKey = InputConstants.getKey(key, 0);
        if (inputKey == InputConstants.UNKNOWN) {
            return "UNKNOWN";
        }
        return inputKey.getDisplayName().getString().toUpperCase();
    }

    // =====================================================
    // INPUT
    // =====================================================
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean cancel = keyCode == InputConstants.KEY_ESCAPE;

        if (listeningFreeLookKey) {
            listeningFreeLookKey = false;
            if (cancel) {
                freeLookKeyButton.setMessage(Component.literal(formatKeyName(config.freeLookKey)));
            } else {
                setFreeLookKey(keyCode);
            }
            return true;
        }

        for (QuickMessageEntry entry : quickMessageEntries) {
            if (entry.listeningKey) {
                entry.listeningKey = false;
                if (!cancel) {
                    entry.key = keyCode;
                }
                entry.keyButton.setMessage(Component.literal(entry.key == -1 ? "Get Key" : formatKeyName(entry.key)));
                return true;
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // =====================================================
    // RENDER
    // =====================================================
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x88000000);
        renderMainTitle(g);
        g.drawString(font, getPageTitle(), 10, 70, 0xAAAAAA, false);
        renderPageLabels(g);

        super.render(g, mouseX, mouseY, delta);
    }

    private void renderMainTitle(GuiGraphics g) {
        final String title = "PEREIRA PVP";

        g.pose().pushPose();
        g.pose().scale(TITLE_SCALE, TITLE_SCALE, 1.0F);

        int textWidth = font.width(title);
        int x = (int) ((width / 2f - textWidth * TITLE_SCALE / 2f) / TITLE_SCALE);
        int y = (int) (12 / TITLE_SCALE);

        g.drawString(font, title, x, y, getRainbowTitleColor(x), true);

        g.pose().popPose();
    }

    /** Title color cycling pink -> red -> purple -> pink. */
    private static int getRainbowTitleColor(float offset) {
        float base = (System.currentTimeMillis() % 2000L) / 2000.0f;
        base += offset * (KeystrokesConfigConstants.RAINBOW_OFFSET / 100.0f);

        float startHue = 0.92f; // pink
        float endHue = 0.08f;   // red

        float hue;
        if (base < 0.5f) {
            hue = lerp(startHue, 1.0f, base * 2.0f);
        } else {
            hue = lerp(0.0f, endHue, (base - 0.5f) * 2.0f);
        }
        return Color.HSBtoRGB(hue % 1.0f, 1.0f, 1.0f);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private String getPageTitle() {
        return switch (page) {
            case PAGE_CONFIG -> "Configuration Menu";
            case PAGE_CUSTOM -> "Customizations";
            case PAGE_MESSAGES -> "Messages";
            default -> "";
        };
    }

    private void renderPageLabels(GuiGraphics g) {
        switch (page) {
            case PAGE_CONFIG -> {
                g.drawString(font, "TOGGLE", BUTTON_X, BASE_Y + 10, 0xAAAAAA, false);
                g.drawString(font, "BACKGROUND", BUTTON_X + BUTTON_WIDTH + BUTTON_SPACING, BASE_Y + 10, 0xAAAAAA, false);
                drawLabelColumn(g, new String[]{
                        "Show Player Distance:",
                        "Show Reach:",
                        "Show Coordinates:",
                        "Show Cardinals:",
                        "=========================",
                        "Show CPS:",
                        "Limit CPS:",
                        "=========================",
                        "Show FPS:",
                        "Sprint:",
                        "Hitbox:",
                        "FreeLook Key:"
                });
            }
            case PAGE_CUSTOM -> drawLabelColumn(g, new String[]{
                    "Background Color:",
                    "Text Color:",
                    "Close Distance Text Color:",
                    "Sprint Background Color",
                    "Rainbow Mode:",
                    "Text Shadow:",
                    "Reset Position:"
            });
            case PAGE_MESSAGES -> drawLabelColumn(g, new String[]{
                    "Auto Log:",
                    "=========================",
                    "Quick Messages:"
            });
            default -> { }
        }
    }

    private void drawLabelColumn(GuiGraphics g, String[] labels) {
        int row = 1;
        for (String label : labels) {
            g.drawString(font, label, 10, rowY(row++) + 5, 0xFFFFFF, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
