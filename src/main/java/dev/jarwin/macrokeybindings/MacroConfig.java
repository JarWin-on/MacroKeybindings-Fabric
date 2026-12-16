package dev.jarwin.macrokeybindings;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MacroConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("macrokeybindings.json");
    private static final String[] COMMANDS = new String[10];

    private MacroConfig() {}

    public static void load() {
        for (int i = 0; i < COMMANDS.length; i++) COMMANDS[i] = "";
        try {
            if (!Files.exists(FILE)) {
                save();
                return;
            }
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("commands") && root.get("commands").isJsonArray()) {
                JsonArray commands = root.getAsJsonArray("commands");
                for (int i = 0; i < Math.min(COMMANDS.length, commands.size()); i++) {
                    JsonElement value = commands.get(i);
                    if (value != null && value.isJsonPrimitive()) COMMANDS[i] = value.getAsString();
                }
            } else if (root.has("macro_sets") && root.get("macro_sets").isJsonArray()
                    && !root.getAsJsonArray("macro_sets").isEmpty()) {
                JsonObject firstSet = root.getAsJsonArray("macro_sets").get(0).getAsJsonObject();
                if (firstSet.has("commands") && firstSet.get("commands").isJsonArray()) {
                    JsonArray commands = firstSet.getAsJsonArray("commands");
                    for (int i = 0; i < Math.min(COMMANDS.length, commands.size()); i++) {
                        JsonElement value = commands.get(i);
                        if (value != null && value.isJsonPrimitive()) COMMANDS[i] = value.getAsString();
                    }
                }
                save();
            }
        } catch (Exception exception) {
            MacroKeybindingsFabric.LOGGER.error("Could not read macro configuration; starting with empty commands.", exception);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        JsonArray commands = new JsonArray();
        for (String command : COMMANDS) commands.add(command == null ? "" : command);
        root.add("commands", commands);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException exception) {
            MacroKeybindingsFabric.LOGGER.error("Could not save macro configuration.", exception);
        }
    }

    public static String getCommand(int index) { return COMMANDS[index]; }
    public static void setCommand(int index, String command) {
        COMMANDS[index] = command == null ? "" : command.trim();
    }
}
