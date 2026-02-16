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
        
        UISubCommand uiSubCommand = new UISubCommand();
        this.addSubCommand(uiSubCommand);
    }

    @Override
    protected boolean canGeneratePermission() {
        return true;
    }
}