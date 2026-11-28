package dev.secondtick.client.screen;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

public final class SecondTickMainMenuScreen extends Screen {
    private final Screen parent;

    public SecondTickMainMenuScreen(Screen parent) {
        super(Component.translatable("menu.second_tick.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ScreenEvents.afterBackground(this).register((screen, graphics, mouseX, mouseY, tickProgress) ->
                drawMenuBackground(graphics));

        int width = Math.min(250, this.width - 32);
        int left = (this.width - width) / 2;
        int top = this.height / 2 - 35;

        addButton(left, top, width, "menu.second_tick.play",
                () -> this.minecraft.gui.setScreen(new SelectWorldScreen(this)));
        addButton(left, top + 28, width, "menu.second_tick.options",
                () -> this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options)));
        addButton(left, top + 56, width, "menu.second_tick.field_notes",
                () -> this.minecraft.gui.setScreen(new SecondTickScreen()));
        addButton(left, top + 84, width, "menu.second_tick.back",
                () -> this.minecraft.gui.setScreen(parent));
    }

    private void addButton(int x, int y, int width, String key, Runnable action) {
        this.addRenderableWidget(Button.builder(Component.translatable(key), button -> action.run())
                .bounds(x, y, width, 22)
                .build());
    }

    private void drawMenuBackground(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, this.width, this.height, 0xF0080A0E);

        int panelWidth = Math.min(390, this.width - 24);
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(14, this.height / 2 - 142);
        int bottom = Math.min(this.height - 14, this.height / 2 + 122);

        graphics.fill(left, top, left + panelWidth, bottom, 0xFF11151B);
        graphics.fill(left, top, left + panelWidth, top + 2, 0xFF8D343B);
        graphics.text(this.font, Component.translatable("menu.second_tick.title"),
                left + 18, top + 18, 0xFFF1EFEC, true);
        graphics.text(this.font, Component.translatable("menu.second_tick.subtitle"),
                left + 18, top + 39, 0xFF9298A1, false);
        graphics.fill(left + 18, top + 58, left + panelWidth - 18, top + 59, 0xFF343941);
        graphics.text(this.font, Component.translatable("menu.second_tick.tagline"),
                left + 18, bottom - 28, 0xFFB6A9A5, false);
        graphics.text(this.font, Component.translatable("menu.second_tick.version"),
                left + 18, bottom - 15, 0xFF737B85, false);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
