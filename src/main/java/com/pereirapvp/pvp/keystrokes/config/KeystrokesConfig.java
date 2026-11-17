package com.pereirapvp.pvp.keystrokes.config;

import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import com.pereirapvp.pvp.BindManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.IOException;

import org.lwjgl.glfw.GLFW;

public final class KeystrokesConfig
{   
    // ============================
    // STORE CONFIGURATION VALUES
    // ============================
    public enum CpsType
    {
        ALWAYS,
        ON_CLICK,
        @SuppressWarnings("unused") //Not actually unused, config scrolls through this enum
        NEVER
    }
    
    private transient File file;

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
    
    // Variável global para controle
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

    // auto log
    public boolean autoLogEnabled = false;
    public String autoLogPassword = "";

    public int maxCPS = 15;

    private KeystrokesConfig() {}

    public static KeystrokesConfig loadConfig()
    {
        File file = new File(
                FabricLoader.getInstance().getConfigDir().toString(),
                "Keystrokes.toml"
        );
        KeystrokesConfig config;
        if (file.exists())
        {
            Toml configToml = new Toml().read(file);
            config = configToml.to(KeystrokesConfig.class);
            config.file = file;
        } else { return resetConfig();}
        
        return config;
    }
    
    private static KeystrokesConfig resetConfig(){
        File file = new File(
                FabricLoader.getInstance().getConfigDir().toString(),
                "Keystrokes.toml"
        );
        KeystrokesConfig config = new KeystrokesConfig();
        config.file = file;
        config.saveConfig();

        return config;
    }

    public void saveConfig()
    {
        TomlWriter writer = new TomlWriter();
        try { writer.write(this, file);
        } catch (IOException e) { BindManager.LOGGER.error("An error occurred while trying to save the config", e);}
    }

    public void applyDefaultsCustom() {
        KeystrokesConfig def = new KeystrokesConfig();
        this.backgroundColor = def.backgroundColor;
        this.stringBackgroundColor = def.stringBackgroundColor;
        this.keyColor = def.keyColor;
        this.keyColorDistanceClose = def.keyColorDistanceClose;
        this.keyColorDistanceFar = def.keyColorDistanceFar;
        this.sprintBackgroundColor = def.sprintBackgroundColor;

        this.cpsType = def.cpsType;

        this.rainbowMode = def.rainbowMode;
        this.keyShadow = def.keyShadow;

        saveConfig();
    }
}