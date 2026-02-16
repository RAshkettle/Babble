package com.idiotcoder.babble.ui;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.awt.Color;
import java.util.List;
import java.util.logging.Level;
import javax.annotation.Nonnull;





/**
 * Admin UI
 * A simple interactive admin page showing plugin information
 * with refresh and close buttons.
 */
public class AdminUI extends InteractiveCustomUIPage<AdminUI.UIEventData> {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    // Path relative to Common/UI/Custom/
    public static final String LAYOUT = "babble/admin.ui";

    private final PlayerRef playerRef;
    private static final List<Color> COLORS = List.of(
            Color.ORANGE, Color.GREEN, Color.CYAN, Color.PINK, Color.YELLOW, Color.WHITE, Color.RED
    );

    public AdminUI(@Nonnull PlayerRef playerRef) {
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
        // Load base layout
        cmd.append(LAYOUT);

        // Bind refresh button
        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#AddChannelButton",
            new EventData().append("Action", "add"),
            false
        );

        // Bind close button
        evt.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#CloseButton",
            new EventData().append("Action", "close"),
            false
        );
    }

    @Override
    public void handleDataEvent(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull Store<EntityStore> store,
            @Nonnull UIEventData data
    ) {
        if (data.action == null) return;

        UICommandBuilder cmd = new UICommandBuilder();

        switch (data.action) {
            case "add":
                try {
                    Player player = store.getComponent(ref, Player.getComponentType());
                    if (player == null) {
                        LOGGER.at(Level.INFO).log("[babble] ERROR:  Could not get Player Component");
                        return;
                    }

                    AddChannelsUI addChannelUI = new AddChannelsUI(playerRef);
                    player.getPageManager().openCustomPage(ref, store, addChannelUI);
                } catch (Exception e) {
                    LOGGER.at(Level.INFO).log("[babble] ERROR:  Error getting Add Channels UI");
                }
                break;

            case "close":
                this.close();
                break;
        }
    }

    /**
     * Event data class with codec for handling UI events.
     */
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