package dev.secondtick.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.secondtick.SecondTick;
import dev.secondtick.client.screen.SecondTickMainMenuScreen;
import dev.secondtick.client.screen.SecondTickScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.lwjgl.glfw.GLFW;

public final class SecondTickClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(SecondTick.id("controls"));
    private static KeyMapping openPanel;
    private static int ambienceDelay = 20 * 80;
    private static final RandomSource RANDOM = RandomSource.create();

    @Override
    public void onInitializeClient() {
        ClientPreferences.load();
        openPanel = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.second_tick.open_panel",
                InputConstants.Type.KEYBOARD,
                GLFW.GLFW_KEY_RIGHT_BRACKET,
                CATEGORY
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                int width = 150;
                Screens.getWidgets(screen).add(Button.builder(
                                Component.translatable("menu.second_tick.open"),
                                button -> client.gui.setScreen(new SecondTickMainMenuScreen(screen)))
                        .bounds(10, 10, width, 22)
                        .build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanel.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new SecondTickScreen());
                }
            }
            tickAmbience(client);
        });
    }

    private static void tickAmbience(Minecraft client) {
        if (client.player == null || client.level == null || !ClientPreferences.ambienceEnabled) {
            ambienceDelay = 20 * 80;
            return;
        }

        if (--ambienceDelay > 0) {
            return;
        }

        double angle = RANDOM.nextDouble() * Math.PI * 2.0;
        double distance = 9.0 + RANDOM.nextDouble() * 7.0;
        double x = client.player.getX() + Math.cos(angle) * distance;
        double y = client.player.getY() + 1.0 + RANDOM.nextDouble() * 2.0;
        double z = client.player.getZ() + Math.sin(angle) * distance;

        client.level.playLocalSound(
                x, y, z,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.AMBIENT,
                0.12F,
                0.45F + RANDOM.nextFloat() * 0.25F,
                false
        );
        ambienceDelay = 20 * (70 + RANDOM.nextInt(100));
    }
}
