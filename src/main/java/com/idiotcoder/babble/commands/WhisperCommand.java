package com.idiotcoder.babble.commands;

import javax.annotation.Nonnull;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.idiotcoder.babble.babblePlugin;
import com.idiotcoder.babble.settings.ChannelSettings;

import java.awt.Color;

public class WhisperCommand extends CommandBase {
    @Nonnull
    private final RequiredArg<PlayerRef> playerArg;


    public WhisperCommand() {
        super("whisper", "Send a private message to a player", false);
        this.playerArg = this.withRequiredArg("player", "com.idiotcoder.babble.commands.msg.arg.player",
                ArgTypes.PLAYER_REF);
        this.setAllowsExtraArguments(true);

        // Add alias
        this.addAliases("w");
    }

    @Override
    protected void executeSync(@Nonnull CommandContext ctx) {
        PlayerRef target = (PlayerRef) ctx.get(this.playerArg);

        // Check if target is accepting whispers
        ChannelSettings targetSettings = babblePlugin.getInstance().getSettingsManager()
                .getSettings(target.getUuid()).getChannel("whisper");
        
        if (!targetSettings.isEnabled()) {
            ctx.sendMessage(Message.raw("That player is not accepting whispers.").color(Color.RED));
            return;
        }


        String input = ctx.getInputString();
        String[] parts = input.trim().split("\\s+");


        // parts[0] is "w", parts[1] is the recipient,  the rest is the message
        if (parts.length < 3) {
            ctx.sendMessage(Message.raw("Usage: /w <player> <message>").color("#FF5555"));
            return;
        }

        String cmd = parts[0];
        String user = parts[1];

        // Get everything after the command as the message
        int messageStart = input.indexOf(user) + user.length();
        String message = input.substring(messageStart).trim();



        String author = ctx.sender().getDisplayName();


        // Get sender's preferred color for whispers (optional: sender could define how they SEE whispers or how they SEND them. 
        // Usually, channel color is global or receiver's preference. 
        // The prompt says "define the message color", likely for their own incoming whispers or outgoing. 
        // Let's assume it's for the message they receive.
        
        target.sendMessage(Message.join(
                Message.raw("[Whisper] ").color(targetSettings.getColor()),
                Message.raw(author).color(Color.GREEN),
                Message.raw(" > " + message).color(targetSettings.getColor())));
        
        // Update last whisperer for target
        babblePlugin.getInstance().getSettingsManager().setLastWhisperer(target.getUuid(), ctx.sender().getUuid());

        // Also send to author
        ctx.sendMessage(Message.join(
                Message.raw("[To " + target.getUsername() + "] ").color(targetSettings.getColor()),
                Message.raw(" > " + message).color(targetSettings.getColor())));
    }

    @Override
    protected boolean canGeneratePermission() {
        return false; // No permission required for base command
    }
}