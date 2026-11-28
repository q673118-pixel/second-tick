package dev.secondtick;

import dev.secondtick.command.SecondTickCommands;
import dev.secondtick.registry.ModBlockEntities;
import dev.secondtick.registry.ModBlocks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SecondTick implements ModInitializer {
    public static final String MOD_ID = "second_tick";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Keep legacy block registrations so existing test worlds can still read old marker blocks.
        ModBlocks.initialize();
        ModBlockEntities.initialize();
        SecondTickCommands.register();
        LOGGER.info("SECOND TICK V0.1 initialized for Minecraft 26.3 with Immersive Portals Reborn");
    }
}
