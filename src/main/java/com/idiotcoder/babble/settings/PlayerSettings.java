package com.idiotcoder.babble.settings;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerSettings {
    private Map<String, ChannelSettings> channels = new HashMap<>();

    public PlayerSettings() {
        // Default settings
        GlobalSettings global = babblePlugin.getInstance().getSettingsManager().getGlobalSettings();
        for (String channel : global.getCustomChannels()) {
            channels.put(channel, new ChannelSettings());
        }
    }

    public Map<String, ChannelSettings> getChannels() {
        return channels;
    }

    public ChannelSettings getChannel(String name) {
        return channels.computeIfAbsent(name.toLowerCase(), k -> new ChannelSettings());
    }
}
