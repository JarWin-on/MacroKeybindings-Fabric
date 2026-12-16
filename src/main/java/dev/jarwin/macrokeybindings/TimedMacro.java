package dev.jarwin.macrokeybindings;

import com.google.gson.JsonObject;

public final class TimedMacro {
    private String name;
    private String command;
    private int intervalTicks;

    public TimedMacro(String name, String command, int intervalTicks) {
        this.name = name == null || name.isBlank() ? "Timed Macro" : name;
        this.command = command == null ? "" : command;
        this.intervalTicks = Math.max(1, intervalTicks);
    }

    public String getName() { return name; }
    public String getCommand() { return command; }
    public int getIntervalTicks() { return intervalTicks; }
    public void setName(String value) { name = value == null || value.isBlank() ? "Timed Macro" : value; }
    public void setCommand(String value) { command = value == null ? "" : value; }
    public void setIntervalTicks(int value) { intervalTicks = Math.max(1, value); }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("macro", command);
        json.addProperty("timing", intervalTicks);
        return json;
    }

    public static TimedMacro fromJson(JsonObject json) {
        String name = json.has("name") ? json.get("name").getAsString() : "Timed Macro";
        String command = json.has("macro") ? json.get("macro").getAsString() : "";
        int interval = 100;
        try {
            if (json.has("timing")) interval = json.get("timing").getAsInt();
        } catch (RuntimeException ignored) {
            interval = 100;
        }
        return new TimedMacro(name, command, interval);
    }
}
