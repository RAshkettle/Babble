package com.idiotcoder.babble.listeners;



import com.idiotcoder.babble.chat.MessageFormatter;
import com.hypixel.hytale.server.core.event.events.player.PlayerChatEvent;

public class PlayerChatListener {
    private static final MessageFormatter FORMATTER = new MessageFormatter();

    public static void onPlayerChat(PlayerChatEvent event) {
        event.setFormatter(FORMATTER);
    }
}