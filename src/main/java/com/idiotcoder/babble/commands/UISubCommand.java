package com.idiotcoder.babble.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import com.idiotcoder.babble.ui.AdminUI;

import javax.annotation.Nonnull;

/**
 * /bab ui - Open the plugin admin UI
 *
 * Extends AbstractPlayerCommand to ensure proper thread handling
 * when opening custom UI pages.
 */
public class UISubCommand extends AbstractPlayerCommand {

    public UISubCommand() {
        this("ui");
    }

    protected UISubCommand(String name) {
        super(name, "Open the plugin admin UI");
        if (name.equals("ui")) {
            this.addAliases(new String[]{"adminui", "gui"});
        }
    }

    @Override
    protected boolean canGeneratePermission() {
        return true;
    }

    /**
     * Called on the world thread with proper player context.
     */
    @Override
    protected void execute(
            @Nonnull CommandContext context,
            @Nonnull Store<EntityStore> store,
            @Nonnull Ref<EntityStore> ref,
            @Nonnull PlayerRef playerRef,
            @Nonnull World world
    ) {
        context.sendMessage(Message.raw("Opening babble Admin UI..."));

        try {
            // Get the player component (safe - we're on world thread)
            Player player = store.getComponent(ref, Player.getComponentType());
            if (player == null) {
                context.sendMessage(Message.raw("Error: Could not get Player component."));
                return;
            }

            // Create and open the custom page
            AdminUI adminPage = new AdminUI(playerRef);
            player.getPageManager().openCustomPage(ref, store, adminPage);
            context.sendMessage(Message.raw("Admin UI opened. Press ESC to close."));
        } catch (Exception e) {
            context.sendMessage(Message.raw("Error opening Admin UI: " + e.getMessage()));
        }
    }
}