package org.test.untitled1;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.test.untitled1.commands.CreateRankCommand;
import org.test.untitled1.commands.SetRankCommand;
import org.test.untitled1.listeners.ChatListener;
import org.test.untitled1.listeners.PlayerJoinListener;
import org.test.untitled1.listeners.PlayerQuitListener;

import java.sql.SQLException;
import java.util.Objects;

public final class RankPlugin extends JavaPlugin implements Listener {

    private DatabaseManager dbManager;
    private RankManager rankManager;

    @Override
    public void onEnable() {
        Objects.requireNonNull(this.getCommand("createrank")).setExecutor(new CreateRankCommand(this));
        Objects.requireNonNull(this.getCommand("setrank")).setExecutor(new SetRankCommand(this));
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);

        dbManager = new DatabaseManager();
        rankManager = new RankManager(this);

        try {
            dbManager.connect("localhost", "ranks", "root", "root");
        } catch (SQLException e) {
            getLogger().severe("Не удалось подключиться к MySQL");
        }
    }

    @Override
    public void onDisable() {
        try {
            dbManager.close();
        } catch (SQLException ignored) {

        }
    }

    public DatabaseManager getDbManager() {
        return dbManager;
    }

    public RankManager getRankManager() {
        return rankManager;
    }
}
