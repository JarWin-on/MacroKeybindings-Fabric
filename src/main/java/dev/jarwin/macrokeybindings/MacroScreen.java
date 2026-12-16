package dev.jarwin.macrokeybindings;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class MacroScreen extends Screen {
    private final List<TextFieldWidget> commandFields = new ArrayList<>();
    private TextFieldWidget nameField;

    public MacroScreen() {
        super(Text.translatable("key.macrokeybindings.open_editor"));
    }

    @Override
    protected void init() {
        commandFields.clear();
        int center = width / 2;
        int fieldWidth = Math.min(330, width - 100);
        int left = center - fieldWidth / 2;

        nameField = new TextFieldWidget(textRenderer, left, 34, fieldWidth, 20, Text.literal("Set name"));
        nameField.setMaxLength(48);
        nameField.setText(MacroConfig.currentSet().getName());
        addDrawableChild(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Previous"), button -> {
            MacroConfig.previousSet(); MacroConfig.save(); refresh();
        }).dimensions(left, 8, 76, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Next"), button -> {
            MacroConfig.nextSet(); MacroConfig.save(); refresh();
        }).dimensions(left + fieldWidth - 76, 8, 76, 20).build());

        int rowStart = 64;
        int rowHeight = 22;
        for (int i = 0; i < 10; i++) {
            int y = rowStart + i * rowHeight;
            TextFieldWidget field = new TextFieldWidget(textRenderer, left, y, fieldWidth, 20, Text.literal("Macro " + i));
            field.setMaxLength(256);
            field.setText(MacroConfig.currentSet().getCommand(i));
            commandFields.add(field);
            addDrawableChild(field);
        }

        int buttonY = Math.min(height - 28, rowStart + 10 * rowHeight + 4);
        int gap = 4;
        int buttonWidth = Math.max(58, (fieldWidth - gap * 4) / 5);
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> saveFields())
                .dimensions(left, buttonY, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Add set"), b -> {
            saveFields(); MacroConfig.addSet(); refresh();
        }).dimensions(left + buttonWidth + gap, buttonY, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Remove"), b -> {
            MacroConfig.removeCurrentSet(); refresh();
        }).dimensions(left + (buttonWidth + gap) * 2, buttonY, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Timed"), b -> {
            saveFields(); client.setScreen(new TimedMacroScreen(this));
        }).dimensions(left + (buttonWidth + gap) * 3, buttonY, buttonWidth, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(left + (buttonWidth + gap) * 4, buttonY, buttonWidth, 20).build());
    }

    private void saveFields() {
        MacroConfig.currentSet().setName(nameField.getText());
        for (int i = 0; i < commandFields.size(); i++) {
            MacroConfig.currentSet().setCommand(i, commandFields.get(i).getText());
        }
        MacroConfig.save();
    }

    public void refresh() {
        clearChildren();
        init();
    }

    @Override
    public void close() {
        if (nameField != null) saveFields();
        if (client != null) client.setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Macro Keybindings"), width / 2, 8, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Commands are sent as chat commands."), 8, height - 14, 0xA0A0A0);
        super.render(context, mouseX, mouseY, delta);
    }
}
