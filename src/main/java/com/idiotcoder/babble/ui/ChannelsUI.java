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
        ChannelSettings say = settings.getChannel("say");
        ChannelSettings help = settings.getChannel("help");
        ChannelSettings market = settings.getChannel("market");

        cmd.set("#WhisperToggle.Text", whisper.isEnabled() ? "Enabled" : "Disabled");
        cmd.set("#WhisperColor.Text", "Color: " + getColorName(whisper.getColor()));

        cmd.set("#SayToggle.Text", say.isEnabled() ? "Enabled" : "Disabled");
        cmd.set("#SayColor.Text", "Color: " + getColorName(say.getColor()));

        cmd.set("#HelpToggle.Text", help.isEnabled() ? "Enabled" : "Disabled");
        cmd.set("#HelpColor.Text", "Color: " + getColorName(help.getColor()));

        cmd.set("#MarketToggle.Text", market.isEnabled() ? "Enabled" : "Disabled");
        cmd.set("#MarketColor.Text", "Color: " + getColorName(market.getColor()));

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
            "#SayToggle",
            new EventData().append("Action", "toggle_say"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#SayColor",
            new EventData().append("Action", "cycle_say_color"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#HelpToggle",
            new EventData().append("Action", "toggle_help"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#HelpColor",
            new EventData().append("Action", "cycle_help_color"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#MarketToggle",
            new EventData().append("Action", "toggle_market"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#MarketColor",
            new EventData().append("Action", "cycle_market_color"),
            false
        );

        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#CloseButton",
            new EventData().append("Action", "close"),
            false
        );
    }

    private void cycleColor(ChannelSettings channel, String componentId, String channelName, UICommandBuilder cmd) {
        int currentIndex = -1;
        for (int i = 0; i < COLORS.size(); i++) {
            if (COLORS.get(i).equals(channel.getColor())) {
                currentIndex = i;
                break;
            }
        }
        int nextIndex = (currentIndex + 1) % COLORS.size();
        channel.setColor(COLORS.get(nextIndex));
        cmd.set(componentId + ".Text", "Color: " + getColorName(channel.getColor()));
        cmd.set("#StatusText.Text", channelName + " color updated.");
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
        ChannelSettings say = settings.getChannel("say");
        ChannelSettings help = settings.getChannel("help");
        ChannelSettings market = settings.getChannel("market");
        UICommandBuilder cmd = new UICommandBuilder();

        switch (data.action) {
            case "toggle_whisper":
                whisper.setEnabled(!whisper.isEnabled());
                cmd.set("#WhisperToggle.Text", whisper.isEnabled() ? "Enabled" : "Disabled");
                cmd.set("#StatusText.Text", "Whisper toggled " + (whisper.isEnabled() ? "ON" : "OFF"));
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "cycle_whisper_color":
                cycleColor(whisper, "#WhisperColor", "Whisper", cmd);
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "toggle_say":
                say.setEnabled(!say.isEnabled());
                cmd.set("#SayToggle.Text", say.isEnabled() ? "Enabled" : "Disabled");
                cmd.set("#StatusText.Text", "/say toggled " + (say.isEnabled() ? "ON" : "OFF"));
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "cycle_say_color":
                cycleColor(say, "#SayColor", "/say", cmd);
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "toggle_help":
                help.setEnabled(!help.isEnabled());
                cmd.set("#HelpToggle.Text", help.isEnabled() ? "Enabled" : "Disabled");
                cmd.set("#StatusText.Text", "/help toggled " + (help.isEnabled() ? "ON" : "OFF"));
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "cycle_help_color":
                cycleColor(help, "#HelpColor", "/help", cmd);
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "toggle_market":
                market.setEnabled(!market.isEnabled());
                cmd.set("#MarketToggle.Text", market.isEnabled() ? "Enabled" : "Disabled");
                cmd.set("#StatusText.Text", "/market toggled " + (market.isEnabled() ? "ON" : "OFF"));
                this.sendUpdate(cmd, false);
                babblePlugin.getInstance().getSettingsManager().saveSettings(playerRef.getUuid());
                break;

            case "cycle_market_color":
                cycleColor(market, "#MarketColor", "/market", cmd);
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
