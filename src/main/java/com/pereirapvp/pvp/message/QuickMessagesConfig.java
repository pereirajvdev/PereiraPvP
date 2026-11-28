package com.pereirapvp.pvp.message;

import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import com.pereirapvp.pvp.ClientFeatureController;
import com.pereirapvp.pvp.util.AtomicConfigFile;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Quick messages (GLFW key code -> chat text), persisted to {@code config/pereirapvp/quick_messages.toml}.
 * Loaded once at mod initialisation; the config screen replaces the whole set in one atomic save.
 */
public final class QuickMessagesConfig {

    private static final String TABLE = "quick_messages";

    private static final Map<Integer, String> messages = new LinkedHashMap<>();

    private QuickMessagesConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("pereirapvp").resolve("quick_messages.toml");
    }

    public static void load() {
        messages.clear();

        Path file = file();
        if (!Files.exists(file)) {
            return;
        }

        try {
            List<Toml> entries = new Toml().read(file.toFile()).getTables(TABLE);
            if (entries == null) {
                return;
            }
            for (Toml entry : entries) {
                Long key = entry.getLong("key");
                String message = entry.getString("message");
                if (key != null && message != null) {
                    messages.put(key.intValue(), message);
                }
            }
        } catch (RuntimeException e) {
            ClientFeatureController.LOGGER.error("[QuickMessages] Could not parse {}; no quick messages loaded.", file, e);
            messages.clear();
            try {
                AtomicConfigFile.backupCorrupt(file);
            } catch (IOException backupError) {
                ClientFeatureController.LOGGER.error("[QuickMessages] Could not back up {}", file, backupError);
            }
        }
    }

    /** Replaces every quick message with {@code newMessages} and saves once. */
    public static void replaceAll(Map<Integer, String> newMessages) {
        messages.clear();
        messages.putAll(newMessages);
        save();
    }

    private static void save() {
        List<Map<String, Object>> list = new ArrayList<>(messages.size());
        for (Map.Entry<Integer, String> e : messages.entrySet()) {
            Map<String, Object> obj = new LinkedHashMap<>();
            obj.put("key", e.getKey());
            obj.put("message", e.getValue());
            list.add(obj);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put(TABLE, list);

        Path file = file();
        try {
            AtomicConfigFile.writeAtomically(file, new TomlWriter().write(root));
        } catch (IOException e) {
            ClientFeatureController.LOGGER.error("[QuickMessages] Could not save {}", file, e);
        }
    }

    /** Read-only view of the current messages. */
    public static Map<Integer, String> getQuickMessages() {
        return Collections.unmodifiableMap(messages);
    }
}
