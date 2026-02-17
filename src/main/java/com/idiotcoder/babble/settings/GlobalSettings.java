package com.idiotcoder.babble.settings;

import java.util.ArrayList;
import java.util.List;

public class GlobalSettings {
    private List<String> customChannels = new ArrayList<>();

    public GlobalSettings() {
        // Initial defaults
        if (!customChannels.contains("whisper")) {
            customChannels.add("whisper");
        }
        if (!customChannels.contains("say")) {
            customChannels.add("say");
        }
        if (!customChannels.contains("global")) {
            customChannels.add("global");
        }
        if (!customChannels.contains("help")) {
            customChannels.add("help");
        }
        if (!customChannels.contains("market")) {
            customChannels.add("market");
        }
    }

    public List<String> getCustomChannels() {
        return customChannels;
    }

    public void addChannel(String name) {
        if (!customChannels.contains(name.toLowerCase())) {
            customChannels.add(name.toLowerCase());
        }
    }
}
