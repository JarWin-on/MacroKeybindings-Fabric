package dev.jarwin.macrokeybindings;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class TimedMacroScreen extends Screen {
    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private int scroll;

    public TimedMacroScreen(Screen parent) {
        super(Text.literal("Timed Macros"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rows.clear();
        int left = Math.max(8, (width - Math.min(520, width - 16)) / 2);
        int availableWidth = Math.min(520, width - 16);
        int nameWidth = Math.max(80, availableWidth / 5);
        int commandWidth = Math.max(100, availableWidth - nameWidth - 95);
        int intervalWidth = 58;
        int visibleRows = Math.max(1, Math.min(6, (height - 100) / 38));
        scroll = Math.max(0, Math.min(scroll, Math.max(0, MacroConfig.timedMacros().size() - visibleRows)));

        for (int visible = 0; visible < visibleRows; visible++) {
            int index = scroll + visible;
            if (index >= MacroConfig.timedMacros().size()) break;
            TimedMacro macro = MacroConfig.timedMacros().get(index);
            int y = 38 + visible * 38;
            TextFieldWidget name = new TextFieldWidget(textRenderer, left, y, nameWidth, 20, Text.literal("Name"));
            name.setMaxLength(48);
            name.setText(macro.getName());
            TextFieldWidget command = new TextFieldWidget(textRenderer, left + nameWidth + 4, y, commandWidth, 20, Text.literal("Command"));
            command.setMaxLength(256);
            command.setText(macro.getCommand());
            TextFieldWidget interval = new TextFieldWidget(textRenderer, left + nameWidth + commandWidth + 8, y, intervalWidth, 20, Text.literal("Ticks"));
            interval.setMaxLength(8);
            interval.setText(Integer.toString(macro.getIntervalTicks()));
            addDrawableChild(name);
            addDrawableChild(command);
            addDrawableChild(interval);
            int rowIndex = index;
            addDrawableChild(ButtonWidget.builder(Text.literal("X"), b -> {
                saveRows();
                MacroConfig.removeTimedMacro(rowIndex);
                refresh();
            }).dimensions(left + nameWidth + commandWidth + intervalWidth + 12, y, 24, 20).build());
            rows.add(new Row(index, name, command, interval));
        }

        int bottom = height - 30;
        addDrawableChild(ButtonWidget.builder(Text.literal("Add timer"), b -> {
            saveRows(); MacroConfig.addTimedMacro(); scroll = Math.max(0, MacroConfig.timedMacros().size() - 1); refresh();
        }).dimensions(left, bottom, 88, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> saveRows())
                .dimensions(left + 92, bottom, 70, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> {
            saveRows(); client.setScreen(parent);
        }).dimensions(left + availableWidth - 70, bottom, 70, 20).build());
    }

    private void saveRows() {
        for (Row row : rows) {
            if (row.index >= MacroConfig.timedMacros().size()) continue;
            TimedMacro macro = MacroConfig.timedMacros().get(row.index);
            macro.setName(row.name.getText());
            macro.setCommand(row.command.getText());
            try {
                macro.setIntervalTicks(Integer.parseInt(row.interval.getText().trim()));
            } catch (NumberFormatException ignored) {
                macro.setIntervalTicks(1);
            }
        }
        MacroConfig.save();
    }

    private void refresh() {
        clearChildren();
        init();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, MacroConfig.timedMacros().size() - Math.max(1, Math.min(6, (height - 100) / 38)));
        int next = Math.max(0, Math.min(max, scroll - (int) Math.signum(verticalAmount)));
        if (next != scroll) {
            saveRows();
            scroll = next;
            refresh();
        }
        return true;
    }

    @Override
    public void close() {
        saveRows();
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Timed Macros"), width / 2, 12, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Interval is measured in unpaused game ticks (20 ticks ≈ 1 second). Scroll to see more."), 8, height - 14, 0xA0A0A0);
        super.render(context, mouseX, mouseY, delta);
    }

    private record Row(int index, TextFieldWidget name, TextFieldWidget command, TextFieldWidget interval) {}
}
