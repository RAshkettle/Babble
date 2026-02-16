package com.idiotcoder.babble.commands;

import javax.annotation.Nonnull;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.universe.PlayerRef;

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

        String author = ctx.sender().getDisplayName();
        String message = (String) ctx.get(this.messageArg);

        target.sendMessage(Message.join(
                Message.raw("[Whisper] ").color(Color.ORANGE),
                Message.raw(author).color(Color.GREEN),
                Message.raw(" > " + message).color(Color.WHITE)));
    }

    @Override
    protected boolean canGeneratePermission() {
        return false; // No permission required for base command
    }
}