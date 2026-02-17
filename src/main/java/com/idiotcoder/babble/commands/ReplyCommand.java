package com.idiotcoder.babble.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.universe.Universe;
import com.idiotcoder.babble.babblePlugin;
import com.idiotcoder.babble.settings.ChannelSettings;

import javax.annotation.Nonnull;
import java.awt.Color;
import java.util.Optional;
import java.util.UUID;

public class ReplyCommand extends AbstractPlayerCommand {


    public ReplyCommand() {
        super("r", "Reply to the last person who whispered you");
        this.setAllowsExtraArguments(true);
    }

    @Override
    protected void execute(
            @Nonnull CommandContext context,
            @Nonnull Store<EntityStore> store,
            @Nonnull Ref<EntityStore> ref,
            @Nonnull PlayerRef playerRef,
            @Nonnull World world
    ) {
        UUID lastWhispererUuid = babblePlugin.getInstance().getSettingsManager().getLastWhisperer(playerRef.getUuid());

        if (lastWhispererUuid == null) {
            context.sendMessage(Message.raw("You have no one to reply to.").color(Color.RED));
            return;
        }

        PlayerRef target = Universe.get().getPlayer(lastWhispererUuid);
        if (target == null) {
            context.sendMessage(Message.raw("That player is no longer online.").color(Color.RED));
            return;
        }


        String input = context.getInputString();
        String[] parts = input.trim().split("\\s+");


        // parts[0] is "r",   the rest is the message
        if (parts.length < 2) {
            context.sendMessage(Message.raw("Usage: /r <player> <message>").color("#FF5555"));
            return;
        }

        String cmd = parts[0];


        // Get everything after the command as the message
        int messageStart = input.indexOf(cmd) + cmd.length();
        String message = input.substring(messageStart).trim();
        // Reusing logic from WhisperCommand
        ChannelSettings targetSettings = babblePlugin.getInstance().getSettingsManager()
                .getSettings(target.getUuid()).getChannel("whisper");

        if (!targetSettings.isEnabled()) {
            context.sendMessage(Message.raw("That player is not accepting whispers.").color(Color.RED));
            return;
        }

        String author = context.sender().getDisplayName();

        target.sendMessage(Message.join(
                Message.raw("[Whisper] ").color(targetSettings.getColor()),
                Message.raw(author).color(Color.GREEN),
                Message.raw(" > " + message).color(targetSettings.getColor())));

        // Update last whisperer for target (the person being replied to)
        babblePlugin.getInstance().getSettingsManager().setLastWhisperer(target.getUuid(), context.sender().getUuid());

        // Also send to author
        context.sendMessage(Message.join(
                Message.raw("[To " + target.getUsername() + "] ").color(targetSettings.getColor()),
                Message.raw(" > " + message).color(targetSettings.getColor())));
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }
}
