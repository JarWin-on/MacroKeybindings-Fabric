# FTB Libraru — Fabric 1.21.11

FTB Libraru is an independent client-side Fabric utility for saving commands to ten configurable keyboard shortcuts and sending them in-game.

## Features

- Ten independent command slots.
- One configurable Minecraft key binding per slot.
- Press a key once to send its saved command.
- Simple editor opened with C by default.
- Commands and key bindings persist between launches.
- Russian and English translations.

## Configure

1. Join a world or server.
2. Press C to open FTB Libraru.
3. Enter a command in any slot. A leading slash is optional.
4. Press Done to save.
5. Use the displayed key to trigger the command.

The default keys are Numpad 0–9. To change a key, click its key label in the editor to open Minecraft's Controls settings, then find the FTB Libraru category. The editor key can also be changed there.

Commands only trigger while you are in a world and no screen (including chat) is open. Commands are sent as the local player; server permissions still apply.

## Configuration

Saved in .minecraft/config/ftblibraru.json.

## Build

- Java 21
- Gradle with the configured Fabric Loom plugin

Run gradle build. The distributable mod jar is written to build/libs/ (use the jar without -sources or -dev in its name).

## Notes

FTB Libraru is an independent project and is not affiliated with or endorsed by the creators of FTB or FTB Library.
