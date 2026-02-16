package com.idiotcoder.babble;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.logger.HytaleLogger;

import com.idiotcoder.babble.commands.MsgCommand;
import com.idiotcoder.babble.commands.babblePluginCommand;
import com.idiotcoder.babble.listeners.PlayerListener;

import javax.annotation.Nonnull;
import java.util.logging.Level;

/**
 * babble - A Hytale server plugin.
 */
public class babblePlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static babblePlugin instance;

    public babblePlugin(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }

    /**
     * Get the plugin instance.
     * @return The plugin instance
     */
    public static babblePlugin getInstance() {
        return instance;
    }

    @Override
    protected void setup() {
        LOGGER.at(Level.INFO).log("[babble] Setting up...");

        // Register commands
        registerCommands();

        // Register event listeners
        registerListeners();

        LOGGER.at(Level.INFO).log("[babble] Setup complete!");
    }

    /**
     * Register plugin commands.
     */
    private void registerCommands() {
        try {
            getCommandRegistry().registerCommand(new babblePluginCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /bab command");
            getCommandRegistry().registerCommand(new MsgCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /msg command");

        } catch (Exception e) {
            LOGGER.at(Level.WARNING).withCause(e).log("[babble] Failed to register commands");
        }
    }

    /**
     * Register event listeners.
     */
    private void registerListeners() {
        EventRegistry eventBus = getEventRegistry();

        try {
            new PlayerListener().register(eventBus);
            LOGGER.at(Level.INFO).log("[babble] Registered player event listeners");
        } catch (Exception e) {
            LOGGER.at(Level.WARNING).withCause(e).log("[babble] Failed to register listeners");
        }
    }

    @Override
    protected void start() {
        LOGGER.at(Level.INFO).log("[babble] Started!");
        LOGGER.at(Level.INFO).log("[babble] Use /bab help for commands");
    }

    @Override
    protected void shutdown() {
        LOGGER.at(Level.INFO).log("[babble] Shutting down...");
        instance = null;
    }
}