package org.test.untitled1.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.test.untitled1.RankPlugin;

public class SetRankCommand implements CommandExecutor {
    private final RankPlugin plugin;

    public SetRankCommand(RankPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof ConsoleCommandSender)) {
            sender.sendMessage("Эту команду может исполнять только консоль.");
            return true;
        }

        if (args.length != 2) {
            return false;
        }

        String name = args[0];
        String rank = args[1];

        Player player = Bukkit.getPlayerExact(name);

        if (player == null) {
            sender.sendMessage("Не удалось найти такого игрока.");
            return true;
        }

        plugin.getRankManager().setRank(player, rank);
        return true;
    }
}
