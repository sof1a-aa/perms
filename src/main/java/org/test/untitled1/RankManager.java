package org.test.untitled1;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class RankManager {
    private final RankPlugin plugin;
    private final Map<String, List<String>> permissions = new HashMap<>();
    private final Map<String, RankInfo> playersRankInfo = new HashMap<>();
    private final Map<String, PermissionAttachment> playersAttachments = new HashMap<>();

    public RankManager(RankPlugin plugin) {
        this.plugin = plugin;
    }

    public void addPerms(Player player) {
        PermissionAttachment attachment = player.addAttachment(plugin);

        for (String perm : permissions.get(player.getName())) {
            attachment.setPermission(perm, true);
        }

        playersAttachments.put(player.getName(), attachment);
        player.updateCommands();

        player.getEffectivePermissions().forEach(p ->
                plugin.getLogger().info(p.getPermission() + " = " + p.getValue())
        );

    }

    public void addPlayer(Player player) {
        Connection conn = plugin.getDbManager().getConnection();

        if (permissions.containsKey(player.getName())) {
            return;
        }

        String rank = "";
        ColorMode colorMode = ColorMode.Default;
        String color1 = "";
        String color2 = "";


        try (PreparedStatement stmt = conn.prepareStatement("SELECT ranks.name, ranks.color_mode, ranks.color1, ranks.color2 FROM player_ranks INNER JOIN ranks ON player_ranks.rank_id = ranks.id WHERE player_ranks.player_name = ?")) {
            stmt.setString(1, player.getName());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rank = rs.getString("ranks.name");
                    colorMode = ColorMode.fromString(rs.getString("ranks.color_mode"));
                    color1 = rs.getString("color1");
                    color2 = rs.getString("color2");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        try (PreparedStatement stmt = conn.prepareStatement("SELECT permission FROM rank_permissions INNER JOIN ranks ON ranks.id = rank_permissions.rank_id WHERE ranks.name = ?")) {
            stmt.setString(1, rank);
            try (ResultSet rs = stmt.executeQuery()) {
                String name = player.getName();
                List<String> perms = new LinkedList<>();

                while (rs.next()) {
                    String perm = rs.getString("permission");
                    perms.add(perm);
                }

                permissions.put(name, perms);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        playersRankInfo.put(player.getName(), new RankInfo(rank, colorMode, color1, color2));
        addPerms(player);
    }

    public void resetPlayer(Player player) {
        String name = player.getName();

        playersAttachments.remove(name);
        playersRankInfo.remove(name);
        permissions.remove(name);
        player.updateCommands();
    }

    public void setRank(Player player, String rankName) {
        resetPlayer(player);

        Connection conn = plugin.getDbManager().getConnection();

        int id = 0;
        try (PreparedStatement stmt = conn.prepareStatement("SELECT id FROM ranks WHERE name = ?")) {
            stmt.setString(1, rankName);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                id = rs.getInt("id");
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Не удалось найти ID ранга");
            throw new RuntimeException(e);
        }

        try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO player_ranks (player_name, rank_id) VALUES (?, ?) ON DUPLICATE KEY UPDATE rank_id = ?")) {
            stmt.setString(1, player.getName());
            stmt.setInt(2, id);
            stmt.setInt(3, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("Не удалось установить привилегию");
            throw new RuntimeException(e);
        }

        addPlayer(player);
    }

    public void createRank(String name, ColorMode colorMode, String color1, String color2, List<String> perms) {
        Connection conn = plugin.getDbManager().getConnection();

        long id;

        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO ranks (name, color_mode, color1, color2) VALUES (?, ?, ?, ?)",
                PreparedStatement.RETURN_GENERATED_KEYS
        )) {
            stmt.setString(1, name);
            stmt.setString(2, colorMode.toString());
            stmt.setString(3, color1);
            stmt.setString(4, color2);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    id = rs.getLong(1);
                } else {
                    plugin.getLogger().warning("Не удалось получить ID ранга");
                    throw new RuntimeException("Не удалось получить ID ранга");
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("Не удалось сохранить привилегию");
            throw new RuntimeException(e);
        }

        long finalId = id;
        for (String perm : perms) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO rank_permissions (rank_id, permission) VALUES (?, ?)"
            )) {
                stmt.setLong(1, finalId);
                stmt.setString(2, perm);
                stmt.executeUpdate();
            } catch (SQLException e) {
                plugin.getLogger().warning("Не удалось сохранить разрешения");
                throw new RuntimeException(e);
            }
        }

    }

    public String getPrefix(Player player) {
        String name = player.getName();
        if (!playersRankInfo.containsKey(name)) return "";

        RankInfo rankInfo = playersRankInfo.get(player.getName());

        if (rankInfo.colorMode() == ColorMode.Gradient) {
            return "[<gradient:" + rankInfo.color1() + ':' + rankInfo.color2() + '>' + rankInfo.name() + "</gradient>]";
        }

        return "[<" + rankInfo.color1() + '>' + rankInfo.name() + "</" + rankInfo.color1() + ">]";
    }

}
