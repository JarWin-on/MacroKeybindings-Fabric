package dev.jarwin.ftblibraru;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class FtbLibraruScreen extends Screen {
    private final List<TextFieldWidget> commandFields = new ArrayList<>();

    public FtbLibraruScreen() {
        super(Text.translatable("screen.ftblibraru.title"));
    }

    @Override
    protected void init() {
        commandFields.clear();
        int fieldWidth = Math.max(100, Math.min(330, width - 130));
        int left = Math.max(12, (width - fieldWidth - 72) / 2);
        int rowStart = 42;
        int rowHeight = 23;

        for (int i = 0; i < 10; i++) {
            int y = rowStart + i * rowHeight;
            addDrawableChild(ButtonWidget.builder(
                    Text.literal((i + 1) + ". " + FtbLibraruFabric.getCommandKeyName(i)),
                    button -> client.setScreen(new ControlsOptionsScreen(this, client.options))
            ).dimensions(left, y, 68, 20).build());

            TextFieldWidget field = new TextFieldWidget(textRenderer, left + 74, y, fieldWidth, 20,
                    Text.translatable("screen.ftblibraru.command"));
            field.setMaxLength(256);
            field.setText(FtbLibraruConfig.getCommand(i));
            commandFields.add(field);
            addDrawableChild(field);
        }

        int buttonY = Math.min(height - 28, rowStart + 10 * rowHeight + 5);
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(width / 2 - 50, buttonY, 100, 20).build());
    }

    private void saveFields() {
        for (int i = 0; i < commandFields.size(); i++) {
            FtbLibraruConfig.setCommand(i, commandFields.get(i).getText());
        }
        FtbLibraruConfig.save();
    }

    @Override
    public void close() {
        saveFields();
        if (client != null) client.setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid the vanilla background blur pass: Minecraft 1.21.11 allows
        // only one blur operation per frame, and other UI layers may already
        // have requested it. A translucent fill keeps this screen readable
        // without triggering a second blur.
        context.fill(0, 0, width, height, 0xC0101010);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.ftblibraru.title"),
                width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.ftblibraru.hint"),
                width / 2, 27, 0xA0A0A0);
        super.render(context, mouseX, mouseY, delta);
    }
}
