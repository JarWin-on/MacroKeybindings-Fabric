# Macro Keybindings — Fabric 1.21.11

An independent Fabric implementation inspired by the feature set of the Macro Keybind Mod. This project does not include the original mod's source code or assets.

## Features

- Ten command slots per macro set, each with its own configurable Minecraft key binding.
- Multiple named macro sets with previous/next switching.
- Timed macros with a name, command and interval in game ticks.
- JSON configuration in `.minecraft/config/macrokeybindings.json`.
- Russian and English keybinding names.

## Build

- Java 21
- Gradle 9.2.1 or newer compatible with the configured Fabric Loom plugin

Run `gradle build`. The distributable mod jar is written to `build/libs/` (use the jar without `-sources` or `-dev` in its name).

## In game

Open **Options → Controls → Key Binds → Macro Keybindings** to assign the editor, set navigation and ten macro keys. The editor is opened with the assigned key. Commands are entered without a leading slash (a leading slash is accepted too).

Timed macros count unpaused client ticks. An interval of 20 means approximately one second at 20 TPS. Commands are sent as the local player, just like manually entering them in chat; server permissions still apply.

## Notes

This is an independent implementation, not an official port or a project affiliated with the original author. No original textures, source files or branding assets are included.
