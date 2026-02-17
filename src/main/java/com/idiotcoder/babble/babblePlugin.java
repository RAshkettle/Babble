package com.idiotcoder.babble;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.logger.HytaleLogger;

import com.idiotcoder.babble.commands.ChannelsCommand;
import com.idiotcoder.babble.commands.ReplyCommand;
import com.idiotcoder.babble.commands.WhisperCommand;
import com.idiotcoder.babble.commands.SayCommand;
import com.idiotcoder.babble.commands.HelpCommand;
import com.idiotcoder.babble.commands.MarketCommand;
import com.idiotcoder.babble.commands.babblePluginCommand;
import com.idiotcoder.babble.listeners.PlayerListener;
import com.idiotcoder.babble.settings.SettingsManager;

import javax.annotation.Nonnull;
import java.nio.file.Path;
import java.util.logging.Level;

/**
 * babble - A Hytale server plugin.
 */
public class babblePlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static babblePlugin instance;
    private SettingsManager settingsManager;

    private final JavaPluginInit init;

    public babblePlugin(@Nonnull JavaPluginInit init) {
        super(init);
        this.init = init;
        instance = this;
    }

    /**
     * Get the plugin instance.
     * @return The plugin instance
     */
    public static babblePlugin getInstance() {
        return instance;
    }

    public SettingsManager getSettingsManager() {
        return settingsManager;
    }

    public Path getDataPath() {
        return init.getDataDirectory();
    }

    @Override
    protected void setup() {
        LOGGER.at(Level.INFO).log("[babble] Setting up...");

        // Initialize settings manager
        this.settingsManager = new SettingsManager(this);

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
            getCommandRegistry().registerCommand(new ChannelsCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /channels command");
            getCommandRegistry().registerCommand(new WhisperCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /whisper command");
            getCommandRegistry().registerCommand(new ReplyCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /r command");
            getCommandRegistry().registerCommand(new SayCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /s command");
            getCommandRegistry().registerCommand(new HelpCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /h command");
            getCommandRegistry().registerCommand(new MarketCommand());
            LOGGER.at(Level.INFO).log("[babble] Registered /m command");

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