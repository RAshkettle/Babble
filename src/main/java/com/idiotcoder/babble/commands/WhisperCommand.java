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

    @Nonnull
    private final RequiredArg<String> messageArg;

    public WhisperCommand() {
        super("whisper", "Send a private message to a player", false);
        this.playerArg = this.withRequiredArg("player", "com.idiotcoder.babble.commands.msg.arg.player",
                ArgTypes.PLAYER_REF);
        this.messageArg = this.withRequiredArg("message", "com.idiotcoder.babble.commands.msg.arg.message",
                ArgTypes.STRING);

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

        String author = ctx.sender().getDisplayName();
        String message = (String) ctx.get(this.messageArg);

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