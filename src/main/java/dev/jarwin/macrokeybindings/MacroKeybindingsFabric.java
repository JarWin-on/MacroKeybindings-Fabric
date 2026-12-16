package dev.jarwin.macrokeybindings;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MacroKeybindingsFabric implements ClientModInitializer {
    public static final String MOD_ID = "macrokeybindings";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));

    private static KeyBinding openEditor;
    private static KeyBinding previousSet;
    private static KeyBinding nextSet;
    private static final KeyBinding[] MACRO_KEYS = new KeyBinding[10];
    private static long clientTicks;

    @Override
    public void onInitializeClient() {
        MacroConfig.load();

        openEditor = register("open_editor", GLFW.GLFW_KEY_C);
        previousSet = register("previous_set", GLFW.GLFW_KEY_PAGE_UP);
        nextSet = register("next_set", GLFW.GLFW_KEY_PAGE_DOWN);
        int[] defaults = {
                GLFW.GLFW_KEY_KP_0, GLFW.GLFW_KEY_KP_1, GLFW.GLFW_KEY_KP_2,
                GLFW.GLFW_KEY_KP_3, GLFW.GLFW_KEY_KP_4, GLFW.GLFW_KEY_KP_5,
                GLFW.GLFW_KEY_KP_6, GLFW.GLFW_KEY_KP_7, GLFW.GLFW_KEY_KP_8,
                GLFW.GLFW_KEY_KP_9
        };
        for (int i = 0; i < MACRO_KEYS.length; i++) MACRO_KEYS[i] = register("macro_" + i, defaults[i]);

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        LOGGER.info("Macro Keybindings initialized for Minecraft 1.21.11.");
    }

    private static KeyBinding register(String name, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + "." + name,
                InputUtil.Type.KEYSYM,
                keyCode,
                CATEGORY
        ));
    }

    private void onEndTick(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return;

        while (openEditor.wasPressed()) client.setScreen(new MacroScreen());
        while (previousSet.wasPressed()) switchSet(client, false);
        while (nextSet.wasPressed()) switchSet(client, true);

        for (int i = 0; i < MACRO_KEYS.length; i++) {
            while (MACRO_KEYS[i].wasPressed()) executeCommand(client, MacroConfig.currentSet().getCommand(i));
        }

        if (client.isPaused()) return;
        clientTicks++;
        for (TimedMacro macro : MacroConfig.timedMacros()) {
            int interval = Math.max(1, macro.getIntervalTicks());
            if (clientTicks % interval == 0) executeCommand(client, macro.getCommand());
        }
    }

    private static void switchSet(MinecraftClient client, boolean next) {
        if (next) MacroConfig.nextSet(); else MacroConfig.previousSet();
        MacroConfig.save();
        if (client.player != null) {
            client.player.sendMessage(Text.literal("Macro set: " + MacroConfig.currentSet().getName()), true);
        }
        if (client.currentScreen instanceof MacroScreen screen) screen.refresh();
    }

    static void executeCommand(MinecraftClient client, String rawCommand) {
        if (rawCommand == null || rawCommand.isBlank() || client.getNetworkHandler() == null) return;
        String command = rawCommand.trim();
        if (command.startsWith("/")) command = command.substring(1);
        if (!command.isBlank()) client.getNetworkHandler().sendChatCommand(command);
    }
}
