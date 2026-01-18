package org.test.untitled1.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.test.untitled1.RankPlugin;

public class PlayerJoinListener implements Listener {
    private final RankPlugin plugin;

    public PlayerJoinListener(RankPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getRankManager().addPlayer(event.getPlayer());
    }
}
