package dev.jarwin.ftblibraru;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FtbLibraruFabric implements ClientModInitializer {
    public static final String MOD_ID = "ftblibraru";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));
    private static KeyBinding openEditor;
    private static final KeyBinding[] COMMAND_KEYS = new KeyBinding[10];

    @Override
    public void onInitializeClient() {
        FtbLibraruConfig.load();
        openEditor = register("open_editor", GLFW.GLFW_KEY_C);
        int[] defaults = {
                GLFW.GLFW_KEY_KP_0, GLFW.GLFW_KEY_KP_1, GLFW.GLFW_KEY_KP_2,
                GLFW.GLFW_KEY_KP_3, GLFW.GLFW_KEY_KP_4, GLFW.GLFW_KEY_KP_5,
                GLFW.GLFW_KEY_KP_6, GLFW.GLFW_KEY_KP_7, GLFW.GLFW_KEY_KP_8,
                GLFW.GLFW_KEY_KP_9
        };
        for (int i = 0; i < COMMAND_KEYS.length; i++) {
            COMMAND_KEYS[i] = register("command_" + (i + 1), defaults[i]);
        }
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        LOGGER.info("FTB Libraru initialized for Minecraft 1.21.11.");
    }

    private static KeyBinding register(String name, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + "." + name, InputUtil.Type.KEYSYM, keyCode, CATEGORY));
    }

    private void onEndTick(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return;
        while (openEditor.wasPressed()) client.setScreen(new FtbLibraruScreen());
        if (client.currentScreen != null) return;
        for (int i = 0; i < COMMAND_KEYS.length; i++) {
            while (COMMAND_KEYS[i].wasPressed()) executeCommand(client, FtbLibraruConfig.getCommand(i));
        }
    }

    static String getCommandKeyName(int index) {
        return COMMAND_KEYS[index].getBoundKeyLocalizedText().getString();
    }

    static void executeCommand(MinecraftClient client, String rawCommand) {
        if (rawCommand == null || rawCommand.isBlank() || client.getNetworkHandler() == null) return;
        String command = rawCommand.trim();
        if (command.startsWith("/")) command = command.substring(1);
        if (!command.isBlank()) client.getNetworkHandler().sendChatCommand(command);
    }
}
