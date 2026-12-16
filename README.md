# Quick Command Macros — Fabric 1.21.11

A lightweight client-side Fabric mod: press a key and it immediately sends the command saved in that slot.

## Features

- Ten independent command slots.
- One configurable Minecraft key binding per slot.
- Press a key once to send its saved command immediately.
- Simple editor opened with C by default.
- Commands and key bindings persist between launches.
- Russian and English translations.
- Existing configuration is migrated by importing commands from the first old macro set.

## Configure

1. Join a world or server.
2. Press C to open the macro editor.
3. Enter a command in any slot. A leading slash is optional.
4. Press Done to save.
5. Use the displayed key to trigger the command.

The default macro keys are Numpad 0–9. To change a key, click its key label in the editor to open Minecraft's Controls settings, then find the Quick Macros category. The editor key can also be changed there.

Macros only trigger while you are in a world and no screen (including chat) is open. Commands are sent as the local player; server permissions still apply.

## Configuration

Saved in .minecraft/config/macrokeybindings.json.

## Build

- Java 21
- Gradle with the configured Fabric Loom plugin

Run gradle build. The distributable mod jar is written to build/libs/ (use the jar without -sources or -dev in its name).

## Notes

This is an independent implementation. It does not include the original mod's source code or assets and is not affiliated with the original author.
