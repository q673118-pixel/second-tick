package dev.secondtick.client.screen;

import dev.secondtick.client.ClientPreferences;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SecondTickScreen extends Screen {
    private enum Page { HOME, ANOMALIES, SETTINGS, NOTES }

    private final Page page;

    public SecondTickScreen() {
        this(Page.HOME);
    }

    private SecondTickScreen(Page page) {
        super(Component.translatable("screen.second_tick.title"));
        this.page = page;
    }

    @Override
    protected void init() {
        ScreenEvents.afterBackground(this).register((screen, graphics, mouseX, mouseY, tickProgress) ->
                drawPanel(graphics));

        int center = this.width / 2;
        int buttonWidth = Math.min(230, this.width - 36);
        int left = center - buttonWidth / 2;
        int y = Math.max(74, this.height / 2 - 48);

        if (page == Page.HOME) {
            addButton(left, y, buttonWidth, "screen.second_tick.anomalies",
                    () -> this.minecraft.gui.setScreen(new SecondTickScreen(Page.ANOMALIES)));
            addButton(left, y + 27, buttonWidth, "screen.second_tick.settings",
                    () -> this.minecraft.gui.setScreen(new SecondTickScreen(Page.SETTINGS)));
            addButton(left, y + 54, buttonWidth, "screen.second_tick.notes",
                    () -> this.minecraft.gui.setScreen(new SecondTickScreen(Page.NOTES)));
            addButton(left, y + 81, buttonWidth, "screen.second_tick.close",
                    this::onClose);
        } else if (page == Page.ANOMALIES) {
            addButton(left, y, buttonWidth, "screen.second_tick.place_slippage",
                    () -> runCommand("secondtick anomaly place"));
            addButton(left, y + 27, buttonWidth, "screen.second_tick.remove_slippage",
                    () -> runCommand("secondtick anomaly remove"));
            addButton(left, y + 54, buttonWidth, "screen.second_tick.list_anomalies",
                    () -> runCommand("secondtick anomaly list"));
            addButton(left, y + 81, buttonWidth, "screen.second_tick.help",
                    () -> runCommand("secondtick help"));
            addButton(left, y + 108, buttonWidth, "screen.second_tick.back",
                    () -> this.minecraft.gui.setScreen(new SecondTickScreen(Page.HOME)));
        } else if (page == Page.SETTINGS) {
            addButton(left, y, buttonWidth,
                    ClientPreferences.ambienceEnabled
                            ? "screen.second_tick.ambience_on"
                            : "screen.second_tick.ambience_off",
                    () -> {
                        ClientPreferences.ambienceEnabled = !ClientPreferences.ambienceEnabled;
                        ClientPreferences.save();
                        this.minecraft.gui.setScreen(new SecondTickScreen(Page.SETTINGS));
                    });
            addButton(left, y + 27, buttonWidth, "screen.second_tick.back",
                    () -> this.minecraft.gui.setScreen(new SecondTickScreen(Page.HOME)));
        } else {
            addButton(left, y + 81, buttonWidth, "screen.second_tick.back",
                    () -> this.minecraft.gui.setScreen(new SecondTickScreen(Page.HOME)));
        }
    }

    private void addButton(int x, int y, int width, String key, Runnable action) {
        this.addRenderableWidget(Button.builder(Component.translatable(key), button -> action.run())
                .bounds(x, y, width, 20)
                .build());
    }

    private void runCommand(String command) {
        if (this.minecraft.player != null && this.minecraft.player.connection != null) {
            this.minecraft.player.connection.sendCommand(command);
            this.minecraft.gui.setScreen(null);
        }
    }

    private void drawPanel(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, this.width, this.height, 0xB9080A0E);

        int panelWidth = Math.min(330, this.width - 20);
        int panelLeft = (this.width - panelWidth) / 2;
        int panelTop = Math.max(18, this.height / 2 - 105);
        int panelBottom = Math.min(this.height - 12, panelTop + 222);

        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelBottom, 0xF014171D);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 2, 0xFF8D343B);
        graphics.text(this.font, Component.translatable("screen.second_tick.title"),
                panelLeft + 14, panelTop + 13, 0xFFF0ECEA, true);
        graphics.text(this.font, Component.translatable("screen.second_tick.subtitle"),
                panelLeft + 14, panelTop + 29, 0xFF92969D, false);

        if (page == Page.HOME) {
            graphics.text(this.font, Component.translatable("screen.second_tick.home_description"),
                    panelLeft + 14, panelTop + 49, 0xFFC2C4C8, false);
        } else if (page == Page.ANOMALIES) {
            graphics.text(this.font, Component.translatable("screen.second_tick.anomaly_description"),
                    panelLeft + 14, panelTop + 49, 0xFFC2C4C8, false);
        } else if (page == Page.SETTINGS) {
            graphics.text(this.font, Component.translatable("screen.second_tick.settings_description"),
                    panelLeft + 14, panelTop + 49, 0xFFC2C4C8, false);
        } else {
            graphics.text(this.font, Component.translatable("screen.second_tick.notes_description"),
                    panelLeft + 14, panelTop + 49, 0xFFC2C4C8, false);
            graphics.text(this.font, Component.translatable("screen.second_tick.note_one"),
                    panelLeft + 14, panelTop + 62, 0xFFB2B5BB, false);
            graphics.text(this.font, Component.translatable("screen.second_tick.note_two"),
                    panelLeft + 14, panelTop + 75, 0xFFB2B5BB, false);
        }

        graphics.text(this.font, Component.translatable("screen.second_tick.footer"),
                panelLeft + 14, panelBottom - 14, 0xFF777D86, false);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
