package com.idiotcoder.babble.commands;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

/**
 * Main command for babble plugin.
 * Usage:
 * - /bab help - Show available commands
 * - /bab info - Show plugin information
 * - /bab reload - Reload plugin configuration
 * - /bab ui - Open the plugin dashboard
 */
public class babblePluginCommand extends AbstractCommandCollection {

    public babblePluginCommand() {
        super("bab", "babble plugin commands");

        // Add subcommands
        this.addSubCommand(new HelpSubCommand());
        this.addSubCommand(new InfoSubCommand());
        this.addSubCommand(new ReloadSubCommand());
        this.addSubCommand(new UISubCommand());
    }

    @Override
    protected boolean canGeneratePermission() {
        return false; // No permission required for base command
    }
}