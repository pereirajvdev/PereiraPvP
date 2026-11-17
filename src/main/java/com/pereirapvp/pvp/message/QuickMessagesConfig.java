package com.pereirapvp.pvp.message;

import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class QuickMessagesConfig {

    private static final File FILE = new File(
            FabricLoader.getInstance().getConfigDir().toFile(),
            "pereirapvp/quick_messages.toml"
    );

    private static final Map<Integer, String> quickMessages = new HashMap<>();

    /* ===============================
       LOAD
       =============================== */

    public static void load() {
        quickMessages.clear();

        if (!FILE.exists()) {
            save(); // cria arquivo vazio
            return;
        }

        Toml toml = new Toml().read(FILE);
        List<Toml> list = toml.getTables("quick_messages");
        if (list == null) return;

        for (Toml entry : list) {
            Long key = entry.getLong("key");
            String message = entry.getString("message");

            if (key != null && message != null) {
                quickMessages.put(key.intValue(), message);
            }
        }
    }

    /* ===============================
       SAVE
       =============================== */

    public static void save() {
        try {
            FILE.getParentFile().mkdirs();

            Map<String, Object> root = new HashMap<>();
            List<Map<String, Object>> list = new ArrayList<>();

            for (Map.Entry<Integer, String> e : quickMessages.entrySet()) {
                Map<String, Object> obj = new HashMap<>();
                obj.put("key", e.getKey());
                obj.put("message", e.getValue());
                list.add(obj);
            }

            root.put("quick_messages", list);
            new TomlWriter().write(root, FILE);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* ===============================
       API
       =============================== */

    public static Map<Integer, String> getQuickMessages() {
        return quickMessages;
    }

    public static void set(int glfwKey, String message) {
        quickMessages.put(glfwKey, message);
        save();
    }

    public static void remove(int glfwKey) {
        quickMessages.remove(glfwKey);
        save();
    }

    public static void clear() {
        quickMessages.clear();
        save();
    }
}
