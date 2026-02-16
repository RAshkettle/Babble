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

import com.idiotcoder.babble.ui.ChannelsUI;

import javax.annotation.Nonnull;

/**
 * /channels - Open the chat channels configuration UI
 */
public class ChannelsCommand extends AbstractPlayerCommand {

    public ChannelsCommand() {
        super("channels", "Open chat channel settings");
        this.addAliases("ch");
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }

    @Override
    protected void execute(
            @Nonnull CommandContext context,
            @Nonnull Store<EntityStore> store,
            @Nonnull Ref<EntityStore> ref,
            @Nonnull PlayerRef playerRef,
            @Nonnull World world
    ) {
        try {
            Player player = store.getComponent(ref, Player.getComponentType());
            if (player == null) {
                context.sendMessage(Message.raw("Error: Could not get Player component."));
                return;
            }

            ChannelsUI channelsPage = new ChannelsUI(playerRef);
            player.getPageManager().openCustomPage(ref, store, channelsPage);
        } catch (Exception e) {
            context.sendMessage(Message.raw("Error opening channels UI: " + e.getMessage()));
        }
    }
}
