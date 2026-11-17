package com.pereirapvp.pvp.configmenu;

import com.mojang.blaze3d.platform.InputConstants;
import com.pereirapvp.pvp.BindManager;
import com.pereirapvp.pvp.SendMessageClient;
import com.pereirapvp.pvp.hitbox.Hitbox;
import com.pereirapvp.pvp.keystrokes.KeystrokesPositionDefault;
import com.pereirapvp.pvp.keystrokes.KeystrokesPositionDefault.ResetPositionMode;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;
import com.pereirapvp.pvp.message.QuickMessageEntry;
import com.pereirapvp.pvp.message.QuickMessagesConfig;
import com.pereirapvp.pvp.message.SendMessage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Options;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.server.level.ParticleStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.awt.Color;


public class ConfigScreenPereira extends Screen {

    // =====================================================
    // CONSTANTS EXCLUSIVE FROM SCREEN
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

    private static final float TITLE_SCALE = 3.0F;

    // =====================================================
    // STATE
    // =====================================================
    private final KeystrokesConfig config = KeystrokesConfig.loadConfig();
    private final List<QuickMessageEntry> quickMessageEntries = new ArrayList<>();

    private EditBox maxCpsField;

    private int page = 0;
    private static final int MAX_PAGES = 3;

    private boolean listeningFreeLookKey = false;
    private Button freeLookKeyButton;

    public ConfigScreenPereira() {
        super(Component.literal("Configuration Menu"));
    }

    // =====================================================
    // INIT
    // =====================================================
    @Override
    protected void init() {

        QuickMessagesConfig.load();
        SendMessage.syncFromConfig();

        addPageNavigation();

        switch (page) {
            case 0 -> configPage();
            case 1 -> customPage();
            case 2 -> messagePage();
        }

        addDoneButton();
    }

    // =====================================================
    // PAGE NAVIGATION
    // =====================================================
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
        if (newPage >= 0 && newPage < MAX_PAGES) {
            page = newPage;
            clearWidgets();
            init();
        }
    }

    private void addDoneButton() {
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
            saveQuickMessagesFromUI();
            BindManager.reload();
            Minecraft.getInstance().setScreen(null);
        }).bounds(width / 2 - 60, height - 30, 120, BUTTON_HEIGHT).build());
    }

    // =====================================================
    // PAGE 0 - CONFIG
    // =====================================================
    private void configPage() {
        int bgX = BUTTON_X + BUTTON_WIDTH + BUTTON_SPACING;

        int row = 1;

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showDistance, this::toggleLabelDistance,    
                () -> config.showDistanceButtonBackground, this::toggleLabelBackground);

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showReach, this::toggleReachButton,
                () -> config.showReachButtonBackground, this::toggleReachButtonBackground);

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showCoord, this::toggleCoord,
                () -> config.showCoordButtonBackground, this::toggleCoordBackground);
                
        addToggleRow(BUTTON_X, bgX, row++, () -> config.showCardinal, this::toggleCardinal, 
                () -> config.showCardinalButtonBackground, this::toggleCardinalBackground);
        
        row++;

        addToggleRow(BUTTON_X, bgX, row++, () -> config.showIndependentAtk, this::toggleAtkButton,
                () -> config.showIndependentAtkButtonBackground, this::toggleAtkButtonBackground);

        int cpsY = rowY(row++);
        addToggleButton(BUTTON_X, cpsY, BUTTON_WIDTH, BUTTON_HEIGHT, () -> config.limitCPSEnabled, this::toggleLimitCPS);

        maxCpsField = new EditBox(font, BUTTON_X + BUTTON_WIDTH + BUTTON_SPACING, cpsY, BUTTON_BG_WIDTH, BUTTON_HEIGHT, Component.literal("CPS"));
        maxCpsField.setValue(String.valueOf(config.maxCPS));
        maxCpsField.setFilter(t -> t.matches("\\d*"));
        maxCpsField.setResponder(this::onCpsChanged);
        addRenderableWidget(maxCpsField);

        row++;

        addToggleButton(BUTTON_X, rowY(row++), BUTTON_WIDTH, BUTTON_HEIGHT, () -> config.showFps, this::toggleFps);
        addToggleButton(BUTTON_X, rowY(row++), BUTTON_WIDTH, BUTTON_HEIGHT, () -> config.sprintEnabled, this::toggleSprint);
        addToggleButton(BUTTON_X, rowY(row++), BUTTON_WIDTH, BUTTON_HEIGHT, () -> Hitbox.showHitbox, this::toggleHitboxDisplay);
        addGetKeyButton(
            BUTTON_X,
            rowY(row++),
            BUTTON_WIDTH,
            BUTTON_HEIGHT,
            () -> config.freeLookKey,
            key -> {
                config.freeLookKey = key;
                config.saveConfig();
            }
        );
        
        // =====================================================
        //  NEW COLUMN
        // =====================================================
        row = 1;
        int x = this.width / 2;

        addApplyButton(x, rowY(row++), 160, BUTTON_HEIGHT, "Apply PvP Configs", this::applyPvpConfigs);       
        addApplyButton(x, rowY(row++), 160, BUTTON_HEIGHT, "Apply Visual Configs", this::applyVisualConfig);
    }

    private void addToggleRow(int x1, int x2, int row,
                              BooleanSupplier s1, Runnable t1,
                              BooleanSupplier s2, Runnable t2) {
        addToggleButton(x1, rowY(row), BUTTON_WIDTH, BUTTON_HEIGHT, s1, t1);
        addToggleButton(x2, rowY(row), BUTTON_BG_WIDTH, BUTTON_HEIGHT, s2, t2);
    }

    private void addApplyButton(int x, int y, int w, int h, String bt, Runnable t) {
        addRenderableWidget(
            Button.builder(
                Component.literal(bt),
                b -> t.run()
            ).bounds(x, y, w, h).build()
        );
    }
    
    private void addGetKeyButton(
            int x, int y, int w, int h,
            IntSupplier currentKey,
            IntConsumer onKeySet
    ) {
        String label = currentKey.getAsInt() < 0
                ? "Get Key"
                : formatKeyName(currentKey.getAsInt());

        freeLookKeyButton = Button.builder(
                Component.literal(label),
                b -> {
                    listeningFreeLookKey = true;
                    b.setMessage(Component.literal("Press a key..."));
                }
        ).bounds(x, y, w, h).build();

        addRenderableWidget(freeLookKeyButton);
    }

    private void setFreeLookKey(int key) {
        config.freeLookKey = key;
        config.saveConfig();

        if (freeLookKeyButton != null) {
            freeLookKeyButton.setMessage(
                Component.literal(formatKeyName(key))
            );
        }
    }


    // =====================================================
    // PAGE 1 - CUSTOM
    // =====================================================
    private void customPage() {
        int x = 180;
        int w = 100;
        int row = 1;

        addHexEditBox(x, rowY(row++), w, BUTTON_HEIGHT, config.backgroundColor, c -> config.backgroundColor = c);
        addHexEditBox(x, rowY(row++), w, BUTTON_HEIGHT, config.keyColor, c -> config.keyColor = c);
        addHexEditBox(x, rowY(row++), w, BUTTON_HEIGHT, config.keyColorDistanceClose, c -> config.keyColorDistanceClose = c);
        addHexEditBox(x, rowY(row++), w, BUTTON_HEIGHT, config.sprintBackgroundColor, c -> config.sprintBackgroundColor = c);
        addToggleButton(x, rowY(row++), w, BUTTON_HEIGHT,
                () -> config.rainbowMode,
                () -> toggleAndSave(() -> config.rainbowMode = !config.rainbowMode));

        addToggleButton(x, rowY(row), w, BUTTON_HEIGHT,
                () -> config.keyShadow,
                () -> toggleAndSave(() -> config.keyShadow = !config.keyShadow));
        
        row++;
        int resetY = rowY(row);
        int w_radio = 48;

        addResetRadioButton(x, resetY, w_radio, BUTTON_HEIGHT, "L", ResetPositionMode.LEFT);
        addResetRadioButton(x + w_radio + 6, resetY, w_radio, BUTTON_HEIGHT, "C", ResetPositionMode.CENTER);

        row = 1;
        int newColumnX = this.width / 2;

        addApplyButton(newColumnX, rowY(row++), 160, BUTTON_HEIGHT, "Default Custom Config", () -> config.applyDefaultsCustom());
        addApplyButton(
                newColumnX, rowY(row++), 160, BUTTON_HEIGHT, "Dark Mode",
                () -> {
                    config.backgroundColor = 0x77111111;
                    config.keyColor = 0xFFFFFFFF;
                    config.keyColorDistanceClose = 0xFFFC0FC0;
                    config.sprintBackgroundColor = 0xAAFC0FC0;

                    config.saveConfig();
                }
        );

        addApplyButton(
                newColumnX, rowY(row++), 160, BUTTON_HEIGHT, "Light Mode",
                () -> {
                    config.backgroundColor = 0x33FFFFFF;
                    config.keyColor = 0xFF555555;
                    config.keyColorDistanceClose = 0xFFFF0000;
                    config.sprintBackgroundColor = 0xAAFF0000;

                    config.saveConfig();
                }
        );
    }

    // =====================================================
    // PAGE 2 - MESSAGES
    // =====================================================
    private void messagePage() {
        int x = 180;
        int row = 1;

        int logY = rowY(row++);
        addToggleButton(x, logY, 100, BUTTON_HEIGHT, () -> config.autoLogEnabled, this::toggleAutoLog);

        addEditBox(x + 104, logY,
                KEY_WIDTH + MSG_WIDTH + ADD_WIDTH - 96,
                BUTTON_HEIGHT,
                config.autoLogPassword,
                s -> config.autoLogPassword = s);

        quickMessageEntries.clear();
        
        row++;
        
        AtomicInteger index = new AtomicInteger(row);

        QuickMessagesConfig.getQuickMessages()
                .forEach((key, msg) ->
                        addQuickMessageRow(x, key, msg, rowY(index.getAndIncrement())));

        addQuickMessageRow(x, -1, "", rowY(index.get()));
    }

    // =====================================================
    // QUICK MESSAGE
    // =====================================================
    private void addQuickMessageRow(int x, int key, String msg, int y) {
        QuickMessageEntry e = new QuickMessageEntry(key);

        e.keyButton = Button.builder(
            Component.literal(key == -1 ? "Get Key" : formatKeyName(key)),
            b -> e.listeningKey = true
        ).bounds(x, y, KEY_WIDTH, BUTTON_HEIGHT).build();

        e.messageBox = new EditBox(font, x + KEY_WIDTH + SPACING, y, MSG_WIDTH, BUTTON_HEIGHT, Component.literal(""));
        e.messageBox.setValue(msg);
        e.messageBox.setResponder(t -> {
            if (e.key != -1) QuickMessagesConfig.set(e.key, t);
        });

        e.addButton = Button.builder(
                Component.literal((key == -1 && msg.isEmpty()) ? "+" : "-"),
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
            addQuickMessageRow(x, -1, "", rowY(quickMessageEntries.size() + 2));
        } else {
            if (e.key != -1) QuickMessagesConfig.remove(e.key);
            removeWidget(e.keyButton);
            removeWidget(e.messageBox);
            removeWidget(e.addButton);
            quickMessageEntries.remove(e);
        }
        repositionQuickMessages(x);
    }

    private void repositionQuickMessages(int x) {
        int startY = rowY(3);
        for (int i = 0; i < quickMessageEntries.size(); i++) {
            QuickMessageEntry e = quickMessageEntries.get(i);
            int y = startY + i * QUICK_MSG_ROW_HEIGHT;

            e.keyButton.setPosition(x, y);
            e.messageBox.setPosition(x + KEY_WIDTH + SPACING, y);
            e.addButton.setPosition(x + KEY_WIDTH + SPACING + MSG_WIDTH + SPACING, y);
        }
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

    private void toggleAndSave(Runnable r) {
        r.run();
        config.saveConfig();
    }

    private void addResetRadioButton(int x, int y, int w, int h,
                                     String label, ResetPositionMode mode) {

        boolean active = KeystrokesPositionDefault.resetPositionMode == mode;

        Button button = Button.builder(
                Component.literal(label),
                b -> {
                    KeystrokesPositionDefault.setResetPositionMode(mode);
                    this.clearWidgets();
                    this.init();
                }
        ).bounds(x, y, w, h).build();

        button.active = !active;
        this.addRenderableWidget(button);
    }

    private EditBox addHexEditBox(int x, int y, int w, int h, int color, IntConsumer set) {
        EditBox box = new EditBox(font, x, y, w, h, Component.literal("HEX"));
        box.setValue(String.format("%08X", color));
        box.setFilter(s -> s.matches("#?[0-9a-fA-F]{0,8}"));
        box.setResponder(v -> {
            try {
                int c = (int) Long.parseLong(v.replace("#", ""), 16);
                set.accept(c);
                config.saveConfig();
            } catch (Exception ignored) {}
        });
        addRenderableWidget(box);
        return box;
    }

    private void addEditBox(int x, int y, int w, int h, String value, Consumer<String> set) {
        EditBox box = new EditBox(font, x, y, w, h, Component.literal(""));
        box.setValue(value);
        box.setResponder(v -> {
            set.accept(v);
            config.saveConfig();
        });
        addRenderableWidget(box);
    }

    private void saveQuickMessagesFromUI() {
        QuickMessagesConfig.clear();
        for (QuickMessageEntry e : quickMessageEntries) {
            String t = e.messageBox.getValue().trim();
            if (e.key != -1 && !t.isEmpty()) {
                QuickMessagesConfig.set(e.key, t);
            }
        }
        QuickMessagesConfig.save();
    }

    private int getRainbowTitleColor(float offset) {
        long time = System.currentTimeMillis();

        // Velocidade base
        float base = (time % 2000L) / 2000.0f;

        // Offset horizontal
        base += offset * (KeystrokesConfigConstants.RAINBOW_OFFSET / 100.0f);

        // Intervalo de cores:
        // Vermelho (0.00) → Roxo (0.78) → Rosa (0.92) → Vermelho
        float startHue = 0.92f; // rosa
        float endHue   = 0.08f; // vermelho

        float hue;
        if (base < 0.5f) {
            // rosa → vermelho
            hue = lerp(startHue, 1.0f, base * 2.0f);
        } else {
            // vermelho → roxo → rosa
            hue = lerp(0.0f, endHue, (base - 0.5f) * 2.0f);
        }

        hue %= 1.0f;

        return Color.HSBtoRGB(hue, 1.0f, 1.0f);
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {

        // Cancela captura, NÃO altera a tecla
        if (keyCode == InputConstants.KEY_ESCAPE && listeningFreeLookKey) {
            listeningFreeLookKey = false;
            freeLookKeyButton.setMessage(
                Component.literal(formatKeyName(config.freeLookKey))
            );
            return true;
        }

        // =========================
        // FREE LOOK KEY
        // =========================
        if (listeningFreeLookKey) {
            listeningFreeLookKey = false;
            setFreeLookKey(keyCode);
            return true;
        }

        // =========================
        // QUICK MESSAGES
        // =========================
        for (QuickMessageEntry entry : quickMessageEntries) {
            if (entry.listeningKey) {

                entry.key = keyCode;
                entry.listeningKey = false;

                entry.keyButton.setMessage(
                    Component.literal(formatKeyName(keyCode))
                );

                String text = entry.messageBox.getValue().trim();
                if (!text.isEmpty()) {
                    QuickMessagesConfig.set(keyCode, text);
                }

                return true;
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }


    private String formatKeyName(int key) {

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

    private void applyPvpConfigs() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;

        var options = mc.options;

        // ======================
        // CAMERA / VISUAL
        // ======================
        options.bobView().set(false);
        options.fovEffectScale().set(0.0D);
        options.damageTiltStrength().set(0.0D);
        options.smoothCamera = false;

        // ======================
        // MOVEMENT
        // ======================
        options.autoJump().set(false);

        // ======================
        // PERFORMANCE / CLARITY
        // ======================
        options.entityShadows().set(false);

        options.save();

        SendMessageClient.sendMessage(
            "§a[PvP Configs] §7applied successfully!"
        );
    }
    
    private void applyVisualConfig() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;

        Options options = mc.options;

        // DISTANCE
        options.renderDistance().set(6);
        options.simulationDistance().set(5);
        options.entityDistanceScaling().set(0.5D);

        // GRAPHICS
        options.graphicsMode().set(GraphicsStatus.FAST);
        options.ambientOcclusion().set(false);
        options.cloudStatus().set(CloudStatus.OFF);
        options.particles().set(ParticleStatus.MINIMAL);
        options.biomeBlendRadius().set(0);
        options.mipmapLevels().set(0);

        // EFFECTS
        options.screenEffectScale().set(0.0D);
        options.fovEffectScale().set(0.0D);
        options.damageTiltStrength().set(0.0D);
        options.darknessEffectScale().set(0.0D);

        // PERFORMANCE
        options.enableVsync().set(false);
        options.framerateLimit().set(260);

        // INPUT
        options.rawMouseInput().set(true);

        // AUDIO
        options.directionalAudio().set(false);

        options.save();

        SendMessageClient.sendMessage(
            "§a[Visual Configs] §7FPS preset applied!"
        );
    }

    // =====================================================
    // TOGGLES
    // =====================================================
    private void toggleLabelDistance() { toggleAndSave(() -> config.showDistance = !config.showDistance); }
    private void toggleLabelBackground() { toggleAndSave(() -> config.showDistanceButtonBackground = !config.showDistanceButtonBackground); }
    private void toggleAtkButton() { toggleAndSave(() -> config.showIndependentAtk = !config.showIndependentAtk); }
    private void toggleAtkButtonBackground() { toggleAndSave(() -> config.showIndependentAtkButtonBackground = !config.showIndependentAtkButtonBackground); }
    private void toggleReachButton() { toggleAndSave(() -> config.showReach = !config.showReach); }
    private void toggleReachButtonBackground() { toggleAndSave(() -> config.showReachButtonBackground = !config.showReachButtonBackground); }
    private void toggleSprint() { toggleAndSave(() -> config.sprintEnabled = !config.sprintEnabled); }
    private void toggleLimitCPS() { toggleAndSave(() -> config.limitCPSEnabled = !config.limitCPSEnabled); }
    private void toggleFps() { toggleAndSave(() -> config.showFps = !config.showFps); }
    private void toggleAutoLog() { toggleAndSave(() -> config.autoLogEnabled = !config.autoLogEnabled); }
    private void toggleHitboxDisplay() { Hitbox.showHitbox = !Hitbox.showHitbox; }
    private void toggleCoord() { config.showCoord = !config.showCoord; }
    private void toggleCardinal() { config.showCardinal = !config.showCardinal; }
    private void toggleCoordBackground() { toggleAndSave(() -> config.showCoordButtonBackground = !config.showCoordButtonBackground); }
    private void toggleCardinalBackground() { toggleAndSave(() -> config.showCardinalButtonBackground = !config.showCardinalButtonBackground); }
    
    private void onCpsChanged(String v) {
        if (!v.isEmpty()) {
            config.maxCPS = Integer.parseInt(v);
            config.saveConfig();
        }
    }

    // =====================================================
    // RENDER
    // =====================================================    
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g);
        renderMainTitle(g);
        renderPageTitle(g);
        renderPageLabels(g);

        super.render(g, mouseX, mouseY, delta);
    }

    private void renderBackground(GuiGraphics g) {
        g.fill(0, 0, this.width, this.height, 0x88000000);
    }

    private void renderMainTitle(GuiGraphics g) {
        final String title = "PEREIRA PVP";

        g.pose().pushPose();

        g.pose().scale(TITLE_SCALE, TITLE_SCALE, 1.0F);

        int textWidth = font.width(title);
        int x = (int) ((width / 2f - textWidth * TITLE_SCALE / 2f) / TITLE_SCALE);
        int y = (int) (12 / TITLE_SCALE);

        int color = getRainbowTitleColor(x);

        g.drawString(font, title, x, y, color, true);

        g.pose().popPose();
    }

    private void renderPageTitle(GuiGraphics g) {
        g.drawString(
            font,
            getPageTitle(),
            10,
            70,
            0xAAAAAA,
            false
        );
    }

    private String getPageTitle() {
        return switch (page) {
            case 0 -> "Configuration Menu";
            case 1 -> "Customizations";
            case 2 -> "Messages";
            default -> "";
        };
    }

    private void renderPageLabels(GuiGraphics g) {
        switch (page) {
            case 0 -> renderConfigLabels(g);
            case 1 -> renderCustomLabels(g);
            case 2 -> renderMessageLabels(g);
        }
    }

    private void renderConfigLabels(GuiGraphics g) {
        int row = 1;

        // Headers
        g.drawString(font, "TOGGLE", BUTTON_X, BASE_Y + 10, 0xAAAAAA, false);
        g.drawString(
            font,
            "BACKGROUND",
            BUTTON_X + BUTTON_WIDTH + BUTTON_SPACING,
            BASE_Y + 10,
            0xAAAAAA,
            false
        );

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
        }, row);
    }

    private void renderCustomLabels(GuiGraphics g) {
        drawLabelColumn(g, new String[]{
            "Background Color:",
            "Text Color:",
            "Close Distance Text Color:",
            "Sprint Background Color",
            "Rainbow Mode:",
            "Text Shadow:",
            "Reset Position:"
        }, 1);
    }

    private void renderMessageLabels(GuiGraphics g) {
        drawLabelColumn(g, new String[]{
            "Auto Log:",
            "=========================",
            "Quick Messages:"
        }, 1);
    }

    private void drawLabelColumn(GuiGraphics g, String[] labels, int startRow) {
        int row = startRow;

        for (String label : labels) {
            g.drawString(
                font,
                label,
                10,
                rowY(row) + 5,
                0xFFFFFF,
                false
            );
            row++;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
