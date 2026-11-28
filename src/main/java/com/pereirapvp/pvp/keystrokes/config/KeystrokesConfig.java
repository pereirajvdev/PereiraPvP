package com.pereirapvp.pvp.keystrokes.config;

import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import com.pereirapvp.pvp.ClientFeatureController;
import com.pereirapvp.pvp.util.AtomicConfigFile;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

/**
 * Main mod configuration, persisted to {@code Keystrokes.toml}.
 *
 * <p>The file is read once, on first use of {@link #get()}. Everything else works on that single in-memory
 * instance, so rendering and tick code never touches the disk. Call {@link #save()} after changing a value.
 * The field names are the TOML keys, so existing files keep working; missing keys keep their defaults.
 */
public final class KeystrokesConfig {

    public enum CpsType {
        ALWAYS,
        ON_CLICK,
        @SuppressWarnings("unused") // not unused: the config file may select it
        NEVER
    }

    public static final int MIN_CPS = 1;
    public static final int MAX_CPS = 100;

    private static final String FILE_NAME = "Keystrokes.toml";
    private static KeystrokesConfig instance;

    private transient Path path;

    public int backgroundColor = 0x77111111;
    public int stringBackgroundColor = 0x22111111;
    public int keyColor = 0xffffffff;
    public int keyColorDistanceClose = 0xFFFF0000;
    public int keyColorDistanceFar = 0xFFFFFFFF;
    public int sprintBackgroundColor = 0xFF7CFC00;

    public CpsType cpsType = CpsType.ALWAYS;

    public boolean rainbowMode = false;
    public boolean keyShadow = true;

    public boolean showMovement = true;
    public boolean showJump = true;
    public boolean showClick = true;

    /** Position of the main keystrokes block, in physical pixels (divided by the GUI scale when drawn). */
    public int keystrokesX = 20;
    public int keystrokesY = 20;

    public int distanceButtonX = 10;
    public int distanceButtonY = 160;

    public int atkButtonX = 10;
    public int atkButtonY = 120;

    public int reachButtonX = 10;
    public int reachButtonY = 200;

    public int coordButtonX = 400;
    public int coordButtonY = 20;

    public int cardinalButtonX = 400;
    public int cardinalButtonY = 140;

    public int fpsButtonX = 0;
    public int fpsButtonY = 0;

    public boolean showDistanceButtonBackground = true;
    public boolean showIndependentAtkButtonBackground = true;
    public boolean showReachButtonBackground = true;
    public boolean showCoordButtonBackground = true;
    public boolean showCardinalButtonBackground = true;
    public boolean showFpsButtonBackground = true;

    public boolean sprintEnabled = true;
    public boolean limitCPSEnabled = true;

    public boolean showCoord = true;
    public boolean showCardinal = true;
    public boolean showFps = true;
    public boolean showIndependentAtk = true;
    public boolean showReach = true;
    public boolean showDistance = true;

    public int freeLookKey = GLFW.GLFW_KEY_B;
    public boolean enableFreeLook = true;

    public boolean autoLogEnabled = false;
    public String autoLogPassword = "";

    public int maxCPS = 15;

    private KeystrokesConfig() {}

    /** Returns the shared configuration, loading it from disk on first use. */
    public static KeystrokesConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static KeystrokesConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        KeystrokesConfig config = null;

        if (Files.exists(path)) {
            try {
                config = new Toml().read(path.toFile()).to(KeystrokesConfig.class);
            } catch (RuntimeException e) {
                // toml4j / Gson report syntax and type errors as unchecked exceptions.
                ClientFeatureController.LOGGER.error("[Config] Could not parse {}; running with defaults.", path, e);
                keepCopyOfUnreadable(path);
            }
        }

        boolean firstRun = config == null && !Files.exists(path);
        if (config == null) {
            config = new KeystrokesConfig();
        }
        config.path = path;
        config.validate();
        if (firstRun) {
            config.save();
        }
        return config;
    }

    private static void keepCopyOfUnreadable(Path path) {
        try {
            Path backup = AtomicConfigFile.backupCorrupt(path);
            ClientFeatureController.LOGGER.warn("[Config] The unreadable file was copied to {}", backup);
        } catch (IOException e) {
            ClientFeatureController.LOGGER.error("[Config] Could not back up the unreadable file {}", path, e);
        }
    }

    /** Brings values that came from a hand-edited file back into a usable range. */
    private void validate() {
        maxCPS = Math.clamp(maxCPS, MIN_CPS, MAX_CPS);
        if (cpsType == null) {
            cpsType = CpsType.ALWAYS;
        }
        if (autoLogPassword == null) {
            autoLogPassword = "";
        }
    }

    /** Writes the configuration atomically. On failure the previous file stays as it was. */
    public void save() {
        if (path == null) {
            return;
        }
        try {
            AtomicConfigFile.writeAtomically(path, new TomlWriter().write(toTomlMap()));
        } catch (IOException e) {
            ClientFeatureController.LOGGER.error("[Config] Could not save {}", path, e);
        }
    }

    /** Serializes only persisted settings; the runtime Path must never be traversed by toml4j. */
    private Map<String, Object> toTomlMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("backgroundColor", backgroundColor);
        values.put("stringBackgroundColor", stringBackgroundColor);
        values.put("keyColor", keyColor);
        values.put("keyColorDistanceClose", keyColorDistanceClose);
        values.put("keyColorDistanceFar", keyColorDistanceFar);
        values.put("sprintBackgroundColor", sprintBackgroundColor);
        values.put("cpsType", cpsType);
        values.put("rainbowMode", rainbowMode);
        values.put("keyShadow", keyShadow);
        values.put("showMovement", showMovement);
        values.put("showJump", showJump);
        values.put("showClick", showClick);
        values.put("keystrokesX", keystrokesX);
        values.put("keystrokesY", keystrokesY);
        values.put("distanceButtonX", distanceButtonX);
        values.put("distanceButtonY", distanceButtonY);
        values.put("atkButtonX", atkButtonX);
        values.put("atkButtonY", atkButtonY);
        values.put("reachButtonX", reachButtonX);
        values.put("reachButtonY", reachButtonY);
        values.put("coordButtonX", coordButtonX);
        values.put("coordButtonY", coordButtonY);
        values.put("cardinalButtonX", cardinalButtonX);
        values.put("cardinalButtonY", cardinalButtonY);
        values.put("fpsButtonX", fpsButtonX);
        values.put("fpsButtonY", fpsButtonY);
        values.put("showDistanceButtonBackground", showDistanceButtonBackground);
        values.put("showIndependentAtkButtonBackground", showIndependentAtkButtonBackground);
        values.put("showReachButtonBackground", showReachButtonBackground);
        values.put("showCoordButtonBackground", showCoordButtonBackground);
        values.put("showCardinalButtonBackground", showCardinalButtonBackground);
        values.put("showFpsButtonBackground", showFpsButtonBackground);
        values.put("sprintEnabled", sprintEnabled);
        values.put("limitCPSEnabled", limitCPSEnabled);
        values.put("showCoord", showCoord);
        values.put("showCardinal", showCardinal);
        values.put("showFps", showFps);
        values.put("showIndependentAtk", showIndependentAtk);
        values.put("showReach", showReach);
        values.put("showDistance", showDistance);
        values.put("freeLookKey", freeLookKey);
        values.put("enableFreeLook", enableFreeLook);
        values.put("autoLogEnabled", autoLogEnabled);
        values.put("autoLogPassword", autoLogPassword);
        values.put("maxCPS", maxCPS);
        return values;
    }

    public void applyDefaultsCustom() {
        KeystrokesConfig def = new KeystrokesConfig();
        backgroundColor = def.backgroundColor;
        stringBackgroundColor = def.stringBackgroundColor;
        keyColor = def.keyColor;
        keyColorDistanceClose = def.keyColorDistanceClose;
        keyColorDistanceFar = def.keyColorDistanceFar;
        sprintBackgroundColor = def.sprintBackgroundColor;

        cpsType = def.cpsType;

        rainbowMode = def.rainbowMode;
        keyShadow = def.keyShadow;

        save();
    }
}
