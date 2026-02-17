package com.idiotcoder.babble.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.universe.Universe;
import com.idiotcoder.babble.babblePlugin;
import com.idiotcoder.babble.settings.ChannelSettings;

import javax.annotation.Nonnull;
import java.awt.Color;

/**
 * Market channel command (/m) - Broadcasts to everyone across all worlds who has the channel enabled.
 */
public class MarketCommand extends AbstractPlayerCommand {


    public MarketCommand() {
        super("market", "Broadcast a message to the market channel");
        this.setAllowsExtraArguments(true);
        this.addAliases("m");
    }

    @Override
    protected void execute(@Nonnull CommandContext context,
                           @Nonnull Store<EntityStore> store,
                           @Nonnull Ref<EntityStore> ref,
                           @Nonnull PlayerRef playerRef,
                           @Nonnull World world) {
        String input = context.getInputString();
        String[] parts = input.trim().split("\\s+");


        // parts[0] is "m", the rest is the message
        if (parts.length < 2) {
            context.sendMessage(Message.raw("Usage: /m <player> <message>").color("#FF5555"));
            return;
        }

        String cmd = parts[0];

        // Get everything after the command as the message
        int messageStart = cmd.length();
        String message = input.substring(messageStart).trim();



        if (message.isEmpty()) {
            context.sendMessage(Message.raw("Usage: /m <message>").color(Color.RED));
            return;
        }
        String author = context.sender().getDisplayName();

        // Broadcast to all online players across all worlds
        for (PlayerRef target : Universe.get().getPlayers()) {
            ChannelSettings targetMarket = babblePlugin.getInstance()
                    .getSettingsManager()
                    .getSettings(target.getUuid())
                    .getChannel("market");

            if (!targetMarket.isEnabled()) {
                continue;
            }

            target.sendMessage(Message.join(
                    Message.raw("[Market] ").color(targetMarket.getColor()),
                    Message.raw(author).color(Color.GREEN),
                    Message.raw(" > " + message).color(targetMarket.getColor())
            ));
        }
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }
}
