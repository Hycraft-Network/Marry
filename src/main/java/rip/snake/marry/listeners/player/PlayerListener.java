package rip.snake.marry.listeners.player;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent;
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
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;

        String username = event.getName();
        UUID uuid = event.getUniqueId();

        plugin.getPlayers().loadPlayer(uuid, username);
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) { // Save player if login is not allowed, prevents memory leaks due to PlayerQuitEvent doesn't fire
        if (event.getResult() == PlayerLoginEvent.Result.ALLOWED) return;
        plugin.getPlayers().saveAsyncPlayer(event.getPlayer().getUniqueId(), true);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        plugin.getPlayers().saveAsyncPlayer(uuid, true);
    }

}
