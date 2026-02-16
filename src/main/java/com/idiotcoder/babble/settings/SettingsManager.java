package com.idiotcoder.babble.settings;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hypixel.hytale.logger.HytaleLogger;
import com.idiotcoder.babble.babblePlugin;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class SettingsManager {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    private final Map<UUID, PlayerSettings> playerSettingsMap = new HashMap<>();
    private final Path dataFolder;
    private GlobalSettings globalSettings;

    public SettingsManager(babblePlugin plugin) {
        this.dataFolder = plugin.getDataPath();
        if (!dataFolder.toFile().exists()) {
            dataFolder.toFile().mkdirs();
        }
        this.globalSettings = loadGlobalSettings();
    }

    public GlobalSettings getGlobalSettings() {
        return globalSettings;
    }

    public void saveGlobalSettings() {
        File globalFile = dataFolder.resolve("global_settings.json").toFile();
        try (FileWriter writer = new FileWriter(globalFile)) {
            GSON.toJson(globalSettings, writer);
        } catch (IOException e) {
            LOGGER.at(Level.WARNING).withCause(e).log("[babble] Failed to save global settings");
        }
    }

    private GlobalSettings loadGlobalSettings() {
        File globalFile = dataFolder.resolve("global_settings.json").toFile();
        if (!globalFile.exists()) {
            return new GlobalSettings();
        }
        try (FileReader reader = new FileReader(globalFile)) {
            GlobalSettings settings = GSON.fromJson(reader, GlobalSettings.class);
            return settings != null ? settings : new GlobalSettings();
        } catch (IOException e) {
            LOGGER.at(Level.WARNING).withCause(e).log("[babble] Failed to load global settings");
            return new GlobalSettings();
        }
    }

    public PlayerSettings getSettings(UUID uuid) {
        return playerSettingsMap.computeIfAbsent(uuid, k -> loadSettings(uuid));
    }

    public void saveSettings(UUID uuid) {
        PlayerSettings settings = playerSettingsMap.get(uuid);
        if (settings == null) return;

        File playerFile = getPlayerFile(uuid);
        try (FileWriter writer = new FileWriter(playerFile)) {
            GSON.toJson(settings, writer);
        } catch (IOException e) {
            LOGGER.at(Level.WARNING).withCause(e).log("[babble] Failed to save settings for player " + uuid);
        }
    }

    private PlayerSettings loadSettings(UUID uuid) {
        File playerFile = getPlayerFile(uuid);
        if (!playerFile.exists()) {
            return new PlayerSettings(globalSettings);
        }

        try (FileReader reader = new FileReader(playerFile)) {
            PlayerSettings settings = GSON.fromJson(reader, PlayerSettings.class);
            return settings != null ? settings : new PlayerSettings(globalSettings);
        } catch (IOException e) {
            LOGGER.at(Level.WARNING).withCause(e).log("[babble] Failed to load settings for player " + uuid);
            return new PlayerSettings(globalSettings);
        }
    }

    private File getPlayerFile(UUID uuid) {
        return dataFolder.resolve(uuid.toString() + ".json").toFile();
    }

    public void unloadPlayer(UUID uuid) {
        saveSettings(uuid);
        playerSettingsMap.remove(uuid);
    }

    public void setLastWhisperer(UUID playerUuid, UUID whispererUuid) {
        // Set in PlayerSettings
        getSettings(playerUuid).setLastWhispererUuid(whispererUuid);
        saveSettings(playerUuid); // Save immediately to persist
    }

    public UUID getLastWhisperer(UUID playerUuid) {
        // Get from PlayerSettings
        return getSettings(playerUuid).getLastWhispererUuid();
    }
}
