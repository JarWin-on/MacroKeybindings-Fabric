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
import java.util.ArrayList;
import java.util.List;

public final class MacroConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("macrokeybindings.json");
    private static final List<MacroSet> SETS = new ArrayList<>();
    private static final List<TimedMacro> TIMED = new ArrayList<>();
    private static int selectedSet;

    private MacroConfig() {}

    public static void load() {
        SETS.clear();
        TIMED.clear();
        selectedSet = 0;
        try {
            if (!Files.exists(FILE)) {
                SETS.add(new MacroSet("Default"));
                save();
                return;
            }
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("macro_sets") && root.get("macro_sets").isJsonArray()) {
                for (JsonElement element : root.getAsJsonArray("macro_sets")) {
                    if (element.isJsonObject()) SETS.add(MacroSet.fromJson(element.getAsJsonObject()));
                }
            }
            if (root.has("timed_macros") && root.get("timed_macros").isJsonArray()) {
                for (JsonElement element : root.getAsJsonArray("timed_macros")) {
                    if (element.isJsonObject()) TIMED.add(TimedMacro.fromJson(element.getAsJsonObject()));
                }
            }
        } catch (Exception exception) {
            MacroKeybindingsFabric.LOGGER.error("Could not read macro configuration; starting with defaults.", exception);
        }
        if (SETS.isEmpty()) SETS.add(new MacroSet("Default"));
        selectedSet = Math.max(0, Math.min(selectedSet, SETS.size() - 1));
    }

    public static void save() {
        JsonObject root = new JsonObject();
        JsonArray sets = new JsonArray();
        for (MacroSet set : SETS) sets.add(set.toJson());
        JsonArray timed = new JsonArray();
        for (TimedMacro macro : TIMED) timed.add(macro.toJson());
        root.add("macro_sets", sets);
        root.add("timed_macros", timed);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException exception) {
            MacroKeybindingsFabric.LOGGER.error("Could not save macro configuration.", exception);
        }
    }

    public static List<MacroSet> sets() { return SETS; }
    public static List<TimedMacro> timedMacros() { return TIMED; }
    public static MacroSet currentSet() { return SETS.get(selectedSet); }
    public static int selectedSet() { return selectedSet; }
    public static void selectSet(int index) {
        if (!SETS.isEmpty()) selectedSet = Math.floorMod(index, SETS.size());
    }
    public static void nextSet() { selectSet(selectedSet + 1); }
    public static void previousSet() { selectSet(selectedSet - 1); }
    public static void addSet() {
        SETS.add(new MacroSet("Macro Set " + (SETS.size() + 1)));
        selectedSet = SETS.size() - 1;
        save();
    }
    public static void removeCurrentSet() {
        if (SETS.size() <= 1) {
            SETS.set(0, new MacroSet("Default"));
            selectedSet = 0;
        } else {
            SETS.remove(selectedSet);
            selectedSet = Math.min(selectedSet, SETS.size() - 1);
        }
        save();
    }
    public static void addTimedMacro() {
        TIMED.add(new TimedMacro("Timed Macro " + (TIMED.size() + 1), "", 100));
        save();
    }
    public static void removeTimedMacro(int index) {
        if (index >= 0 && index < TIMED.size()) TIMED.remove(index);
        save();
    }
}
