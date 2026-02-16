package com.idiotcoder.babble.ui;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import com.idiotcoder.babble.babblePlugin;
import com.idiotcoder.babble.settings.ChannelSettings;
import com.idiotcoder.babble.settings.PlayerSettings;

import java.awt.Color;
import java.util.List;
import javax.annotation.Nonnull;

/**
 * babble Channels UI
 *
 * Allows players to configure their chat channel preferences.
 */
public class ChannelsUI extends InteractiveCustomUIPage<ChannelsUI.UIEventData> {

    public static final String LAYOUT = "babble/Channels.ui";

    private final PlayerRef playerRef;
    private static final List<Color> COLORS = List.of(
            Color.ORANGE, Color.GREEN, Color.CYAN, Color.PINK, Color.YELLOW, Color.WHITE, Color.RED
    );

    public ChannelsUI(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, UIEventData.CODEC);
        this.playerRef = playerRef;
    }

    @Override
    public void build(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull UICommandBuilder cmd,
            @Nonnull UIEventBuilder evt,
            @Nonnull Store<EntityStore> store
    ) {
        cmd.append(LAYOUT);

        PlayerSettings settings = babblePlugin.getInstance().getSettingsManager().getSettings(playerRef.getUuid());
        ChannelSettings whisper = settings.getChannel("whisper");

        cmd.set("#WhisperToggle.Text", whisper.isEnabled() ? "Enabled" : "Disabled");
        cmd.set("#WhisperColor.Text", "Color: " + getColorName(whisper.getColor()));

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#RefreshButton",
            new EventData().append("Action", "refresh"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#WhisperToggle",
            new EventData().append("Action", "toggle_whisper"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#WhisperColor",
            new EventData().append("Action", "cycle_whisper_color"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#CloseButton",
            new EventData().append("Action", "close"),
            false
        );
    }

    private String getColorName(Color color) {
        if (color.equals(Color.ORANGE)) return "Orange";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.CYAN)) return "Cyan";
        if (color.equals(Color.PINK)) return "Pink";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.RED)) return "Red";
        return "Unknown";
    }

    @Override
    public void handleDataEvent(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull Store<EntityStore> store,
            @Nonnull UIEventData data
    ) {
        if (data.action == null) return;

        PlayerSettings settings = babblePlugin.getInstance().getSettingsManager().getSettings(playerRef.getUuid());
        ChannelSettings whisper = settings.getChannel("whisper");
        UICommandBuilder cmd = new UICommandBuilder();

        switch (data.action) {
            case "refresh":
                cmd.set("#StatusText.Text", "Settings reloaded from memory.");
                cmd.set("#WhisperToggle.Text", whisper.isEnabled() ? "Enabled" : "Disabled");
                cmd.set("#WhisperColor.Text", "Color: " + getColorName(whisper.getColor()));
                this.sendUpdate(cmd, false);
                break;

            case "toggle_whisper":
                whisper.setEnabled(!whisper.isEnabled());
                cmd.set("#WhisperToggle.Text", whisper.isEnabled() ? "Enabled" : "Disabled");
                cmd.set("#StatusText.Text", "Whisper toggled " + (whisper.isEnabled() ? "ON" : "OFF"));
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "cycle_whisper_color":
                int currentIndex = -1;
                for (int i = 0; i < COLORS.size(); i++) {
                    if (COLORS.get(i).equals(whisper.getColor())) {
                        currentIndex = i;
                        break;
                    }
                }
                int nextIndex = (currentIndex + 1) % COLORS.size();
                whisper.setColor(COLORS.get(nextIndex));
                cmd.set("#WhisperColor.Text", "Color: " + getColorName(whisper.getColor()));
                cmd.set("#StatusText.Text", "Whisper color updated.");
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "close":
                this.close();
                break;
        }
    }

    public static class UIEventData {
        public static final BuilderCodec<UIEventData> CODEC = BuilderCodec.builder(
                UIEventData.class, UIEventData::new
        )
        .append(new KeyedCodec<>("Action", Codec.STRING), (e, v) -> e.action = v, e -> e.action)
        .add()
        .build();

        private String action;

        public UIEventData() {}
    }
}
