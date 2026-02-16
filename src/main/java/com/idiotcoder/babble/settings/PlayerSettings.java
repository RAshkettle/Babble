package com.idiotcoder.babble.settings;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerSettings {
    private Map<String, ChannelSettings> channels = new HashMap<>();
    private UUID lastWhispererUuid;

    public PlayerSettings(GlobalSettings global) {
        // Default settings
        for (String channel : global.getCustomChannels()) {
            channels.put(channel, new ChannelSettings());
        }
        this.lastWhispererUuid = null;
    }

    public Map<String, ChannelSettings> getChannels() {
        return channels;
    }

    public ChannelSettings getChannel(String name) {
        return channels.computeIfAbsent(name.toLowerCase(), k -> new ChannelSettings());
    }

    public UUID getLastWhispererUuid() {
        return lastWhispererUuid;
    }

    public void setLastWhispererUuid(UUID lastWhispererUuid) {
        this.lastWhispererUuid = lastWhispererUuid;
    }
}
