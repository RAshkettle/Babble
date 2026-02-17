package com.idiotcoder.babble.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.idiotcoder.babble.babblePlugin;
import com.idiotcoder.babble.settings.ChannelSettings;

import javax.annotation.Nonnull;
import java.awt.Color;

/**
 * Proximity Say command (/s) — temporary implementation broadcasting to same-world players only.
 * Once location/chunk APIs are confirmed, replace same-world broadcast with 3-chunk proximity.
 */
public class SayCommand extends AbstractPlayerCommand {
    @Nonnull
    private final RequiredArg<String> messageArg;

    public SayCommand() {
        super("say", "Local proximity chat (temporary: same world)");
        this.messageArg = this.withRequiredArg("message", "com.idiotcoder.babble.commands.say.arg.message",
                ArgTypes.STRING);
        this.addAliases("s");
    }

    @Override
    protected void execute(@Nonnull CommandContext context,
                           @Nonnull Store<EntityStore> store,
                           @Nonnull Ref<EntityStore> ref,
                           @Nonnull PlayerRef playerRef,
                           @Nonnull World world) {
        String message = (String) context.get(this.messageArg);
        String author = context.sender().getDisplayName();

        // Iterate all players in the same world and send if their 'say' channel is enabled
        // and format using their personal 'say' color setting.
        try {
            for (Player targetPlayer : world.getPlayers()) {
                PlayerRef target = targetPlayer.getPlayerRef();
                ChannelSettings targetSay = babblePlugin.getInstance()
                        .getSettingsManager()
                        .getSettings(target.getUuid())
                        .getChannel("say");

                if (!targetSay.isEnabled()) {
                    continue; // Player has disabled the channel; do not show
                }

                target.sendMessage(Message.join(
                        Message.raw("[Say] ").color(targetSay.getColor()),
                        Message.raw(author).color(Color.GREEN),
                        Message.raw(" > " + message).color(targetSay.getColor())
                ));
            }
        } catch (Exception e) {
            // Fallback: notify sender of an error without crashing command pipeline
            context.sendMessage(Message.raw("Failed to deliver say message.").color(Color.RED));
        }
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }
}
