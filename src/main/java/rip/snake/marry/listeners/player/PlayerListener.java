package rip.snake.marry.listeners.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import rip.snake.marry.Marry;
import rip.snake.marry.listeners.BaseListener;

import java.util.UUID;

public class PlayerListener extends BaseListener {

    public PlayerListener(Marry plugin) {
        super(plugin);
    }

    @EventHandler
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        String username = event.getName();
        UUID uuid = event.getUniqueId();

        plugin.getPlayers().loadPlayer(uuid, username);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        plugin.getPlayers().saveAsyncPlayer(uuid, true);
    }

}
