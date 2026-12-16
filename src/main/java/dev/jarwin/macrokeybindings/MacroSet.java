package dev.jarwin.macrokeybindings;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public final class MacroSet {
    private String name;
    private final List<String> commands = new ArrayList<>(10);

    public MacroSet(String name) {
        this.name = name == null || name.isBlank() ? "Macro Set" : name;
        for (int i = 0; i < 10; i++) commands.add("");
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null || name.isBlank() ? "Macro Set" : name; }
    public String getCommand(int slot) { return commands.get(slot); }
    public void setCommand(int slot, String command) { commands.set(slot, command == null ? "" : command); }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        for (int i = 0; i < 10; i++) json.addProperty("macro" + i, getCommand(i));
        return json;
    }

    public static MacroSet fromJson(JsonObject json) {
        MacroSet set = new MacroSet(json.has("name") ? json.get("name").getAsString() : "Macro Set");
        for (int i = 0; i < 10; i++) {
            String key = "macro" + i;
            if (json.has(key) && !json.get(key).isJsonNull()) set.setCommand(i, json.get(key).getAsString());
        }
        return set;
    }
}
