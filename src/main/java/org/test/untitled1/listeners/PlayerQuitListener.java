package org.test.untitled1.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.test.untitled1.RankPlugin;

public class PlayerQuitListener implements Listener {
    private final RankPlugin plugin;

    public PlayerQuitListener(RankPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getRankManager().resetPlayer(event.getPlayer());
    }
}
