package org.test.untitled1.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.jetbrains.annotations.NotNull;
import org.test.untitled1.ColorMode;
import org.test.untitled1.RankPlugin;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.ArrayList;
import java.util.List;

public class CreateRankCommand implements CommandExecutor {
    private static final String HEX_PATTERN = "^#([a-fA-F0-9]{6}|[a-fA-F0-9]{3})$";
    private static final Pattern pattern = Pattern.compile(HEX_PATTERN);
    private final RankPlugin plugin;

    public CreateRankCommand(RankPlugin plugin) {
        this.plugin = plugin;
    }

    // Syntax:
    // /createrank [name] [color plain [col1] | grad [col1] [col2]] [perms]
    // [name] and [perms] are required
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof ConsoleCommandSender)) {
            sender.sendMessage("Эту команду может исполнять только консоль.");
            return true;
        }

        // at least name + one permission
        if (args.length < 2) {
            return false;
        }

        String rankName = args[0];
        ColorMode colorMode = ColorMode.Default;
        String col1 = "#FFFFFF";
        String col2 = "";
        List<String> perms = new ArrayList<>();


        int i = 1;
        while (i < args.length) {
            if (args[i].equalsIgnoreCase("color")) {
                // Then at least 3 params: [plain col1] and at least 1 perm in [perms]

                if (!(i + 3 <= args.length)) {
                    return false;
                }

                if (args[i + 1].equalsIgnoreCase("plain")) {
                    Matcher matcher = pattern.matcher(args[i + 2]);

                    if (!matcher.matches()) return false;

                    colorMode = ColorMode.Plain;
                    col1 = args[i + 2];

                    i += 3;
                } else if (args[i + 1].equalsIgnoreCase("grad")) {
                    Matcher matcherCol1 = pattern.matcher(args[i + 2]);
                    if (!matcherCol1.matches()) return false;

                    Matcher matcherCol2 = pattern.matcher(args[i + 3]);
                    if (!matcherCol2.matches()) return false;


                    colorMode = ColorMode.Gradient;
                    col1 = args[i + 2];
                    col2 = args[i + 3];

                    i += 4;
                } else {
                    return false;
                }

            } else {
                perms.add(args[i]);
                i++;
            }
        }

        plugin.getRankManager().createRank(rankName, colorMode, col1, col2, perms);

        return true;
    }
}
