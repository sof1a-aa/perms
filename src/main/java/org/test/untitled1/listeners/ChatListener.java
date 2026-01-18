package org.test.untitled1.listeners;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jspecify.annotations.NonNull;
import org.test.untitled1.RankPlugin;

public class ChatListener implements Listener, ChatRenderer {
    private final RankPlugin plugin;

    public ChatListener(RankPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        event.renderer(this);
    }

    @Override
    public @NonNull Component render(@NonNull Player source,
                                     @NonNull Component sourceDisplayName,
                                     @NonNull Component message,
                                     @NonNull Audience viewer) {
        String prefix = plugin.getRankManager().getPrefix(source);
        MiniMessage mm = MiniMessage.miniMessage();
        System.out.println(prefix);

        return mm.deserialize(prefix)
                .append(Component.text(" ["))
                .append(sourceDisplayName)
                .append(Component.text("] "))
                .append(message);
    }
}
